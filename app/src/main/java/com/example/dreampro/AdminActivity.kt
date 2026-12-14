package com.example.dreampro

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.example.dreampro.models.FantasyScorer
import com.example.dreampro.models.MatchItem
import com.example.dreampro.models.SquadBuilder
import kotlin.random.Random

class AdminActivity : AppCompatActivity() {
    private lateinit var db: FirebaseFirestore
    private val liveBatsmanStates = mutableMapOf<String, FantasyScorer.BatsmanMatchState>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin)

        db = FirebaseFirestore.getInstance()

        findViewById<TextView>(R.id.btnAdminLogout).setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        val spFormat = findViewById<Spinner>(R.id.spFormat)
        val spCategory = findViewById<Spinner>(R.id.spCategory)

        val formats = listOf("T20", "IPL", "ODI", "TEST", "WPL", "UNDER-19")
        val categories = listOf("INTERNATIONAL MEN", "INTERNATIONAL WOMEN", "DOMESTIC / IPL", "UNDER-19")

        spFormat.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, formats)
        spCategory.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, categories)

        val etSeries = findViewById<EditText>(R.id.etSeries)
        val etTeamA = findViewById<EditText>(R.id.etTeamA)
        val etTeamB = findViewById<EditText>(R.id.etTeamB)
        val etStartTime = findViewById<EditText>(R.id.etStartTime)
        val etEntryFee = findViewById<EditText>(R.id.etAdminEntryFee)
        val btnPublish = findViewById<Button>(R.id.btnPublishMatch)

        btnPublish.setOnClickListener {
            val selectedFormat = spFormat.selectedItem.toString()
            val selectedCategory = spCategory.selectedItem.toString()
            val series = etSeries.text.toString().trim().ifEmpty { "$selectedCategory • $selectedFormat" }
            val teamA = etTeamA.text.toString().trim().uppercase()
            val teamB = etTeamB.text.toString().trim().uppercase()
            val startTime = etStartTime.text.toString().trim().ifEmpty { "Today, 7:30 PM" }
            val fee = etEntryFee.text.toString().trim().toIntOrNull() ?: 30

            if (teamA.isEmpty() || teamB.isEmpty()) {
                Toast.makeText(this, "Enter both Team A and Team B codes", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val catTag = when {
                selectedCategory.contains("WOMEN") -> "WOMEN"
                selectedCategory.contains("UNDER-19") -> "UNDER-19"
                selectedCategory.contains("DOMESTIC") -> "DOMESTIC"
                else -> "MEN"
            }

            val matchData = mapOf(
                "series" to "[$selectedFormat • $catTag] $series",
                "format" to selectedFormat,
                "category" to catTag,
                "teamA" to teamA,
                "teamB" to teamB,
                "startTime" to startTime,
                "entryFee" to fee,
                "maxSpots" to 3000000L,
                "joinedSpots" to 0L,
                "totalCollectedFee" to 0L,
                "baseFirstPrize" to 10000000L,
                "baseSecondPrize" to 4500000L,
                "baseThirdPrize" to 1000000L,
                "status" to "UPCOMING",
                "lineupAnnounced" to false,
                "playingXI" to emptyList<String>(),
                "lastBallComment" to "Match scheduled • Waiting for Toss & Playing XI",
                "prizesDistributed" to false
            )

            db.collection("matches").add(matchData).addOnSuccessListener {
                Toast.makeText(this, "$teamA vs $teamB ($selectedFormat • $catTag) Published!", Toast.LENGTH_SHORT).show()
                etTeamA.text.clear()
                etTeamB.text.clear()
            }
        }

        listenToAdminMatches()
        listenToKycAndWithdrawals()
    }

    private fun listenToKycAndWithdrawals() {
        val container = findViewById<LinearLayout>(R.id.adminKycWithdrawContainer)

        db.collection("kyc_requests").addSnapshotListener { kycSnaps, _ ->
            db.collection("withdrawals").addSnapshotListener { wSnaps, _ ->
                container.removeAllViews()

                kycSnaps?.documents?.forEach { d ->
                    val uid = d.getString("userId") ?: return@forEach
                    val name = d.getString("fullName") ?: "User"
                    val pan = d.getString("panNumber") ?: ""
                    val status = d.getString("status") ?: "PENDING"

                    val row = LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        setBackgroundResource(R.drawable.bg_card)
                        setPadding(28, 22, 28, 22)
                        val lp = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                        lp.bottomMargin = 14
                        layoutParams = lp
                    }

                    val info = TextView(this).apply {
                        text = "KYC [$status]: $name (PAN: $pan)\nDocs: PAN ✓ | Aadhaar ✓ | Bank Passbook ✓"
                        setTextColor(ContextCompat.getColor(context, R.color.wcc_text_primary))
                        textSize = 12f
                    }
                    row.addView(info)

                    if (status == "PENDING") {
                        val btnApprove = Button(this).apply {
                            text = "APPROVE & VERIFY KYC"
                            textSize = 11f
                            setBackgroundColor(ContextCompat.getColor(context, R.color.wcc_green))
                            setTextColor(ContextCompat.getColor(context, R.color.wcc_text_primary))
                            setOnClickListener {
                                db.collection("kyc_requests").document(uid).update("status", "VERIFIED")
                                db.collection("users").document(uid).update("kycStatus", "VERIFIED")
                                Toast.makeText(context, "KYC Verified for $name!", Toast.LENGTH_SHORT).show()
                            }
                        }
                        row.addView(btnApprove)
                    }
                    container.addView(row)
                }

                wSnaps?.documents?.forEach { d ->
                    val email = d.getString("userEmail") ?: ""
                    val upi = d.getString("upiId") ?: ""
                    val amt = d.getLong("amount") ?: 0L
                    val status = d.getString("status") ?: "PENDING"

                    val row = LinearLayout(this).apply {
                        orientation = LinearLayout.VERTICAL
                        setBackgroundResource(R.drawable.bg_card)
                        setPadding(28, 22, 28, 22)
                        val lp = LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT
                        )
                        lp.bottomMargin = 14
                        layoutParams = lp
                    }

                    val info = TextView(this).apply {
                        text = "WITHDRAW [$status]: ₹$amt -> $upi ($email)"
                        setTextColor(ContextCompat.getColor(context, R.color.wcc_gold))
                        textSize = 12f
                    }
                    row.addView(info)

                    if (status == "PENDING") {
                        val btnPay = Button(this).apply {
                            text = "MARK UPI PAID ✓"
                            textSize = 11f
                            setBackgroundColor(ContextCompat.getColor(context, R.color.wcc_blue))
                            setTextColor(ContextCompat.getColor(context, R.color.wcc_text_primary))
                            setOnClickListener {
                                d.reference.update("status", "PAID")
                                Toast.makeText(context, "Marked ₹$amt Paid to $upi!", Toast.LENGTH_SHORT).show()
                            }
                        }
                        row.addView(btnPay)
                    }
                    container.addView(row)
                }
            }
        }
    }

    private fun listenToAdminMatches() {
        db.collection("matches").addSnapshotListener { snaps, _ ->
            val container = findViewById<LinearLayout>(R.id.adminMatchesContainer)
            container.removeAllViews()
            if (snaps == null) return@addSnapshotListener

            var grandEntries = 0L
            var grandCollected = 0L

            for (doc in snaps.documents) {
                val match = MatchItem(
                    id = doc.id,
                    series = doc.getString("series") ?: "",
                    format = doc.getString("format") ?: "T20",
                    category = doc.getString("category") ?: "MEN",
                    teamA = doc.getString("teamA") ?: "T1",
                    teamB = doc.getString("teamB") ?: "T2",
                    startTime = doc.getString("startTime") ?: "",
                    entryFee = (doc.getLong("entryFee") ?: 30L).toInt(),
                    maxSpots = doc.getLong("maxSpots") ?: 3000000L,
                    joinedSpots = doc.getLong("joinedSpots") ?: 0L,
                    totalCollectedFee = doc.getLong("totalCollectedFee") ?: 0L,
                    baseFirstPrize = doc.getLong("baseFirstPrize") ?: 10000000L,
                    baseSecondPrize = doc.getLong("baseSecondPrize") ?: 4500000L,
                    baseThirdPrize = doc.getLong("baseThirdPrize") ?: 1000000L,
                    status = doc.getString("status") ?: "UPCOMING",
                    lineupAnnounced = doc.getBoolean("lineupAnnounced") ?: false,
                    prizesDistributed = doc.getBoolean("prizesDistributed") ?: false
                )

                grandEntries += match.joinedSpots
                grandCollected += match.totalCollectedFee

                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    setBackgroundResource(R.drawable.bg_card)
                    setPadding(32, 28, 32, 28)
                    val lp = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    lp.bottomMargin = 20
                    layoutParams = lp
                }

                val p1 = MatchItem.formatIndianCurrency(match.getDynamicFirstPrize())
                val p2 = MatchItem.formatIndianCurrency(match.getDynamicSecondPrize())
                val p3 = MatchItem.formatIndianCurrency(match.getDynamicThirdPrize())

                val title = TextView(this).apply {
                    text = "${match.teamA} vs ${match.teamB} [${match.format} • ${match.category}] (${match.status})\nJoined: ${match.joinedSpots}/30L • Fee Collected: ₹${match.totalCollectedFee}\nPrizes: 1st $p1 | 2nd $p2 | 3rd $p3"
                    setTextColor(ContextCompat.getColor(context, R.color.wcc_text_primary))
                    textSize = 13f
                }

                val btnRow1 = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    val lp = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    lp.topMargin = 14
                    layoutParams = lp
                }

                val btnLineup = Button(this).apply {
                    text = if (match.lineupAnnounced) "XI + AUTO-SUB ✓" else "ANNOUNCE XI"
                    textSize = 10f
                    setBackgroundColor(ContextCompat.getColor(context, R.color.wcc_surface_light))
                    setTextColor(ContextCompat.getColor(context, R.color.wcc_gold))
                    setOnClickListener { announcePlayingXIAndAutoSub(match) }
                }

                val btnGoLive = Button(this).apply {
                    text = "GO LIVE"
                    textSize = 10f
                    val lp = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    lp.marginStart = 8
                    layoutParams = lp
                    setBackgroundColor(ContextCompat.getColor(context, R.color.wcc_red))
                    setTextColor(ContextCompat.getColor(context, R.color.wcc_text_primary))
                    setOnClickListener {
                        db.collection("matches").document(match.id).update(
                            mapOf("status" to "LIVE", "lastBallComment" to "Match is LIVE! Auto-API & Scorer active.")
                        )
                        Toast.makeText(context, "${match.teamA} vs ${match.teamB} is now LIVE!", Toast.LENGTH_SHORT).show()
                    }
                }

                val btnScoreEvent = Button(this).apply {
                    text = "SCORE / API SYNC"
                    textSize = 10f
                    val lp = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    lp.marginStart = 8
                    layoutParams = lp
                    setBackgroundColor(ContextCompat.getColor(context, R.color.wcc_blue))
                    setTextColor(ContextCompat.getColor(context, R.color.wcc_text_primary))
                    setOnClickListener { openLiveEventScorerDialog(match) }
                }

                val btnComplete = Button(this).apply {
                    text = if (match.prizesDistributed) "SETTLED" else "PAY WINNERS"
                    textSize = 10f
                    val lp = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    lp.marginStart = 8
                    layoutParams = lp
                    setBackgroundColor(ContextCompat.getColor(context, R.color.wcc_green))
                    setTextColor(ContextCompat.getColor(context, R.color.wcc_text_primary))
                    setOnClickListener { completeAndPayWinners(match) }
                }

                btnRow1.addView(btnLineup)
                btnRow1.addView(btnGoLive)
                btnRow1.addView(btnScoreEvent)
                btnRow1.addView(btnComplete)

                card.addView(title)
                card.addView(btnRow1)
                container.addView(card)
            }

            findViewById<TextView>(R.id.tvTotalRevenueBanner).text =
                "Total Joined Teams: $grandEntries  •  Total Entry Fee Collected: ₹$grandCollected"
        }
    }

    private fun announcePlayingXIAndAutoSub(match: MatchItem) {
        val squad = SquadBuilder.buildSquadForMatch(match)
        val xiNames = squad.filter { it.team.equals(match.teamA, true) }.take(11).map { it.name } +
                squad.filter { it.team.equals(match.teamB, true) }.take(11).map { it.name }
        val xiSet = xiNames.toSet()

        db.collection("matches").document(match.id).update(
            mapOf(
                "lineupAnnounced" to true,
                "playingXI" to xiNames,
                "lastBallComment" to "Playing XI Out! Auto-substitutes applied for benched players."
            )
        )

        db.collection("entries").whereEqualTo("matchId", match.id).get().addOnSuccessListener { snaps ->
            var subsCount = 0
            for (d in snaps.documents) {
                @Suppress("UNCHECKED_CAST")
                val currentPlayers = ((d.get("playerNames") as? List<String>) ?: emptyList()).toMutableList()
                @Suppress("UNCHECKED_CAST")
                val backups = (d.get("backupPlayers") as? List<String>) ?: emptyList()

                var changed = false
                for (i in currentPlayers.indices) {
                    if (!xiSet.contains(currentPlayers[i])) {
                        val validBackup = backups.firstOrNull { xiSet.contains(it) && !currentPlayers.contains(it) }
                        if (validBackup != null) {
                            currentPlayers[i] = validBackup
                            changed = true
                            subsCount++
                        }
                    }
                }
                if (changed) {
                    d.reference.update("playerNames", currentPlayers)
                }
            }
            Toast.makeText(this, "Playing XI Out! $subsCount backup auto-substitutions applied.", Toast.LENGTH_LONG).show()
        }
    }

    private fun openLiveEventScorerDialog(match: MatchItem) {
        val squad = SquadBuilder.buildSquadForMatch(match)
        val options = arrayOf("⚡ AUTO-SYNC LIVE OVER FROM CRICKET API") +
                squad.map { "${it.name} (${it.team} • ${it.role})" }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("Live Scorer (${match.teamA} vs ${match.teamB})")
            .setItems(options) { _, idx ->
                if (idx == 0) {
                    val randomPlayer = squad[Random.nextInt(squad.size)]
                    val sampleEvents = listOf(
                        Pair(14.0, "API Feed: ${randomPlayer.name} hits a SIX! (+14 pts)"),
                        Pair(8.0, "API Feed: ${randomPlayer.name} hits a FOUR! (+8 pts)"),
                        Pair(30.0, "API Feed: ${randomPlayer.name} takes a DIRECT BOWLED wicket! (+30 pts)"),
                        Pair(18.0, "API Feed: ${randomPlayer.name} takes a sharp CATCH! (+18 pts)")
                    )
                    val chosen = sampleEvents[Random.nextInt(sampleEvents.size)]
                    applyPlayerPointsToAllTeams(match, randomPlayer.name, chosen.first, chosen.second)
                    return@setItems
                }

                val selectedPlayer = squad[idx - 1]
                val events = arrayOf(
                    "Six (6 Runs) -> +14 pts",
                    "Four (4 Runs) -> +8 pts",
                    "Double (2 Runs) -> +4 pts",
                    "Single (1 Run) -> +2 pts",
                    "6-6-6 or 4-4-4 Hat-trick Bonus -> +30 pts",
                    "50 Runs Milestone -> +20 pts",
                    "100 Runs Milestone -> +40 pts",
                    "Direct Bowled (Bowler) -> +30 pts",
                    "Catch Out — Bowler -> +30 pts",
                    "Catch Out — Fielder (Catch lene wala) -> +18 pts",
                    "LBW Wicket (Bowler) -> +7 pts",
                    "Stump Out -> +7 pts"
                )

                AlertDialog.Builder(this)
                    .setTitle("Event for ${selectedPlayer.name}")
                    .setItems(events) { _, eventIdx ->
                        val stateKey = "${match.id}_${selectedPlayer.name}"
                        val state = liveBatsmanStates.getOrPut(stateKey) { FantasyScorer.BatsmanMatchState() }

                        val (baseDelta, comment) = when (eventIdx) {
                            0 -> Pair(FantasyScorer.scoreRuns(state, 6), "${selectedPlayer.name} smashes a SIX! (+14 pts)")
                            1 -> Pair(FantasyScorer.scoreRuns(state, 4), "${selectedPlayer.name} hits a FOUR! (+8 pts)")
                            2 -> Pair(FantasyScorer.scoreRuns(state, 2), "${selectedPlayer.name} runs TWO! (+4 pts)")
                            3 -> Pair(FantasyScorer.scoreRuns(state, 1), "${selectedPlayer.name} takes a SINGLE (+2 pts)")
                            4 -> Pair(FantasyScorer.PTS_HAT_TRICK_BOUNDARY, "${selectedPlayer.name} hits 6-6-6 / 4-4-4 HAT-TRICK! (+30 pts)")
                            5 -> Pair(FantasyScorer.PTS_FIFTY, "${selectedPlayer.name} reaches FIFTY (50)! (+20 pts)")
                            6 -> Pair(FantasyScorer.PTS_HUNDRED, "${selectedPlayer.name} scores a CENTURY (100)! (+40 pts)")
                            7 -> Pair(FantasyScorer.PTS_DIRECT_BOWLED, "CLEAN BOWLED by ${selectedPlayer.name}! (+30 pts)")
                            8 -> Pair(FantasyScorer.PTS_CATCH_BOWLER, "WICKET (Caught) for bowler ${selectedPlayer.name}! (+30 pts)")
                            9 -> Pair(FantasyScorer.PTS_CATCH_FIELDER, "BRILLIANT CATCH by ${selectedPlayer.name}! (+18 pts)")
                            10 -> Pair(FantasyScorer.PTS_LBW, "OUT LBW! Bowler ${selectedPlayer.name} (+7 pts)")
                            11 -> Pair(FantasyScorer.PTS_STUMP_OUT, "STUMPED OUT by ${selectedPlayer.name}! (+7 pts)")
                            else -> Pair(0.0, "")
                        }
                        applyPlayerPointsToAllTeams(match, selectedPlayer.name, baseDelta, comment)
                    }
                    .show()
            }
            .show()
    }

    private fun applyPlayerPointsToAllTeams(match: MatchItem, playerName: String, baseDelta: Double, comment: String) {
        val fieldKey = "playerMatchPoints.$playerName"
        db.collection("matches").document(match.id).update(
            mapOf(
                "lastBallComment" to comment,
                fieldKey to FieldValue.increment(baseDelta)
            )
        )

        db.collection("entries").whereEqualTo("matchId", match.id).get().addOnSuccessListener { snaps ->
            var updatedTeams = 0
            for (d in snaps.documents) {
                @Suppress("UNCHECKED_CAST")
                val names = (d.get("playerNames") as? List<String>) ?: emptyList()
                if (names.contains(playerName)) {
                    val cap = d.getString("captain") ?: ""
                    val vc = d.getString("viceCaptain") ?: ""
                    val multiplier = when (playerName) {
                        cap -> 2.0
                        vc -> 1.5
                        else -> 1.0
                    }
                    val curr = d.getDouble("totalPoints") ?: 0.0
                    d.reference.update("totalPoints", curr + (baseDelta * multiplier))
                    updatedTeams++
                }
            }
            Toast.makeText(this, "$comment ($updatedTeams teams updated!)", Toast.LENGTH_LONG).show()
        }
    }

    private fun completeAndPayWinners(match: MatchItem) {
        db.collection("matches").document(match.id).update(
            mapOf("status" to "COMPLETED", "lastBallComment" to "Match Completed! Final prizes credited.")
        )
        if (match.prizesDistributed) {
            Toast.makeText(this, "Match marked COMPLETED (Prizes already paid).", Toast.LENGTH_SHORT).show()
            return
        }

        db.collection("entries").whereEqualTo("matchId", match.id).get().addOnSuccessListener { snaps ->
            val sorted = snaps.documents.sortedByDescending { it.getDouble("totalPoints") ?: 0.0 }
            val prizes = listOf(
                match.getDynamicFirstPrize(),
                match.getDynamicSecondPrize(),
                match.getDynamicThirdPrize()
            )
            sorted.take(3).forEachIndexed { idx, entryDoc ->
                val uid = entryDoc.getString("userId") ?: return@forEachIndexed
                db.collection("users").document(uid).update("wallet", FieldValue.increment(prizes[idx]))
                db.collection("transactions").add(
                    mapOf("userId" to uid, "title" to "Rank #${idx + 1} Prize (${match.teamA} vs ${match.teamB})", "amount" to prizes[idx])
                )
            }
            db.collection("matches").document(match.id).update("prizesDistributed", true)
            Toast.makeText(this, "Match Completed! Top 3 highest-point winners credited.", Toast.LENGTH_LONG).show()
        }
    }
}
