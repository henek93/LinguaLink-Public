package com.lingualink.app.data.model

data class CompletionResponseDto(
    val id: String?,
    val choices: List<CompletionChoiceDto>?
)