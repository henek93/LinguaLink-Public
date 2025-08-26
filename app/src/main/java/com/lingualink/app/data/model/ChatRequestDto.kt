package com.lingualink.app.data.model


data class ChatRequestDto(
    val model: String,
    val messages: List<MessageDto>,
    val stream: Boolean,
    val transforms: List<String>? = null,
    val maxTokens: Int? = null,
    val temperature: Float? = null
)