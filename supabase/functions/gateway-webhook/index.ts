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
      return json({ error: "Invalid webhook signature" }, 401);
    }

    // Signature verified. Wallet auto-credit remains guarded until
    // the SunPay/TTPay status-verify endpoint & payload fields are confirmed.
    return json(
      {
        error: "Webhook signature verified; pay-in status-verify mapping pending before auto-credit.",
        verified: true,
      },
      501,
    );
  } catch (err) {
    console.error("gateway-webhook error:", err instanceof Error ? err.message : "unknown");
    return json({ error: "Webhook processing failed" }, 500);
  }
});
