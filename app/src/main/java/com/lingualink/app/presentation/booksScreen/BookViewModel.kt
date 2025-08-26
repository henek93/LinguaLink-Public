package com.lingualink.app.presentation.booksScreen

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lingualink.app.domain.entity.Book
import com.lingualink.app.domain.useCase.library.AddBookUseCase
import com.lingualink.app.domain.useCase.library.DeleteBookUseCase
import com.lingualink.app.domain.useCase.library.GetBooksUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup
import java.io.File
import java.util.zip.ZipFile
import javax.inject.Inject

private const val TAG = "BooksViewModel"

@HiltViewModel
class BooksViewModel @Inject constructor(
    private val getBooksUseCase: GetBooksUseCase,
    private val addBookUseCase: AddBookUseCase,
    private val deleteBookUseCase: DeleteBookUseCase,
    private val contentResolver: ContentResolver,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _books = MutableStateFlow<List<Book>>(emptyList())
    val books: StateFlow<List<Book>> = _books.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadBooks()
    }

    fun toggleBookSelection(bookId: Int) {
        _books.value = _books.value.map {
            if (it.id == bookId) it.copy(selected = !it.selected) else it
        }
    }

    fun clearSelection() {
        _books.value = _books.value.map { it.copy(selected = false) }
    }

    fun deleteSelectedBooks() {
        val toDelete = _books.value.filter { it.selected }
        toDelete.forEach { deleteBook(it) }
    }

    fun updateBookProgress(bookId: Int, progress: Int) {
        _books.value = _books.value.map {
            if (it.id == bookId) it.copy(progress = progress) else it
        }
    }

    fun deleteBook(book: Book) {
        viewModelScope.launch {
            deleteBookUseCase(book.id)
        }
    }

    private fun loadBooks() {
        viewModelScope.launch {
            getBooksUseCase().collect { books ->
                _books.value = books
                Log.d(TAG, "Loaded ${books.size} books")
            }
        }
    }

    fun addBookFromUri(uri: Uri, onBookAdded: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val mimeType = contentResolver.getType(uri) ?: "unknown"
                Log.d(TAG, "Adding book with URI=$uri, MIME type=$mimeType")

                if (mimeType == "application/epub+zip" || mimeType == "application/epub") {
                    val booksDir = File(context.filesDir, "books")
                    if (!booksDir.exists()) booksDir.mkdirs()
                    val destFile = File(booksDir, "book_${System.currentTimeMillis()}.epub")
                    withContext(Dispatchers.IO) {
                        contentResolver.openInputStream(uri)?.use { input ->
                            destFile.outputStream().use { output ->
                                input.copyTo(output)
                            }
                        } ?: throw IllegalStateException("Не удалось открыть поток ввода")
                    }

                    // Извлечение метаданных из EPUB
                    val (title, author) = extractEpubMetadata(destFile)
                    val coverImagePath = extractAndSaveCover(destFile)
                    val book = Book(
                        id = 0, // Room автоинкремент
                        title = title,
                        author = author,
                        coverImagePath = coverImagePath,
                        fileUri = destFile.absolutePath // сохраняем путь к локальному файлу
                    )
                    addBookUseCase(book)
                    Log.d(
                        TAG,
                        "Book added: $title by $author, cover: $coverImagePath, file: ${destFile.absolutePath}"
                    )
                    onBookAdded() // Уведомляем об успешном добавлении книги
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error adding book: ${e.message}", e)
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun deleteBook(bookId: Int) {
        viewModelScope.launch {
            try {
                deleteBookUseCase(bookId)
                Log.d(TAG, "Book deleted with ID=$bookId")
            } catch (e: Exception) {
                Log.e(TAG, "Error deleting book: ${e.message}", e)
            }
        }
    }

    private suspend fun extractEpubMetadata(file: File): Pair<String, String?> {
        return withContext(Dispatchers.IO) {
            try {
                ZipFile(file).use { zip ->
                    val opfEntry = zip.entries().asSequence()
                        .find { it.name.endsWith(".opf", ignoreCase = true) }
                        ?: throw IllegalStateException("No .opf file found in EPUB")
                    val opfContent =
                        zip.getInputStream(opfEntry).bufferedReader().use { it.readText() }
                    val opfDoc = Jsoup.parse(opfContent)
                    val title = opfDoc.select("metadata > dc|title").text().trim()
                        .ifBlank { "Без названия" }
                    val author =
                        opfDoc.select("metadata > dc|creator").text().trim().ifBlank { null }
                    Log.d(TAG, "Extracted metadata: title=$title, author=$author")
                    title to author
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error extracting EPUB metadata: ${e.message}", e)
                "Неизвестное название" to null
            }
        }
    }

    private suspend fun extractAndSaveCover(epubFile: File): String? = withContext(Dispatchers.IO) {
        try {
            ZipFile(epubFile).use { zip ->
                val opfEntry = zip.entries().asSequence().find { it.name.endsWith(".opf", true) }
                    ?: return@withContext null
                val opfContent = zip.getInputStream(opfEntry).bufferedReader().use { it.readText() }
                val opfDoc = Jsoup.parse(opfContent)
                val coverId = opfDoc.select("metadata > meta[name=cover]").attr("content")
                if (coverId.isNullOrBlank()) return@withContext null
                val coverHref = opfDoc.select("manifest > item[id=$coverId]").attr("href")
                if (coverHref.isNullOrBlank()) return@withContext null
                val imageEntry = zip.entries().asSequence().find { it.name.endsWith(coverHref) }
                    ?: return@withContext null
                val imageBytes = zip.getInputStream(imageEntry).readBytes()
                val outFile = File(epubFile.parentFile, "cover_${System.currentTimeMillis()}.jpg")
                outFile.outputStream().use { it.write(imageBytes) }
                return@withContext outFile.absolutePath
            }
        } catch (e: Exception) {
            Log.e(TAG, "Не удалось извлечь обложку: ${e.message}", e)
            return@withContext null
        }
    }
}