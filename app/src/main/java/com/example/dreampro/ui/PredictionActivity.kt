package com.example.dreampro.ui
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.dreampro.R
import com.example.dreampro.models.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class PredictionActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_prediction)
        val matchId = intent.getStringExtra("MATCH_ID") ?: "IND_VS_AUS_2026"
        findViewById<RadioButton>(R.id.rbTeamA).text = intent.getStringExtra("TEAM_A") ?: "IND"
        findViewById<RadioButton>(R.id.rbTeamB).text = intent.getStringExtra("TEAM_B") ?: "AUS"
        findViewById<Button>(R.id.btnLockPrediction).setOnClickListener {
            val cid = findViewById<RadioGroup>(R.id.rgTeamWinner).checkedRadioButtonId
            if (cid == -1) { Toast.makeText(this, "Winner chunein", Toast.LENGTH_SHORT).show(); return@setOnClickListener }
            val winner = findViewById<RadioButton>(cid).text.toString()
            val uid = FirebaseAuth.getInstance().currentUser?.uid ?: "guest"
            val capId = intent.getStringExtra("CAPTAIN_ID") ?: ""
            val pred = PlayerPrediction(capId, "Captain", findViewById<EditText>(R.id.etPlayerRuns).text.toString().toIntOrNull() ?: 0, findViewById<EditText>(R.id.etPlayerFours).text.toString().toIntOrNull() ?: 0, findViewById<EditText>(R.id.etPlayerSixes).text.toString().toIntOrNull() ?: 0)
            val ref = FirebaseFirestore.getInstance().collection("predictions").document()
            val entry = UserMatchEntry(ref.id, uid, "WCC_${uid.take(5)}", matchId, intent.getStringArrayListExtra("SELECTED_PLAYERS") ?: arrayListOf(), capId, intent.getStringExtra("VICE_CAPTAIN_ID") ?: "", winner, listOf(pred))
            ref.set(entry).addOnSuccessListener { startActivity(Intent(this, LeaderboardActivity::class.java).apply { putExtra("MATCH_ID", matchId) }); finish() }
        }
    }
}
