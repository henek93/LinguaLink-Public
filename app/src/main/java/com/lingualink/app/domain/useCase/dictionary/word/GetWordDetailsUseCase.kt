package com.lingualink.app.domain.useCase.dictionary.word

import com.lingualink.app.domain.repository.TranslationRepository
import javax.inject.Inject

class GetWordDetailsUseCase @Inject constructor(
    private val repository: TranslationRepository
) {
    suspend operator fun invoke(
        word: String,
        sourceLanguage: String,
        targetLanguage: String
    ) = repository.getWordInfo(word, sourceLanguage, targetLanguage)
}