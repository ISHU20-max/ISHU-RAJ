package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R

data class AppConfig(
  val upiId: String = "9229840449@fam",
  val tradePrice: Double = 100.0,
  val refBonus: Double = 50.0,
  val planDailyRate: Double = 0.02,
  val planDays: Int = 15,
  val minDep: Double = 100.0,
  val maxDep: Double = 100_000.0,
  val minWit: Double = 300.0,
  val maxWit: Double = 100_000.0,
  val supportTg: String = "https://t.me/+9Mj4SLRdtOs4M2E9",
)

data class PlanSpec(
  val amount: Int,
  val name: String,
  @DrawableRes val coinRes: Int,
  val isGold: Boolean,
)

object PlanCatalog {
  val plans: List<PlanSpec> =
    listOf(
      PlanSpec(300, "Bronze", R.drawable.img_coin_blue, false),
      PlanSpec(500, "Silver", R.drawable.img_coin_blue, false),
      PlanSpec(1000, "Gold", R.drawable.img_coin_blue, false),
      PlanSpec(2000, "Platinum", R.drawable.img_coin_gold, true),
      PlanSpec(5000, "Diamond", R.drawable.img_coin_gold, true),
      PlanSpec(10000, "Crown", R.drawable.img_coin_gold, true),
    )
}

data class UserProfile(
  val id: String,
  val uid: String,
  val name: String,
  val identifier: String,
  val role: String = "user",
  val referralCode: String,
  val referralsCount: Int = 0,
  val balance: Double = 0.0,
  val coinQty: Int = 0,
  val coinCost: Double = 0.0,
  val scratchExtra: Int = 0,
  val scratchDay: String = "",
  val scratchUsedToday: Int = 0,
  val savedUpi: String = "",
  val avatarUri: String = "",
)

data class ActivePlan(
  val id: String,
  val userId: String,
  val planAmount: Int,
  val planName: String,
  val dailyRate: Double,
  val totalDays: Int,
  val daysCredited: Int,
  val startedAtMs: Long,
)

enum class RequestStatus(val raw: String) {
  PENDING("pending"),
  APPROVED("approved"),
  REJECTED("rejected");

  companion object {
    fun fromRaw(value: String): RequestStatus =
      when (value.lowercase()) {
        "approved", "confirmed" -> APPROVED
        "rejected", "cancelled" -> REJECTED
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
  val createdAtMs: Long,
)

data class AdminOverview(
  val totalUsers: Int = 0,
  val pendingDeposits: Int = 0,
  val pendingWithdrawals: Int = 0,
  val activePlans: Int = 0,
  val totalApprovedDeposits: Double = 0.0,
)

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
}

enum class BackendMode {
  SUPABASE_LIVE,
  LOCAL_PREVIEW,
}
