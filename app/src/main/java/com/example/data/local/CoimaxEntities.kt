package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_config")
data class ConfigEntity(
  @PrimaryKey val id: Int = 1,
  val upiId: String,
  val appName: String = "Coimax",
  val appLogoUrl: String = "",
  val tradePrice: Double,
  val tradeMode: String = "auto",
  val refBonus: Double,
  val planDailyRate: Double,
  val planDays: Int,
  val minDep: Double,
  val maxDep: Double,
  val minWit: Double,
  val maxWit: Double,
  val supportTg: String,
  val popupEnabled: Boolean = false,
  val popupTitle: String = "Welcome to Coimax!",
  val popupMessage: String = "Check out our brand-new VIP & High-Yield Invest plans today.",
  val popupImageUrl: String = "",
  val popupImageRatio: String = "16:9",
  val popupLinkUrl: String = "",
  val popupLinkLabel: String = "",
  val popupSeconds: Int = 8,
  val popupExpiresAtMs: Long = 0L,
  val payoutMode: String = "auto",
  val payoutHourIst: Int = 0,
  val payoutMinuteIst: Int = 0,
  val depositMode: String = "manual",
  val withdrawMode: String = "manual",
  val popupMode: String = "auto",
  val notifyMode: String = "auto",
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

@Entity(tableName = "plans")
data class PlanEntity(
  @PrimaryKey val id: String,
  val category: String,
  val amount: Int,
  val name: String,
  val dailyRate: Double,
  val durationValue: Int,
  val durationUnit: String,
  val durationSeconds: Long,
  val imageUrl: String,
  val isGold: Boolean,
  val sortOrder: Int,
  val isActive: Boolean,
)

@Entity(tableName = "users")
data class UserEntity(
  @PrimaryKey val id: String,
  val uid: String,
  val name: String,
  val identifier: String,
  val passwordHash: String,
  val passwordSalt: String,
  val role: String,
  val referralCode: String,
  val referredById: String?,
  val referralsCount: Int,
  val referralRewarded: Boolean = false,
  val balance: Double,
  val coinQty: Int,
  val coinCost: Double,
  val scratchExtra: Int,
  val scratchDay: String,
  val scratchUsedToday: Int,
  val savedUpi: String,
  val avatarUri: String,
  val createdAtMs: Long,
)

@Entity(tableName = "referral_events")
data class ReferralEventEntity(
  @PrimaryKey val id: String,
  val inviterId: String,
  val referredUserId: String,
  val referredName: String,
  val referredUid: String,
  val rewarded: Boolean,
  val rewardAmount: Double,
  val createdAtMs: Long,
)

@Entity(tableName = "user_plans")
data class ActivePlanEntity(
  @PrimaryKey val id: String,
  val userId: String,
  val planId: String = "",
  val category: String = "invest",
  val planAmount: Int,
  val planName: String,
  val dailyRate: Double,
  val totalDays: Int,
  val daysCredited: Int,
  val durationValue: Int = totalDays,
  val durationUnit: String = "day",
  val durationSeconds: Long = totalDays * 86_400L,
  val imageUrl: String = "",
  val startedAtMs: Long,
)

@Entity(tableName = "deposits")
data class DepositEntity(
  @PrimaryKey val id: String,
  val userId: String,
  val userUid: String,
  val userName: String,
  val amount: Double,
  val utr: String,
  val status: String,
  val createdAtMs: Long,
)

@Entity(tableName = "withdrawals")
data class WithdrawEntity(
  @PrimaryKey val id: String,
  val userId: String,
  val userUid: String,
  val userName: String,
  val amount: Double,
  val upiId: String,
  val status: String,
  val createdAtMs: Long,
)

@Entity(tableName = "ledger")
data class LedgerEntity(
  @PrimaryKey val id: String,
  val userId: String,
  val title: String,
  val amount: Double,
  val note: String,
  val status: String,
  val createdAtMs: Long,
)

@Entity(tableName = "notifications")
data class NotificationEntity(
  @PrimaryKey val id: String,
  val userId: String,
  val message: String,
  val isRead: Boolean = false,
  val createdAtMs: Long,
)
