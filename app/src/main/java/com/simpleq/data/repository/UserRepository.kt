package com.simpleq.data.repository

import com.google.firebase.Timestamp
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.simpleq.data.model.User
import kotlinx.coroutines.tasks.await
import java.time.LocalDate

object UserRepository {

    private val db by lazy { Firebase.firestore }

    suspend fun getOrCreateUser(uid: String, email: String, displayName: String): User {
        val doc = db.collection("users").document(uid).get().await()
        return if (doc.exists()) {
            doc.toObject(User::class.java)?.copy(id = uid) ?: User(id = uid)
        } else {
            val newUser = User(
                id = uid,
                displayName = displayName,
                email = email,
                streak = 0,
                lastAnsweredDate = "",
                joinedAt = Timestamp.now(),
                defaultPublic = true
            )
            db.collection("users").document(uid).set(newUser).await()
            newUser
        }
    }

    suspend fun getUser(uid: String): User? {
        return try {
            val doc = db.collection("users").document(uid).get().await()
            doc.toObject(User::class.java)?.copy(id = uid)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun recordAnswerAndUpdateStreak(uid: String): User? {
        return try {
            val userDoc = db.collection("users").document(uid).get().await()
            val user = userDoc.toObject(User::class.java)?.copy(id = uid) ?: return null

            val today = LocalDate.now().toString()
            if (user.lastAnsweredDate == today) return user

            val yesterday = LocalDate.now().minusDays(1).toString()
            val newStreak = if (user.lastAnsweredDate == yesterday) user.streak + 1 else 1

            val updates = mapOf(
                "streak" to newStreak,
                "lastAnsweredDate" to today
            )
            db.collection("users").document(uid).update(updates).await()
            user.copy(streak = newStreak, lastAnsweredDate = today)
        } catch (e: Exception) {
            null
        }
    }

    suspend fun updateDefaultPublic(uid: String, defaultPublic: Boolean) {
        try {
            db.collection("users").document(uid)
                .update("defaultPublic", defaultPublic).await()
        } catch (e: Exception) {
            // ignore
        }
    }

    suspend fun updateDisplayName(uid: String, displayName: String) {
        try {
            db.collection("users").document(uid)
                .update("displayName", displayName).await()
        } catch (e: Exception) {
            // ignore
        }
    }
}
