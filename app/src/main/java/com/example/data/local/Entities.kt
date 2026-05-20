package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_wallet")
data class UserWalletEntity(
    @PrimaryKey val id: Int = 1,
    val balance: Double = 1000.0
)

@Entity(tableName = "bet_slips")
data class BetSlipEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val eventId: String,
    val eventType: String, // "FOOTBALL", "BASKETBALL", "HORSE"
    val eventTitle: String, // "Real Madrid vs Barcelona" or "Gran Premio de Madrid"
    val selection: String, // "Real Madrid", "Empate", "Horse #4 - Rayo Negro"
    val odds: Double,
    val stake: Double,
    val outcome: String, // "PENDING", "WON", "LOST"
    val potentialPayout: Double,
    val timestamp: Long = System.currentTimeMillis()
)
