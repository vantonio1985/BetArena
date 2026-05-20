package com.example.model

data class SportMatch(
    val id: String,
    val sportType: String, // "FOOTBALL", "BASKETBALL"
    val tournament: String, // "La Liga", "Champions League", "NBA"
    val teamHome: String,
    val teamAway: String,
    val scoreHome: Int,
    val scoreAway: Int,
    val minute: Int,
    val oddsHome: Double,
    val oddsDraw: Double, // 1.0 for basketball
    val oddsAway: Double,
    val isLive: Boolean,
    val status: String, // "LIVE", "FINISHED", "UPCOMING"
    
    // Stats
    val possessionHome: Int, // e.g. 54%
    val shotsHome: Int,
    val shotsAway: Int,
    val passAccuracyHome: Int, // e.g. 88%
    val passAccuracyAway: Int,
    val foulsHome: Int,
    val foulsAway: Int,
    val cornersHome: Int,
    val cornersAway: Int,
    
    // History
    val teamHomeForm: String, // "V D V V E"
    val teamAwayForm: String, // "E V D D V"
    val headToHeadRecord: String // "2 victorias Real Madrid, 1 empate, 1 de Barcelona"
)

data class RaceEvent(
    val id: String,
    val name: String,
    val location: String, // "Hipódromo de la Zarzuela", "Royal Ascot"
    val trackCondition: String, // "Firm", "Good", "Heavy"
    val lengthMeters: Int, // e.g. 1200
    val status: String, // "UPCOMING", "LIVE", "FINISHED"
    val currentSeconds: Int = 0,
    val runCompleted: Boolean = false,
    val runners: List<HorseRunner> = emptyList()
)

data class HorseRunner(
    val id: String,
    val name: String,
    val gateNumber: Int,
    val jockeyName: String,
    val age: Int,
    val weightKg: Int,
    val pedigreeFather: String,
    val pedigreeMother: String,
    val formHistory: String, // e.g. "1-3-2-2-5"
    val trainer: String,
    val winProbability: Int, // %
    val odds: Double,
    val distanceProgress: Double = 0.0, // meters run so far
    val currentPosition: Int = 0 // 1st, 2nd, 3rd, etc.
)
