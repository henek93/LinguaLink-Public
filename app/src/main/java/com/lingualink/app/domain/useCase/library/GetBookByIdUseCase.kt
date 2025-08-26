package com.lingualink.app.domain.useCase.library

import com.lingualink.app.domain.entity.Book
import com.lingualink.app.domain.repository.BookRepository
import javax.inject.Inject

class GetBookByIdUseCase @Inject constructor(
    private val bookRepository: BookRepository
) {
    suspend operator fun invoke(bookId: Int): Book? {
        return bookRepository.getBookById(bookId)
    }
}