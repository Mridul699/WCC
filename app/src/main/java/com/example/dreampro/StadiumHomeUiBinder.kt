package com.example.dreampro

import android.app.Activity
import android.content.Intent
import android.widget.TextView
import android.widget.Toast

object StadiumHomeUiBinder {
    fun bindIfPresent(activity: Activity) {
        val countdownTv = activity.findViewById<TextView?>(
            activity.resources.getIdentifier("tvMatchCountdown", "id", activity.packageName)
        )
        if (countdownTv != null) {
            val targetTime = System.currentTimeMillis() + (1L * 3600_000L) + (24L * 60_000L) + (10L * 1000L)
            MatchCountdownHelper.bindTimer(countdownTv, targetTime)
        }

        val secondaryTv = activity.findViewById<TextView?>(
            activity.resources.getIdentifier("tvSecondaryCountdown", "id", activity.packageName)
        )
        if (secondaryTv != null) {
            val targetTime2 = System.currentTimeMillis() + (3L * 3600_000L) + (45L * 60_000L)
            MatchCountdownHelper.bindTimer(secondaryTv, targetTime2)
        }

        fun openOptionalActivity(className: String, fallbackMessage: String) {
            try {
                val clazz = Class.forName("com.example.dreampro.$className")
                activity.startActivity(Intent(activity, clazz))
            } catch (_: Exception) {
                Toast.makeText(activity, fallbackMessage, Toast.LENGTH_SHORT).show()
            }
        }

        activity.findViewById<TextView?>(
            activity.resources.getIdentifier("navAddCash", "id", activity.packageName)
        )?.setOnClickListener {
            openOptionalActivity("WalletActivity", "Opening Wallet & UPI QR Deposit")
        }

        activity.findViewById<TextView?>(
            activity.resources.getIdentifier("navLeaderboard", "id", activity.packageName)
        )?.setOnClickListener {
            openOptionalActivity("LeaderboardActivity", "Opening Live Leaderboard")
        }

        activity.findViewById<TextView?>(
            activity.resources.getIdentifier("btnMyTeamsJoin", "id", activity.packageName)
        )?.setOnClickListener {
            openOptionalActivity("CreateTeamActivity", "Opening Team Builder")
        }
    }
}
