package com.lingualink.app.domain.entity

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class Chat(
    val id: String = "",
    val title: String = "",
    val createdAt: Long = 0L,
    val messages: Map<String, Message> = emptyMap(),
    val lastMessage: Message? = null
)