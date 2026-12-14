package com.example.dreampro.ui
import android.os.Bundle
import android.view.*
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.*
import com.example.dreampro.R
import com.example.dreampro.models.UserMatchEntry
import com.google.firebase.firestore.*

class LeaderboardActivity : AppCompatActivity() {
    private val list = mutableListOf<UserMatchEntry>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_leaderboard)
        val rv = findViewById<RecyclerView>(R.id.rvLeaderboard)
        rv.layoutManager = LinearLayoutManager(this)
        val adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            override fun onCreateViewHolder(p: ViewGroup, t: Int) = object : RecyclerView.ViewHolder(LayoutInflater.from(p.context).inflate(R.layout.item_leaderboard, p, false)) {}
            override fun getItemCount() = list.size
            override fun onBindViewHolder(h: RecyclerView.ViewHolder, pos: Int) {
                val item = list[pos]
                h.itemView.findViewById<TextView>(R.id.tvRank).text = "#${pos + 1}"
                h.itemView.findViewById<TextView>(R.id.tvUserName).text = item.userName
                h.itemView.findViewById<TextView>(R.id.tvWinnerPick).text = "Win Pick: ${item.predictedWinnerTeam}"
                h.itemView.findViewById<TextView>(R.id.tvTotalPoints).text = "${item.totalPointsEarned} Pts"
            }
        }
        rv.adapter = adapter
        FirebaseFirestore.getInstance().collection("predictions").whereEqualTo("matchId", intent.getStringExtra("MATCH_ID") ?: "IND_VS_AUS_2026").orderBy("totalPointsEarned", Query.Direction.DESCENDING).addSnapshotListener { s, _ ->
            if (s != null) { list.clear(); s.documents.forEach { d -> d.toObject(UserMatchEntry::class.java)?.let { list.add(it) } }; adapter.notifyDataSetChanged() }
        }
    }
}
