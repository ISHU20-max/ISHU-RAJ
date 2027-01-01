package com.example.data.repository

import com.example.data.local.ActivePlanEntity
import com.example.data.local.ConfigEntity
import com.example.data.local.DepositEntity
import com.example.data.local.PlanEntity
import com.example.data.local.UserEntity
import com.example.data.local.WithdrawEntity
import com.example.data.model.ActivePlan
import com.example.data.model.AppConfig
import com.example.data.model.AvatarPresets
import com.example.data.model.DepositRequest
import com.example.data.model.DurationUnit
import com.example.data.model.PlanCatalog
import com.example.data.model.PlanCategory
import com.example.data.model.PlanSpec
import com.example.data.model.RequestStatus
import com.example.data.model.UserProfile
import com.example.data.model.WithdrawRequest
import com.example.data.remote.AppConfigDto
import com.example.data.remote.PlanDto
import com.example.ui.CoimaxFormat
import kotlin.math.roundToInt
import org.json.JSONObject
import retrofit2.HttpException

object CoimaxErrorSanitizer {
  fun friendlyMessage(error: Throwable): String {
    if (error is HttpException) {
      val code = error.code()
      val rawBody = runCatching { error.response()?.errorBody()?.string() }.getOrNull().orEmpty()
      val detail =
        runCatching {
          val obj = JSONObject(rawBody)
          obj.optString("msg").ifBlank {
            obj.optString("error_description").ifBlank {
              obj.optString("message").ifBlank { obj.optString("error") }
            }
          }
        }.getOrNull().orEmpty()
      return mapServerDetail(detail, code)
    }
    val raw = error.message.orEmpty()
    if (raw.contains("Unable to resolve host", ignoreCase = true) ||
      raw.contains("Failed to connect", ignoreCase = true) ||
      raw.contains("timeout", ignoreCase = true) ||
      raw.contains("Network", ignoreCase = true)
    ) {
      return "No internet connection. Please check your network and try again."
    }
    return stripHttpCodes(raw).ifBlank { "Something went wrong. Please try again." }
  }

  fun mapServerDetail(detail: String, httpCode: Int): String {
    val d = detail.lowercase()
    return when {
      d.contains("error sending confirmation email") || d.contains("sending confirmation email") ->
        "Could not send verification email (server email limit). Ask admin to configure Custom SMTP in Supabase Auth Settings or temporarily disable 'Confirm email'."
      d.contains("error sending recovery email") || d.contains("sending recovery email") ->
        "Could not send reset OTP email (server email limit). Ask admin to configure Custom SMTP in Supabase Auth Settings."
      d.contains("signup is disabled") || d.contains("signups not allowed") ->
        "New sign-ups are currently disabled in Supabase Auth Settings."
      d.contains("email address") && (d.contains("invalid") || d.contains("cannot be used")) ->
        "Please enter a valid email address."
      d.contains("invalid login credentials") || d.contains("invalid_credentials") ->
        "Incorrect email or password. Please try again."
      d.contains("email not confirmed") ->
        "Email is not verified yet. Enter the 6-digit OTP or ask admin to confirm this account in Supabase Auth → Users."
      d.contains("user already registered") || d.contains("already exists") ->
        "This email is already registered. Please log in instead."
      d.contains("token has expired") || d.contains("otp_expired") || d.contains("invalid token") ->
        "Invalid or expired OTP code. Please request a new code."
      d.contains("rate limit") || d.contains("too many requests") || httpCode == 429 ->
        "Too many attempts right now. Please wait a minute and try again."
      d.contains("insufficient") -> "Insufficient balance. Please deposit funds first."
      d.contains("already active") -> "This plan is already active on your account."
      d.contains("already submitted") || d.contains("duplicate") && d.contains("utr") ->
        "This UTR / Transaction ID has already been submitted."
      d.contains("forbidden") || d.contains("admin only") || httpCode == 403 ->
        "You do not have permission to perform this action."
      d.contains("jwt") || httpCode == 401 ->
        "Your session expired. Please log in again."
      d.contains("password should be at least") ->
        "Password must be at least 8 characters long."
      d.contains("same_password") ->
        "New password must be different from your old password."
      d.contains("could not find the function") ->
        "Server update required. Please run the latest SQL upgrade in Supabase."
      detail.isNotBlank() && !d.startsWith("{") && !d.contains("http ") ->
        stripHttpCodes(detail)
      httpCode == 400 -> "Please check your details and try again."
      httpCode == 404 -> "Requested item was not found."
      httpCode >= 500 -> "Server is temporarily busy. Please try again in a moment."
      else -> "Something went wrong. Please try again."
    }
  }

  private fun stripHttpCodes(msg: String): String =
    msg.replace(Regex("\\s*\\(?HTTP\\s*\\d{3}\\)?\\s*", RegexOption.IGNORE_CASE), " ")
      .replace(Regex("\\s+"), " ")
      .trim()
}

internal fun ConfigEntity.toModel() = AppConfig(
  upiId = upiId,
  appName = appName.ifBlank { "Coimax" },
  appLogoUrl = appLogoUrl,
  tradePrice = tradePrice,
  tradeMode = tradeMode.ifBlank { "auto" },
  refBonus = refBonus,
  planDailyRate = planDailyRate,
  planDays = planDays,
  minDep = minDep,
  maxDep = maxDep,
  minWit = minWit,
  maxWit = maxWit,
  supportTg = supportTg,
  popupEnabled = popupEnabled,
  popupTitle = popupTitle,
  popupMessage = popupMessage,
  popupImageUrl = popupImageUrl,
  popupImageRatio = popupImageRatio.ifBlank { "16:9" },
  popupLinkUrl = popupLinkUrl,
  popupLinkLabel = popupLinkLabel,
  popupSeconds = popupSeconds.coerceIn(2, 120),
  popupExpiresAtMs = popupExpiresAtMs,
  payoutMode = payoutMode.ifBlank { "auto" },
  payoutHourIst = payoutHourIst.coerceIn(0, 23),
  payoutMinuteIst = payoutMinuteIst.coerceIn(0, 59),
  depositMode = depositMode.ifBlank { "manual" },
  withdrawMode = withdrawMode.ifBlank { "manual" },
  popupMode = popupMode.ifBlank { "auto" },
  notifyMode = notifyMode.ifBlank { "auto" },
  webPortalUrl = webPortalUrl,
  appThemeKey = appThemeKey.ifBlank { "blue" },
  buyButtonColorKey = buyButtonColorKey.ifBlank { "green" },
  priceBadgeColorKey = priceBadgeColorKey.ifBlank { "orange" },
  homeLayoutKey = homeLayoutKey.coerceIn(1, 10),
  actionLayoutKey = actionLayoutKey.coerceIn(1, 10),
  uiSurfaceStyle = uiSurfaceStyle.ifBlank { "liquid_glass" },
  navBarStyle = navBarStyle.coerceIn(1, 20),
  buttonStyle = buttonStyle.ifBlank { "liquid_glass" },
  paymentGatewayEnabled = paymentGatewayEnabled,
  paymentGatewayUrl = paymentGatewayUrl,
  paymentGatewayLabel = paymentGatewayLabel.ifBlank { "Pay Online (Card / UPI)" },
  showDirectUpiButton = showDirectUpiButton,
  showUpiIdCopy = showUpiIdCopy,
)

internal fun AppConfig.toEntity() = ConfigEntity(
  id = 1,
  upiId = upiId.trim(),
  appName = appName.trim().ifBlank { "Coimax" },
  appLogoUrl = appLogoUrl.trim(),
  tradePrice = tradePrice,
  tradeMode = if (tradeMode.equals("manual", ignoreCase = true)) "manual" else "auto",
  refBonus = refBonus,
  planDailyRate = planDailyRate,
  planDays = planDays,
  minDep = minDep,
  maxDep = maxDep,
  minWit = minWit,
  maxWit = maxWit,
  supportTg = supportTg.trim(),
  popupEnabled = popupEnabled,
  popupTitle = popupTitle.trim(),
  popupMessage = popupMessage.trim(),
  popupImageUrl = popupImageUrl.trim(),
  popupImageRatio = popupImageRatio.trim().ifBlank { "16:9" },
  popupLinkUrl = popupLinkUrl.trim(),
  popupLinkLabel = popupLinkLabel.trim(),
  popupSeconds = popupSeconds.coerceIn(2, 120),
  popupExpiresAtMs = popupExpiresAtMs,
  payoutMode = if (payoutMode.equals("manual", ignoreCase = true)) "manual" else "auto",
  payoutHourIst = payoutHourIst.coerceIn(0, 23),
  payoutMinuteIst = payoutMinuteIst.coerceIn(0, 59),
  depositMode = if (depositMode.equals("auto", ignoreCase = true)) "auto" else "manual",
  withdrawMode = if (withdrawMode.equals("auto", ignoreCase = true)) "auto" else "manual",
  popupMode = if (popupMode.equals("manual", ignoreCase = true)) "manual" else "auto",
  notifyMode = if (notifyMode.equals("manual", ignoreCase = true)) "manual" else "auto",
  webPortalUrl = webPortalUrl.trim(),
  appThemeKey = appThemeKey.trim().lowercase().ifBlank { "blue" },
  buyButtonColorKey = buyButtonColorKey.trim().lowercase().ifBlank { "green" },
  priceBadgeColorKey = priceBadgeColorKey.trim().lowercase().ifBlank { "orange" },
  homeLayoutKey = homeLayoutKey.coerceIn(1, 10),
  actionLayoutKey = actionLayoutKey.coerceIn(1, 10),
  uiSurfaceStyle = uiSurfaceStyle.trim().lowercase().ifBlank { "liquid_glass" },
  navBarStyle = navBarStyle.coerceIn(1, 20),
  buttonStyle = buttonStyle.trim().lowercase().ifBlank { "liquid_glass" },
  paymentGatewayEnabled = paymentGatewayEnabled,
  paymentGatewayUrl = paymentGatewayUrl.trim(),
  paymentGatewayLabel = paymentGatewayLabel.trim().ifBlank { "Pay Online (Card / UPI)" },
  showDirectUpiButton = showDirectUpiButton,
  showUpiIdCopy = showUpiIdCopy,
)

internal fun AppConfigDto.toModel() = AppConfig(
  upiId = upiId,
  appName = appName?.takeIf { it.isNotBlank() } ?: "Coimax",
  appLogoUrl = appLogoUrl.orEmpty(),
  tradePrice = tradePrice,
  tradeMode = tradeMode?.takeIf { it.isNotBlank() } ?: "auto",
  refBonus = refBonus,
  planDailyRate = planDailyRate,
  planDays = planDays,
  minDep = minDep,
  maxDep = maxDep,
  minWit = minWit,
  maxWit = maxWit,
  supportTg = supportTg,
  popupEnabled = popupEnabled ?: false,
  popupTitle = popupTitle.orEmpty(),
  popupMessage = popupMessage.orEmpty(),
  popupImageUrl = popupImageUrl.orEmpty(),
  popupImageRatio = popupImageRatio?.takeIf { it.isNotBlank() } ?: "16:9",
  popupLinkUrl = popupLinkUrl.orEmpty(),
  popupLinkLabel = popupLinkLabel.orEmpty(),
  popupSeconds = (popupSeconds ?: 8).coerceIn(2, 120),
  popupExpiresAtMs = if (popupExpiresAt.isNullOrBlank()) 0L else CoimaxFormat.parseIsoToMs(popupExpiresAt),
  payoutMode = payoutMode?.takeIf { it.isNotBlank() } ?: "auto",
  payoutHourIst = (payoutHourIst ?: 0).coerceIn(0, 23),
  payoutMinuteIst = (payoutMinuteIst ?: 0).coerceIn(0, 59),
  depositMode = depositMode?.takeIf { it.isNotBlank() } ?: "manual",
  withdrawMode = withdrawMode?.takeIf { it.isNotBlank() } ?: "manual",
  popupMode = popupMode?.takeIf { it.isNotBlank() } ?: "auto",
  notifyMode = notifyMode?.takeIf { it.isNotBlank() } ?: "auto",
  webPortalUrl = webPortalUrl.orEmpty(),
  appThemeKey = appThemeKey?.takeIf { it.isNotBlank() } ?: "blue",
  buyButtonColorKey = buyButtonColorKey?.takeIf { it.isNotBlank() } ?: "green",
  priceBadgeColorKey = priceBadgeColorKey?.takeIf { it.isNotBlank() } ?: "orange",
  homeLayoutKey = (homeLayoutKey ?: 1).coerceIn(1, 10),
  actionLayoutKey = (actionLayoutKey ?: 1).coerceIn(1, 10),
  uiSurfaceStyle = uiSurfaceStyle?.takeIf { it.isNotBlank() } ?: "liquid_glass",
  navBarStyle = (navBarStyle ?: 1).coerceIn(1, 20),
  buttonStyle = buttonStyle?.takeIf { it.isNotBlank() } ?: "liquid_glass",
  paymentGatewayEnabled = paymentGatewayEnabled ?: false,
  paymentGatewayUrl = paymentGatewayUrl.orEmpty(),
  paymentGatewayLabel = paymentGatewayLabel?.takeIf { it.isNotBlank() } ?: "Pay Online (Card / UPI)",
  showDirectUpiButton = showDirectUpiButton ?: true,
  showUpiIdCopy = showUpiIdCopy ?: true,
)

internal fun PlanEntity.toModel(): PlanSpec {
  val cat = PlanCategory.fromRaw(category)
  val unit = DurationUnit.fromRaw(durationUnit)
  return PlanSpec(
    id = id,
    category = cat,
    amount = amount,
    name = name,
    dailyRate = dailyRate,
    durationValue = durationValue.coerceAtLeast(1),
    durationUnit = unit,
    durationSeconds = durationSeconds.coerceAtLeast(1L),
    imageUrl = imageUrl,
    coinRes = PlanCatalog.findCoinRes(amount, cat),
    isGold = isGold,
    sortOrder = sortOrder,
    isActive = isActive,
  )
}

internal fun PlanSpec.toEntity() = PlanEntity(
  id = id,
  category = category.raw,
  amount = amount,
  name = name.trim(),
  dailyRate = dailyRate,
  durationValue = durationValue.coerceAtLeast(1),
  durationUnit = durationUnit.raw,
  durationSeconds = durationSeconds.coerceAtLeast(1L),
  imageUrl = imageUrl.trim(),
  isGold = isGold,
  sortOrder = sortOrder,
  isActive = isActive,
)

internal fun PlanDto.toModel(): PlanSpec {
  val cat = PlanCategory.fromRaw(category)
  val unit = DurationUnit.fromRaw(durationUnit)
  val amt = amount.roundToInt()
  return PlanSpec(
    id = id,
    category = cat,
    amount = amt,
    name = name,
    dailyRate = dailyRate,
    durationValue = durationValue.coerceAtLeast(1),
    durationUnit = unit,
    durationSeconds = durationSeconds.coerceAtLeast(1L),
    imageUrl = imageUrl.orEmpty(),
    coinRes = PlanCatalog.findCoinRes(amt, cat),
    isGold = isGold ?: (amt >= 2_000 || cat == PlanCategory.VIP),
    sortOrder = sortOrder ?: 0,
    isActive = isActive ?: true,
  )
}

internal fun UserEntity.toModel() = UserProfile(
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
  avatarUri = avatarUri.ifBlank { AvatarPresets.PRESET_1 },
)

internal fun ActivePlanEntity.toModel() = ActivePlan(
  id = id,
  userId = userId,
  planId = planId,
  category = PlanCategory.fromRaw(category),
  planAmount = planAmount,
  planName = planName,
  dailyRate = dailyRate,
  totalDays = totalDays,
  daysCredited = daysCredited,
  durationValue = durationValue.coerceAtLeast(1),
  durationUnit = DurationUnit.fromRaw(durationUnit),
  durationSeconds = durationSeconds.coerceAtLeast(1L),
  imageUrl = imageUrl,
  startedAtMs = startedAtMs,
)

internal fun DepositEntity.toModel() = DepositRequest(
  id = id,
  userId = userId,
  userUid = userUid,
  userName = userName,
  amount = amount,
  utr = utr,
  status = RequestStatus.fromRaw(status),
  createdAtMs = createdAtMs,
)

internal fun WithdrawEntity.toModel() = WithdrawRequest(
  id = id,
  userId = userId,
  userUid = userUid,
  userName = userName,
  amount = amount,
  upiId = upiId,
  status = RequestStatus.fromRaw(status),
  createdAtMs = createdAtMs,
)

/** Infers honest history badge status — never shows green Approved on pending/rejected entries. */
object HistoryStatusHelper {
  fun resolve(title: String, rawStatus: String, amount: Double): RequestStatus? {
    val s = rawStatus.lowercase().trim()
    val t = title.lowercase()
    return when {
      s in setOf("pending", "processing") || t.contains("pending") -> RequestStatus.PENDING
      s in setOf("rejected", "failed", "cancelled", "refunded") ||
        t.contains("rejected") || t.contains("refund") -> RequestStatus.REJECTED
      s in setOf("approved", "completed", "confirmed", "paid") ||
        t.contains("approved") || t.contains("return") || t.contains("income") ||
        t.contains("reward") || t.contains("referral") || t.contains("bonus") ||
        t.contains("bought") || t.contains("buy ") || t.contains("sell ") -> RequestStatus.APPROVED
      amount > 0.0 -> RequestStatus.APPROVED
      else -> null
    }
  }
}
