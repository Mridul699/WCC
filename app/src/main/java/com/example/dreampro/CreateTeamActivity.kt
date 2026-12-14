package com.example.dreampro

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.dreampro.models.MatchItem
import com.example.dreampro.models.PlayerItem
import com.example.dreampro.models.SquadBuilder
import com.example.dreampro.models.UserTeamEntry
import java.util.Locale

class CreateTeamActivity : AppCompatActivity() {
    private lateinit var match: MatchItem
    private lateinit var squad: List<PlayerItem>
    private var activeRole = "WK"
    private var selectedCountryFilter = "ALL"
    private var editEntry: UserTeamEntry? = null
    private var nextTeamNumber = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_team)

        match = intent.getSerializableExtra("match") as MatchItem
        editEntry = intent.getSerializableExtra("editEntry") as? UserTeamEntry
        nextTeamNumber = intent.getIntExtra("nextTeamNumber", 1)

        squad = SquadBuilder.buildSquadForMatch(match)
        for (p in squad) {
            if (match.playingXI.contains(p.name)) {
                p.isPlayingXI = true
            }
        }

        editEntry?.let { existing ->
            for (p in squad) {
                if (existing.playerIds.contains(p.id) || existing.playerNames.contains(p.name)) {
                    p.isSelected = true
                    if (p.name == existing.captain) p.isCaptain = true
                    if (p.name == existing.viceCaptain) p.isViceCaptain = true
                }
            }
        }

        val modeLabel = if (editEntry != null) "Editing Team T${editEntry!!.teamNumber}" else "New Team T$nextTeamNumber • Entry ₹${match.entryFee}"
        findViewById<TextView>(R.id.tvTeamMatchTitle).text = "${match.teamA} vs ${match.teamB} • $modeLabel"

        val codeA = match.teamA.trim().uppercase()
        val codeB = match.teamB.trim().uppercase()
        val countA = squad.count { it.team.equals(codeA, ignoreCase = true) }
        val countB = squad.count { it.team.equals(codeB, ignoreCase = true) }

        val fAll = findViewById<TextView>(R.id.filterAllCountry)
        val fA = findViewById<TextView>(R.id.filterCountryA)
        val fB = findViewById<TextView>(R.id.filterCountryB)

        fAll.text = "ALL (${squad.size})"
        fA.text = "$codeA ($countA)"
        fB.text = "$codeB ($countB)"

        val countryTabs = listOf(Pair("ALL", fAll), Pair(codeA, fA), Pair(codeB, fB))
        for ((filterKey, tv) in countryTabs) {
            tv.setOnClickListener {
                selectedCountryFilter = filterKey
                for ((k, view) in countryTabs) {
                    if (k == selectedCountryFilter) {
                        view.setBackgroundResource(R.drawable.bg_pill_red)
                        view.setTextColor(ContextCompat.getColor(this, R.color.wcc_gold))
                    } else {
                        view.setBackgroundResource(R.drawable.bg_card)
                        view.setTextColor(ContextCompat.getColor(this, R.color.wcc_text_secondary))
                    }
                }
                renderPlayers()
            }
        }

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
            intent.putExtra("editEntry", editEntry)
            intent.putExtra("nextTeamNumber", nextTeamNumber)
            startActivity(intent)
        }

        updateHeader()
        renderPlayers()
    }

    private fun updateHeader() {
        val selected = squad.filter { it.isSelected }
        val left = 100.0 - selected.sumOf { it.credits }
        findViewById<TextView>(R.id.tvSelectedCount).text = "Players: ${selected.size}/11"
        findViewById<TextView>(R.id.tvCreditsLeft).text = String.format(Locale.US, "Credits Left: %.1f", left)
    }

    private fun renderPlayers() {
        val container = findViewById<LinearLayout>(R.id.playerContainer)
        container.removeAllViews()
        val inflater = LayoutInflater.from(this)

        val visiblePlayers = squad.filter { p ->
            p.role == activeRole && (selectedCountryFilter == "ALL" || p.team.equals(selectedCountryFilter, ignoreCase = true))
        }

        for (player in visiblePlayers) {
            val row = inflater.inflate(R.layout.item_player_row, container, false)
            row.findViewById<TextView>(R.id.tvPlayerName).text = player.name
            val lineupTag = when {
                player.isPlayingXI -> " • PLAYING XI ✓"
                match.lineupAnnounced -> " • NOT IN XI"
                else -> ""
            }
            val tvMeta = row.findViewById<TextView>(R.id.tvPlayerMeta)
            tvMeta.text = "${player.team} • Sel ${player.selectedBy}$lineupTag"
            if (player.isPlayingXI) {
                tvMeta.setTextColor(ContextCompat.getColor(this, R.color.wcc_green))
            }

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
                    player.isCaptain = false
                    player.isViceCaptain = false
                }
                updateHeader()
                renderPlayers()
            }
            container.addView(row)
        }
    }
}
