package com.simpleq.data.repository

import com.google.firebase.Timestamp
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.simpleq.data.model.Answer
import kotlinx.coroutines.tasks.await

object AnswerRepository {

    private val db by lazy { Firebase.firestore }

    suspend fun submitAnswer(
        userId: String,
        displayName: String,
        questionId: String,
        questionDate: String,
        text: String,
        isPublic: Boolean
    ): Result<String> {
        return try {
            val answer = hashMapOf(
                "userId" to userId,
                "displayName" to displayName,
                "questionId" to questionId,
                "questionDate" to questionDate,
                "text" to text,
                "submittedAt" to Timestamp.now(),
                "isPublic" to isPublic
            )
            val ref = db.collection("answers").add(answer).await()
            Result.success(ref.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserAnswerForQuestion(userId: String, questionId: String): Answer? {
        return try {
            db.collection("answers")
                .whereEqualTo("userId", userId)
                .whereEqualTo("questionId", questionId)
                .limit(1)
                .get().await()
                .documents
                .firstOrNull()
                ?.let { doc ->
                    doc.toObject(Answer::class.java)?.copy(id = doc.id)
                }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getCommunityAnswers(questionId: String, excludeUserId: String): List<Answer> {
        return try {
            db.collection("answers")
                .whereEqualTo("questionId", questionId)
                .whereEqualTo("isPublic", true)
                .orderBy("submittedAt", Query.Direction.DESCENDING)
                .limit(100)
                .get().await()
                .documents
                .mapNotNull { doc ->
                    doc.toObject(Answer::class.java)?.copy(id = doc.id)
                }
                .filter { it.userId != excludeUserId }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun getUserJournalEntries(userId: String): List<Pair<Answer, String>> {
        return try {
            val answers = db.collection("answers")
                .whereEqualTo("userId", userId)
                .orderBy("submittedAt", Query.Direction.DESCENDING)
                .get().await()
                .documents
                .mapNotNull { doc -> doc.toObject(Answer::class.java)?.copy(id = doc.id) }

            answers.map { answer ->
                val questionText = try {
                    db.collection("questions").document(answer.questionId)
                        .get().await().getString("text") ?: "Question unavailable"
                } catch (e: Exception) {
                    "Question unavailable"
                }
                Pair(answer, questionText)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
