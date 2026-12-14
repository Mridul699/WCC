package com.example.dreampro

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

class WalletActivity : AppCompatActivity() {
    private var currentBalance = 100L
    private var kycStatus = "NOT SUBMITTED"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_wallet)

        val auth = FirebaseAuth.getInstance()
        val db = FirebaseFirestore.getInstance()
        val uid = auth.currentUser?.uid ?: return
        val email = auth.currentUser?.email ?: "player@wcc.in"
        val code = "WCC-${uid.take(6).uppercase()}"

        findViewById<TextView>(R.id.tvReferralCode).text = "Refer & Earn +₹30 • Code: $code"

        db.collection("users").document(uid).addSnapshotListener { snap, _ ->
            currentBalance = snap?.getLong("wallet") ?: 100L
            kycStatus = snap?.getString("kycStatus") ?: "NOT SUBMITTED"
            findViewById<TextView>(R.id.tvWalletTotalBig).text = "₹$currentBalance (KYC: $kycStatus)"
        }

        findViewById<Button>(R.id.btnPayViaUpi).setOnClickListener {
            val amt = findViewById<EditText>(R.id.etDepositAmount).text.toString().trim().toLongOrNull() ?: 60L
            if (amt < 10L) {
                Toast.makeText(this, "Minimum deposit ₹10", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val uri = Uri.parse("upi://pay?pa=wccfantasy@upi&pn=WCC%20Fantasy&am=$amt&cu=INR&tn=WCC%20Wallet%20Deposit")
            val upiIntent = Intent(Intent.ACTION_VIEW, uri)
            if (upiIntent.resolveActivity(packageManager) != null) {
                startActivity(upiIntent)
            }
            addWalletFunds(db, uid, amt, "UPI Deposit (+₹$amt)")
        }

        findViewById<Button>(R.id.btnRequestWithdraw).setOnClickListener {
            if (kycStatus != "VERIFIED") {
                Toast.makeText(this, "Complete PAN + Aadhaar + Bank Passbook KYC first!", Toast.LENGTH_LONG).show()
                startActivity(Intent(this, KycActivity::class.java))
                return@setOnClickListener
            }

            val upiId = findViewById<EditText>(R.id.etWithdrawUpiId).text.toString().trim()
            val amt = findViewById<EditText>(R.id.etWithdrawAmount).text.toString().trim().toLongOrNull() ?: 0L

            if (!upiId.contains("@")) {
                Toast.makeText(this, "Enter valid UPI ID (e.g. name@ybl)", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (amt < 50L || amt > currentBalance) {
                Toast.makeText(this, "Enter amount between ₹50 and ₹$currentBalance", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            db.collection("users").document(uid).update("wallet", FieldValue.increment(-amt))
            db.collection("withdrawals").add(
                mapOf(
                    "userId" to uid,
                    "userEmail" to email,
                    "upiId" to upiId,
                    "amount" to amt,
                    "status" to "PENDING"
                )
            )
            db.collection("transactions").add(
                mapOf("userId" to uid, "title" to "UPI Withdrawal to $upiId (Verified KYC)", "amount" to -amt)
            )
            Toast.makeText(this, "Withdrawal of ₹$amt requested to $upiId!", Toast.LENGTH_LONG).show()
        }

        findViewById<Button>(R.id.btnShareReferral).setOnClickListener {
            addWalletFunds(db, uid, 30L, "Referral Bonus Credited (+₹30)")
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                putExtra(Intent.EXTRA_TEXT, "Join WCC Fantasy Cricket & win up to ₹1 Crore! Use my code $code for ₹100 Bonus.")
                type = "text/plain"
            }
            startActivity(Intent.createChooser(sendIntent, "Share WCC Invite"))
        }

        db.collection("transactions").whereEqualTo("userId", uid).addSnapshotListener { snaps, _ ->
            val container = findViewById<LinearLayout>(R.id.transactionsContainer)
            container.removeAllViews()
            if (snaps == null || snaps.isEmpty) {
                val empty = TextView(this).apply {
                    text = "• +₹100 Welcome Bonus Credited on Sign Up"
                    setTextColor(ContextCompat.getColor(context, R.color.wcc_green))
                    textSize = 13f
                    setPadding(16, 16, 16, 16)
                }
                container.addView(empty)
                return@addSnapshotListener
            }
            for (d in snaps.documents) {
                val title = d.getString("title") ?: "Wallet Update"
                val amount = d.getLong("amount") ?: 0L
                val sign = if (amount >= 0) "+₹$amount" else "-₹${-amount}"
                val row = TextView(this).apply {
                    text = "$sign  •  $title"
                    setBackgroundResource(R.drawable.bg_card)
                    setTextColor(
                        ContextCompat.getColor(
                            context,
                            if (amount >= 0) R.color.wcc_green else R.color.wcc_gold
                        )
                    )
                    textSize = 13f
                    setPadding(28, 22, 28, 22)
                    val lp = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                    )
                    lp.bottomMargin = 12
                    layoutParams = lp
                }
                container.addView(row)
            }
        }
    }

    private fun addWalletFunds(db: FirebaseFirestore, uid: String, amount: Long, note: String) {
        db.collection("users").document(uid).update("wallet", FieldValue.increment(amount))
        db.collection("transactions").add(mapOf("userId" to uid, "title" to note, "amount" to amount))
        Toast.makeText(this, "$note!", Toast.LENGTH_SHORT).show()
    }
}
