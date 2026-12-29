# Coimax Web App (GitHub Pages / Cloudflare / Netlify)

## Option A: GitHub Pages (Recommended — Auto-Deploy!)
1. Push this repo to GitHub (`.github/workflows/deploy-web.yml` is already included).
2. Open your GitHub repo → **Settings** → **Pages** → under **Build and deployment**, set **Source** to **`GitHub Actions`**.
3. Open **Actions** tab → run **`Deploy Coimax Website (GitHub Pages)`** (or it runs automatically on push!).
   - If you already set `SUPABASE_URL` and public `SUPABASE_ANON_KEY` in GitHub Secrets for the APK build, they are automatically injected into `web/config.js` safely.

## Option B: Direct ZIP Upload (Cloudflare Pages / Netlify Drop)
1. Update `web/config.js` with your Supabase Project URL and public anon key (NEVER `service_role`).
2. Zip the contents inside `web/` (so `index.html` is at the root of the ZIP).
3. Upload to Cloudflare Pages (**Upload assets**) or [app.netlify.com/drop](https://app.netlify.com/drop).

## Connect URL in Supabase & Admin Panel
- In **Supabase → Authentication → URL Configuration**: add your live website URL to **Site URL** and **Redirect URLs** (`https://.../**`).
- In the **Coimax App → Admin → Config → Referral Website URL**: paste your live website URL so every referral link opens this website with `?ref=CODE` auto-filled.
