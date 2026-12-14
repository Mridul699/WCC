package com.example.dreampro.ui
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.dreampro.R
import com.google.firebase.FirebaseException
import com.google.firebase.auth.*
import com.google.firebase.firestore.FirebaseFirestore
import java.util.concurrent.TimeUnit

class LoginActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    private var verificationId = ""
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        auth = FirebaseAuth.getInstance()
        if (auth.currentUser != null) { startActivity(Intent(this, HomeLobbyActivity::class.java)); finish(); return }
        setContentView(R.layout.activity_login)
        val etName = findViewById<EditText>(R.id.etUserName)
        val etPhone = findViewById<EditText>(R.id.etPhone)
        val etOtp = findViewById<EditText>(R.id.etOtp)
        val btn = findViewById<Button>(R.id.btnSendOtp)
        btn.setOnClickListener {
            val name = etName.text.toString().trim()
            val phone = etPhone.text.toString().trim()
            if (verificationId.isEmpty()) {
                if (name.isEmpty() || phone.length < 10) { Toast.makeText(this, "Sahi details dalein", Toast.LENGTH_SHORT).show(); return@setOnClickListener }
                val fPhone = if (phone.startsWith("+")) phone else "+91$phone"
                val opt = PhoneAuthOptions.newBuilder(auth).setPhoneNumber(fPhone).setTimeout(60L, TimeUnit.SECONDS).setActivity(this)
                    .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                        override fun onVerificationCompleted(c: PhoneAuthCredential) { signIn(c, name) }
                        override fun onVerificationFailed(e: FirebaseException) { Toast.makeText(this@LoginActivity, "${e.message}", Toast.LENGTH_LONG).show() }
                        override fun onCodeSent(v: String, t: PhoneAuthProvider.ForceResendingToken) { verificationId = v; etOtp.visibility = View.VISIBLE; btn.text = "VERIFY OTP" }
                    }).build()
                PhoneAuthProvider.verifyPhoneNumber(opt)
            } else {
                val code = etOtp.text.toString().trim()
                if (code.length == 6) signIn(PhoneAuthProvider.getCredential(verificationId, code), name)
            }
        }
    }
    private fun signIn(cred: PhoneAuthCredential, name: String) {
        auth.signInWithCredential(cred).addOnSuccessListener { res ->
            val uid = res.user?.uid ?: return@addOnSuccessListener
            FirebaseFirestore.getInstance().collection("users").document(uid).set(hashMapOf("userId" to uid, "name" to name, "walletBalance" to 100.0))
            startActivity(Intent(this, HomeLobbyActivity::class.java)); finish()
        }
    }
}
