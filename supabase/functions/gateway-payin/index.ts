import { createClient } from "npm:@supabase/supabase-js@2";

const ALLOWED_ORIGINS = new Set([
  "https://ishu20-max.github.io",
  "http://localhost:5173",
  "http://127.0.0.1:5173",
]);

function corsHeaders(req: Request): Record<string, string> {
  const origin = req.headers.get("Origin") ?? "";
  const allowOrigin = ALLOWED_ORIGINS.has(origin) ? origin : "https://ishu20-max.github.io";
  return {
    "Access-Control-Allow-Origin": allowOrigin,
    "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type",
    "Access-Control-Allow-Methods": "POST, OPTIONS",
    "Vary": "Origin",
  };
}

function json(req: Request, body: Record<string, unknown>, status = 200): Response {
  return new Response(JSON.stringify(body), {
    status,
    headers: { "Content-Type": "application/json", ...corsHeaders(req) },
  });
}

function safeHttpsUrl(raw: string): URL {
  const u = new URL(raw);
  if (u.protocol !== "https:") throw new Error("URL must use https://");
  const h = u.hostname.toLowerCase();
  if (
    h === "localhost" ||
    h === "127.0.0.1" ||
    h === "0.0.0.0" ||
    h === "::1" ||
    h === "169.254.169.254" ||
    h.endsWith(".local") ||
    /^10\./.test(h) ||
    /^192\.168\./.test(h) ||
    /^172\.(1[6-9]|2\d|3[0-1])\./.test(h)
  ) {
    throw new Error("Host not allowed");
  }
  return u;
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
  if (req.method === "OPTIONS") {
    return new Response("ok", { headers: corsHeaders(req) });
  }
  if (req.method !== "POST") {
    return json(req, { error: "Method not allowed" }, 405);
  }

  const authHeader = req.headers.get("Authorization") ?? "";
  if (!authHeader.startsWith("Bearer ")) {
    return json(req, { error: "Authentication required" }, 401);
  }

  try {
    const supabaseUrl = (Deno.env.get("SUPABASE_URL") ?? "").replace(/\/$/, "");
    const anonKey = Deno.env.get("SUPABASE_ANON_KEY") ?? "";
    const serviceKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY") ?? "";
    if (!supabaseUrl || !anonKey || !serviceKey) {
      return json(req, { error: "Server configuration missing" }, 500);
    }

    const userClient = createClient(supabaseUrl, anonKey, {
      global: { headers: { Authorization: authHeader } },
      auth: { persistSession: false, autoRefreshToken: false },
    });
    const { data: userData, error: authErr } = await userClient.auth.getUser();
    if (authErr || !userData?.user) {
      return json(req, { error: "Invalid session" }, 401);
    }

    const body = await req.json().catch(() => ({}));
    const amount = Number(body?.amount);
    if (!Number.isFinite(amount) || amount <= 0) {
      return json(req, { error: "Enter a valid positive amount" }, 400);
    }

    const service = createClient(supabaseUrl, serviceKey, {
      auth: { persistSession: false, autoRefreshToken: false },
    });

    const { data: appCfg } = await service
      .from("app_config")
      .select("min_dep, max_dep, web_portal_url")
      .eq("id", 1)
      .maybeSingle();

    const minDep = Number(appCfg?.min_dep ?? 100);
    const maxDep = Number(appCfg?.max_dep ?? 1000000);
    if (amount < minDep || amount > maxDep) {
      return json(req, { error: `Amount must be between ${minDep} and ${maxDep}` }, 400);
    }

    const { data: profile } = await service
      .from("profiles")
      .select("name, email, phone")
      .eq("id", userData.user.id)
      .maybeSingle();

    const rawPhone = String(body?.customer_phone ?? profile?.phone ?? "").replace(/\D/g, "");
    const customerPhone = rawPhone.length >= 10 ? rawPhone.slice(-10) : "";
    if (!/^\d{10}$/.test(customerPhone)) {
      return json(req, { error: "A valid 10-digit customer phone number is required" }, 400);
    }

    const { data: gwRow } = await service
      .from("payment_gateway_secrets")
      .select("api_base_url, payin_enabled, payin_api_key, webhook_secret")
      .eq("id", 1)
      .maybeSingle();

    const apiBaseUrl = String(gwRow?.api_base_url ?? "").trim();
    const payinApiKey = String(gwRow?.payin_api_key ?? "").trim();
    const payinEnabled = Boolean(gwRow?.payin_enabled);
    const signingSecret = (Deno.env.get("GATEWAY_PAYIN_SECRET") ?? String(gwRow?.webhook_secret ?? "")).trim();

    if (!payinEnabled || !payinApiKey || !apiBaseUrl) {
      return json(req, { error: "Online pay-in gateway is not enabled yet" }, 503);
    }
    if (!signingSecret) {
      return json(req, { error: "GATEWAY_PAYIN_SECRET is not configured" }, 503);
    }

    const endpoint = `${safeHttpsUrl(apiBaseUrl).toString().replace(/\/$/, "")}/v1/payins`;
    const callbackUrl = `${supabaseUrl}/functions/v1/gateway-webhook`;
    const customerName = String(body?.customer_name ?? profile?.name ?? "Coimax User").trim().slice(0, 80) || "Coimax User";
    const customerEmail = String(body?.customer_email ?? profile?.email ?? userData.user.email ?? "").trim().slice(0, 120);

    let returnUrl = "";
    const rawReturn = String(body?.return_url ?? appCfg?.web_portal_url ?? "").trim();
    if (rawReturn) {
      try {
        returnUrl = safeHttpsUrl(rawReturn).toString();
      } catch {
        returnUrl = "";
      }
    }

    const orderRef = `ORD_${Date.now()}_${crypto.randomUUID().replace(/-/g, "").slice(0, 6).toUpperCase()}`;
    const orderData: Record<string, string> = {
      merchant_order_id: orderRef,
      amount: amount.toFixed(2),
      currency: "INR",
      method: "upi",
      customer_name: customerName,
      customer_phone: customerPhone,
      callback_url: callbackUrl,
    };
    if (customerEmail) orderData.customer_email = customerEmail;
    if (returnUrl) orderData.return_url = returnUrl;

    const rawPayload = JSON.stringify(orderData);
    const signature = await hmacHex(signingSecret, rawPayload);

    const { error: insErr } = await service.from("payment_gateway_orders").insert({
      user_id: userData.user.id,
      order_ref: orderRef,
      kind: "payin",
      amount,
      status: "pending",
    });
    if (insErr) {
      return json(req, { error: "Unable to record payment order" }, 500);
    }

    const resp = await fetch(endpoint, {
      method: "POST",
      headers: {
        "Content-Type": "application/json",
        "X-Api-Key": payinApiKey,
        "X-Signature": signature,
      },
      body: rawPayload,
      signal: AbortSignal.timeout(30_000),
    });

    const respText = await resp.text();
    let parsed: Record<string, unknown> = {};
    try {
      parsed = JSON.parse(respText);
    } catch {
      parsed = {};
    }

    const dataObj = parsed?.data && typeof parsed.data === "object"
      ? (parsed.data as Record<string, unknown>)
      : {};
    const txObj = parsed?.transaction && typeof parsed.transaction === "object"
      ? (parsed.transaction as Record<string, unknown>)
      : {};
    const rawCheckout = String(
      parsed?.checkout_url ?? parsed?.payment_url ?? dataObj?.checkout_url ?? dataObj?.payment_url ?? "",
    ).trim();
    const providerRef = String(
      txObj?.id ?? parsed?.payin_id ?? parsed?.order_id ?? parsed?.id ?? dataObj?.payin_id ?? dataObj?.id ?? "",
    ).trim();
    const rawStatus = String(
      txObj?.status ?? parsed?.status ?? dataObj?.status ?? "created",
    ).slice(0, 64);

    if ((resp.status === 200 || resp.status === 201) && rawCheckout) {
      let safeCheckout = "";
      try {
        safeCheckout = safeHttpsUrl(rawCheckout).toString();
      } catch {
        safeCheckout = "";
      }
      if (!safeCheckout) {
        await service.from("payment_gateway_orders")
          .update({ status: "failed", raw_status: "invalid_checkout_url", updated_at: new Date().toISOString() })
          .eq("order_ref", orderRef);
        return json(req, { error: "Gateway returned an invalid checkout URL" }, 502);
      }

      await service.from("payment_gateway_orders")
        .update({
          provider_ref: providerRef,
          payment_url: safeCheckout,
          raw_status: rawStatus,
          updated_at: new Date().toISOString(),
        })
        .eq("order_ref", orderRef);

      return json(req, {
        success: true,
        order_ref: orderRef,
        provider_ref: providerRef,
        checkout_url: safeCheckout,
      });
    }

    await service.from("payment_gateway_orders")
      .update({ status: "failed", raw_status: `http_${resp.status}`, updated_at: new Date().toISOString() })
      .eq("order_ref", orderRef);

    return json(
      req,
      {
        error: String(parsed?.message ?? parsed?.error ?? "Gateway declined the payment request"),
        status_code: resp.status,
        order_ref: orderRef,
      },
      502,
    );
  } catch (err) {
    console.error("gateway-payin error:", err instanceof Error ? err.message : "unknown");
    return json(req, { error: "Unable to create payment order" }, 500);
  }
});
