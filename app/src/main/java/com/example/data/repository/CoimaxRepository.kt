package com.example.data.repository

import com.example.data.local.ActivePlanEntity
import com.example.data.local.CoimaxDao
import com.example.data.local.DepositEntity
import com.example.data.local.LedgerEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.ReferralEventEntity
import com.example.data.local.SecurityUtils
import com.example.data.local.SessionPreferences
import com.example.data.local.UserEntity
import com.example.data.local.WithdrawEntity
import com.example.data.model.ActivePlan
import com.example.data.model.AdminOverview
import com.example.data.model.AdminUserSummary
import com.example.data.model.AppConfig
import com.example.data.model.AvatarPresets
import com.example.data.model.BackendMode
import com.example.data.model.DepositRequest
import com.example.data.model.DurationUnit
import com.example.data.model.GatewayConfigStatus
import com.example.data.model.LedgerEntry
import com.example.data.model.NotificationItem
import com.example.data.model.PlanCatalog
import com.example.data.model.PlanCategory
import com.example.data.model.PlanSpec
import com.example.data.model.ReferralEntry
import com.example.data.model.RequestStatus
import com.example.data.model.UserProfile
import com.example.data.model.WithdrawRequest
import com.example.data.remote.AdminBroadcastNotificationRpc
import com.example.data.remote.AdminDeletePlanRpc
import com.example.data.remote.AdminReviewDepositRpc
import com.example.data.remote.AdminReviewWithdrawRpc
import com.example.data.remote.AdminSetGatewayConfigRpc
import com.example.data.remote.AdminUpdateConfigRpc
import com.example.data.remote.AdminUpdateConfigV2Rpc
import com.example.data.remote.AdminUpsertPlanRpc
import com.example.data.remote.AppConfigExtrasPatchBody
import com.example.data.remote.BuyPlanRpc
import com.example.data.remote.CreateGatewayPayinBody
import com.example.data.remote.CreateGatewayPayinResponse
import com.example.data.remote.GatewayConfigDto
import com.example.data.remote.ProfileDto
import com.example.data.remote.ProfilePatchBody
import com.example.data.remote.RegisterPushTokenRpc
import com.example.data.remote.RequestDepositRpc
import com.example.data.remote.RequestWithdrawRpc
import com.example.data.remote.UnregisterPushTokenRpc
import com.example.data.remote.SupabaseClient
import com.example.data.remote.SupabaseRecoverBody
import com.example.data.remote.SupabaseRefreshBody
import com.example.data.remote.SupabaseResendOtpBody
import com.example.data.remote.SupabaseSignInBody
import com.example.data.remote.SupabaseSignUpBody
import com.example.data.remote.SupabaseUpdateUserBody
import com.example.data.remote.SupabaseVerifyOtpBody
import com.example.data.remote.TradeCoinRpc
import com.example.data.remote.TradeCoinV2Rpc
import com.example.ui.CoimaxFormat
import java.util.Locale
import java.util.UUID
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException

data class UserRefreshBundle(
  val config: AppConfig,
  val catalogPlans: List<PlanSpec>,
  val profile: UserProfile,
  val activePlans: List<ActivePlan>,
  val referrals: List<ReferralEntry>,
  val deposits: List<DepositRequest>,
  val withdrawals: List<WithdrawRequest>,
  val ledger: List<LedgerEntry>,
  val notifications: List<NotificationItem>,
  val savedGatewayPhone: String,
)

data class AdminRefreshBundle(
  val overview: AdminOverview,
  val users: List<AdminUserSummary>,
  val deposits: List<DepositRequest>,
  val withdrawals: List<WithdrawRequest>,
  val config: AppConfig,
  val catalogPlans: List<PlanSpec>,
  val gatewayConfig: GatewayConfigStatus?,
  val gatewayError: String,
)

class CoimaxRepository(
  private val dao: CoimaxDao,
  private val prefs: SessionPreferences,
  private val supabase: SupabaseClient,
) {
  private val refreshMutex = Mutex()
  val backendMode: BackendMode =
    if (supabase.isConfigured) BackendMode.SUPABASE_LIVE else BackendMode.LOCAL_PREVIEW

  val supabaseUrlDisplay: String
    get() =
      if (supabase.supabaseUrl.startsWith("https://") && !supabase.supabaseUrl.contains("YOUR_PROJECT", ignoreCase = true)) {
        if (supabase.isConfigured) supabase.supabaseUrl else "${supabase.supabaseUrl} (awaiting anon key)"
      } else {
        "Not configured yet (.env / Secrets)"
      }

  private fun todayKey(): String = CoimaxFormat.todayKeyIst()

  private suspend fun ensureLocalConfig(): AppConfig {
    val existing = dao.getConfig()
    if (existing != null) return existing.toModel()
    val def = AppConfig()
    dao.upsertConfig(def.toEntity())
    return def
  }

  private suspend fun ensureLocalCatalogPlans(): List<PlanSpec> {
    val existing = dao.getAllCatalogPlans()
    if (existing.isNotEmpty()) return existing.map { it.toModel() }
    val seeded = PlanCatalog.plans.map { it.toEntity() }
    dao.upsertCatalogPlans(seeded)
    return PlanCatalog.plans
  }

  suspend fun getConfig(): AppConfig {
    if (supabase.isConfigured) {
      return runCatching {
        supabase.api!!.getAppConfig().firstOrNull()?.toModel()?.also {
          dao.upsertConfig(it.toEntity())
        } ?: ensureLocalConfig()
      }.getOrElse { ensureLocalConfig() }
    }
    return ensureLocalConfig()
  }

  suspend fun getCatalogPlans(includeInactive: Boolean = false): List<PlanSpec> {
    val list =
      if (supabase.isConfigured) {
        runCatching {
          val remote = supabase.api!!.getCatalogPlans().map { it.toModel() }
          if (remote.isNotEmpty()) {
            dao.upsertCatalogPlans(remote.map { it.toEntity() })
            remote
          } else {
            ensureLocalCatalogPlans()
          }
        }.getOrElse { ensureLocalCatalogPlans() }
      } else {
        ensureLocalCatalogPlans()
      }
    return if (includeInactive) list else list.filter { it.isActive }
  }

  suspend fun getRememberMe(): Boolean = prefs.getRememberMe()
  suspend fun getHideBalance(): Boolean = prefs.getHideBalance()
  suspend fun setHideBalance(hidden: Boolean) = prefs.setHideBalance(hidden)

  suspend fun restoreSessionUserId(): String? {
    if (!supabase.isConfigured) return prefs.getActiveUserId()
    val uid = prefs.restoreSupabaseSession() ?: return null
    // Proactively refresh token if we have a refresh token so Remember Me stays permanently logged in
    if (!prefs.refreshToken.isNullOrBlank()) {
      tryRefreshToken()
    }
    return uid
  }

  private suspend fun tryRefreshToken(): Boolean =
    refreshMutex.withLock {
      val rt = prefs.refreshToken ?: return@withLock false
      val api = supabase.api ?: return@withLock false
      val alreadyRotated =
        runCatching {
          val resp = api.refreshSession(SupabaseRefreshBody(rt))
          val uid = resp.user?.id ?: prefs.supabaseUserId ?: return@runCatching false
          prefs.saveSupabaseSession(resp.accessToken, resp.refreshToken ?: rt, uid, persist = prefs.getRememberMe())
          true
        }.getOrDefault(false)
      alreadyRotated || (prefs.refreshToken != null && prefs.refreshToken != rt)
    }

  private suspend fun <T> withTokenRetry(block: suspend () -> T): T {
    return try {
      block()
    } catch (e: HttpException) {
      if (e.code() == 401 && supabase.isConfigured && tryRefreshToken()) {
        block()
      } else {
        throw e
      }
    }
  }

  private suspend fun <T> safeCall(block: suspend () -> T): Result<T> =
    try {
      Result.success(block())
    } catch (e: CancellationException) {
      throw e
    } catch (e: Throwable) {
      Result.failure(IllegalStateException(CoimaxErrorSanitizer.friendlyMessage(e), e))
    }

  // ---- AUTH ----
  suspend fun signIn(
    identifier: String,
    password: String,
    rememberMe: Boolean = true,
  ): Result<UserProfile> = safeCall {
    val cleanId = SecurityUtils.normalizeIdentifier(identifier)
    require(cleanId.isNotBlank() && password.isNotBlank()) { "Enter email and password." }

    if (supabase.isConfigured) {
      val body =
        if (SecurityUtils.isValidEmail(cleanId)) SupabaseSignInBody(email = cleanId, password = password)
        else SupabaseSignInBody(phone = cleanId, password = password)
      val resp = supabase.api!!.signInWithPassword(body)
      val userId = resp.user?.id ?: error("Unable to complete sign in. Please try again.")
      prefs.saveSupabaseSession(resp.accessToken, resp.refreshToken, userId, persist = rememberMe)
      return@safeCall loadUserProfile(userId)
    }

    val entity = dao.getUserByIdentifier(cleanId) ?: error("Account not found. Please sign up first.")
    val ok = SecurityUtils.verifySecret(password, entity.passwordHash, entity.passwordSalt)
    require(ok) { "Incorrect password. Please try again." }
    prefs.setActiveUserId(entity.id, persist = rememberMe)
    accruePlanEarningsLocal(entity.id)
    dao.getUserById(entity.id)!!.toModel()
  }

  suspend fun signUpStart(
    name: String,
    identifier: String,
    password: String,
    referralCode: String,
  ): Result<Boolean> = safeCall {
    val trimmedName = name.trim()
    val cleanId = SecurityUtils.normalizeIdentifier(identifier)
    require(trimmedName.length >= 2) { "Enter a valid full name." }
    require(SecurityUtils.isValidEmail(cleanId)) { "Please enter a valid email address." }
    require(password.length >= 8) { "Password must be at least 8 characters." }

    if (supabase.isConfigured) {
      val meta = buildMap {
        put("name", trimmedName)
        if (referralCode.isNotBlank()) put("ref_code", referralCode.trim().uppercase())
      }
      val body = SupabaseSignUpBody(email = cleanId, password = password, data = meta)
      val resp = supabase.api!!.signUp(body)
      val userId = resp.user?.id
      if (!resp.accessToken.isNullOrBlank() && !userId.isNullOrBlank()) {
        prefs.saveSupabaseSession(resp.accessToken, resp.refreshToken, userId, persist = true)
        return@safeCall false
      }
      return@safeCall true
    }

    require(dao.getUserByIdentifier(cleanId) == null) { "This email is already registered. Please log in." }
    val salt = SecurityUtils.generateSalt()
    val hash = SecurityUtils.hashSecret(password, salt)
    val inviter = if (referralCode.isNotBlank()) dao.getUserByReferralCode(referralCode.trim()) else null
    val userId = UUID.randomUUID().toString()
    val userUid = SecurityUtils.generateUid()
    val now = System.currentTimeMillis()
    val entity = UserEntity(
      id = userId,
      uid = userUid,
      name = trimmedName,
      identifier = cleanId,
      passwordHash = hash,
      passwordSalt = salt,
      role = "user",
      referralCode = SecurityUtils.generateReferralCode(),
      referredById = inviter?.id,
      referralsCount = 0,
      referralRewarded = false,
      balance = 0.0,
      coinQty = 0,
      coinCost = 0.0,
      scratchExtra = 0,
      scratchDay = "",
      scratchUsedToday = 0,
      savedUpi = "",
      avatarUri = AvatarPresets.PRESET_1,
      createdAtMs = now,
    )
    dao.insertUser(entity)
    if (inviter != null) {
      dao.updateUser(inviter.copy(referralsCount = inviter.referralsCount + 1))
      dao.upsertReferralEvent(
        ReferralEventEntity(
          id = UUID.randomUUID().toString(),
          inviterId = inviter.id,
          referredUserId = userId,
          referredName = trimmedName,
          referredUid = userUid,
          rewarded = false,
          rewardAmount = 0.0,
          createdAtMs = now,
        )
      )
      dao.insertNotification(
        NotificationEntity(UUID.randomUUID().toString(), inviter.id, "$trimmedName joined using your referral code! Reward unlocks when they buy a plan.", false, now)
      )
    }
    dao.insertNotification(
      NotificationEntity(UUID.randomUUID().toString(), userId, "Welcome to Coimax, $trimmedName!", false, now)
    )
    prefs.setActiveUserId(userId, persist = true)
    false
  }

  suspend fun verifyOtp(
    destination: String,
    token: String,
    isPasswordReset: Boolean,
  ): Result<UserProfile?> = safeCall {
    require(token.length == 6 && token.all { it.isDigit() }) { "Enter the 6-digit OTP code." }
    if (!supabase.isConfigured) error("OTP verification requires live server connection.")
    val cleanId = SecurityUtils.normalizeIdentifier(destination)
    val isEmail = SecurityUtils.isValidEmail(cleanId)
    val type = if (isPasswordReset) "recovery" else if (isEmail) "signup" else "sms"
    val resp = supabase.api!!.verifyOtp(
      SupabaseVerifyOtpBody(
        type = type,
        token = token,
        email = if (isEmail) cleanId else null,
        phone = if (!isEmail) cleanId else null,
      )
    )
    val userId = resp.user?.id ?: return@safeCall null
    prefs.saveSupabaseSession(resp.accessToken, resp.refreshToken, userId, persist = true)
    loadUserProfile(userId)
  }

  suspend fun resendOtp(destination: String, isPasswordReset: Boolean = false): Result<String> = safeCall {
    if (!supabase.isConfigured) error("OTP resend requires live server connection.")
    val cleanId = SecurityUtils.normalizeIdentifier(destination)
    if (isPasswordReset) {
      supabase.api!!.recoverPassword(SupabaseRecoverBody(email = cleanId))
    } else {
      val isEmail = SecurityUtils.isValidEmail(cleanId)
      supabase.api!!.resendOtp(
        SupabaseResendOtpBody(
          type = if (isEmail) "signup" else "sms",
          email = if (isEmail) cleanId else null,
          phone = if (!isEmail) cleanId else null,
        )
      )
    }
    "New 6-digit OTP sent to $cleanId."
  }

  suspend fun sendForgotPasswordOtp(email: String): Result<String> = safeCall {
    val cleanId = SecurityUtils.normalizeIdentifier(email)
    require(SecurityUtils.isValidEmail(cleanId)) { "Enter a valid registered email address." }
    if (supabase.isConfigured) {
      supabase.api!!.recoverPassword(SupabaseRecoverBody(email = cleanId))
      return@safeCall "6-digit recovery OTP sent to $cleanId. Enter it right here inside the app."
    }
    dao.getUserByIdentifier(cleanId) ?: error("No local account found for this email.")
    "Preview mode: enter any 6 digits (e.g. 123456) and your new password."
  }

  suspend fun completePasswordResetWithOtp(
    email: String,
    otp: String,
    newPassword: String,
  ): Result<String> = safeCall {
    val cleanId = SecurityUtils.normalizeIdentifier(email)
    require(otp.length == 6 && otp.all { it.isDigit() }) { "Enter the 6-digit OTP code from your email." }
    require(newPassword.length >= 8) { "New password must be at least 8 characters." }

    if (supabase.isConfigured) {
      val resp = supabase.api!!.verifyOtp(
        SupabaseVerifyOtpBody(type = "recovery", token = otp, email = cleanId)
      )
      val userId = resp.user?.id ?: error("Invalid or expired OTP code.")
      prefs.saveSupabaseSession(resp.accessToken, resp.refreshToken, userId, persist = true)
      supabase.api!!.updateAuthPassword(SupabaseUpdateUserBody(password = newPassword))
      return@safeCall "Password updated successfully! You are now signed in."
    }

    val existing = dao.getUserByIdentifier(cleanId) ?: error("Account not found.")
    val salt = SecurityUtils.generateSalt()
    val hash = SecurityUtils.hashSecret(newPassword, salt)
    dao.updateUser(existing.copy(passwordHash = hash, passwordSalt = salt))
    "Password updated successfully! You can log in now."
  }

  suspend fun signOut() {
    if (supabase.isConfigured) {
      runCatching { supabase.api!!.signOut() }
    }
    prefs.clearSession()
  }

  // ---- DATA LOAD ----
  suspend fun loadRefreshBundle(userId: String): UserRefreshBundle =
    coroutineScope {
      if (supabase.isConfigured) {
        val cfgDef = async { getConfig() }
        val catalogDef = async { getCatalogPlans(includeInactive = true) }
        val profileRowDef = async {
          withTokenRetry { supabase.api!!.getProfileById("eq.$userId").firstOrNull() }
            ?: error("Profile not found on server.")
        }
        val stateDef = async {
          withTokenRetry { supabase.api!!.getUserState("eq.$userId").firstOrNull() }
        }
        val accrueDef = async {
          runCatching { withTokenRetry { supabase.api!!.accrueMyPlanEarnings() } }.getOrNull()
        }
        val plansDef = async { getActivePlans(userId) }
        val refsDef = async { getMyReferrals(userId) }
        val depsDef = async { getUserDeposits(userId) }
        val witsDef = async { getUserWithdrawals(userId) }
        val ledgerDef = async { getUserLedger(userId) }
        val notifsDef = async { getUserNotifications(userId) }
        val gwPhoneDef = async { getSavedGatewayPhone(userId) }

        val accrueRes = accrueDef.await()
        val credited = (accrueRes?.get("credited") as? Number)?.toDouble() ?: 0.0

        val cfg = cfgDef.await()
        val catalog = catalogDef.await()
        val profRow = profileRowDef.await()
        val refs = refsDef.await()
        val deps = depsDef.await()
        val wits = witsDef.await()
        val gwPhone = gwPhoneDef.await()

        val stateRow =
          if (credited > 0.0) {
            runCatching { withTokenRetry { supabase.api!!.getUserState("eq.$userId").firstOrNull() } }.getOrNull()
              ?: stateDef.await()
          } else {
            stateDef.await()
          }
        val activePlans =
          if (credited > 0.0) getActivePlans(userId) else plansDef.await()
        val ledger =
          if (credited > 0.0) getUserLedger(userId) else ledgerDef.await()
        val notifs =
          if (credited > 0.0) getUserNotifications(userId) else notifsDef.await()

        val persistedAvatar = prefs.getAvatarUri(userId).ifBlank {
          profRow.avatarUrl.ifBlank { AvatarPresets.PRESET_1 }
        }
        val profile =
          UserProfile(
            id = profRow.id,
            uid = profRow.uid.ifBlank { "CMX${profRow.id.take(6).uppercase()}" },
            name = profRow.name,
            identifier = profRow.email ?: profRow.phone ?: "",
            role = profRow.role,
            referralCode = profRow.referralCode,
            referralsCount = refs.size,
            referralEarned = refs.filter { it.rewarded }.sumOf { it.rewardAmount },
            balance = stateRow?.balance ?: 0.0,
            coinQty = stateRow?.coinQty ?: 0,
            coinCost = stateRow?.coinCost ?: 0.0,
            scratchExtra = stateRow?.scratchExtra ?: 0,
            scratchDay = stateRow?.scratchDay ?: "",
            scratchUsedToday = stateRow?.scratchUsedToday ?: 0,
            savedUpi = profRow.savedUpi,
            phone = profRow.phone.orEmpty(),
            avatarUri = persistedAvatar,
          )
        UserRefreshBundle(
          config = cfg,
          catalogPlans = catalog,
          profile = profile,
          activePlans = activePlans,
          referrals = refs,
          deposits = deps,
          withdrawals = wits,
          ledger = ledger,
          notifications = notifs,
          savedGatewayPhone = gwPhone,
        )
      } else {
        accruePlanEarningsLocal(userId)
        val user = dao.getUserById(userId) ?: error("Local user missing.")
        val refs = dao.getReferralsForInviter(userId).map {
          ReferralEntry(
            id = it.id,
            referredName = it.referredName,
            referredUid = it.referredUid,
            rewarded = it.rewarded,
            rewardAmount = it.rewardAmount,
            createdAtMs = it.createdAtMs,
          )
        }
        val profile = user.toModel().copy(
          referralsCount = max(user.referralsCount, refs.size),
          referralEarned = refs.filter { it.rewarded }.sumOf { it.rewardAmount },
        )
        UserRefreshBundle(
          config = getConfig(),
          catalogPlans = getCatalogPlans(includeInactive = true),
          profile = profile,
          activePlans = getActivePlans(userId),
          referrals = refs,
          deposits = getUserDeposits(userId),
          withdrawals = getUserWithdrawals(userId),
          ledger = getUserLedger(userId),
          notifications = getUserNotifications(userId),
          savedGatewayPhone = getSavedGatewayPhone(userId),
        )
      }
    }

  suspend fun loadUserProfile(userId: String): UserProfile {
    if (supabase.isConfigured) {
      return withTokenRetry {
        runCatching { supabase.api!!.accrueMyPlanEarnings() }
        val profile = supabase.api!!.getProfileById("eq.$userId").firstOrNull()
          ?: error("Profile not found on server.")
        val state = supabase.api!!.getUserState("eq.$userId").firstOrNull()
        val persistedAvatar = prefs.getAvatarUri(userId).ifBlank {
          profile.avatarUrl.ifBlank { AvatarPresets.PRESET_1 }
        }
        val refs = runCatching { supabase.api!!.getMyReferrals() }.getOrDefault(emptyList())
        UserProfile(
          id = profile.id,
          uid = profile.uid.ifBlank { "CMX${profile.id.take(6).uppercase()}" },
          name = profile.name,
          identifier = profile.email ?: profile.phone ?: "",
          role = profile.role,
          referralCode = profile.referralCode,
          referralsCount = refs.size,
          referralEarned = refs.filter { it.rewarded }.sumOf { it.rewardAmount },
          balance = state?.balance ?: 0.0,
          coinQty = state?.coinQty ?: 0,
          coinCost = state?.coinCost ?: 0.0,
          scratchExtra = state?.scratchExtra ?: 0,
          scratchDay = state?.scratchDay ?: "",
          scratchUsedToday = state?.scratchUsedToday ?: 0,
          savedUpi = profile.savedUpi,
          phone = profile.phone.orEmpty(),
          avatarUri = persistedAvatar,
        )
      }
    }
    accruePlanEarningsLocal(userId)
    val user = dao.getUserById(userId) ?: error("Local user missing.")
    val refs = dao.getReferralsForInviter(userId)
    return user.toModel().copy(
      referralsCount = max(user.referralsCount, refs.size),
      referralEarned = refs.filter { it.rewarded }.sumOf { it.rewardAmount },
    )
  }

  suspend fun getMyReferrals(userId: String): List<ReferralEntry> {
    if (supabase.isConfigured) {
      return runCatching {
        withTokenRetry {
          supabase.api!!.getMyReferrals().map {
            ReferralEntry(
              id = it.id,
              referredName = it.referredName,
              referredUid = it.referredUid,
              rewarded = it.rewarded,
              rewardAmount = it.rewardAmount,
              createdAtMs = CoimaxFormat.parseIsoToMs(it.createdAt),
            )
          }
        }
      }.getOrDefault(emptyList())
    }
    return dao.getReferralsForInviter(userId).map {
      ReferralEntry(
        id = it.id,
        referredName = it.referredName,
        referredUid = it.referredUid,
        rewarded = it.rewarded,
        rewardAmount = it.rewardAmount,
        createdAtMs = it.createdAtMs,
      )
    }
  }

  suspend fun getActivePlans(userId: String): List<ActivePlan> {
    if (supabase.isConfigured) {
      return runCatching {
        withTokenRetry {
          supabase.api!!.getUserPlans("eq.$userId").map {
            val durVal = it.durationValue ?: it.totalDays
            val durUnit = DurationUnit.fromRaw(it.durationUnit)
            val durSec = it.durationSeconds ?: (durVal * durUnit.secondsPerUnit)
            ActivePlan(
              id = it.id,
              userId = it.userId,
              planId = it.planId.orEmpty(),
              category = PlanCategory.fromRaw(it.category),
              planAmount = it.planAmount.roundToInt(),
              planName = it.planName,
              dailyRate = it.dailyRate,
              totalDays = it.totalDays,
              daysCredited = it.daysCredited,
              durationValue = durVal,
              durationUnit = durUnit,
              durationSeconds = durSec,
              imageUrl = it.imageUrl.orEmpty(),
              startedAtMs = CoimaxFormat.parseIsoToMs(it.startedAt),
            )
          }
        }
      }.getOrDefault(emptyList())
    }
    return dao.getPlansForUser(userId).map { it.toModel() }
  }

  suspend fun getUserDeposits(userId: String): List<DepositRequest> {
    if (supabase.isConfigured) {
      return runCatching {
        withTokenRetry {
          supabase.api!!.getDeposits("eq.$userId").map {
            DepositRequest(it.id, it.userId, "", "", it.amount, it.utr, RequestStatus.fromRaw(it.status), CoimaxFormat.parseIsoToMs(it.createdAt))
          }
        }
      }.getOrDefault(emptyList())
    }
    return dao.getDepositsForUser(userId).map { it.toModel() }
  }

  suspend fun getUserWithdrawals(userId: String): List<WithdrawRequest> {
    if (supabase.isConfigured) {
      return runCatching {
        withTokenRetry {
          supabase.api!!.getWithdrawals("eq.$userId").map {
            WithdrawRequest(it.id, it.userId, "", "", it.amount, it.upiId, RequestStatus.fromRaw(it.status), CoimaxFormat.parseIsoToMs(it.createdAt))
          }
        }
      }.getOrDefault(emptyList())
    }
    return dao.getWithdrawalsForUser(userId).map { it.toModel() }
  }

  suspend fun getUserLedger(userId: String): List<LedgerEntry> {
    if (supabase.isConfigured) {
      return runCatching {
        withTokenRetry {
          supabase.api!!.getLedger("eq.$userId").map {
            LedgerEntry(it.id, it.userId, it.kind, it.amount, it.note, it.status.orEmpty(), CoimaxFormat.parseIsoToMs(it.createdAt))
          }
        }
      }.getOrDefault(emptyList())
    }
    return dao.getLedgerForUser(userId).map {
      LedgerEntry(it.id, it.userId, it.title, it.amount, it.note, it.status, it.createdAtMs)
    }
  }

  suspend fun getUserNotifications(userId: String): List<NotificationItem> {
    val localReadIds = prefs.getReadNotificationIds(userId)
    if (supabase.isConfigured) {
      return runCatching {
        withTokenRetry {
          supabase.api!!.getNotifications("eq.$userId").map {
            NotificationItem(
              id = it.id,
              userId = it.userId,
              message = it.message,
              isRead = (it.isRead == true) || localReadIds.contains(it.id),
              createdAtMs = CoimaxFormat.parseIsoToMs(it.createdAt),
            )
          }
        }
      }.getOrDefault(emptyList())
    }
    val cutoff = System.currentTimeMillis() - 7L * 24L * 60L * 60L * 1000L
    return dao.getNotificationsForUser(userId, cutoff).map {
      NotificationItem(it.id, it.userId, it.message, it.isRead || localReadIds.contains(it.id), it.createdAtMs)
    }
  }

  suspend fun markAllNotificationsRead(userId: String, ids: List<String>) {
    prefs.markNotificationsRead(userId, ids)
    if (supabase.isConfigured) {
      runCatching { withTokenRetry { supabase.api!!.markAllNotificationsRead() } }
    } else {
      dao.markAllNotificationsRead(userId)
    }
  }

  // ---- USER ACTIONS ----
  suspend fun updateSavedUpi(userId: String, upiId: String): Result<UserProfile> = safeCall {
    val trimmed = upiId.trim()
    require(SecurityUtils.isValidUpi(trimmed)) { "Enter a valid UPI ID (e.g. name@upi)." }
    if (supabase.isConfigured) {
      withTokenRetry { supabase.api!!.updateProfile("eq.$userId", ProfilePatchBody(savedUpi = trimmed)) }
      return@safeCall loadUserProfile(userId)
    }
    val user = dao.getUserById(userId) ?: error("User not found.")
    dao.updateUser(user.copy(savedUpi = trimmed))
    loadUserProfile(userId)
  }

  suspend fun updateAvatarUri(userId: String, uri: String): Result<UserProfile> = safeCall {
    prefs.setAvatarUri(userId, uri)
    if (supabase.isConfigured) {
      if (uri.startsWith("preset:") || uri.startsWith("https://")) {
        runCatching { supabase.api!!.updateProfile("eq.$userId", ProfilePatchBody(avatarUrl = uri)) }
      }
      return@safeCall loadUserProfile(userId)
    }
    val user = dao.getUserById(userId) ?: error("User not found.")
    dao.updateUser(user.copy(avatarUri = uri))
    loadUserProfile(userId)
  }

  suspend fun submitDeposit(userId: String, amount: Double, utr: String): Result<String> = safeCall {
    val cfg = getConfig()
    require(amount in cfg.minDep..cfg.maxDep) {
      "Deposit must be between ₹${cfg.minDep.roundToInt()} and ₹${cfg.maxDep.roundToInt()}."
    }
    val cleanUtr = utr.trim().uppercase()
    require(cleanUtr.length in 8..24 && cleanUtr.all { it.isLetterOrDigit() }) {
      "Enter a valid 8–24 character UTR / Transaction ID."
    }

    if (supabase.isConfigured) {
      withTokenRetry { supabase.api!!.requestDeposit(RequestDepositRpc(amount, cleanUtr)) }
      return@safeCall "Deposit of ₹${amount.roundToInt()} submitted for verification!"
    }

    require(dao.getDepositByUtr(cleanUtr) == null) { "This UTR has already been submitted." }
    val user = dao.getUserById(userId) ?: error("User not found.")
    val now = System.currentTimeMillis()
    val autoApprove = cfg.depositMode == "auto"
    val status = if (autoApprove) RequestStatus.APPROVED else RequestStatus.PENDING
    dao.insertDeposit(
      DepositEntity(
        id = "DEP$now",
        userId = userId,
        userUid = user.uid,
        userName = user.name,
        amount = amount,
        utr = cleanUtr,
        status = status.raw,
        createdAtMs = now,
      )
    )
    if (autoApprove) {
      dao.updateUser(user.copy(balance = user.balance + amount))
      dao.insertLedger(
        LedgerEntity(UUID.randomUUID().toString(), userId, "Deposit approved", amount, "UTR: $cleanUtr", "approved", now)
      )
      dao.insertNotification(
        NotificationEntity(UUID.randomUUID().toString(), userId, "Deposit ₹${amount.roundToInt()} approved & credited!", false, now)
      )
      "Deposit of ₹${amount.roundToInt()} approved & credited instantly!"
    } else {
      dao.insertLedger(
        LedgerEntity(UUID.randomUUID().toString(), userId, "Deposit pending", amount, "UTR: $cleanUtr", "pending", now)
      )
      dao.insertNotification(
        NotificationEntity(UUID.randomUUID().toString(), userId, "Deposit ₹${amount.roundToInt()} submitted – pending verification", false, now)
      )
      "Deposit of ₹${amount.roundToInt()} submitted! Pending verification."
    }
  }

  suspend fun submitWithdraw(userId: String, amount: Double, upiId: String): Result<String> = safeCall {
    val cfg = getConfig()
    require(amount in cfg.minWit..cfg.maxWit) {
      "Withdrawal must be between ₹${cfg.minWit.roundToInt()} and ₹${cfg.maxWit.roundToInt()}."
    }
    val cleanUpi = upiId.trim()
    require(SecurityUtils.isValidUpi(cleanUpi)) { "Enter a valid UPI ID (e.g. name@upi)." }

    if (supabase.isConfigured) {
      withTokenRetry { supabase.api!!.requestWithdraw(RequestWithdrawRpc(amount, cleanUpi)) }
      return@safeCall "Withdrawal of ₹${amount.roundToInt()} submitted for payout!"
    }

    val user = dao.getUserById(userId) ?: error("User not found.")
    require(user.balance >= amount) { "Insufficient balance. Available: ₹${user.balance.roundToInt()}" }
    val now = System.currentTimeMillis()
    val autoPaid = cfg.withdrawMode == "auto"
    val status = if (autoPaid) RequestStatus.APPROVED else RequestStatus.PENDING
    dao.updateUser(user.copy(balance = user.balance - amount, savedUpi = cleanUpi))
    dao.insertWithdraw(
      WithdrawEntity(
        id = "WIT$now",
        userId = userId,
        userUid = user.uid,
        userName = user.name,
        amount = amount,
        upiId = cleanUpi,
        status = status.raw,
        createdAtMs = now,
      )
    )
    if (autoPaid) {
      dao.insertLedger(
        LedgerEntity(UUID.randomUUID().toString(), userId, "Withdraw approved", -amount, "Paid to $cleanUpi", "approved", now)
      )
      dao.insertNotification(
        NotificationEntity(UUID.randomUUID().toString(), userId, "Withdrawal ₹${amount.roundToInt()} processed & paid!", false, now)
      )
      "Withdrawal of ₹${amount.roundToInt()} processed automatically!"
    } else {
      dao.insertLedger(
        LedgerEntity(UUID.randomUUID().toString(), userId, "Withdraw pending", -amount, "UPI: $cleanUpi", "pending", now)
      )
      dao.insertNotification(
        NotificationEntity(UUID.randomUUID().toString(), userId, "Withdrawal ₹${amount.roundToInt()} submitted – pending payout", false, now)
      )
      "Withdrawal of ₹${amount.roundToInt()} submitted and pending payout."
    }
  }

  suspend fun buyPlan(userId: String, plan: PlanSpec): Result<String> = safeCall {
    if (supabase.isConfigured) {
      withTokenRetry { supabase.api!!.buyPlan(BuyPlanRpc(plan.amount.toDouble(), plan.name)) }
      return@safeCall "${plan.name} activated for ${plan.formattedDuration()}!"
    }
    val cfg = ensureLocalConfig()
    val user = dao.getUserById(userId) ?: error("User not found.")
    val existing = dao.getPlansForUser(userId).any {
      it.planId == plan.id || (it.planAmount == plan.amount && it.planName.equals(plan.name, ignoreCase = true))
    }
    require(!existing) { "${plan.name} plan is already active." }
    require(user.balance >= plan.amount) { "Insufficient balance. Please deposit first." }
    val now = System.currentTimeMillis()
    val isFirstPlan = dao.getPlansForUser(userId).isEmpty()
    dao.updateUser(
      user.copy(
        balance = user.balance - plan.amount,
        scratchExtra = user.scratchExtra + 1,
        referralRewarded = user.referralRewarded || isFirstPlan,
      )
    )
    dao.insertPlan(
      ActivePlanEntity(
        id = UUID.randomUUID().toString(),
        userId = userId,
        planId = plan.id,
        category = plan.category.raw,
        planAmount = plan.amount,
        planName = plan.name,
        dailyRate = plan.dailyRate,
        totalDays = plan.totalCycles(),
        daysCredited = 0,
        durationValue = plan.durationValue,
        durationUnit = plan.durationUnit.raw,
        durationSeconds = plan.durationSeconds,
        imageUrl = plan.imageUrl,
        startedAtMs = now,
      )
    )
    dao.insertLedger(
      LedgerEntity(
        UUID.randomUUID().toString(),
        userId,
        "Bought ${plan.name}",
        -plan.amount.toDouble(),
        "${plan.formattedDuration()} · ${plan.formattedRate()} per ${plan.durationUnit.shortLabel}",
        "approved",
        now,
      )
    )
    dao.insertNotification(
      NotificationEntity(UUID.randomUUID().toString(), userId, "${plan.name} (₹${plan.amount}) activated! +1 bonus scratch card.", false, now)
    )

    // Award referral bonus + count/username to inviter when referee buys their first plan
    if (!user.referralRewarded && user.referredById != null) {
      val inviter = dao.getUserById(user.referredById)
      if (inviter != null) {
        val bonus = cfg.refBonus
        dao.updateUser(inviter.copy(balance = inviter.balance + bonus))
        val prevEvent = dao.getReferralEventByReferredUser(userId)
        dao.upsertReferralEvent(
          (prevEvent ?: ReferralEventEntity(
            id = UUID.randomUUID().toString(),
            inviterId = inviter.id,
            referredUserId = userId,
            referredName = user.name,
            referredUid = user.uid,
            rewarded = false,
            rewardAmount = 0.0,
            createdAtMs = now,
          )).copy(rewarded = true, rewardAmount = bonus)
        )
        dao.insertLedger(
          LedgerEntity(UUID.randomUUID().toString(), inviter.id, "Referral bonus", bonus, "From ${user.name} (${user.uid})", "approved", now)
        )
        dao.insertNotification(
          NotificationEntity(UUID.randomUUID().toString(), inviter.id, "You earned ₹${bonus.roundToInt()} referral bonus from ${user.name}!", false, now)
        )
      }
    }
    "${plan.name} activated for ${plan.formattedDuration()}!"
  }

  suspend fun tradeCoin(userId: String, isBuy: Boolean, qty: Int, currentPrice: Double): Result<Double> = safeCall {
    require(qty >= 1) { "Enter quantity of at least 1." }
    if (supabase.isConfigured) {
      val result = try {
        withTokenRetry {
          supabase.api!!.tradeCoinV2(TradeCoinV2Rpc(buy = isBuy, qty = qty, marketPrice = currentPrice))
        }
      } catch (e: HttpException) {
        if (e.code() == 404) {
          withTokenRetry { supabase.api!!.tradeCoin(TradeCoinRpc(buy = isBuy, qty = qty)) }
        } else {
          throw e
        }
      }
      return@safeCall result.price
    }
    val user = dao.getUserById(userId) ?: error("User not found.")
    val total = qty * currentPrice
    val now = System.currentTimeMillis()
    if (isBuy) {
      require(user.balance >= total) { "Insufficient balance for $qty coins (₹${total.roundToInt()})." }
      dao.updateUser(
        user.copy(balance = user.balance - total, coinQty = user.coinQty + qty, coinCost = user.coinCost + total)
      )
      dao.insertLedger(
        LedgerEntity(UUID.randomUUID().toString(), userId, "Buy $qty coins", -total, "@ ₹${"%.2f".format(Locale.US, currentPrice)}", "approved", now)
      )
    } else {
      require(user.coinQty >= qty) { "Not enough coins to sell." }
      val avgCost = if (user.coinQty > 0) user.coinCost / user.coinQty else 0.0
      dao.updateUser(
        user.copy(
          balance = user.balance + total,
          coinQty = user.coinQty - qty,
          coinCost = max(0.0, user.coinCost - avgCost * qty),
        )
      )
      dao.insertLedger(
        LedgerEntity(UUID.randomUUID().toString(), userId, "Sell $qty coins", total, "@ ₹${"%.2f".format(Locale.US, currentPrice)}", "approved", now)
      )
    }
    currentPrice
  }

  suspend fun claimScratchCard(userId: String): Result<Int> = safeCall {
    if (supabase.isConfigured) {
      return@safeCall withTokenRetry { supabase.api!!.claimScratch().reward }
    }
    val user = dao.getUserById(userId) ?: error("User not found.")
    val today = todayKey()
    val hasDaily = user.scratchDay != today
    val hasExtra = user.scratchExtra > 0
    require(hasDaily || hasExtra) { "No scratch cards left today." }

    val usedToday = if (user.scratchDay == today) user.scratchUsedToday else 0
    val reward = kotlin.random.Random.nextInt(1, 51)
    val nextExtra = if (hasDaily) user.scratchExtra else max(0, user.scratchExtra - 1)
    val now = System.currentTimeMillis()

    dao.updateUser(
      user.copy(
        balance = user.balance + reward,
        scratchDay = today,
        scratchExtra = nextExtra,
        scratchUsedToday = usedToday + 1,
      )
    )
    dao.insertLedger(
      LedgerEntity(UUID.randomUUID().toString(), userId, "Scratch reward", reward.toDouble(), "Card #${usedToday + 1}", "approved", now)
    )
    dao.insertNotification(
      NotificationEntity(UUID.randomUUID().toString(), userId, "You won ₹$reward from a scratch card!", false, now)
    )
    reward
  }

  private suspend fun accruePlanEarningsLocal(userId: String) {
    val cfg = ensureLocalConfig()
    if (cfg.payoutMode == "manual") return
    creditDueForUserLocal(userId)
  }

  private suspend fun creditDueForUserLocal(userId: String) {
    val user = dao.getUserById(userId) ?: return
    val plans = dao.getPlansForUser(userId)
    val now = System.currentTimeMillis()
    var bonus = 0.0
    plans.forEach { plan ->
      val unit = DurationUnit.fromRaw(plan.durationUnit)
      val cycleMs = unit.secondsPerUnit.coerceAtLeast(1L) * 1000L
      val cyclesElapsed =
        if (unit == DurationUnit.DAY) {
          val todayStart = CoimaxFormat.startOfDayIstMs(now)
          val startDay = CoimaxFormat.startOfDayIstMs(plan.startedAtMs)
          kotlin.math.round((todayStart - startDay) / 86_400_000.0).toInt().coerceAtLeast(0)
        } else {
          ((now - plan.startedAtMs) / cycleMs).toInt().coerceAtLeast(0)
        }
      val capped = min(plan.totalDays, cyclesElapsed)
      if (capped > plan.daysCredited) {
        val diff = capped - plan.daysCredited
        val earned = diff * plan.planAmount * plan.dailyRate
        dao.updatePlan(plan.copy(daysCredited = capped))
        bonus += earned
        dao.insertLedger(
          LedgerEntity(UUID.randomUUID().toString(), userId, "Plan return (${plan.planName})", earned, "$diff ${unit.shortLabel}(s) @ ${"%.1f".format(plan.dailyRate * 100)}%", "approved", now)
        )
        dao.insertNotification(
          NotificationEntity(UUID.randomUUID().toString(), userId, "${plan.planName} income ₹${earned.roundToInt()} credited!", false, now)
        )
      }
    }
    if (bonus > 0) dao.updateUser(user.copy(balance = user.balance + bonus))
  }

  // ---- ADMIN SECURITY & OPS ----
  suspend fun hasLocalAdminPasscode(): Boolean = prefs.getAdminCredential() != null

  suspend fun claimLocalAdminPasscode(passcode: String): Result<Unit> = runCatching {
    require(passcode.length >= 6) { "Admin passcode must be at least 6 characters." }
    require(prefs.getAdminCredential() == null) { "Admin passcode is already claimed." }
    val salt = SecurityUtils.generateSalt()
    val hash = SecurityUtils.hashSecret(passcode, salt)
    prefs.saveAdminCredential(hash, salt)
  }

  suspend fun verifyAdminAccess(passcodeInput: String?): Result<Boolean> = safeCall {
    if (supabase.isConfigured) {
      return@safeCall withTokenRetry { supabase.api!!.adminCheckRole() }
    }
    val cred = prefs.getAdminCredential() ?: error("Set an admin passcode first.")
    require(!passcodeInput.isNullOrBlank()) { "Enter your admin passcode." }
    SecurityUtils.verifySecret(passcodeInput, cred.first, cred.second)
  }

  private suspend fun fetchProfilesMap(): Map<String, ProfileDto> =
    if (supabase.isConfigured) {
      runCatching { supabase.api!!.getAllProfiles().associateBy { it.id } }.getOrDefault(emptyMap())
    } else {
      emptyMap()
    }

  suspend fun loadAdminBundle(): AdminRefreshBundle =
    coroutineScope {
      if (supabase.isConfigured) {
        val profilesDef = async {
          runCatching { withTokenRetry { supabase.api!!.getAllProfiles() } }.getOrDefault(emptyList())
        }
        val statesDef = async {
          runCatching { withTokenRetry { supabase.api!!.getAllUserStates() } }.getOrDefault(emptyList())
        }
        val allPlansDef = async {
          runCatching { withTokenRetry { supabase.api!!.getAllUserPlans() } }.getOrDefault(emptyList())
        }
        val rawDepsDef = async {
          runCatching { withTokenRetry { supabase.api!!.getDeposits(null) } }.getOrDefault(emptyList())
        }
        val rawWitsDef = async {
          runCatching { withTokenRetry { supabase.api!!.getWithdrawals(null) } }.getOrDefault(emptyList())
        }
        val overviewDef = async {
          runCatching { withTokenRetry { supabase.api!!.adminGetOverview() } }.getOrNull()
        }
        val cfgDef = async { getConfig() }
        val catalogDef = async { getCatalogPlans(includeInactive = true) }
        val gwDef = async { getGatewayConfig() }

        val profiles = profilesDef.await()
        val profilesMap = profiles.associateBy { it.id }
        val states = statesDef.await().associateBy { it.userId }
        val plansByUser = allPlansDef.await().groupBy { it.userId }
        val refCounts = profiles.filter { !it.referredBy.isNullOrBlank() }.groupingBy { it.referredBy!! }.eachCount()

        val deps = rawDepsDef.await().map {
          val p = profilesMap[it.userId]
          DepositRequest(
            id = it.id,
            userId = it.userId,
            userUid = p?.uid?.ifBlank { "CMX${it.userId.take(6).uppercase()}" } ?: "CMX${it.userId.take(6).uppercase()}",
            userName = p?.name ?: "Member",
            amount = it.amount,
            utr = it.utr,
            status = RequestStatus.fromRaw(it.status),
            createdAtMs = CoimaxFormat.parseIsoToMs(it.createdAt),
          )
        }
        val wits = rawWitsDef.await().map {
          val p = profilesMap[it.userId]
          WithdrawRequest(
            id = it.id,
            userId = it.userId,
            userUid = p?.uid?.ifBlank { "CMX${it.userId.take(6).uppercase()}" } ?: "CMX${it.userId.take(6).uppercase()}",
            userName = p?.name ?: "Member",
            amount = it.amount,
            upiId = it.upiId,
            status = RequestStatus.fromRaw(it.status),
            createdAtMs = CoimaxFormat.parseIsoToMs(it.createdAt),
          )
        }
        val depsByUser = deps.filter { it.status == RequestStatus.APPROVED }.groupBy { it.userId }
        val witsByUser = wits.filter { it.status == RequestStatus.APPROVED }.groupBy { it.userId }
        val users = profiles.map { p ->
          val st = states[p.id]
          val userPlans = plansByUser[p.id].orEmpty().map {
            ActivePlan(
              id = it.id,
              userId = it.userId,
              planId = it.planId.orEmpty(),
              category = PlanCategory.fromRaw(it.category),
              planAmount = it.planAmount.roundToInt(),
              planName = it.planName,
              dailyRate = it.dailyRate,
              totalDays = it.totalDays,
              daysCredited = it.daysCredited,
              durationValue = it.durationValue ?: it.totalDays,
              durationUnit = DurationUnit.fromRaw(it.durationUnit),
              durationSeconds = it.durationSeconds ?: (it.totalDays * 86_400L),
              imageUrl = it.imageUrl.orEmpty(),
              startedAtMs = CoimaxFormat.parseIsoToMs(it.startedAt),
            )
          }
          AdminUserSummary(
            id = p.id,
            uid = p.uid.ifBlank { "CMX${p.id.take(6).uppercase()}" },
            name = p.name,
            email = p.email ?: p.phone ?: "",
            role = p.role,
            balance = st?.balance ?: 0.0,
            coinQty = st?.coinQty ?: 0,
            savedUpi = p.savedUpi,
            referralCode = p.referralCode,
            referralsCount = refCounts[p.id] ?: 0,
            activePlans = userPlans,
            totalDeposited = depsByUser[p.id].orEmpty().sumOf { it.amount },
            totalWithdrawn = witsByUser[p.id].orEmpty().sumOf { it.amount },
          )
        }
        val liveStats = overviewDef.await()
        val overview =
          AdminOverview(
            totalUsers = liveStats?.totalUsers ?: profiles.size,
            pendingDeposits = deps.count { it.status == RequestStatus.PENDING },
            pendingWithdrawals = wits.count { it.status == RequestStatus.PENDING },
            activePlans = liveStats?.activePlans ?: plansByUser.values.sumOf { it.size },
            totalApprovedDeposits = deps.filter { it.status == RequestStatus.APPROVED }.sumOf { it.amount },
          )
        val gwResult = gwDef.await()
        AdminRefreshBundle(
          overview = overview,
          users = users,
          deposits = deps,
          withdrawals = wits,
          config = cfgDef.await(),
          catalogPlans = catalogDef.await(),
          gatewayConfig = gwResult.getOrNull(),
          gatewayError =
            if (gwResult.isFailure) "Run upgrade_v2_10_gateway_keys.sql in Supabase to manage API keys." else "",
        )
      } else {
        val deps = getAllDepositsAdmin()
        val wits = getAllWithdrawalsAdmin()
        val overview =
          AdminOverview(
            totalUsers = dao.countUsers(),
            pendingDeposits = deps.count { it.status == RequestStatus.PENDING },
            pendingWithdrawals = wits.count { it.status == RequestStatus.PENDING },
            activePlans = dao.countAllPlans(),
            totalApprovedDeposits = deps.filter { it.status == RequestStatus.APPROVED }.sumOf { it.amount },
          )
        AdminRefreshBundle(
          overview = overview,
          users = getAllUsersAdmin(),
          deposits = deps,
          withdrawals = wits,
          config = getConfig(),
          catalogPlans = getCatalogPlans(includeInactive = true),
          gatewayConfig = null,
          gatewayError = "",
        )
      }
    }

  suspend fun getAdminOverview(): AdminOverview {
    val allDeps = getAllDepositsAdmin()
    val allWits = getAllWithdrawalsAdmin()
    val liveStats =
      if (supabase.isConfigured) runCatching { supabase.api!!.adminGetOverview() }.getOrNull() else null
    return AdminOverview(
      totalUsers = if (supabase.isConfigured) (liveStats?.totalUsers ?: 0) else dao.countUsers(),
      pendingDeposits = allDeps.count { it.status == RequestStatus.PENDING },
      pendingWithdrawals = allWits.count { it.status == RequestStatus.PENDING },
      activePlans = if (supabase.isConfigured) (liveStats?.activePlans ?: 0) else dao.countAllPlans(),
      totalApprovedDeposits = allDeps.filter { it.status == RequestStatus.APPROVED }.sumOf { it.amount },
    )
  }

  suspend fun getAllUsersAdmin(): List<AdminUserSummary> {
    val deps = getAllDepositsAdmin()
    val wits = getAllWithdrawalsAdmin()
    if (supabase.isConfigured) {
      return runCatching {
        withTokenRetry {
          val profiles = supabase.api!!.getAllProfiles()
          val states = runCatching { supabase.api!!.getAllUserStates().associateBy { it.userId } }.getOrDefault(emptyMap())
          val plansByUser = runCatching { supabase.api!!.getAllUserPlans().groupBy { it.userId } }.getOrDefault(emptyMap())
          val refCounts = profiles.filter { !it.referredBy.isNullOrBlank() }.groupingBy { it.referredBy!! }.eachCount()
          profiles.map { p ->
            val st = states[p.id]
            val userPlans = plansByUser[p.id].orEmpty().map {
              ActivePlan(
                id = it.id,
                userId = it.userId,
                planId = it.planId.orEmpty(),
                category = PlanCategory.fromRaw(it.category),
                planAmount = it.planAmount.roundToInt(),
                planName = it.planName,
                dailyRate = it.dailyRate,
                totalDays = it.totalDays,
                daysCredited = it.daysCredited,
                durationValue = it.durationValue ?: it.totalDays,
                durationUnit = DurationUnit.fromRaw(it.durationUnit),
                durationSeconds = it.durationSeconds ?: (it.totalDays * 86_400L),
                imageUrl = it.imageUrl.orEmpty(),
                startedAtMs = CoimaxFormat.parseIsoToMs(it.startedAt),
              )
            }
            AdminUserSummary(
              id = p.id,
              uid = p.uid.ifBlank { "CMX${p.id.take(6).uppercase()}" },
              name = p.name,
              email = p.email ?: p.phone ?: "",
              role = p.role,
              balance = st?.balance ?: 0.0,
              coinQty = st?.coinQty ?: 0,
              savedUpi = p.savedUpi,
              referralCode = p.referralCode,
              referralsCount = refCounts[p.id] ?: 0,
              activePlans = userPlans,
              totalDeposited = deps.filter { it.userId == p.id && it.status == RequestStatus.APPROVED }.sumOf { it.amount },
              totalWithdrawn = wits.filter { it.userId == p.id && it.status == RequestStatus.APPROVED }.sumOf { it.amount },
            )
          }
        }
      }.getOrDefault(emptyList())
    }

    val allPlans = dao.getAllActivePlans().groupBy { it.userId }
    return dao.getAllUsers().map { u ->
      AdminUserSummary(
        id = u.id,
        uid = u.uid,
        name = u.name,
        email = u.identifier,
        role = u.role,
        balance = u.balance,
        coinQty = u.coinQty,
        savedUpi = u.savedUpi,
        referralCode = u.referralCode,
        referralsCount = u.referralsCount,
        activePlans = allPlans[u.id].orEmpty().map { it.toModel() },
        totalDeposited = deps.filter { it.userId == u.id && it.status == RequestStatus.APPROVED }.sumOf { it.amount },
        totalWithdrawn = wits.filter { it.userId == u.id && it.status == RequestStatus.APPROVED }.sumOf { it.amount },
      )
    }
  }

  suspend fun getAllDepositsAdmin(): List<DepositRequest> {
    if (supabase.isConfigured) {
      return runCatching {
        withTokenRetry {
          val profiles = fetchProfilesMap()
          supabase.api!!.getDeposits(null).map {
            val p = profiles[it.userId]
            DepositRequest(
              id = it.id,
              userId = it.userId,
              userUid = p?.uid?.ifBlank { "CMX${it.userId.take(6).uppercase()}" } ?: "CMX${it.userId.take(6).uppercase()}",
              userName = p?.name ?: "Member",
              amount = it.amount,
              utr = it.utr,
              status = RequestStatus.fromRaw(it.status),
              createdAtMs = CoimaxFormat.parseIsoToMs(it.createdAt),
            )
          }
        }
      }.getOrDefault(emptyList())
    }
    val usersMap = dao.getAllUsers().associateBy { it.id }
    return dao.getAllDeposits().map { d ->
      val u = usersMap[d.userId]
      d.toModel().copy(userUid = u?.uid ?: d.userUid, userName = u?.name ?: d.userName)
    }
  }

  suspend fun getAllWithdrawalsAdmin(): List<WithdrawRequest> {
    if (supabase.isConfigured) {
      return runCatching {
        withTokenRetry {
          val profiles = fetchProfilesMap()
          supabase.api!!.getWithdrawals(null).map {
            val p = profiles[it.userId]
            WithdrawRequest(
              id = it.id,
              userId = it.userId,
              userUid = p?.uid?.ifBlank { "CMX${it.userId.take(6).uppercase()}" } ?: "CMX${it.userId.take(6).uppercase()}",
              userName = p?.name ?: "Member",
              amount = it.amount,
              upiId = it.upiId,
              status = RequestStatus.fromRaw(it.status),
              createdAtMs = CoimaxFormat.parseIsoToMs(it.createdAt),
            )
          }
        }
      }.getOrDefault(emptyList())
    }
    val usersMap = dao.getAllUsers().associateBy { it.id }
    return dao.getAllWithdrawals().map { w ->
      val u = usersMap[w.userId]
      w.toModel().copy(userUid = u?.uid ?: w.userUid, userName = u?.name ?: w.userName)
    }
  }

  suspend fun reviewDeposit(depositId: String, approve: Boolean): Result<String> = safeCall {
    if (supabase.isConfigured) {
      withTokenRetry { supabase.api!!.adminReviewDeposit(AdminReviewDepositRpc(depositId, approve)) }
      return@safeCall if (approve) "Deposit approved & balance credited!" else "Deposit rejected."
    }
    val dep = dao.getDepositById(depositId) ?: error("Deposit not found.")
    require(dep.status == RequestStatus.PENDING.raw) { "Already processed." }
    val newStatus = if (approve) RequestStatus.APPROVED.raw else RequestStatus.REJECTED.raw
    dao.updateDeposit(dep.copy(status = newStatus))
    val now = System.currentTimeMillis()
    if (approve) {
      val user = dao.getUserById(dep.userId)
      if (user != null) {
        dao.updateUser(user.copy(balance = user.balance + dep.amount))
        dao.insertLedger(
          LedgerEntity(UUID.randomUUID().toString(), user.id, "Deposit approved", dep.amount, "UTR: ${dep.utr}", "approved", now)
        )
        dao.insertNotification(
          NotificationEntity(UUID.randomUUID().toString(), user.id, "Deposit ₹${dep.amount.roundToInt()} approved!", false, now)
        )
      }
      "Deposit ₹${dep.amount.roundToInt()} approved & balance credited."
    } else {
      dao.insertLedger(
        LedgerEntity(UUID.randomUUID().toString(), dep.userId, "Deposit rejected", 0.0, "UTR: ${dep.utr}", "rejected", now)
      )
      dao.insertNotification(
        NotificationEntity(UUID.randomUUID().toString(), dep.userId, "Deposit ₹${dep.amount.roundToInt()} rejected.", false, now)
      )
      "Deposit rejected."
    }
  }

  suspend fun reviewWithdraw(withdrawId: String, approve: Boolean): Result<String> = safeCall {
    if (supabase.isConfigured) {
      withTokenRetry { supabase.api!!.adminReviewWithdraw(AdminReviewWithdrawRpc(withdrawId, approve)) }
      return@safeCall if (approve) "Withdrawal approved & marked paid!" else "Withdrawal rejected & refunded."
    }
    val wit = dao.getWithdrawById(withdrawId) ?: error("Withdrawal not found.")
    require(wit.status == RequestStatus.PENDING.raw) { "Already processed." }
    val newStatus = if (approve) RequestStatus.APPROVED.raw else RequestStatus.REJECTED.raw
    dao.updateWithdraw(wit.copy(status = newStatus))
    val now = System.currentTimeMillis()
    if (approve) {
      dao.insertLedger(
        LedgerEntity(UUID.randomUUID().toString(), wit.userId, "Withdraw approved", 0.0, "Paid to ${wit.upiId}", "approved", now)
      )
      dao.insertNotification(
        NotificationEntity(UUID.randomUUID().toString(), wit.userId, "Withdrawal ₹${wit.amount.roundToInt()} approved!", false, now)
      )
      "Withdrawal marked paid."
    } else {
      val user = dao.getUserById(wit.userId)
      if (user != null) dao.updateUser(user.copy(balance = user.balance + wit.amount))
      dao.insertLedger(
        LedgerEntity(UUID.randomUUID().toString(), wit.userId, "Withdraw refunded", wit.amount, "Request rejected", "rejected", now)
      )
      dao.insertNotification(
        NotificationEntity(UUID.randomUUID().toString(), wit.userId, "Withdrawal ₹${wit.amount.roundToInt()} rejected and refunded.", false, now)
      )
      "Withdrawal rejected & refunded."
    }
  }

  suspend fun upsertCatalogPlan(plan: PlanSpec): Result<PlanSpec> = safeCall {
    require(plan.name.trim().length >= 2) { "Enter a valid plan name." }
    require(plan.amount >= 1) { "Enter a valid plan price." }
    require(plan.dailyRate >= 0.001) { "Rate must be at least 0.1%." }
    require(plan.durationValue >= 1) { "Duration must be at least 1." }
    val durSec = plan.durationValue.toLong() * plan.durationUnit.secondsPerUnit
    val normalized = plan.copy(
      id = plan.id.ifBlank { "${plan.category.raw}_${System.currentTimeMillis()}" },
      name = plan.name.trim(),
      durationSeconds = durSec,
      imageUrl = plan.imageUrl.trim(),
      isGold = plan.category == PlanCategory.VIP || plan.amount >= 2_000,
    )
    if (supabase.isConfigured) {
      val remote = runCatching {
        withTokenRetry {
          supabase.api!!.adminUpsertPlan(
            AdminUpsertPlanRpc(
              id = normalized.id,
              category = normalized.category.raw,
              amount = normalized.amount.toDouble(),
              name = normalized.name,
              dailyRate = normalized.dailyRate,
              durationValue = normalized.durationValue,
              durationUnit = normalized.durationUnit.raw,
              durationSeconds = normalized.durationSeconds,
              imageUrl = normalized.imageUrl,
              isGold = normalized.isGold,
              sortOrder = normalized.sortOrder,
              isActive = normalized.isActive,
            )
          ).toModel()
        }
      }.getOrNull()
      val saved = remote ?: normalized
      dao.upsertCatalogPlan(saved.toEntity())
      return@safeCall saved
    }
    dao.upsertCatalogPlan(normalized.toEntity())
    normalized
  }

  suspend fun deleteCatalogPlan(planId: String): Result<Unit> = safeCall {
    if (supabase.isConfigured) {
      runCatching { withTokenRetry { supabase.api!!.adminDeletePlan(AdminDeletePlanRpc(planId)) } }
    }
    dao.deleteCatalogPlan(planId)
  }

  suspend fun reorderCatalogPlans(reorderedCategoryPlans: List<PlanSpec>): Result<List<PlanSpec>> = safeCall {
    if (reorderedCategoryPlans.isEmpty()) return@safeCall dao.getAllCatalogPlans().map { it.toModel() }
    val category = reorderedCategoryPlans.first().category
    val baseOrder = if (category == PlanCategory.VIP) 1000 else 0
    val updated = reorderedCategoryPlans.mapIndexed { index, plan ->
      plan.copy(sortOrder = baseOrder + index + 1)
    }
    val changed = reorderedCategoryPlans.zip(updated).filter { (old, new) -> old.sortOrder != new.sortOrder }.map { it.second }

    // Always persist locally immediately so UI & offline mode reflect the new order
    dao.upsertCatalogPlans(updated.map { it.toEntity() })

    if (supabase.isConfigured && changed.isNotEmpty()) {
      changed.forEach { plan ->
        withTokenRetry {
          supabase.api!!.adminUpsertPlan(
            AdminUpsertPlanRpc(
              id = plan.id,
              category = plan.category.raw,
              amount = plan.amount.toDouble(),
              name = plan.name,
              dailyRate = plan.dailyRate,
              durationValue = plan.durationValue,
              durationUnit = plan.durationUnit.raw,
              durationSeconds = plan.durationSeconds,
              imageUrl = plan.imageUrl,
              isGold = plan.isGold,
              sortOrder = plan.sortOrder,
              isActive = plan.isActive,
            )
          )
        }
      }
    }
    dao.getAllCatalogPlans().map { it.toModel() }
  }

  suspend fun broadcastNotification(message: String): Result<String> = safeCall {
    val clean = message.trim()
    require(clean.length >= 3) { "Write a short notification message first." }
    if (supabase.isConfigured) {
      withTokenRetry { supabase.api!!.adminBroadcastNotification(AdminBroadcastNotificationRpc(clean)) }
      return@safeCall "Notification sent to all users!"
    }
    val now = System.currentTimeMillis()
    val users = dao.getAllUsers()
    users.forEach { u ->
      dao.insertNotification(NotificationEntity(UUID.randomUUID().toString(), u.id, clean, false, now))
    }
    "Notification sent to ${users.size} user(s)!"
  }

  suspend fun creditAllDueIncomeNow(): Result<String> = safeCall {
    if (supabase.isConfigured) {
      withTokenRetry { supabase.api!!.adminCreditDueIncomeNow() }
      return@safeCall "Due plan income credited across all users!"
    }
    dao.getAllUsers().forEach { creditDueForUserLocal(it.id) }
    "Due plan income credited for all local users!"
  }

  suspend fun updateConfig(config: AppConfig): Result<AppConfig> = safeCall {
    require(SecurityUtils.isValidUpi(config.upiId)) { "Enter a valid UPI ID." }
    require(config.tradePrice in 1.0..10_000_000.0) { "Enter a valid trade price." }
    require(config.planDailyRate >= 0.001) { "Daily rate must be at least 0.1%." }
    require(config.planDays >= 1) { "Plan duration must be at least 1 day." }
    require(config.minDep > 0 && config.maxDep >= config.minDep) { "Invalid deposit limits." }
    require(config.minWit > 0 && config.maxWit >= config.minWit) { "Invalid withdrawal limits." }

    val cleanConfig = config.copy(
      appName = config.appName.trim().ifBlank { "Coimax" },
      appLogoUrl = config.appLogoUrl.trim(),
      upiId = config.upiId.trim(),
      supportTg = config.supportTg.trim(),
      popupSeconds = config.popupSeconds.coerceIn(2, 120),
    )

    if (supabase.isConfigured) {
      val updated = runCatching {
        withTokenRetry {
          supabase.api!!.adminUpdateConfigV2(
            AdminUpdateConfigV2Rpc(
              upiId = cleanConfig.upiId,
              appName = cleanConfig.appName,
              appLogoUrl = cleanConfig.appLogoUrl,
              tradePrice = cleanConfig.tradePrice,
              tradeMode = cleanConfig.tradeMode,
              refBonus = cleanConfig.refBonus,
              planDailyRate = cleanConfig.planDailyRate,
              planDays = cleanConfig.planDays,
              minDep = cleanConfig.minDep,
              maxDep = cleanConfig.maxDep,
              minWit = cleanConfig.minWit,
              maxWit = cleanConfig.maxWit,
              supportTg = cleanConfig.supportTg,
              popupEnabled = cleanConfig.popupEnabled,
              popupTitle = cleanConfig.popupTitle,
              popupMessage = cleanConfig.popupMessage,
              popupImageUrl = cleanConfig.popupImageUrl,
              popupSeconds = cleanConfig.popupSeconds,
              popupExpiresAt = if (cleanConfig.popupExpiresAtMs > 0L) CoimaxFormat.formatIsoUtc(cleanConfig.popupExpiresAtMs) else null,
              payoutMode = cleanConfig.payoutMode,
              payoutHourIst = cleanConfig.payoutHourIst,
              payoutMinuteIst = cleanConfig.payoutMinuteIst,
            )
          ).toModel()
        }
      }.getOrElse {
        // Fallback to legacy v1 RPC if user hasn't run upgrade_v2.sql yet
        withTokenRetry {
          supabase.api!!.adminUpdateConfig(
            AdminUpdateConfigRpc(
              upiId = cleanConfig.upiId,
              tradePrice = cleanConfig.tradePrice,
              refBonus = cleanConfig.refBonus,
              planDailyRate = cleanConfig.planDailyRate,
              planDays = cleanConfig.planDays,
              minDep = cleanConfig.minDep,
              maxDep = cleanConfig.maxDep,
              minWit = cleanConfig.minWit,
              maxWit = cleanConfig.maxWit,
              supportTg = cleanConfig.supportTg,
            )
          )
        }
        cleanConfig
      }
      val merged = updated.copy(
        popupImageRatio = cleanConfig.popupImageRatio.ifBlank { "16:9" },
        popupLinkUrl = cleanConfig.popupLinkUrl.trim(),
        popupLinkLabel = cleanConfig.popupLinkLabel.trim(),
        depositMode = cleanConfig.depositMode,
        withdrawMode = cleanConfig.withdrawMode,
        popupMode = cleanConfig.popupMode,
        notifyMode = cleanConfig.notifyMode,
        webPortalUrl = cleanConfig.webPortalUrl.trim(),
        appThemeKey = cleanConfig.appThemeKey.trim().lowercase().ifBlank { "blue" },
        buyButtonColorKey = cleanConfig.buyButtonColorKey.trim().lowercase().ifBlank { "green" },
        priceBadgeColorKey = cleanConfig.priceBadgeColorKey.trim().lowercase().ifBlank { "orange" },
        homeLayoutKey = cleanConfig.homeLayoutKey.coerceIn(1, 10),
        actionLayoutKey = cleanConfig.actionLayoutKey.coerceIn(1, 10),
        uiSurfaceStyle = cleanConfig.uiSurfaceStyle.trim().lowercase().ifBlank { "liquid_glass" },
        navBarStyle = cleanConfig.navBarStyle.coerceIn(1, 20),
        buttonStyle = cleanConfig.buttonStyle.trim().lowercase().ifBlank { "liquid_glass" },
        paymentGatewayEnabled = cleanConfig.paymentGatewayEnabled,
        paymentGatewayUrl = cleanConfig.paymentGatewayUrl.trim(),
        paymentGatewayLabel = cleanConfig.paymentGatewayLabel.trim().ifBlank { "Pay Online (Card / UPI)" },
        showDirectUpiButton = cleanConfig.showDirectUpiButton,
        showUpiIdCopy = cleanConfig.showUpiIdCopy,
      )
      runCatching {
        withTokenRetry {
          supabase.api!!.patchAppConfigExtras(
            AppConfigExtrasPatchBody(
              popupImageRatio = merged.popupImageRatio,
              popupLinkUrl = merged.popupLinkUrl,
              popupLinkLabel = merged.popupLinkLabel,
              depositMode = merged.depositMode,
              withdrawMode = merged.withdrawMode,
              popupMode = merged.popupMode,
              notifyMode = merged.notifyMode,
              webPortalUrl = merged.webPortalUrl,
              appThemeKey = merged.appThemeKey,
              buyButtonColorKey = merged.buyButtonColorKey,
              priceBadgeColorKey = merged.priceBadgeColorKey,
              homeLayoutKey = merged.homeLayoutKey,
              actionLayoutKey = merged.actionLayoutKey,
              uiSurfaceStyle = merged.uiSurfaceStyle,
              navBarStyle = merged.navBarStyle,
              buttonStyle = merged.buttonStyle,
              paymentGatewayEnabled = merged.paymentGatewayEnabled,
              paymentGatewayUrl = merged.paymentGatewayUrl,
              paymentGatewayLabel = merged.paymentGatewayLabel,
              showDirectUpiButton = merged.showDirectUpiButton,
              showUpiIdCopy = merged.showUpiIdCopy,
            )
          )
        }
      }
      dao.upsertConfig(merged.toEntity())
      return@safeCall merged
    }

    dao.upsertConfig(cleanConfig.toEntity())
    cleanConfig
  }

  private fun GatewayConfigDto.toModel(): GatewayConfigStatus =
    GatewayConfigStatus(
      providerName = providerName.orEmpty().ifBlank { "TTPay" },
      apiBaseUrl = apiBaseUrl.orEmpty(),
      payinEnabled = payinEnabled == true,
      payoutEnabled = payoutEnabled == true,
      hasPayinKey = hasPayinKey == true,
      payinKeyTail = payinKeyTail.orEmpty(),
      hasPayoutKey = hasPayoutKey == true,
      payoutKeyTail = payoutKeyTail.orEmpty(),
      hasWebhookSecret = hasWebhookSecret == true,
      webhookSecretTail = webhookSecretTail.orEmpty(),
      updatedAt = updatedAt.orEmpty(),
    )

  suspend fun getGatewayConfig(): Result<GatewayConfigStatus> = safeCall {
    require(supabase.isConfigured) { "Live Supabase backend is required for gateway API keys." }
    withTokenRetry { supabase.api!!.adminGetGatewayConfig().toModel() }
  }

  suspend fun saveGatewayConfig(
    providerName: String,
    apiBaseUrl: String,
    payinEnabled: Boolean,
    payoutEnabled: Boolean,
    payinKey: String,
    payoutKey: String,
    webhookSecret: String,
  ): Result<GatewayConfigStatus> = safeCall {
    require(supabase.isConfigured) { "Live Supabase backend is required for gateway API keys." }
    val cleanUrl = apiBaseUrl.trim()
    if (cleanUrl.isNotBlank()) {
      require(cleanUrl.startsWith("https://", ignoreCase = true)) { "API Base URL must start with https://" }
    }
    if (payinEnabled || payoutEnabled) {
      require(cleanUrl.isNotBlank()) { "Enter the https:// API Base URL before turning gateway ON." }
    }
    withTokenRetry {
      supabase.api!!.adminSetGatewayConfig(
        AdminSetGatewayConfigRpc(
          providerName = providerName.trim().ifBlank { "TTPay" },
          apiBaseUrl = cleanUrl,
          payinEnabled = payinEnabled,
          payoutEnabled = payoutEnabled,
          payinKey = payinKey.trim(),
          payoutKey = payoutKey.trim(),
          webhookSecret = webhookSecret.trim(),
        )
      ).toModel()
    }
  }

  suspend fun clearGatewayKeys(): Result<GatewayConfigStatus> = safeCall {
    require(supabase.isConfigured) { "Live Supabase backend is required for gateway API keys." }
    withTokenRetry { supabase.api!!.adminClearGatewayKeys().toModel() }
  }

  suspend fun getSavedGatewayPhone(userId: String): String = prefs.getGatewayPhone(userId)

  suspend fun saveGatewayPhone(userId: String, phone: String) = prefs.setGatewayPhone(userId, phone)

  suspend fun registerAdminPushToken(token: String) {
    val clean = token.trim()
    if (clean.length < 20) return
    prefs.setFcmToken(clean)
    if (!supabase.isConfigured) return
    runCatching {
      withTokenRetry {
        supabase.api!!.registerAdminPushToken(RegisterPushTokenRpc(token = clean, platform = "android"))
      }
    }
  }

  suspend fun unregisterAdminPushToken() {
    val token = prefs.getFcmToken().trim()
    if (token.length < 20 || !supabase.isConfigured) return
    runCatching {
      withTokenRetry {
        supabase.api!!.unregisterAdminPushToken(UnregisterPushTokenRpc(token = token))
      }
    }
  }

  suspend fun createGatewayPayin(
    amount: Double,
    customerPhone: String,
    customerName: String,
    customerEmail: String,
    returnUrl: String = "",
  ): Result<CreateGatewayPayinResponse> = runCatching {
    require(supabase.isConfigured) { "Live Supabase connection required for online gateway." }
    val digits = customerPhone.filter { it.isDigit() }
    val cleanPhone = if (digits.length >= 10) digits.takeLast(10) else ""

    val resp = try {
      withTokenRetry {
        supabase.api!!.createGatewayPayin(
          CreateGatewayPayinBody(
            amount = amount,
            customerPhone = cleanPhone,
            customerName = customerName.trim().take(80),
            customerEmail = customerEmail.trim().take(120),
            returnUrl = returnUrl.trim(),
          )
        )
      }
    } catch (e: HttpException) {
      val errText = runCatching { e.response()?.errorBody()?.string().orEmpty() }.getOrDefault("")
      val serverMsg =
        Regex("\"error\"\\s*:\\s*\"([^\"]+)\"").find(errText)?.groupValues?.getOrNull(1)
          ?: Regex("\"message\"\\s*:\\s*\"([^\"]+)\"").find(errText)?.groupValues?.getOrNull(1)
      when {
        e.code() == 503 -> error(serverMsg ?: "Online gateway is currently paused. Use QR or UPI above.")
        !serverMsg.isNullOrBlank() -> error(serverMsg)
        else -> error("Gateway request failed (${e.code()}). Please try QR / UPI.")
      }
    }

    val url = resp.checkoutUrl.orEmpty().trim()
    require(url.startsWith("https://", ignoreCase = true)) {
      resp.error ?: "Gateway did not return a valid checkout link."
    }
    resp
  }
}
