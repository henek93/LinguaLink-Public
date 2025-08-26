package com.lingualink.app.data.model

data class ChoiceDto(
    val logprobs: LogprobsDto?,
    val index: Int,
    val delta: DeltaDto?, // Для стриминга
    val message: MessageResponseDto? // Для нестриминга
)