package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_wallet")
data class UserWalletEntity(
    @PrimaryKey val id: Int = 1,
    val balance: Double = 1250.0, // Matches the currently selected currency balance
    val username: String = "Víctor Molina",
    val email: String = "vantoniomolina@gmail.com",
    val membershipTier: String = "Socio VIP Esmeralda",
    val registrationDate: String = "Mayo 2026",
    
    // Multi-currency balances requested by user
    val balanceUSD: Double = 1250.0,
    val balanceVES: Double = 45000.0,
    val balanceEUR: Double = 1100.0,
    val balanceBTC: Double = 0.045,
    val balanceETH: Double = 0.72,
    val selectedCurrency: String = "USD",
    
    // Bonuses State
    val welcomeBonusClaimed: Boolean = false,
    val reloadBonusAvailable: Boolean = true,
    val loyaltyBonusClaimed: Boolean = false,
    
    // Cashback / Moneyback Special State
    val accumulatedCashback: Double = 35.50, // Initial claimable cashback for user delight!
    val totalCashbackClaimed: Double = 120.0, // Historical visual tracker
    
    // Stats
    val totalBetsCount: Int = 12,
    val activePromoApplied: String = "",

    // Extended profile fields for 18+ registration & security code validation
    val birthday: String = "1995-10-12",
    val country: String = "Venezuela",
    val phone: String = "+584121234567",
    val isLoggedIn: Boolean = false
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
    val currency: String = "USD", // The currency this bet was placed with
    val timestamp: Long = System.currentTimeMillis()
)
