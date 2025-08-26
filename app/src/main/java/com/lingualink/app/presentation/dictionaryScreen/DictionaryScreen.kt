package com.lingualink.app.presentation.dictionaryScreen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lingualink.app.R
import com.lingualink.app.domain.entity.Word
import com.lingualink.app.presentation.dictionaryScreen.components.DeleteDialog
import com.lingualink.app.presentation.dictionaryScreen.components.DictionaryHeader
import com.lingualink.app.presentation.dictionaryScreen.components.FilterRow
import com.lingualink.app.presentation.dictionaryScreen.components.LearnButton
import com.lingualink.app.presentation.dictionaryScreen.components.SearchBar
import com.lingualink.app.presentation.dictionaryScreen.components.SelectionModeHeader
import com.lingualink.app.presentation.dictionaryScreen.components.WordList

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DictionaryScreen(
    paddingValues: PaddingValues,
    isDarkTheme: Boolean,
    onLearnClick: () -> Unit,
    onTestClick: () -> Unit,
    onItemClick: (wordId: Long) -> Unit
) {
    val viewModel: DictionaryViewModel = hiltViewModel()
    var searchQuery by remember { mutableStateOf("") }

    DictionaryContent(
        viewModel = viewModel,
        paddingValues = paddingValues,
        searchQuery = searchQuery,
        onSearchQueryChange = { searchQuery = it },
        onLearnClick = onLearnClick,
        onTestClick = onTestClick,
        isDarkTheme = isDarkTheme,
        onItemClick = onItemClick
    )
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun DictionaryContent(
    viewModel: DictionaryViewModel,
    paddingValues: PaddingValues,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onLearnClick: () -> Unit,
    onTestClick: () -> Unit,
    isDarkTheme: Boolean,
    onItemClick: (wordId: Long) -> Unit
) {
    val textAllWords = stringResource(R.string.all_words)
    var selectedFilter by remember { mutableStateOf(textAllWords) }
    val words by viewModel.words.collectAsState()
    val collections by viewModel.collections.collectAsState()
    val isLoadingWords by viewModel.isLoadingWords.collectAsState()
    val isLoadingCollections by viewModel.isLoadingCollections.collectAsState()
    val isRefreshing by viewModel.isRefreshing.collectAsState()
    val selectedWords = remember { mutableStateListOf<Word>() }
    val isSelectionMode by remember { derivedStateOf { selectedWords.isNotEmpty() } }
    var showCollectionsDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showManageCollectionsDialog by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel.selectedCollectionId) {
        val selectedCollectionId = viewModel.selectedCollectionId
        selectedFilter = if (selectedCollectionId == null) {
            textAllWords
        } else {
            collections.find { it.id == selectedCollectionId }?.name ?: textAllWords
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(paddingValues)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            if (isSelectionMode) {
                SelectionModeHeader(
                    selectedWordsCount = selectedWords.size,
                    onClose = { selectedWords.clear() },
                    onAddToCollection = { showCollectionsDialog = true },
                    onDelete = { showDeleteDialog = true })
            } else {
                DictionaryHeader()
            }

            SearchBar(
                query = searchQuery, onQueryChange = onSearchQueryChange
            )

            FilterRow(
                selectedFilter = selectedFilter,
                collections = collections,
                isLoadingCollections = isLoadingCollections,
                onFilterSelected = { filter, collectionId ->
                    selectedFilter = filter
                    viewModel.loadWordsForCollection(collectionId)
                },
                onManageCollections = { showManageCollectionsDialog = true })

            WordList(
                words = words,
                searchQuery = searchQuery,
                selectedFilter = selectedFilter,
                isLoadingWords = isLoadingWords,
                isRefreshing = isRefreshing,
                onRefresh = { viewModel.refreshData() },
                selectedWords = selectedWords,
                isSelectionMode = isSelectionMode,
                onWordClick = { word ->
                    if (isSelectionMode) {
                        if (selectedWords.contains(word)) selectedWords.remove(word)
                        else selectedWords.add(word)
                    } else {
                        onItemClick(word.id)
                    }
                },
                onWordLongPress = { word ->
                    if (selectedWords.contains(word)) selectedWords.remove(word)
                    else selectedWords.add(word)
                },
                isDarkTheme = isDarkTheme,
                viewModel = viewModel
            )
        }

        LearnButton(
            onClick = onLearnClick,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 4.dp)
        )

        if (showCollectionsDialog && selectedWords.isNotEmpty()) {
            CollectionsDialog(
                words = selectedWords.toList(), viewModel = viewModel, onDismiss = {
                    showCollectionsDialog = false
                    selectedWords.clear()
                })
        }

        if (showDeleteDialog) {
            DeleteDialog(
                selectedWordsCount = selectedWords.size,
                isInCollection = selectedFilter != textAllWords,
                collectionName = if (selectedFilter != textAllWords) selectedFilter else null,
                onDismiss = { showDeleteDialog = false },
                onDelete = { deleteFromCollection, deleteFromDictionary ->
                    if (deleteFromCollection && selectedFilter != textAllWords) {
                        viewModel.removeWordsFromCollection(selectedWords.toList(), selectedFilter)
                    }
                    if (deleteFromDictionary) {
                        selectedWords.forEach { word ->
                            viewModel.deleteWord(word)
                        }
                    }
                    selectedWords.clear()
                    showDeleteDialog = false
                })
        }

        if (showManageCollectionsDialog) {
            ManageCollectionsDialog(
                viewModel = viewModel, onDismiss = { showManageCollectionsDialog = false })
        }
    }
}