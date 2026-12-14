package com.wcc.fantasy

import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.wcc.fantasy.models.MatchItem
import com.wcc.fantasy.models.UserTeamEntry
import java.util.Locale

class LeaderboardActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_leaderboard)

        val initialMatch = intent.getSerializableExtra("match") as MatchItem
        val db = FirebaseFirestore.getInstance()
        val myUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""

        var currentMatch = initialMatch

        // Listen to live match updates (joinedSpots, status, dynamic prizes)
        db.collection("matches").document(initialMatch.id).addSnapshotListener { doc, _ ->
            if (doc != null && doc.exists()) {
                currentMatch = initialMatch.copy(
                    joinedSpots = doc.getLong("joinedSpots") ?: initialMatch.joinedSpots,
                    status = doc.getString("status") ?: initialMatch.status
                )
            }
            findViewById<TextView>(R.id.tvLeaderboardTitle).text =
                "${currentMatch.teamA} vs ${currentMatch.teamB} • ${currentMatch.status}"

            val p1 = MatchItem.formatIndianCurrency(currentMatch.getDynamicFirstPrize())
            val p2 = MatchItem.formatIndianCurrency(currentMatch.getDynamicSecondPrize())
            val p3 = MatchItem.formatIndianCurrency(currentMatch.getDynamicThirdPrize())
            findViewById<TextView>(R.id.tvLivePrizeSummary).text =
                "Joined: ${currentMatch.joinedSpots}/30L • 1st: $p1 | 2nd: $p2 | 3rd: $p3"
        }

        // Listen to live fantasy points and rank highest points at #1
        db.collection("entries").whereEqualTo("matchId", initialMatch.id)
            .addSnapshotListener { snaps, _ ->
                val container = findViewById<LinearLayout>(R.id.leaderboardContainer)
                container.removeAllViews()
                if (snaps == null || snaps.isEmpty) {
                    val empty = TextView(this).apply {
                        text = "No teams joined yet."
                        setTextColor(ContextCompat.getColor(context, R.color.wcc_text_secondary))
                        textSize = 15f
                        setPadding(16, 36, 16, 16)
                    }
                    container.addView(empty)
                    return@addSnapshotListener
                }

                val entries = snaps.documents.map { d ->
                    UserTeamEntry(
                        id = d.id,
                        userId = d.getString("userId") ?: "",
                        teamName = d.getString("teamName") ?: "WCC TEAM",
                        captain = d.getString("captain") ?: "",
                        viceCaptain = d.getString("viceCaptain") ?: "",
                        totalPoints = d.getDouble("totalPoints") ?: 0.0
                    )
                }.sortedByDescending { it.totalPoints }

                entries.forEachIndexed { idx, item ->
                    val rank = idx + 1
                    val isMine = item.userId == myUid
                    if (isMine) {
                        findViewById<TextView>(R.id.tvMyTeamLiveBanner).text =
                            String.format(Locale.US, "Your Live Rank: #$rank  •  Your Points: %.1f PTS", item.totalPoints)
                    }

                    val prizeTag = when (rank) {
                        1 -> "🏆 1st Prize: ${MatchItem.formatIndianCurrency(currentMatch.getDynamicFirstPrize())}"
                        2 -> "🥈 2nd Prize: ${MatchItem.formatIndianCurrency(currentMatch.getDynamicSecondPrize())}"
                        3 -> "🥉 3rd Prize: ${MatchItem.formatIndianCurrency(currentMatch.getDynamicThirdPrize())}"
                        else -> "In Contest"
                    }

                    val card = TextView(this).apply {
                        val pts = String.format(Locale.US, "%.1f", item.totalPoints)
                        val youLabel = if (isMine) " (YOU)" else ""
                        text = "#$rank  ${item.teamName}$youLabel   •   $pts PTS\n$prizeTag\nC: ${item.captain} (2x)  |  VC: ${item.viceCaptain} (1.5x)"
                        setBackgroundResource(R.drawable.bg_card)
                        setTextColor(
                            ContextCompat.getColor(
                                context,
                                when {
                                    rank == 1 -> R.color.wcc_gold
                                    isMine -> R.color.wcc_green
                                    else -> R.color.wcc_text_primary
                                }
                            )
                        )
                        textSize = 14f
                        setPadding(34, 28, 34, 28)
                        val lp = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                        lp.bottomMargin = 18
                        layoutParams = lp
                    }
                    container.addView(card)
                }
            }
    }
}
