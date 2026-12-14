package com.wcc.fantasy

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.wcc.fantasy.models.MatchItem
import com.wcc.fantasy.models.PlayerItem
import com.wcc.fantasy.models.SquadBuilder
import java.util.Locale

class CreateTeamActivity : AppCompatActivity() {
    private lateinit var match: MatchItem
    private lateinit var squad: List<PlayerItem>
    private var activeRole = "WK"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_team)

        match = intent.getSerializableExtra("match") as MatchItem
        squad = SquadBuilder.buildSquadForMatch(match)
        findViewById<TextView>(R.id.tvTeamMatchTitle).text =
            "${match.teamA} vs ${match.teamB} • Entry ₹${match.entryFee}"

        val tabs = mapOf(
            "WK" to findViewById<TextView>(R.id.tabWK),
            "BAT" to findViewById<TextView>(R.id.tabBAT),
            "AR" to findViewById<TextView>(R.id.tabAR),
            "BOW" to findViewById<TextView>(R.id.tabBOW)
        )

        for ((role, tv) in tabs) {
            tv.setOnClickListener {
                activeRole = role
                for ((r, view) in tabs) {
                    view.setTextColor(
                        ContextCompat.getColor(
                            this,
                            if (r == activeRole) R.color.wcc_red else R.color.wcc_text_secondary
                        )
                    )
                }
                renderPlayers()
            }
        }

        findViewById<Button>(R.id.btnNextCaptain).setOnClickListener {
            val selected = ArrayList(squad.filter { it.isSelected })
            if (selected.size != 11) {
                Toast.makeText(this, "Pick 11 players (${selected.size}/11 selected)", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val intent = Intent(this, CaptainActivity::class.java)
            intent.putExtra("match", match)
            intent.putExtra("selectedPlayers", selected)
            startActivity(intent)
        }

        updateHeader()
        renderPlayers()
    }

    private fun updateHeader() {
        val selected = squad.filter { it.isSelected }
        val left = 100.0 - selected.sumOf { it.credits }
        findViewById<TextView>(R.id.tvSelectedCount).text = "Players: ${selected.size}/11"
        findViewById<TextView>(R.id.tvCreditsLeft).text =
            String.format(Locale.US, "Credits Left: %.1f", left)
    }

    private fun renderPlayers() {
        val container = findViewById<LinearLayout>(R.id.playerContainer)
        container.removeAllViews()
        val inflater = LayoutInflater.from(this)

        for (player in squad.filter { it.role == activeRole }) {
            val row = inflater.inflate(R.layout.item_player_row, container, false)
            row.findViewById<TextView>(R.id.tvPlayerName).text = player.name
            row.findViewById<TextView>(R.id.tvPlayerMeta).text = "${player.team} • Sel by ${player.selectedBy}"
            row.findViewById<TextView>(R.id.tvPlayerPoints).text = String.format(Locale.US, "%.0f", player.basePoints)
            row.findViewById<TextView>(R.id.tvPlayerCredits).text = "${player.credits}"

            val badge = row.findViewById<TextView>(R.id.tvSelectBadge)
            badge.text = if (player.isSelected) "✓" else "+"
            badge.setBackgroundResource(if (player.isSelected) R.drawable.bg_pill_red else R.drawable.bg_pill_green)

            row.setOnClickListener {
                val selected = squad.filter { it.isSelected }
                if (!player.isSelected) {
                    if (selected.size >= 11) {
                        Toast.makeText(this, "11 players already selected!", Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }
                    if (selected.sumOf { it.credits } + player.credits > 100.0) {
                        Toast.makeText(this, "Not enough credits left!", Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }
                    if (selected.count { it.team == player.team } >= 7) {
                        Toast.makeText(this, "Max 7 players from ${player.team}!", Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }
                    player.isSelected = true
                } else {
                    player.isSelected = false
                }
                updateHeader()
                renderPlayers()
            }
            container.addView(row)
        }
    }
}
