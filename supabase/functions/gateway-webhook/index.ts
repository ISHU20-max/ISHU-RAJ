import { serve } from "https://deno.land/std@0.224.0/http/server.ts";
import {
  createServiceClient,
  hmacSha256Hex,
  jsonResponse,
  loadGatewayConfig,
  timingSafeEqualHex,
} from "../_shared/gateway.ts";

serve(async (req: Request) => {
  if (req.method !== "POST") {
    return jsonResponse({ error: "Method not allowed" }, 405);
  }

  try {
    const rawBody = await req.text();
    const service = createServiceClient();
    const gw = await loadGatewayConfig(service);

    if (!gw.webhookSecret) {
      return jsonResponse({ error: "Webhook secret is not configured" }, 503);
    }

    // TODO: Confirm the exact signature header name and signed payload format
    // from https://ttpay.buzz/docs screenshots before crediting wallets automatically.
    const providedSig =
      req.headers.get("x-signature") ??
      req.headers.get("x-webhook-signature") ??
      req.headers.get("x-ttpay-signature") ??
      "";

    const expectedSig = await hmacSha256Hex(gw.webhookSecret, rawBody);
    if (!timingSafeEqualHex(providedSig, expectedSig)) {
      return jsonResponse({ error: "Invalid webhook signature" }, 401);
    }

    return jsonResponse(
      {
        error: "TTPay webhook payload mapping pending confirmation from docs.",
        verified: true,
      },
      501,
    );
  } catch (err) {
    console.error("gateway-webhook error:", err instanceof Error ? err.message : "unknown");
    return jsonResponse({ error: "Webhook processing failed" }, 500);
  }
});
