package com.simpleq.data.model

import com.google.firebase.Timestamp

data class Answer(
    val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val questionId: String = "",
    val questionDate: String = "",
    val text: String = "",
    val submittedAt: Timestamp? = null,
    val isPublic: Boolean = true
)
