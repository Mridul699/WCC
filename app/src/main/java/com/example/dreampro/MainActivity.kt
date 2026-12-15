package com.example.dreampro

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.example.dreampro.models.FantasyScorer
import com.example.dreampro.models.MatchItem

class MainActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private var selectedStatus = "UPCOMING"
    private var allMatches = listOf<MatchItem>()
    private var myTeamCountsByMatch = mapOf<String, Int>()

    override fun onCreate(savedInstanceState: Bundle?) {
        FirestoreCacheManager.enableOfflinePersistence()
        StadiumHomeUiBinder.bindIfPresent(this)
        FirestoreCacheManager.enableOfflinePersistence()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        if (com.google.firebase.auth.FirebaseAuth.getInstance().currentUser != null) {
            WccMasterRouter.openStadiumScreen(this, "activity_wcc_stadium_home", "navHome")
        }

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        findViewById<TextView>(R.id.btnPointRules).setOnClickListener {
            val items = arrayOf(
                "KYC Verification (PAN + Aadhaar + Bank Passbook)",
                "Season Mega Leaderboard & VIP Rewards",
                "Private Friend Contests (Create / Join Code)",
                "Wallet, UPI Add Cash & Withdrawals",
                "WCC Fantasy Point Rules (6=14, 4=8, Bowled=30)"
            )
            AlertDialog.Builder(this)
                .setTitle("WCC Player Menu")
                .setItems(items) { _, idx ->
                    when (idx) {
                        0 -> startActivity(Intent(this, KycActivity::class.java))
                        1 -> startActivity(Intent(this, SeasonLeaderboardActivity::class.java))
                        2 -> startActivity(Intent(this, PrivateContestActivity::class.java))
                        3 -> startActivity(Intent(this, WalletActivity::class.java))
                        4 -> AlertDialog.Builder(this)
                            .setTitle("WCC Fantasy Point System")
                            .setMessage(FantasyScorer.getPointRulesSummary())
                            .setPositiveButton("GOT IT", null)
                            .show()
                    }
                }
                .show()
        }

        findViewById<TextView>(R.id.tvWallet).setOnClickListener {
            startActivity(Intent(this, WalletActivity::class.java))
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
        listenToMyTeamsCount()
        listenToMatches()
    }

    private fun listenToWallet() {
        val uid = auth.currentUser?.uid ?: return
        db.collection("users").document(uid).addSnapshotListener { snap, _ ->
            val wallet = snap?.getLong("wallet") ?: 100L
            findViewById<TextView>(R.id.tvWallet).text = "₹$wallet +"
        }
    }

    private fun listenToMyTeamsCount() {
        val uid = auth.currentUser?.uid ?: return
        db.collection("entries").whereEqualTo("userId", uid).addSnapshotListener { snaps, _ ->
            if (snaps == null) return@addSnapshotListener
            val counts = mutableMapOf<String, Int>()
            for (d in snaps.documents) {
                val mId = d.getString("matchId") ?: continue
                counts[mId] = (counts[mId] ?: 0) + 1
            }
            myTeamCountsByMatch = counts
            renderFilteredMatches()
        }
    }

    private fun listenToMatches() {
        db.collection("matches").addSnapshotListener { snaps, _ ->
            if (snaps == null) return@addSnapshotListener
            allMatches = snaps.documents.map { doc ->
                @Suppress("UNCHECKED_CAST")
                val xi = (doc.get("playingXI") as? List<String>) ?: emptyList()
                @Suppress("UNCHECKED_CAST")
                val pPts = (doc.get("playerMatchPoints") as? Map<String, Double>) ?: emptyMap()
                MatchItem(
                    id = doc.id,
                    series = doc.getString("series") ?: "WCC League",
                    format = doc.getString("format") ?: "T20",
                    category = doc.getString("category") ?: "MEN",
                    teamA = doc.getString("teamA") ?: "T1",
                    teamB = doc.getString("teamB") ?: "T2",
                    startTime = doc.getString("startTime") ?: "Soon",
                    entryFee = (doc.getLong("entryFee") ?: 30L).toInt(),
                    maxSpots = doc.getLong("maxSpots") ?: 3000000L,
                    joinedSpots = doc.getLong("joinedSpots") ?: 0L,
                    totalCollectedFee = doc.getLong("totalCollectedFee") ?: 0L,
                    baseFirstPrize = doc.getLong("baseFirstPrize") ?: 10000000L,
                    baseSecondPrize = doc.getLong("baseSecondPrize") ?: 4500000L,
                    baseThirdPrize = doc.getLong("baseThirdPrize") ?: 1000000L,
                    status = doc.getString("status") ?: "UPCOMING",
                    lineupAnnounced = doc.getBoolean("lineupAnnounced") ?: false,
                    playingXI = xi,
                    lastBallComment = doc.getString("lastBallComment") ?: "",
                    playerMatchPoints = pPts,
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
                text = "No $selectedStatus matches right now."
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
            val liveTicker = if (match.status == "LIVE" && match.lastBallComment.isNotEmpty()) {
                "\nLive Update: ${match.lastBallComment}"
            } else ""
            card.findViewById<TextView>(R.id.tvDynamicLivePool).text =
                "Joined: ${match.joinedSpots}/30L • Current: 1st $dyn1 | 2nd $dyn2 | 3rd $dyn3$liveTicker"

            val myCount = myTeamCountsByMatch[match.id] ?: 0
            val tvMyScore = card.findViewById<TextView>(R.id.tvMyLiveScore)
            tvMyScore.text = "My Teams: $myCount/10 • Entry ₹${match.entryFee}"
            if (myCount > 0) tvMyScore.setTextColor(ContextCompat.getColor(this, R.color.wcc_gold))

            val tvStatus = card.findViewById<TextView>(R.id.tvStatusBadge)
            val tvAction = card.findViewById<TextView>(R.id.tvCardAction)

            when (match.status) {
                "UPCOMING" -> {
                    tvStatus.text = if (match.lineupAnnounced) "• LINEUPS OUT ✓" else "• ENTRY ₹${match.entryFee}"
                    tvAction.text = "MY TEAMS & JOIN ›"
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
                    val intent = Intent(this, MyTeamsActivity::class.java)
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
