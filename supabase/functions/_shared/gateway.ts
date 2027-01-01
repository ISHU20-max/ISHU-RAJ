import { createClient, SupabaseClient } from "https://esm.sh/@supabase/supabase-js@2";

export interface GatewayRuntimeConfig {
  providerName: string;
  apiBaseUrl: string;
  payinEnabled: boolean;
  payoutEnabled: boolean;
  payinApiKey: string;
  payoutApiKey: string;
  webhookSecret: string;
}

export function createServiceClient(): SupabaseClient {
  const url = Deno.env.get("SUPABASE_URL") ?? "";
  const serviceKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY") ?? "";
  if (!url || !serviceKey) {
    throw new Error("Missing SUPABASE_URL or SUPABASE_SERVICE_ROLE_KEY");
  }
  return createClient(url, serviceKey, {
    auth: { persistSession: false, autoRefreshToken: false },
  });
}

export function createUserClient(authHeader: string): SupabaseClient {
  const url = Deno.env.get("SUPABASE_URL") ?? "";
  const anonKey = Deno.env.get("SUPABASE_ANON_KEY") ?? "";
  if (!url || !anonKey) {
    throw new Error("Missing SUPABASE_URL or SUPABASE_ANON_KEY");
  }
  return createClient(url, anonKey, {
    global: { headers: { Authorization: authHeader } },
    auth: { persistSession: false, autoRefreshToken: false },
  });
}

export async function loadGatewayConfig(
  service: SupabaseClient,
): Promise<GatewayRuntimeConfig> {
  const { data } = await service
    .from("payment_gateway_secrets")
    .select(
      "provider_name, api_base_url, payin_enabled, payout_enabled, payin_api_key, payout_api_key, webhook_secret",
    )
    .eq("id", 1)
    .maybeSingle();

  return {
    providerName: data?.provider_name || Deno.env.get("GATEWAY_PROVIDER") || "TTPay",
    apiBaseUrl: (data?.api_base_url || Deno.env.get("GATEWAY_API_BASE_URL") || "").trim(),
    payinEnabled: Boolean(data?.payin_enabled),
    payoutEnabled: Boolean(data?.payout_enabled),
    payinApiKey: (data?.payin_api_key || Deno.env.get("GATEWAY_PAYIN_KEY") || "").trim(),
    payoutApiKey: (data?.payout_api_key || Deno.env.get("GATEWAY_PAYOUT_KEY") || "").trim(),
    webhookSecret: (data?.webhook_secret || Deno.env.get("GATEWAY_WEBHOOK_SECRET") || "").trim(),
  };
}

export function validateSafeHttpsUrl(rawUrl: string): URL {
  const parsed = new URL(rawUrl);
  if (parsed.protocol !== "https:") {
    throw new Error("Gateway URL must use https://");
  }
  const host = parsed.hostname.toLowerCase();
  const isPrivateHost =
    host === "localhost" ||
    host === "127.0.0.1" ||
    host === "0.0.0.0" ||
    host === "::1" ||
    host === "169.254.169.254" ||
    host.endsWith(".local") ||
    /^10\./.test(host) ||
    /^192\.168\./.test(host) ||
    /^172\.(1[6-9]|2\d|3[0-1])\./.test(host);

  if (isPrivateHost) {
    throw new Error("Gateway host is not allowed");
  }
  return parsed;
}

export function timingSafeEqualHex(a: string, b: string): boolean {
  const cleanA = a.trim().toLowerCase();
  const cleanB = b.trim().toLowerCase();
  if (!cleanA || cleanA.length !== cleanB.length) return false;
  let diff = 0;
  for (let i = 0; i < cleanA.length; i++) {
    diff |= cleanA.charCodeAt(i) ^ cleanB.charCodeAt(i);
  }
  return diff === 0;
}

export async function hmacSha256Hex(secret: string, payload: string): Promise<string> {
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

export function jsonResponse(body: Record<string, unknown>, status = 200): Response {
  return new Response(JSON.stringify(body), {
    status,
    headers: { "Content-Type": "application/json" },
  });
}
