package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R

enum class DurationUnit(val raw: String, val label: String, val shortLabel: String, val secondsPerUnit: Long) {
  SECOND("second", "Seconds", "sec", 1L),
  MINUTE("minute", "Minutes", "min", 60L),
  HOUR("hour", "Hours", "hr", 3_600L),
  DAY("day", "Days", "day", 86_400L),
  MONTH("month", "Months", "mo", 2_592_000L),
  YEAR("year", "Years", "yr", 31_536_000L);

  companion object {
    fun fromRaw(raw: String?): DurationUnit =
      entries.firstOrNull { it.raw.equals(raw, ignoreCase = true) } ?: DAY
  }
}

enum class PlanCategory(val raw: String, val title: String) {
  INVEST("invest", "Invest Plans"),
  VIP("vip", "VIP Plans");

  companion object {
    fun fromRaw(raw: String?): PlanCategory =
      if (raw.equals("vip", ignoreCase = true)) VIP else INVEST
  }
}

data class AppConfig(
  val upiId: String = "9229840449@fam",
  val appName: String = "Coimax",
  val appLogoUrl: String = "",
  val tradePrice: Double = 100.0,
  val tradeMode: String = "auto", // "auto" or "manual"
  val refBonus: Double = 50.0,
  val planDailyRate: Double = 0.02,
  val planDays: Int = 15,
  val minDep: Double = 100.0,
  val maxDep: Double = 1_000_000.0,
  val minWit: Double = 300.0,
  val maxWit: Double = 1_000_000.0,
  val supportTg: String = "https://t.me/+9Mj4SLRdtOs4M2E9",
  val popupEnabled: Boolean = false,
  val popupTitle: String = "Welcome to Coimax!",
  val popupMessage: String = "Check out our brand-new VIP & High-Yield Invest plans today.",
  val popupImageUrl: String = "",
  val popupImageRatio: String = "16:9",
  val popupLinkUrl: String = "",
  val popupLinkLabel: String = "",
  val popupSeconds: Int = 8,
  val popupExpiresAtMs: Long = 0L,
  val payoutMode: String = "auto", // "auto" or "manual"
  val payoutHourIst: Int = 0,
  val payoutMinuteIst: Int = 0,
  val depositMode: String = "manual", // "auto" or "manual"
  val withdrawMode: String = "manual", // "auto" or "manual"
  val popupMode: String = "auto", // "auto" or "manual"
  val notifyMode: String = "auto", // "auto" or "manual"
  val webPortalUrl: String = "",
  val appThemeKey: String = "blue",
  val buyButtonColorKey: String = "green",
  val priceBadgeColorKey: String = "orange",
  val homeLayoutKey: Int = 1,
  val actionLayoutKey: Int = 1,
  val uiSurfaceStyle: String = "liquid_glass",
  val navBarStyle: Int = 1,
  val buttonStyle: String = "liquid_glass",
  val paymentGatewayEnabled: Boolean = false,
  val paymentGatewayUrl: String = "",
  val paymentGatewayLabel: String = "Pay Online (Card / UPI)",
  val showDirectUpiButton: Boolean = true,
  val showUpiIdCopy: Boolean = true,
)

data class PlanSpec(
  val id: String,
  val category: PlanCategory = PlanCategory.INVEST,
  val amount: Int,
  val name: String,
  val dailyRate: Double = 0.02, // fractional: 0.02 = 2%, 1.5 = 150%, unlimited
  val durationValue: Int = 15,
  val durationUnit: DurationUnit = DurationUnit.DAY,
  val durationSeconds: Long = durationValue * durationUnit.secondsPerUnit,
  val imageUrl: String = "",
  @DrawableRes val coinRes: Int = if (amount >= 2000 || category == PlanCategory.VIP) R.drawable.img_coin_gold else R.drawable.img_coin_blue,
  val isGold: Boolean = amount >= 2000 || category == PlanCategory.VIP,
  val sortOrder: Int = 0,
  val isActive: Boolean = true,
) {
  fun formattedDuration(): String {
    val plural = if (durationValue == 1) durationUnit.shortLabel else "${durationUnit.shortLabel}s"
    return when (durationUnit) {
      DurationUnit.SECOND, DurationUnit.MINUTE, DurationUnit.HOUR -> "$durationValue ${durationUnit.shortLabel}"
      DurationUnit.DAY -> if (durationValue == 1) "1 Day" else "$durationValue Days"
      DurationUnit.MONTH -> if (durationValue == 1) "1 Month" else "$durationValue Months"
      DurationUnit.YEAR -> if (durationValue == 1) "1 Year" else "$durationValue Years"
    }.ifBlank { "$durationValue $plural" }
  }

  fun formattedRate(): String {
    val pct = dailyRate * 100.0
    return if (pct % 1.0 == 0.0) "${pct.toLong()}%" else "${"%.1f".format(pct)}%"
  }

  fun perCyclePayout(): Double = amount * dailyRate

  fun totalCycles(): Int {
    val unitSecs = durationUnit.secondsPerUnit.coerceAtLeast(1L)
    return (durationSeconds / unitSecs).toInt().coerceAtLeast(1)
  }

  fun totalEstimatedReturn(): Double = amount * dailyRate * durationValue.coerceAtLeast(1)
}

object PlanCatalog {
  val plans: List<PlanSpec> =
    listOf(
      // 12 Invest Plans (₹300 up to ₹1000K)
      PlanSpec("inv_300", PlanCategory.INVEST, 300, "Bronze", 0.02, 15, DurationUnit.DAY, 15 * 86_400L, "", R.drawable.img_coin_blue, false, 1),
      PlanSpec("inv_500", PlanCategory.INVEST, 500, "Silver", 0.02, 15, DurationUnit.DAY, 15 * 86_400L, "", R.drawable.img_coin_blue, false, 2),
      PlanSpec("inv_1000", PlanCategory.INVEST, 1_000, "Gold", 0.02, 15, DurationUnit.DAY, 15 * 86_400L, "", R.drawable.img_coin_blue, false, 3),
      PlanSpec("inv_2000", PlanCategory.INVEST, 2_000, "Platinum", 0.025, 15, DurationUnit.DAY, 15 * 86_400L, "", R.drawable.img_coin_gold, true, 4),
      PlanSpec("inv_5000", PlanCategory.INVEST, 5_000, "Diamond", 0.025, 15, DurationUnit.DAY, 15 * 86_400L, "", R.drawable.img_coin_gold, true, 5),
      PlanSpec("inv_10000", PlanCategory.INVEST, 10_000, "Crown", 0.03, 15, DurationUnit.DAY, 15 * 86_400L, "", R.drawable.img_coin_gold, true, 6),
      PlanSpec("inv_20000", PlanCategory.INVEST, 20_000, "Royal", 0.03, 20, DurationUnit.DAY, 20 * 86_400L, "", R.drawable.img_coin_gold, true, 7),
      PlanSpec("inv_50000", PlanCategory.INVEST, 50_000, "Titan", 0.035, 20, DurationUnit.DAY, 20 * 86_400L, "", R.drawable.img_coin_gold, true, 8),
      PlanSpec("inv_100000", PlanCategory.INVEST, 100_000, "Apex", 0.04, 25, DurationUnit.DAY, 25 * 86_400L, "", R.drawable.img_coin_gold, true, 9),
      PlanSpec("inv_200000", PlanCategory.INVEST, 200_000, "Empire", 0.045, 25, DurationUnit.DAY, 25 * 86_400L, "", R.drawable.img_coin_gold, true, 10),
      PlanSpec("inv_500000", PlanCategory.INVEST, 500_000, "Legacy", 0.05, 30, DurationUnit.DAY, 30 * 86_400L, "", R.drawable.img_coin_gold, true, 11),
      PlanSpec("inv_1000000", PlanCategory.INVEST, 1_000_000, "Infinity", 0.06, 30, DurationUnit.DAY, 30 * 86_400L, "", R.drawable.img_coin_gold, true, 12),

      // 7 VIP Plans (₹1,000 for 1 Day up to ₹100K)
      PlanSpec("vip_1000", PlanCategory.VIP, 1_000, "VIP 1", 0.05, 1, DurationUnit.DAY, 1 * 86_400L, "", R.drawable.img_coin_gold, true, 21),
      PlanSpec("vip_3000", PlanCategory.VIP, 3_000, "VIP 2", 0.06, 2, DurationUnit.DAY, 2 * 86_400L, "", R.drawable.img_coin_gold, true, 22),
      PlanSpec("vip_7000", PlanCategory.VIP, 7_000, "VIP 3", 0.07, 3, DurationUnit.DAY, 3 * 86_400L, "", R.drawable.img_coin_gold, true, 23),
      PlanSpec("vip_15000", PlanCategory.VIP, 15_000, "VIP 4", 0.08, 5, DurationUnit.DAY, 5 * 86_400L, "", R.drawable.img_coin_gold, true, 24),
      PlanSpec("vip_30000", PlanCategory.VIP, 30_000, "VIP 5", 0.09, 7, DurationUnit.DAY, 7 * 86_400L, "", R.drawable.img_coin_gold, true, 25),
      PlanSpec("vip_60000", PlanCategory.VIP, 60_000, "VIP 6", 0.10, 10, DurationUnit.DAY, 10 * 86_400L, "", R.drawable.img_coin_gold, true, 26),
      PlanSpec("vip_100000", PlanCategory.VIP, 100_000, "VIP Max", 0.12, 15, DurationUnit.DAY, 15 * 86_400L, "", R.drawable.img_coin_gold, true, 27),
    )

  fun findCoinRes(amount: Int, category: PlanCategory): Int =
    if (category == PlanCategory.VIP || amount >= 2_000) R.drawable.img_coin_gold else R.drawable.img_coin_blue
}

object AvatarPresets {
  const val PRESET_1 = "preset:avatar_1"
  const val PRESET_2 = "preset:avatar_2"
  const val PRESET_3 = "preset:avatar_3"

  val all: List<Pair<String, Int>> = listOf(
    PRESET_1 to R.drawable.img_avatar_1,
    PRESET_2 to R.drawable.img_avatar_2,
    PRESET_3 to R.drawable.img_avatar_3,
  )

  fun resolveDrawable(uri: String): Int? =
    when (uri) {
      PRESET_1 -> R.drawable.img_avatar_1
      PRESET_2 -> R.drawable.img_avatar_2
      PRESET_3 -> R.drawable.img_avatar_3
      else -> null
    }
}

data class UserProfile(
  val id: String,
  val uid: String,
  val name: String,
  val identifier: String,
  val role: String = "user",
  val referralCode: String,
  val referralsCount: Int = 0,
  val referralEarned: Double = 0.0,
  val balance: Double = 0.0,
  val coinQty: Int = 0,
  val coinCost: Double = 0.0,
  val scratchExtra: Int = 0,
  val scratchDay: String = "",
  val scratchUsedToday: Int = 0,
  val savedUpi: String = "",
  val phone: String = "",
  val avatarUri: String = AvatarPresets.PRESET_1,
)

data class ActivePlan(
  val id: String,
  val userId: String,
  val planId: String = "",
  val category: PlanCategory = PlanCategory.INVEST,
  val planAmount: Int,
  val planName: String,
  val dailyRate: Double,
  val totalDays: Int,
  val daysCredited: Int,
  val durationValue: Int = totalDays,
  val durationUnit: DurationUnit = DurationUnit.DAY,
  val durationSeconds: Long = totalDays * 86_400L,
  val imageUrl: String = "",
  val startedAtMs: Long,
)

data class ReferralEntry(
  val id: String,
  val referredName: String,
  val referredUid: String,
  val rewarded: Boolean,
  val rewardAmount: Double,
  val createdAtMs: Long,
)

data class AdminUserSummary(
  val id: String,
  val uid: String,
  val name: String,
  val email: String,
  val role: String,
  val balance: Double,
  val coinQty: Int,
  val savedUpi: String,
  val referralCode: String,
  val referralsCount: Int,
  val activePlans: List<ActivePlan> = emptyList(),
  val totalDeposited: Double = 0.0,
  val totalWithdrawn: Double = 0.0,
)

enum class RequestStatus(val raw: String) {
  PENDING("pending"),
  APPROVED("approved"),
  REJECTED("rejected");

  companion object {
    fun fromRaw(value: String): RequestStatus =
      when (value.lowercase()) {
        "approved", "confirmed", "paid", "completed" -> APPROVED
        "rejected", "cancelled", "failed" -> REJECTED
        else -> PENDING
      }
  }
}

data class DepositRequest(
  val id: String,
  val userId: String,
  val userUid: String,
  val userName: String,
  val amount: Double,
  val utr: String,
  val status: RequestStatus,
  val createdAtMs: Long,
)

data class WithdrawRequest(
  val id: String,
  val userId: String,
  val userUid: String,
  val userName: String,
  val amount: Double,
  val upiId: String,
  val status: RequestStatus,
  val createdAtMs: Long,
)

data class LedgerEntry(
  val id: String,
  val userId: String,
  val title: String,
  val amount: Double,
  val note: String,
  val status: String = "",
  val createdAtMs: Long,
)

data class NotificationItem(
  val id: String,
  val userId: String,
  val message: String,
  val isRead: Boolean = false,
  val createdAtMs: Long,
)

data class AdminOverview(
  val totalUsers: Int = 0,
  val pendingDeposits: Int = 0,
  val pendingWithdrawals: Int = 0,
  val activePlans: Int = 0,
  val totalApprovedDeposits: Double = 0.0,
)

sealed interface RichPopupState {
  data class Success(
    val title: String,
    val message: String,
    val badgeText: String = "",
    val highlightAmount: String = "",
  ) : RichPopupState

  data class InsufficientBalance(
    val neededAmount: Double,
    val availableAmount: Double,
    val contextLabel: String = "this plan",
  ) : RichPopupState

  data class Notice(
    val title: String,
    val message: String,
    val isError: Boolean = false,
  ) : RichPopupState
}

sealed interface AuthStep {
  data object Login : AuthStep
  data object SignUp : AuthStep
  data class OtpVerify(
    val destination: String,
    val isPasswordReset: Boolean,
    val pendingName: String = "",
    val pendingPassword: String = "",
    val pendingRefCode: String = "",
  ) : AuthStep
  data object ForgotPassword : AuthStep
  data class ResetPasswordOtp(val email: String) : AuthStep
}

enum class BackendMode {
  SUPABASE_LIVE,
  LOCAL_PREVIEW,
}

data class GatewayConfigStatus(
  val providerName: String = "TTPay",
  val apiBaseUrl: String = "",
  val payinEnabled: Boolean = false,
  val payoutEnabled: Boolean = false,
  val hasPayinKey: Boolean = false,
  val payinKeyTail: String = "",
  val hasPayoutKey: Boolean = false,
  val payoutKeyTail: String = "",
  val hasWebhookSecret: Boolean = false,
  val webhookSecretTail: String = "",
  val updatedAt: String = "",
)

