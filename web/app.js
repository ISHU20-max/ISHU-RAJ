(function () {
  const cfgLocal = window.COIMAX_CONFIG || {};
  const SUPABASE_URL = String(cfgLocal.SUPABASE_URL || "").trim();
  const SUPABASE_ANON_KEY = String(cfgLocal.SUPABASE_ANON_KEY || "").trim();
  const APK_URL = String(cfgLocal.APK_DOWNLOAD_URL || "https://github.com/ISHU20-max/ISHU-RAJ/releases/latest/download/Coimax.apk").trim();
  const configured =
    SUPABASE_URL.startsWith("https://") &&
    !SUPABASE_URL.includes("YOUR_SUPABASE") &&
    SUPABASE_ANON_KEY.length > 20 &&
    !SUPABASE_ANON_KEY.includes("YOUR_SUPABASE") &&
    !SUPABASE_ANON_KEY.startsWith("sb_secret_");

  const sb = configured && window.supabase ? window.supabase.createClient(SUPABASE_URL, SUPABASE_ANON_KEY) : null;

  const state = {
    dark: localStorage.getItem("coimax_dark") === "1",
    hideBal: false,
    authMode: "login",
    user: null,
    profile: null,
    userState: null,
    appConfig: {
      app_name: "Coimax",
      app_logo_url: "",
      upi_id: "",
      trade_price: 100,
      trade_mode: "auto",
      min_dep: 100,
      max_dep: 1000000,
      min_wit: 300,
      max_wit: 1000000,
      support_tg: "",
      app_theme_key: "blue",
      buy_button_color_key: "green",
      price_badge_color_key: "orange",
      ui_surface_style: "liquid_glass",
      button_style: "liquid_glass",
      nav_bar_style: 1,
      popup_enabled: false,
      popup_title: "",
      popup_message: "",
      popup_image_url: "",
      popup_link_url: "",
      popup_link_label: "",
      payment_gateway_enabled: false,
      payment_gateway_url: "",
      payment_gateway_label: "Pay Online (Card / UPI)",
      show_direct_upi_button: true,
      show_upi_id_copy: true,
    },
    catalogPlans: [],
    activePlans: [],
    referrals: [],
    deposits: [],
    withdrawals: [],
    ledger: [],
    notifications: [],
    planFilter: "all",
    currentView: "home",
    tradeQty: 1,
    chartCandles: false,
    livePrice: 100,
    priceSeries: [],
    tradeTimer: null,
    tradeTickCount: 0,
    depositTimer: null,
    planCountdownTimer: null,
    scratchClaimed: false,
    scratchBusy: false,
    promoShownKey: "",
    pendingOtpEmail: "",
    pendingOtpType: "signup",
    adminAlertTimer: null,
    seenNotifIds: new Set(),
    seenNotifsSeededFor: null,
  };

  // Identical deterministic market engine mirrored from Android MarketPriceEngine.kt
  const MARKET_TICK_MS = 2200;
  const MARKET_HISTORY_POINTS = 50;
  function marketCurrentTick(nowMs = Date.now()) {
    return Math.floor(nowMs / MARKET_TICK_MS);
  }
  function marketPriceAtTick(anchorRaw, tick) {
    const anchor = Math.max(1.0, Number(anchorRaw || 100));
    const t = Number(tick);
    const macro = Math.sin(t / 137.0) * 0.14;
    const mid = Math.sin(t / 37.0 + 1.3) * 0.08;
    const swing = Math.cos(t / 11.0 + 0.7) * 0.035;
    const micro = Math.sin(t / 3.7 + 2.1) * 0.014;
    const wave = Math.sin(t * 12.9898 + 78.233) * 43758.5453;
    const frac = ((wave % 1.0) + 1.0) % 1.0;
    const jitter = (frac - 0.5) * 0.018;
    const factor = Math.min(1.55, Math.max(0.55, 1.0 + macro + mid + swing + micro + jitter));
    const raw = Math.max(1.0, anchor * factor);
    return Math.round(raw * 100) / 100;
  }
  function marketHistory(anchorRaw, count = MARKET_HISTORY_POINTS, nowMs = Date.now()) {
    const endTick = marketCurrentTick(nowMs);
    const safeCount = Math.max(2, count);
    const out = [];
    for (let i = 0; i < safeCount; i++) {
      out.push(marketPriceAtTick(anchorRaw, endTick - (safeCount - 1 - i)));
    }
    return out;
  }
  function secondsUntilMidnightIst() {
    const istNow = new Date(Date.now() + 5.5 * 3600 * 1000);
    const secsToday = istNow.getUTCHours() * 3600 + istNow.getUTCMinutes() * 60 + istNow.getUTCSeconds();
    return Math.max(1, 86400 - secsToday);
  }
  function formatCountdown(totalSec) {
    const s = Math.max(0, Math.floor(totalSec));
    const hh = String(Math.floor(s / 3600)).padStart(2, "0");
    const mm = String(Math.floor((s % 3600) / 60)).padStart(2, "0");
    const ss = String(s % 60).padStart(2, "0");
    return `${hh}:${mm}:${ss}`;
  }
  function buildUpiPayUri(upiId, amount, appName, note) {
    const params = new URLSearchParams();
    params.set("pa", String(upiId || "").trim());
    params.set("pn", String(appName || "Coimax").trim() || "Coimax");
    if (note) {
      params.set("tr", note);
      params.set("tn", note);
    }
    if (amount > 0) params.set("am", Number(amount).toFixed(2));
    params.set("cu", "INR");
    return "upi://pay?" + params.toString();
  }
  function generateQrSvg(text) {
    if (typeof window.qrcode !== "function") return "";
    try {
      const qr = window.qrcode(0, "M");
      qr.addData(text);
      qr.make();
      return qr.createSvgTag({ cellSize: 4, margin: 1, scalable: true });
    } catch (_e) {
      return "";
    }
  }

  const $ = (id) => document.getElementById(id);
  const esc = (v) =>
    String(v == null ? "" : v).replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
  const safeUrl = (u) => {
    const s = String(u || "").trim();
    return /^https?:\/\//i.test(s) ? s : "";
  };
  const safeHttpsUrl = (u) => {
    const s = String(u || "").trim();
    return /^https:\/\//i.test(s) ? s : "";
  };
  const rupee = (n) => "₹" + Math.round(Number(n || 0)).toLocaleString("en-IN");
  const rupee2 = (n) => "₹" + Number(n || 0).toLocaleString("en-IN", { minimumFractionDigits: 2, maximumFractionDigits: 2 });

  function todayIst() {
    const ist = new Date(Date.now() + 5.5 * 3600 * 1000);
    return ist.toISOString().slice(0, 10);
  }

  function cardsLeft() {
    const st = state.userState || {};
    const used = st.scratch_day === todayIst() ? Number(st.scratch_used_today || 0) : 0;
    const base = 1 + Number(st.scratch_extra || 0);
    return Math.max(0, base - used);
  }

  let toastTimer = null;
  function toast(msg) {
    const el = $("toastEl");
    el.textContent = msg;
    el.classList.remove("hidden");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => el.classList.add("hidden"), 2800);
  }

  function friendlyErr(err) {
    const raw = String((err && (err.message || err.error_description)) || err || "");
    const low = raw.toLowerCase();
    if (low.includes("invalid login credentials")) return "Incorrect email or password.";
    if (low.includes("email not confirmed")) return "Please verify your email OTP first.";
    if (low.includes("user already registered")) return "This email is already registered. Please sign in.";
    if (low.includes("insufficient")) return "Insufficient balance. Please deposit first.";
    if (low.includes("already active")) return "This plan is already active on your account.";
    if (low.includes("duplicate") && low.includes("utr")) return "This UTR has already been submitted.";
    if (low.includes("token") && low.includes("expired")) return "OTP expired. Please try again.";
    return raw.slice(0, 160) || "Something went wrong. Please try again.";
  }

  function applyThemeNow() {
    if (window.COIMAX_THEME) window.COIMAX_THEME.applyTheme(state.appConfig, state.dark);
    document.querySelectorAll(".lg-toggle").forEach((btn) => {
      const label = btn.querySelector(".lg-label");
      const icon = btn.querySelector(".lg-icon");
      if (label) label.textContent = state.dark ? "Dark" : "Light";
      if (icon) icon.textContent = state.dark ? "☾" : "☀";
    });
    const apSub = $("appearanceSub");
    if (apSub) apSub.textContent = state.dark ? "Liquid Glass Dark Mode" : "Liquid Glass Light Mode";
  }

  function setBrandLogos() {
    const name = state.appConfig.app_name || "Coimax";
    const logo = safeUrl(state.appConfig.app_logo_url);
    document.title = name + " — Invest, Trade & Rewards";
    ["splashTitle", "authAppName", "homeAppName"].forEach((id) => {
      if ($(id)) $(id).textContent = name;
    });
    $("authHeadline").textContent = "Welcome to " + name;
    ["splashLogo", "authLogo", "homeLogo"].forEach((id) => {
      const el = $(id);
      if (!el) return;
      if (logo) el.innerHTML = `<img src="${esc(logo)}" alt="${esc(name)}" />`;
      else el.textContent = name.charAt(0).toUpperCase() || "C";
    });
    $("authApkLink").href = safeUrl(APK_URL) || "#";
    $("profileApkLink").href = safeUrl(APK_URL) || "#";
    const tg = safeUrl(state.appConfig.support_tg);
    $("profileSupportLink").href = tg || "#";
    $("profileSupportLink").classList.toggle("hidden", !tg);
  }

  function showModal(html) {
    $("modalContent").innerHTML = html;
    $("modalBackdrop").classList.remove("hidden");
  }
  function closeModal() {
    if (state.depositTimer) {
      clearInterval(state.depositTimer);
      state.depositTimer = null;
    }
    $("modalBackdrop").classList.add("hidden");
    $("modalContent").innerHTML = "";
  }
  $("modalBackdrop").addEventListener("click", (e) => {
    if (e.target.id === "modalBackdrop") closeModal();
  });

  function showAuthMsg(text, ok) {
    const el = $("authMsg");
    el.textContent = text;
    el.className = "alert-msg " + (ok ? "ok" : "err");
  }

  function setAuthMode(mode) {
    state.authMode = mode;
    $("tabLoginBtn").classList.toggle("active", mode === "login");
    $("tabSignupBtn").classList.toggle("active", mode === "signup");
    $("authNameWrap").classList.toggle("hidden", mode !== "signup");
    $("authRefWrap").classList.toggle("hidden", mode !== "signup");
    $("authPassWrap").classList.remove("hidden");
    $("otpWrap").classList.add("hidden");
    $("authSubmitBtn").textContent = mode === "signup" ? "Create Account" : "Sign In";
    $("authMsg").className = "alert-msg";
  }

  function switchView(name) {
    state.currentView = name;
    ["home", "plans", "scratch", "team", "profile", "market", "history"].forEach((v) => {
      const sec = $("view-" + v);
      if (sec) sec.classList.toggle("hidden", v !== name);
    });
    document.querySelectorAll(".bottom-nav .nav-item").forEach((btn) => {
      btn.classList.toggle("active", btn.dataset.tab === name);
    });
    window.scrollTo({ top: 0, behavior: "instant" });
    if (name === "scratch") initScratchCanvas();
    if (name === "market") startMarketChart();
    else stopMarketChart();
  }

  function renderHomeAndStats() {
    const p = state.profile || {};
    const st = state.userState || {};
    const bal = Number(st.balance || 0);
    $("homeGreeting").textContent = "Hello, " + (p.name || "Member");
    $("homeBalance").textContent = rupee(bal);
    $("homeBalance").classList.toggle("blurred", state.hideBal);
    $("balVeil").classList.toggle("hidden", !state.hideBal);
    $("homeCardsLeft").textContent = String(cardsLeft());
    $("homeCoins").textContent = String(st.coin_qty || 0);
    $("scratchCountBadge").textContent = String(cardsLeft());

    $("profileAvatar").textContent = (p.name || "C").charAt(0).toUpperCase();
    $("profileName").textContent = p.name || "Member";
    $("profileMeta").textContent = `UID: ${p.uid || "—"} · ${p.email || ""}`;
    $("profileUpiInput").value = p.saved_upi || "";

    const unread = state.notifications.filter((n) => !n.is_read).length;
    $("notifBadge").textContent = String(unread);
    $("notifBadge").classList.toggle("hidden", unread === 0);

    const refCode = p.referral_code || "—";
    $("teamRefCode").textContent = refCode;
    $("teamCount").textContent = String(state.referrals.length);
    const refEarned = state.referrals.reduce((s, r) => s + Number(r.reward_amount || 0), 0);
    $("teamEarned").textContent = rupee(refEarned);

    const listEl = $("teamListWrap");
    if (!state.referrals.length) {
      listEl.innerHTML = `<p style="font-size:13px;color:var(--muted);">No referrals yet. Share your link to start earning!</p>`;
    } else {
      listEl.innerHTML = state.referrals
        .map(
          (r) => `<div class="row-item">
            <div><b>${esc(r.referred_name || "Member")}</b><small>UID: ${esc(r.referred_uid || "—")}</small></div>
            <span class="status-pill ${r.rewarded ? "status-approved" : "status-pending"}">${
            r.rewarded ? "+" + rupee(r.reward_amount) : "Joined"
          }</span>
          </div>`
        )
        .join("");
    }

    renderPlans();
    renderHistory();
    renderMarketStats();
  }

  function formatDuration(p) {
    const v = Number(p.duration_value || 15);
    const u = String(p.duration_unit || "day").toLowerCase();
    const map = { second: "sec", minute: "min", hour: "hr", day: "Day", month: "Mo", year: "Yr" };
    const lbl = map[u] || "Day";
    return v === 1 ? `1 ${lbl}` : `${v} ${lbl}${u === "day" || u === "month" || u === "year" ? "s" : ""}`;
  }

  function planCardHtml(p) {
    const amt = Number(p.amount || 0);
    const rate = Number(p.daily_rate || 0.02);
    const val = Math.max(1, Number(p.duration_value || 15));
    const unit = String(p.duration_unit || "day").toLowerCase();
    const perCycle = amt * rate;
    const total = perCycle * val;
    const ratePct = (rate * 100) % 1 === 0 ? `${Math.round(rate * 100)}%` : `${(rate * 100).toFixed(1)}%`;
    const isVip = String(p.category || "invest").toLowerCase() === "vip";
    const active = state.activePlans.find(
      (ap) => (ap.plan_id && ap.plan_id === p.id) || (Math.round(Number(ap.plan_amount)) === Math.round(amt) && ap.plan_name === p.name)
    );
    const img = safeUrl(p.image_url);
    const incomeLabel = unit === "day" ? "Daily Income" : `Per ${unit.charAt(0).toUpperCase() + unit.slice(1)} Income`;
    const pct = active ? Math.min(100, Math.round((Number(active.days_credited || 0) / Math.max(1, Number(active.total_days || 1))) * 100)) : 0;

    return `<div class="card">
      <div class="plan-hdr">
        <div style="display:flex;align-items:center;gap:6px;flex-wrap:wrap;min-width:0;">
          <span class="plan-name">${esc(p.name)} Plan</span>
          <span class="tag-pill ${isVip ? "vip" : ""}">${isVip ? "VIP" : "INVEST"}</span>
        </div>
        <span class="plan-timer-pill" data-countdown="1">🕒 ${formatCountdown(secondsUntilMidnightIst())}</span>
      </div>
      <div class="plan-img-box">
        ${img ? `<img src="${esc(img)}" alt="${esc(p.name)}" loading="lazy" />` : `<span style="font-size:48px;">${isVip ? "👑" : "🪙"}</span>`}
        <span class="price-badge">${rupee(amt)}</span>
      </div>
      <div class="daily-income-pill">
        <span style="display:flex;align-items:center;gap:6px;"><span class="pulse-dot"></span>${esc(incomeLabel)}</span>
        <span>+${rupee(perCycle)}</span>
      </div>
      <div class="plan-stats">
        <div class="p-stat"><b>${rupee(amt)}</b><span>PRICE</span></div>
        <div class="p-stat"><b>${ratePct}</b><span>RATE</span></div>
        <div class="p-stat"><b>${esc(formatDuration(p))}</b><span>TERM</span></div>
        <div class="p-stat"><b>${rupee(total)}</b><span>TOTAL</span></div>
      </div>
      ${
        active
          ? `<div class="progress-track"><div class="progress-fill" style="width:${pct}%"></div></div>
             <p style="font-size:11.5px;color:var(--muted);text-align:center;margin-bottom:10px;">${active.days_credited}/${active.total_days} · ${pct}% complete</p>`
          : ""
      }
      <button class="btn btn-buy" type="button" ${active ? "disabled" : ""} data-buy-id="${esc(p.id)}">
        ${active ? "Active" : `Buy Now · ${rupee(amt)}`}
      </button>
    </div>`;
  }

  function renderPlans() {
    const activeList = state.catalogPlans.filter((p) => p.is_active !== false);
    $("homePlansWrap").innerHTML = activeList.length
      ? activeList.slice(0, 4).map(planCardHtml).join("")
      : `<div class="card"><p style="font-size:13px;color:var(--muted);">No plans available right now.</p></div>`;

    const filtered = activeList.filter((p) => {
      if (state.planFilter === "all") return true;
      return String(p.category || "invest").toLowerCase() === state.planFilter;
    });
    $("plansListWrap").innerHTML = filtered.length
      ? filtered.map(planCardHtml).join("")
      : `<div class="card"><p style="font-size:13px;color:var(--muted);">No plans in this category yet.</p></div>`;

    document.querySelectorAll("[data-buy-id]").forEach((btn) => {
      btn.addEventListener("click", () => {
        const plan = state.catalogPlans.find((x) => x.id === btn.dataset.buyId);
        if (plan) confirmBuyPlan(plan);
      });
    });

    if (!state.planCountdownTimer) {
      state.planCountdownTimer = setInterval(() => {
        const text = "🕒 " + formatCountdown(secondsUntilMidnightIst());
        document.querySelectorAll("[data-countdown]").forEach((el) => {
          el.textContent = text;
        });
      }, 1000);
    }
  }

  function confirmBuyPlan(plan) {
    const amt = Number(plan.amount || 0);
    const bal = Number((state.userState && state.userState.balance) || 0);
    if (bal < amt) {
      showModal(`
        <div class="modal-hdr"><h3>Insufficient Balance</h3><button class="close-btn" id="mClose">✕</button></div>
        <p style="font-size:13.5px;color:var(--muted);line-height:1.5;">You need <b>${rupee(amt)}</b> to activate <b>${esc(plan.name)}</b>. Available: <b>${rupee(bal)}</b>.</p>
        <button class="btn btn-success" id="mGoDep" style="margin-top:14px;">Deposit Now</button>
      `);
      $("mClose").onclick = closeModal;
      $("mGoDep").onclick = () => {
        closeModal();
        openDepositModal();
      };
      return;
    }
    showModal(`
      <div class="modal-hdr"><h3>Activate ${esc(plan.name)}?</h3><button class="close-btn" id="mClose">✕</button></div>
      <p style="font-size:13.5px;color:var(--muted);line-height:1.5;">
        Invest <b>${rupee(amt)}</b> for <b>${esc(formatDuration(plan))}</b>.<br/>
        Daily / Cycle Income: <b style="color:var(--success);">+${rupee(amt * Number(plan.daily_rate || 0.02))}</b>
      </p>
      <button class="btn btn-buy" id="mConfirmBuy" style="margin-top:14px;">Confirm &amp; Buy</button>
    `);
    $("mClose").onclick = closeModal;
    $("mConfirmBuy").onclick = async () => {
      $("mConfirmBuy").disabled = true;
      const { error } = await sb.rpc("buy_plan", { p_plan_amount: amt, p_plan_name: plan.name });
      if (error) {
        toast(friendlyErr(error));
        $("mConfirmBuy").disabled = false;
        return;
      }
      closeModal();
      toast(`${plan.name} plan activated!`);
      await refreshUserData();
    };
  }

  function renderHistory() {
    const items = [];
    state.deposits.forEach((d) => items.push({ title: "Deposit", note: "UTR: " + d.utr, amt: Number(d.amount), status: d.status, ts: d.created_at }));
    state.withdrawals.forEach((w) => items.push({ title: "Withdrawal", note: "UPI: " + w.upi_id, amt: -Number(w.amount), status: w.status, ts: w.created_at }));
    state.ledger.forEach((l) => items.push({ title: l.kind || "Activity", note: l.note || "", amt: Number(l.amount || 0), status: l.status || (Number(l.amount) >= 0 ? "approved" : ""), ts: l.created_at }));
    items.sort((a, b) => new Date(b.ts || 0) - new Date(a.ts || 0));

    if (!items.length) {
      $("historyWrap").innerHTML = `<p style="font-size:13px;color:var(--muted);">No transactions yet.</p>`;
      return;
    }
    $("historyWrap").innerHTML = items
      .slice(0, 80)
      .map((it) => {
        const st = String(it.status || "").toLowerCase();
        const pillCls = st.includes("pend") ? "status-pending" : st.includes("rej") || st.includes("fail") ? "status-rejected" : "status-approved";
        const pillLbl = st.includes("pend") ? "Pending" : st.includes("rej") || st.includes("fail") ? "Rejected" : "Completed";
        const amtColor = it.amt >= 0 ? "var(--success)" : "var(--danger)";
        return `<div class="row-item">
          <div><b>${esc(it.title)}</b><small>${esc(it.note)}</small></div>
          <div style="text-align:right;">
            <b style="color:${amtColor};">${it.amt >= 0 ? "+" : ""}${rupee(it.amt)}</b>
            <span class="status-pill ${pillCls}">${pillLbl}</span>
          </div>
        </div>`;
      })
      .join("");
  }

  function openDepositModal() {
    const upi = String(state.appConfig.upi_id || "").trim();
    const showDirectUpi = state.appConfig.show_direct_upi_button !== false;
    const showUpiCopy = state.appConfig.show_upi_id_copy !== false;
    const appName = state.appConfig.app_name || "Coimax";
    const pgUrl = state.appConfig.payment_gateway_enabled ? safeHttpsUrl(state.appConfig.payment_gateway_url) : "";
    const pgLabel = String(state.appConfig.payment_gateway_label || "Pay Online (Card / UPI)").trim() || "Pay Online (Card / UPI)";
    const min = Number(state.appConfig.min_dep || 100);
    const max = Number(state.appConfig.max_dep || 1000000);
    const defaultAmt = Math.min(max, Math.max(min, 500));
    const uidShort = String((state.profile && state.profile.uid) || "CMX").replace(/[^A-Za-z0-9]/g, "").slice(0, 6).toUpperCase();
    const payNote = `CMX${uidShort}${String(Date.now()).slice(-4)}`;
    const presets = [100, 300, 500, 1000, 2000, 5000, 10000].filter((v) => v >= min && v <= max).slice(0, 6);

    const gwUserKey = `coimax_gw_phone_${(state.user && state.user.id) || (state.profile && state.profile.id) || "anon"}`;
    const resolveAutoPhone = () => {
      try {
        const cached = String(localStorage.getItem(gwUserKey) || "").replace(/\D/g, "");
        if (cached.length >= 10) return cached.slice(-10);
      } catch (_e) {}
      const profPhone = String((state.profile && state.profile.phone) || "").replace(/\D/g, "");
      if (profPhone.length >= 10) return profPhone.slice(-10);
      const upiPrefix = String((state.profile && state.profile.saved_upi) || "").trim().split("@")[0];
      if (/^[6-9]\d{9}$/.test(upiPrefix)) return upiPrefix;
      return "";
    };
    const autoPhone = resolveAutoPhone();

    showModal(`
      <div class="modal-hdr"><h3>Deposit Funds</h3><button class="close-btn" id="mClose" type="button">✕</button></div>
      <p class="modal-sub" style="font-size:12.5px;line-height:1.45;margin-bottom:10px;">
        Choose an amount, pay via <b>Dynamic QR</b>${pgUrl ? ", <b>Pay Online</b>," : ""}${showDirectUpi ? " or <b>UPI App</b>," : ""} then submit your 12-digit UTR.
      </p>
      ${
        presets.length
          ? `<div class="amt-chip-grid" id="depPresetGrid">${presets
              .map((v) => `<button type="button" class="amt-chip ${v === defaultAmt ? "active" : ""}" data-dep-amt="${v}">${rupee(v)}</button>`)
              .join("")}</div>`
          : ""
      }
      <div class="field">
        <label for="depAmt">Amount (${rupee(min)} – ${rupee(max)})</label>
        <input id="depAmt" type="number" inputmode="numeric" min="${min}" max="${max}" value="${defaultAmt}" placeholder="Enter amount" />
      </div>
      <button id="depGatewayApiBtn" type="button" class="btn btn-gold" style="margin-bottom:8px;">
        ⚡ Pay Online (Instant UPI Gateway)
      </button>
      <p id="depGatewayOrderInfo" class="modal-sub hidden" style="font-size:11.5px;text-align:center;color:var(--success);font-weight:700;margin-bottom:8px;"></p>
      ${
        pgUrl
          ? `<a id="depGatewayBtn" href="${esc(pgUrl)}" target="_blank" rel="noopener noreferrer" class="btn btn-gold" style="text-decoration:none;margin-bottom:8px;">
               💳 ${esc(pgLabel)} ↗
             </a>
             <p class="modal-sub" style="font-size:11px;text-align:center;margin-bottom:10px;">
               After paying online, return here &amp; paste your UTR / Payment ID below.
             </p>`
          : ""
      }
      ${
        upi
          ? `<div class="qr-card">
               <div class="qr-svg-wrap" id="depQrWrap"></div>
               <span class="qr-amt-badge" id="depQrBadge">Scan to pay ${rupee(defaultAmt)}</span>
             </div>
             ${
               showDirectUpi
                 ? `<a id="depDirectUpiBtn" href="#" class="btn" style="text-decoration:none;margin-bottom:8px;">
                      ⚡ Pay Directly via UPI App
                    </a>
                    <p class="modal-sub" style="font-size:11px;text-align:center;margin-bottom:10px;">
                      Works with PhonePe, GPay, Paytm, FamPay &amp; BHIM
                    </p>`
                 : ""
             }`
          : ""
      }
      <div id="depTimerBar" class="pay-timer-bar hidden">
        <span>Complete payment &amp; paste UTR</span>
        <span id="depTimerText">05:00</span>
      </div>
      ${
        showUpiCopy
          ? `<div class="upi-box">
               <div><small style="display:block;font-size:10px;font-weight:700;opacity:0.75;">UPI ID</small><b>${esc(upi || "Ask admin for UPI")}</b></div>
               <button class="copy-pill" type="button" id="copyUpiBtn">Copy</button>
             </div>`
          : ""
      }
      <div class="field">
        <label for="depUtr">UTR / 12-Digit Reference ID</label>
        <input id="depUtr" type="text" placeholder="Enter transaction UTR" />
      </div>
      <button class="btn btn-success" id="depSubmitBtn" type="button">Submit Deposit Request</button>
    `);

    const startDepTimer = (msg) => {
      if ($("depTimerBar")) $("depTimerBar").classList.remove("hidden");
      let secs = 300;
      if (state.depositTimer) clearInterval(state.depositTimer);
      state.depositTimer = setInterval(() => {
        secs = Math.max(0, secs - 1);
        const mm = String(Math.floor(secs / 60)).padStart(2, "0");
        const ss = String(secs % 60).padStart(2, "0");
        if ($("depTimerText")) $("depTimerText").textContent = `${mm}:${ss}`;
        if (secs === 0) clearInterval(state.depositTimer);
      }, 1000);
      if (msg) toast(msg);
    };

    const updateQrAndUpi = () => {
      const amt = Math.max(0, Number($("depAmt").value || 0));
      document.querySelectorAll("[data-dep-amt]").forEach((btn) => {
        btn.classList.toggle("active", Number(btn.dataset.depAmt) === amt);
      });
      if (!upi) return;
      const uri = buildUpiPayUri(upi, amt, appName, payNote);
      const qrSvg = generateQrSvg(uri);
      const wrap = $("depQrWrap");
      if (wrap) {
        wrap.innerHTML = qrSvg || `<p style="font-size:11.5px;text-align:center;color:#475569;padding:8px;">Tap Pay via UPI or copy UPI ID below</p>`;
      }
      if ($("depQrBadge")) $("depQrBadge").textContent = amt > 0 ? `Scan to pay ${rupee(amt)}` : "Scan to pay via UPI";
      if ($("depDirectUpiBtn")) $("depDirectUpiBtn").href = uri;
    };

    updateQrAndUpi();
    $("depAmt").addEventListener("input", updateQrAndUpi);
    document.querySelectorAll("[data-dep-amt]").forEach((btn) => {
      btn.addEventListener("click", () => {
        $("depAmt").value = btn.dataset.depAmt;
        updateQrAndUpi();
      });
    });

    if ($("depGatewayApiBtn")) {
      $("depGatewayApiBtn").addEventListener("click", async () => {
        const amt = Number($("depAmt").value || 0);
        if (amt < min || amt > max) return toast(`Enter amount between ${rupee(min)} and ${rupee(max)}.`);
        if (!sb) return toast("Website is not connected yet.");
        const btn = $("depGatewayApiBtn");
        btn.disabled = true;
        btn.textContent = "Creating payment order…";
        try {
          const bodyPayload = {
            amount: amt,
            customer_name: (state.profile && state.profile.name) || "Coimax User",
            customer_email: (state.profile && state.profile.email) || (state.user && state.user.email) || "",
            return_url: window.location.href.split("?")[0],
          };
          if (autoPhone) bodyPayload.customer_phone = autoPhone;
          const { data, error } = await sb.functions.invoke("gateway-payin", {
            body: bodyPayload,
          });
          if (error) {
            let msg = "Online gateway is currently paused. Use QR or UPI below.";
            try {
              if (error.context && typeof error.context.json === "function") {
                const payload = await error.context.json();
                if (payload && (payload.error || payload.message)) msg = payload.error || payload.message;
              } else if (error.message) {
                msg = error.message;
              }
            } catch (_e) {}
            toast(msg);
            return;
          }
          const checkout = data && safeHttpsUrl(data.checkout_url);
          if (!checkout) {
            toast((data && data.error) || "Gateway did not return a valid checkout link.");
            return;
          }
          if ($("depGatewayOrderInfo") && data.order_ref) {
            $("depGatewayOrderInfo").textContent = "Order Ref: " + data.order_ref;
            $("depGatewayOrderInfo").classList.remove("hidden");
          }
          window.open(checkout, "_blank", "noopener,noreferrer");
          startDepTimer("Checkout opened! Complete payment to update your order.");
        } catch (_err) {
          toast("Could not connect to payment gateway. Please try QR / UPI.");
        } finally {
          btn.disabled = false;
          btn.textContent = "⚡ Pay Online (Instant UPI Gateway)";
        }
      });
    }

    if ($("depGatewayBtn")) {
      $("depGatewayBtn").addEventListener("click", () => {
        startDepTimer("Opening payment page… paste UTR / Payment ID after paying.");
      });
    }

    if ($("depDirectUpiBtn")) {
      $("depDirectUpiBtn").addEventListener("click", (e) => {
        const amt = Number($("depAmt").value || 0);
        if (amt < min || amt > max) {
          e.preventDefault();
          toast(`Enter amount between ${rupee(min)} and ${rupee(max)}.`);
          return;
        }
        startDepTimer("Opening UPI app… paste UTR after paying.");
      });
    }

    $("mClose").onclick = closeModal;
    if ($("copyUpiBtn")) {
      $("copyUpiBtn").onclick = () => {
        if (upi) {
          navigator.clipboard.writeText(upi).then(() => toast("UPI ID copied!")).catch(() => toast("Copy manually: " + upi));
        }
      };
    }
    $("depSubmitBtn").onclick = async () => {
      const amount = Number($("depAmt").value || 0);
      const utr = $("depUtr").value.trim();
      if (amount < min || amount > max) return toast(`Enter amount between ${rupee(min)} and ${rupee(max)}.`);
      if (utr.length < 6) return toast("Enter a valid UTR / Transaction ID.");
      $("depSubmitBtn").disabled = true;
      const { error } = await sb.rpc("request_deposit", { p_amount: amount, p_utr: utr });
      if (error) {
        toast(friendlyErr(error));
        $("depSubmitBtn").disabled = false;
        return;
      }
      closeModal();
      toast("Deposit request submitted!");
      await refreshUserData();
    };
  }

  function openWithdrawModal() {
    const bal = Number((state.userState && state.userState.balance) || 0);
    const min = Number(state.appConfig.min_wit || 300);
    const max = Number(state.appConfig.max_wit || 1000000);
    const maxWithdrawable = Math.floor(Math.min(bal, max));
    const saved = String((state.profile && state.profile.saved_upi) || "").trim();
    const presets = [300, 500, 1000, 2000, 5000].filter((v) => v >= min && v <= max);

    showModal(`
      <div class="modal-hdr"><h3>Withdraw Funds</h3><button class="close-btn" id="mClose" type="button">✕</button></div>
      <div class="bal-highlight-card">
        <div>
          <small>Available Balance</small>
          <b>${rupee(bal)}</b>
        </div>
        <button type="button" class="max-pill-btn" id="witMaxBtn">Max</button>
      </div>
      ${
        presets.length
          ? `<div class="amt-chip-grid">${presets
              .map((v) => `<button type="button" class="amt-chip" data-wit-amt="${v}">${rupee(v)}</button>`)
              .join("")}<button type="button" class="amt-chip" data-wit-amt="${maxWithdrawable}">All</button></div>`
          : ""
      }
      <div class="field">
        <label for="witAmt">Amount (${rupee(min)} – ${rupee(max)})</label>
        <input id="witAmt" type="number" inputmode="numeric" min="${min}" max="${max}" placeholder="e.g. ${min}" />
      </div>
      <div class="field">
        <label for="witUpi">Your UPI ID ${saved ? '<span class="saved-badge">Saved</span>' : ""}</label>
        <input id="witUpi" type="text" value="${esc(saved)}" placeholder="yourname@upi" />
      </div>
      <p class="modal-sub" style="font-size:11.5px;line-height:1.4;margin:2px 0 12px;">
        Requests are reviewed quickly and transferred directly to your UPI ID.
      </p>
      <button class="btn" id="witSubmitBtn" type="button">Request Withdrawal</button>
    `);

    const syncChips = () => {
      const amt = Number($("witAmt").value || 0);
      document.querySelectorAll("[data-wit-amt]").forEach((b) => {
        b.classList.toggle("active", amt > 0 && Number(b.dataset.witAmt) === amt);
      });
    };
    $("witAmt").addEventListener("input", syncChips);
    document.querySelectorAll("[data-wit-amt]").forEach((b) => {
      b.addEventListener("click", () => {
        const val = Number(b.dataset.witAmt || 0);
        $("witAmt").value = val > 0 ? String(val) : "";
        syncChips();
      });
    });
    $("witMaxBtn").onclick = () => {
      $("witAmt").value = maxWithdrawable > 0 ? String(maxWithdrawable) : "";
      syncChips();
    };
    $("mClose").onclick = closeModal;
    $("witSubmitBtn").onclick = async () => {
      const amount = Number($("witAmt").value || 0);
      const upi = $("witUpi").value.trim();
      if (amount < min || amount > max) return toast(`Enter amount between ${rupee(min)} and ${rupee(max)}.`);
      if (amount > bal) return toast("Insufficient balance.");
      if (!upi.includes("@")) return toast("Enter a valid UPI ID.");
      $("witSubmitBtn").disabled = true;
      const { error } = await sb.rpc("request_withdraw", { p_amount: amount, p_upi: upi });
      if (error) {
        toast(friendlyErr(error));
        $("witSubmitBtn").disabled = false;
        return;
      }
      closeModal();
      toast("Withdrawal request submitted!");
      await refreshUserData();
    };
  }

  function openNotificationsModal() {
    const isAdmin = state.profile && state.profile.role === "admin";
    const canAskBrowser = isAdmin && typeof Notification !== "undefined" && Notification.permission === "default";
    const html = state.notifications.length
      ? state.notifications
          .map(
            (n) => `<div class="row-item">
              <div><b style="font-weight:${n.is_read ? 600 : 800};">${esc(n.message)}</b><small>${esc((n.created_at || "").slice(0, 16).replace("T", " "))}</small></div>
              ${n.is_read ? "" : '<span class="pulse-dot"></span>'}
            </div>`
          )
          .join("")
      : `<p style="font-size:13px;color:var(--muted);">You're all caught up!</p>`;
    showModal(`
      <div class="modal-hdr"><h3>Notifications</h3><button class="close-btn" id="mClose">✕</button></div>
      ${canAskBrowser ? `<button class="btn btn-gold" id="enableBrowserAlertsBtn" style="margin-bottom:10px;padding:10px;">🔔 Enable Deposit / Withdraw Alerts</button>` : ""}
      <div style="max-height:55vh;overflow-y:auto;">${html}</div>
      ${state.notifications.some((n) => !n.is_read) ? `<button class="btn btn-outline" id="markReadBtn" style="margin-top:12px;">Mark All Read</button>` : ""}
    `);
    $("mClose").onclick = closeModal;
    if ($("enableBrowserAlertsBtn")) {
      $("enableBrowserAlertsBtn").onclick = async () => {
        try {
          const perm = await Notification.requestPermission();
          toast(perm === "granted" ? "Browser alerts enabled!" : "Browser alerts blocked by browser settings.");
          if (perm === "granted") $("enableBrowserAlertsBtn").remove();
        } catch (_e) {
          toast("Notifications are not supported in this browser.");
        }
      };
    }
    if ($("markReadBtn")) {
      $("markReadBtn").onclick = async () => {
        await sb.rpc("mark_all_notifications_read");
        await refreshUserData();
        closeModal();
      };
    }
  }

  function maybeShowPromoPopup() {
    const c = state.appConfig;
    if (!c.popup_enabled || c.popup_mode === "manual") return;
    if (!c.popup_message && !c.popup_image_url && !c.popup_link_url) return;
    const key = `${state.user && state.user.id}|${c.popup_title}|${c.popup_message}|${c.popup_link_url}`;
    if (state.promoShownKey === key) return;
    state.promoShownKey = key;

    const img = safeUrl(c.popup_image_url);
    const link = safeUrl(c.popup_link_url);
    const label = c.popup_link_label || "Open Link";
    showModal(`
      <div class="modal-hdr"><h3>${esc(c.popup_title || "Announcement")}</h3><button class="close-btn" id="mClose">✕</button></div>
      ${
        img
          ? `<div class="promo-img-wrap" id="promoImgWrap"><img src="${esc(img)}" alt="Promo" />${link ? '<span class="tap-pill">Tap to open ↗</span>' : ""}</div>`
          : ""
      }
      ${c.popup_message ? `<p style="font-size:13.5px;color:var(--muted);line-height:1.5;margin-bottom:12px;">${esc(c.popup_message)}</p>` : ""}
      ${link ? `<a href="${esc(link)}" target="_blank" rel="noopener noreferrer" class="btn" style="text-decoration:none;margin-bottom:8px;">${esc(label)} ↗</a>` : ""}
      <button class="btn btn-outline" id="promoDoneBtn" type="button">Close</button>
    `);
    $("mClose").onclick = closeModal;
    $("promoDoneBtn").onclick = closeModal;
    if ($("promoImgWrap") && link) {
      $("promoImgWrap").onclick = () => window.open(link, "_blank", "noopener,noreferrer");
    }
  }

  // Squishy Scratch Card Canvas (never leaks reward range!)
  function initScratchCanvas() {
    const canvas = $("scratchCanvas");
    const stage = $("scratchStage");
    if (!canvas || !stage) return;
    const rect = stage.getBoundingClientRect();
    const w = Math.max(260, Math.round(rect.width || 340));
    const h = 220;
    canvas.width = w;
    canvas.height = h;
    const ctx = canvas.getContext("2d");
    const left = cardsLeft();

    if (left <= 0) {
      ctx.clearRect(0, 0, w, h);
      $("scratchPrizeText").textContent = "Come Back Tomorrow";
      $("scratchPrizeText").style.fontSize = "22px";
      $("scratchStatusSub").textContent = "No scratch cards left today";
      return;
    }
    state.scratchClaimed = false;
    $("scratchPrizeText").textContent = "?";
    $("scratchPrizeText").style.fontSize = "40px";
    $("scratchStatusSub").textContent = "Scratch smoothly to unlock your reward";

    const grad = ctx.createLinearGradient(0, 0, w, h);
    grad.addColorStop(0, "#cbd5e1");
    grad.addColorStop(0.5, "#f1f5f9");
    grad.addColorStop(1, "#94a3b8");
    ctx.globalCompositeOperation = "source-over";
    ctx.fillStyle = grad;
    ctx.fillRect(0, 0, w, h);
    ctx.fillStyle = "#334155";
    ctx.font = "800 18px -apple-system, sans-serif";
    ctx.textAlign = "center";
    ctx.fillText("SCRATCH HERE", w / 2, h / 2 - 4);
    ctx.font = "600 12px -apple-system, sans-serif";
    ctx.fillText("Slide smoothly to reveal", w / 2, h / 2 + 18);

    let down = false;
    let moved = 0;

    function scratchAt(clientX, clientY) {
      if (state.scratchClaimed || state.scratchBusy || cardsLeft() <= 0) return;
      const r = canvas.getBoundingClientRect();
      const x = ((clientX - r.left) / r.width) * w;
      const y = ((clientY - r.top) / r.height) * h;
      ctx.globalCompositeOperation = "destination-out";
      ctx.beginPath();
      ctx.arc(x, y, 26, 0, Math.PI * 2);
      ctx.fill();
      moved++;
      if (moved >= 18) claimScratchNow();
    }

    canvas.onpointerdown = (e) => {
      down = true;
      stage.classList.add("squish");
      canvas.setPointerCapture(e.pointerId);
      scratchAt(e.clientX, e.clientY);
    };
    canvas.onpointermove = (e) => {
      if (down) scratchAt(e.clientX, e.clientY);
    };
    canvas.onpointerup = () => {
      down = false;
      stage.classList.remove("squish");
    };
  }

  async function claimScratchNow() {
    if (state.scratchClaimed || state.scratchBusy || cardsLeft() <= 0) return;
    state.scratchBusy = true;
    try {
      const { data, error } = await sb.rpc("claim_scratch");
      if (error) {
        toast(friendlyErr(error));
        return;
      }
      state.scratchClaimed = true;
      const reward = Number((data && data.reward) || 0);
      const canvas = $("scratchCanvas");
      canvas.getContext("2d").clearRect(0, 0, canvas.width, canvas.height);
      $("scratchPrizeText").textContent = "+" + rupee(reward);
      $("scratchPrizeText").style.fontSize = "40px";
      $("scratchStatusSub").textContent = "Added to your wallet!";
      toast(`You won ${rupee(reward)}!`);
      await refreshUserData();
    } finally {
      state.scratchBusy = false;
    }
  }

  // Market / Live Trade Chart — synchronized identically with Android MarketPriceEngine.kt
  function seedPriceSeries() {
    const anchor = Math.max(1, Number(state.appConfig.trade_price || 100));
    const isManual = String(state.appConfig.trade_mode || "auto").toLowerCase() === "manual";
    if (isManual) {
      state.priceSeries = Array(MARKET_HISTORY_POINTS).fill(anchor);
      state.livePrice = anchor;
    } else {
      state.priceSeries = marketHistory(anchor, MARKET_HISTORY_POINTS);
      state.livePrice = state.priceSeries[state.priceSeries.length - 1];
    }
  }

  function renderMarketStats() {
    if (!state.priceSeries.length) seedPriceSeries();
    const series = state.priceSeries;
    const first = series[0];
    const curr = state.livePrice;
    const high = Math.max(...series);
    const low = Math.min(...series);
    const pct = first > 0 ? ((curr - first) / first) * 100 : 0;
    const isUp = curr >= first;

    const st = state.userState || {};
    const qtyHeld = Number(st.coin_qty || 0);
    const costHeld = Number(st.coin_cost || 0);
    const bal = Number(st.balance || 0);
    const pnl = qtyHeld > 0 ? qtyHeld * curr - costHeld : 0;
    const chartIsProfit = qtyHeld > 0 ? pnl >= 0 : isUp;

    $("marketPrice").textContent = "₹" + curr.toFixed(1);
    $("marketDelta").textContent = `${isUp ? "+" : "−"}${Math.abs(pct).toFixed(2)}%`;
    $("marketDelta").className = "status-pill " + (isUp ? "status-approved" : "status-rejected");
    if ($("marketHigh")) $("marketHigh").textContent = "₹" + high.toFixed(1);
    if ($("marketLow")) $("marketLow").textContent = "₹" + low.toFixed(1);
    if ($("marketOpen")) $("marketOpen").textContent = "₹" + first.toFixed(1);
    $("marketHoldings").textContent = String(qtyHeld);
    $("marketWallet").textContent = rupee(bal);
    if ($("marketPnl")) {
      $("marketPnl").textContent = (pnl >= 0 ? "+" : "−") + rupee(Math.abs(pnl));
      $("marketPnl").style.color = pnl >= 0 ? "var(--success)" : "var(--danger)";
    }
    if ($("chartBox")) $("chartBox").classList.toggle("loss", !chartIsProfit);
    if ($("chartLineBtn")) $("chartLineBtn").classList.toggle("active", !state.chartCandles);
    if ($("chartCandlesBtn")) $("chartCandlesBtn").classList.toggle("active", state.chartCandles);

    if ($("tradeQtyInput") && document.activeElement !== $("tradeQtyInput")) {
      $("tradeQtyInput").value = String(state.tradeQty);
    }
    const avgTxt = qtyHeld > 0 ? ` · Avg ₹${(costHeld / Math.max(1, qtyHeld)).toFixed(1)}` : "";
    $("tradeOrderTotal").textContent = `${state.tradeQty} coins ≈ ${rupee2(curr * state.tradeQty)}${avgTxt}`;
    drawTradeChart(chartIsProfit);
  }

  function drawTradeChart(isProfit) {
    const canvas = $("tradeChart");
    if (!canvas) return;
    const rect = canvas.parentElement.getBoundingClientRect();
    const w = Math.max(240, Math.round(rect.width || 360) - 8);
    const h = 188;
    canvas.width = w;
    canvas.height = h;
    const ctx = canvas.getContext("2d");
    ctx.clearRect(0, 0, w, h);

    const data = state.priceSeries;
    if (data.length < 2) return;
    const min = Math.min(...data) * 0.996;
    const max = Math.max(...data) * 1.004;
    const span = Math.max(0.01, max - min);
    const toY = (v) => h - 16 - ((v - min) / span) * (h - 32);

    // Subtle horizontal grid lines
    ctx.strokeStyle = state.dark ? "rgba(255,255,255,0.06)" : "rgba(15,23,42,0.06)";
    ctx.lineWidth = 1;
    for (let g = 1; g <= 3; g++) {
      const gy = (h / 4) * g;
      ctx.beginPath();
      ctx.moveTo(0, gy);
      ctx.lineTo(w, gy);
      ctx.stroke();
    }

    if (state.chartCandles) {
      const count = Math.min(24, data.length - 1);
      const startIdx = data.length - count - 1;
      const step = w / count;
      const bodyW = Math.max(4, step * 0.56);
      for (let i = 0; i < count; i++) {
        const open = data[startIdx + i];
        const close = data[startIdx + i + 1];
        const cHigh = Math.max(open, close) + span * 0.025;
        const cLow = Math.min(open, close) - span * 0.025;
        const x = i * step + step / 2;
        const bull = close >= open;
        const color = bull ? "#10b981" : "#ef4444";
        ctx.strokeStyle = color;
        ctx.lineWidth = 1.6;
        ctx.beginPath();
        ctx.moveTo(x, toY(cHigh));
        ctx.lineTo(x, toY(cLow));
        ctx.stroke();
        const top = Math.min(toY(open), toY(close));
        const bh = Math.max(3, Math.abs(toY(close) - toY(open)));
        ctx.fillStyle = color;
        ctx.fillRect(x - bodyW / 2, top, bodyW, bh);
      }
      return;
    }

    const stroke = isProfit ? "#10b981" : "#ef4444";
    ctx.beginPath();
    data.forEach((v, i) => {
      const x = (i / (data.length - 1)) * w;
      const y = toY(v);
      if (i === 0) ctx.moveTo(x, y);
      else ctx.lineTo(x, y);
    });
    ctx.strokeStyle = stroke;
    ctx.lineWidth = 3;
    ctx.lineJoin = "round";
    ctx.stroke();

    // Terminal glowing dot
    const lastX = w - 2;
    const lastY = toY(data[data.length - 1]);
    ctx.lineTo(w, h);
    ctx.lineTo(0, h);
    ctx.closePath();
    const g = ctx.createLinearGradient(0, 0, 0, h);
    g.addColorStop(0, isProfit ? "rgba(16,185,129,0.34)" : "rgba(239,68,68,0.30)");
    g.addColorStop(1, "rgba(0,0,0,0)");
    ctx.fillStyle = g;
    ctx.fill();

    ctx.beginPath();
    ctx.arc(lastX, lastY, 4.5, 0, Math.PI * 2);
    ctx.fillStyle = "#fff";
    ctx.fill();
    ctx.strokeStyle = stroke;
    ctx.lineWidth = 2.5;
    ctx.stroke();
  }

  function startMarketChart() {
    seedPriceSeries();
    renderMarketStats();
    stopMarketChart();
    state.tradeTickCount = 0;
    state.tradeTimer = setInterval(async () => {
      state.tradeTickCount++;
      const isManual = String(state.appConfig.trade_mode || "auto").toLowerCase() === "manual";
      if (sb && (isManual || state.tradeTickCount % 4 === 0)) {
        try {
          const { data } = await sb.from("app_config").select("trade_price,trade_mode").eq("id", 1).maybeSingle();
          if (data) {
            state.appConfig.trade_price = data.trade_price;
            state.appConfig.trade_mode = data.trade_mode;
          }
        } catch (_e) {}
      }
      seedPriceSeries();
      if (state.currentView === "market") renderMarketStats();
    }, MARKET_TICK_MS);
  }
  function stopMarketChart() {
    if (state.tradeTimer) {
      clearInterval(state.tradeTimer);
      state.tradeTimer = null;
    }
  }

  async function executeTrade(isBuy) {
    const qty = state.tradeQty;
    const price = Number(state.livePrice || state.appConfig.trade_price || 100);
    const btn = isBuy ? $("buyCoinBtn") : $("sellCoinBtn");
    btn.disabled = true;
    try {
      let res = await sb.rpc("trade_coin_v2", { p_buy: isBuy, p_qty: qty, p_market_price: price });
      if (res.error) res = await sb.rpc("trade_coin", { p_buy: isBuy, p_qty: qty });
      if (res.error) {
        toast(friendlyErr(res.error));
        return;
      }
      toast(`${isBuy ? "Bought" : "Sold"} ${qty} at ${rupee2(price)}!`);
      await refreshUserData();
    } finally {
      btn.disabled = false;
    }
  }

  async function loadPublicConfig() {
    if (!sb) return;
    const { data } = await sb.from("app_config").select("*").eq("id", 1).maybeSingle();
    if (data) {
      state.appConfig = Object.assign({}, state.appConfig, data);
      if (!state.priceSeries.length) seedPriceSeries();
    }
    applyThemeNow();
    setBrandLogos();
  }

  async function refreshUserData() {
    if (!sb || !state.user) return;
    const uid = state.user.id;

    const [accrueR, cfgR, plansR, profR, stR, apR, depR, witR, ledR, refR, notifR] = await Promise.all([
      sb.rpc("accrue_my_plan_earnings").then((r) => r, () => ({ data: null })),
      sb.from("app_config").select("*").eq("id", 1).maybeSingle(),
      sb.from("plans").select("*").order("sort_order", { ascending: true }).order("amount", { ascending: true }),
      sb.from("profiles").select("*").eq("id", uid).maybeSingle(),
      sb.from("user_state").select("*").eq("user_id", uid).maybeSingle(),
      sb.from("user_plans").select("*").eq("user_id", uid).order("started_at", { ascending: false }),
      sb.from("deposits").select("*").eq("user_id", uid).order("created_at", { ascending: false }),
      sb.from("withdrawals").select("*").eq("user_id", uid).order("created_at", { ascending: false }),
      sb.from("ledger").select("*").eq("user_id", uid).order("created_at", { ascending: false }).limit(100),
      sb.rpc("get_my_referrals"),
      sb.from("notifications").select("*").eq("user_id", uid).order("created_at", { ascending: false }).limit(50),
    ]);

    const credited = Number((accrueR && accrueR.data && accrueR.data.credited) || 0);
    let finalStR = stR;
    let finalApR = apR;
    let finalLedR = ledR;
    let finalNotifR = notifR;
    if (credited > 0) {
      [finalStR, finalApR, finalLedR, finalNotifR] = await Promise.all([
        sb.from("user_state").select("*").eq("user_id", uid).maybeSingle(),
        sb.from("user_plans").select("*").eq("user_id", uid).order("started_at", { ascending: false }),
        sb.from("ledger").select("*").eq("user_id", uid).order("created_at", { ascending: false }).limit(100),
        sb.from("notifications").select("*").eq("user_id", uid).order("created_at", { ascending: false }).limit(50),
      ]);
    }

    if (cfgR.data) state.appConfig = Object.assign({}, state.appConfig, cfgR.data);
    state.catalogPlans = plansR.data || [];
    state.profile = profR.data || { id: uid, email: state.user.email };
    state.userState = finalStR.data || { balance: 0, coin_qty: 0 };
    state.activePlans = finalApR.data || [];
    state.deposits = depR.data || [];
    state.withdrawals = witR.data || [];
    state.ledger = finalLedR.data || [];
    state.referrals = refR.data || [];
    state.notifications = finalNotifR.data || [];
    let newAdminAlerts = [];
    if (state.seenNotifsSeededFor !== uid) {
      state.seenNotifIds = new Set(state.notifications.map((n) => n.id));
      state.seenNotifsSeededFor = uid;
    } else {
      newAdminAlerts = state.notifications.filter((n) => !n.is_read && !state.seenNotifIds.has(n.id));
      state.notifications.forEach((n) => state.seenNotifIds.add(n.id));
    }

    applyThemeNow();
    setBrandLogos();
    renderHomeAndStats();
    maybeShowPromoPopup();
    if (state.profile && state.profile.role === "admin") {
      if (newAdminAlerts.length) {
        const latest = newAdminAlerts[0];
        toast(latest.message);
        playAdminChime();
        if (typeof Notification !== "undefined" && Notification.permission === "granted") {
          const title = /withdrawal/i.test(latest.message)
            ? "New Withdrawal Request"
            : /online deposit.*update/i.test(latest.message)
              ? "Online Deposit Update"
              : /deposit/i.test(latest.message)
                ? "New Deposit Request"
                : "Coimax Admin Alert";
          try { new Notification(title, { body: latest.message }); } catch (_e) {}
        }
      }
      startAdminAlertPoller();
    } else {
      stopAdminAlertPoller();
    }
  }

  function playAdminChime() {
    try {
      const Ctx = window.AudioContext || window.webkitAudioContext;
      if (!Ctx) return;
      const ctx = new Ctx();
      const osc = ctx.createOscillator();
      const gain = ctx.createGain();
      osc.type = "sine";
      osc.frequency.value = 880;
      gain.gain.value = 0.08;
      osc.connect(gain);
      gain.connect(ctx.destination);
      osc.start();
      setTimeout(() => { osc.stop(); ctx.close(); }, 180);
    } catch (_e) {}
  }

  function startAdminAlertPoller() {
    if (state.adminAlertTimer || !sb) return;
    state.adminAlertTimer = setInterval(async () => {
      if (!state.user || !state.profile || state.profile.role !== "admin") return;
      try {
        const uid = state.user.id;
        const { data } = await sb
          .from("notifications")
          .select("*")
          .eq("user_id", uid)
          .order("created_at", { ascending: false })
          .limit(50);
        const list = data || [];
        if (state.seenNotifsSeededFor !== uid) {
          state.seenNotifIds = new Set(list.map((n) => n.id));
          state.seenNotifsSeededFor = uid;
          state.notifications = list;
          return;
        }
        const incoming = list.filter((n) => !n.is_read && !state.seenNotifIds.has(n.id));
        list.forEach((n) => state.seenNotifIds.add(n.id));
        state.notifications = list;
        if (incoming.length) {
          renderHomeAndStats();
          const latest = incoming[0];
          toast(latest.message);
          playAdminChime();
          if (typeof Notification !== "undefined" && Notification.permission === "granted") {
            const title = /withdrawal/i.test(latest.message)
              ? "New Withdrawal Request"
              : /online deposit.*update/i.test(latest.message)
                ? "Online Deposit Update"
                : /deposit/i.test(latest.message)
                  ? "New Deposit Request"
                  : "Coimax Admin Alert";
            try { new Notification(title, { body: latest.message }); } catch (_e) {}
          }
        }
      } catch (_e) {}
    }, 5000);
  }

  function stopAdminAlertPoller() {
    if (state.adminAlertTimer) {
      clearInterval(state.adminAlertTimer);
      state.adminAlertTimer = null;
    }
    state.seenNotifIds = new Set();
    state.seenNotifsSeededFor = null;
  }

  function showAuthenticated() {
    $("splashView").classList.add("hidden");
    $("authView").classList.add("hidden");
    $("mainApp").classList.remove("hidden");
    switchView("home");
  }
  function showAuth() {
    $("splashView").classList.add("hidden");
    $("mainApp").classList.add("hidden");
    $("authView").classList.remove("hidden");
    stopMarketChart();
    stopAdminAlertPoller();
  }

  // Event bindings
  document.querySelectorAll('[data-action="toggle-theme"]').forEach((btn) => {
    btn.addEventListener("click", () => {
      state.dark = !state.dark;
      localStorage.setItem("coimax_dark", state.dark ? "1" : "0");
      applyThemeNow();
      if (state.currentView === "market") renderMarketStats();
    });
  });

  document.querySelectorAll("[data-tab]").forEach((btn) => {
    btn.addEventListener("click", () => switchView(btn.dataset.tab));
  });
  document.querySelectorAll("[data-open]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const target = btn.dataset.open;
      if (target === "deposit") openDepositModal();
      else if (target === "withdraw") openWithdrawModal();
      else if (target === "market" || target === "history") switchView(target);
    });
  });
  document.querySelectorAll("[data-plan-filter]").forEach((btn) => {
    btn.addEventListener("click", () => {
      state.planFilter = btn.dataset.planFilter;
      document.querySelectorAll("[data-plan-filter]").forEach((b) => b.classList.toggle("active", b === btn));
      renderPlans();
    });
  });

  $("hideBalBtn").onclick = () => {
    state.hideBal = !state.hideBal;
    $("homeBalance").classList.toggle("blurred", state.hideBal);
    $("balVeil").classList.toggle("hidden", !state.hideBal);
  };
  $("notifOpenBtn").onclick = openNotificationsModal;
  $("scratchResetBtn").onclick = () => {
    if (cardsLeft() <= 0) toast("No scratch cards left today.");
    else if (!state.scratchClaimed) claimScratchNow();
    else initScratchCanvas();
  };
  $("copyRefCodeBtn").onclick = () => {
    const code = (state.profile && state.profile.referral_code) || "";
    if (code) {
      navigator.clipboard.writeText(code);
      toast("Referral code copied!");
    }
  };
  $("copyRefLinkBtn").onclick = () => {
    const code = (state.profile && state.profile.referral_code) || "";
    if (code) {
      const url = `${window.location.origin}${window.location.pathname}?ref=${encodeURIComponent(code)}`;
      navigator.clipboard.writeText(url);
      toast("Invite link copied!");
    }
  };
  $("saveUpiBtn").onclick = async () => {
    const upi = $("profileUpiInput").value.trim();
    if (!upi.includes("@")) return toast("Enter a valid UPI ID.");
    const { error } = await sb.from("profiles").update({ saved_upi: upi }).eq("id", state.user.id);
    if (error) return toast(friendlyErr(error));
    state.profile.saved_upi = upi;
    toast("UPI ID saved!");
  };
  $("qtyMinusBtn").onclick = () => {
    state.tradeQty = Math.max(1, state.tradeQty - 1);
    renderMarketStats();
  };
  $("qtyPlusBtn").onclick = () => {
    state.tradeQty = Math.min(10000, state.tradeQty + 1);
    renderMarketStats();
  };
  if ($("tradeQtyInput")) {
    $("tradeQtyInput").addEventListener("input", () => {
      const v = Math.floor(Number($("tradeQtyInput").value || 1));
      state.tradeQty = Math.min(10000, Math.max(1, isNaN(v) ? 1 : v));
      renderMarketStats();
    });
  }
  document.querySelectorAll("[data-qty]").forEach((btn) => {
    btn.addEventListener("click", () => {
      const q = btn.dataset.qty;
      if (q === "max") {
        const bal = Number((state.userState && state.userState.balance) || 0);
        const held = Number((state.userState && state.userState.coin_qty) || 0);
        const affordable = Math.floor(bal / Math.max(1, state.livePrice));
        state.tradeQty = Math.max(1, affordable > 0 ? affordable : held);
      } else {
        state.tradeQty = Math.max(1, Number(q));
      }
      if ($("tradeQtyInput")) $("tradeQtyInput").value = String(state.tradeQty);
      renderMarketStats();
    });
  });
  if ($("chartLineBtn")) $("chartLineBtn").onclick = () => { state.chartCandles = false; renderMarketStats(); };
  if ($("chartCandlesBtn")) $("chartCandlesBtn").onclick = () => { state.chartCandles = true; renderMarketStats(); };
  ["authApkLink", "profileApkLink"].forEach((id) => {
    if ($(id)) $(id).addEventListener("click", () => toast("Downloading latest Coimax.apk…"));
  });
  $("buyCoinBtn").onclick = () => executeTrade(true);
  $("sellCoinBtn").onclick = () => executeTrade(false);
  $("logoutBtn").onclick = async () => {
    if (sb) await sb.auth.signOut();
    state.user = null;
    state.promoShownKey = "";
    showAuth();
  };

  $("tabLoginBtn").onclick = () => setAuthMode("login");
  $("tabSignupBtn").onclick = () => setAuthMode("signup");
  $("forgotBtn").onclick = async () => {
    if (!sb) return showAuthMsg("Website is not connected yet. Check web/config.js.", false);
    const email = $("authEmail").value.trim().toLowerCase();
    if (!email.includes("@")) return showAuthMsg("Enter your email address first, then tap Forgot Password.", false);
    const { error } = await sb.auth.resetPasswordForEmail(email);
    if (error) return showAuthMsg(friendlyErr(error), false);
    showAuthMsg("Password reset email sent! Check your inbox.", true);
  };

  $("authForm").addEventListener("submit", async (e) => {
    e.preventDefault();
    if (!sb) return showAuthMsg("Website is not connected yet. Add Supabase URL & public anon key in web/config.js.", false);
    const email = $("authEmail").value.trim().toLowerCase();
    const password = $("authPass").value;
    const name = $("authName").value.trim();
    const refCode = $("authRef").value.trim().toUpperCase();
    $("authSubmitBtn").disabled = true;
    try {
      if (state.authMode === "signup") {
        if (name.length < 2) return showAuthMsg("Please enter your full name.", false);
        const { data, error } = await sb.auth.signUp({
          email,
          password,
          options: { data: { name, ...(refCode ? { ref_code: refCode } : {}) } },
        });
        if (error) return showAuthMsg(friendlyErr(error), false);
        if (data.session && data.user) {
          state.user = data.user;
          await refreshUserData();
          showAuthenticated();
        } else {
          state.pendingOtpEmail = email;
          state.pendingOtpType = "signup";
          $("otpWrap").classList.remove("hidden");
          showAuthMsg("Account created! Enter the 6-digit OTP sent to your email.", true);
        }
      } else {
        const { data, error } = await sb.auth.signInWithPassword({ email, password });
        if (error) return showAuthMsg(friendlyErr(error), false);
        if (data.user) {
          state.user = data.user;
          await refreshUserData();
          showAuthenticated();
        }
      }
    } finally {
      $("authSubmitBtn").disabled = false;
    }
  });

  $("otpVerifyBtn").onclick = async () => {
    const token = $("otpInput").value.trim();
    if (!token) return showAuthMsg("Enter the OTP code.", false);
    const { data, error } = await sb.auth.verifyOtp({ email: state.pendingOtpEmail, token, type: state.pendingOtpType });
    if (error) return showAuthMsg(friendlyErr(error), false);
    if (data.user) {
      state.user = data.user;
      await refreshUserData();
      showAuthenticated();
    }
  };

  // Boot
  (async function init() {
    applyThemeNow();
    setBrandLogos();
    const refParam = new URLSearchParams(window.location.search).get("ref");
    if (refParam) {
      const clean = refParam.trim().toUpperCase();
      $("authRef").value = clean;
      setAuthMode("signup");
      $("refBanner").textContent = `Invited with referral code ${clean}. Sign up to link your account!`;
    }
    if ("serviceWorker" in navigator) {
      navigator.serviceWorker.register("./sw.js").catch(() => {});
    }
    if (!sb) {
      $("setupNotice").classList.remove("hidden");
      showAuth();
      return;
    }
    const [, sessionRes] = await Promise.all([
      loadPublicConfig().catch(() => {}),
      sb.auth.getSession(),
    ]);
    const data = sessionRes && sessionRes.data;
    if (data && data.session && data.session.user) {
      state.user = data.session.user;
      await refreshUserData();
      showAuthenticated();
    } else {
      showAuth();
    }
  })();
})();
