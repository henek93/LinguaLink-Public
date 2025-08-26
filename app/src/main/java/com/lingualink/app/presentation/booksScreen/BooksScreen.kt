package com.lingualink.app.presentation.booksScreen

import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import com.lingualink.app.R
import com.lingualink.app.domain.entity.Book
import com.lingualink.app.presentation.booksScreen.components.ActionButtons
import com.lingualink.app.presentation.booksScreen.components.BookGrid
import com.lingualink.app.presentation.booksScreen.components.BooksTopAppBar
import com.lingualink.app.presentation.booksScreen.components.DeleteBooksDialog
import com.lingualink.app.utils.AdCounterManager
import com.lingualink.app.utils.InterstitialAdManager

private const val TAG = "BooksScreen"

@Composable
fun BooksScreen(
    paddingValues: PaddingValues,
    navigateToReading: (Int) -> Unit,
    viewModel: BooksViewModel = hiltViewModel()
) {
    val books by viewModel.books.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val hasSelected = books.any { it.selected }
    val context = LocalContext.current
    val adCounterManager = remember { AdCounterManager(context) }
    val interstitialAdManager = remember {
        InterstitialAdManager(
            context,
            adUnitId = "R-M-16080346-4"
        )
    }

    LaunchedEffect(Unit) {
        interstitialAdManager.loadAd()
    }

    val pickFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            viewModel.addBookFromUri(it) {
                adCounterManager.reset()
                interstitialAdManager.loadAndShow {
                    Log.d(TAG, "Interstitial ad dismissed after adding book")
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            BooksTopAppBar(
                bookCount = books.size,
                onAddClick = { pickFileLauncher.launch("application/epub+zip") },
                onMenuClick = { /* TODO */ }
            )

            ActionButtons(
                hasSelected = hasSelected,
                onDeleteClick = { viewModel.deleteSelectedBooks() },
                onClearSelectionClick = { viewModel.clearSelection() }
            )

            when {
                isLoading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                books.isEmpty() -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(stringResource(R.string.no_books_message))
                    }
                }

                else -> {
                    var showDeleteDialog by remember { mutableStateOf(false) }
                    var longPressedBook by remember { mutableStateOf<Book?>(null) }

                    BookGrid(
                        books = books,
                        onBookClick = { book ->
                            if (hasSelected) viewModel.toggleBookSelection(book.id)
                            else navigateToReading(book.id)
                        },
                        onBookLongClick = { book ->
                            longPressedBook = book
                            showDeleteDialog = true
                        },
                        modifier = Modifier.weight(1f)
                    )

                    DeleteBooksDialog(
                        visible = showDeleteDialog,
                        onConfirm = {
                            showDeleteDialog = false
                            longPressedBook?.let { viewModel.deleteBook(it) }
                            longPressedBook = null
                        },
                        onDismiss = {
                            showDeleteDialog = false
                            longPressedBook = null
                        }
                    )
                }
            }
        }
    }
}