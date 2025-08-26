package com.lingualink.app.domain.useCase.library

import com.lingualink.app.domain.entity.Book
import com.lingualink.app.domain.repository.BookRepository
import javax.inject.Inject

class AddBookUseCase @Inject constructor(
    private val bookRepository: BookRepository
) {
    suspend operator fun invoke(book: Book) {
        bookRepository.addBook(book)
    }
}