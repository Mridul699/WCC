package com.example.dreampro

import android.content.Intent
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.example.dreampro.models.MatchItem
import com.example.dreampro.models.UserTeamEntry
import java.util.Locale

class LeaderboardActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_leaderboard)

        val initialMatch = intent.getSerializableExtra("match") as MatchItem
        val db = FirebaseFirestore.getInstance()
        val myUid = FirebaseAuth.getInstance().currentUser?.uid ?: ""

        var currentMatch = initialMatch

        db.collection("matches").document(initialMatch.id).addSnapshotListener { doc, _ ->
            if (doc != null && doc.exists()) {
                @Suppress("UNCHECKED_CAST")
                val pPts = (doc.get("playerMatchPoints") as? Map<String, Double>) ?: emptyMap()
                currentMatch = initialMatch.copy(
                    joinedSpots = doc.getLong("joinedSpots") ?: initialMatch.joinedSpots,
                    status = doc.getString("status") ?: initialMatch.status,
                    lastBallComment = doc.getString("lastBallComment") ?: initialMatch.lastBallComment,
                    playerMatchPoints = pPts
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
                    @Suppress("UNCHECKED_CAST")
                    UserTeamEntry(
                        id = d.id,
                        userId = d.getString("userId") ?: "",
                        teamName = d.getString("teamName") ?: "WCC TEAM",
                        captain = d.getString("captain") ?: "",
                        viceCaptain = d.getString("viceCaptain") ?: "",
                        playerNames = (d.get("playerNames") as? List<String>) ?: emptyList(),
                        totalPoints = d.getDouble("totalPoints") ?: 0.0
                    )
                }.sortedByDescending { it.totalPoints }

                val myBestRank = entries.indexOfFirst { it.userId == myUid }
                if (myBestRank >= 0) {
                    val best = entries[myBestRank]
                    findViewById<TextView>(R.id.tvMyTeamLiveBanner).text =
                        String.format(Locale.US, "Your Best Rank: #${myBestRank + 1} (%s) • %.1f PTS (Tap any team for Pitch View)", best.teamName, best.totalPoints)
                }

                entries.forEachIndexed { idx, item ->
                    val rank = idx + 1
                    val isMine = item.userId == myUid

                    val prizeTag = when (rank) {
                        1 -> "🏆 1st Prize: ${MatchItem.formatIndianCurrency(currentMatch.getDynamicFirstPrize())}"
                        2 -> "🥈 2nd Prize: ${MatchItem.formatIndianCurrency(currentMatch.getDynamicSecondPrize())}"
                        3 -> "🥉 3rd Prize: ${MatchItem.formatIndianCurrency(currentMatch.getDynamicThirdPrize())}"
                        else -> "Tap to view Pitch Ground & Player Points ›"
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
                        setOnClickListener {
                            val i = Intent(context, PitchPreviewActivity::class.java)
                            i.putExtra("match", currentMatch)
                            i.putExtra("entry", item)
                            i.putExtra("canEdit", false)
                            startActivity(i)
                        }
                    }
                    container.addView(card)
                }
            }
    }
}
