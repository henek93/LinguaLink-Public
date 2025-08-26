package com.lingualink.app.presentation.redingScreen

import android.content.ContentResolver
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lingualink.app.domain.entity.Book
import com.lingualink.app.domain.useCase.library.GetBookByIdUseCase
import com.lingualink.app.domain.useCase.library.UpdateReadingProgressUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import org.jsoup.nodes.TextNode
import java.io.File
import java.util.zip.ZipFile
import javax.inject.Inject

private const val TAG = "ReadingViewModel"

@HiltViewModel
class ReadingViewModel @Inject constructor(
    private val contentResolver: ContentResolver,
    private val getBookByIdUseCase: GetBookByIdUseCase,
    private val updateReadingProgressUseCase: UpdateReadingProgressUseCase
) : ViewModel() {

    private val _bookContent = MutableStateFlow<List<PageElement>>(emptyList())
    val bookContent: StateFlow<List<PageElement>> = _bookContent

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _bookTitle = MutableStateFlow("No title")
    val bookTitle: StateFlow<String> = _bookTitle

    private val _fontSize = MutableStateFlow(16f)
    val fontSize: StateFlow<Float> = _fontSize

    private val _readingProgress = MutableStateFlow(0f) // Прогресс от 0 до 100
    val readingProgress: StateFlow<Float> = _readingProgress

    private val _currentBook = MutableStateFlow<Book?>(null)
    val currentBook: StateFlow<Book?> = _currentBook

    // Список глав
    private val _chapterList =
        MutableStateFlow<List<Pair<String, String>>>(emptyList()) // Pair<title, href>
    val chapterList: StateFlow<List<Pair<String, String>>> = _chapterList

    private val textHeightCache = mutableMapOf<String, Float>()
    private var lastScreenWidthPx = 0f

    private val imageExtensions = listOf(".jpg", ".jpeg", ".png", ".gif")

    fun increaseFontSize() {
        _fontSize.value = (_fontSize.value + 2f).coerceAtMost(24f)
        Log.d(TAG, "Font size increased to ${_fontSize.value}")
        textHeightCache.clear()
    }

    fun decreaseFontSize() {
        _fontSize.value = (_fontSize.value - 2f).coerceAtLeast(12f)
        Log.d(TAG, "Font size decreased to ${_fontSize.value}")
        textHeightCache.clear()
    }

    fun setTextHeight(key: String, heightPx: Float) {
        if (heightPx > 0f && textHeightCache[key] != heightPx) {
            textHeightCache[key] = heightPx
            Log.d(
                TAG,
                "Text height cached for '${key.take(30)}...': $heightPx px, cache size=${textHeightCache.size}"
            )
        }
    }

    fun updateScreenWidth(widthPx: Float) {
        lastScreenWidthPx = widthPx
        Log.d(TAG, "Screen width updated to $lastScreenWidthPx px")
    }

    fun updateTextHeights(maxWidthPx: Float, fontSize: Float, lineHeight: Float) {
        viewModelScope.launch {
            if (_bookContent.value.isNotEmpty() && maxWidthPx > 0) {
                Log.d(TAG, "Updating text heights for ${_bookContent.value.size} elements")
                _bookContent.value.forEach { element ->
                    if (element is PageElement.TextElement && textHeightCache[element.text.text] == null) {
                        val charsPerLine =
                            (maxWidthPx / (fontSize * 0.6f)).toInt().coerceAtLeast(20)
                        val estimatedLines =
                            (element.text.text.length / charsPerLine.toFloat()).toInt()
                                .coerceAtLeast(1)
                        val estimatedHeight =
                            (estimatedLines * lineHeight) + if (element.isHeading) 32f else 24f
                        textHeightCache[element.text.text] = estimatedHeight
                        Log.d(
                            TAG,
                            "Estimated height for '${element.text.text.take(20)}...': $estimatedHeight px"
                        )
                    }
                }
            }
        }
    }

    fun updateReadingProgress(bookId: Int, firstVisibleItemIndex: Int, totalItemsCount: Int) {
        if (totalItemsCount > 0) {
            val progress = (firstVisibleItemIndex.toFloat() / totalItemsCount.toFloat()) * 100f
            _readingProgress.value = progress.coerceIn(0f, 100f)
            Log.d(TAG, "Reading progress updated: ${String.format("%.1f", progress)}%")
            // Сохраняем прогресс и позицию с дебаунсингом
            viewModelScope.launch {
                delay(500) // Задержка 500 мс для уменьшения частоты записи
                updateReadingProgressUseCase(
                    bookId = bookId,
                    offset = progress.toInt(),
                    index = firstVisibleItemIndex
                )
                Log.d(
                    TAG,
                    "Saved progress: ${progress.toInt()}%, scrollPosition: $firstVisibleItemIndex"
                )
            }
        }
    }

    fun loadBookById(bookId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val book = getBookByIdUseCase.invoke(bookId)
                _currentBook.value = book
                if (book != null && book.fileUri.isNotEmpty()) {
                    _bookTitle.value = book.title
                    _readingProgress.value = book.readingOffset.toFloat()
                    Log.d(
                        TAG,
                        "Loading book: ${book.title}, fileUri=${book.fileUri}, saved index=${book.readingIndex}, offset=${book.readingOffset}"
                    )
                    loadBookFromUri(Uri.parse(book.fileUri))
                } else {
                    _bookContent.value = listOf(
                        PageElement.TextElement(
                            text = buildAnnotatedString { append("Книга не найдена или поврежден путь к файлу") }
                        )
                    )
                    Log.e(TAG, "Book not found or invalid fileUri for ID=$bookId")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error loading book: ${e.message}", e)
                _bookContent.value = listOf(
                    PageElement.TextElement(
                        text = buildAnnotatedString { append("Ошибка загрузки книги: ${e.message}") }
                    )
                )
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun loadBookFromUri(uri: Uri) {
        viewModelScope.launch {
            _isLoading.value = true
            Log.d(TAG, "Loading file, URI=$uri")
            try {
                var mimeType = contentResolver.getType(uri)
                if (mimeType == null || mimeType == "unknown") {
                    val path = uri.path ?: ""
                    mimeType = when {
                        path.endsWith(".epub", ignoreCase = true) -> "application/epub+zip"
                        path.endsWith(".pdf", ignoreCase = true) -> "application/pdf"
                        path.endsWith(".txt", ignoreCase = true) -> "text/plain"
                        else -> "unknown"
                    }
                    Log.d(TAG, "[loadBookFromUri] MIME type определён по расширению: $mimeType")
                }
                Log.d(TAG, "Detected MIME type=$mimeType")
                when {
                    mimeType == "application/epub+zip" || mimeType == "application/epub" -> {
                        val tempFile = withContext(Dispatchers.IO) {
                            Log.d(
                                TAG,
                                "[loadBookFromUri] uri=$uri, scheme=${uri.scheme}, path=${uri.path}"
                            )
                            val tempFile = File.createTempFile("book", ".epub")
                            val inputStream = when (uri.scheme) {
                                "content" -> {
                                    Log.d(
                                        TAG,
                                        "[loadBookFromUri] Попытка открыть через contentResolver.openInputStream(uri)"
                                    )
                                    contentResolver.openInputStream(uri)
                                }

                                "file", null -> {
                                    Log.d(
                                        TAG,
                                        "[loadBookFromUri] Попытка открыть напрямую как файл: ${uri.path}"
                                    )
                                    try {
                                        File(uri.path!!).inputStream()
                                    } catch (e: Exception) {
                                        Log.e(
                                            TAG,
                                            "[loadBookFromUri] Ошибка открытия файла по пути: ${uri.path}",
                                            e
                                        )
                                        null
                                    }
                                }

                                else -> {
                                    Log.e(
                                        TAG,
                                        "[loadBookFromUri] Неизвестная схема URI: ${uri.scheme}"
                                    )
                                    null
                                }
                            }
                            if (inputStream == null) {
                                Log.e(
                                    TAG,
                                    "[loadBookFromUri] inputStream == null, не удалось открыть поток для uri=$uri"
                                )
                                throw IllegalStateException("Не удалось открыть поток ввода")
                            }
                            inputStream.use { input ->
                                tempFile.outputStream().use { output ->
                                    input.copyTo(output)
                                    Log.d(
                                        TAG,
                                        "[loadBookFromUri] Успешно скопирован файл во временный tempFile: ${tempFile.absolutePath}"
                                    )
                                }
                            }
                            tempFile
                        }
                        processEpubFile(tempFile)
                        withContext(Dispatchers.IO) { tempFile.delete() }
                    }

                    mimeType == "application/pdf" -> {
                        _bookContent.value = listOf(
                            PageElement.TextElement(
                                text = buildAnnotatedString { append("PDF не поддерживается в этой версии.") }
                            )
                        )
                        Log.d(TAG, "PDF not supported, created placeholder content")
                    }

                    mimeType.startsWith("text") -> {
                        contentResolver.openInputStream(uri)?.use { inputStream ->
                            val text = inputStream.bufferedReader().use { it.readText() }
                            _bookContent.value = listOf(
                                PageElement.TextElement(
                                    text = buildAnnotatedString { append(text) }
                                )
                            )
                            Log.d(TAG, "Text file loaded, text length=${text.length}")
                        } ?: throw IllegalStateException("Не удалось открыть поток ввода")
                    }

                    else -> {
                        _bookContent.value = listOf(
                            PageElement.TextElement(
                                text = buildAnnotatedString { append("Неподдерживаемый формат файла: $mimeType") }
                            )
                        )
                        Log.d(TAG, "Unsupported format: $mimeType, created placeholder content")
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error loading file: ${e.message}", e)
                _bookContent.value = listOf(
                    PageElement.TextElement(
                        text = buildAnnotatedString { append("Ошибка загрузки файла: ${e.message}") }
                    )
                )
            } finally {
                _isLoading.value = false
            }
        }
    }

    private suspend fun processEpubFile(file: File) {
        withContext(Dispatchers.IO) {
            try {
                ZipFile(file).use { zip ->
                    // Извлечение метаданных (.opf)
                    val opfEntry = zip.entries().asSequence()
                        .find { it.name.endsWith(".opf", ignoreCase = true) }
                        ?: throw IllegalStateException("Файл .opf не найден в EPUB")
                    val opfContent =
                        zip.getInputStream(opfEntry).bufferedReader().use { it.readText() }
                    val opfDoc = Jsoup.parse(opfContent)
                    _bookTitle.value = opfDoc.select("metadata > dc|title").text().trim()
                        .ifBlank { "Без названия" }
                    Log.d(TAG, "Book title: ${_bookTitle.value}")

                    // Извлечение TOC (.ncx) для заголовков глав
                    val tocEntry = zip.entries().asSequence()
                        .find { it.name.endsWith(".ncx", ignoreCase = true) }
                    val chapterTitles = tocEntry?.let {
                        zip.getInputStream(it).bufferedReader().use { reader ->
                            val chapters =
                                Jsoup.parse(reader.readText()).select("navPoint").map { navPoint ->
                                    val src = navPoint.selectFirst("content")?.attr("src")
                                        ?.substringAfterLast("/") ?: ""
                                    val title =
                                        navPoint.selectFirst("navLabel > text")?.text()?.trim()
                                            ?: ""
                                    Pair(title, src)
                                }
                            _chapterList.value = chapters // Сохраняем главы в состояние
                            chapters.associate { it.second to it.first }
                        }
                    } ?: emptyMap()
                    Log.d(TAG, "Found ${chapterTitles.size} TOC entries")

                    // Извлечение манифеста
                    val manifestItems = opfDoc.select("manifest > item").associate {
                        it.attr("id") to it.attr("href").replace("\\", "/")
                    }
                    Log.d(TAG, "Found ${manifestItems.size} manifest items")

                    // Извлечение изображений
                    val imageEntries = zip.entries().toList().filter { entry ->
                        imageExtensions.any { ext -> entry.name.endsWith(ext, ignoreCase = true) }
                    }
                    val imageMap = imageEntries.associate { entry ->
                        val key = entry.name.replace("\\", "/")
                        Log.d(TAG, "Image entry: $key")
                        key to zip.getInputStream(entry).use { it.readBytes() }
                    }
                    Log.d(TAG, "Found ${imageMap.size} images")

                    // Извлечение spine (порядок глав)
                    val spineItems = opfDoc.select("spine > itemref").mapNotNull { itemRef ->
                        manifestItems[itemRef.attr("idref")]
                    }.distinct()
                    Log.d(TAG, "Found ${spineItems.size} spine items")

                    // Обработка глав
                    val allElements = mutableListOf<PageElement>()
                    val processedHrefs = mutableSetOf<String>()
                    spineItems.forEachIndexed { index, href ->
                        if (href !in processedHrefs) {
                            val entry = zip.entries().asSequence()
                                .find { it.name.replace("\\", "/").endsWith(href) }
                            if (entry != null) {
                                val htmlContent =
                                    zip.getInputStream(entry).bufferedReader().use { it.readText() }
                                val doc = Jsoup.parse(htmlContent)
                                val basePath =
                                    entry.name.substringBeforeLast("/").replace("\\", "/")
                                val chapterTitle = chapterTitles[href.substringAfterLast("/")]
                                    ?: "Глава ${index + 1}"
                                allElements.addAll(
                                    parseDocument(
                                        doc,
                                        imageMap,
                                        basePath,
                                        manifestItems,
                                        chapterTitle
                                    )
                                )
                                processedHrefs.add(href)
                                Log.d(
                                    TAG,
                                    "Processed chapter $index: $href, added ${allElements.size} elements"
                                )
                            } else {
                                Log.w(TAG, "Chapter not found: $href")
                            }
                        }
                    }
                    _bookContent.value = allElements.distinctBy {
                        when (it) {
                            is PageElement.TextElement -> it.text.text
                            is PageElement.ImageElement -> it.altText ?: it.hashCode().toString()
                            is PageElement.ChapterElement -> it.title
                            is PageElement.SeparatorElement -> it.text
                        }
                    }
                    Log.d(TAG, "Total elements processed: ${allElements.size}")
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error processing EPUB: ${e.message}", e)
                _bookContent.value = listOf(
                    PageElement.TextElement(
                        text = buildAnnotatedString { append("Ошибка обработки EPUB: ${e.message}") }
                    )
                )
            }
        }
    }

    private fun parseDocument(
        document: Document,
        imageMap: Map<String, ByteArray>,
        basePath: String,
        manifestItems: Map<String, String>,
        chapterTitle: String
    ): List<PageElement> {
        val elements = mutableListOf<PageElement>()
        val body = document.selectFirst("body") ?: return elements

        // Добавление заголовка главы
        elements.add(PageElement.ChapterElement(chapterTitle))
        Log.d(TAG, "[parseDocument] Added chapter: '$chapterTitle'")

        fun normalizePath(path: String): String {
            if (path.startsWith("http") || path.startsWith("/")) return path
            var normalized = if (basePath.isNotEmpty()) "$basePath/$path" else path
            normalized = normalized.replace("/./", "/").replace("\\", "/")
            while (normalized.contains("../")) {
                val parentPath = normalized.substringBeforeLast("/", "")
                normalized = parentPath + "/" + normalized.substringAfterLast("/")
                normalized = normalized.replace("../", "")
            }
            Log.d(TAG, "[normalizePath] Original=$path, Normalized=$normalized")
            return normalized
        }

        fun processNode(
            node: org.jsoup.nodes.Node,
            builder: AnnotatedString.Builder,
            depth: Int,
            isListItem: Boolean = false,
            isHeading: Boolean = false
        ): Boolean {
            var addedElement = false
            when (node) {
                is TextNode -> {
                    val text = node.text().trim().replaceMultipleWhitespaces()
                    if (text.isNotEmpty()) {
                        if (isHeading && builder.length > 0) {
                            builder.append(" ")
                        }
                        builder.append(text)
                        Log.d(
                            TAG,
                            "[parseDocument] Appended text: '${text.take(30)}...' (isHeading=$isHeading)"
                        )
                    }
                }

                is Element -> {
                    val element = node
                    val tag = element.tagName().lowercase()
                    if (tag in listOf("script", "style", "meta", "link")) {
                        Log.d(TAG, "[parseDocument] Ignoring tag: $tag")
                        return false
                    }
                    if (tag in listOf("h1", "h2", "h3", "h4", "h5", "h6")) {
                        Log.d(TAG, "[parseDocument] Raw HTML for heading: ${element.outerHtml()}")
                    }
                    if (tag in listOf(
                            "h1",
                            "h2",
                            "h3",
                            "h4",
                            "h5",
                            "h6",
                            "p",
                            "div",
                            "span",
                            "blockquote",
                            "li"
                        )
                    ) {
                        val blockBuilder = AnnotatedString.Builder()
                        val startLength = blockBuilder.length
                        when (tag) {
                            "h1", "h2", "h3", "h4", "h5", "h6" -> {
                                blockBuilder.pushStyle(
                                    SpanStyle(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = (_fontSize.value + (6 - tag.substring(1)
                                            .toInt()) * 2).sp
                                    )
                                )
                            }

                            "blockquote" -> blockBuilder.pushStyle(
                                SpanStyle(color = androidx.compose.ui.graphics.Color.Gray.copy(alpha = 0.8f))
                            )

                            "li" -> blockBuilder.append("- ")
                        }
                        element.childNodes().forEach { child ->
                            processNode(
                                child,
                                blockBuilder,
                                depth + 1,
                                isListItem || tag == "li",
                                tag in listOf("h1", "h2", "h3", "h4", "h5", "h6")
                            )
                        }
                        if (blockBuilder.length > startLength) {
                            when (tag) {
                                "h1", "h2", "h3", "h4", "h5", "h6" -> {
                                    blockBuilder.addStyle(
                                        ParagraphStyle(
                                            textAlign = TextAlign.Center,
                                            textIndent = TextIndent(firstLine = 0.sp),
                                            lineHeight = (_fontSize.value * 1.8f).sp
                                        ),
                                        startLength,
                                        blockBuilder.length
                                    )
                                    elements.add(
                                        PageElement.TextElement(
                                            text = blockBuilder.toAnnotatedString(),
                                            isHeading = true
                                        )
                                    )
                                    Log.d(
                                        TAG,
                                        "[parseDocument] Added heading: '${
                                            blockBuilder.toAnnotatedString().text.take(30)
                                        }...'}"
                                    )
                                    addedElement = true
                                }

                                "p", "div", "span" -> {
                                    blockBuilder.addStyle(
                                        ParagraphStyle(
                                            textIndent = TextIndent(firstLine = (_fontSize.value).sp),
                                            textAlign = TextAlign.Justify,
                                            lineHeight = (_fontSize.value * 1.5f).sp
                                        ),
                                        startLength,
                                        blockBuilder.length
                                    )
                                    elements.add(
                                        PageElement.TextElement(
                                            text = blockBuilder.toAnnotatedString(),
                                            isHeading = false
                                        )
                                    )
                                    Log.d(
                                        TAG,
                                        "[parseDocument] Added paragraph: '${
                                            blockBuilder.toAnnotatedString().text.take(30)
                                        }...'}"
                                    )
                                    addedElement = true
                                }

                                "li" -> {
                                    blockBuilder.addStyle(
                                        ParagraphStyle(
                                            textIndent = TextIndent(firstLine = (_fontSize.value).sp),
                                            textAlign = TextAlign.Justify,
                                            lineHeight = (_fontSize.value * 1.5f).sp
                                        ),
                                        startLength,
                                        blockBuilder.length
                                    )
                                    elements.add(
                                        PageElement.TextElement(
                                            text = blockBuilder.toAnnotatedString(),
                                            isHeading = false
                                        )
                                    )
                                    Log.d(
                                        TAG,
                                        "[parseDocument] Added list item: '${
                                            blockBuilder.toAnnotatedString().text.take(30)
                                        }...'}"
                                    )
                                    addedElement = true
                                }

                                "blockquote" -> {
                                    blockBuilder.addStyle(
                                        ParagraphStyle(
                                            textIndent = TextIndent(firstLine = (_fontSize.value * 2).sp),
                                            textAlign = TextAlign.Justify,
                                            lineHeight = (_fontSize.value * 1.5f).sp
                                        ),
                                        startLength,
                                        blockBuilder.length
                                    )
                                    elements.add(
                                        PageElement.TextElement(
                                            text = blockBuilder.toAnnotatedString(),
                                            isHeading = false
                                        )
                                    )
                                    Log.d(
                                        TAG,
                                        "[parseDocument] Added blockquote: '${
                                            blockBuilder.toAnnotatedString().text.take(30)
                                        }...'}"
                                    )
                                    addedElement = true
                                }
                            }
                        }
                        if (tag in listOf("h1", "h2", "h3", "h4", "h5", "h6", "blockquote")) {
                            blockBuilder.pop()
                        }
                    } else {
                        val startLength = builder.length
                        when (tag) {
                            "b", "strong" -> {
                                builder.pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                                Log.d(TAG, "[parseDocument] Applied bold style")
                            }

                            "i", "em" -> {
                                builder.pushStyle(SpanStyle(fontStyle = FontStyle.Italic))
                                Log.d(TAG, "[parseDocument] Applied italic style")
                            }

                            "a" -> {
                                builder.pushStyle(SpanStyle(color = androidx.compose.ui.graphics.Color.Blue))
                                element.childNodes().forEach { child ->
                                    processNode(child, builder, depth + 1, isListItem, isHeading)
                                }
                                Log.d(
                                    TAG,
                                    "[parseDocument] Processed link: '${
                                        builder.toAnnotatedString().text.take(30)
                                    }...'}"
                                )
                            }

                            "img" -> {
                                var src = normalizePath(element.attr("src"))
                                val altText = element.attr("alt").ifBlank { null }
                                Log.d(TAG, "[parseDocument] Found image: src=$src, alt=$altText")
                                var imageData: ByteArray? = imageMap[src]
                                if (imageData == null) {
                                    val simpleSrc =
                                        element.attr("src").replace("\\", "/").replace("../", "")
                                    imageData = imageMap[simpleSrc]
                                    if (imageData != null) src = simpleSrc
                                }
                                if (imageData == null) {
                                    val manifestSrc = manifestItems.values.find {
                                        it.replace("\\", "/").endsWith(src)
                                    }
                                    if (manifestSrc != null) {
                                        imageData = imageMap[manifestSrc]
                                        if (imageData != null) src = manifestSrc
                                    }
                                }
                                if (imageData == null) {
                                    val filename = src.substringAfterLast("/")
                                    imageData =
                                        imageMap.entries.find { it.key.endsWith(filename) }?.value
                                }
                                imageData?.let {
                                    try {
                                        Log.d(
                                            TAG,
                                            "[parseDocument] Image data size: ${it.size} bytes"
                                        )
                                        val bitmap = BitmapFactory.decodeByteArray(it, 0, it.size)
                                        if (bitmap != null && bitmap.height > 10 && bitmap.width > 10) {
                                            val aspectRatio =
                                                bitmap.width.toFloat() / bitmap.height.toFloat()
                                            val scaleFactor = 1.5f
                                            val imageHeightPx: Float = if (lastScreenWidthPx > 0) {
                                                ((lastScreenWidthPx / aspectRatio) * scaleFactor).coerceAtMost(
                                                    1000f
                                                ).coerceAtLeast(100f)
                                            } else {
                                                (bitmap.height.toFloat() * scaleFactor).coerceAtMost(
                                                    1000f
                                                ).coerceAtLeast(100f)
                                            }
                                            Log.d(
                                                TAG,
                                                "[parseDocument] Image dimensions: width=${bitmap.width}, height=${bitmap.height}, calculated height=$imageHeightPx, aspectRatio=$aspectRatio"
                                            )
                                            elements.add(
                                                PageElement.ImageElement(
                                                    bitmap.asImageBitmap(),
                                                    imageHeightPx,
                                                    altText
                                                )
                                            )
                                            Log.d(
                                                TAG,
                                                "[parseDocument] Added image: src=$src, height=$imageHeightPx, alt=$altText"
                                            )
                                            addedElement = true
                                        } else {
                                            Log.w(
                                                TAG,
                                                "[parseDocument] Skipped invalid image: src=$src, width=${bitmap?.width ?: 0}, height=${bitmap?.height ?: 0}"
                                            )
                                        }
                                    } catch (e: Exception) {
                                        Log.e(
                                            TAG,
                                            "[parseDocument] Error decoding image $src: ${e.message}",
                                            e
                                        )
                                    }
                                } ?: Log.w(TAG, "[parseDocument] Image not found: $src")
                            }

                            "hr" -> {
                                elements.add(PageElement.SeparatorElement("---"))
                                Log.d(TAG, "[parseDocument] Added separator")
                                addedElement = true
                            }

                            "ul", "ol" -> {
                                // Обработка дочерних элементов (li)
                            }
                        }
                        if (tag !in listOf(
                                "img",
                                "hr",
                                "h1",
                                "h2",
                                "h3",
                                "h4",
                                "h5",
                                "h6",
                                "p",
                                "div",
                                "span",
                                "blockquote",
                                "li",
                                "a"
                            )
                        ) {
                            element.childNodes().forEach { child ->
                                addedElement = processNode(
                                    child,
                                    builder,
                                    depth + 1,
                                    isListItem,
                                    isHeading
                                ) || addedElement
                            }
                        }
                        if (tag in listOf("b", "strong", "i", "em", "a")) {
                            builder.pop()
                        }
                    }
                }
            }
            return addedElement
        }

        val processedText = mutableSetOf<String>()
        body.childNodes().forEach { node ->
            val builder = AnnotatedString.Builder()
            val added = processNode(node, builder, 0)
            val annotatedString = builder.toAnnotatedString()
            if (!added && annotatedString.isNotEmpty() && annotatedString.text !in processedText) {
                elements.add(
                    PageElement.TextElement(
                        text = annotatedString,
                        isHeading = false
                    )
                )
                processedText.add(annotatedString.text)
                Log.d(
                    TAG,
                    "[parseDocument] Added fallback text: '${annotatedString.text.take(30)}...'}"
                )
            }
        }

        return elements
    }
}

private fun String.replaceMultipleWhitespaces(): String {
    return replace("\\s+".toRegex(), " ").trim()
}