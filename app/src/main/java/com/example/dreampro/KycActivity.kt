package com.example.dreampro

import android.Manifest
import android.app.AlertDialog
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.util.Base64
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class KycActivity : AppCompatActivity() {

    private var activeDocType = "PAN"
    private var panUploaded = false
    private var aadhaarUploaded = false
    private var passbookUploaded = false
    private var panPreview = ""
    private var aadhaarPreview = ""
    private var passbookPreview = ""

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        updatePermissionStatusText()
    }

    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            encodeAndMarkUploaded(uri)
        }
    }

    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            markDocComplete("CAPTURED_CAMERA_${System.currentTimeMillis()}")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kyc)

        val auth = FirebaseAuth.getInstance()
        val db = FirebaseFirestore.getInstance()
        val uid = auth.currentUser?.uid ?: return
        val email = auth.currentUser?.email ?: "player@wcc.in"

        updatePermissionStatusText()

        db.collection("users").document(uid).addSnapshotListener { snap, _ ->
            val kycStatus = snap?.getString("kycStatus") ?: "NOT SUBMITTED"
            val tvBadge = findViewById<TextView>(R.id.tvKycStatusBadge)
            tvBadge.text = "KYC Status: $kycStatus"
            tvBadge.setTextColor(
                ContextCompat.getColor(
                    this,
                    when (kycStatus) {
                        "VERIFIED" -> R.color.wcc_green
                        "PENDING" -> R.color.wcc_gold
                        else -> R.color.wcc_red
                    }
                )
            )
        }

        findViewById<Button>(R.id.btnGrantPermissions).setOnClickListener {
            requestAllKycPermissions()
        }

        findViewById<Button>(R.id.btnUploadPanPhoto).setOnClickListener {
            activeDocType = "PAN"
            openCaptureOrGalleryPicker("PAN Card Photo")
        }

        findViewById<Button>(R.id.btnUploadAadhaarPhoto).setOnClickListener {
            activeDocType = "AADHAAR"
            openCaptureOrGalleryPicker("Aadhaar Card Photo")
        }

        findViewById<Button>(R.id.btnUploadPassbookPhoto).setOnClickListener {
            activeDocType = "PASSBOOK"
            openCaptureOrGalleryPicker("Bank Passbook Photo")
        }

        findViewById<Button>(R.id.btnSubmitKyc).setOnClickListener {
            if (!hasAllPermissions()) {
                Toast.makeText(this, "Please allow Camera, Storage & Location permissions first!", Toast.LENGTH_LONG).show()
                requestAllKycPermissions()
                return@setOnClickListener
            }

            val fullName = findViewById<EditText>(R.id.etKycFullName).text.toString().trim()
            val panNum = findViewById<EditText>(R.id.etKycPanNumber).text.toString().trim().uppercase()

            if (fullName.isEmpty() || panNum.length < 10) {
                Toast.makeText(this, "Enter valid Full Name and 10-char PAN Number", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (!panUploaded || !aadhaarUploaded || !passbookUploaded) {
                Toast.makeText(this, "Upload all 3 photos: PAN, Aadhaar, and Bank Passbook!", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val kycPayload = mapOf(
                "userId" to uid,
                "userEmail" to email,
                "fullName" to fullName,
                "panNumber" to panNum,
                "panPhotoRef" to panPreview,
                "aadhaarPhotoRef" to aadhaarPreview,
                "passbookPhotoRef" to passbookPreview,
                "permissionsVerified" to true,
                "status" to "PENDING",
                "submittedAt" to System.currentTimeMillis()
            )

            db.collection("kyc_requests").document(uid).set(kycPayload)
            db.collection("users").document(uid).update("kycStatus", "PENDING")
            Toast.makeText(this, "All 3 KYC Photos Submitted! Admin will verify shortly.", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun hasAllPermissions(): Boolean {
        val cam = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        val loc = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val storage = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
        }
        return cam && loc && storage
    }

    private fun requestAllKycPermissions() {
        val perms = mutableListOf(
            Manifest.permission.CAMERA,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            perms.add(Manifest.permission.READ_MEDIA_IMAGES)
        } else {
            perms.add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
        permissionLauncher.launch(perms.toTypedArray())
    }

    private fun updatePermissionStatusText() {
        val camOk = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        val locOk = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val stOk = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
        }

        val tv = findViewById<TextView>(R.id.tvPermissionSummary)
        tv.text = "Camera: ${if (camOk) "ALLOWED ✓" else "REQUIRED"} • Storage: ${if (stOk) "ALLOWED ✓" else "REQUIRED"} • Location: ${if (locOk) "ALLOWED ✓" else "REQUIRED"}"
        if (camOk && locOk && stOk) {
            tv.setTextColor(ContextCompat.getColor(this, R.color.wcc_green))
        }
    }

    private fun openCaptureOrGalleryPicker(title: String) {
        if (!hasAllPermissions()) {
            requestAllKycPermissions()
            return
        }
        val choices = arrayOf("Take Photo with Camera", "Choose Photo from Storage / Gallery")
        AlertDialog.Builder(this)
            .setTitle("Upload $title")
            .setItems(choices) { _, idx ->
                if (idx == 0) {
                    cameraLauncher.launch(null)
                } else {
                    galleryLauncher.launch("image/*")
                }
            }
            .show()
    }

    private fun encodeAndMarkUploaded(uri: Uri) {
        val bytes = contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: ByteArray(0)
        val snippet = if (bytes.isNotEmpty()) Base64.encodeToString(bytes.take(256).toByteArray(), Base64.NO_WRAP) else uri.toString()
        markDocComplete("GALLERY_${snippet.take(40)}")
    }

    private fun markDocComplete(refTag: String) {
        when (activeDocType) {
            "PAN" -> {
                panUploaded = true
                panPreview = refTag
                findViewById<Button>(R.id.btnUploadPanPhoto).apply {
                    text = "1. PAN CARD PHOTO UPLOADED ✓"
                    setTextColor(ContextCompat.getColor(context, R.color.wcc_green))
                }
            }
            "AADHAAR" -> {
                aadhaarUploaded = true
                aadhaarPreview = refTag
                findViewById<Button>(R.id.btnUploadAadhaarPhoto).apply {
                    text = "2. AADHAAR CARD PHOTO UPLOADED ✓"
                    setTextColor(ContextCompat.getColor(context, R.color.wcc_green))
                }
            }
            "PASSBOOK" -> {
                passbookUploaded = true
                passbookPreview = refTag
                findViewById<Button>(R.id.btnUploadPassbookPhoto).apply {
                    text = "3. BANK PASSBOOK PHOTO UPLOADED ✓"
                    setTextColor(ContextCompat.getColor(context, R.color.wcc_green))
                }
            }
        }
    }
}
