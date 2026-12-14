package com.example.dreampro

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.dreampro.models.MatchItem
import com.example.dreampro.models.PlayerItem
import com.example.dreampro.models.SquadBuilder
import com.example.dreampro.models.UserTeamEntry
import java.util.Locale

class PitchPreviewActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pitch_preview)

        val match = intent.getSerializableExtra("match") as MatchItem
        val entry = intent.getSerializableExtra("entry") as UserTeamEntry
        val canEdit = intent.getBooleanExtra("canEdit", false)

        findViewById<TextView>(R.id.tvPitchTeamTitle).text = "${entry.teamName} • ${match.teamA} vs ${match.teamB}"
        findViewById<TextView>(R.id.tvPitchTotalPts).text = String.format(Locale.US, "%.1f PTS", entry.totalPoints)

        val btnEdit = findViewById<Button>(R.id.btnPitchEditTeam)
        if (canEdit && match.status == "UPCOMING") {
            btnEdit.visibility = View.VISIBLE
            btnEdit.setOnClickListener {
                val i = Intent(this, CreateTeamActivity::class.java)
                i.putExtra("match", match)
                i.putExtra("editEntry", entry)
                startActivity(i)
                finish()
            }
        } else {
            btnEdit.visibility = View.GONE
        }

        val fullSquad = SquadBuilder.buildSquadForMatch(match)
        val teamPlayers = entry.playerNames.map { name ->
            fullSquad.find { it.name == name } ?: PlayerItem(name, name, match.teamA, "BAT", 40.0, 8.5)
        }

        renderGroup(findViewById(R.id.pitchRowWK), teamPlayers.filter { it.role == "WK" }, entry, match)
        renderMultiRow(findViewById(R.id.pitchRowBAT), teamPlayers.filter { it.role == "BAT" }, entry, match)
        renderMultiRow(findViewById(R.id.pitchRowAR), teamPlayers.filter { it.role == "AR" }, entry, match)
        renderMultiRow(findViewById(R.id.pitchRowBOW), teamPlayers.filter { it.role == "BOW" }, entry, match)
    }

    private fun renderMultiRow(container: LinearLayout, list: List<PlayerItem>, entry: UserTeamEntry, match: MatchItem) {
        container.removeAllViews()
        list.chunked(3).forEach { chunk ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                val lp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                lp.bottomMargin = 10
                layoutParams = lp
            }
            renderGroup(row, chunk, entry, match)
            container.addView(row)
        }
    }

    private fun renderGroup(row: LinearLayout, players: List<PlayerItem>, entry: UserTeamEntry, match: MatchItem) {
        for (p in players) {
            val isCap = p.name == entry.captain
            val isVc = p.name == entry.viceCaptain
            val mult = when {
                isCap -> 2.0
                isVc -> 1.5
                else -> 1.0
            }
            val liveMatchPts = match.playerMatchPoints[p.name]
            val effectivePts = (liveMatchPts ?: p.basePoints) * mult

            val badge = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setBackgroundResource(R.drawable.bg_card)
                setPadding(18, 12, 18, 12)
                val lp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
                lp.leftMargin = 6; lp.rightMargin = 6
                layoutParams = lp
            }

            if (isCap || isVc) {
                val roleTag = TextView(this).apply {
                    text = if (isCap) "C (2x)" else "VC (1.5x)"
                    setTextColor(ContextCompat.getColor(context, if (isCap) R.color.wcc_red else R.color.wcc_gold))
                    textSize = 10f
                }
                badge.addView(roleTag)
            }

            val tvName = TextView(this).apply {
                text = p.name.substringAfterLast(" ")
                setTextColor(ContextCompat.getColor(context, R.color.wcc_text_primary))
                textSize = 12f
                gravity = Gravity.CENTER
            }

            val tvPts = TextView(this).apply {
                text = String.format(Locale.US, "%.0f PTS", effectivePts)
                setTextColor(ContextCompat.getColor(context, R.color.wcc_gold))
                textSize = 11f
                gravity = Gravity.CENTER
            }

            badge.addView(tvName)
            badge.addView(tvPts)
            row.addView(badge)
        }
    }
}
