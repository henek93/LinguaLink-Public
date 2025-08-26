package com.lingualink.app.domain.useCase.dictionary.word

import android.os.Build
import androidx.annotation.RequiresApi
import com.lingualink.app.domain.entity.Word
import com.lingualink.app.domain.repository.DictionaryRepository
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import javax.inject.Inject

class GetWordsToLearnUseCase @Inject constructor(
    private val dictionaryRepository: DictionaryRepository
) {
    @RequiresApi(Build.VERSION_CODES.O)
    suspend operator fun invoke(): List<Word> {
        val today = LocalDate.now()
        return dictionaryRepository.getAllWords().first()
            .sortedBy { it.easeFactor }
    }
}