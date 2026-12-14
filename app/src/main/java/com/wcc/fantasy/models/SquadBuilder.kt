package com.wcc.fantasy.models

object SquadBuilder {
    fun buildSquadForMatch(match: MatchItem): List<PlayerItem> {
        val a = match.teamA
        val b = match.teamB
        return listOf(
            PlayerItem("p1", "$a Keeper 1", a, "WK", 42.0, 9.0, "82%"),
            PlayerItem("p2", "$a Keeper 2", a, "WK", 28.0, 8.0, "45%"),
            PlayerItem("p3", "$b Keeper 1", b, "WK", 38.0, 8.5, "74%"),
            PlayerItem("p4", "$a Star Opener", a, "BAT", 68.0, 10.0, "92%"),
            PlayerItem("p5", "$a Top Order", a, "BAT", 54.0, 9.5, "84%"),
            PlayerItem("p6", "$a Middle Bat", a, "BAT", 36.0, 8.5, "61%"),
            PlayerItem("p7", "$b Star Opener", b, "BAT", 64.0, 9.5, "89%"),
            PlayerItem("p8", "$b Top Order", b, "BAT", 48.0, 9.0, "76%"),
            PlayerItem("p9", "$b Finisher", b, "BAT", 32.0, 8.0, "49%"),
            PlayerItem("p10", "$a Pace All-Rounder", a, "AR", 62.0, 9.5, "88%"),
            PlayerItem("p11", "$a Spin All-Rounder", a, "AR", 46.0, 8.5, "71%"),
            PlayerItem("p12", "$b Power All-Rounder", b, "AR", 58.0, 9.0, "81%"),
            PlayerItem("p13", "$b Utility All-Rounder", b, "AR", 34.0, 8.0, "53%"),
            PlayerItem("p14", "$a Lead Pacer", a, "BOW", 66.0, 9.5, "91%"),
            PlayerItem("p15", "$a Strike Spinner", a, "BOW", 44.0, 8.5, "67%"),
            PlayerItem("p16", "$a Death Bowler", a, "BOW", 38.0, 8.0, "58%"),
            PlayerItem("p17", "$b Lead Pacer", b, "BOW", 60.0, 9.0, "85%"),
            PlayerItem("p18", "$b Strike Spinner", b, "BOW", 42.0, 8.5, "63%"),
            PlayerItem("p19", "$b Swing Bowler", b, "BOW", 35.0, 8.0, "51%")
        )
    }
}
