package com.example.dreampro

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AdminLoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_login)

        val auth = FirebaseAuth.getInstance()
        val db = FirebaseFirestore.getInstance()

        val etEmail = findViewById<EditText>(R.id.etAdminEmail)
        val etPass = findViewById<EditText>(R.id.etAdminPassword)
        val btnSignIn = findViewById<Button>(R.id.btnAdminSignIn)

        findViewById<TextView>(R.id.btnBackToUserLogin).setOnClickListener {
            finish()
        }

        btnSignIn.setOnClickListener {
            val email = etEmail.text.toString().trim().lowercase()
            val pass = etPass.text.toString().trim()

            if (email != "admin@wcc.in") {
                Toast.makeText(this, "Only authorized admin@wcc.in can access Admin Panel!", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            if (pass.length < 6) {
                Toast.makeText(this, "Enter 6+ character Admin password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnSignIn.isEnabled = false
            auth.signInWithEmailAndPassword(email, pass)
                .addOnSuccessListener { openAdminDashboard(db, it.user!!.uid, email) }
                .addOnFailureListener {
                    auth.createUserWithEmailAndPassword(email, pass)
                        .addOnSuccessListener { res -> openAdminDashboard(db, res.user!!.uid, email) }
                        .addOnFailureListener { err ->
                            btnSignIn.isEnabled = true
                            Toast.makeText(this, err.message ?: "Admin auth failed", Toast.LENGTH_LONG).show()
                        }
                }
        }
    }

    private fun openAdminDashboard(db: FirebaseFirestore, uid: String, email: String) {
        db.collection("users").document(uid).set(mapOf("email" to email, "role" to "ADMIN"))
        val intent = Intent(this, AdminActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
