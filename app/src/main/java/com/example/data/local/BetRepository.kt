package com.example.data.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class BetRepository(private val betDao: BetDao) {

    val walletFlow: Flow<UserWalletEntity?> = betDao.getWallet()
    val allBetsFlow: Flow<List<BetSlipEntity>> = betDao.getAllBets()

    suspend fun checkAndInitializeWallet() {
        val currentWallet = betDao.getWallet().firstOrNull()
        if (currentWallet == null) {
            betDao.insertWallet(UserWalletEntity(id = 1))
        }
    }

    private fun adjustWalletBalances(wallet: UserWalletEntity, balanceChange: Double): UserWalletEntity {
        val newBalance = wallet.balance + balanceChange
        return when (wallet.selectedCurrency) {
            "USD" -> wallet.copy(balance = newBalance, balanceUSD = wallet.balanceUSD + balanceChange)
            "VES" -> wallet.copy(balance = newBalance, balanceVES = wallet.balanceVES + balanceChange)
            "EUR" -> wallet.copy(balance = newBalance, balanceEUR = wallet.balanceEUR + balanceChange)
            "BTC" -> wallet.copy(balance = newBalance, balanceBTC = wallet.balanceBTC + balanceChange)
            "ETH" -> wallet.copy(balance = newBalance, balanceETH = wallet.balanceETH + balanceChange)
            else -> wallet.copy(balance = newBalance, balanceUSD = wallet.balanceUSD + balanceChange)
        }
    }

    suspend fun placeBet(
        eventId: String,
        eventType: String,
        eventTitle: String,
        selection: String,
        odds: Double,
        stake: Double
    ): Boolean {
        val currentWallet = betDao.getWallet().firstOrNull() ?: UserWalletEntity(id = 1)
        if (currentWallet.balance >= stake && stake > 0) {
            val updatedWallet = adjustWalletBalances(currentWallet, -stake).copy(
                totalBetsCount = currentWallet.totalBetsCount + 1
            )
            betDao.insertWallet(updatedWallet)
            
            val potentialPayout = stake * odds
            val bet = BetSlipEntity(
                eventId = eventId,
                eventType = eventType,
                eventTitle = eventTitle,
                selection = selection,
                odds = odds,
                stake = stake,
                outcome = "PENDING",
                potentialPayout = potentialPayout,
                currency = currentWallet.selectedCurrency
            )
            betDao.insertBet(bet)
            return true
        }
        return false
    }

    suspend fun updateBetOutcome(betId: Long, isWinner: Boolean) {
        // Direct bet resolution
    }

    suspend fun resolveBetSlip(betSlip: BetSlipEntity, won: Boolean) {
        val outcome = if (won) "WON" else "LOST"
        val updatedBet = betSlip.copy(outcome = outcome)
        betDao.updateBet(updatedBet)

        val currentWallet = betDao.getWallet().firstOrNull() ?: UserWalletEntity(id = 1)
        if (won) {
            val updatedWallet = adjustWalletBalances(currentWallet, betSlip.potentialPayout)
            betDao.insertWallet(updatedWallet)
        } else {
            // Money Back Special: 15% of lost stake is added to claimable cashback!
            val addedCashback = betSlip.stake * 0.15
            val newAccumulated = currentWallet.accumulatedCashback + addedCashback
            betDao.insertWallet(currentWallet.copy(accumulatedCashback = newAccumulated))
        }
    }

    suspend fun reloadWallet() {
        val currentWallet = betDao.getWallet().firstOrNull() ?: UserWalletEntity(id = 1)
        val amount = when (currentWallet.selectedCurrency) {
            "USD" -> 500.0
            "VES" -> 20000.0
            "EUR" -> 500.0
            "BTC" -> 0.005
            "ETH" -> 0.1
            else -> 500.0
        }
        val updated = adjustWalletBalances(currentWallet, amount)
        betDao.insertWallet(updated)
    }

    suspend fun switchCurrency(currency: String) {
        val currentWallet = betDao.getWallet().firstOrNull() ?: UserWalletEntity(id = 1)
        val newBalance = when (currency) {
            "USD" -> currentWallet.balanceUSD
            "VES" -> currentWallet.balanceVES
            "EUR" -> currentWallet.balanceEUR
            "BTC" -> currentWallet.balanceBTC
            "ETH" -> currentWallet.balanceETH
            else -> currentWallet.balanceUSD
        }
        val updated = currentWallet.copy(
            selectedCurrency = currency,
            balance = newBalance
        )
        betDao.insertWallet(updated)
    }

    suspend fun depositSpecificCurrency(currency: String, amount: Double) {
        val currentWallet = betDao.getWallet().firstOrNull() ?: UserWalletEntity(id = 1)
        
        var updated = when (currency) {
            "USD" -> currentWallet.copy(balanceUSD = currentWallet.balanceUSD + amount)
            "VES" -> currentWallet.copy(balanceVES = currentWallet.balanceVES + amount)
            "EUR" -> currentWallet.copy(balanceEUR = currentWallet.balanceEUR + amount)
            "BTC" -> currentWallet.copy(balanceBTC = currentWallet.balanceBTC + amount)
            "ETH" -> currentWallet.copy(balanceETH = currentWallet.balanceETH + amount)
            else -> currentWallet
        }
        
        if (updated.selectedCurrency == currency) {
            val updatedMain = when (currency) {
                "USD" -> updated.balanceUSD
                "VES" -> updated.balanceVES
                "EUR" -> updated.balanceEUR
                "BTC" -> updated.balanceBTC
                "ETH" -> updated.balanceETH
                else -> updated.balanceUSD
            }
            updated = updated.copy(balance = updatedMain)
        }
        betDao.insertWallet(updated)
    }

    suspend fun claimWelcomeBonus(): Boolean {
        val currentWallet = betDao.getWallet().firstOrNull() ?: UserWalletEntity(id = 1)
        if (!currentWallet.welcomeBonusClaimed) {
            val bonus = when (currentWallet.selectedCurrency) {
                "USD" -> 250.0
                "VES" -> 10000.0
                "EUR" -> 250.0
                "BTC" -> 0.002
                "ETH" -> 0.04
                else -> 250.0
            }
            val updated = adjustWalletBalances(currentWallet, bonus).copy(welcomeBonusClaimed = true)
            betDao.insertWallet(updated)
            return true
        }
        return false
    }

    suspend fun claimLoyaltyBonus(): Boolean {
        val currentWallet = betDao.getWallet().firstOrNull() ?: UserWalletEntity(id = 1)
        if (!currentWallet.loyaltyBonusClaimed) {
            val bonus = when (currentWallet.selectedCurrency) {
                "USD" -> 150.0
                "VES" -> 6000.0
                "EUR" -> 150.0
                "BTC" -> 0.001
                "ETH" -> 0.02
                else -> 150.0
            }
            val updated = adjustWalletBalances(currentWallet, bonus).copy(loyaltyBonusClaimed = true)
            betDao.insertWallet(updated)
            return true
        }
        return false
    }

    suspend fun redeemCashback(): Double {
        val currentWallet = betDao.getWallet().firstOrNull() ?: UserWalletEntity(id = 1)
        val cashbackToClaim = currentWallet.accumulatedCashback
        if (cashbackToClaim > 0) {
            val updated = adjustWalletBalances(currentWallet, cashbackToClaim).copy(
                accumulatedCashback = 0.0,
                totalCashbackClaimed = currentWallet.totalCashbackClaimed + cashbackToClaim
            )
            betDao.insertWallet(updated)
            return cashbackToClaim
        }
        return 0.0
    }

    suspend fun applyPromoCode(code: String): Boolean {
        val currentWallet = betDao.getWallet().firstOrNull() ?: UserWalletEntity(id = 1)
        if (code.isNotBlank() && currentWallet.activePromoApplied != code) {
            val multiplier = when (code.uppercase()) {
                "BENZEMA" -> 0.2
                "HIPISMO777" -> 0.5
                "IA_SPECIAL" -> 1.0
                else -> 0.1
            }
            
            val bonusAmount = when (currentWallet.selectedCurrency) {
                "USD" -> 150.0 * multiplier
                "VES" -> 6000.0 * multiplier
                "EUR" -> 150.0 * multiplier
                "BTC" -> 0.001 * multiplier
                "ETH" -> 0.02 * multiplier
                else -> 100.0 * multiplier
            }
            
            val updated = adjustWalletBalances(currentWallet, bonusAmount).copy(
                activePromoApplied = code.uppercase()
            )
            betDao.insertWallet(updated)
            return true
        }
        return false
    }

    suspend fun registerUserProfile(name: String, email: String, membership: String) {
        val currentWallet = betDao.getWallet().firstOrNull() ?: UserWalletEntity(id = 1)
        val updated = currentWallet.copy(
            username = name.trim(),
            email = email.trim(),
            membershipTier = membership.trim(),
            registrationDate = "Mayo 2026",
            isLoggedIn = true
        )
        betDao.insertWallet(updated)
    }

    suspend fun registerUserCompleto(
        name: String,
        email: String,
        birthday: String,
        country: String,
        phone: String,
        currency: String
    ) {
        val currentWallet = betDao.getWallet().firstOrNull() ?: UserWalletEntity(id = 1)
        val updated = currentWallet.copy(
            username = name.trim(),
            email = email.trim(),
            birthday = birthday.trim(),
            country = country.trim(),
            phone = phone.trim(),
            selectedCurrency = currency.trim(),
            membershipTier = "Socio Premium",
            isLoggedIn = true,
            registrationDate = "Mayo 2026"
        )
        betDao.insertWallet(updated)
    }

    suspend fun loginUser(email: String): Boolean {
        val currentWallet = betDao.getWallet().firstOrNull() ?: UserWalletEntity(id = 1)
        val updated = currentWallet.copy(
            email = email.trim(),
            isLoggedIn = true
        )
        betDao.insertWallet(updated)
        return true
    }

    suspend fun logoutUser() {
        val currentWallet = betDao.getWallet().firstOrNull() ?: UserWalletEntity(id = 1)
        val updated = currentWallet.copy(
            isLoggedIn = false
        )
        betDao.insertWallet(updated)
    }

    suspend fun payForAiAdvice(): Boolean {
        val currentWallet = betDao.getWallet().firstOrNull() ?: UserWalletEntity(id = 1)
        val cost = when (currentWallet.selectedCurrency) {
            "USD" -> 2.50
            "VES" -> 100.00
            "EUR" -> 2.00
            "BTC" -> 0.0001
            "ETH" -> 0.0015
            else -> 2.50
        }
        if (currentWallet.balance >= cost) {
            val updated = adjustWalletBalances(currentWallet, -cost)
            betDao.insertWallet(updated)
            return true
        }
        return false
    }

    suspend fun clearHistory() {
        betDao.clearAllBets()
    }
}
