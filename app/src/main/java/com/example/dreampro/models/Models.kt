package com.example.dreampro.models

import java.io.Serializable
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToLong

data class MatchItem(
    val id: String = "",
    val series: String = "",
    val format: String = "T20",
    val category: String = "MEN",
    val teamA: String = "",
    val teamB: String = "",
    val startTime: String = "",
    val entryFee: Int = 30,
    val maxSpots: Long = 3000000L,
    val joinedSpots: Long = 0L,
    val totalCollectedFee: Long = 0L,
    val baseFirstPrize: Long = 10000000L,
    val baseSecondPrize: Long = 4500000L,
    val baseThirdPrize: Long = 1000000L,
    val status: String = "UPCOMING",
    val lineupAnnounced: Boolean = false,
    val playingXI: List<String> = emptyList(),
    val lastBallComment: String = "Match scheduled • Waiting for Toss & Playing XI",
    val playerMatchPoints: Map<String, Double> = emptyMap(),
    val prizesDistributed: Boolean = false
) : Serializable {

    fun getScaleRatio(): Double {
        if (maxSpots <= 0L) return 1.0
        val active = max(1L, joinedSpots)
        return (active.toDouble() / maxSpots.toDouble()).coerceIn(0.0001, 1.0)
    }

    fun getDynamicFirstPrize(): Long = max(100L, (baseFirstPrize * getScaleRatio()).roundToLong())
    fun getDynamicSecondPrize(): Long = max(50L, (baseSecondPrize * getScaleRatio()).roundToLong())
    fun getDynamicThirdPrize(): Long = max(25L, (baseThirdPrize * getScaleRatio()).roundToLong())

    companion object {
        fun formatIndianCurrency(amount: Long): String {
            return when {
                amount >= 10000000L -> String.format(Locale.US, "₹%.2f Cr", amount / 10000000.0)
                amount >= 100000L -> String.format(Locale.US, "₹%.2f Lakh", amount / 100000.0)
                amount >= 1000L -> String.format(Locale.US, "₹%,d", amount)
                else -> "₹$amount"
            }
        }
    }
}

data class PlayerItem(
    val id: String = "",
    val name: String = "",
    val team: String = "",
    val role: String = "",
    val basePoints: Double = 0.0,
    val credits: Double = 8.5,
    val selectedBy: String = "65%",
    var isSelected: Boolean = false,
    var isCaptain: Boolean = false,
    var isViceCaptain: Boolean = false,
    var isPlayingXI: Boolean = false
) : Serializable

data class UserTeamEntry(
    val id: String = "",
    val userId: String = "",
    val matchId: String = "",
    val matchTitle: String = "",
    val userEmail: String = "",
    val teamName: String = "",
    val teamNumber: Int = 1,
    val captain: String = "",
    val viceCaptain: String = "",
    val playerIds: List<String> = emptyList(),
    val playerNames: List<String> = emptyList(),
    val backupPlayers: List<String> = emptyList(),
    val contestCode: String = "MEGA30",
    val totalPoints: Double = 0.0
) : Serializable
