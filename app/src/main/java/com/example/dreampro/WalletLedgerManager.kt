package com.example.dreampro

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object WalletLedgerManager {
    const val DEFAULT_MERCHANT_UPI = "wccfantasy@okicici"

    fun copyUpiId(context: Context, upiId: String = DEFAULT_MERCHANT_UPI) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("WCC UPI ID", upiId))
        Toast.makeText(context, "UPI ID copied: $upiId", Toast.LENGTH_SHORT).show()
    }

    fun recordTransaction(
        type: String,
        title: String,
        amount: Double,
        status: String = "COMPLETED"
    ) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val tx = hashMapOf(
            "userId" to uid,
            "type" to type,
            "title" to title,
            "amount" to amount,
            "status" to status,
            "createdAt" to System.currentTimeMillis()
        )
        FirebaseFirestore.getInstance()
            .collection("users")
            .document(uid)
            .collection("transactions")
            .add(tx)
    }

    fun submitQrUtrDeposit(
        amount: Int,
        utr: String,
        upiId: String = DEFAULT_MERCHANT_UPI,
        onComplete: (Boolean, String) -> Unit
    ) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid
        if (uid == null) {
            onComplete(false, "Please login first")
            return
        }
        if (amount < 10) {
            onComplete(false, "Minimum deposit ₹10")
            return
        }
        if (utr.trim().length < 6) {
            onComplete(false, "Enter valid 12-digit UTR / Ref ID")
            return
        }

        val req = hashMapOf(
            "userId" to uid,
            "upiId" to upiId,
            "amount" to amount,
            "utr" to utr.trim(),
            "status" to "PENDING",
            "createdAt" to System.currentTimeMillis()
        )
        FirebaseFirestore.getInstance()
            .collection("deposit_requests")
            .add(req)
            .addOnSuccessListener {
                recordTransaction("DEPOSIT", "UPI QR Deposit (UTR: ${utr.trim()})", amount.toDouble(), "PENDING")
                onComplete(true, "UTR submitted! Admin verification ke baad ₹$amount add hoga.")
            }
            .addOnFailureListener { e ->
                onComplete(false, e.message ?: "Failed to submit deposit request")
            }
    }
}
