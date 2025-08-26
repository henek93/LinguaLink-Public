package com.lingualink.app.data.model

import com.google.gson.annotations.SerializedName

data class ChatResponseDto(
    val id: String,
    val provider: String,
    val model: String,
    @SerializedName("object")
    val object_: String,
    val created: Long,
    val choices: List<ChoiceDto>?,
    val usage: UsageDto
)