package com.example.dreampro

data class LeaderboardRankEntry(
    val teamId: String,
    val userName: String,
    val teamLabel: String,
    val points: Double,
    val currentRank: Int,
    val previousRank: Int,
    val estimatedPrize: Int
) {
    fun getRankDeltaBadge(): String {
        val diff = previousRank - currentRank
        return when {
            previousRank <= 0 -> "•"
            diff > 0 -> "▲ +$diff"
            diff < 0 -> "▼ ${kotlin.math.abs(diff)}"
            else -> "—"
        }
    }
}

object DynamicLeaderboardEngine {
    fun rankAndScore(entries: List<LeaderboardRankEntry>, totalPool: Int): List<LeaderboardRankEntry> {
        val sorted = entries.sortedByDescending { it.points }
        return sorted.mapIndexed { index, item ->
            val rank = index + 1
            val prize = when (rank) {
                1 -> (totalPool * 0.50).toInt()
                2 -> (totalPool * 0.30).toInt()
                3 -> (totalPool * 0.20).toInt()
                else -> 0
            }
            item.copy(currentRank = rank, estimatedPrize = prize)
        }
    }
}
