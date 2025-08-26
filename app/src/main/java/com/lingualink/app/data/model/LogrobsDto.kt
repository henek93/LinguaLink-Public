package com.lingualink.app.data.model

data class LogprobsDto(
    val content: List<ContentDto>?,
    val refusal: List<Any>? // или String, если refusal содержит строки
)