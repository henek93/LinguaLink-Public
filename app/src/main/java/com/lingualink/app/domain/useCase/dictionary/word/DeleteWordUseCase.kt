package com.lingualink.app.domain.useCase.dictionary.word

import com.lingualink.app.domain.entity.Word
import com.lingualink.app.domain.repository.DictionaryRepository
import javax.inject.Inject

class DeleteWordUseCase @Inject constructor(
    private val repository: DictionaryRepository
) {
    suspend operator fun invoke(word: Word) {
        repository.deleteWord(word)
    }
}