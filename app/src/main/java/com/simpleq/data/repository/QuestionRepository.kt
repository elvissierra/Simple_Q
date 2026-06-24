package com.simpleq.data.repository

import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import com.simpleq.data.model.Question
import kotlinx.coroutines.tasks.await
import java.time.LocalDate

object QuestionRepository {

    private val db by lazy { Firebase.firestore }

    suspend fun getTodaysQuestion(): Pair<String, Question>? {
        val today = LocalDate.now().toString()
        return try {
            val scheduleDoc = db.collection("daily_schedule").document(today).get().await()
            val questionId = scheduleDoc.getString("questionId") ?: return null
            fetchQuestion(questionId)?.let { Pair(today, it) }
        } catch (e: Exception) {
            null
        }
    }

    suspend fun getRandomUnaskedQuestion(userId: String): Pair<String, Question>? {
        return try {
            val answeredIds = db.collection("answers")
                .whereEqualTo("userId", userId)
                .get().await()
                .documents
                .mapNotNull { it.getString("questionId") }
                .toSet()

            val allDocs = db.collection("questions").get().await().documents
            val unanswered = allDocs.filter { it.id !in answeredIds }
            if (unanswered.isEmpty()) return null

            val doc = unanswered.random()
            val question = doc.toObject(Question::class.java)?.copy(id = doc.id) ?: return null
            Pair(LocalDate.now().toString(), question)
        } catch (e: Exception) {
            null
        }
    }

    private suspend fun fetchQuestion(questionId: String): Question? {
        return try {
            val doc = db.collection("questions").document(questionId).get().await()
            doc.toObject(Question::class.java)?.copy(id = doc.id)
        } catch (e: Exception) {
            null
        }
    }
}
