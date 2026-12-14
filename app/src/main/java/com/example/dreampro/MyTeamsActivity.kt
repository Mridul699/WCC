package com.example.dreampro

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
import com.google.firebase.firestore.FirebaseFirestore
import com.example.dreampro.models.MatchItem
import com.example.dreampro.models.UserTeamEntry
import java.util.Locale

class MyTeamsActivity : AppCompatActivity() {
    private lateinit var match: MatchItem
    private var myTeams = listOf<UserTeamEntry>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_my_teams)

        match = intent.getSerializableExtra("match") as MatchItem
        findViewById<TextView>(R.id.tvMyTeamsHeader).text =
            "${match.teamA} vs ${match.teamB} • MEGA CONTEST (₹${match.entryFee})"

        val btnCreate = findViewById<Button>(R.id.btnCreateNewTeam)
        btnCreate.text = "+ CREATE TEAM (₹${match.entryFee})"

        btnCreate.setOnClickListener {
            if (myTeams.size >= 10) {
                Toast.makeText(this, "Maximum 10 teams allowed per user in this Mega Contest!", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            val intent = Intent(this, CreateTeamActivity::class.java)
            intent.putExtra("match", match)
            intent.putExtra("nextTeamNumber", myTeams.size + 1)
            startActivity(intent)
        }

        findViewById<Button>(R.id.btnViewRank).setOnClickListener {
            val intent = Intent(this, LeaderboardActivity::class.java)
            intent.putExtra("match", match)
            startActivity(intent)
        }

        listenToMyTeams()
    }

    private fun listenToMyTeams() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val db = FirebaseFirestore.getInstance()

        db.collection("entries")
            .whereEqualTo("matchId", match.id)
            .whereEqualTo("userId", uid)
            .addSnapshotListener { snaps, _ ->
                if (snaps == null) return@addSnapshotListener
                myTeams = snaps.documents.mapIndexed { idx, d ->
                    @Suppress("UNCHECKED_CAST")
                    UserTeamEntry(
                        id = d.id,
                        userId = uid,
                        matchId = match.id,
                        teamName = d.getString("teamName") ?: "TEAM ${idx + 1}",
                        teamNumber = (d.getLong("teamNumber") ?: (idx + 1).toLong()).toInt(),
                        captain = d.getString("captain") ?: "",
                        viceCaptain = d.getString("viceCaptain") ?: "",
                        playerIds = (d.get("playerIds") as? List<String>) ?: emptyList(),
                        playerNames = (d.get("playerNames") as? List<String>) ?: emptyList(),
                        totalPoints = d.getDouble("totalPoints") ?: 0.0
                    )
                }.sortedBy { it.teamNumber }

                findViewById<TextView>(R.id.tvMyTeamsSub).text =
                    "Joined Mega Contest Teams: ${myTeams.size} / 10 (Tap team for Pitch Ground View)"

                val btnCreate = findViewById<Button>(R.id.btnCreateNewTeam)
                if (myTeams.size >= 10) {
                    btnCreate.text = "MAX 10 TEAMS REACHED"
                    btnCreate.setBackgroundColor(ContextCompat.getColor(this, R.color.wcc_surface_light))
                } else {
                    btnCreate.text = "+ CREATE TEAM ${myTeams.size + 1} (₹${match.entryFee})"
                    btnCreate.setBackgroundColor(ContextCompat.getColor(this, R.color.wcc_green))
                }

                renderTeams()
            }
    }

    private fun renderTeams() {
        val container = findViewById<LinearLayout>(R.id.myTeamsContainer)
        container.removeAllViews()

        if (myTeams.isEmpty()) {
            val empty = TextView(this).apply {
                text = "You haven't created any team yet.\nTap '+ CREATE TEAM 1 (₹${match.entryFee})' below to join!"
                setTextColor(ContextCompat.getColor(context, R.color.wcc_text_secondary))
                textSize = 14f
                setPadding(16, 48, 16, 16)
            }
            container.addView(empty)
            return
        }

        for (team in myTeams) {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setBackgroundResource(R.drawable.bg_card)
                setPadding(32, 26, 32, 26)
                val lp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                lp.bottomMargin = 18
                layoutParams = lp
            }

            val topRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val ptsStr = String.format(Locale.US, "%.1f PTS", team.totalPoints)
            val tvTitle = TextView(this).apply {
                text = "${team.teamName}  •  $ptsStr"
                setTextColor(ContextCompat.getColor(context, R.color.wcc_gold))
                textSize = 15f
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }

            val btnPitch = Button(this).apply {
                text = "PITCH VIEW"
                textSize = 10f
                setBackgroundColor(ContextCompat.getColor(context, R.color.wcc_green))
                setTextColor(ContextCompat.getColor(context, R.color.wcc_text_primary))
                setOnClickListener {
                    val intent = Intent(context, PitchPreviewActivity::class.java)
                    intent.putExtra("match", match)
                    intent.putExtra("entry", team)
                    intent.putExtra("canEdit", true)
                    startActivity(intent)
                }
            }

            val btnEdit = Button(this).apply {
                text = "EDIT"
                textSize = 10f
                val lp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                lp.marginStart = 8
                layoutParams = lp
                setBackgroundColor(ContextCompat.getColor(context, R.color.wcc_blue))
                setTextColor(ContextCompat.getColor(context, R.color.wcc_text_primary))
                setOnClickListener {
                    val intent = Intent(context, CreateTeamActivity::class.java)
                    intent.putExtra("match", match)
                    intent.putExtra("editEntry", team)
                    startActivity(intent)
                }
            }

            topRow.addView(tvTitle)
            topRow.addView(btnPitch)
            topRow.addView(btnEdit)

            val tvDetails = TextView(this).apply {
                text = "C (2x): ${team.captain}  |  VC (1.5x): ${team.viceCaptain}\nPlayers: ${team.playerNames.joinToString(", ")}"
                setTextColor(ContextCompat.getColor(context, R.color.wcc_text_secondary))
                textSize = 12f
                val lp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                lp.topMargin = 10
                layoutParams = lp
            }

            card.addView(topRow)
            card.addView(tvDetails)
            container.addView(card)
        }
    }
}
