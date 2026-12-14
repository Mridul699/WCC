package com.example.dreampro

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class LoginActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private var isRegisterMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        auth.currentUser?.let { user ->
            if (user.email == "admin@wcc.in") {
                startActivity(Intent(this, AdminActivity::class.java))
            } else {
                startActivity(Intent(this, MainActivity::class.java))
            }
            finish()
            return
        }

        val tabLogin = findViewById<TextView>(R.id.tabUserLogin)
        val tabRegister = findViewById<TextView>(R.id.tabUserRegister)
        val tvSubtitle = findViewById<TextView>(R.id.tvAuthSubtitle)
        val etName = findViewById<EditText>(R.id.etPlayerName)
        val etEmail = findViewById<EditText>(R.id.etEmail)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnSubmit = findViewById<Button>(R.id.btnUserSubmit)

        tabLogin.setOnClickListener {
            isRegisterMode = false
            tabLogin.setTextColor(ContextCompat.getColor(this, R.color.wcc_red))
            tabRegister.setTextColor(ContextCompat.getColor(this, R.color.wcc_text_secondary))
            etName.visibility = View.GONE
            tvSubtitle.text = "Login to manage up to 10 teams per Mega Contest"
            btnSubmit.text = "LOGIN TO PLAY"
        }

        tabRegister.setOnClickListener {
            isRegisterMode = true
            tabRegister.setTextColor(ContextCompat.getColor(this, R.color.wcc_red))
            tabLogin.setTextColor(ContextCompat.getColor(this, R.color.wcc_text_secondary))
            etName.visibility = View.VISIBLE
            tvSubtitle.text = "Register now & get ₹100 Welcome Bonus instantly!"
            btnSubmit.text = "CREATE PLAYER ACCOUNT"
        }

        findViewById<TextView>(R.id.btnGoAdminLogin).setOnClickListener {
            startActivity(Intent(this, AdminLoginActivity::class.java))
        }

        btnSubmit.setOnClickListener {
            val email = etEmail.text.toString().trim().lowercase()
            val pass = etPassword.text.toString().trim()
            val displayName = etName.text.toString().trim()

            if (email == "admin@wcc.in") {
                Toast.makeText(this, "Use ADMIN PORTAL LOGIN below for admin account!", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            if (email.isEmpty() || pass.length < 6) {
                Toast.makeText(this, "Enter valid email & 6+ char password", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            btnSubmit.isEnabled = false
            if (isRegisterMode) {
                auth.createUserWithEmailAndPassword(email, pass)
                    .addOnSuccessListener { res ->
                        val name = displayName.ifEmpty { email.substringBefore("@").uppercase() }
                        setupPlayerProfile(res.user!!.uid, email, name)
                    }
                    .addOnFailureListener { err ->
                        btnSubmit.isEnabled = true
                        Toast.makeText(this, err.message ?: "Registration failed", Toast.LENGTH_LONG).show()
                    }
            } else {
                auth.signInWithEmailAndPassword(email, pass)
                    .addOnSuccessListener { res ->
                        val name = email.substringBefore("@").uppercase()
                        setupPlayerProfile(res.user!!.uid, email, name)
                    }
                    .addOnFailureListener { err ->
                        btnSubmit.isEnabled = true
                        Toast.makeText(this, "Login failed: ${err.message}. Tap NEW REGISTER if new.", Toast.LENGTH_LONG).show()
                    }
            }
        }
    }

    private fun setupPlayerProfile(uid: String, email: String, name: String) {
        val userRef = db.collection("users").document(uid)
        userRef.get().addOnSuccessListener { snap ->
            if (!snap.exists()) {
                userRef.set(
                    mapOf(
                        "email" to email,
                        "displayName" to name,
                        "wallet" to 100L,
                        "kycStatus" to "NOT SUBMITTED",
                        "role" to "PLAYER"
                    )
                )
            }
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }.addOnFailureListener {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }
}
