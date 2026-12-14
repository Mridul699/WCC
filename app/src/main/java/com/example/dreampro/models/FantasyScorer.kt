package com.example.dreampro.models

object FantasyScorer {
    const val PTS_SIX = 14.0
    const val PTS_FOUR = 8.0
    const val PTS_TWO = 4.0
    const val PTS_ONE = 2.0
    const val PTS_STUMP_OUT = 7.0
    const val PTS_LBW = 7.0
    const val PTS_CATCH_FIELDER = 18.0
    const val PTS_CATCH_BOWLER = 30.0
    const val PTS_DIRECT_BOWLED = 30.0
    const val PTS_HAT_TRICK_BOUNDARY = 30.0
    const val PTS_FIFTY = 20.0
    const val PTS_HUNDRED = 40.0

    data class BatsmanMatchState(
        var runs: Int = 0,
        var recentBoundaries: MutableList<Int> = mutableListOf(),
        var fiftyAwarded: Boolean = false,
        var hundredAwarded: Boolean = false,
        var totalPoints: Double = 0.0
    )

    fun scoreRuns(state: BatsmanMatchState, runScored: Int): Double {
        var delta = when (runScored) {
            6 -> {
                state.recentBoundaries.add(6)
                PTS_SIX
            }
            4 -> {
                state.recentBoundaries.add(4)
                PTS_FOUR
            }
            2 -> {
                state.recentBoundaries.clear()
                PTS_TWO
            }
            1 -> {
                state.recentBoundaries.clear()
                PTS_ONE
            }
            else -> {
                state.recentBoundaries.clear()
                0.0
            }
        }

        if (state.recentBoundaries.size >= 3) {
            val last3 = state.recentBoundaries.takeLast(3)
            if (last3 == listOf(6, 6, 6) || last3 == listOf(4, 4, 4)) {
                delta += PTS_HAT_TRICK_BOUNDARY
                state.recentBoundaries.clear()
            }
        }

        state.runs += runScored
        if (state.runs >= 50 && !state.fiftyAwarded) {
            state.fiftyAwarded = true
            delta += PTS_FIFTY
        }
        if (state.runs >= 100 && !state.hundredAwarded) {
            state.hundredAwarded = true
            delta += PTS_HUNDRED
        }
        state.totalPoints += delta
        return delta
    }

    fun getPointRulesSummary(): String {
        return """
            BATTING POINTS:
            • Six (6 Runs): +14 pts
            • Four (4 Runs): +8 pts
            • Double (2 Runs): +4 pts
            • Single (1 Run): +2 pts
            • 6-6-6 or 4-4-4 Streak Bonus: +30 pts
            • 50 Runs Milestone: +20 pts
            • 100 Runs Milestone: +40 pts

            BOWLING & FIELDING POINTS:
            • Direct Bowled (Bowler): +30 pts
            • Catch Out — Bowler: +30 pts
            • Catch Out — Fielder: +18 pts
            • LBW Wicket (Bowler): +7 pts
            • Stump Out: +7 pts

            MULTIPLIERS:
            • Captain (C): 2x Points | Vice-Captain (VC): 1.5x Points
        """.trimIndent()
    }
}
