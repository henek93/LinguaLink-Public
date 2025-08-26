package com.lingualink.app.domain.useCase.dictionary.word

import com.lingualink.app.domain.entity.Word
import com.lingualink.app.domain.repository.DictionaryRepository
import javax.inject.Inject

class LearnWordsUseCase @Inject constructor(
    private val repository: DictionaryRepository
) {
    suspend fun markAsLearned(word: Word) {
        repository.updateWord(word.copy(isLearned = true))
    }
}