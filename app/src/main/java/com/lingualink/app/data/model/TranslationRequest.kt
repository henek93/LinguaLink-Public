package com.lingualink.app.data.model

data class TranslationRequest(
    val sourceLanguageCode: String? = null, // null для автоматического определения
    val targetLanguageCode: String,
    val texts: List<String>,
    val folderId: String
)