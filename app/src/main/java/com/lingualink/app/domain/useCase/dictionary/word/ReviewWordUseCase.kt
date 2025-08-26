package com.lingualink.app.domain.useCase.dictionary.word

import android.os.Build
import androidx.annotation.RequiresApi
import com.lingualink.app.domain.entity.Word
import com.lingualink.app.domain.repository.DictionaryRepository
import com.lingualink.app.utils.SpacedRepetitionScheduler
import javax.inject.Inject

class ReviewWordUseCase @Inject constructor(
    private val dictionaryRepository: DictionaryRepository,
    private val spacedRepetitionScheduler: SpacedRepetitionScheduler
) {
    @RequiresApi(Build.VERSION_CODES.O)
    suspend operator fun invoke(word: Word, quality: Int) {
        val updatedWord = spacedRepetitionScheduler.scheduleReview(word, quality)
        dictionaryRepository.updateWord(updatedWord.copy(isLearned = quality >= 3))
    }
}
