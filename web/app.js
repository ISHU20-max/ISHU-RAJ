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
    livePrice: 100,
    priceSeries: [],
    tradeTimer: null,
    scratchClaimed: false,
    scratchBusy: false,
    promoShownKey: "",
    pendingOtpEmail: "",
    pendingOtpType: "signup",
  };

  const $ = (id) => document.getElementById(id);
  const esc = (v) =>
    String(v == null ? "" : v).replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
  const safeUrl = (u) => {
    const s = String(u || "").trim();
    return /^https?:\/\//i.test(s) ? s : "";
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
        <div style="display:flex;align-items:center;gap:6px;flex-wrap:wrap;">
          <span class="plan-name">${esc(p.name)} Plan</span>
          <span class="tag-pill ${isVip ? "vip" : ""}">${isVip ? "VIP" : "INVEST"}</span>
        </div>
        <span class="tag-pill">${active ? "ACTIVE" : formatDuration(p)}</span>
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
    const upi = state.appConfig.upi_id || "";
    const min = Number(state.appConfig.min_dep || 100);
    const max = Number(state.appConfig.max_dep || 1000000);
    showModal(`
      <div class="modal-hdr"><h3>Deposit Funds</h3><button class="close-btn" id="mClose">✕</button></div>
      <p style="font-size:12.5px;color:var(--muted);margin-bottom:10px;">Send payment via UPI to the ID below, then submit your 12-digit UTR.</p>
      <div style="display:flex;justify-content:space-between;align-items:center;background:var(--input-bg);padding:11px 12px;border-radius:12px;margin-bottom:12px;">
        <b style="font-size:13.5px;word-break:break-all;">${esc(upi || "Ask admin for UPI")}</b>
        <button class="link-btn" type="button" id="copyUpiBtn">Copy</button>
      </div>
      <div class="field"><label>Amount (${rupee(min)} – ${rupee(max)})</label><input id="depAmt" type="number" min="${min}" max="${max}" placeholder="e.g. 500" /></div>
      <div class="field"><label>UTR / Reference ID</label><input id="depUtr" type="text" placeholder="Enter transaction UTR" /></div>
      <button class="btn btn-success" id="depSubmitBtn" type="button">Submit Deposit Request</button>
    `);
    $("mClose").onclick = closeModal;
    $("copyUpiBtn").onclick = () => {
      if (upi) {
        navigator.clipboard.writeText(upi);
        toast("UPI ID copied!");
      }
    };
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
    const saved = (state.profile && state.profile.saved_upi) || "";
    showModal(`
      <div class="modal-hdr"><h3>Withdraw Funds</h3><button class="close-btn" id="mClose">✕</button></div>
      <p style="font-size:12.5px;color:var(--muted);margin-bottom:10px;">Available Balance: <b>${rupee(bal)}</b></p>
      <div class="field"><label>Amount (${rupee(min)} – ${rupee(max)})</label><input id="witAmt" type="number" min="${min}" max="${max}" placeholder="e.g. 500" /></div>
      <div class="field"><label>Your UPI ID</label><input id="witUpi" type="text" value="${esc(saved)}" placeholder="yourname@upi" /></div>
      <button class="btn" id="witSubmitBtn" type="button">Request Withdrawal</button>
    `);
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
      <div style="max-height:55vh;overflow-y:auto;">${html}</div>
      ${state.notifications.some((n) => !n.is_read) ? `<button class="btn btn-outline" id="markReadBtn" style="margin-top:12px;">Mark All Read</button>` : ""}
    `);
    $("mClose").onclick = closeModal;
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

  // Market / Live Trade Chart (Green Profit / Red Loss)
  function seedPriceSeries() {
    const base = Number(state.appConfig.trade_price || 100);
    state.livePrice = base;
    state.priceSeries = [];
    let p = base;
    for (let i = 0; i < 28; i++) {
      p = Math.max(10, p * (1 + (Math.random() - 0.49) * 0.015));
      state.priceSeries.push(Number(p.toFixed(2)));
    }
    state.livePrice = state.priceSeries[state.priceSeries.length - 1];
  }

  function renderMarketStats() {
    if (!state.priceSeries.length) return;
    const first = state.priceSeries[0];
    const curr = state.livePrice;
    const pct = first > 0 ? ((curr - first) / first) * 100 : 0;
    const isProfit = curr >= first;
    $("marketPrice").textContent = rupee2(curr);
    $("marketPrice").style.color = isProfit ? "var(--success)" : "var(--danger)";
    $("marketDelta").textContent = `${isProfit ? "+" : ""}${pct.toFixed(2)}%`;
    $("marketDelta").className = "status-pill " + (isProfit ? "status-approved" : "status-rejected");
    $("marketHoldings").textContent = String((state.userState && state.userState.coin_qty) || 0);
    $("marketWallet").textContent = rupee((state.userState && state.userState.balance) || 0);
    $("tradeQtyVal").textContent = String(state.tradeQty);
    $("tradeOrderTotal").textContent = `Total: ${rupee2(curr * state.tradeQty)}`;
    drawTradeChart(isProfit);
  }

  function drawTradeChart(isProfit) {
    const canvas = $("tradeChart");
    if (!canvas) return;
    const rect = canvas.parentElement.getBoundingClientRect();
    const w = Math.max(240, Math.round(rect.width || 360));
    const h = 190;
    canvas.width = w;
    canvas.height = h;
    const ctx = canvas.getContext("2d");
    ctx.clearRect(0, 0, w, h);

    const data = state.priceSeries;
    if (data.length < 2) return;
    const min = Math.min(...data) * 0.996;
    const max = Math.max(...data) * 1.004;
    const span = Math.max(0.01, max - min);
    const stroke = isProfit ? "#10b981" : "#ef4444";

    ctx.beginPath();
    data.forEach((v, i) => {
      const x = (i / (data.length - 1)) * w;
      const y = h - 18 - ((v - min) / span) * (h - 36);
      if (i === 0) ctx.moveTo(x, y);
      else ctx.lineTo(x, y);
    });
    ctx.strokeStyle = stroke;
    ctx.lineWidth = 3;
    ctx.lineJoin = "round";
    ctx.stroke();

    ctx.lineTo(w, h);
    ctx.lineTo(0, h);
    ctx.closePath();
    const g = ctx.createLinearGradient(0, 0, 0, h);
    g.addColorStop(0, isProfit ? "rgba(16,185,129,0.34)" : "rgba(239,68,68,0.34)");
    g.addColorStop(1, "rgba(0,0,0,0)");
    ctx.fillStyle = g;
    ctx.fill();
  }

  function startMarketChart() {
    if (!state.priceSeries.length) seedPriceSeries();
    renderMarketStats();
    stopMarketChart();
    if (String(state.appConfig.trade_mode || "auto").toLowerCase() !== "manual") {
      state.tradeTimer = setInterval(() => {
        const next = Math.max(10, state.livePrice * (1 + (Math.random() - 0.495) * 0.016));
        state.livePrice = Number(next.toFixed(2));
        state.priceSeries.push(state.livePrice);
        if (state.priceSeries.length > 32) state.priceSeries.shift();
        if (state.currentView === "market") renderMarketStats();
      }, 2200);
    }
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
    await sb.rpc("accrue_my_plan_earnings").then(() => {}).catch(() => {});

    const [cfgR, plansR, profR, stR, apR, depR, witR, ledR, refR, notifR] = await Promise.all([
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

    if (cfgR.data) state.appConfig = Object.assign({}, state.appConfig, cfgR.data);
    state.catalogPlans = plansR.data || [];
    state.profile = profR.data || { id: uid, email: state.user.email };
    state.userState = stR.data || { balance: 0, coin_qty: 0 };
    state.activePlans = apR.data || [];
    state.deposits = depR.data || [];
    state.withdrawals = witR.data || [];
    state.ledger = ledR.data || [];
    state.referrals = refR.data || [];
    state.notifications = notifR.data || [];

    applyThemeNow();
    setBrandLogos();
    renderHomeAndStats();
    maybeShowPromoPopup();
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
    state.tradeQty = Math.min(1000, state.tradeQty + 1);
    renderMarketStats();
  };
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
    await loadPublicConfig();
    const { data } = await sb.auth.getSession();
    if (data && data.session && data.session.user) {
      state.user = data.session.user;
      await refreshUserData();
      showAuthenticated();
    } else {
      showAuth();
    }
  })();
})();
