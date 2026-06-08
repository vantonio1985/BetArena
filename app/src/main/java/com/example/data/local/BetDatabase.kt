package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [UserWalletEntity::class, BetSlipEntity::class], version = 3, exportSchema = false)
abstract class BetDatabase : RoomDatabase() {
    abstract fun betDao(): BetDao

    companion object {
        @Volatile
        private var INSTANCE: BetDatabase? = null

        fun getDatabase(context: Context): BetDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BetDatabase::class.java,
                    "betarena_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
