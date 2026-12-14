package com.wcc.fantasy

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.wcc.fantasy.models.MatchItem

class AdminActivity : AppCompatActivity() {
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin)

        db = FirebaseFirestore.getInstance()

        val etSeries = findViewById<EditText>(R.id.etSeries)
        val etTeamA = findViewById<EditText>(R.id.etTeamA)
        val etTeamB = findViewById<EditText>(R.id.etTeamB)
        val etStartTime = findViewById<EditText>(R.id.etStartTime)
        val btnPublish = findViewById<Button>(R.id.btnPublishMatch)

        btnPublish.setOnClickListener {
            val series = etSeries.text.toString().trim().ifEmpty { "WCC T20 League" }
            val teamA = etTeamA.text.toString().trim().uppercase()
            val teamB = etTeamB.text.toString().trim().uppercase()
            val startTime = etStartTime.text.toString().trim().ifEmpty { "Today, 8:00 PM" }

            if (teamA.isEmpty() || teamB.isEmpty()) {
                Toast.makeText(this, "Enter both Team A and Team B codes", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val matchData = mapOf(
                "series" to series,
                "teamA" to teamA,
                "teamB" to teamB,
                "startTime" to startTime,
                "entryFee" to 30,
                "maxSpots" to 3000000L,
                "joinedSpots" to 0L,
                "baseFirstPrize" to 10000000L,
                "baseSecondPrize" to 4500000L,
                "baseThirdPrize" to 1000000L,
                "status" to "UPCOMING",
                "prizesDistributed" to false
            )

            db.collection("matches").add(matchData).addOnSuccessListener {
                Toast.makeText(this, "$teamA vs $teamB Published (₹30 Entry, 30L Spots)!", Toast.LENGTH_SHORT).show()
                etTeamA.text.clear()
                etTeamB.text.clear()
            }
        }

        listenToAdminMatches()
    }

    private fun listenToAdminMatches() {
        db.collection("matches").addSnapshotListener { snaps, _ ->
            val container = findViewById<LinearLayout>(R.id.adminMatchesContainer)
            container.removeAllViews()
            if (snaps == null) return@addSnapshotListener

            for (doc in snaps.documents) {
                val match = MatchItem(
                    id = doc.id,
                    series = doc.getString("series") ?: "",
                    teamA = doc.getString("teamA") ?: "T1",
                    teamB = doc.getString("teamB") ?: "T2",
                    startTime = doc.getString("startTime") ?: "",
                    entryFee = (doc.getLong("entryFee") ?: 30L).toInt(),
                    maxSpots = doc.getLong("maxSpots") ?: 3000000L,
                    joinedSpots = doc.getLong("joinedSpots") ?: 0L,
                    baseFirstPrize = doc.getLong("baseFirstPrize") ?: 10000000L,
                    baseSecondPrize = doc.getLong("baseSecondPrize") ?: 4500000L,
                    baseThirdPrize = doc.getLong("baseThirdPrize") ?: 1000000L,
                    status = doc.getString("status") ?: "UPCOMING",
                    prizesDistributed = doc.getBoolean("prizesDistributed") ?: false
                )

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
                    text = "${match.teamA} vs ${match.teamB} [${match.status}] • ${match.startTime}\nJoined: ${match.joinedSpots}/30,00,000\nDynamic Prizes: 1st $p1 | 2nd $p2 | 3rd $p3"
                    setTextColor(ContextCompat.getColor(context, R.color.wcc_text_primary))
                    textSize = 13f
                }

                val btnRow = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    val lp = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    lp.topMargin = 16
                    layoutParams = lp
                }

                val btnGoLive = Button(this).apply {
                    text = "GO LIVE"
                    textSize = 11f
                    setBackgroundColor(ContextCompat.getColor(context, R.color.wcc_red))
                    setTextColor(ContextCompat.getColor(context, R.color.wcc_text_primary))
                    setOnClickListener {
                        db.collection("matches").document(match.id).update("status", "LIVE")
                        Toast.makeText(context, "${match.teamA} vs ${match.teamB} is now LIVE!", Toast.LENGTH_SHORT).show()
                    }
                }

                val btnAddPoints = Button(this).apply {
                    text = "+LIVE PTS"
                    textSize = 11f
                    val lp = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    lp.marginStart = 10
                    layoutParams = lp
                    setBackgroundColor(ContextCompat.getColor(context, R.color.wcc_blue))
                    setTextColor(ContextCompat.getColor(context, R.color.wcc_text_primary))
                    setOnClickListener {
                        boostMatchLivePoints(match)
                    }
                }

                val btnComplete = Button(this).apply {
                    text = if (match.prizesDistributed) "SETTLED" else "COMPLETE & PAY"
                    textSize = 11f
                    val lp = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    lp.marginStart = 10
                    layoutParams = lp
                    setBackgroundColor(ContextCompat.getColor(context, R.color.wcc_green))
                    setTextColor(ContextCompat.getColor(context, R.color.wcc_text_primary))
                    setOnClickListener {
                        completeAndPayWinners(match)
                    }
                }

                btnRow.addView(btnGoLive)
                btnRow.addView(btnAddPoints)
                btnRow.addView(btnComplete)

                card.addView(title)
                card.addView(btnRow)
                container.addView(card)
            }
        }
    }

    private fun boostMatchLivePoints(match: MatchItem) {
        db.collection("entries").whereEqualTo("matchId", match.id).get().addOnSuccessListener { snaps ->
            snaps.documents.forEachIndexed { i, d ->
                val curr = d.getDouble("totalPoints") ?: 0.0
                val delta = 18.0 + ((i % 4) * 7.5)
                d.reference.update("totalPoints", curr + delta)
            }
            Toast.makeText(this, "Live fantasy points updated for ${match.teamA} vs ${match.teamB}!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun completeAndPayWinners(match: MatchItem) {
        db.collection("matches").document(match.id).update("status", "COMPLETED")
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
            }
            db.collection("matches").document(match.id).update("prizesDistributed", true)
            Toast.makeText(this, "Match Completed! Top 3 highest-point winners credited.", Toast.LENGTH_LONG).show()
        }
    }
}
