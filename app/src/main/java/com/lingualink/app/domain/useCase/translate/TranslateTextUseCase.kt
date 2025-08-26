package com.lingualink.app.domain.useCase.translate

import com.lingualink.app.data.model.TranslationResult
import com.lingualink.app.domain.repository.TranslationRepository
import javax.inject.Inject

class TranslateTextUseCase @Inject constructor(
    private val repository: TranslationRepository
) {
    suspend operator fun invoke(
        text: String,
        sourceLang: String?,
        targetLang: String
    ): Result<TranslationResult> {
        return repository.translateText(text, sourceLang, targetLang)
    }
}