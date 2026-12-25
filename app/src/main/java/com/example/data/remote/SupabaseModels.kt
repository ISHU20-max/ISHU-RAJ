package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class SupabaseSignInBody(
  val email: String? = null,
  val phone: String? = null,
  val password: String,
)

@JsonClass(generateAdapter = true)
data class SupabaseSignUpBody(
  val email: String? = null,
  val phone: String? = null,
  val password: String,
  val data: Map<String, String> = emptyMap(),
)

@JsonClass(generateAdapter = true)
data class SupabaseVerifyOtpBody(
  val type: String,
  val token: String,
  val email: String? = null,
  val phone: String? = null,
)

@JsonClass(generateAdapter = true)
data class SupabaseRecoverBody(val email: String)

@JsonClass(generateAdapter = true)
data class SupabaseResendOtpBody(
  val type: String,
  val email: String? = null,
  val phone: String? = null,
)

@JsonClass(generateAdapter = true)
data class SupabaseAuthUserDto(
  val id: String,
  val email: String? = null,
  val phone: String? = null,
)

@JsonClass(generateAdapter = true)
data class SupabaseAuthResponse(
  @Json(name = "access_token") val accessToken: String? = null,
  @Json(name = "refresh_token") val refreshToken: String? = null,
  val user: SupabaseAuthUserDto? = null,
)

@JsonClass(generateAdapter = true)
data class AppConfigDto(
  val id: Int = 1,
  @Json(name = "upi_id") val upiId: String = "9229840449@fam",
  @Json(name = "trade_price") val tradePrice: Double = 100.0,
  @Json(name = "ref_bonus") val refBonus: Double = 50.0,
  @Json(name = "plan_daily_rate") val planDailyRate: Double = 0.02,
  @Json(name = "plan_days") val planDays: Int = 15,
  @Json(name = "min_dep") val minDep: Double = 100.0,
  @Json(name = "max_dep") val maxDep: Double = 100_000.0,
  @Json(name = "min_wit") val minWit: Double = 300.0,
  @Json(name = "max_wit") val maxWit: Double = 100_000.0,
  @Json(name = "support_tg") val supportTg: String = "https://t.me/+9Mj4SLRdtOs4M2E9",
)

@JsonClass(generateAdapter = true)
data class ProfileDto(
  val id: String,
  val uid: String = "",
  val name: String = "Coimax User",
  val email: String? = null,
  val phone: String? = null,
  val role: String = "user",
  @Json(name = "referral_code") val referralCode: String = "",
  @Json(name = "saved_upi") val savedUpi: String = "",
  @Json(name = "avatar_url") val avatarUrl: String = "",
)

@JsonClass(generateAdapter = true)
data class UserStateDto(
  @Json(name = "user_id") val userId: String,
  val balance: Double = 0.0,
  @Json(name = "coin_qty") val coinQty: Int = 0,
  @Json(name = "coin_cost") val coinCost: Double = 0.0,
  @Json(name = "scratch_extra") val scratchExtra: Int = 0,
  @Json(name = "scratch_day") val scratchDay: String? = null,
  @Json(name = "scratch_used_today") val scratchUsedToday: Int = 0,
)

@JsonClass(generateAdapter = true)
data class DepositDto(
  val id: String,
  @Json(name = "user_id") val userId: String,
  val amount: Double,
  val utr: String,
  val status: String,
  @Json(name = "created_at") val createdAt: String? = null,
)

@JsonClass(generateAdapter = true)
data class WithdrawDto(
  val id: String,
  @Json(name = "user_id") val userId: String,
  val amount: Double,
  @Json(name = "upi_id") val upiId: String,
  val status: String,
  @Json(name = "created_at") val createdAt: String? = null,
)

@JsonClass(generateAdapter = true)
data class LedgerDto(
  val id: String,
  @Json(name = "user_id") val userId: String,
  val kind: String,
  val amount: Double,
  val note: String = "",
  @Json(name = "created_at") val createdAt: String? = null,
)

@JsonClass(generateAdapter = true)
data class UserPlanDto(
  val id: String,
  @Json(name = "user_id") val userId: String,
  @Json(name = "plan_amount") val planAmount: Double,
  @Json(name = "plan_name") val planName: String,
  @Json(name = "daily_rate") val dailyRate: Double = 0.02,
  @Json(name = "total_days") val totalDays: Int = 15,
  @Json(name = "days_credited") val daysCredited: Int = 0,
  @Json(name = "started_at") val startedAt: String? = null,
)

@JsonClass(generateAdapter = true)
data class NotificationDto(
  val id: String,
  @Json(name = "user_id") val userId: String,
  val message: String,
  @Json(name = "created_at") val createdAt: String? = null,
)

@JsonClass(generateAdapter = true)
data class RequestDepositRpc(@Json(name = "p_amount") val amount: Double, @Json(name = "p_utr") val utr: String)

@JsonClass(generateAdapter = true)
data class RequestWithdrawRpc(@Json(name = "p_amount") val amount: Double, @Json(name = "p_upi") val upi: String)

@JsonClass(generateAdapter = true)
data class TradeCoinRpc(@Json(name = "p_buy") val buy: Boolean, @Json(name = "p_qty") val qty: Int)

@JsonClass(generateAdapter = true)
data class BuyPlanRpc(@Json(name = "p_plan_amount") val planAmount: Double, @Json(name = "p_plan_name") val planName: String)

@JsonClass(generateAdapter = true)
data class AdminReviewDepositRpc(@Json(name = "p_deposit_id") val depositId: String, @Json(name = "p_approve") val approve: Boolean)

@JsonClass(generateAdapter = true)
data class AdminReviewWithdrawRpc(@Json(name = "p_withdraw_id") val withdrawId: String, @Json(name = "p_approve") val approve: Boolean)

@JsonClass(generateAdapter = true)
data class AdminUpdateConfigRpc(
  @Json(name = "p_upi_id") val upiId: String,
  @Json(name = "p_trade_price") val tradePrice: Double,
  @Json(name = "p_ref_bonus") val refBonus: Double,
  @Json(name = "p_plan_daily_rate") val planDailyRate: Double,
  @Json(name = "p_plan_days") val planDays: Int,
  @Json(name = "p_min_dep") val minDep: Double,
  @Json(name = "p_max_dep") val maxDep: Double,
  @Json(name = "p_min_wit") val minWit: Double,
  @Json(name = "p_max_wit") val maxWit: Double,
  @Json(name = "p_support_tg") val supportTg: String,
)

@JsonClass(generateAdapter = true)
data class TradeResultDto(
  val balance: Double = 0.0,
  @Json(name = "coin_qty") val coinQty: Int = 0,
  @Json(name = "coin_cost") val coinCost: Double = 0.0,
  val price: Double = 100.0,
)

@JsonClass(generateAdapter = true)
data class ProfilePatchBody(
  val name: String? = null,
  @Json(name = "saved_upi") val savedUpi: String? = null,
)

@JsonClass(generateAdapter = true)
data class ClaimScratchResultDto(
  val reward: Int = 50,
  val balance: Double = 0.0,
  @Json(name = "scratch_extra") val scratchExtra: Int = 0,
  @Json(name = "scratch_day") val scratchDay: String? = null,
  @Json(name = "scratch_used_today") val scratchUsedToday: Int = 0,
)

@JsonClass(generateAdapter = true)
data class AdminOverviewDto(
  @Json(name = "total_users") val totalUsers: Int = 0,
  @Json(name = "active_plans") val activePlans: Int = 0,
)

