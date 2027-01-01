package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
  entities = [
    ConfigEntity::class,
    PlanEntity::class,
    UserEntity::class,
    ReferralEventEntity::class,
    ActivePlanEntity::class,
    DepositEntity::class,
    WithdrawEntity::class,
    LedgerEntity::class,
    NotificationEntity::class,
  ],
  version = 10,
  exportSchema = false,
)
abstract class CoimaxDatabase : RoomDatabase() {
  abstract fun coimaxDao(): CoimaxDao

  companion object {
    @Volatile private var instance: CoimaxDatabase? = null

    fun getInstance(context: Context): CoimaxDatabase =
      instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                CoimaxDatabase::class.java,
                "coimax_local.db",
              )
              .fallbackToDestructiveMigration(true)
              .build()
              .also { instance = it }
        }
  }
}
