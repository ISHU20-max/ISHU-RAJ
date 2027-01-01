import { serve } from "https://deno.land/std@0.224.0/http/server.ts";
import {
  createServiceClient,
  createUserClient,
  jsonResponse,
  loadGatewayConfig,
  validateSafeHttpsUrl,
} from "../_shared/gateway.ts";

serve(async (req: Request) => {
  if (req.method !== "POST") {
    return jsonResponse({ error: "Method not allowed" }, 405);
  }

  const authHeader = req.headers.get("Authorization") ?? "";
  if (!authHeader.startsWith("Bearer ")) {
    return jsonResponse({ error: "Authentication required" }, 401);
  }

  try {
    const userClient = createUserClient(authHeader);
    const { data: userData, error: authErr } = await userClient.auth.getUser();
    if (authErr || !userData?.user) {
      return jsonResponse({ error: "Invalid session" }, 401);
    }

    const body = await req.json().catch(() => ({}));
    const amount = Number(body?.amount);
    if (!Number.isFinite(amount) || amount <= 0) {
      return jsonResponse({ error: "Enter a valid positive amount" }, 400);
    }

    const service = createServiceClient();
    const { data: appCfg } = await service
      .from("app_config")
      .select("min_dep, max_dep")
      .eq("id", 1)
      .maybeSingle();

    const minDep = Number(appCfg?.min_dep ?? 100);
    const maxDep = Number(appCfg?.max_dep ?? 1000000);
    if (amount < minDep || amount > maxDep) {
      return jsonResponse({ error: `Amount must be between ${minDep} and ${maxDep}` }, 400);
    }

    const gw = await loadGatewayConfig(service);
    if (!gw.payinEnabled || !gw.payinApiKey || !gw.apiBaseUrl) {
      return jsonResponse({ error: "Online pay-in gateway is not enabled yet" }, 503);
    }

    validateSafeHttpsUrl(gw.apiBaseUrl);

    const orderRef = `PAYIN_${crypto.randomUUID().replace(/-/g, "").slice(0, 16).toUpperCase()}`;

    await service.from("payment_gateway_orders").insert({
      user_id: userData.user.id,
      order_ref: orderRef,
      kind: "payin",
      amount,
      status: "awaiting_provider_spec",
    });

    // TODO: Confirm exact TTPay Pay-in endpoint path, auth header name, request fields,
    // and response payment URL field from https://ttpay.buzz/docs screenshots before enabling live calls.
    return jsonResponse(
      {
        error: "TTPay pay-in endpoint specification pending confirmation from docs.",
        order_ref: orderRef,
        configured: true,
      },
      501,
    );
  } catch (err) {
    console.error("gateway-payin error:", err instanceof Error ? err.message : "unknown");
    return jsonResponse({ error: "Unable to create payment order" }, 500);
  }
});
