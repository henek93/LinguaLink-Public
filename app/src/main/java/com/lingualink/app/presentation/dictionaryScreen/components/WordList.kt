package com.lingualink.app.presentation.dictionaryScreen.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lingualink.app.R
import com.lingualink.app.domain.entity.Word
import com.lingualink.app.presentation.dictionaryScreen.DictionaryViewModel
import com.lingualink.app.presentation.mainScreen.components.WormLoadingScreen

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColumnScope.WordList(
    words: List<Word>,
    searchQuery: String,
    selectedFilter: String,
    isLoadingWords: Boolean,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    selectedWords: MutableList<Word>,
    isSelectionMode: Boolean,
    onWordClick: (Word) -> Unit,
    onWordLongPress: (Word) -> Unit,
    isDarkTheme: Boolean,
    viewModel: DictionaryViewModel
) {
    val allLanguages = stringResource(R.string.all_words)

    Text(
        text = stringResource(R.string.translations_count, words.size),
        fontSize = 14.sp,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp)
    )

    PullToRefreshBox(
        modifier = Modifier.weight(1f),
        isRefreshing = isRefreshing,
        onRefresh = onRefresh
    ) {
        if (isLoadingWords) {
            WormLoadingScreen()
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val filteredWords = words.filter {
                    val matchesQuery =
                        it.original.contains(searchQuery, ignoreCase = true) ||
                                it.translation.contains(searchQuery, ignoreCase = true)
                    val matchesFilter = when (selectedFilter) {
                        allLanguages -> true
                        "Russian" -> it.targetLanguage?.lowercase()?.contains("ru") == true
                        "Tatar" -> it.sourceLanguage?.lowercase()?.contains("tt") == true
                        else -> true
                    }
                    matchesQuery && matchesFilter
                }

                if (filteredWords.isEmpty()) {
                    item {
                        Text(
                            text = stringResource(R.string.no_words),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    items(filteredWords) { word ->
                        WordItem(
                            word = word,
                            isSelected = selectedWords.contains(word),
                            onLongPress = { onWordLongPress(word) },
                            onClick = { onWordClick(word) },
                            isDarkTheme = isDarkTheme,
                            viewModel = viewModel
                        )
                    }
                    item {
                        Spacer(modifier = Modifier.height(48.dp))
                    }
                }
            }
        }
    }
}