package com.lingualink.app.data.model

data class Translation(
    val text: String,
    val detectedLanguageCode: String? = null
)