package com.lingualink.app.data.model


data class MessageResponseDto(
    val role: String,
    val content: String,
    val refusal: String?
)