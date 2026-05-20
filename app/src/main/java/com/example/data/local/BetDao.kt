package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BetDao {
    @Query("SELECT * FROM user_wallet WHERE id = 1 LIMIT 1")
    fun getWallet(): Flow<UserWalletEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWallet(wallet: UserWalletEntity)

    @Update
    suspend fun updateWallet(wallet: UserWalletEntity)

    @Query("SELECT * FROM bet_slips ORDER BY timestamp DESC")
    fun getAllBets(): Flow<List<BetSlipEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBet(bet: BetSlipEntity)

    @Update
    suspend fun updateBet(bet: BetSlipEntity)

    @Query("DELETE FROM bet_slips")
    suspend fun clearAllBets()
}
