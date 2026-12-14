package com.wcc.fantasy.models

import java.io.Serializable
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToLong

data class MatchItem(
    val id: String = "",
    val series: String = "",
    val teamA: String = "",
    val teamB: String = "",
    val startTime: String = "",
    val entryFee: Int = 30,
    val maxSpots: Long = 3000000L,
    val joinedSpots: Long = 0L,
    val baseFirstPrize: Long = 10000000L,   // ₹1 Crore
    val baseSecondPrize: Long = 4500000L,   // ₹45 Lakh
    val baseThirdPrize: Long = 1000000L,    // ₹10 Lakh
    val status: String = "UPCOMING",        // UPCOMING, LIVE, COMPLETED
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
    val role: String = "", // WK, BAT, AR, BOW
    val basePoints: Double = 0.0,
    val credits: Double = 8.5,
    val selectedBy: String = "65%",
    var isSelected: Boolean = false,
    var isCaptain: Boolean = false,
    var isViceCaptain: Boolean = false
) : Serializable

data class UserTeamEntry(
    val id: String = "",
    val userId: String = "",
    val matchId: String = "",
    val matchTitle: String = "",
    val userEmail: String = "",
    val teamName: String = "",
    val captain: String = "",
    val viceCaptain: String = "",
    val playerNames: List<String> = emptyList(),
    val totalPoints: Double = 0.0
) : Serializable
