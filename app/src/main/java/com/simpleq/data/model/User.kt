package com.simpleq.data.model

import com.google.firebase.Timestamp

data class User(
    val id: String = "",
    val displayName: String = "",
    val email: String = "",
    val streak: Int = 0,
    val lastAnsweredDate: String = "",
    val joinedAt: Timestamp? = null,
    val defaultPublic: Boolean = true
)
