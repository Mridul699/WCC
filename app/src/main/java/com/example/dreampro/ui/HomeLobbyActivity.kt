package com.example.dreampro.ui
import android.content.Intent
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.*
import com.example.dreampro.R
import com.example.dreampro.models.MatchItem

class HomeLobbyActivity : AppCompatActivity() {
    private val matches = listOf(
        MatchItem("IND_VS_AUS_2026", "BORDER-GAVASKAR T20", "IND", "AUS", "UPCOMING", "₹25 Lakhs"),
        MatchItem("IND_VS_ENG_2026", "CHAMPIONS CUP", "IND", "ENG", "LIVE", "₹50 Lakhs"),
        MatchItem("MI_VS_CSK_2026", "INDIAN T20 LEAGUE", "MI", "CSK", "UPCOMING", "₹1 Crore")
    )
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home_lobby)
        val rv = findViewById<RecyclerView>(R.id.rvMatches)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            override fun onCreateViewHolder(p: ViewGroup, t: Int) = object : RecyclerView.ViewHolder(LayoutInflater.from(p.context).inflate(R.layout.item_match_card, p, false)) {}
            override fun getItemCount() = matches.size
            override fun onBindViewHolder(h: RecyclerView.ViewHolder, pos: Int) {
                val m = matches[pos]
                h.itemView.findViewById<TextView>(R.id.tvSeries).text = m.seriesName
                h.itemView.findViewById<TextView>(R.id.tvTeamA).text = m.teamA
                h.itemView.findViewById<TextView>(R.id.tvTeamB).text = m.teamB
                h.itemView.findViewById<TextView>(R.id.tvMatchStatus).text = m.status
                h.itemView.findViewById<TextView>(R.id.tvPrizePool).text = "MEGA PRIZE: ${m.prizePool}"
                h.itemView.setOnClickListener { startActivity(Intent(this@HomeLobbyActivity, TeamSelectionActivity::class.java).apply { putExtra("MATCH_ID", m.matchId); putExtra("TEAM_A", m.teamA); putExtra("TEAM_B", m.teamB) }) }
                h.itemView.findViewById<Button>(R.id.btnLeaderboard).setOnClickListener { startActivity(Intent(this@HomeLobbyActivity, LeaderboardActivity::class.java).apply { putExtra("MATCH_ID", m.matchId) }) }
            }
        }
    }
}
