package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CoimaxDatabase
import com.example.data.local.SessionPreferences
import com.example.data.model.ActivePlan
import com.example.data.model.AdminOverview
import com.example.data.model.AdminUserSummary
import com.example.data.model.AppConfig
import com.example.data.model.AuthStep
import com.example.data.model.BackendMode
import com.example.data.model.DepositRequest
import com.example.data.model.GatewayConfigStatus
import com.example.data.model.LedgerEntry
import com.example.data.model.NotificationItem
import com.example.data.model.PlanCatalog
import com.example.data.model.PlanCategory
import com.example.data.model.PlanSpec
import com.example.data.model.ReferralEntry
import com.example.data.model.RichPopupState
import com.example.data.model.UserProfile
import com.example.data.model.WithdrawRequest
import com.example.data.remote.ImageUploadHelper
import com.example.data.remote.ImageUploadResult
import com.example.data.remote.SupabaseClient
import com.example.data.repository.CoimaxErrorSanitizer
import com.example.data.repository.CoimaxRepository
import com.google.firebase.messaging.FirebaseMessaging
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CoimaxUiState(
  val isBootstrapping: Boolean = true,
  val isBusy: Boolean = false,
  val isRefreshing: Boolean = false,
  val backendMode: BackendMode = BackendMode.LOCAL_PREVIEW,
  val supabaseUrlDisplay: String = "",
  val config: AppConfig = AppConfig(),
  val catalogPlans: List<PlanSpec> = PlanCatalog.plans,
  val user: UserProfile? = null,
  val hideBalance: Boolean = false,
  val darkMode: Boolean = false,
  val rememberMe: Boolean = true,
  val activePlans: List<ActivePlan> = emptyList(),
  val referrals: List<ReferralEntry> = emptyList(),
  val deposits: List<DepositRequest> = emptyList(),
  val withdrawals: List<WithdrawRequest> = emptyList(),
  val ledger: List<LedgerEntry> = emptyList(),
  val notifications: List<NotificationItem> = emptyList(),
  // Live trade price history & mode
  val isAutoTradeMode: Boolean = true,
  val currentPrice: Double = 100.0,
  val priceHistory: List<Double> = List(42) { 100.0 },
  // Auth flow state
  val authStep: AuthStep = AuthStep.Login,
  val authError: String = "",
  val authInfo: String = "",
  // Admin state
  val adminNeedsSetup: Boolean = false,
  val isAdminUnlocked: Boolean = false,
  val adminError: String = "",
  val adminOverview: AdminOverview = AdminOverview(),
  val adminUsers: List<AdminUserSummary> = emptyList(),
  val adminDeposits: List<DepositRequest> = emptyList(),
  val adminWithdrawals: List<WithdrawRequest> = emptyList(),
  val gatewayConfig: GatewayConfigStatus = GatewayConfigStatus(),
  val gatewayError: String = "",
  val savedGatewayPhone: String = "",
  // Transient banner / rich modal popup
  val snackMessage: String? = null,
  val richPopup: RichPopupState? = null,
) {
  val unreadNotificationsCount: Int
    get() = notifications.count { !it.isRead }

  val availableScratchCards: Int
    get() {
      val u = user ?: return 0
      val today = CoimaxFormat.todayKeyIst()
      val hasDaily = u.scratchDay != today
      return u.scratchExtra + if (hasDaily) 1 else 0
    }

  val nextScratchReward: Int
    get() {
      val u = user ?: return 50
      val today = CoimaxFormat.todayKeyIst()
      val usedToday = if (u.scratchDay == today) u.scratchUsedToday else 0
      return if (usedToday == 0) 50 else 49
    }

  val totalPnL: Double
    get() {
      val u = user ?: return 0.0
      return u.coinQty * currentPrice - u.coinCost
    }
}

class CoimaxViewModel(application: Application) : AndroidViewModel(application) {
  private val db = CoimaxDatabase.getInstance(application)
  private val prefs = SessionPreferences(application)
  private val supabaseClient = SupabaseClient(prefs)
  private val repo = CoimaxRepository(db.coimaxDao(), prefs, supabaseClient)

  private val _uiState =
    MutableStateFlow(
      CoimaxUiState(
        backendMode = repo.backendMode,
        supabaseUrlDisplay = repo.supabaseUrlDisplay,
      )
    )
  val uiState: StateFlow<CoimaxUiState> = _uiState.asStateFlow()

  @Volatile private var claimingScratch = false
  private val seenNotifIds = HashSet<String>()
  private var seenNotifSeededForUser: String? = null

  init {
    bootstrap()
    startPriceTicker()
    startAdminAlertPoller()
  }

  private fun bootstrap() {
    viewModelScope.launch {
      val cfg = repo.getConfig()
      val plans = repo.getCatalogPlans(includeInactive = true)
      val hide = repo.getHideBalance()
      val dark = prefs.getDarkMode()
      val remember = repo.getRememberMe()
      val userId = repo.restoreSessionUserId()
      val needsAdminSetup =
        if (repo.backendMode == BackendMode.LOCAL_PREVIEW) !repo.hasLocalAdminPasscode() else false

      val loadedAnchor = cfg.tradePrice.coerceIn(1.0, 10_000_000.0)
      val autoMode = cfg.tradeMode != "manual"
      val initialHistory =
        if (autoMode) MarketPriceEngine.history(loadedAnchor, 42)
        else List(42) { loadedAnchor }
      val loadedPrice = initialHistory.last()

      _uiState.update {
        it.copy(
          config = cfg,
          catalogPlans = plans,
          hideBalance = hide,
          darkMode = dark,
          rememberMe = remember,
          isAutoTradeMode = autoMode,
          currentPrice = loadedPrice,
          priceHistory = initialHistory,
          adminNeedsSetup = needsAdminSetup,
        )
      }

      if (userId != null) {
        runCatching { refreshAllForUser(userId) }
          .onFailure { e ->
            val msg = e.message.orEmpty()
            val isAuthError =
              (e is retrofit2.HttpException && (e.code() == 401 || e.code() == 403)) ||
                msg.contains("Profile not found", ignoreCase = true) ||
                msg.contains("Local user missing", ignoreCase = true) ||
                msg.contains("JWT", ignoreCase = true)
            if (isAuthError) {
              prefs.clearSession()
            } else {
              _uiState.update { it.copy(snackMessage = "Offline or network slow. Pull down to retry.") }
            }
          }
      }
      _uiState.update { it.copy(isBootstrapping = false) }
    }
  }

  private fun startPriceTicker() {
    viewModelScope.launch {
      var lastDay = CoimaxFormat.todayKeyIst()
      var tickCount = 0
      while (true) {
        delay(MarketPriceEngine.TICK_MS)
        tickCount++
        val state = _uiState.value
        val activeUser = state.user ?: continue
        val today = CoimaxFormat.todayKeyIst()
        if (today != lastDay) {
          lastDay = today
          runCatching { refreshAllForUser(activeUser.id) }
        }
        // Pull fresh app_config periodically so admin trade_price / trade_mode updates sync live
        var latestConfig = state.config
        if (state.backendMode == BackendMode.SUPABASE_LIVE && (!state.isAutoTradeMode || tickCount % 4 == 0)) {
          runCatching {
            val cfg = repo.getConfig()
            latestConfig = cfg
          }
        }
        val autoMode = latestConfig.tradeMode != "manual" && state.isAutoTradeMode
        if (!autoMode) {
          val fixed = latestConfig.tradePrice.coerceAtLeast(1.0)
          _uiState.update { st ->
            st.copy(
              config = latestConfig,
              currentPrice = fixed,
              priceHistory = (st.priceHistory + fixed).takeLast(MarketPriceEngine.HISTORY_POINTS),
            )
          }
        } else {
          // Deterministic shared market tick synchronized identically with web/app.js
          val anchor = latestConfig.tradePrice.coerceAtLeast(1.0)
          val syncedHistory = MarketPriceEngine.history(anchor, MarketPriceEngine.HISTORY_POINTS)
          val syncedPrice = syncedHistory.last()
          _uiState.update { st ->
            st.copy(
              config = latestConfig,
              currentPrice = syncedPrice,
              priceHistory = syncedHistory,
            )
          }
        }
      }
    }
  }

  private suspend fun refreshAllForUser(userId: String) {
    val cfg = repo.getConfig()
    val plansCatalog = repo.getCatalogPlans(includeInactive = true)
    val profile = repo.loadUserProfile(userId)
    val plans = repo.getActivePlans(userId)
    val refs = repo.getMyReferrals(userId)
    val deps = repo.getUserDeposits(userId)
    val wits = repo.getUserWithdrawals(userId)
    val ledger = repo.getUserLedger(userId)
    val notifs = repo.getUserNotifications(userId)
    val gwPhone = repo.getSavedGatewayPhone(userId)
    val newlySeen =
      if (seenNotifSeededForUser != userId) {
        seenNotifIds.clear()
        seenNotifIds.addAll(notifs.map { it.id })
        seenNotifSeededForUser = userId
        emptyList()
      } else {
        notifs.filter { !it.isRead && seenNotifIds.add(it.id) }.also {
          seenNotifIds.addAll(notifs.map { n -> n.id })
        }
      }
    val isLiveAdmin =
      profile.role.equals("admin", ignoreCase = true) && repo.backendMode == BackendMode.SUPABASE_LIVE
    _uiState.update {
      it.copy(
        config = cfg,
        catalogPlans = plansCatalog,
        user = profile,
        activePlans = plans,
        referrals = refs,
        deposits = deps,
        withdrawals = wits,
        ledger = ledger,
        notifications = notifs,
        savedGatewayPhone = gwPhone,
        snackMessage = if (isLiveAdmin && newlySeen.isNotEmpty()) newlySeen.first().message else it.snackMessage,
      )
    }
    if (isLiveAdmin && newlySeen.isNotEmpty()) {
      fireAdminAlertBanners(newlySeen)
    }
    if (isLiveAdmin) {
      syncAdminFcmTokenIfNeeded()
    }
  }

  private fun fireAdminAlertBanners(incoming: List<NotificationItem>) {
    val appCtx = getApplication<Application>()
    incoming.take(3).forEach { n ->
      val title =
        when {
          n.message.contains("Withdrawal", ignoreCase = true) -> "New Withdrawal Request"
          n.message.contains("Deposit", ignoreCase = true) -> "New Deposit Request"
          else -> "Coimax Admin Alert"
        }
      AdminAlertHelper.showAlert(appCtx, n.id, title, n.message)
    }
  }

  private fun syncAdminFcmTokenIfNeeded() {
    runCatching {
      FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
        val clean = token.orEmpty().trim()
        if (clean.length >= 20) {
          viewModelScope.launch {
            repo.registerAdminPushToken(clean)
          }
        }
      }
    }
  }

  private fun startAdminAlertPoller() {
    viewModelScope.launch {
      while (true) {
        delay(10_000L)
        val state = _uiState.value
        val activeUser = state.user ?: continue
        if (state.backendMode != BackendMode.SUPABASE_LIVE) continue
        if (!activeUser.role.equals("admin", ignoreCase = true)) continue
        runCatching {
          val fresh = repo.getUserNotifications(activeUser.id)
          if (seenNotifSeededForUser != activeUser.id) {
            seenNotifIds.clear()
            seenNotifIds.addAll(fresh.map { it.id })
            seenNotifSeededForUser = activeUser.id
            _uiState.update { it.copy(notifications = fresh) }
            return@runCatching
          }
          val incoming = fresh.filter { !it.isRead && seenNotifIds.add(it.id) }
          if (incoming.isNotEmpty()) {
            _uiState.update { it.copy(notifications = fresh, snackMessage = incoming.first().message) }
            val appCtx = getApplication<Application>()
            incoming.take(3).forEach { n ->
              val title =
                when {
                  n.message.contains("Withdrawal", ignoreCase = true) -> "New Withdrawal Request"
                  n.message.contains("Deposit", ignoreCase = true) -> "New Deposit Request"
                  else -> "Coimax Admin Alert"
                }
              AdminAlertHelper.showAlert(appCtx, n.id, title, n.message)
            }
            if (state.isAdminUnlocked) {
              refreshAdminDataInternal()
            }
          }
        }
      }
    }
  }

  fun refreshAll() {
    val userId = _uiState.value.user?.id ?: return
    if (_uiState.value.isRefreshing) return
    viewModelScope.launch {
      _uiState.update { it.copy(isRefreshing = true) }
      runCatching {
        refreshAllForUser(userId)
        if (_uiState.value.isAdminUnlocked) {
          refreshAdminDataInternal()
        }
      }.onFailure { e ->
        _uiState.update { it.copy(snackMessage = CoimaxErrorSanitizer.friendlyMessage(e)) }
      }
      _uiState.update { it.copy(isRefreshing = false) }
    }
  }

  fun setAutoTradeMode(auto: Boolean) {
    _uiState.update { st ->
      val anchor = st.config.tradePrice.coerceAtLeast(1.0)
      val nextHistory =
        if (auto) MarketPriceEngine.history(anchor, MarketPriceEngine.HISTORY_POINTS)
        else (st.priceHistory + anchor).takeLast(MarketPriceEngine.HISTORY_POINTS)
      val nextPrice = if (auto) nextHistory.last() else anchor
      st.copy(
        isAutoTradeMode = auto,
        currentPrice = nextPrice,
        priceHistory = nextHistory,
      )
    }
  }

  fun markAllNotificationsRead() {
    val state = _uiState.value
    val userId = state.user?.id ?: return
    val unreadIds = state.notifications.filter { !it.isRead }.map { it.id }
    if (unreadIds.isEmpty()) return
    // Optimistically clear badge immediately for crisp UX
    _uiState.update { st ->
      st.copy(notifications = st.notifications.map { it.copy(isRead = true) })
    }
    viewModelScope.launch {
      repo.markAllNotificationsRead(userId, unreadIds)
    }
  }

  // ---- AUTH ACTIONS ----
  fun setAuthStep(step: AuthStep) {
    _uiState.update { it.copy(authStep = step, authError = "", authInfo = "") }
  }

  fun signIn(identifier: String, password: String, rememberMe: Boolean) {
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true, rememberMe = rememberMe, authError = "", authInfo = "") }
      repo
        .signIn(identifier, password, rememberMe = rememberMe)
        .onSuccess { profile ->
          refreshAllForUser(profile.id)
          _uiState.update { it.copy(isBusy = false, authStep = AuthStep.Login) }
        }
        .onFailure { e ->
          _uiState.update {
            it.copy(isBusy = false, authError = CoimaxErrorSanitizer.friendlyMessage(e))
          }
        }
    }
  }

  fun signUp(name: String, identifier: String, password: String, refCode: String) {
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true, authError = "", authInfo = "") }
      repo
        .signUpStart(name, identifier, password, refCode)
        .onSuccess { needsOtp ->
          if (needsOtp) {
            _uiState.update {
              it.copy(
                isBusy = false,
                authStep = AuthStep.OtpVerify(identifier, false, name, password, refCode),
                authInfo = "6-digit OTP sent. Please check your email.",
              )
            }
          } else {
            val uid = repo.restoreSessionUserId()
            if (uid != null) refreshAllForUser(uid)
            _uiState.update { it.copy(isBusy = false, authStep = AuthStep.Login) }
          }
        }
        .onFailure { e ->
          _uiState.update {
            it.copy(isBusy = false, authError = CoimaxErrorSanitizer.friendlyMessage(e))
          }
        }
    }
  }

  fun verifyOtp(otp: String) {
    val step = _uiState.value.authStep as? AuthStep.OtpVerify ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true, authError = "", authInfo = "") }
      repo
        .verifyOtp(step.destination, otp, step.isPasswordReset)
        .onSuccess { profile ->
          if (step.isPasswordReset) {
            _uiState.update {
              it.copy(
                isBusy = false,
                authStep = AuthStep.Login,
                authInfo = "Password reset confirmed. Please log in.",
              )
            }
          } else if (profile != null) {
            refreshAllForUser(profile.id)
            _uiState.update { it.copy(isBusy = false, authStep = AuthStep.Login) }
          }
        }
        .onFailure { e ->
          _uiState.update {
            it.copy(isBusy = false, authError = CoimaxErrorSanitizer.friendlyMessage(e))
          }
        }
    }
  }

  fun resendOtp() {
    val step = _uiState.value.authStep
    val dest: String
    val isReset: Boolean
    when (step) {
      is AuthStep.OtpVerify -> {
        dest = step.destination
        isReset = step.isPasswordReset
      }
      is AuthStep.ResetPasswordOtp -> {
        dest = step.email
        isReset = true
      }
      else -> return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true, authError = "", authInfo = "") }
      repo
        .resendOtp(dest, isPasswordReset = isReset)
        .onSuccess { msg -> _uiState.update { it.copy(isBusy = false, authInfo = msg) } }
        .onFailure { e ->
          _uiState.update {
            it.copy(isBusy = false, authError = CoimaxErrorSanitizer.friendlyMessage(e))
          }
        }
    }
  }

  fun sendForgotOtp(email: String) {
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true, authError = "", authInfo = "") }
      repo
        .sendForgotPasswordOtp(email)
        .onSuccess { msg ->
          _uiState.update {
            it.copy(
              isBusy = false,
              authStep = AuthStep.ResetPasswordOtp(email.trim().lowercase()),
              authInfo = msg,
            )
          }
        }
        .onFailure { e ->
          _uiState.update {
            it.copy(isBusy = false, authError = CoimaxErrorSanitizer.friendlyMessage(e))
          }
        }
    }
  }

  fun confirmForgotOtp(email: String, otp: String, newPassword: String) {
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true, authError = "", authInfo = "") }
      repo
        .completePasswordResetWithOtp(email, otp, newPassword)
        .onSuccess { msg ->
          val uid = repo.restoreSessionUserId()
          if (repo.backendMode == BackendMode.SUPABASE_LIVE && uid != null) {
            runCatching { refreshAllForUser(uid) }
            _uiState.update {
              it.copy(
                isBusy = false,
                authStep = AuthStep.Login,
                snackMessage = msg,
              )
            }
          } else {
            _uiState.update {
              it.copy(
                isBusy = false,
                authStep = AuthStep.Login,
                authInfo = msg,
              )
            }
          }
        }
        .onFailure { e ->
          _uiState.update {
            it.copy(isBusy = false, authError = CoimaxErrorSanitizer.friendlyMessage(e))
          }
        }
    }
  }

  fun signOut() {
    seenNotifIds.clear()
    seenNotifSeededForUser = null
    viewModelScope.launch {
      runCatching { repo.unregisterAdminPushToken() }
      repo.signOut()
      _uiState.update {
        it.copy(
          user = null,
          activePlans = emptyList(),
          referrals = emptyList(),
          deposits = emptyList(),
          withdrawals = emptyList(),
          ledger = emptyList(),
          notifications = emptyList(),
          adminUsers = emptyList(),
          gatewayConfig = GatewayConfigStatus(),
          gatewayError = "",
          isAdminUnlocked = false,
          authStep = AuthStep.Login,
          authError = "",
          authInfo = "",
        )
      }
    }
  }

  // ---- USER ACTIONS ----
  fun toggleHideBalance() {
    viewModelScope.launch {
      val next = !_uiState.value.hideBalance
      repo.setHideBalance(next)
      _uiState.update { it.copy(hideBalance = next) }
    }
  }

  fun toggleDarkMode() {
    viewModelScope.launch {
      val next = !_uiState.value.darkMode
      prefs.setDarkMode(next)
      _uiState.update { it.copy(darkMode = next) }
    }
  }

  fun saveUpiId(upiId: String) {
    val userId = _uiState.value.user?.id ?: return
    viewModelScope.launch {
      repo
        .updateSavedUpi(userId, upiId)
        .onSuccess { updated ->
          _uiState.update { it.copy(user = updated, snackMessage = "UPI ID saved successfully") }
        }
        .onFailure { e ->
          showModal("Invalid UPI", CoimaxErrorSanitizer.friendlyMessage(e), isError = true)
        }
    }
  }

  fun updateAvatarUri(uri: String) {
    val userId = _uiState.value.user?.id ?: return
    viewModelScope.launch {
      repo
        .updateAvatarUri(userId, uri)
        .onSuccess { updated ->
          _uiState.update { it.copy(user = updated, snackMessage = "Profile photo updated") }
        }
    }
  }

  fun submitDeposit(amount: Double, utr: String, onDone: () -> Unit) {
    val userId = _uiState.value.user?.id ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true) }
      repo
        .submitDeposit(userId, amount, utr)
        .onSuccess { msg ->
          refreshAllForUser(userId)
          val isAutoDep = _uiState.value.config.depositMode == "auto" && _uiState.value.backendMode == BackendMode.LOCAL_PREVIEW
          _uiState.update {
            it.copy(
              isBusy = false,
              richPopup = RichPopupState.Success(
                title = if (isAutoDep) "Deposit Approved!" else "Deposit Submitted!",
                message = msg,
                badgeText = if (isAutoDep) "Instant Credit" else "Verification Pending",
                highlightAmount = CoimaxFormat.rupee(amount),
              ),
            )
          }
          onDone()
        }
        .onFailure { e ->
          _uiState.update {
            it.copy(
              isBusy = false,
              richPopup = RichPopupState.Notice(
                title = "Deposit Failed",
                message = CoimaxErrorSanitizer.friendlyMessage(e),
                isError = true,
              ),
            )
          }
        }
    }
  }

  fun submitWithdraw(amount: Double, upiId: String, onDone: () -> Unit) {
    val user = _uiState.value.user ?: return
    if (user.balance < amount) {
      _uiState.update {
        it.copy(
          richPopup = RichPopupState.InsufficientBalance(
            neededAmount = amount,
            availableAmount = user.balance,
            contextLabel = "this withdrawal",
          )
        )
      }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true) }
      repo
        .submitWithdraw(user.id, amount, upiId)
        .onSuccess { msg ->
          refreshAllForUser(user.id)
          val isAutoWit = _uiState.value.config.withdrawMode == "auto" && _uiState.value.backendMode == BackendMode.LOCAL_PREVIEW
          _uiState.update {
            it.copy(
              isBusy = false,
              richPopup = RichPopupState.Success(
                title = if (isAutoWit) "Withdrawal Completed!" else "Withdrawal Requested!",
                message = msg,
                badgeText = if (isAutoWit) "Auto Paid" else "Payout Pending",
                highlightAmount = CoimaxFormat.rupee(amount),
              ),
            )
          }
          onDone()
        }
        .onFailure { e ->
          _uiState.update {
            it.copy(
              isBusy = false,
              richPopup = RichPopupState.Notice(
                title = "Withdrawal Failed",
                message = CoimaxErrorSanitizer.friendlyMessage(e),
                isError = true,
              ),
            )
          }
        }
    }
  }

  fun buyPlan(plan: PlanSpec) {
    val user = _uiState.value.user ?: return
    if (user.balance < plan.amount) {
      _uiState.update {
        it.copy(
          richPopup = RichPopupState.InsufficientBalance(
            neededAmount = plan.amount.toDouble(),
            availableAmount = user.balance,
            contextLabel = "${plan.name} Plan",
          )
        )
      }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true) }
      repo
        .buyPlan(user.id, plan)
        .onSuccess { msg ->
          refreshAllForUser(user.id)
          _uiState.update {
            it.copy(
              isBusy = false,
              richPopup = RichPopupState.Success(
                title = "Plan Activated!",
                message = "$msg\n+1 Bonus Scratch Card unlocked!",
                badgeText = "${plan.formattedRate()} · ${plan.formattedDuration()}",
                highlightAmount = CoimaxFormat.rupee(plan.amount.toDouble()),
              ),
            )
          }
        }
        .onFailure { e ->
          _uiState.update {
            it.copy(
              isBusy = false,
              richPopup = RichPopupState.Notice(
                title = "Could Not Activate Plan",
                message = CoimaxErrorSanitizer.friendlyMessage(e),
                isError = true,
              ),
            )
          }
        }
    }
  }

  fun tradeCoin(isBuy: Boolean, qty: Int) {
    val user = _uiState.value.user ?: return
    val price = _uiState.value.currentPrice
    val total = qty * price
    if (isBuy && user.balance < total) {
      _uiState.update {
        it.copy(
          richPopup = RichPopupState.InsufficientBalance(
            neededAmount = total,
            availableAmount = user.balance,
            contextLabel = "$qty coin(s)",
          )
        )
      }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true) }
      repo
        .tradeCoin(user.id, isBuy, qty, price)
        .onSuccess { finalPrice ->
          refreshAllForUser(user.id)
          val label =
            if (isBuy) "Bought $qty coin(s) @ ₹${CoimaxFormat.price(finalPrice)}"
            else "Sold $qty coin(s) @ ₹${CoimaxFormat.price(finalPrice)}"
          _uiState.update {
            it.copy(
              isBusy = false,
              currentPrice = finalPrice,
              richPopup = RichPopupState.Success(
                title = if (isBuy) "Coins Purchased!" else "Coins Sold!",
                message = label,
                badgeText = "Instant Trade",
                highlightAmount = CoimaxFormat.rupee(qty * finalPrice),
              ),
            )
          }
        }
        .onFailure { e ->
          _uiState.update {
            it.copy(
              isBusy = false,
              richPopup = RichPopupState.Notice(
                title = "Trade Failed",
                message = CoimaxErrorSanitizer.friendlyMessage(e),
                isError = true,
              ),
            )
          }
        }
    }
  }

  fun claimScratchCard(onWon: (Int) -> Unit, onFail: () -> Unit = {}) {
    val userId = _uiState.value.user?.id ?: return
    if (claimingScratch) return
    claimingScratch = true
    viewModelScope.launch {
      try {
        repo
          .claimScratchCard(userId)
          .onSuccess { reward ->
            refreshAllForUser(userId)
            _uiState.update { it.copy(snackMessage = "You won ₹$reward!") }
            onWon(reward)
          }
          .onFailure { e ->
            _uiState.update { it.copy(snackMessage = CoimaxErrorSanitizer.friendlyMessage(e)) }
            onFail()
          }
      } finally {
        claimingScratch = false
      }
    }
  }

  // ---- ADMIN ACTIONS ----
  fun prepareAdminPanel() {
    viewModelScope.launch {
      if (repo.backendMode == BackendMode.LOCAL_PREVIEW) {
        val hasPass = repo.hasLocalAdminPasscode()
        _uiState.update { it.copy(adminNeedsSetup = !hasPass, adminError = "") }
        if (_uiState.value.isAdminUnlocked) refreshAdminData()
      } else {
        repo
          .verifyAdminAccess(null)
          .onSuccess { allowed ->
            _uiState.update {
              it.copy(
                isAdminUnlocked = allowed,
                adminError = if (allowed) "" else "Your account needs admin access to open this panel.",
              )
            }
            if (allowed) refreshAdminData()
          }
          .onFailure { e ->
            _uiState.update {
              it.copy(isAdminUnlocked = false, adminError = CoimaxErrorSanitizer.friendlyMessage(e))
            }
          }
      }
    }
  }

  fun claimOrUnlockAdmin(passcode: String) {
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true, adminError = "") }
      if (_uiState.value.adminNeedsSetup) {
        repo
          .claimLocalAdminPasscode(passcode)
          .onSuccess {
            _uiState.update { it.copy(isBusy = false, adminNeedsSetup = false, isAdminUnlocked = true) }
            refreshAdminData()
          }
          .onFailure { e ->
            _uiState.update {
              it.copy(isBusy = false, adminError = CoimaxErrorSanitizer.friendlyMessage(e))
            }
          }
      } else {
        repo
          .verifyAdminAccess(passcode)
          .onSuccess { ok ->
            if (ok) {
              _uiState.update { it.copy(isBusy = false, isAdminUnlocked = true, adminError = "") }
              refreshAdminData()
            } else {
              _uiState.update { it.copy(isBusy = false, adminError = "Incorrect admin passcode.") }
            }
          }
          .onFailure { e ->
            _uiState.update {
              it.copy(isBusy = false, adminError = CoimaxErrorSanitizer.friendlyMessage(e))
            }
          }
      }
    }
  }

  fun lockAdmin() {
    _uiState.update { it.copy(isAdminUnlocked = false, adminError = "") }
  }

  fun refreshAdminData() {
    viewModelScope.launch {
      _uiState.update { it.copy(isRefreshing = true) }
      refreshAdminDataInternal()
      _uiState.update { it.copy(isRefreshing = false) }
    }
  }

  private suspend fun refreshAdminDataInternal() {
    val overview = repo.getAdminOverview()
    val users = repo.getAllUsersAdmin()
    val deps = repo.getAllDepositsAdmin()
    val wits = repo.getAllWithdrawalsAdmin()
    val cfg = repo.getConfig()
    val plans = repo.getCatalogPlans(includeInactive = true)
    var gwCfg = _uiState.value.gatewayConfig
    var gwErr = ""
    if (repo.backendMode == BackendMode.SUPABASE_LIVE) {
      repo.getGatewayConfig()
        .onSuccess { gwCfg = it }
        .onFailure { gwErr = "Run upgrade_v2_10_gateway_keys.sql in Supabase to manage API keys." }
    }
    _uiState.update {
      it.copy(
        adminOverview = overview,
        adminUsers = users,
        adminDeposits = deps,
        adminWithdrawals = wits,
        config = cfg,
        catalogPlans = plans,
        gatewayConfig = gwCfg,
        gatewayError = gwErr,
      )
    }
  }

  fun reviewDeposit(depositId: String, approve: Boolean) {
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true) }
      repo
        .reviewDeposit(depositId, approve)
        .onSuccess { msg ->
          refreshAdminDataInternal()
          _uiState.value.user?.id?.let { refreshAllForUser(it) }
          _uiState.update { it.copy(isBusy = false, snackMessage = msg) }
        }
        .onFailure { e ->
          _uiState.update {
            it.copy(isBusy = false, snackMessage = CoimaxErrorSanitizer.friendlyMessage(e))
          }
        }
    }
  }

  fun reviewWithdraw(withdrawId: String, approve: Boolean) {
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true) }
      repo
        .reviewWithdraw(withdrawId, approve)
        .onSuccess { msg ->
          refreshAdminDataInternal()
          _uiState.value.user?.id?.let { refreshAllForUser(it) }
          _uiState.update { it.copy(isBusy = false, snackMessage = msg) }
        }
        .onFailure { e ->
          _uiState.update {
            it.copy(isBusy = false, snackMessage = CoimaxErrorSanitizer.friendlyMessage(e))
          }
        }
    }
  }

  fun adminUpsertPlan(plan: PlanSpec) {
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true) }
      repo
        .upsertCatalogPlan(plan)
        .onSuccess { saved ->
          val all = repo.getCatalogPlans(includeInactive = true)
          _uiState.update {
            it.copy(
              isBusy = false,
              catalogPlans = all,
              richPopup = RichPopupState.Success(
                title = "Plan Saved!",
                message = "${saved.name} (${saved.formattedRate()} · ${saved.formattedDuration()}) is live.",
                highlightAmount = CoimaxFormat.rupee(saved.amount.toDouble()),
              ),
            )
          }
        }
        .onFailure { e ->
          _uiState.update {
            it.copy(
              isBusy = false,
              richPopup = RichPopupState.Notice("Plan Save Failed", CoimaxErrorSanitizer.friendlyMessage(e), isError = true),
            )
          }
        }
    }
  }

  fun adminDeletePlan(planId: String) {
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true) }
      repo
        .deleteCatalogPlan(planId)
        .onSuccess {
          val all = repo.getCatalogPlans(includeInactive = true)
          _uiState.update { it.copy(isBusy = false, catalogPlans = all, snackMessage = "Plan removed") }
        }
        .onFailure { e ->
          _uiState.update {
            it.copy(isBusy = false, snackMessage = CoimaxErrorSanitizer.friendlyMessage(e))
          }
        }
    }
  }

  fun adminReorderPlans(reorderedCategoryPlans: List<PlanSpec>) {
    if (reorderedCategoryPlans.isEmpty()) return
    val category = reorderedCategoryPlans.first().category
    val baseOrder = if (category == PlanCategory.VIP) 1000 else 0
    val normalizedCategory = reorderedCategoryPlans.mapIndexed { idx, p ->
      p.copy(sortOrder = baseOrder + idx + 1)
    }
    val optimisticAll = (_uiState.value.catalogPlans.filter { it.category != category } + normalizedCategory)
      .sortedWith(compareBy({ it.sortOrder }, { it.amount }))
    _uiState.update { it.copy(catalogPlans = optimisticAll, isBusy = true) }

    viewModelScope.launch {
      repo
        .reorderCatalogPlans(reorderedCategoryPlans)
        .onSuccess { savedAll ->
          _uiState.update {
            it.copy(
              isBusy = false,
              catalogPlans = savedAll,
              snackMessage = "Plan order updated for all users!",
            )
          }
        }
        .onFailure { e ->
          _uiState.update {
            it.copy(
              isBusy = false,
              snackMessage = CoimaxErrorSanitizer.friendlyMessage(e),
            )
          }
        }
    }
  }

  fun adminBroadcastNotification(message: String) {
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true) }
      repo
        .broadcastNotification(message)
        .onSuccess { msg ->
          _uiState.value.user?.id?.let { refreshAllForUser(it) }
          _uiState.update {
            it.copy(
              isBusy = false,
              richPopup = RichPopupState.Success(
                title = "Notification Sent!",
                message = msg,
                badgeText = "Broadcast Delivered",
              ),
            )
          }
        }
        .onFailure { e ->
          _uiState.update {
            it.copy(
              isBusy = false,
              richPopup = RichPopupState.Notice("Send Failed", CoimaxErrorSanitizer.friendlyMessage(e), isError = true),
            )
          }
        }
    }
  }

  fun adminCreditDueIncomeNow() {
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true) }
      repo
        .creditAllDueIncomeNow()
        .onSuccess { msg ->
          refreshAdminDataInternal()
          _uiState.value.user?.id?.let { refreshAllForUser(it) }
          _uiState.update {
            it.copy(
              isBusy = false,
              richPopup = RichPopupState.Success(
                title = "Income Credited!",
                message = msg,
                badgeText = "Manual Payout Run",
              ),
            )
          }
        }
        .onFailure { e ->
          _uiState.update {
            it.copy(
              isBusy = false,
              richPopup = RichPopupState.Notice("Payout Failed", CoimaxErrorSanitizer.friendlyMessage(e), isError = true),
            )
          }
        }
    }
  }

  fun updateGlobalConfig(newConfig: AppConfig) {
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true) }
      repo
        .updateConfig(newConfig)
        .onSuccess { saved ->
          _uiState.update {
            it.copy(
              isBusy = false,
              config = saved,
              isAutoTradeMode = saved.tradeMode != "manual",
              currentPrice = saved.tradePrice,
              richPopup = RichPopupState.Success(
                title = "Settings Saved!",
                message = "All app customizations are now live.",
                badgeText = saved.appName,
              ),
            )
          }
        }
        .onFailure { e ->
          _uiState.update {
            it.copy(
              isBusy = false,
              richPopup = RichPopupState.Notice("Save Failed", CoimaxErrorSanitizer.friendlyMessage(e), isError = true),
            )
          }
        }
    }
  }

  fun saveGatewayConfig(
    providerName: String,
    apiBaseUrl: String,
    payinEnabled: Boolean,
    payoutEnabled: Boolean,
    payinKey: String,
    payoutKey: String,
    webhookSecret: String,
  ) {
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true, gatewayError = "") }
      repo
        .saveGatewayConfig(
          providerName = providerName,
          apiBaseUrl = apiBaseUrl,
          payinEnabled = payinEnabled,
          payoutEnabled = payoutEnabled,
          payinKey = payinKey,
          payoutKey = payoutKey,
          webhookSecret = webhookSecret,
        )
        .onSuccess { saved ->
          _uiState.update {
            it.copy(
              isBusy = false,
              gatewayConfig = saved,
              gatewayError = "",
              richPopup = RichPopupState.Success(
                title = "Gateway Keys Saved!",
                message = "Stored securely in the admin-only Supabase table.",
                badgeText = saved.providerName,
              ),
            )
          }
        }
        .onFailure { e ->
          val msg = CoimaxErrorSanitizer.friendlyMessage(e)
          _uiState.update {
            it.copy(
              isBusy = false,
              gatewayError = msg,
              richPopup = RichPopupState.Notice("Gateway Save Failed", msg, isError = true),
            )
          }
        }
    }
  }

  fun clearGatewayKeys() {
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true, gatewayError = "") }
      repo
        .clearGatewayKeys()
        .onSuccess { cleared ->
          _uiState.update {
            it.copy(
              isBusy = false,
              gatewayConfig = cleared,
              gatewayError = "",
              richPopup = RichPopupState.Success(
                title = "Gateway Keys Removed",
                message = "All saved gateway secrets were cleared and toggles turned OFF.",
                badgeText = cleared.providerName,
              ),
            )
          }
        }
        .onFailure { e ->
          val msg = CoimaxErrorSanitizer.friendlyMessage(e)
          _uiState.update {
            it.copy(
              isBusy = false,
              gatewayError = msg,
              richPopup = RichPopupState.Notice("Clear Failed", msg, isError = true),
            )
          }
        }
    }
  }

  fun createGatewayPayin(
    amount: Double,
    customerPhone: String,
    onResult: (Result<Pair<String, String>>) -> Unit,
  ) {
    val user = _uiState.value.user ?: run {
      onResult(Result.failure(IllegalStateException("Please sign in first.")))
      return
    }
    val email = if (user.identifier.contains("@")) user.identifier else ""
    val portalUrl = _uiState.value.config.webPortalUrl.trim()
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true) }
      val cleanDigits = customerPhone.filter { it.isDigit() }
      val normalizedPhone = if (cleanDigits.length >= 10) cleanDigits.takeLast(10) else ""
      if (normalizedPhone.length == 10) {
        repo.saveGatewayPhone(user.id, normalizedPhone)
        _uiState.update { it.copy(savedGatewayPhone = normalizedPhone) }
      }
      repo.createGatewayPayin(
        amount = amount,
        customerPhone = normalizedPhone.ifBlank { customerPhone },
        customerName = user.name,
        customerEmail = email,
        returnUrl = portalUrl,
      ).onSuccess { resp ->
        _uiState.update { it.copy(isBusy = false) }
        onResult(Result.success(resp.checkoutUrl.orEmpty() to resp.orderRef.orEmpty()))
      }.onFailure { e ->
        _uiState.update { it.copy(isBusy = false) }
        onResult(Result.failure(e))
      }
    }
  }

  fun uploadAdminImage(
    uri: Uri,
    categoryPrefix: String,
    targetRatio: String? = null,
    onResult: (Result<ImageUploadResult>) -> Unit,
  ) {
    viewModelScope.launch {
      val result = ImageUploadHelper.processAndUploadImage(
        context = getApplication(),
        sourceUri = uri,
        categoryPrefix = categoryPrefix,
        supabaseClient = supabaseClient,
        sessionPrefs = prefs,
        targetRatio = targetRatio,
      )
      onResult(result)
    }
  }

  fun showModal(title: String, message: String, isError: Boolean = false) {
    _uiState.update { it.copy(richPopup = RichPopupState.Notice(title, message, isError)) }
  }

  fun dismissModal() {
    _uiState.update { it.copy(richPopup = null) }
  }

  fun clearSnack() {
    _uiState.update { it.copy(snackMessage = null) }
  }

  fun refreshCurrentUser() {
    refreshAll()
  }
}
