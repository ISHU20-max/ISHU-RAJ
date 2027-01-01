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

    const service = createServiceClient();
    const { data: profile } = await service
      .from("profiles")
      .select("role")
      .eq("id", userData.user.id)
      .maybeSingle();

    if (profile?.role !== "admin") {
      return jsonResponse({ error: "Admin only" }, 403);
    }

    const body = await req.json().catch(() => ({}));
    const withdrawId = String(body?.withdraw_id ?? "").trim();
    if (!withdrawId) {
      return jsonResponse({ error: "withdraw_id is required" }, 400);
    }

    const gw = await loadGatewayConfig(service);
    if (!gw.payoutEnabled || !gw.payoutApiKey || !gw.apiBaseUrl) {
      return jsonResponse({ error: "Online payout gateway is not enabled yet" }, 503);
    }

    validateSafeHttpsUrl(gw.apiBaseUrl);

    // TODO: Confirm exact TTPay Payout endpoint path, auth header name, request fields,
    // and status response from https://ttpay.buzz/docs screenshots before enabling live payouts.
    return jsonResponse(
      {
        error: "TTPay payout endpoint specification pending confirmation from docs.",
        withdraw_id: withdrawId,
        configured: true,
      },
      501,
    );
  } catch (err) {
    console.error("gateway-payout error:", err instanceof Error ? err.message : "unknown");
    return jsonResponse({ error: "Unable to initiate payout" }, 500);
  }
});
