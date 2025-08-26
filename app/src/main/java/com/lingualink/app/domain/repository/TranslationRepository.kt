package com.lingualink.app.domain.repository

import com.lingualink.app.data.model.TranslationResult
import com.lingualink.app.domain.entity.Word
import kotlinx.coroutines.flow.Flow

interface TranslationRepository {
    suspend fun translateText(
        text: String,
        sourceLang: String?,
        targetLang: String
    ): Result<TranslationResult>

    suspend fun getWordInfo(
        word: String,
        sourceLanguage: String,
        targetLanguage: String
    ): Flow<Result<Word>>
}