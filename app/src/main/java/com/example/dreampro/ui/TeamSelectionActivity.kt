package com.example.dreampro.ui
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.*
import com.example.dreampro.R
import com.example.dreampro.models.Player

class TeamSelectionActivity : AppCompatActivity() {
    private val selectedIds = mutableSetOf<String>()
    private var captainId = ""
    private var viceCaptainId = ""
    private var credits = 100.0
    private val squad = listOf(
        Player("p1", "Rishabh Pant", "IND", "WK", 8.5), Player("p2", "Josh Inglis", "AUS", "WK", 8.0),
        Player("p3", "Rohit Sharma", "IND", "BAT", 9.5), Player("p4", "Virat Kohli", "IND", "BAT", 10.0),
        Player("p5", "Suryakumar Yadav", "IND", "BAT", 9.0), Player("p6", "Travis Head", "AUS", "BAT", 9.5),
        Player("p7", "Steve Smith", "AUS", "BAT", 8.5), Player("p8", "Hardik Pandya", "IND", "AR", 9.0),
        Player("p9", "Axar Patel", "IND", "AR", 8.5), Player("p10", "Glenn Maxwell", "AUS", "AR", 9.0),
        Player("p11", "Jasprit Bumrah", "IND", "BOWL", 9.5), Player("p12", "Arshdeep Singh", "IND", "BOWL", 8.5),
        Player("p13", "Pat Cummins", "AUS", "BOWL", 9.0), Player("p14", "Mitchell Starc", "AUS", "BOWL", 8.5)
    )
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_team_selection)
        val matchId = intent.getStringExtra("MATCH_ID") ?: "IND_VS_AUS_2026"
        val teamA = intent.getStringExtra("TEAM_A") ?: "IND"
        val teamB = intent.getStringExtra("TEAM_B") ?: "AUS"
        val tvCount = findViewById<TextView>(R.id.tvSelectedCount)
        val tvCredits = findViewById<TextView>(R.id.tvCreditsLeft)
        val rv = findViewById<RecyclerView>(R.id.rvPlayers)
        var currentList = squad.filter { it.role == "WK" }
        rv.layoutManager = LinearLayoutManager(this)
        val adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            override fun onCreateViewHolder(p: ViewGroup, t: Int) = object : RecyclerView.ViewHolder(LayoutInflater.from(p.context).inflate(R.layout.item_player, p, false)) {}
            override fun getItemCount() = currentList.size
            override fun onBindViewHolder(h: RecyclerView.ViewHolder, pos: Int) {
                val p = currentList[pos]
                h.itemView.findViewById<TextView>(R.id.tvPlayerName).text = p.name
                h.itemView.findViewById<TextView>(R.id.tvPlayerMeta).text = "${p.team} • ${p.role}"
                h.itemView.findViewById<TextView>(R.id.tvPlayerCredits).text = "${p.credits} Cr"
                val cb = h.itemView.findViewById<CheckBox>(R.id.cbSelectPlayer)
                val btnC = h.itemView.findViewById<Button>(R.id.btnCaptain)
                val btnVC = h.itemView.findViewById<Button>(R.id.btnViceCaptain)
                val sel = selectedIds.contains(p.id)
                cb.setOnCheckedChangeListener(null); cb.isChecked = sel
                btnC.visibility = if (sel) View.VISIBLE else View.GONE
                btnVC.visibility = if (sel) View.VISIBLE else View.GONE
                btnC.alpha = if (captainId == p.id) 1f else 0.4f
                btnVC.alpha = if (viceCaptainId == p.id) 1f else 0.4f
                cb.setOnCheckedChangeListener { _, checked ->
                    if (checked) {
                        if (selectedIds.size >= 11 || credits < p.credits) { cb.isChecked = false; return@setOnCheckedChangeListener }
                        selectedIds.add(p.id); credits -= p.credits
                    } else {
                        selectedIds.remove(p.id); credits += p.credits
                        if (captainId == p.id) captainId = ""; if (viceCaptainId == p.id) viceCaptainId = ""
                    }
                    tvCount.text = "Players: ${selectedIds.size} / 11"
                    tvCredits.text = "Credits Left: ${"%.1f".format(credits)}"
                    notifyDataSetChanged()
                }
                btnC.setOnClickListener { if (viceCaptainId == p.id) viceCaptainId = ""; captainId = p.id; notifyDataSetChanged() }
                btnVC.setOnClickListener { if (captainId == p.id) captainId = ""; viceCaptainId = p.id; notifyDataSetChanged() }
            }
        }
        rv.adapter = adapter
        mapOf("WK" to R.id.tabWK, "BAT" to R.id.tabBAT, "AR" to R.id.tabAR, "BOWL" to R.id.tabBOWL).forEach { (role, id) ->
            findViewById<Button>(id).setOnClickListener { currentList = squad.filter { it.role == role }; adapter.notifyDataSetChanged() }
        }
        findViewById<Button>(R.id.btnNextToPredictions).setOnClickListener {
            if (selectedIds.size != 11 || captainId.isEmpty() || viceCaptainId.isEmpty()) { Toast.makeText(this, "11 players + C & VC chunein", Toast.LENGTH_SHORT).show(); return@setOnClickListener }
            startActivity(Intent(this, PredictionActivity::class.java).apply { putExtra("MATCH_ID", matchId); putExtra("TEAM_A", teamA); putExtra("TEAM_B", teamB); putStringArrayListExtra("SELECTED_PLAYERS", ArrayList(selectedIds)); putExtra("CAPTAIN_ID", captainId); putExtra("VICE_CAPTAIN_ID", viceCaptainId) })
        }
    }
}
