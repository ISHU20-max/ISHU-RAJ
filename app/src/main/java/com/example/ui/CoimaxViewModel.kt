package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.CoimaxDatabase
import com.example.data.local.SessionPreferences
import com.example.data.model.ActivePlan
import com.example.data.model.AdminOverview
import com.example.data.model.AppConfig
import com.example.data.model.AuthStep
import com.example.data.model.BackendMode
import com.example.data.model.DepositRequest
import com.example.data.model.LedgerEntry
import com.example.data.model.NotificationItem
import com.example.data.model.UserProfile
import com.example.data.model.WithdrawRequest
import com.example.data.remote.SupabaseClient
import com.example.data.repository.CoimaxRepository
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
  val backendMode: BackendMode = BackendMode.LOCAL_PREVIEW,
  val supabaseUrlDisplay: String = "",
  val config: AppConfig = AppConfig(),
  val user: UserProfile? = null,
  val hideBalance: Boolean = false,
  val activePlans: List<ActivePlan> = emptyList(),
  val deposits: List<DepositRequest> = emptyList(),
  val withdrawals: List<WithdrawRequest> = emptyList(),
  val ledger: List<LedgerEntry> = emptyList(),
  val notifications: List<NotificationItem> = emptyList(),
  // Live trade price history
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
  val adminDeposits: List<DepositRequest> = emptyList(),
  val adminWithdrawals: List<WithdrawRequest> = emptyList(),
  // Transient banner / modal message
  val snackMessage: String? = null,
  val modalAlert: Pair<String, String>? = null,
) {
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

  init {
    bootstrap()
    startPriceTicker()
  }

  private fun bootstrap() {
    viewModelScope.launch {
      val cfg = repo.getConfig()
      val hide = repo.getHideBalance()
      val userId = repo.restoreSessionUserId()
      val needsAdminSetup =
        if (repo.backendMode == BackendMode.LOCAL_PREVIEW) !repo.hasLocalAdminPasscode() else false

      val loadedPrice = cfg.tradePrice.coerceIn(1.0, 100_000.0)
      val initialHistory = buildInitialHistory(loadedPrice)

      _uiState.update {
        it.copy(
          config = cfg,
          hideBalance = hide,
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
              _uiState.update { it.copy(snackMessage = "Offline or network slow. Please retry.") }
            }
          }
      }
      _uiState.update { it.copy(isBootstrapping = false) }
    }
  }

  private fun buildInitialHistory(anchor: Double): List<Double> {
    var p = anchor
    val out = MutableList(42) { anchor }
    for (i in 0 until 42) {
      p = (p * (1.0 + (Random.nextDouble() - 0.5) * 0.03)).coerceIn(anchor * 0.78, anchor * 1.22)
      out[i] = (p * 100.0).roundToInt() / 100.0
    }
    out[out.lastIndex] = anchor
    return out
  }

  private fun startPriceTicker() {
    viewModelScope.launch {
      var lastDay = CoimaxFormat.todayKeyIst()
      while (true) {
        delay(2_200L)
        val state = _uiState.value
        val activeUser = state.user ?: continue
        val today = CoimaxFormat.todayKeyIst()
        if (today != lastDay) {
          lastDay = today
          runCatching { refreshAllForUser(activeUser.id) }
        }
        if (state.backendMode == BackendMode.SUPABASE_LIVE) {
          runCatching {
            val cfg = repo.getConfig()
            val live = cfg.tradePrice
            _uiState.update { st ->
              st.copy(
                config = cfg,
                currentPrice = live,
                priceHistory = (st.priceHistory + live).takeLast(50),
              )
            }
          }
        } else {
          val cur = state.currentPrice.coerceIn(50.0, 150.0)
          val next =
            min(150.0, max(50.0, cur * (1.0 + (Random.nextDouble() - 0.5) * 0.07)))
              .let { (it * 100.0).roundToInt() / 100.0 }
          _uiState.update { st ->
            st.copy(
              currentPrice = next,
              priceHistory = (st.priceHistory + next).takeLast(50),
            )
          }
        }
      }
    }
  }

  private suspend fun refreshAllForUser(userId: String) {
    val cfg = repo.getConfig()
    val profile = repo.loadUserProfile(userId)
    val plans = repo.getActivePlans(userId)
    val deps = repo.getUserDeposits(userId)
    val wits = repo.getUserWithdrawals(userId)
    val ledger = repo.getUserLedger(userId)
    val notifs = repo.getUserNotifications(userId)
    _uiState.update {
      it.copy(
        config = cfg,
        user = profile,
        activePlans = plans,
        deposits = deps,
        withdrawals = wits,
        ledger = ledger,
        notifications = notifs,
      )
    }
  }

  // ---- AUTH ACTIONS ----
  fun setAuthStep(step: AuthStep) {
    _uiState.update { it.copy(authStep = step, authError = "", authInfo = "") }
  }

  fun signIn(identifier: String, password: String) {
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true, authError = "", authInfo = "") }
      repo
        .signIn(identifier, password)
        .onSuccess { profile ->
          refreshAllForUser(profile.id)
          _uiState.update { it.copy(isBusy = false, authStep = AuthStep.Login) }
        }
        .onFailure { e ->
          _uiState.update { it.copy(isBusy = false, authError = e.message ?: "Login failed.") }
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
                authInfo = "OTP sent. Check your email or SMS.",
              )
            }
          } else {
            val uid = repo.restoreSessionUserId()
            if (uid != null) refreshAllForUser(uid)
            _uiState.update { it.copy(isBusy = false, authStep = AuthStep.Login) }
          }
        }
        .onFailure { e ->
          _uiState.update { it.copy(isBusy = false, authError = e.message ?: "Sign up failed.") }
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
          _uiState.update { it.copy(isBusy = false, authError = e.message ?: "Invalid OTP.") }
        }
    }
  }

  fun resendOtp() {
    val step = _uiState.value.authStep as? AuthStep.OtpVerify ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true, authError = "", authInfo = "") }
      repo
        .resendOtp(step.destination)
        .onSuccess { msg ->
          _uiState.update { it.copy(isBusy = false, authInfo = msg) }
        }
        .onFailure { e ->
          _uiState.update { it.copy(isBusy = false, authError = e.message ?: "Could not resend OTP.") }
        }
    }
  }

  fun resetPassword(identifier: String, newPassword: String) {
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true, authError = "", authInfo = "") }
      repo
        .resetPassword(identifier, newPassword)
        .onSuccess { msg ->
          _uiState.update {
            it.copy(isBusy = false, authStep = AuthStep.Login, authInfo = msg)
          }
        }
        .onFailure { e ->
          _uiState.update { it.copy(isBusy = false, authError = e.message ?: "Reset failed.") }
        }
    }
  }

  fun signOut() {
    viewModelScope.launch {
      repo.signOut()
      _uiState.update {
        it.copy(
          user = null,
          activePlans = emptyList(),
          deposits = emptyList(),
          withdrawals = emptyList(),
          ledger = emptyList(),
          notifications = emptyList(),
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

  fun updateDisplayName(name: String) {
    val userId = _uiState.value.user?.id ?: return
    viewModelScope.launch {
      repo
        .updateName(userId, name)
        .onSuccess { updated ->
          _uiState.update { it.copy(user = updated, snackMessage = "Name updated") }
        }
        .onFailure { e -> showModal("Invalid Name", e.message ?: "Could not update name.") }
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
        .onFailure { e -> showModal("Invalid UPI", e.message ?: "Enter a valid UPI ID.") }
    }
  }

  fun updateAvatarUri(uri: String) {
    val userId = _uiState.value.user?.id ?: return
    viewModelScope.launch {
      repo
        .updateAvatarUri(userId, uri)
        .onSuccess { updated -> _uiState.update { it.copy(user = updated, snackMessage = "Photo updated") } }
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
          _uiState.update { it.copy(isBusy = false, modalAlert = "Deposit Submitted" to msg) }
          onDone()
        }
        .onFailure { e ->
          _uiState.update { it.copy(isBusy = false, modalAlert = "Deposit Failed" to (e.message ?: "Error")) }
        }
    }
  }

  fun submitWithdraw(amount: Double, upiId: String, onDone: () -> Unit) {
    val userId = _uiState.value.user?.id ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true) }
      repo
        .submitWithdraw(userId, amount, upiId)
        .onSuccess { msg ->
          refreshAllForUser(userId)
          _uiState.update { it.copy(isBusy = false, modalAlert = "Request Submitted" to msg) }
          onDone()
        }
        .onFailure { e ->
          _uiState.update { it.copy(isBusy = false, modalAlert = "Withdrawal Failed" to (e.message ?: "Error")) }
        }
    }
  }

  fun buyPlan(amount: Int, planName: String) {
    val userId = _uiState.value.user?.id ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true) }
      repo
        .buyPlan(userId, amount, planName)
        .onSuccess { msg ->
          refreshAllForUser(userId)
          _uiState.update { it.copy(isBusy = false, modalAlert = "Plan Activated" to msg) }
        }
        .onFailure { e ->
          _uiState.update { it.copy(isBusy = false, modalAlert = "Plan Purchase Failed" to (e.message ?: "Error")) }
        }
    }
  }

  fun tradeCoin(isBuy: Boolean, qty: Int) {
    val userId = _uiState.value.user?.id ?: return
    val price = _uiState.value.currentPrice
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true) }
      repo
        .tradeCoin(userId, isBuy, qty, price)
        .onSuccess { finalPrice ->
          refreshAllForUser(userId)
          val label = if (isBuy) "Bought $qty coin(s) @ ₹${CoimaxFormat.price(finalPrice)}" else "Sold $qty coin(s) @ ₹${CoimaxFormat.price(finalPrice)}"
          _uiState.update { it.copy(isBusy = false, currentPrice = finalPrice, snackMessage = label) }
        }
        .onFailure { e ->
          _uiState.update { it.copy(isBusy = false, modalAlert = "Trade Failed" to (e.message ?: "Error")) }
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
            _uiState.update { it.copy(snackMessage = e.message) }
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
                adminError = if (allowed) "" else "Your Supabase profile role must be 'admin'.",
              )
            }
            if (allowed) refreshAdminData()
          }
          .onFailure { e ->
            _uiState.update { it.copy(isAdminUnlocked = false, adminError = e.message ?: "Access denied") }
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
            _uiState.update { it.copy(isBusy = false, adminError = e.message ?: "Setup failed.") }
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
            _uiState.update { it.copy(isBusy = false, adminError = e.message ?: "Access denied.") }
          }
      }
    }
  }

  fun lockAdmin() {
    _uiState.update { it.copy(isAdminUnlocked = false, adminError = "") }
  }

  fun refreshAdminData() {
    viewModelScope.launch {
      val overview = repo.getAdminOverview()
      val deps = repo.getAllDepositsAdmin()
      val wits = repo.getAllWithdrawalsAdmin()
      val cfg = repo.getConfig()
      _uiState.update {
        it.copy(
          adminOverview = overview,
          adminDeposits = deps,
          adminWithdrawals = wits,
          config = cfg,
        )
      }
    }
  }

  fun reviewDeposit(depositId: String, approve: Boolean) {
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true) }
      repo
        .reviewDeposit(depositId, approve)
        .onSuccess { msg ->
          refreshAdminData()
          _uiState.value.user?.id?.let { refreshAllForUser(it) }
          _uiState.update { it.copy(isBusy = false, snackMessage = msg) }
        }
        .onFailure { e ->
          _uiState.update { it.copy(isBusy = false, snackMessage = e.message ?: "Action failed.") }
        }
    }
  }

  fun reviewWithdraw(withdrawId: String, approve: Boolean) {
    viewModelScope.launch {
      _uiState.update { it.copy(isBusy = true) }
      repo
        .reviewWithdraw(withdrawId, approve)
        .onSuccess { msg ->
          refreshAdminData()
          _uiState.value.user?.id?.let { refreshAllForUser(it) }
          _uiState.update { it.copy(isBusy = false, snackMessage = msg) }
        }
        .onFailure { e ->
          _uiState.update { it.copy(isBusy = false, snackMessage = e.message ?: "Action failed.") }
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
              currentPrice = saved.tradePrice,
              snackMessage = "Settings saved successfully",
            )
          }
        }
        .onFailure { e ->
          _uiState.update { it.copy(isBusy = false, snackMessage = e.message ?: "Invalid config.") }
        }
    }
  }

  fun showModal(title: String, message: String) {
    _uiState.update { it.copy(modalAlert = title to message) }
  }

  fun dismissModal() {
    _uiState.update { it.copy(modalAlert = null) }
  }

  fun clearSnack() {
    _uiState.update { it.copy(snackMessage = null) }
  }

  fun refreshCurrentUser() {
    val uid = _uiState.value.user?.id ?: return
    viewModelScope.launch { refreshAllForUser(uid) }
  }
}
