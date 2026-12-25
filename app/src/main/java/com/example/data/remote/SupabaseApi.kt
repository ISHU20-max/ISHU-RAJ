package com.example.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface SupabaseApi {
  // ---- Auth ----
  @POST("auth/v1/token?grant_type=password")
  suspend fun signInWithPassword(@Body body: SupabaseSignInBody): SupabaseAuthResponse

  @POST("auth/v1/signup")
  suspend fun signUp(@Body body: SupabaseSignUpBody): SupabaseAuthResponse

  @POST("auth/v1/verify")
  suspend fun verifyOtp(@Body body: SupabaseVerifyOtpBody): SupabaseAuthResponse

  @POST("auth/v1/resend")
  suspend fun resendOtp(@Body body: SupabaseResendOtpBody)

  @POST("auth/v1/recover")
  suspend fun recoverPassword(@Body body: SupabaseRecoverBody)

  @POST("auth/v1/logout")
  suspend fun signOut()

  // ---- Config ----
  @GET("rest/v1/app_config?id=eq.1&select=*")
  suspend fun getAppConfig(): List<AppConfigDto>

  // ---- Profiles & State ----
  @GET("rest/v1/profiles?select=*")
  suspend fun getProfileById(@Query("id") idFilter: String): List<ProfileDto>

  @PATCH("rest/v1/profiles")
  suspend fun updateProfile(
    @Query("id") idFilter: String,
    @Body body: ProfilePatchBody,
  )

  @GET("rest/v1/user_state?select=*")
  suspend fun getUserState(@Query("user_id") userIdFilter: String): List<UserStateDto>

  // ---- Deposits / Withdrawals / Ledger ----
  @GET("rest/v1/deposits?select=*&order=created_at.desc")
  suspend fun getDeposits(@Query("user_id") userIdFilter: String? = null): List<DepositDto>

  @GET("rest/v1/withdrawals?select=*&order=created_at.desc")
  suspend fun getWithdrawals(@Query("user_id") userIdFilter: String? = null): List<WithdrawDto>

  @GET("rest/v1/ledger?select=*&order=created_at.desc&limit=200")
  suspend fun getLedger(@Query("user_id") userIdFilter: String): List<LedgerDto>

  @GET("rest/v1/user_plans?select=*&order=started_at.desc")
  suspend fun getUserPlans(@Query("user_id") userIdFilter: String): List<UserPlanDto>

  @GET("rest/v1/notifications?select=*&order=created_at.desc&limit=50")
  suspend fun getNotifications(@Query("user_id") userIdFilter: String): List<NotificationDto>

  // ---- Atomic RPC Endpoints ----
  @POST("rest/v1/rpc/request_deposit")
  suspend fun requestDeposit(@Body body: RequestDepositRpc): Map<String, Any>

  @POST("rest/v1/rpc/request_withdraw")
  suspend fun requestWithdraw(@Body body: RequestWithdrawRpc): Map<String, Any>

  @POST("rest/v1/rpc/trade_coin")
  suspend fun tradeCoin(@Body body: TradeCoinRpc): TradeResultDto

  @POST("rest/v1/rpc/buy_plan")
  suspend fun buyPlan(@Body body: BuyPlanRpc): Map<String, Any>

  @POST("rest/v1/rpc/claim_scratch")
  suspend fun claimScratch(): ClaimScratchResultDto

  @POST("rest/v1/rpc/accrue_my_plan_earnings")
  suspend fun accrueMyPlanEarnings(): Map<String, Any>

  // ---- Admin RPC Endpoints ----
  @POST("rest/v1/rpc/admin_check_role")
  suspend fun adminCheckRole(): Boolean

  @POST("rest/v1/rpc/admin_get_overview")
  suspend fun adminGetOverview(): AdminOverviewDto

  @POST("rest/v1/rpc/admin_review_deposit")
  suspend fun adminReviewDeposit(@Body body: AdminReviewDepositRpc): Map<String, Any>

  @POST("rest/v1/rpc/admin_review_withdraw")
  suspend fun adminReviewWithdraw(@Body body: AdminReviewWithdrawRpc): Map<String, Any>

  @POST("rest/v1/rpc/admin_update_config")
  suspend fun adminUpdateConfig(@Body body: AdminUpdateConfigRpc): AppConfigDto
}
