package com.example.dreampro

data class ContestMode(
    val modeId: String,
    val title: String,
    val entryFee: Int,
    val maxSpots: Int,
    val winnerSplitLabel: String
)

object LeagueModesManager {
    fun getAvailableModes(): List<ContestMode> = listOf(
        ContestMode("MEGA", "Mega Grand League", 30, 3000000, "1st ₹1 Cr • Top 55% Win"),
        ContestMode("H2H", "Head-to-Head (1 vs 1)", 50, 2, "Winner Takes ₹90"),
        ContestMode("WTA", "Winner Takes All (3 Spots)", 40, 3, "1st Rank Takes ₹110"),
        ContestMode("PRACTICE", "Free Practice League", 0, 10000, "Bragging Rights & XP")
    )
}
