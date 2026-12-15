package com.example.dreampro

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings

object FirestoreCacheManager {
    private var initialized = false

    fun enableOfflinePersistence() {
        if (initialized) return
        try {
            val settings = FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(
                    PersistentCacheSettings.newBuilder()
                        .setSizeBytes(100L * 1024L * 1024L)
                        .build()
                )
                .build()
            FirebaseFirestore.getInstance().firestoreSettings = settings
            initialized = true
        } catch (_: Exception) {
            // Already initialized
        }
    }
}
