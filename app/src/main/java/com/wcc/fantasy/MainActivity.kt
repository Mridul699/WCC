package com.wcc.fantasy

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.wcc.fantasy.models.MatchItem
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private var selectedStatus = "UPCOMING"
    private var allMatches = listOf<MatchItem>()
    private var myLivePointsByMatch = mapOf<String, Double>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        findViewById<TextView>(R.id.btnOpenAdmin).setOnClickListener {
            startActivity(Intent(this, AdminActivity::class.java))
        }

        findViewById<TextView>(R.id.btnLogout).setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        val tabs = mapOf(
            "UPCOMING" to findViewById<TextView>(R.id.tabUpcoming),
            "LIVE" to findViewById<TextView>(R.id.tabLive),
            "COMPLETED" to findViewById<TextView>(R.id.tabCompleted)
        )

        for ((status, tv) in tabs) {
            tv.setOnClickListener {
                selectedStatus = status
                for ((s, view) in tabs) {
                    view.setTextColor(
                        ContextCompat.getColor(
                            this,
                            if (s == selectedStatus) R.color.wcc_red else R.color.wcc_text_secondary
                        )
                    )
                }
                renderFilteredMatches()
            }
        }

        listenToWallet()
        listenToMyEntries()
        listenToMatches()
    }

    private fun listenToWallet() {
        val uid = auth.currentUser?.uid ?: return
        db.collection("users").document(uid).addSnapshotListener { snap, _ ->
            val wallet = snap?.getLong("wallet") ?: 100L
            findViewById<TextView>(R.id.tvWallet).text = "₹$wallet"
        }
    }

    private fun listenToMyEntries() {
        val uid = auth.currentUser?.uid ?: return
        db.collection("entries").whereEqualTo("userId", uid).addSnapshotListener { snaps, _ ->
            if (snaps == null) return@addSnapshotListener
            val map = mutableMapOf<String, Double>()
            for (d in snaps.documents) {
                val mId = d.getString("matchId") ?: continue
                val pts = d.getDouble("totalPoints") ?: 0.0
                val prev = map[mId] ?: 0.0
                if (pts > prev) map[mId] = pts
            }
            myLivePointsByMatch = map
            renderFilteredMatches()
        }
    }

    private fun listenToMatches() {
        db.collection("matches").addSnapshotListener { snaps, _ ->
            if (snaps == null) return@addSnapshotListener
            allMatches = snaps.documents.map { doc ->
                MatchItem(
                    id = doc.id,
                    series = doc.getString("series") ?: "WCC League",
                    teamA = doc.getString("teamA") ?: "T1",
                    teamB = doc.getString("teamB") ?: "T2",
                    startTime = doc.getString("startTime") ?: "Soon",
                    entryFee = (doc.getLong("entryFee") ?: 30L).toInt(),
                    maxSpots = doc.getLong("maxSpots") ?: 3000000L,
                    joinedSpots = doc.getLong("joinedSpots") ?: 0L,
                    baseFirstPrize = doc.getLong("baseFirstPrize") ?: 10000000L,
                    baseSecondPrize = doc.getLong("baseSecondPrize") ?: 4500000L,
                    baseThirdPrize = doc.getLong("baseThirdPrize") ?: 1000000L,
                    status = doc.getString("status") ?: "UPCOMING",
                    prizesDistributed = doc.getBoolean("prizesDistributed") ?: false
                )
            }
            renderFilteredMatches()
        }
    }

    private fun renderFilteredMatches() {
        val container = findViewById<LinearLayout>(R.id.matchListContainer)
        container.removeAllViews()
        val filtered = allMatches.filter { it.status == selectedStatus }

        if (filtered.isEmpty()) {
            val empty = TextView(this).apply {
                text = "No $selectedStatus matches right now.\nAdmin can publish or start matches from ADMIN panel."
                setTextColor(ContextCompat.getColor(context, R.color.wcc_text_secondary))
                textSize = 14f
                setPadding(16, 48, 16, 16)
            }
            container.addView(empty)
            return
        }

        val inflater = LayoutInflater.from(this)
        for (match in filtered) {
            val card = inflater.inflate(R.layout.item_match_card, container, false)
            card.findViewById<TextView>(R.id.tvSeries).text = match.series
            card.findViewById<TextView>(R.id.tvTeamA).text = match.teamA
            card.findViewById<TextView>(R.id.tvTeamB).text = match.teamB
            card.findViewById<TextView>(R.id.tvTimeBadge).text =
                if (match.status == "LIVE") "• LIVE NOW" else match.startTime

            val full1 = MatchItem.formatIndianCurrency(match.baseFirstPrize)
            val full2 = MatchItem.formatIndianCurrency(match.baseSecondPrize)
            val full3 = MatchItem.formatIndianCurrency(match.baseThirdPrize)
            card.findViewById<TextView>(R.id.tvPrizeBreakdown).text =
                "Full Pool (30L): 1st $full1 • 2nd $full2 • 3rd $full3"

            val dyn1 = MatchItem.formatIndianCurrency(match.getDynamicFirstPrize())
            val dyn2 = MatchItem.formatIndianCurrency(match.getDynamicSecondPrize())
            val dyn3 = MatchItem.formatIndianCurrency(match.getDynamicThirdPrize())
            card.findViewById<TextView>(R.id.tvDynamicLivePool).text =
                "Joined: ${match.joinedSpots} / 30,00,000 • Current: 1st $dyn1 | 2nd $dyn2 | 3rd $dyn3"

            val tvMyScore = card.findViewById<TextView>(R.id.tvMyLiveScore)
            val myPts = myLivePointsByMatch[match.id]
            if (myPts != null) {
                tvMyScore.text = String.format(Locale.US, "Your Live Team Points: %.1f PTS", myPts)
                tvMyScore.setTextColor(ContextCompat.getColor(this, R.color.wcc_gold))
            } else {
                tvMyScore.text = "Entry ₹${match.entryFee} • Highest Points Wins"
            }

            val tvStatus = card.findViewById<TextView>(R.id.tvStatusBadge)
            val tvAction = card.findViewById<TextView>(R.id.tvCardAction)

            when (match.status) {
                "UPCOMING" -> {
                    tvStatus.text = "• ENTRY ₹${match.entryFee}"
                    tvAction.text = if (myPts != null) "ADD TEAM / RANK ›" else "JOIN ₹${match.entryFee} ›"
                }
                "LIVE" -> {
                    tvStatus.text = "• LIVE POINTS"
                    tvAction.text = "LIVE LEADERBOARD ›"
                }
                else -> {
                    tvStatus.text = "COMPLETED"
                    tvAction.text = "FINAL WINNERS ›"
                }
            }

            card.setOnClickListener {
                if (match.status == "UPCOMING") {
                    val intent = Intent(this, CreateTeamActivity::class.java)
                    intent.putExtra("match", match)
                    startActivity(intent)
                } else {
                    val intent = Intent(this, LeaderboardActivity::class.java)
                    intent.putExtra("match", match)
                    startActivity(intent)
                }
            }
            container.addView(card)
        }
    }
}
