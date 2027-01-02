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
data class SupabaseRefreshBody(
  @Json(name = "refresh_token") val refreshToken: String,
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
data class SupabaseUpdateUserBody(val password: String)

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
  @Json(name = "app_name") val appName: String? = "Coimax",
  @Json(name = "app_logo_url") val appLogoUrl: String? = "",
  @Json(name = "trade_price") val tradePrice: Double = 100.0,
  @Json(name = "trade_mode") val tradeMode: String? = "auto",
  @Json(name = "ref_bonus") val refBonus: Double = 50.0,
  @Json(name = "plan_daily_rate") val planDailyRate: Double = 0.02,
  @Json(name = "plan_days") val planDays: Int = 15,
  @Json(name = "min_dep") val minDep: Double = 100.0,
  @Json(name = "max_dep") val maxDep: Double = 1_000_000.0,
  @Json(name = "min_wit") val minWit: Double = 300.0,
  @Json(name = "max_wit") val maxWit: Double = 1_000_000.0,
  @Json(name = "support_tg") val supportTg: String = "https://t.me/+9Mj4SLRdtOs4M2E9",
  @Json(name = "popup_enabled") val popupEnabled: Boolean? = false,
  @Json(name = "popup_title") val popupTitle: String? = "Welcome to Coimax!",
  @Json(name = "popup_message") val popupMessage: String? = "",
  @Json(name = "popup_image_url") val popupImageUrl: String? = "",
  @Json(name = "popup_image_ratio") val popupImageRatio: String? = "16:9",
  @Json(name = "popup_link_url") val popupLinkUrl: String? = "",
  @Json(name = "popup_link_label") val popupLinkLabel: String? = "",
  @Json(name = "popup_seconds") val popupSeconds: Int? = 8,
  @Json(name = "popup_expires_at") val popupExpiresAt: String? = null,
  @Json(name = "payout_mode") val payoutMode: String? = "auto",
  @Json(name = "payout_hour_ist") val payoutHourIst: Int? = 0,
  @Json(name = "payout_minute_ist") val payoutMinuteIst: Int? = 0,
  @Json(name = "deposit_mode") val depositMode: String? = "manual",
  @Json(name = "withdraw_mode") val withdrawMode: String? = "manual",
  @Json(name = "popup_mode") val popupMode: String? = "auto",
  @Json(name = "notify_mode") val notifyMode: String? = "auto",
  @Json(name = "web_portal_url") val webPortalUrl: String? = "",
  @Json(name = "app_theme_key") val appThemeKey: String? = "blue",
  @Json(name = "buy_button_color_key") val buyButtonColorKey: String? = "green",
  @Json(name = "price_badge_color_key") val priceBadgeColorKey: String? = "orange",
  @Json(name = "home_layout_key") val homeLayoutKey: Int? = 1,
  @Json(name = "action_layout_key") val actionLayoutKey: Int? = 1,
  @Json(name = "ui_surface_style") val uiSurfaceStyle: String? = "liquid_glass",
  @Json(name = "nav_bar_style") val navBarStyle: Int? = 1,
  @Json(name = "button_style") val buttonStyle: String? = "liquid_glass",
  @Json(name = "payment_gateway_enabled") val paymentGatewayEnabled: Boolean? = false,
  @Json(name = "payment_gateway_url") val paymentGatewayUrl: String? = "",
  @Json(name = "payment_gateway_label") val paymentGatewayLabel: String? = "Pay Online (Card / UPI)",
  @Json(name = "show_direct_upi_button") val showDirectUpiButton: Boolean? = true,
  @Json(name = "show_upi_id_copy") val showUpiIdCopy: Boolean? = true,
)

@JsonClass(generateAdapter = true)
data class AppConfigExtrasPatchBody(
  @Json(name = "popup_image_ratio") val popupImageRatio: String,
  @Json(name = "popup_link_url") val popupLinkUrl: String,
  @Json(name = "popup_link_label") val popupLinkLabel: String,
  @Json(name = "deposit_mode") val depositMode: String,
  @Json(name = "withdraw_mode") val withdrawMode: String,
  @Json(name = "popup_mode") val popupMode: String,
  @Json(name = "notify_mode") val notifyMode: String,
  @Json(name = "web_portal_url") val webPortalUrl: String,
  @Json(name = "app_theme_key") val appThemeKey: String,
  @Json(name = "buy_button_color_key") val buyButtonColorKey: String,
  @Json(name = "price_badge_color_key") val priceBadgeColorKey: String,
  @Json(name = "home_layout_key") val homeLayoutKey: Int,
  @Json(name = "action_layout_key") val actionLayoutKey: Int,
  @Json(name = "ui_surface_style") val uiSurfaceStyle: String,
  @Json(name = "nav_bar_style") val navBarStyle: Int,
  @Json(name = "button_style") val buttonStyle: String,
  @Json(name = "payment_gateway_enabled") val paymentGatewayEnabled: Boolean,
  @Json(name = "payment_gateway_url") val paymentGatewayUrl: String,
  @Json(name = "payment_gateway_label") val paymentGatewayLabel: String,
  @Json(name = "show_direct_upi_button") val showDirectUpiButton: Boolean,
  @Json(name = "show_upi_id_copy") val showUpiIdCopy: Boolean,
)

@JsonClass(generateAdapter = true)
data class PlanDto(
  val id: String,
  val category: String = "invest",
  val amount: Double,
  val name: String,
  @Json(name = "daily_rate") val dailyRate: Double = 0.02,
  @Json(name = "duration_value") val durationValue: Int = 15,
  @Json(name = "duration_unit") val durationUnit: String = "day",
  @Json(name = "duration_seconds") val durationSeconds: Long = 1_296_000L,
  @Json(name = "image_url") val imageUrl: String? = "",
  @Json(name = "is_gold") val isGold: Boolean? = false,
  @Json(name = "sort_order") val sortOrder: Int? = 0,
  @Json(name = "is_active") val isActive: Boolean? = true,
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
  @Json(name = "referred_by") val referredBy: String? = null,
  @Json(name = "referral_rewarded") val referralRewarded: Boolean? = false,
  @Json(name = "saved_upi") val savedUpi: String = "",
  @Json(name = "avatar_url") val avatarUrl: String = "",
)

@JsonClass(generateAdapter = true)
data class ReferralDto(
  val id: String,
  @Json(name = "referred_name") val referredName: String = "Member",
  @Json(name = "referred_uid") val referredUid: String = "",
  val rewarded: Boolean = false,
  @Json(name = "reward_amount") val rewardAmount: Double = 0.0,
  @Json(name = "created_at") val createdAt: String? = null,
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
  val status: String? = null,
  @Json(name = "created_at") val createdAt: String? = null,
)

@JsonClass(generateAdapter = true)
data class UserPlanDto(
  val id: String,
  @Json(name = "user_id") val userId: String,
  @Json(name = "plan_id") val planId: String? = null,
  val category: String? = "invest",
  @Json(name = "plan_amount") val planAmount: Double,
  @Json(name = "plan_name") val planName: String,
  @Json(name = "daily_rate") val dailyRate: Double = 0.02,
  @Json(name = "total_days") val totalDays: Int = 15,
  @Json(name = "days_credited") val daysCredited: Int = 0,
  @Json(name = "duration_value") val durationValue: Int? = null,
  @Json(name = "duration_unit") val durationUnit: String? = "day",
  @Json(name = "duration_seconds") val durationSeconds: Long? = null,
  @Json(name = "image_url") val imageUrl: String? = "",
  @Json(name = "started_at") val startedAt: String? = null,
)

@JsonClass(generateAdapter = true)
data class NotificationDto(
  val id: String,
  @Json(name = "user_id") val userId: String,
  val message: String,
  @Json(name = "is_read") val isRead: Boolean? = false,
  @Json(name = "created_at") val createdAt: String? = null,
)

@JsonClass(generateAdapter = true)
data class RequestDepositRpc(@Json(name = "p_amount") val amount: Double, @Json(name = "p_utr") val utr: String)

@JsonClass(generateAdapter = true)
data class RequestWithdrawRpc(@Json(name = "p_amount") val amount: Double, @Json(name = "p_upi") val upi: String)

@JsonClass(generateAdapter = true)
data class TradeCoinRpc(@Json(name = "p_buy") val buy: Boolean, @Json(name = "p_qty") val qty: Int)

@JsonClass(generateAdapter = true)
data class TradeCoinV2Rpc(
  @Json(name = "p_buy") val buy: Boolean,
  @Json(name = "p_qty") val qty: Int,
  @Json(name = "p_market_price") val marketPrice: Double,
)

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
data class AdminUpdateConfigV2Rpc(
  @Json(name = "p_upi_id") val upiId: String,
  @Json(name = "p_app_name") val appName: String,
  @Json(name = "p_app_logo_url") val appLogoUrl: String,
  @Json(name = "p_trade_price") val tradePrice: Double,
  @Json(name = "p_trade_mode") val tradeMode: String,
  @Json(name = "p_ref_bonus") val refBonus: Double,
  @Json(name = "p_plan_daily_rate") val planDailyRate: Double,
  @Json(name = "p_plan_days") val planDays: Int,
  @Json(name = "p_min_dep") val minDep: Double,
  @Json(name = "p_max_dep") val maxDep: Double,
  @Json(name = "p_min_wit") val minWit: Double,
  @Json(name = "p_max_wit") val maxWit: Double,
  @Json(name = "p_support_tg") val supportTg: String,
  @Json(name = "p_popup_enabled") val popupEnabled: Boolean,
  @Json(name = "p_popup_title") val popupTitle: String,
  @Json(name = "p_popup_message") val popupMessage: String,
  @Json(name = "p_popup_image_url") val popupImageUrl: String,
  @Json(name = "p_popup_seconds") val popupSeconds: Int,
  @Json(name = "p_popup_expires_at") val popupExpiresAt: String?,
  @Json(name = "p_payout_mode") val payoutMode: String,
  @Json(name = "p_payout_hour_ist") val payoutHourIst: Int,
  @Json(name = "p_payout_minute_ist") val payoutMinuteIst: Int,
)

@JsonClass(generateAdapter = true)
data class AdminUpsertPlanRpc(
  @Json(name = "p_id") val id: String,
  @Json(name = "p_category") val category: String,
  @Json(name = "p_amount") val amount: Double,
  @Json(name = "p_name") val name: String,
  @Json(name = "p_daily_rate") val dailyRate: Double,
  @Json(name = "p_duration_value") val durationValue: Int,
  @Json(name = "p_duration_unit") val durationUnit: String,
  @Json(name = "p_duration_seconds") val durationSeconds: Long,
  @Json(name = "p_image_url") val imageUrl: String,
  @Json(name = "p_is_gold") val isGold: Boolean,
  @Json(name = "p_sort_order") val sortOrder: Int,
  @Json(name = "p_is_active") val isActive: Boolean,
)

@JsonClass(generateAdapter = true)
data class AdminDeletePlanRpc(@Json(name = "p_id") val id: String)

@JsonClass(generateAdapter = true)
data class AdminBroadcastNotificationRpc(@Json(name = "p_message") val message: String)

@JsonClass(generateAdapter = true)
data class TradeResultDto(
  val balance: Double = 0.0,
  @Json(name = "coin_qty") val coinQty: Int = 0,
  @Json(name = "coin_cost") val coinCost: Double = 0.0,
  val price: Double = 100.0,
)

@JsonClass(generateAdapter = true)
data class ProfilePatchBody(
  @Json(name = "saved_upi") val savedUpi: String? = null,
  @Json(name = "avatar_url") val avatarUrl: String? = null,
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

@JsonClass(generateAdapter = true)
data class AdminUserFullDto(
  val id: String,
  val uid: String = "",
  val name: String = "User",
  val email: String? = null,
  val role: String = "user",
  @Json(name = "saved_upi") val savedUpi: String? = "",
  @Json(name = "referral_code") val referralCode: String? = "",
  val balance: Double = 0.0,
  @Json(name = "coin_qty") val coinQty: Int = 0,
  @Json(name = "referrals_count") val referralsCount: Int? = 0,
)

@JsonClass(generateAdapter = true)
data class GatewayConfigDto(
  @Json(name = "provider_name") val providerName: String? = "TTPay",
  @Json(name = "api_base_url") val apiBaseUrl: String? = "",
  @Json(name = "payin_enabled") val payinEnabled: Boolean? = false,
  @Json(name = "payout_enabled") val payoutEnabled: Boolean? = false,
  @Json(name = "has_payin_key") val hasPayinKey: Boolean? = false,
  @Json(name = "payin_key_tail") val payinKeyTail: String? = "",
  @Json(name = "has_payout_key") val hasPayoutKey: Boolean? = false,
  @Json(name = "payout_key_tail") val payoutKeyTail: String? = "",
  @Json(name = "has_webhook_secret") val hasWebhookSecret: Boolean? = false,
  @Json(name = "webhook_secret_tail") val webhookSecretTail: String? = "",
  @Json(name = "updated_at") val updatedAt: String? = "",
)

@JsonClass(generateAdapter = true)
data class AdminSetGatewayConfigRpc(
  @Json(name = "p_provider_name") val providerName: String,
  @Json(name = "p_api_base_url") val apiBaseUrl: String,
  @Json(name = "p_payin_enabled") val payinEnabled: Boolean,
  @Json(name = "p_payout_enabled") val payoutEnabled: Boolean,
  @Json(name = "p_payin_key") val payinKey: String,
  @Json(name = "p_payout_key") val payoutKey: String,
  @Json(name = "p_webhook_secret") val webhookSecret: String,
)

@JsonClass(generateAdapter = true)
data class CreateGatewayPayinBody(
  val amount: Double,
  @Json(name = "customer_phone") val customerPhone: String,
  @Json(name = "customer_name") val customerName: String = "",
  @Json(name = "customer_email") val customerEmail: String = "",
  @Json(name = "return_url") val returnUrl: String = "",
)

@JsonClass(generateAdapter = true)
data class CreateGatewayPayinResponse(
  val success: Boolean? = false,
  @Json(name = "order_ref") val orderRef: String? = "",
  @Json(name = "provider_ref") val providerRef: String? = "",
  @Json(name = "checkout_url") val checkoutUrl: String? = "",
  val error: String? = null,
)

@JsonClass(generateAdapter = true)
data class RegisterPushTokenRpc(
  @Json(name = "p_token") val token: String,
  @Json(name = "p_platform") val platform: String = "android",
)

@JsonClass(generateAdapter = true)
data class UnregisterPushTokenRpc(
  @Json(name = "p_token") val token: String,
)


