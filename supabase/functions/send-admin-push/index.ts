import { createClient } from "npm:@supabase/supabase-js@2";

function json(body: Record<string, unknown>, status = 200): Response {
  return new Response(JSON.stringify(body), {
    status,
    headers: { "Content-Type": "application/json" },
  });
}

function safeEqual(a: string, b: string): boolean {
  if (!a || !b || a.length !== b.length) return false;
  let diff = 0;
  for (let i = 0; i < a.length; i++) {
    diff |= a.charCodeAt(i) ^ b.charCodeAt(i);
  }
  return diff === 0;
}

function base64UrlEncode(input: string | Uint8Array): string {
  const bytes = typeof input === "string" ? new TextEncoder().encode(input) : input;
  let bin = "";
  for (let i = 0; i < bytes.length; i++) {
    bin += String.fromCharCode(bytes[i]);
  }
  return btoa(bin).replace(/\+/g, "-").replace(/\//g, "_").replace(/=+$/, "");
}

function pemToArrayBuffer(pem: string): ArrayBuffer {
  const clean = pem
    .replace(/\\n/g, "\n")
    .replace(/-----BEGIN PRIVATE KEY-----/g, "")
    .replace(/-----END PRIVATE KEY-----/g, "")
    .replace(/\s+/g, "");
  const bin = atob(clean);
  const bytes = new Uint8Array(bin.length);
  for (let i = 0; i < bin.length; i++) {
    bytes[i] = bin.charCodeAt(i);
  }
  return bytes.buffer;
}

async function getGoogleAccessToken(clientEmail: string, privateKeyPem: string): Promise<string> {
  const nowSec = Math.floor(Date.now() / 1000);
  const header = base64UrlEncode(JSON.stringify({ alg: "RS256", typ: "JWT" }));
  const claim = base64UrlEncode(JSON.stringify({
    iss: clientEmail,
    scope: "https://www.googleapis.com/auth/firebase.messaging",
    aud: "https://oauth2.googleapis.com/token",
    iat: nowSec,
    exp: nowSec + 3600,
  }));
  const unsigned = `${header}.${claim}`;
  const key = await crypto.subtle.importKey(
    "pkcs8",
    pemToArrayBuffer(privateKeyPem),
    { name: "RSASSA-PKCS1-v1_5", hash: "SHA-256" },
    false,
    ["sign"],
  );
  const sig = await crypto.subtle.sign(
    "RSASSA-PKCS1-v1_5",
    key,
    new TextEncoder().encode(unsigned),
  );
  const assertion = `${unsigned}.${base64UrlEncode(new Uint8Array(sig))}`;

  const tokenResp = await fetch("https://oauth2.googleapis.com/token", {
    method: "POST",
    headers: { "Content-Type": "application/x-www-form-urlencoded" },
    body: new URLSearchParams({
      grant_type: "urn:ietf:params:oauth:grant-type:jwt-bearer",
      assertion,
    }),
  });
  if (!tokenResp.ok) {
    throw new Error(`OAuth token exchange failed (${tokenResp.status})`);
  }
  const tokenJson = await tokenResp.json();
  const accessToken = String(tokenJson?.access_token ?? "");
  if (!accessToken) throw new Error("Empty Google access token");
  return accessToken;
}

Deno.serve(async (req: Request) => {
  if (req.method !== "POST") {
    return json({ error: "Method not allowed" }, 405);
  }

  try {
    const supabaseUrl = Deno.env.get("SUPABASE_URL") ?? "";
    const serviceKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY") ?? "";
    const webhookSecret = (Deno.env.get("PUSH_WEBHOOK_SECRET") ?? "").trim();
    const projectId = (Deno.env.get("FCM_PROJECT_ID") ?? "").trim();
    const clientEmail = (Deno.env.get("FCM_CLIENT_EMAIL") ?? "").trim();
    const privateKey = (Deno.env.get("FCM_PRIVATE_KEY") ?? "").trim();

    if (!supabaseUrl || !serviceKey) {
      return json({ error: "Missing Supabase config" }, 500);
    }

    const authHeader = (req.headers.get("Authorization") ?? "").trim();
    const providedSecret = (req.headers.get("x-webhook-secret") ?? "").trim();
    const validBearer = authHeader.startsWith("Bearer ") && safeEqual(authHeader.slice(7).trim(), serviceKey);
    const validSecret = webhookSecret.length >= 12 && safeEqual(providedSecret, webhookSecret);
    if (!validBearer && !validSecret) {
      return json({ error: "Unauthorized" }, 401);
    }

    if (!projectId || !clientEmail || !privateKey) {
      return json({ error: "Missing FCM secrets" }, 503);
    }

    const body = await req.json().catch(() => ({}));
    const rec = body?.record && typeof body.record === "object"
      ? (body.record as Record<string, unknown>)
      : {};
    const targetUserId = String(rec?.user_id ?? "").trim();
    const message = String(rec?.message ?? "").trim();
    const notifId = String(rec?.id ?? "").trim();

    if (!targetUserId || !message) {
      return json({ skipped: true, reason: "missing record fields" });
    }

    const service = createClient(supabaseUrl, serviceKey, {
      auth: { persistSession: false, autoRefreshToken: false },
    });

    const { data: prof } = await service
      .from("profiles")
      .select("role")
      .eq("id", targetUserId)
      .maybeSingle();

    if (!prof || prof.role !== "admin") {
      return json({ skipped: true, reason: "target is not admin" });
    }

    const { data: tokens } = await service
      .from("admin_push_tokens")
      .select("token")
      .eq("user_id", targetUserId);

    const tokenList = (tokens ?? []).map((t) => String(t.token)).filter(Boolean);
    if (tokenList.length === 0) {
      return json({ skipped: true, reason: "no registered tokens" });
    }

    const title = /withdrawal/i.test(message)
      ? "New Withdrawal Request"
      : /deposit/i.test(message)
        ? "New Deposit Request"
        : "Coimax Admin Alert";

    const accessToken = await getGoogleAccessToken(clientEmail, privateKey);
    const fcmUrl = `https://fcm.googleapis.com/v1/projects/${projectId}/messages:send`;

    let sent = 0;
    const deadTokens: string[] = [];

    for (const token of tokenList) {
      const resp = await fetch(fcmUrl, {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          "Authorization": `Bearer ${accessToken}`,
        },
        body: JSON.stringify({
          message: {
            token,
            notification: { title, body: message },
            android: {
              priority: "HIGH",
              notification: {
                channel_id: "coimax_admin_alerts",
                sound: "default",
              },
            },
            data: {
              title,
              body: message,
              notification_id: notifId,
            },
          },
        }),
      });

      if (resp.ok) {
        sent++;
      } else if (resp.status === 404 || resp.status === 410) {
        deadTokens.push(token);
      } else {
        const errText = await resp.text().catch(() => "");
        if (errText.includes("UNREGISTERED")) deadTokens.push(token);
      }
    }

    if (deadTokens.length > 0) {
      await service.from("admin_push_tokens").delete().in("token", deadTokens);
    }

    return json({ success: true, sent, pruned: deadTokens.length });
  } catch (err) {
    console.error("send-admin-push error:", err instanceof Error ? err.message : "unknown");
    return json({ error: "Failed to send push notification" }, 500);
  }
});
