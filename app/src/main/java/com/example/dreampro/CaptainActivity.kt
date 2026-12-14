package com.example.dreampro

import android.app.AlertDialog
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.example.dreampro.models.MatchItem
import com.example.dreampro.models.PlayerItem
import com.example.dreampro.models.SquadBuilder
import com.example.dreampro.models.UserTeamEntry

class CaptainActivity : AppCompatActivity() {
    private lateinit var match: MatchItem
    private lateinit var players: ArrayList<PlayerItem>
    private var editEntry: UserTeamEntry? = null
    private var nextTeamNumber = 1
    private val selectedBackups = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_captain)

        match = intent.getSerializableExtra("match") as MatchItem
        @Suppress("UNCHECKED_CAST")
        players = intent.getSerializableExtra("selectedPlayers") as ArrayList<PlayerItem>
        editEntry = intent.getSerializableExtra("editEntry") as? UserTeamEntry
        nextTeamNumber = intent.getIntExtra("nextTeamNumber", 1)

        val fullSquad = SquadBuilder.buildSquadForMatch(match)
        val mainNames = players.map { it.name }.toSet()
        selectedBackups.addAll(fullSquad.filter { !mainNames.contains(it.name) }.take(4).map { it.name })

        val btnSave = findViewById<Button>(R.id.btnSaveTeam)
        if (editEntry != null) {
            findViewById<TextView>(R.id.tvEntrySummary).text =
                "Updating Team T${editEntry!!.teamNumber} • 4 Backups Ready"
            btnSave.text = "UPDATE TEAM & BACKUPS"
        } else {
            findViewById<TextView>(R.id.tvEntrySummary).text =
                "${match.teamA} vs ${match.teamB} • Entry: ₹${match.entryFee} • 4 Auto-Backups Active"
            btnSave.text = "JOIN CONTEST (PAY ₹${match.entryFee})"
        }

        renderCaptains()

        btnSave.setOnClickListener {
            val cap = players.find { it.isCaptain }
            val vc = players.find { it.isViceCaptain }
            if (cap == null || vc == null) {
                Toast.makeText(this, "Select both Captain (2x) and Vice-Captain (1.5x)", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val auth = FirebaseAuth.getInstance()
            val db = FirebaseFirestore.getInstance()
            val uid = auth.currentUser?.uid ?: return@setOnClickListener
            val email = auth.currentUser?.email ?: "player@wcc.in"

            val totalPts = players.sumOf { p ->
                when {
                    p.isCaptain -> p.basePoints * 2.0
                    p.isViceCaptain -> p.basePoints * 1.5
                    else -> p.basePoints
                }
            }

            editEntry?.let { existing ->
                db.collection("entries").document(existing.id).update(
                    mapOf(
                        "captain" to cap.name,
                        "viceCaptain" to vc.name,
                        "playerIds" to players.map { it.id },
                        "playerNames" to players.map { it.name },
                        "backupPlayers" to selectedBackups,
                        "totalPoints" to totalPts
                    )
                ).addOnSuccessListener {
                    Toast.makeText(this, "Team T${existing.teamNumber} & 4 Backups updated!", Toast.LENGTH_SHORT).show()
                    finish()
                }
                return@setOnClickListener
            }

            db.collection("users").document(uid).get().addOnSuccessListener { snap ->
                val wallet = (snap.getLong("wallet") ?: 100L).toInt()
                if (wallet < match.entryFee) {
                    Toast.makeText(this, "Insufficient balance (₹$wallet). ₹${match.entryFee} required!", Toast.LENGTH_LONG).show()
                    return@addOnSuccessListener
                }

                val remaining = wallet - match.entryFee
                AlertDialog.Builder(this)
                    .setTitle("Confirm Mega Contest Entry")
                    .setMessage(
                        "Match: ${match.teamA} vs ${match.teamB}\n" +
                        "Captain (2x): ${cap.name}\n" +
                        "Vice-Captain (1.5x): ${vc.name}\n" +
                        "Auto-Backups (4): ${selectedBackups.joinToString(", ")}\n\n" +
                        "1 Team Entry Fee: ₹${match.entryFee}\n" +
                        "Balance After Payment: ₹$remaining"
                    )
                    .setPositiveButton("CONFIRM & PAY ₹${match.entryFee}") { _, _ ->
                        processContestJoinPayment(db, uid, email, cap.name, vc.name, totalPts, btnSave)
                    }
                    .setNegativeButton("CANCEL", null)
                    .show()
            }
        }
    }

    private fun processContestJoinPayment(
        db: FirebaseFirestore,
        uid: String,
        email: String,
        capName: String,
        vcName: String,
        totalPts: Double,
        btnSave: Button
    ) {
        btnSave.isEnabled = false
        db.collection("entries")
            .whereEqualTo("matchId", match.id)
            .whereEqualTo("userId", uid)
            .get()
            .addOnSuccessListener { existingSnaps ->
                if (existingSnaps.size() >= 10) {
                    btnSave.isEnabled = true
                    Toast.makeText(this, "Limit reached: Max 10 teams per user!", Toast.LENGTH_LONG).show()
                    return@addOnSuccessListener
                }

                val userRef = db.collection("users").document(uid)
                val matchRef = db.collection("matches").document(match.id)

                userRef.get().addOnSuccessListener { snap ->
                    val wallet = (snap.getLong("wallet") ?: 100L).toInt()
                    if (wallet < match.entryFee) {
                        btnSave.isEnabled = true
                        Toast.makeText(this, "Insufficient balance (₹$wallet)!", Toast.LENGTH_SHORT).show()
                        return@addOnSuccessListener
                    }

                    val teamNum = existingSnaps.size() + 1
                    val baseName = snap.getString("displayName") ?: email.substringBefore("@").uppercase()

                    userRef.update("wallet", wallet - match.entryFee)
                    db.collection("transactions").add(
                        mapOf("userId" to uid, "title" to "Joined ${match.teamA} vs ${match.teamB} (T$teamNum)", "amount" to -match.entryFee.toLong())
                    )
                    matchRef.update(
                        mapOf(
                            "joinedSpots" to FieldValue.increment(1L),
                            "totalCollectedFee" to FieldValue.increment(match.entryFee.toLong())
                        )
                    )

                    val entryData = mapOf(
                        "userId" to uid,
                        "matchId" to match.id,
                        "matchTitle" to "${match.teamA} vs ${match.teamB}",
                        "userEmail" to email,
                        "teamName" to "$baseName (T$teamNum)",
                        "teamNumber" to teamNum,
                        "captain" to capName,
                        "viceCaptain" to vcName,
                        "playerIds" to players.map { it.id },
                        "playerNames" to players.map { it.name },
                        "backupPlayers" to selectedBackups,
                        "totalPoints" to totalPts
                    )

                    db.collection("entries").add(entryData).addOnSuccessListener {
                        Toast.makeText(this, "₹${match.entryFee} Paid! Team T$teamNum + 4 Backups Joined.", Toast.LENGTH_LONG).show()
                        finish()
                    }
                }
            }
    }

    private fun renderCaptains() {
        val container = findViewById<LinearLayout>(R.id.captainContainer)
        container.removeAllViews()

        val backupBanner = TextView(this).apply {
            text = "AUTO-SUBSTITUTE BACKUPS (4): ${selectedBackups.joinToString(", ")}"
            setBackgroundResource(R.drawable.bg_card)
            setTextColor(ContextCompat.getColor(context, R.color.wcc_green))
            textSize = 12f
            setPadding(24, 18, 24, 18)
            val lp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            lp.bottomMargin = 16
            layoutParams = lp
        }
        container.addView(backupBanner)

        for (player in players) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setBackgroundResource(R.drawable.bg_card)
                setPadding(30, 24, 30, 24)
                val lp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                lp.bottomMargin = 16
                layoutParams = lp
            }

            val info = TextView(this).apply {
                text = "${player.name} (${player.team} • ${player.role})"
                setTextColor(ContextCompat.getColor(context, R.color.wcc_text_primary))
                textSize = 14f
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }

            val btnC = Button(this).apply {
                text = "C (2x)"
                textSize = 12f
                setBackgroundColor(
                    ContextCompat.getColor(context, if (player.isCaptain) R.color.wcc_red else R.color.wcc_surface_light)
                )
                setTextColor(ContextCompat.getColor(context, R.color.wcc_text_primary))
                setOnClickListener {
                    players.forEach { it.isCaptain = false }
                    player.isViceCaptain = false
                    player.isCaptain = true
                    renderCaptains()
                }
            }

            val btnVC = Button(this).apply {
                text = "VC (1.5x)"
                textSize = 12f
                val lp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                lp.marginStart = 12
                layoutParams = lp
                setBackgroundColor(
                    ContextCompat.getColor(context, if (player.isViceCaptain) R.color.wcc_green else R.color.wcc_surface_light)
                )
                setTextColor(ContextCompat.getColor(context, R.color.wcc_text_primary))
                setOnClickListener {
                    players.forEach { it.isViceCaptain = false }
                    player.isCaptain = false
                    player.isViceCaptain = true
                    renderCaptains()
                }
            }

            row.addView(info)
            row.addView(btnC)
            row.addView(btnVC)
            container.addView(row)
        }
    }
}
