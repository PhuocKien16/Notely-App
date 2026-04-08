package com.example.noteapp.repository

import com.example.noteapp.model.UserProfile
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class UserRepository(
    private val db: FirebaseFirestore = FirebaseClient.firestore,
) {

    companion object {
        private const val USERS_COLLECTION = "users"
    }


    suspend fun createUserProfile(
        uid: String,
        email: String,
        role: String = "user",
    ) {
        val profile = UserProfile(uid = uid, email = email, role = role)
        db.collection(USERS_COLLECTION)
            .document(uid)
            .set(profile)
            .await()
    }

    /**
     * Fetches the role string for the given [uid] from the `users` collection.
     * Returns "user" as a safe default if the document is missing or the field is absent.
     */
    suspend fun getUserRole(uid: String): String {
        if (uid.isBlank()) return "user"
        return try {
            val doc = db.collection(USERS_COLLECTION).document(uid).get().await()
            doc.getString("role") ?: "user"
        } catch (_: Exception) {
            "user"
        }
    }
}
