package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CoimaxDao {
  // Config
  @Query("SELECT * FROM app_config WHERE id = 1")
  fun observeConfig(): Flow<ConfigEntity?>

  @Query("SELECT * FROM app_config WHERE id = 1")
  suspend fun getConfig(): ConfigEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertConfig(config: ConfigEntity)

  // Catalog Plans
  @Query("SELECT * FROM plans ORDER BY sortOrder ASC, amount ASC")
  suspend fun getAllCatalogPlans(): List<PlanEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertCatalogPlan(plan: PlanEntity)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertCatalogPlans(plans: List<PlanEntity>)

  @Query("DELETE FROM plans WHERE id = :id")
  suspend fun deleteCatalogPlan(id: String)

  // Users
  @Query("SELECT * FROM users ORDER BY createdAtMs DESC")
  suspend fun getAllUsers(): List<UserEntity>

  @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
  suspend fun getUserById(id: String): UserEntity?

  @Query("SELECT * FROM users WHERE LOWER(identifier) = LOWER(:identifier) LIMIT 1")
  suspend fun getUserByIdentifier(identifier: String): UserEntity?

  @Query("SELECT * FROM users WHERE UPPER(referralCode) = UPPER(:code) LIMIT 1")
  suspend fun getUserByReferralCode(code: String): UserEntity?

  @Query("SELECT COUNT(*) FROM users")
  suspend fun countUsers(): Int

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertUser(user: UserEntity)

  @Update
  suspend fun updateUser(user: UserEntity)

  // Referrals
  @Query("SELECT * FROM referral_events WHERE inviterId = :inviterId ORDER BY createdAtMs DESC")
  suspend fun getReferralsForInviter(inviterId: String): List<ReferralEventEntity>

  @Query("SELECT * FROM referral_events WHERE referredUserId = :referredUserId LIMIT 1")
  suspend fun getReferralEventByReferredUser(referredUserId: String): ReferralEventEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertReferralEvent(event: ReferralEventEntity)

  // Active User Plans
  @Query("SELECT * FROM user_plans WHERE userId = :userId ORDER BY startedAtMs DESC")
  suspend fun getPlansForUser(userId: String): List<ActivePlanEntity>

  @Query("SELECT * FROM user_plans ORDER BY startedAtMs DESC")
  suspend fun getAllActivePlans(): List<ActivePlanEntity>

  @Query("SELECT COUNT(*) FROM user_plans")
  suspend fun countAllPlans(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertPlan(plan: ActivePlanEntity)

  @Update
  suspend fun updatePlan(plan: ActivePlanEntity)

  // Deposits
  @Query("SELECT * FROM deposits WHERE userId = :userId ORDER BY createdAtMs DESC")
  suspend fun getDepositsForUser(userId: String): List<DepositEntity>

  @Query("SELECT * FROM deposits ORDER BY createdAtMs DESC")
  suspend fun getAllDeposits(): List<DepositEntity>

  @Query("SELECT * FROM deposits WHERE id = :id LIMIT 1")
  suspend fun getDepositById(id: String): DepositEntity?

  @Query("SELECT * FROM deposits WHERE UPPER(utr) = UPPER(:utr) LIMIT 1")
  suspend fun getDepositByUtr(utr: String): DepositEntity?

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertDeposit(deposit: DepositEntity)

  @Update
  suspend fun updateDeposit(deposit: DepositEntity)

  // Withdrawals
  @Query("SELECT * FROM withdrawals WHERE userId = :userId ORDER BY createdAtMs DESC")
  suspend fun getWithdrawalsForUser(userId: String): List<WithdrawEntity>

  @Query("SELECT * FROM withdrawals ORDER BY createdAtMs DESC")
  suspend fun getAllWithdrawals(): List<WithdrawEntity>

  @Query("SELECT * FROM withdrawals WHERE id = :id LIMIT 1")
  suspend fun getWithdrawById(id: String): WithdrawEntity?

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertWithdraw(withdraw: WithdrawEntity)

  @Update
  suspend fun updateWithdraw(withdraw: WithdrawEntity)

  // Ledger
  @Query("SELECT * FROM ledger WHERE userId = :userId ORDER BY createdAtMs DESC LIMIT 200")
  suspend fun getLedgerForUser(userId: String): List<LedgerEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertLedger(entry: LedgerEntity)

  // Notifications
  @Query("SELECT * FROM notifications WHERE userId = :userId AND createdAtMs >= :sinceMs ORDER BY createdAtMs DESC")
  suspend fun getNotificationsForUser(userId: String, sinceMs: Long): List<NotificationEntity>

  @Query("UPDATE notifications SET isRead = 1 WHERE userId = :userId")
  suspend fun markAllNotificationsRead(userId: String)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertNotification(item: NotificationEntity)
}
