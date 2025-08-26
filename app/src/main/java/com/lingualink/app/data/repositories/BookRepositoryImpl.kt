package com.lingualink.app.data.repositories

import com.lingualink.app.data.local.book.BookDao
import com.lingualink.app.data.local.book.BookEntity
import com.lingualink.app.domain.entity.Book
import com.lingualink.app.domain.repository.BookRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class BookRepositoryImpl @Inject constructor(
    private val bookDao: BookDao
) : BookRepository {

    override fun getAllBooks(): Flow<List<Book>> {
        return bookDao.getAllBooks().map { entities ->
            entities.map { entity ->
                Book(
                    id = entity.id,
                    title = entity.title,
                    author = entity.author,
                    coverImagePath = entity.coverImagePath,
                    fileUri = entity.fileUri,
                    readingIndex = entity.readingIndex,
                    readingOffset = entity.readingOffset
                )
            }
        }
    }

    override suspend fun addBook(book: Book) {
        bookDao.insertBook(
            BookEntity(
                title = book.title,
                author = book.author,
                coverImagePath = book.coverImagePath,
                fileUri = book.fileUri,
                readingIndex = book.readingIndex,
                readingOffset = book.readingOffset
            )
        )
    }

    override suspend fun deleteBook(bookId: Int) {
        bookDao.deleteBook(bookId)
    }

    override suspend fun getBookById(bookId: Int): Book? {
        return bookDao.getBookById(bookId)?.let { entity ->
            Book(
                id = entity.id,
                title = entity.title,
                author = entity.author,
                coverImagePath = entity.coverImagePath,
                fileUri = entity.fileUri,
                readingIndex = entity.readingIndex,
                readingOffset = entity.readingOffset
            )
        }
    }

    override suspend fun updateReadingProgress(bookId: Int, index: Int, offset: Int) {
        bookDao.updateReadingProgress(bookId, index, offset)
    }
}