import { createClient } from "npm:@supabase/supabase-js@2";

function json(body: Record<string, unknown>, status = 200): Response {
  return new Response(JSON.stringify(body), {
    status,
    headers: { "Content-Type": "application/json" },
  });
}

function safeEqual(a: string, b: string): boolean {
  const x = a.trim().toLowerCase();
  const y = b.trim().toLowerCase();
  if (!x || x.length !== y.length) return false;
  let diff = 0;
  for (let i = 0; i < x.length; i++) {
    diff |= x.charCodeAt(i) ^ y.charCodeAt(i);
  }
  return diff === 0;
}

async function hmacHex(secret: string, payload: string): Promise<string> {
  const enc = new TextEncoder();
  const key = await crypto.subtle.importKey(
    "raw",
    enc.encode(secret),
    { name: "HMAC", hash: "SHA-256" },
    false,
    ["sign"],
  );
  const sig = await crypto.subtle.sign("HMAC", key, enc.encode(payload));
  return Array.from(new Uint8Array(sig))
    .map((b) => b.toString(16).padStart(2, "0"))
    .join("");
}

Deno.serve(async (req: Request) => {
  if (req.method !== "POST") {
    return json({ error: "Method not allowed" }, 405);
  }

  try {
    const rawBody = await req.text();
    const supabaseUrl = Deno.env.get("SUPABASE_URL") ?? "";
    const serviceKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY") ?? "";
    if (!supabaseUrl || !serviceKey) {
      return json({ error: "Server configuration missing" }, 500);
    }

    const service = createClient(supabaseUrl, serviceKey, {
      auth: { persistSession: false, autoRefreshToken: false },
    });

    const { data: gwRow } = await service
      .from("payment_gateway_secrets")
      .select("webhook_secret")
      .eq("id", 1)
      .maybeSingle();

    const webhookSecret = (Deno.env.get("GATEWAY_WEBHOOK_SECRET") ?? String(gwRow?.webhook_secret ?? "")).trim();
    if (!webhookSecret) {
      return json({ error: "Webhook secret is not configured" }, 503);
    }

    const providedSig = req.headers.get("x-signature") ?? "";
    const expectedSig = await hmacHex(webhookSecret, rawBody);
    if (!safeEqual(providedSig, expectedSig)) {
      return new Response("invalid signature", { status: 401 });
    }

    let payload: Record<string, unknown> = {};
    try {
      payload = JSON.parse(rawBody);
    } catch {
      return json({ error: "Invalid JSON payload" }, 400);
    }

    const txObj = payload?.transaction && typeof payload.transaction === "object"
      ? (payload.transaction as Record<string, unknown>)
      : {};
    const dataObj = payload?.data && typeof payload.data === "object"
      ? (payload.data as Record<string, unknown>)
      : {};

    const eventName = String(payload?.event ?? dataObj?.event ?? "").trim().slice(0, 64);
    const orderId = String(
      payload?.order_id ?? payload?.merchant_order_id ?? dataObj?.order_id ?? dataObj?.merchant_order_id ?? "",
    ).trim().slice(0, 100);
    const providerRef = String(
      txObj?.id ?? payload?.payin_id ?? payload?.transaction_id ?? dataObj?.id ?? "",
    ).trim().slice(0, 100);
    const rawStatus = String(
      payload?.status ?? txObj?.status ?? dataObj?.status ?? "",
    ).trim().toLowerCase().slice(0, 64);

    if (orderId || providerRef) {
      let existing: { id: string; status: string } | null = null;
      if (orderId) {
        const res = await service
          .from("payment_gateway_orders")
          .select("id, status")
          .eq("order_ref", orderId)
          .maybeSingle();
        existing = res.data ?? null;
      }
      if (!existing && providerRef) {
        const res = await service
          .from("payment_gateway_orders")
          .select("id, status")
          .eq("provider_ref", providerRef)
          .maybeSingle();
        existing = res.data ?? null;
      }

      if (existing && existing.status !== "approved" && existing.status !== "credited") {
        const tag = [eventName, rawStatus].filter(Boolean).join(":").slice(0, 64) || "webhook_received";
        const isTerminalFail = rawStatus === "failed" || rawStatus === "expired" || rawStatus === "cancelled";
        await service
          .from("payment_gateway_orders")
          .update({
            raw_status: `wh_${tag}`.slice(0, 64),
            status: isTerminalFail ? "failed" : existing.status,
            ...(providerRef ? { provider_ref: providerRef } : {}),
            updated_at: new Date().toISOString(),
          })
          .eq("id", existing.id);
      }
    }

    // Acknowledge webhook with HTTP 200 "ok" per SunPay docs.
    // Auto wallet credit stays paused until SunPay's Pay-in status-verify
    // endpoint is added here to re-verify payment server-side.
    return new Response("ok", {
      status: 200,
      headers: { "Content-Type": "text/plain" },
    });
  } catch (err) {
    console.error("gateway-webhook error:", err instanceof Error ? err.message : "unknown");
    return json({ error: "Webhook processing failed" }, 500);
  }
});
