package com.example.thesissense

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings

/**
 * Central access to Firebase Firestore for the app.
 * Use this when you need a Firestore instance (optional; FirebaseFirestore.getInstance() also works).
 *
 * Collections used in this app:
 * - "users" — user profiles
 * - "groups" — study groups
 * - "users/{uid}/documents" — user documents
 */
object FirestoreHelper {

    val firestore: FirebaseFirestore by lazy {
        FirebaseFirestore.getInstance().apply {
            // Optional: enable offline persistence so data is available without network
            firestoreSettings = FirebaseFirestoreSettings.Builder()
                .setPersistenceEnabled(true)
                .build()
        }
    }

    /** Shorthand for firestore.collection("users") */
    fun users() = firestore.collection("users")

    /** Shorthand for firestore.collection("groups") */
    fun groups() = firestore.collection("groups")

    /** User documents: users/{uid}/documents */
    fun userDocuments(uid: String) = users().document(uid).collection("documents")
}
