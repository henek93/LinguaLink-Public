package com.lingualink.app.domain.entity

import com.google.firebase.Timestamp
import com.google.firebase.firestore.ServerTimestamp


data class Message @JvmOverloads constructor(
    val id: String = "",
    val sender: String = "",
    val content: String = "",
    val timestamp: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    val isRead: Boolean = false
)