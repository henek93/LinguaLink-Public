package com.lingualink.app.domain.useCase.library

import com.lingualink.app.domain.repository.BookRepository
import javax.inject.Inject

class UpdateReadingProgressUseCase @Inject constructor(
    private val repository: BookRepository
) {

    suspend operator fun invoke(bookId: Int, index: Int, offset: Int) {
        repository.updateReadingProgress(bookId, index, offset)
    }
}