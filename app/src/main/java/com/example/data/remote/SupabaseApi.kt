package com.example.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

interface SupabaseApi {
  // ---- Auth ----
  @POST("auth/v1/token?grant_type=password")
  suspend fun signInWithPassword(@Body body: SupabaseSignInBody): SupabaseAuthResponse

  @POST("auth/v1/token?grant_type=refresh_token")
  suspend fun refreshSession(@Body body: SupabaseRefreshBody): SupabaseAuthResponse

  @POST("auth/v1/signup")
  suspend fun signUp(@Body body: SupabaseSignUpBody): SupabaseAuthResponse

  @POST("auth/v1/verify")
  suspend fun verifyOtp(@Body body: SupabaseVerifyOtpBody): SupabaseAuthResponse

  @POST("auth/v1/resend")
  suspend fun resendOtp(@Body body: SupabaseResendOtpBody)

  @POST("auth/v1/recover")
  suspend fun recoverPassword(@Body body: SupabaseRecoverBody)

  @PUT("auth/v1/user")
  suspend fun updateAuthPassword(@Body body: SupabaseUpdateUserBody): SupabaseAuthUserDto

  @POST("auth/v1/logout")
  suspend fun signOut()

  // ---- Config & Plans ----
  @GET("rest/v1/app_config?id=eq.1&select=*")
  suspend fun getAppConfig(): List<AppConfigDto>

  @PATCH("rest/v1/app_config?id=eq.1")
  suspend fun patchAppConfigExtras(@Body body: AppConfigExtrasPatchBody)

  @GET("rest/v1/plans?select=*&order=sort_order.asc,amount.asc")
  suspend fun getCatalogPlans(): List<PlanDto>

  // ---- Profiles & State ----
  @GET("rest/v1/profiles?select=*")
  suspend fun getProfileById(@Query("id") idFilter: String): List<ProfileDto>

  @GET("rest/v1/profiles?select=*&order=created_at.desc")
  suspend fun getAllProfiles(): List<ProfileDto>

  @PATCH("rest/v1/profiles")
  suspend fun updateProfile(
    @Query("id") idFilter: String,
    @Body body: ProfilePatchBody,
  )

  @GET("rest/v1/user_state?select=*")
  suspend fun getUserState(@Query("user_id") userIdFilter: String): List<UserStateDto>

  @GET("rest/v1/user_state?select=*")
  suspend fun getAllUserStates(): List<UserStateDto>

  // ---- Deposits / Withdrawals / Ledger ----
  @GET("rest/v1/deposits?select=*&order=created_at.desc")
  suspend fun getDeposits(@Query("user_id") userIdFilter: String? = null): List<DepositDto>

  @GET("rest/v1/withdrawals?select=*&order=created_at.desc")
  suspend fun getWithdrawals(@Query("user_id") userIdFilter: String? = null): List<WithdrawDto>

  @GET("rest/v1/ledger?select=*&order=created_at.desc&limit=200")
  suspend fun getLedger(@Query("user_id") userIdFilter: String): List<LedgerDto>

  @GET("rest/v1/user_plans?select=*&order=started_at.desc")
  suspend fun getUserPlans(@Query("user_id") userIdFilter: String): List<UserPlanDto>

  @GET("rest/v1/user_plans?select=*&order=started_at.desc")
  suspend fun getAllUserPlans(): List<UserPlanDto>

  @GET("rest/v1/notifications?select=*&order=created_at.desc&limit=50")
  suspend fun getNotifications(@Query("user_id") userIdFilter: String): List<NotificationDto>

  // ---- Atomic RPC Endpoints ----
  @POST("rest/v1/rpc/request_deposit")
  suspend fun requestDeposit(@Body body: RequestDepositRpc): Map<String, Any>

  @POST("rest/v1/rpc/request_withdraw")
  suspend fun requestWithdraw(@Body body: RequestWithdrawRpc): Map<String, Any>

  @POST("rest/v1/rpc/trade_coin")
  suspend fun tradeCoin(@Body body: TradeCoinRpc): TradeResultDto

  @POST("rest/v1/rpc/trade_coin_v2")
  suspend fun tradeCoinV2(@Body body: TradeCoinV2Rpc): TradeResultDto

  @POST("rest/v1/rpc/buy_plan")
  suspend fun buyPlan(@Body body: BuyPlanRpc): Map<String, Any>

  @POST("rest/v1/rpc/claim_scratch")
  suspend fun claimScratch(): ClaimScratchResultDto

  @POST("rest/v1/rpc/accrue_my_plan_earnings")
  suspend fun accrueMyPlanEarnings(): Map<String, Any>

  @POST("rest/v1/rpc/get_my_referrals")
  suspend fun getMyReferrals(): List<ReferralDto>

  @POST("rest/v1/rpc/mark_all_notifications_read")
  suspend fun markAllNotificationsRead()

  // ---- Admin RPC Endpoints ----
  @POST("rest/v1/rpc/admin_check_role")
  suspend fun adminCheckRole(): Boolean

  @POST("rest/v1/rpc/admin_get_overview")
  suspend fun adminGetOverview(): AdminOverviewDto

  @POST("rest/v1/rpc/admin_get_users_full")
  suspend fun adminGetUsersFull(): List<AdminUserFullDto>

  @POST("rest/v1/rpc/admin_review_deposit")
  suspend fun adminReviewDeposit(@Body body: AdminReviewDepositRpc): Map<String, Any>

  @POST("rest/v1/rpc/admin_review_withdraw")
  suspend fun adminReviewWithdraw(@Body body: AdminReviewWithdrawRpc): Map<String, Any>

  @POST("rest/v1/rpc/admin_update_config")
  suspend fun adminUpdateConfig(@Body body: AdminUpdateConfigRpc): AppConfigDto

  @POST("rest/v1/rpc/admin_update_config_v2")
  suspend fun adminUpdateConfigV2(@Body body: AdminUpdateConfigV2Rpc): AppConfigDto

  @POST("rest/v1/rpc/admin_upsert_plan")
  suspend fun adminUpsertPlan(@Body body: AdminUpsertPlanRpc): PlanDto

  @POST("rest/v1/rpc/admin_delete_plan")
  suspend fun adminDeletePlan(@Body body: AdminDeletePlanRpc)

  @POST("rest/v1/rpc/admin_broadcast_notification")
  suspend fun adminBroadcastNotification(@Body body: AdminBroadcastNotificationRpc): Map<String, Any>

  @POST("rest/v1/rpc/accrue_all_plan_earnings")
  suspend fun adminCreditDueIncomeNow()

  @POST("rest/v1/rpc/admin_get_gateway_config")
  suspend fun adminGetGatewayConfig(): GatewayConfigDto

  @POST("rest/v1/rpc/admin_set_gateway_config")
  suspend fun adminSetGatewayConfig(@Body body: AdminSetGatewayConfigRpc): GatewayConfigDto

  @POST("rest/v1/rpc/admin_clear_gateway_keys")
  suspend fun adminClearGatewayKeys(): GatewayConfigDto

  @POST("functions/v1/gateway-payin")
  suspend fun createGatewayPayin(@Body body: CreateGatewayPayinBody): CreateGatewayPayinResponse

  @POST("rest/v1/rpc/register_admin_push_token")
  suspend fun registerAdminPushToken(@Body body: RegisterPushTokenRpc)

  @POST("rest/v1/rpc/unregister_admin_push_token")
  suspend fun unregisterAdminPushToken(@Body body: UnregisterPushTokenRpc)
}

