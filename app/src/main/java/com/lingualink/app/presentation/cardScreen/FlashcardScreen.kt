package com.lingualink.app.presentation.cardScreen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lingualink.app.R
import com.lingualink.app.presentation.cardScreen.components.ExamplesSection
import com.lingualink.app.presentation.cardScreen.components.FlashcardTopAppBar
import com.lingualink.app.presentation.cardScreen.components.FormsSection
import com.lingualink.app.presentation.cardScreen.components.PhrasesSection
import com.lingualink.app.presentation.cardScreen.components.ShimmerSectionPlaceholder
import com.lingualink.app.presentation.cardScreen.components.SynonymsSection
import com.lingualink.app.presentation.cardScreen.components.TranslationCard

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashcardScreen(
    wordId: Long,
    flashcardViewModel: FlashcardViewModel = hiltViewModel(
        creationCallback = { factory: FlashcardViewModel.Factory ->
            factory.create(wordId)
        }),
    onBackRowClicked: () -> Unit
) {
    val screenState by flashcardViewModel.screenState.collectAsState()
    val sourceText by flashcardViewModel.sourceText.collectAsState()
    val translatedText by flashcardViewModel.translatedText.collectAsState()
    val sourceLanguage by flashcardViewModel.sourceLanguage.collectAsState()
    val targetLanguage by flashcardViewModel.targetLanguage.collectAsState()
    val error by flashcardViewModel.error.collectAsState()
    val isLoading by flashcardViewModel.isLoading.collectAsState()
    val word by flashcardViewModel.wordDetails.collectAsState()
    val isInDictionary by flashcardViewModel.isInDictionary.collectAsState()

    when (screenState) {
        is FlashcardScreenState.Initial -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        is FlashcardScreenState.Loaded -> {
            Scaffold(
                topBar = { FlashcardTopAppBar(onBackClick = onBackRowClicked) },
                containerColor = MaterialTheme.colorScheme.surface
            ) { paddingValues ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        TranslationCard(
                            sourceText = sourceText,
                            translatedText = translatedText,
                            sourceLanguage = sourceLanguage,
                            targetLanguage = targetLanguage,
                            error = error,
                            isLoading = isLoading,
                            word = word,
                            isInDictionary = isInDictionary,
                            onSourceTextChange = flashcardViewModel::updateSourceText,
                            onSwapLanguages = flashcardViewModel::swapLanguagesAndTexts,
                            onSpeakSource = {
                                flashcardViewModel.speakText(
                                    sourceText, sourceLanguage
                                )
                            },
                            onSpeakTranslation = {
                                flashcardViewModel.speakText(
                                    translatedText, targetLanguage
                                )
                            },
                            onCopySource = { flashcardViewModel.copyText(sourceText) },
                            onCopyTranslation = { flashcardViewModel.copyText(translatedText) },
                            onToggleDictionary = flashcardViewModel::toggleDictionaryEntry
                        )
                    }

                    if (isLoading && sourceText.isNotEmpty()) {
                        items(2) {
                            ShimmerSectionPlaceholder()
                        }
                    } else {
                        word?.forms?.takeIf { it.isNotEmpty() }?.let { forms ->
                            item {
                                FormsSection(
                                    forms = forms, initialTab = stringResource(R.string.present_tab)
                                )
                            }
                        }
                        word?.examples?.takeIf { it.isNotEmpty() }?.let { examples ->
                            item {
                                ExamplesSection(
                                    examples = examples, translations = word!!.exampleTranslations
                                )
                            }
                        }
                        word?.synonyms?.takeIf { it.isNotEmpty() }?.let { synonyms ->
                            item {
                                SynonymsSection(
                                    synonyms = synonyms, translations = word!!.synonymTranslations
                                )
                            }
                        }
                        word?.phrases?.takeIf { it.isNotEmpty() }?.let { phrases ->
                            item {
                                PhrasesSection(
                                    phrases = phrases, translations = word!!.phraseTranslations
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}