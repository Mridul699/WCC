package com.example.dreampro

import android.content.Context
import android.content.Intent

object OnboardingHelper {
    private const val PREFS = "wcc_onboarding_prefs"

    fun isFirstLaunch(context: Context): Boolean {
        val sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val first = sp.getBoolean("is_first_launch", true)
        if (first) sp.edit().putBoolean("is_first_launch", false).apply()
        return first
    }

    fun shareInviteCode(context: Context, inviteCode: String) {
        val shareText = "Join my WCC Fantasy Cricket League! Use Invite Code: $inviteCode & get ₹100 Welcome Bonus!"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "WCC Fantasy Cricket Invite")
            putExtra(Intent.EXTRA_TEXT, shareText)
        }
        context.startActivity(Intent.createChooser(intent, "Share WCC Invite via"))
    }
}
