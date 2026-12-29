# Coimax Web App (Cloudflare Pages / Netlify / GitHub Pages)

## 1. Connect Supabase (1 minute)
Open `web/config.js` and replace:
- `YOUR_SUPABASE_URL` → your Supabase Project URL (`https://<project-ref>.supabase.co`)
- `YOUR_SUPABASE_ANON_KEY` → your **public anon / publishable** key (NEVER paste `service_role`!)

## 2. Publish FREE on Cloudflare Pages
1. Push this repo to GitHub.
2. Go to Cloudflare Dashboard → **Workers & Pages** → **Create** → **Pages** → **Connect to Git**.
3. Select your repository and use:
   - **Framework preset:** None
   - **Build command:** *(leave empty)*
   - **Build output directory:** `web`
4. Click **Save and Deploy** — you'll get a free `https://...pages.dev` URL!

## 3. Link URL in Supabase & Admin Panel
- In **Supabase → Authentication → URL Configuration**: add your `.pages.dev` URL to **Site URL** and **Redirect URLs**.
- In the **Coimax App → Admin → Config → Referral Website URL**: paste your `.pages.dev` URL so every referral link opens this website with `?ref=CODE` auto-filled.
