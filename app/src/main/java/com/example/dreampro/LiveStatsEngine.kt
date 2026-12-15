package com.example.dreampro

data class BallCommentaryEvent(
    val overText: String,
    val summary: String,
    val fantasyDelta: Int,
    val timestamp: Long = System.currentTimeMillis()
)

object LiveStatsEngine {
    fun calculateStrikeRateBonus(runs: Int, balls: Int): Int {
        if (balls < 10) return 0
        val sr = (runs.toDouble() / balls.toDouble()) * 100.0
        return when {
            sr >= 170.0 -> 12
            sr >= 150.0 -> 8
            sr >= 130.0 -> 4
            sr < 70.0 -> -6
            else -> 0
        }
    }

    fun calculateEconomyBonus(runsConceded: Int, overs: Double): Int {
        if (overs < 2.0) return 0
        val econ = runsConceded / overs
        return when {
            econ <= 5.0 -> 12
            econ <= 6.5 -> 6
            econ >= 11.0 -> -6
            else -> 0
        }
    }
}
