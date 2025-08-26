package com.lingualink.app.data.model

data class CompletionRequestDto(
    val model: String,
    val prompt: String,
    val stream: Boolean = false
)