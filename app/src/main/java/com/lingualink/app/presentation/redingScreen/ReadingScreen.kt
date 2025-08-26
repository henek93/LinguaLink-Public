package com.lingualink.app.presentation.redingScreen

import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lingualink.app.R
import com.lingualink.app.presentation.redingScreen.components.ChapterDialog
import com.lingualink.app.presentation.redingScreen.components.ReadingContent
import com.lingualink.app.presentation.redingScreen.components.ReadingMenu
import com.lingualink.app.presentation.translate.TranslationDialog
import kotlinx.coroutines.launch

@RequiresApi(Build.VERSION_CODES.R)
@Composable
fun ReadingScreen(
    paddingValues: PaddingValues,
    bookId: Int,
    navigateBack: () -> Unit,
    viewModel: ReadingViewModel = hiltViewModel()
) {
    val density = LocalDensity.current
    var screenWidthPx by remember { mutableFloatStateOf(0f) }
    val fontSize by viewModel.fontSize.collectAsState()
    val lineHeight = fontSize * 1.5f

    val bookContent by viewModel.bookContent.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val readingProgress by viewModel.readingProgress.collectAsState()
    val chapterList by viewModel.chapterList.collectAsState()
    val currentBook by viewModel.currentBook.collectAsState()

    var isMenuVisible by remember { mutableStateOf(false) }
    var isTextSelectionActive by remember { mutableStateOf(false) }
    var showChapterDialog by remember { mutableStateOf(false) }
    val scrollState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    var isTranslationDialogShown by remember { mutableStateOf(false) }
    var selectedText by remember { mutableStateOf("") }

    val textCopied = stringResource(R.string.text_copied)

    LaunchedEffect(bookId, bookContent, isLoading, currentBook) {
        if (!isLoading && bookContent.isNotEmpty() && currentBook != null) {
            if (currentBook?.readingIndex ?: 0 > 0) {
                coroutineScope.launch {
                    scrollState.scrollToItem(
                        index = currentBook!!.readingIndex,
                        scrollOffset = currentBook!!.readingOffset
                    )
                }
            }
        }
    }

    LaunchedEffect(
        scrollState.firstVisibleItemIndex,
        scrollState.firstVisibleItemScrollOffset,
        bookContent.size
    ) {
        if (bookContent.isNotEmpty()) {
            viewModel.updateReadingProgress(
                bookId = bookId,
                firstVisibleItemIndex = scrollState.firstVisibleItemIndex,
                totalItemsCount = bookContent.size
            )
        }
    }

    LaunchedEffect(bookId) {
        viewModel.loadBookById(bookId)
    }

    LaunchedEffect(fontSize, screenWidthPx) {
        if (screenWidthPx > 0 && !isLoading) {
            viewModel.updateTextHeights(screenWidthPx, fontSize, lineHeight)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = {
                        if (isTextSelectionActive) {
                            isTextSelectionActive = false
                        } else {
                            isMenuVisible = !isMenuVisible
                        }
                    },
                    onLongPress = { isTextSelectionActive = true }
                )
            }
            .onGloballyPositioned { coordinates ->
                screenWidthPx = coordinates.size.width.toFloat()
                viewModel.updateScreenWidth(screenWidthPx)
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (isLoading || bookContent.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(50.dp)
                    )
                }
            } else {
                if (isTextSelectionActive) {
                    CustomSelectionContainer(
                        onCopyRequested = {
                            Toast.makeText(
                                context,
                                textCopied,
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        onTranslateRequested = { text ->
                            selectedText = text
                            isTranslationDialogShown = true
                        },
                        onSelectAllRequested = { isTextSelectionActive = false }
                    ) { toolbarHidden ->
                        ReadingContent(
                            bookContent = bookContent,
                            fontSize = fontSize,
                            density = density,
                            scrollState = scrollState,
                            viewModel = viewModel
                        )
                    }
                } else {
                    ReadingContent(
                        bookContent = bookContent,
                        fontSize = fontSize,
                        density = density,
                        scrollState = scrollState,
                        viewModel = viewModel
                    )
                }
            }
        }

        ReadingMenu(
            isVisible = isMenuVisible,
            viewModel = viewModel,
            onChapterMenuClick = { showChapterDialog = true },
            readingProgress = readingProgress,
            chapterTitle = getCurrentChapterTitle(scrollState.firstVisibleItemIndex, bookContent),
            remainingPages = calculateRemainingPages(
                scrollState.firstVisibleItemIndex,
                bookContent.size
            ),
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        if (showChapterDialog) {
            ChapterDialog(
                chapterList = chapterList,
                onDismiss = { showChapterDialog = false },
                onChapterSelected = { /* Обработать выбор главы, если нужно */ }
            )
        }

        if (isTranslationDialogShown) {
            TranslationDialog(
                selectedText = selectedText,
                onDismiss = {
                    isTranslationDialogShown = false
                    selectedText = ""
                }
            )
        }
    }
}

@Composable
private fun getCurrentChapterTitle(
    firstVisibleItemIndex: Int,
    bookContent: List<PageElement>
): String {
    var currentChapter = stringResource(R.string.default_chapter)
    for (i in 0..firstVisibleItemIndex) {
        if (i < bookContent.size && bookContent[i] is PageElement.ChapterElement) {
            currentChapter = (bookContent[i] as PageElement.ChapterElement).title
        }
    }
    return currentChapter
}

private fun calculateRemainingPages(firstVisibleItemIndex: Int, totalItems: Int): Int {
    return (totalItems - firstVisibleItemIndex).coerceAtLeast(0)
}