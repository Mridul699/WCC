package com.example.dreampro

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Color
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query

object WccMasterRouter {

    private fun isCurrentUserAdmin(): Boolean {
        val email = FirebaseAuth.getInstance().currentUser?.email?.trim()?.lowercase()
        return email == "admin@wcc.in"
    }

    private fun logAdminAudit(actionType: String, targetId: String, details: String) {
        val adminEmail = FirebaseAuth.getInstance().currentUser?.email ?: "admin@wcc.in"
        val entry = hashMapOf(
            "adminEmail" to adminEmail,
            "actionType" to actionType,
            "targetId" to targetId,
            "details" to details,
            "createdAt" to System.currentTimeMillis()
        )
        FirebaseFirestore.getInstance().collection("admin_audit_logs").add(entry)
    }

    private fun highlightTabsFallback(activity: Activity, activeTabId: String) {
        val tabs = listOf("navHome", "navMyContests", "navAddCash", "navLeaderboard", "navMoreProfile")
        for (name in tabs) {
            val resId = activity.resources.getIdentifier(name, "id", activity.packageName)
            val tv = activity.findViewById<TextView?>(resId) ?: continue
            tv.setTextColor(
                if (name == activeTabId) Color.parseColor("#FCE08B")
                else Color.parseColor("#94A3B8")
            )
        }
    }

    private fun bindLiveWalletFallback(activity: Activity) {
        val db = FirebaseFirestore.getInstance()
        val user = FirebaseAuth.getInstance().currentUser ?: return

        fun id(name: String): Int =
            activity.resources.getIdentifier(name, "id", activity.packageName)

        val walletChip = activity.findViewById<TextView?>(id("tvWalletChip"))
        val totalBalanceTv = activity.findViewById<TextView?>(id("tvTotalWalletBalance"))
        val contestWalletTv = activity.findViewById<TextView?>(id("tvContestWalletBalance"))
        val adminEmailTv = activity.findViewById<TextView?>(id("tvAdminLoggedInEmail"))
        val recentTxTv = activity.findViewById<TextView?>(id("tvRecentTransactions"))

        adminEmailTv?.text = "Logged in as ${user.email ?: "admin@wcc.in"}"

        db.collection("users").document(user.uid)
            .addSnapshotListener { snap, err ->
                if (err != null || snap == null || !snap.exists()) return@addSnapshotListener
                val bal = snap.getDouble("balance")
                    ?: snap.getDouble("walletBalance")
                    ?: (snap.getLong("balance")?.toDouble() ?: 0.0)
                walletChip?.text = "₹${bal.toInt()} +"
                totalBalanceTv?.text = "Total Balance: ₹${String.format("%.2f", bal)}"
                contestWalletTv?.text = "Wallet: ₹${bal.toInt()}"
            }

        if (recentTxTv != null) {
            db.collection("users").document(user.uid)
                .collection("transactions")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(10)
                .addSnapshotListener { snaps, err ->
                    if (err != null || snaps == null || snaps.isEmpty) return@addSnapshotListener
                    recentTxTv.text = snaps.documents.joinToString("\n") { d ->
                        val title = d.getString("title") ?: (d.getString("type") ?: "Transaction")
                        val amt = d.getDouble("amount") ?: (d.getLong("amount")?.toDouble() ?: 0.0)
                        val st = d.getString("status") ?: "COMPLETED"
                        "• $title ($st) — ₹${String.format("%.0f", amt)}"
                    }
                }
        }
    }

    private fun invokeIfAvailable(className: String, methodName: String, arg: Any) {
        try {
            val clazz = Class.forName("com.example.dreampro.$className")
            val instance = clazz.getField("INSTANCE").get(null)
            val method = clazz.methods.firstOrNull { it.name == methodName && it.parameterTypes.size == 1 }
            method?.invoke(instance, arg)
        } catch (_: Throwable) {
        }
    }

    fun openStadiumScreen(activity: ComponentActivity, layoutName: String, activeTabId: String = "navHome") {
        val resId = activity.resources.getIdentifier(layoutName, "layout", activity.packageName)
        if (resId == 0) {
            Toast.makeText(activity, "Layout $layoutName not found", Toast.LENGTH_SHORT).show()
            return
        }

        val root = LayoutInflater.from(activity).inflate(resId, null)
        activity.setContentView(root)

        highlightTabsFallback(activity, activeTabId)
        invokeIfAvailable("WccUiPolishManager", "highlightBottomTab", activeTabId)

        bindLiveWalletFallback(activity)
        invokeIfAvailable("WccLiveDataBinder", "bindLiveUserAndWallet", activity)
        invokeIfAvailable("StadiumHomeUiBinder", "bindIfPresent", activity)

        if (layoutName == "activity_wcc_user_profile") {
            invokeIfAvailable("UserProfileManager", "bindProfileScreen", activity)
        }
        if (layoutName == "activity_wcc_admin_panel") {
            bindAdminScreenActions(activity)
        }

        bindGlobalNavigation(activity, layoutName)
    }

    private fun id(activity: ComponentActivity, name: String): Int =
        activity.resources.getIdentifier(name, "id", activity.packageName)

    private fun bindGlobalNavigation(activity: ComponentActivity, currentLayout: String) {
        activity.findViewById<TextView?>(id(activity, "navHome"))?.setOnClickListener {
            openStadiumScreen(activity, "activity_wcc_stadium_home", "navHome")
        }
        activity.findViewById<TextView?>(id(activity, "navMyContests"))?.setOnClickListener {
            openStadiumScreen(activity, "activity_wcc_contests", "navMyContests")
        }
        activity.findViewById<TextView?>(id(activity, "navAddCash"))?.setOnClickListener {
            openStadiumScreen(activity, "activity_wcc_wallet", "navAddCash")
        }
        activity.findViewById<TextView?>(id(activity, "navLeaderboard"))?.setOnClickListener {
            openStadiumScreen(activity, "activity_wcc_leaderboard", "navLeaderboard")
        }
        activity.findViewById<TextView?>(id(activity, "navMoreProfile"))?.setOnClickListener {
            openStadiumScreen(activity, "activity_wcc_user_profile", "navMoreProfile")
        }

        activity.findViewById<TextView?>(id(activity, "tvWalletChip"))?.setOnClickListener {
            openStadiumScreen(activity, "activity_wcc_wallet", "navAddCash")
        }
        activity.findViewById<TextView?>(id(activity, "btnMyTeamsJoin"))?.setOnClickListener {
            openStadiumScreen(activity, "activity_wcc_contests", "navMyContests")
        }
        activity.findViewById<Button?>(id(activity, "btnJoinMegaContest"))?.setOnClickListener {
            openStadiumScreen(activity, "activity_wcc_create_team", "navMyContests")
        }
        activity.findViewById<Button?>(id(activity, "btnJoinH2h"))?.setOnClickListener {
            openStadiumScreen(activity, "activity_wcc_create_team", "navMyContests")
        }
        activity.findViewById<Button?>(id(activity, "btnJoinWta"))?.setOnClickListener {
            openStadiumScreen(activity, "activity_wcc_create_team", "navMyContests")
        }
        activity.findViewById<Button?>(id(activity, "btnContinueSaveTeam"))?.setOnClickListener {
            Toast.makeText(activity, "Team Saved! Opening Live Leaderboard...", Toast.LENGTH_SHORT).show()
            openStadiumScreen(activity, "activity_wcc_leaderboard", "navLeaderboard")
        }

        activity.findViewById<TextView?>(id(activity, "btnTopMenu"))?.setOnClickListener {
            val options = arrayOf(
                "Stadium Home",
                "Contests (MI vs CSK)",
                "Create Team (Pitch XI)",
                "Wallet & QR Deposit",
                "Live Leaderboard",
                "User Profile & KYC",
                "Admin Panel (admin@wcc.in)"
            )
            AlertDialog.Builder(activity)
                .setTitle("WCC Quick Navigation")
                .setItems(options) { _, which ->
                    when (which) {
                        0 -> openStadiumScreen(activity, "activity_wcc_stadium_home", "navHome")
                        1 -> openStadiumScreen(activity, "activity_wcc_contests", "navMyContests")
                        2 -> openStadiumScreen(activity, "activity_wcc_create_team", "navMyContests")
                        3 -> openStadiumScreen(activity, "activity_wcc_wallet", "navAddCash")
                        4 -> openStadiumScreen(activity, "activity_wcc_leaderboard", "navLeaderboard")
                        5 -> openStadiumScreen(activity, "activity_wcc_user_profile", "navMoreProfile")
                        6 -> {
                            if (isCurrentUserAdmin()) {
                                openStadiumScreen(activity, "activity_wcc_admin_panel", "navHome")
                            } else {
                                Toast.makeText(activity, "Admin access sirf admin@wcc.in ke liye hai.", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                }
                .show()
        }

        val backIds = listOf("tvContestBack", "tvTeamBack", "tvWalletBack", "tvLeaderboardBack", "tvProfileBack")
        for (bId in backIds) {
            activity.findViewById<TextView?>(id(activity, bId))?.setOnClickListener {
                if (currentLayout != "activity_wcc_stadium_home") {
                    openStadiumScreen(activity, "activity_wcc_stadium_home", "navHome")
                }
            }
        }

        activity.findViewById<TextView?>(id(activity, "btnTopLogout"))?.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            Toast.makeText(activity, "Logged out", Toast.LENGTH_SHORT).show()
        }
    }

    private fun bindAdminScreenActions(activity: ComponentActivity) {
        activity.findViewById<Button?>(id(activity, "btnAdminLogout"))?.setOnClickListener {
            FirebaseAuth.getInstance().signOut()
            openStadiumScreen(activity, "activity_wcc_stadium_home", "navHome")
        }

        activity.findViewById<Button?>(id(activity, "btnPublishMatchToApp"))?.setOnClickListener {
            if (!isCurrentUserAdmin()) {
                Toast.makeText(activity, "Sirf admin@wcc.in hi match publish kar sakta hai.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val teams = activity.findViewById<EditText?>(id(activity, "etAdminMatchTeams"))?.text?.toString()?.trim().orEmpty()
            val fmt = activity.findViewById<EditText?>(id(activity, "etAdminMatchFormat"))?.text?.toString()?.trim().orEmpty()
            val timeStr = activity.findViewById<EditText?>(id(activity, "etAdminMatchTime"))?.text?.toString()?.trim().orEmpty()

            if (teams.isBlank()) {
                Toast.makeText(activity, "Teams enter karein (e.g. MI vs CSK)", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val matchDoc = hashMapOf(
                "title" to teams,
                "format" to fmt.ifEmpty { "T20 / IPL" },
                "startTimeText" to timeStr.ifEmpty { "7:30 PM" },
                "status" to "UPCOMING",
                "createdAt" to System.currentTimeMillis()
            )
            FirebaseFirestore.getInstance().collection("matches").add(matchDoc)
                .addOnSuccessListener {
                    logAdminAudit("PUBLISH_MATCH", it.id, "$teams ($fmt)")
                    Toast.makeText(activity, "Match '$teams' published live!", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(activity, "Publish failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }
}
