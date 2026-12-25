package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_config")
data class ConfigEntity(
  @PrimaryKey val id: Int = 1,
  val upiId: String,
  val tradePrice: Double,
  val refBonus: Double,
  val planDailyRate: Double,
  val planDays: Int,
  val minDep: Double,
  val maxDep: Double,
  val minWit: Double,
  val maxWit: Double,
  val supportTg: String,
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

@Entity(tableName = "user_plans")
data class ActivePlanEntity(
  @PrimaryKey val id: String,
  val userId: String,
  val planAmount: Int,
  val planName: String,
  val dailyRate: Double,
  val totalDays: Int,
  val daysCredited: Int,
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
  val createdAtMs: Long,
)
