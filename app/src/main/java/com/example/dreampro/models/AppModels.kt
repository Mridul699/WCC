package com.example.dreampro.models
data class MatchItem(val matchId: String = "", val seriesName: String = "", val teamA: String = "", val teamB: String = "", val status: String = "UPCOMING", val prizePool: String = "₹10 Lakhs")
data class Player(val id: String = "", val name: String = "", val team: String = "", val role: String = "", val credits: Double = 8.5)
data class PlayerPrediction(val playerId: String = "", val playerName: String = "", val predictedRuns: Int = 0, val predictedFours: Int = 0, val predictedSixes: Int = 0)
data class UserMatchEntry(val entryId: String = "", val userId: String = "", val userName: String = "", val matchId: String = "", val selectedPlayerIds: List<String> = emptyList(), val captainId: String = "", val viceCaptainId: String = "", val predictedWinnerTeam: String = "", val playerStatsPredictions: List<PlayerPrediction> = emptyList(), val totalPointsEarned: Double = 0.0)
