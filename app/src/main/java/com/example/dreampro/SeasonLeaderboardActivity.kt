package com.example.dreampro

import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale

class SeasonLeaderboardActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_leaderboard)

        findViewById<TextView>(R.id.tvLeaderboardTitle).text = "WCC SEASON MEGA LEADERBOARD"
        findViewById<TextView>(R.id.tvLivePrizeSummary).text =
            "Top Season Scorers • VIP Club Free Entries & Grand Trophy"
        findViewById<TextView>(R.id.tvMyTeamLiveBanner).text =
            "Combined Fantasy Points Across All Matches"

        val db = FirebaseFirestore.getInstance()
        db.collection("entries").addSnapshotListener { snaps, _ ->
            val container = findViewById<LinearLayout>(R.id.leaderboardContainer)
            container.removeAllViews()
            if (snaps == null || snaps.isEmpty) return@addSnapshotListener

            val totalsByUser = mutableMapOf<String, Double>()
            val namesByUser = mutableMapOf<String, String>()

            for (d in snaps.documents) {
                val uid = d.getString("userId") ?: continue
                val pts = d.getDouble("totalPoints") ?: 0.0
                val email = d.getString("userEmail") ?: "PLAYER"
                totalsByUser[uid] = (totalsByUser[uid] ?: 0.0) + pts
                namesByUser[uid] = email.substringBefore("@").uppercase()
            }

            val ranked = totalsByUser.entries.sortedByDescending { it.value }
            ranked.forEachIndexed { idx, entry ->
                val rank = idx + 1
                val vipTier = when {
                    entry.value >= 1500 -> "VIP DIAMOND"
                    entry.value >= 700 -> "VIP GOLD"
                    else -> "VIP SILVER"
                }
                val card = TextView(this).apply {
                    text = String.format(Locale.US, "#%d  %s  [%s]\nSeason Total: %.1f PTS", rank, namesByUser[entry.key], vipTier, entry.value)
                    setBackgroundResource(R.drawable.bg_card)
                    setTextColor(ContextCompat.getColor(context, if (rank == 1) R.color.wcc_gold else R.color.wcc_text_primary))
                    textSize = 14f
                    setPadding(32, 24, 32, 24)
                    val lp = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    lp.bottomMargin = 16
                    layoutParams = lp
                }
                container.addView(card)
            }
        }
    }
}
