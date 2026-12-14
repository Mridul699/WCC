package com.wcc.fantasy

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class LoginActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        if (auth.currentUser != null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)

        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim().lowercase()
            val pass = etPassword.text.toString().trim()
            if (email.isEmpty() || pass.length < 6) {
                Toast.makeText(this, "Enter valid email & 6+ char password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            btnLogin.isEnabled = false
            auth.signInWithEmailAndPassword(email, pass)
                .addOnSuccessListener { onUserAuthenticated(it.user!!.uid, email) }
                .addOnFailureListener {
                    auth.createUserWithEmailAndPassword(email, pass)
                        .addOnSuccessListener { res -> onUserAuthenticated(res.user!!.uid, email) }
                        .addOnFailureListener { err ->
                            btnLogin.isEnabled = true
                            Toast.makeText(this, err.message ?: "Login error", Toast.LENGTH_LONG).show()
                        }
                }
        }
    }

    private fun onUserAuthenticated(uid: String, email: String) {
        val isAdmin = email == "admin@wcc.in"
        val userRef = db.collection("users").document(uid)
        userRef.get().addOnSuccessListener { snap ->
            if (!snap.exists()) {
                userRef.set(mapOf("email" to email, "wallet" to 100L, "isAdmin" to isAdmin))
            }
            seedInitialMatchIfEmpty {
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
        }.addOnFailureListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }

    private fun seedInitialMatchIfEmpty(done: () -> Unit) {
        db.collection("matches").limit(1).get().addOnSuccessListener { snap ->
            if (snap.isEmpty) {
                val m1 = mapOf(
                    "series" to "ICC Champions Trophy",
                    "teamA" to "IND",
                    "teamB" to "AUS",
                    "startTime" to "Today, 7:30 PM",
                    "entryFee" to 30,
                    "maxSpots" to 3000000L,
                    "joinedSpots" to 0L,
                    "baseFirstPrize" to 10000000L,
                    "baseSecondPrize" to 4500000L,
                    "baseThirdPrize" to 1000000L,
                    "status" to "UPCOMING",
                    "prizesDistributed" to false
                )
                db.collection("matches").add(m1).addOnCompleteListener { done() }
            } else {
                done()
            }
        }.addOnFailureListener { done() }
    }
}
