package com.wcc.fantasy

import android.content.Intent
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
import com.wcc.fantasy.models.MatchItem
import com.wcc.fantasy.models.PlayerItem

class CaptainActivity : AppCompatActivity() {
    private lateinit var match: MatchItem
    private lateinit var players: ArrayList<PlayerItem>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_captain)

        match = intent.getSerializableExtra("match") as MatchItem
        @Suppress("UNCHECKED_CAST")
        players = intent.getSerializableExtra("selectedPlayers") as ArrayList<PlayerItem>

        findViewById<TextView>(R.id.tvEntrySummary).text =
            "${match.teamA} vs ${match.teamB} • Entry: ₹${match.entryFee} • 30,00,000 Spots"
        findViewById<Button>(R.id.btnSaveTeam).text = "PAY ₹${match.entryFee} & JOIN CONTEST"

        renderCaptains()

        findViewById<Button>(R.id.btnSaveTeam).setOnClickListener {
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

            val userRef = db.collection("users").document(uid)
            val matchRef = db.collection("matches").document(match.id)

            userRef.get().addOnSuccessListener { snap ->
                val wallet = (snap.getLong("wallet") ?: 100L).toInt()
                if (wallet < match.entryFee) {
                    Toast.makeText(this, "Insufficient wallet balance (₹$wallet)!", Toast.LENGTH_SHORT).show()
                    return@addOnSuccessListener
                }

                val totalPts = players.sumOf { p ->
                    when {
                        p.isCaptain -> p.basePoints * 2.0
                        p.isViceCaptain -> p.basePoints * 1.5
                        else -> p.basePoints
                    }
                }

                userRef.update("wallet", wallet - match.entryFee)
                matchRef.update("joinedSpots", FieldValue.increment(1L))

                val entryData = mapOf(
                    "userId" to uid,
                    "matchId" to match.id,
                    "matchTitle" to "${match.teamA} vs ${match.teamB}",
                    "userEmail" to email,
                    "teamName" to email.substringBefore("@").uppercase(),
                    "captain" to cap.name,
                    "viceCaptain" to vc.name,
                    "playerNames" to players.map { it.name },
                    "totalPoints" to totalPts
                )

                db.collection("entries").add(entryData).addOnSuccessListener {
                    Toast.makeText(this, "Joined! Live points & dynamic prizes updated.", Toast.LENGTH_LONG).show()
                    val intent = Intent(this, LeaderboardActivity::class.java)
                    intent.putExtra("match", match.copy(joinedSpots = match.joinedSpots + 1L))
                    startActivity(intent)
                    finish()
                }
            }
        }
    }

    private fun renderCaptains() {
        val container = findViewById<LinearLayout>(R.id.captainContainer)
        container.removeAllViews()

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
