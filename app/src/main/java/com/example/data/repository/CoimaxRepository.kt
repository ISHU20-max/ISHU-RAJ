package com.example.data.repository

import com.example.data.local.ActivePlanEntity
import com.example.data.local.CoimaxDao
import com.example.data.local.ConfigEntity
import com.example.data.local.DepositEntity
import com.example.data.local.LedgerEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.SecurityUtils
import com.example.data.local.SessionPreferences
import com.example.data.local.UserEntity
import com.example.data.local.WithdrawEntity
import com.example.data.model.ActivePlan
import com.example.data.model.AdminOverview
import com.example.data.model.AppConfig
import com.example.data.model.BackendMode
import com.example.data.model.DepositRequest
import com.example.data.model.LedgerEntry
import com.example.data.model.NotificationItem
import com.example.data.model.RequestStatus
import com.example.data.model.UserProfile
import com.example.data.model.WithdrawRequest
import com.example.data.remote.AdminReviewDepositRpc
import com.example.data.remote.AdminReviewWithdrawRpc
import com.example.data.remote.AdminUpdateConfigRpc
import com.example.data.remote.BuyPlanRpc
import com.example.data.remote.ProfilePatchBody
import com.example.data.remote.RequestDepositRpc
import com.example.data.remote.RequestWithdrawRpc
import com.example.data.remote.SupabaseClient
import com.example.data.remote.SupabaseRecoverBody
import com.example.data.remote.SupabaseResendOtpBody
import com.example.data.remote.SupabaseSignInBody
import com.example.data.remote.SupabaseSignUpBody
import com.example.data.remote.SupabaseVerifyOtpBody
import com.example.data.remote.TradeCoinRpc
import com.example.ui.CoimaxFormat
import java.util.Locale
import java.util.UUID
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import org.json.JSONObject
import retrofit2.HttpException

class CoimaxRepository(
  private val dao: CoimaxDao,
  private val prefs: SessionPreferences,
  private val supabase: SupabaseClient,
) {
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
    val def = ConfigEntity(
      id = 1,
      upiId = "9229840449@fam",
      tradePrice = 100.0,
      refBonus = 50.0,
      planDailyRate = 0.02,
      planDays = 15,
      minDep = 100.0,
      maxDep = 100_000.0,
      minWit = 300.0,
      maxWit = 100_000.0,
      supportTg = "https://t.me/+9Mj4SLRdtOs4M2E9",
    )
    dao.upsertConfig(def)
    return def.toModel()
  }

  suspend fun getConfig(): AppConfig {
    if (supabase.isConfigured) {
      return runCatching {
        supabase.api!!.getAppConfig().firstOrNull()?.let { dto ->
          AppConfig(
            upiId = dto.upiId,
            tradePrice = dto.tradePrice,
            refBonus = dto.refBonus,
            planDailyRate = dto.planDailyRate,
            planDays = dto.planDays,
            minDep = dto.minDep,
            maxDep = dto.maxDep,
            minWit = dto.minWit,
            maxWit = dto.maxWit,
            supportTg = dto.supportTg,
          )
        } ?: ensureLocalConfig()
      }.getOrElse { ensureLocalConfig() }
    }
    return ensureLocalConfig()
  }

  suspend fun getHideBalance(): Boolean = prefs.getHideBalance()
  suspend fun setHideBalance(hidden: Boolean) = prefs.setHideBalance(hidden)

  suspend fun restoreSessionUserId(): String? {
    return if (supabase.isConfigured) prefs.restoreSupabaseSession() else prefs.getActiveUserId()
  }

  private fun readableError(e: Throwable): Exception {
    if (e is HttpException) {
      val rawBody = runCatching { e.response()?.errorBody()?.string() }.getOrNull().orEmpty()
      val detail =
        runCatching {
          val obj = JSONObject(rawBody)
          obj.optString("msg").ifBlank {
            obj.optString("error_description").ifBlank {
              obj.optString("message").ifBlank { obj.optString("error") }
            }
          }
        }.getOrNull().orEmpty()
      val msg = if (detail.isNotBlank()) "${detail} (HTTP ${e.code()})" else "Server error (HTTP ${e.code()})"
      return IllegalStateException(msg, e)
    }
    return if (e is Exception) e else IllegalStateException(e.message ?: "Request failed.", e)
  }

  private suspend fun <T> safeCall(block: suspend () -> T): Result<T> =
    try {
      Result.success(block())
    } catch (e: kotlinx.coroutines.CancellationException) {
      throw e
    } catch (e: Throwable) {
      Result.failure(readableError(e))
    }

  // ---- AUTH ----
  suspend fun signIn(identifier: String, password: String): Result<UserProfile> = safeCall {
    val cleanId = SecurityUtils.normalizeIdentifier(identifier)
    require(cleanId.isNotBlank() && password.isNotBlank()) { "Enter mobile/email and password." }

    if (supabase.isConfigured) {
      val body =
        if (SecurityUtils.isValidEmail(cleanId)) SupabaseSignInBody(email = cleanId, password = password)
        else SupabaseSignInBody(phone = cleanId, password = password)
      val resp = supabase.api!!.signInWithPassword(body)
      val userId = resp.user?.id ?: error("Invalid server response.")
      prefs.saveSupabaseSession(resp.accessToken, userId)
      return@safeCall loadUserProfile(userId)
    }

    val entity = dao.getUserByIdentifier(cleanId) ?: error("Account not found. Please sign up first.")
    val ok = SecurityUtils.verifySecret(password, entity.passwordHash, entity.passwordSalt)
    require(ok) { "Incorrect password." }
    prefs.setActiveUserId(entity.id)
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
    require(SecurityUtils.isValidEmail(cleanId)) {
      "Please enter a valid email address to sign up."
    }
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
        prefs.saveSupabaseSession(resp.accessToken, userId)
        return@safeCall false // Email confirmation disabled: signed in immediately
      }
      return@safeCall true // OTP / confirmation email sent by Supabase
    }

    require(dao.getUserByIdentifier(cleanId) == null) { "An account with this mobile/email already exists." }
    val salt = SecurityUtils.generateSalt()
    val hash = SecurityUtils.hashSecret(password, salt)
    val inviter = if (referralCode.isNotBlank()) dao.getUserByReferralCode(referralCode.trim()) else null
    val userId = UUID.randomUUID().toString()
    val now = System.currentTimeMillis()
    val entity = UserEntity(
      id = userId,
      uid = SecurityUtils.generateUid(),
      name = trimmedName,
      identifier = cleanId,
      passwordHash = hash,
      passwordSalt = salt,
      role = "user",
      referralCode = SecurityUtils.generateReferralCode(),
      referredById = inviter?.id,
      referralsCount = 0,
      balance = 0.0,
      coinQty = 0,
      coinCost = 0.0,
      scratchExtra = 0,
      scratchDay = "",
      scratchUsedToday = 0,
      savedUpi = "",
      avatarUri = "",
      createdAtMs = now,
    )
    dao.insertUser(entity)
    if (inviter != null) {
      dao.updateUser(inviter.copy(referralsCount = inviter.referralsCount + 1))
    }
    dao.insertNotification(
      NotificationEntity(UUID.randomUUID().toString(), userId, "Welcome to Coimax!", now)
    )
    prefs.setActiveUserId(userId)
    false // created immediately in local preview mode
  }

  suspend fun verifyOtp(
    destination: String,
    token: String,
    isPasswordReset: Boolean,
  ): Result<UserProfile?> = safeCall {
    require(token.length == 6 && token.all { it.isDigit() }) { "Enter the 6-digit OTP code." }
    if (!supabase.isConfigured) {
      error("OTP verification requires live Supabase connection.")
    }
    val cleanId = SecurityUtils.normalizeIdentifier(destination)
    val isEmail = SecurityUtils.isValidEmail(cleanId)
    val type = if (isPasswordReset) "recovery" else if (isEmail) "signup" else "sms"
    val resp =
      supabase.api!!.verifyOtp(
        SupabaseVerifyOtpBody(
          type = type,
          token = token,
          email = if (isEmail) cleanId else null,
          phone = if (!isEmail) cleanId else null,
        )
      )
    val userId = resp.user?.id ?: return@safeCall null
    prefs.saveSupabaseSession(resp.accessToken, userId)
    loadUserProfile(userId)
  }

  suspend fun resendOtp(destination: String): Result<String> = safeCall {
    if (!supabase.isConfigured) {
      error("OTP resend requires live Supabase connection.")
    }
    val cleanId = SecurityUtils.normalizeIdentifier(destination)
    val isEmail = SecurityUtils.isValidEmail(cleanId)
    supabase.api!!.resendOtp(
      SupabaseResendOtpBody(
        type = if (isEmail) "signup" else "sms",
        email = if (isEmail) cleanId else null,
        phone = if (!isEmail) cleanId else null,
      )
    )
    "New 6-digit OTP sent to $cleanId."
  }

  suspend fun resetPassword(identifier: String, newPassword: String): Result<String> = safeCall {
    val cleanId = SecurityUtils.normalizeIdentifier(identifier)
    require(SecurityUtils.isValidEmail(cleanId) || SecurityUtils.isValidPhone(cleanId)) {
      "Enter a registered mobile number or email."
    }
    if (supabase.isConfigured) {
      require(SecurityUtils.isValidEmail(cleanId)) {
        "Password reset emails are sent to registered email addresses in live mode."
      }
      supabase.api!!.recoverPassword(SupabaseRecoverBody(email = cleanId))
      return@safeCall "Password reset email sent. Check your inbox."
    }
    require(newPassword.length >= 8) { "New password must be at least 8 characters." }
    val existing = dao.getUserByIdentifier(cleanId) ?: error("No local account found for this identifier.")
    val salt = SecurityUtils.generateSalt()
    val hash = SecurityUtils.hashSecret(newPassword, salt)
    dao.updateUser(existing.copy(passwordHash = hash, passwordSalt = salt))
    "Password updated successfully. You can log in now."
  }

  suspend fun signOut() {
    if (supabase.isConfigured) {
      runCatching { supabase.api!!.signOut() }
    }
    prefs.clearSession()
  }

  // ---- DATA LOAD ----
  suspend fun loadUserProfile(userId: String): UserProfile {
    if (supabase.isConfigured) {
      // Idempotent server-side IST midnight payout check before reading latest wallet state
      runCatching { supabase.api!!.accrueMyPlanEarnings() }
      val profile = supabase.api!!.getProfileById("eq.$userId").firstOrNull()
        ?: error("Profile not found on server.")
      val state = supabase.api!!.getUserState("eq.$userId").firstOrNull()
      val persistedAvatar = prefs.getAvatarUri(userId).ifBlank { profile.avatarUrl }
      return UserProfile(
        id = profile.id,
        uid = profile.uid,
        name = profile.name,
        identifier = profile.email ?: profile.phone ?: "",
        role = profile.role,
        referralCode = profile.referralCode,
        balance = state?.balance ?: 0.0,
        coinQty = state?.coinQty ?: 0,
        coinCost = state?.coinCost ?: 0.0,
        scratchExtra = state?.scratchExtra ?: 0,
        scratchDay = state?.scratchDay ?: "",
        scratchUsedToday = state?.scratchUsedToday ?: 0,
        savedUpi = profile.savedUpi,
        avatarUri = persistedAvatar,
      )
    }
    accruePlanEarningsLocal(userId)
    return dao.getUserById(userId)?.toModel() ?: error("Local user missing.")
  }

  suspend fun getActivePlans(userId: String): List<ActivePlan> {
    if (supabase.isConfigured) {
      return runCatching {
        supabase.api!!.getUserPlans("eq.$userId").map {
          ActivePlan(
            id = it.id,
            userId = it.userId,
            planAmount = it.planAmount.roundToInt(),
            planName = it.planName,
            dailyRate = it.dailyRate,
            totalDays = it.totalDays,
            daysCredited = it.daysCredited,
            startedAtMs = CoimaxFormat.parseIsoToMs(it.startedAt),
          )
        }
      }.getOrDefault(emptyList())
    }
    return dao.getPlansForUser(userId).map {
      ActivePlan(it.id, it.userId, it.planAmount, it.planName, it.dailyRate, it.totalDays, it.daysCredited, it.startedAtMs)
    }
  }

  suspend fun getUserDeposits(userId: String): List<DepositRequest> {
    if (supabase.isConfigured) {
      return runCatching {
        supabase.api!!.getDeposits("eq.$userId").map {
          DepositRequest(it.id, it.userId, "", "", it.amount, it.utr, RequestStatus.fromRaw(it.status), CoimaxFormat.parseIsoToMs(it.createdAt))
        }
      }.getOrDefault(emptyList())
    }
    return dao.getDepositsForUser(userId).map { it.toModel() }
  }

  suspend fun getUserWithdrawals(userId: String): List<WithdrawRequest> {
    if (supabase.isConfigured) {
      return runCatching {
        supabase.api!!.getWithdrawals("eq.$userId").map {
          WithdrawRequest(it.id, it.userId, "", "", it.amount, it.upiId, RequestStatus.fromRaw(it.status), CoimaxFormat.parseIsoToMs(it.createdAt))
        }
      }.getOrDefault(emptyList())
    }
    return dao.getWithdrawalsForUser(userId).map { it.toModel() }
  }

  suspend fun getUserLedger(userId: String): List<LedgerEntry> {
    if (supabase.isConfigured) {
      return runCatching {
        supabase.api!!.getLedger("eq.$userId").map {
          LedgerEntry(it.id, it.userId, it.kind, it.amount, it.note, "", CoimaxFormat.parseIsoToMs(it.createdAt))
        }
      }.getOrDefault(emptyList())
    }
    return dao.getLedgerForUser(userId).map {
      LedgerEntry(it.id, it.userId, it.title, it.amount, it.note, it.status, it.createdAtMs)
    }
  }

  suspend fun getUserNotifications(userId: String): List<NotificationItem> {
    if (supabase.isConfigured) {
      return runCatching {
        supabase.api!!.getNotifications("eq.$userId").map {
          NotificationItem(it.id, it.userId, it.message, CoimaxFormat.parseIsoToMs(it.createdAt))
        }
      }.getOrDefault(emptyList())
    }
    val cutoff = System.currentTimeMillis() - 48L * 60L * 60L * 1000L
    return dao.getNotificationsForUser(userId, cutoff).map {
      NotificationItem(it.id, it.userId, it.message, it.createdAtMs)
    }
  }

  // ---- USER ACTIONS ----
  suspend fun updateName(userId: String, newName: String): Result<UserProfile> = safeCall {
    val trimmed = newName.trim()
    require(trimmed.length in 2..24) { "Name must be between 2 and 24 characters." }
    if (supabase.isConfigured) {
      supabase.api!!.updateProfile("eq.$userId", ProfilePatchBody(name = trimmed))
      return@safeCall loadUserProfile(userId)
    }
    val user = dao.getUserById(userId) ?: error("User not found.")
    dao.updateUser(user.copy(name = trimmed))
    dao.getUserById(userId)!!.toModel()
  }

  suspend fun updateSavedUpi(userId: String, upiId: String): Result<UserProfile> = safeCall {
    val trimmed = upiId.trim()
    require(SecurityUtils.isValidUpi(trimmed)) { "Enter a valid UPI ID (e.g. name@upi)." }
    if (supabase.isConfigured) {
      supabase.api!!.updateProfile("eq.$userId", ProfilePatchBody(savedUpi = trimmed))
      return@safeCall loadUserProfile(userId)
    }
    val user = dao.getUserById(userId) ?: error("User not found.")
    dao.updateUser(user.copy(savedUpi = trimmed))
    dao.getUserById(userId)!!.toModel()
  }

  suspend fun updateAvatarUri(userId: String, uri: String): Result<UserProfile> = safeCall {
    prefs.setAvatarUri(userId, uri)
    if (supabase.isConfigured) {
      return@safeCall loadUserProfile(userId)
    }
    val user = dao.getUserById(userId) ?: error("User not found.")
    dao.updateUser(user.copy(avatarUri = uri))
    dao.getUserById(userId)!!.toModel()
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
      supabase.api!!.requestDeposit(RequestDepositRpc(amount, cleanUtr))
      return@safeCall "Deposit ₹${amount.roundToInt()} submitted for admin verification."
    }

    require(dao.getDepositByUtr(cleanUtr) == null) { "This UTR has already been submitted." }
    val user = dao.getUserById(userId) ?: error("User not found.")
    val now = System.currentTimeMillis()
    dao.insertDeposit(
      DepositEntity(
        id = "DEP${now}",
        userId = userId,
        userUid = user.uid,
        userName = user.name,
        amount = amount,
        utr = cleanUtr,
        status = RequestStatus.PENDING.raw,
        createdAtMs = now,
      )
    )
    dao.insertLedger(
      LedgerEntity(UUID.randomUUID().toString(), userId, "Deposit pending", amount, "UTR: $cleanUtr", "pending", now)
    )
    dao.insertNotification(
      NotificationEntity(UUID.randomUUID().toString(), userId, "Deposit ₹${amount.roundToInt()} submitted – pending verification", now)
    )
    "Deposit ₹${amount.roundToInt()} submitted. Open Admin Panel below to approve in preview mode."
  }

  suspend fun submitWithdraw(userId: String, amount: Double, upiId: String): Result<String> = safeCall {
    val cfg = getConfig()
    require(amount in cfg.minWit..cfg.maxWit) {
      "Withdrawal must be between ₹${cfg.minWit.roundToInt()} and ₹${cfg.maxWit.roundToInt()}."
    }
    val cleanUpi = upiId.trim()
    require(SecurityUtils.isValidUpi(cleanUpi)) { "Enter a valid UPI ID (e.g. name@upi)." }

    if (supabase.isConfigured) {
      supabase.api!!.requestWithdraw(RequestWithdrawRpc(amount, cleanUpi))
      return@safeCall "Withdrawal ₹${amount.roundToInt()} submitted for verification."
    }

    val user = dao.getUserById(userId) ?: error("User not found.")
    require(user.balance >= amount) { "Insufficient balance. Available: ₹${user.balance.roundToInt()}" }
    val now = System.currentTimeMillis()
    dao.updateUser(user.copy(balance = user.balance - amount, savedUpi = cleanUpi))
    dao.insertWithdraw(
      WithdrawEntity(
        id = "WIT${now}",
        userId = userId,
        userUid = user.uid,
        userName = user.name,
        amount = amount,
        upiId = cleanUpi,
        status = RequestStatus.PENDING.raw,
        createdAtMs = now,
      )
    )
    dao.insertLedger(
      LedgerEntity(UUID.randomUUID().toString(), userId, "Withdraw pending", -amount, "UPI: $cleanUpi", "pending", now)
    )
    dao.insertNotification(
      NotificationEntity(UUID.randomUUID().toString(), userId, "Withdrawal ₹${amount.roundToInt()} submitted", now)
    )
    "Withdrawal ₹${amount.roundToInt()} submitted and pending verification."
  }

  suspend fun buyPlan(userId: String, amount: Int, planName: String): Result<String> = safeCall {
    val cfg = getConfig()
    if (supabase.isConfigured) {
      supabase.api!!.buyPlan(BuyPlanRpc(amount.toDouble(), planName))
      return@safeCall "$planName plan activated for ${cfg.planDays} days!"
    }
    val user = dao.getUserById(userId) ?: error("User not found.")
    val existing = dao.getPlansForUser(userId).any { it.planAmount == amount }
    require(!existing) { "$planName plan is already active." }
    require(user.balance >= amount) { "Insufficient balance. Please deposit first." }
    val now = System.currentTimeMillis()
    dao.updateUser(user.copy(balance = user.balance - amount, scratchExtra = user.scratchExtra + 1))
    dao.insertPlan(
      ActivePlanEntity(
        id = UUID.randomUUID().toString(),
        userId = userId,
        planAmount = amount,
        planName = planName,
        dailyRate = cfg.planDailyRate,
        totalDays = cfg.planDays,
        daysCredited = 0,
        startedAtMs = now,
      )
    )
    dao.insertLedger(
      LedgerEntity(UUID.randomUUID().toString(), userId, "Bought $planName", -amount.toDouble(), "${cfg.planDays} days · ${(cfg.planDailyRate * 100).roundToInt()}% daily", "approved", now)
    )
    dao.insertNotification(
      NotificationEntity(UUID.randomUUID().toString(), userId, "$planName plan (₹$amount) activated! +1 bonus scratch card.", now)
    )
    "$planName plan activated! You also earned +1 scratch card."
  }

  suspend fun tradeCoin(userId: String, isBuy: Boolean, qty: Int, currentPrice: Double): Result<Double> = safeCall {
    require(qty >= 1) { "Enter quantity ≥ 1." }
    if (supabase.isConfigured) {
      val result = supabase.api!!.tradeCoin(TradeCoinRpc(buy = isBuy, qty = qty))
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
      return@safeCall supabase.api!!.claimScratch().reward
    }
    val user = dao.getUserById(userId) ?: error("User not found.")
    val today = todayKey()
    val hasDaily = user.scratchDay != today
    val hasExtra = user.scratchExtra > 0
    require(hasDaily || hasExtra) { "No scratch cards left today." }

    val usedToday = if (user.scratchDay == today) user.scratchUsedToday else 0
    val reward = if (usedToday == 0) 50 else 49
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
      NotificationEntity(UUID.randomUUID().toString(), userId, "You won ₹$reward from a scratch card!", now)
    )
    reward
  }

  private suspend fun accruePlanEarningsLocal(userId: String) {
    val user = dao.getUserById(userId) ?: return
    val plans = dao.getPlansForUser(userId)
    val now = System.currentTimeMillis()
    val todayStart = CoimaxFormat.startOfDayIstMs(now)
    var bonus = 0.0
    plans.forEach { plan ->
      val planStartDay = CoimaxFormat.startOfDayIstMs(plan.startedAtMs)
      val daysPassed = kotlin.math.round((todayStart - planStartDay) / 86_400_000.0).toInt().coerceAtLeast(0)
      val elapsedDays = min(plan.totalDays, daysPassed)
      if (elapsedDays > plan.daysCredited) {
        val diff = elapsedDays - plan.daysCredited
        val earned = (diff * plan.planAmount * plan.dailyRate).roundToInt().toDouble()
        dao.updatePlan(plan.copy(daysCredited = elapsedDays))
        bonus += earned
        dao.insertLedger(
          LedgerEntity(UUID.randomUUID().toString(), userId, "Daily return (${plan.planName})", earned, "$diff day(s) @ ${(plan.dailyRate * 100).roundToInt()}%", "approved", now)
        )
        dao.insertNotification(
          NotificationEntity(UUID.randomUUID().toString(), userId, "${plan.planName} daily income ₹${earned.roundToInt()} credited!", now)
        )
      }
    }
    if (bonus > 0) {
      dao.updateUser(user.copy(balance = user.balance + bonus))
    }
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
      return@safeCall supabase.api!!.adminCheckRole()
    }
    val cred = prefs.getAdminCredential() ?: error("Set an admin passcode first.")
    require(!passcodeInput.isNullOrBlank()) { "Enter your admin passcode." }
    SecurityUtils.verifySecret(passcodeInput, cred.first, cred.second)
  }

  suspend fun getAdminOverview(): AdminOverview {
    val allDeps = getAllDepositsAdmin()
    val allWits = getAllWithdrawalsAdmin()
    val liveStats =
      if (supabase.isConfigured) {
        runCatching { supabase.api!!.adminGetOverview() }.getOrNull()
      } else {
        null
      }
    return AdminOverview(
      totalUsers = if (supabase.isConfigured) (liveStats?.totalUsers ?: 0) else dao.countUsers(),
      pendingDeposits = allDeps.count { it.status == RequestStatus.PENDING },
      pendingWithdrawals = allWits.count { it.status == RequestStatus.PENDING },
      activePlans = if (supabase.isConfigured) (liveStats?.activePlans ?: 0) else dao.countAllPlans(),
      totalApprovedDeposits = allDeps.filter { it.status == RequestStatus.APPROVED }.sumOf { it.amount },
    )
  }

  suspend fun getAllDepositsAdmin(): List<DepositRequest> {
    if (supabase.isConfigured) {
      return runCatching {
        supabase.api!!.getDeposits(null).map {
          DepositRequest(it.id, it.userId, it.userId.take(8).uppercase(), "User", it.amount, it.utr, RequestStatus.fromRaw(it.status), CoimaxFormat.parseIsoToMs(it.createdAt))
        }
      }.getOrDefault(emptyList())
    }
    return dao.getAllDeposits().map { it.toModel() }
  }

  suspend fun getAllWithdrawalsAdmin(): List<WithdrawRequest> {
    if (supabase.isConfigured) {
      return runCatching {
        supabase.api!!.getWithdrawals(null).map {
          WithdrawRequest(it.id, it.userId, it.userId.take(8).uppercase(), "User", it.amount, it.upiId, RequestStatus.fromRaw(it.status), CoimaxFormat.parseIsoToMs(it.createdAt))
        }
      }.getOrDefault(emptyList())
    }
    return dao.getAllWithdrawals().map { it.toModel() }
  }

  suspend fun reviewDeposit(depositId: String, approve: Boolean): Result<String> = safeCall {
    if (supabase.isConfigured) {
      supabase.api!!.adminReviewDeposit(AdminReviewDepositRpc(depositId, approve))
      return@safeCall if (approve) "Deposit approved on Supabase." else "Deposit rejected on Supabase."
    }
    val dep = dao.getDepositById(depositId) ?: error("Deposit not found.")
    require(dep.status == RequestStatus.PENDING.raw) { "Already processed." }
    val newStatus = if (approve) RequestStatus.APPROVED.raw else RequestStatus.REJECTED.raw
    dao.updateDeposit(dep.copy(status = newStatus))
    val now = System.currentTimeMillis()
    if (approve) {
      val wasFirst = dao.countApprovedDepositsForUser(dep.userId) == 1
      val user = dao.getUserById(dep.userId)
      if (user != null) {
        dao.updateUser(user.copy(balance = user.balance + dep.amount))
        dao.insertLedger(
          LedgerEntity(UUID.randomUUID().toString(), user.id, "Deposit approved", dep.amount, "UTR: ${dep.utr}", "approved", now)
        )
        dao.insertNotification(
          NotificationEntity(UUID.randomUUID().toString(), user.id, "Deposit ₹${dep.amount.roundToInt()} approved!", now)
        )
        if (wasFirst && user.referredById != null) {
          val inviter = dao.getUserById(user.referredById)
          val cfg = ensureLocalConfig()
          if (inviter != null) {
            dao.updateUser(inviter.copy(balance = inviter.balance + cfg.refBonus))
            dao.insertLedger(
              LedgerEntity(UUID.randomUUID().toString(), inviter.id, "Referral bonus", cfg.refBonus, "From ${user.uid}", "approved", now)
            )
          }
        }
      }
      "Deposit ₹${dep.amount.roundToInt()} approved & balance credited."
    } else {
      dao.insertLedger(
        LedgerEntity(UUID.randomUUID().toString(), dep.userId, "Deposit rejected", 0.0, "UTR: ${dep.utr}", "rejected", now)
      )
      dao.insertNotification(
        NotificationEntity(UUID.randomUUID().toString(), dep.userId, "Deposit ₹${dep.amount.roundToInt()} rejected.", now)
      )
      "Deposit rejected."
    }
  }

  suspend fun reviewWithdraw(withdrawId: String, approve: Boolean): Result<String> = safeCall {
    if (supabase.isConfigured) {
      supabase.api!!.adminReviewWithdraw(AdminReviewWithdrawRpc(withdrawId, approve))
      return@safeCall if (approve) "Withdrawal approved on Supabase." else "Withdrawal rejected & refunded."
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
        NotificationEntity(UUID.randomUUID().toString(), wit.userId, "Withdrawal ₹${wit.amount.roundToInt()} approved!", now)
      )
      "Withdrawal marked paid."
    } else {
      val user = dao.getUserById(wit.userId)
      if (user != null) {
        dao.updateUser(user.copy(balance = user.balance + wit.amount))
      }
      dao.insertLedger(
        LedgerEntity(UUID.randomUUID().toString(), wit.userId, "Withdraw refunded", wit.amount, "Request rejected", "rejected", now)
      )
      dao.insertNotification(
        NotificationEntity(UUID.randomUUID().toString(), wit.userId, "Withdrawal ₹${wit.amount.roundToInt()} rejected and refunded.", now)
      )
      "Withdrawal rejected & refunded to user."
    }
  }

  suspend fun updateConfig(config: AppConfig): Result<AppConfig> = safeCall {
    require(SecurityUtils.isValidUpi(config.upiId)) { "Enter a valid UPI ID." }
    require(config.tradePrice in 1.0..100_000.0) { "Enter a valid trade price." }
    require(config.planDailyRate in 0.001..0.5) { "Daily rate must be between 0.1% and 50%." }
    require(config.planDays in 1..365) { "Plan days must be 1–365." }
    require(config.minDep > 0 && config.maxDep >= config.minDep) { "Invalid deposit limits." }
    require(config.minWit > 0 && config.maxWit >= config.minWit) { "Invalid withdrawal limits." }

    if (supabase.isConfigured) {
      val dto = supabase.api!!.adminUpdateConfig(
        AdminUpdateConfigRpc(
          upiId = config.upiId.trim(),
          tradePrice = config.tradePrice,
          refBonus = config.refBonus,
          planDailyRate = config.planDailyRate,
          planDays = config.planDays,
          minDep = config.minDep,
          maxDep = config.maxDep,
          minWit = config.minWit,
          maxWit = config.maxWit,
          supportTg = config.supportTg.trim(),
        )
      )
      return@safeCall AppConfig(
        upiId = dto.upiId,
        tradePrice = dto.tradePrice,
        refBonus = dto.refBonus,
        planDailyRate = dto.planDailyRate,
        planDays = dto.planDays,
        minDep = dto.minDep,
        maxDep = dto.maxDep,
        minWit = dto.minWit,
        maxWit = dto.maxWit,
        supportTg = dto.supportTg,
      )
    }

    dao.upsertConfig(
      ConfigEntity(
        id = 1,
        upiId = config.upiId.trim(),
        tradePrice = config.tradePrice,
        refBonus = config.refBonus,
        planDailyRate = config.planDailyRate,
        planDays = config.planDays,
        minDep = config.minDep,
        maxDep = config.maxDep,
        minWit = config.minWit,
        maxWit = config.maxWit,
        supportTg = config.supportTg.trim(),
      )
    )
    config
  }

  private fun ConfigEntity.toModel() = AppConfig(
    upiId = upiId,
    tradePrice = tradePrice,
    refBonus = refBonus,
    planDailyRate = planDailyRate,
    planDays = planDays,
    minDep = minDep,
    maxDep = maxDep,
    minWit = minWit,
    maxWit = maxWit,
    supportTg = supportTg,
  )

  private fun UserEntity.toModel() = UserProfile(
    id = id,
    uid = uid,
    name = name,
    identifier = identifier,
    role = role,
    referralCode = referralCode,
    referralsCount = referralsCount,
    balance = balance,
    coinQty = coinQty,
    coinCost = coinCost,
    scratchExtra = scratchExtra,
    scratchDay = scratchDay,
    scratchUsedToday = scratchUsedToday,
    savedUpi = savedUpi,
    avatarUri = avatarUri,
  )

  private fun DepositEntity.toModel() = DepositRequest(
    id = id,
    userId = userId,
    userUid = userUid,
    userName = userName,
    amount = amount,
    utr = utr,
    status = RequestStatus.fromRaw(status),
    createdAtMs = createdAtMs,
  )

  private fun WithdrawEntity.toModel() = WithdrawRequest(
    id = id,
    userId = userId,
    userUid = userUid,
    userName = userName,
    amount = amount,
    upiId = upiId,
    status = RequestStatus.fromRaw(status),
    createdAtMs = createdAtMs,
  )
}
