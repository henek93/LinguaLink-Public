package com.lingualink.app.data.model

import com.google.gson.annotations.SerializedName

data class CompletionChoiceDto(
    val text: String?,
    val index: Int?,
    @SerializedName("finish_reason")
    val finishReason: String?
)