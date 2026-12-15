package com.example.dreampro

import android.app.AlertDialog
import android.view.LayoutInflater
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

object WccMasterRouter {

    fun openStadiumScreen(activity: ComponentActivity, layoutName: String, activeTabId: String = "navHome") {
        val resId = activity.resources.getIdentifier(layoutName, "layout", activity.packageName)
        if (resId == 0) {
            Toast.makeText(activity, "Layout $layoutName not found", Toast.LENGTH_SHORT).show()
            return
        }

        val root = LayoutInflater.from(activity).inflate(resId, null)
        activity.setContentView(root)

        WccUiPolishManager.highlightBottomTab(activity, activeTabId)
        WccLiveDataBinder.bindLiveUserAndWallet(activity)
        StadiumHomeUiBinder.bindIfPresent(activity)

        if (layoutName == "activity_wcc_user_profile") {
            UserProfileManager.bindProfileScreen(activity)
        }
        if (layoutName == "activity_wcc_admin_panel") {
            bindAdminScreenActions(activity)
        }

        bindGlobalNavigation(activity, layoutName)
    }

    private fun id(activity: ComponentActivity, name: String): Int =
        activity.resources.getIdentifier(name, "id", activity.packageName)

    private fun bindGlobalNavigation(activity: ComponentActivity, currentLayout: String) {
        // Bottom Tabs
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

        // Top Bar & Action Buttons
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

        // Top Menu -> Quick Switcher including Admin Panel (admin@wcc.in)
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
                            if (AdminOperationsManager.isAdminSession()) {
                                openStadiumScreen(activity, "activity_wcc_admin_panel", "navHome")
                            } else {
                                Toast.makeText(activity, "Admin access sirf admin@wcc.in ke liye hai.", Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                }
                .show()
        }

        // Back arrows on sub-screens return to Stadium Home
        val backIds = listOf("tvContestBack", "tvTeamBack", "tvWalletBack", "tvLeaderboardBack", "tvProfileBack")
        for (bId in backIds) {
            activity.findViewById<TextView?>(id(activity, bId))?.setOnClickListener {
                if (currentLayout != "activity_wcc_stadium_home") {
                    openStadiumScreen(activity, "activity_wcc_stadium_home", "navHome")
                }
            }
        }

        // Top Logout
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
                    AdminOperationsManager.logAdminAction("PUBLISH_MATCH", it.id, "$teams ($fmt)")
                    Toast.makeText(activity, "Match '$teams' published live!", Toast.LENGTH_SHORT).show()
                }
                .addOnFailureListener { e ->
                    Toast.makeText(activity, "Publish failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
        }
    }
}
