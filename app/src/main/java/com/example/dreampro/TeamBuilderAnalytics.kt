package com.example.dreampro

object TeamBuilderAnalytics {
    fun getSelectionPercent(playerName: String): String {
        val hash = kotlin.math.abs(playerName.hashCode()) % 68
        val pct = 22.0 + hash + ((kotlin.math.abs(playerName.length * 7) % 10) / 10.0)
        return String.format("Sel by %.1f%%", pct)
    }

    fun getRecentFormSummary(playerName: String): String {
        val seed = kotlin.math.abs(playerName.hashCode())
        val m1 = 18 + (seed % 75)
        val m2 = 12 + ((seed / 3) % 82)
        val m3 = 24 + ((seed / 7) % 68)
        return "Form: $m1, $m2, $m3 pts"
    }

    fun validateRoleBalance(wk: Int, bat: Int, ar: Int, bow: Int): String {
        val total = wk + bat + ar + bow
        if (total < 11) return "Select ${11 - total} more players"
        if (wk !in 1..4) return "Pick 1 to 4 Wicket-Keepers"
        if (bat !in 3..6) return "Pick 3 to 6 Batters"
        if (ar !in 1..4) return "Pick 1 to 4 All-Rounders"
        if (bow !in 3..6) return "Pick 3 to 6 Bowlers"
        return "TEAM BALANCED ✓"
    }
}
