package com.lingualink.app.domain.useCase.dictionary.word

import com.lingualink.app.domain.entity.Word
import com.lingualink.app.domain.repository.DictionaryRepository
import javax.inject.Inject

class MarkWordAsLearnedUseCase @Inject constructor(
    private val dictionaryRepository: DictionaryRepository
) {
    suspend operator fun invoke(word: Word) {
        dictionaryRepository.updateWord(word.copy(isLearned = true))
    }
}