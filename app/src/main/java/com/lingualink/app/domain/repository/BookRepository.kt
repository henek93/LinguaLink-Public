package com.lingualink.app.domain.repository

import com.lingualink.app.domain.entity.Book
import kotlinx.coroutines.flow.Flow

interface BookRepository {
    fun getAllBooks(): Flow<List<Book>>
    suspend fun addBook(book: Book)
    suspend fun deleteBook(bookId: Int)
    suspend fun getBookById(bookId: Int): Book?
    suspend fun updateReadingProgress(bookId: Int, index: Int, offset: Int)
}