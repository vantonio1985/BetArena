package com.example.data.local

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull

class BetRepository(private val betDao: BetDao) {

    val walletFlow: Flow<UserWalletEntity?> = betDao.getWallet()
    val allBetsFlow: Flow<List<BetSlipEntity>> = betDao.getAllBets()

    suspend fun checkAndInitializeWallet() {
        val currentWallet = betDao.getWallet().firstOrNull()
        if (currentWallet == null) {
            betDao.insertWallet(UserWalletEntity(id = 1, balance = 1000.0))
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
        val currentWallet = betDao.getWallet().firstOrNull() ?: UserWalletEntity(id = 1, balance = 1000.0)
        if (currentWallet.balance >= stake && stake > 0) {
            val newBalance = currentWallet.balance - stake
            betDao.insertWallet(currentWallet.copy(balance = newBalance))
            
            val potentialPayout = stake * odds
            val bet = BetSlipEntity(
                eventId = eventId,
                eventType = eventType,
                eventTitle = eventTitle,
                selection = selection,
                odds = odds,
                stake = stake,
                outcome = "PENDING",
                potentialPayout = potentialPayout
            )
            betDao.insertBet(bet)
            return true
        }
        return false
    }

    suspend fun updateBetOutcome(betId: Long, isWinner: Boolean) {
        // Find bet implementation or update directly
        // Usually, when live events are decided, we scan and resolve them.
        // Let's implement resolving a single bet for direct user convenience, or automatically.
    }

    suspend fun resolveBetSlip(betSlip: BetSlipEntity, won: Boolean) {
        val outcome = if (won) "WON" else "LOST"
        val updatedBet = betSlip.copy(outcome = outcome)
        betDao.updateBet(updatedBet)

        if (won) {
            val currentWallet = betDao.getWallet().firstOrNull() ?: UserWalletEntity(id = 1, balance = 1000.0)
            val newBalance = currentWallet.balance + betSlip.potentialPayout
            betDao.insertWallet(currentWallet.copy(balance = newBalance))
        }
    }

    suspend fun reloadWallet() {
        val currentWallet = betDao.getWallet().firstOrNull() ?: UserWalletEntity(id = 1, balance = 1000.0)
        val newBalance = currentWallet.balance + 500.0
        betDao.insertWallet(currentWallet.copy(balance = newBalance))
    }

    suspend fun clearHistory() {
        betDao.clearAllBets()
    }
}
