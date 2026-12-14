package com.example.dreampro

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlin.random.Random

class PrivateContestActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_private_contest)

        val db = FirebaseFirestore.getInstance()
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        val etJoinCode = findViewById<EditText>(R.id.etJoinPrivateCode)
        findViewById<Button>(R.id.btnJoinPrivateCode).setOnClickListener {
            val code = etJoinCode.text.toString().trim().uppercase()
            if (code.length < 4) {
                Toast.makeText(this, "Enter valid invite code", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            db.collection("private_contests").whereEqualTo("code", code).get().addOnSuccessListener { snaps ->
                if (snaps.isEmpty) {
                    Toast.makeText(this, "Invite code $code not found!", Toast.LENGTH_SHORT).show()
                } else {
                    val doc = snaps.documents.first()
                    val name = doc.getString("name") ?: "Friend League"
                    val fee = doc.getLong("entryFee") ?: 30L
                    Toast.makeText(this, "Joined '$name' (Code: $code, Entry: ₹$fee)! Select match in Lobby.", Toast.LENGTH_LONG).show()
                    finish()
                }
            }
        }

        findViewById<Button>(R.id.btnCreatePrivate).setOnClickListener {
            val name = findViewById<EditText>(R.id.etPrivateName).text.toString().trim().ifEmpty { "WCC Friends Cup" }
            val fee = findViewById<EditText>(R.id.etPrivateFee).text.toString().trim().toLongOrNull() ?: 30L
            val spots = findViewById<EditText>(R.id.etPrivateSpots).text.toString().trim().toLongOrNull() ?: 10L
            val inviteCode = "WCC${Random.nextInt(100, 999)}"
            val pool = fee * spots

            val data = mapOf(
                "code" to inviteCode,
                "name" to name,
                "entryFee" to fee,
                "maxSpots" to spots,
                "prizePool" to pool,
                "creatorUid" to uid
            )

            db.collection("private_contests").add(data).addOnSuccessListener {
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(
                        Intent.EXTRA_TEXT,
                        "Join my WCC Private Fantasy League '$name'! Entry: ₹$fee | Prize Pool: ₹$pool. Use Invite Code: $inviteCode"
                    )
                }
                startActivity(Intent.createChooser(share, "Share Private Contest Code"))
            }
        }

        db.collection("private_contests").addSnapshotListener { snaps, _ ->
            val container = findViewById<LinearLayout>(R.id.privateListContainer)
            container.removeAllViews()
            if (snaps == null) return@addSnapshotListener
            for (d in snaps.documents) {
                val code = d.getString("code") ?: ""
                val name = d.getString("name") ?: ""
                val fee = d.getLong("entryFee") ?: 30L
                val pool = d.getLong("prizePool") ?: 300L
                val row = TextView(this).apply {
                    text = "$name  •  Code: $code\nEntry: ₹$fee  |  Winner Prize Pool: ₹$pool"
                    setBackgroundResource(R.drawable.bg_card)
                    setTextColor(ContextCompat.getColor(context, R.color.wcc_gold))
                    textSize = 13f
                    setPadding(28, 22, 28, 22)
                    val lp = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    lp.bottomMargin = 14
                    layoutParams = lp
                }
                container.addView(row)
            }
        }
    }
}
