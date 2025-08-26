package com.lingualink.app.presentation.translate

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import com.lingualink.app.presentation.dictionaryScreen.DictionaryViewModel
import com.lingualink.app.presentation.translate.сomponents.ActionButtons
import com.lingualink.app.presentation.translate.сomponents.AddToCollectionsBottomSheet
import com.lingualink.app.presentation.translate.сomponents.DictionaryAndCloseButtons
import com.lingualink.app.presentation.translate.сomponents.LanguageSelector
import com.lingualink.app.presentation.translate.сomponents.TextInputField
import com.lingualink.app.presentation.translate.сomponents.TranslatedText
import com.lingualink.app.utils.getTargetLanguage

@RequiresApi(Build.VERSION_CODES.R)
@Composable
fun TranslationDialog(
    selectedText: String,
    onDismiss: () -> Unit,
    translationViewModel: TranslationViewModel = hiltViewModel(),
    dictionaryViewModel: DictionaryViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val showCollectionsSheet by translationViewModel.showCollectionsSheet
    val addedWord by translationViewModel.addedWord
    val isLoading by translationViewModel.isLoading
    val words by dictionaryViewModel.words.collectAsState()

    LaunchedEffect(selectedText) {
        if (selectedText.isNotBlank()) {
            translationViewModel.updateSourceText(
                selectedText.trim().replaceFirstChar { it.uppercase() })
        }
    }

    val scale = remember { Animatable(0f) }
    val alpha = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        scale.animateTo(1f, animationSpec = tween(300))
        alpha.animateTo(1f, animationSpec = tween(300))
    }

    val configuration = LocalConfiguration.current
    val maxHeight = (configuration.screenHeightDp * 0.8).dp

    val isInDictionary by remember(
        translationViewModel.sourceText.value,
        translationViewModel.translatedText.value,
        words
    ) {
        derivedStateOf {
            words.any {
                it.original == translationViewModel.sourceText.value &&
                        it.translation == translationViewModel.translatedText.value
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = true)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = maxHeight)
                .background(
                    color = MaterialTheme.colorScheme.surface,
                    shape = RoundedCornerShape(16.dp)
                )
                .scale(scale.value)
                .alpha(alpha.value)
                .padding(16.dp)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                item {
                    LanguageSelector(
                        sourceLanguage = translationViewModel.sourceLanguage.value,
                        targetLanguage = translationViewModel.targetLanguage.value,
                        isLoading = isLoading,
                        onSwapLanguages = {
                            val tempSourceLang = translationViewModel.sourceLanguage.value
                            val tempTargetLang = translationViewModel.targetLanguage.value
                            translationViewModel.sourceLanguage.value = tempTargetLang
                            translationViewModel.targetLanguage.value = tempSourceLang
                                ?: getTargetLanguage(context)
                            val tempText = translationViewModel.sourceText.value
                            translationViewModel.sourceText.value =
                                translationViewModel.translatedText.value
                            translationViewModel.translatedText.value = ""
                            translationViewModel.translate(translationViewModel.sourceText.value)
                        }
                    )
                }
                item {
                    TextInputField(
                        text = translationViewModel.sourceText.value,
                        onTextChange = translationViewModel::updateSourceText
                    )
                }
                item {
                    ActionButtons(
                        onSpeak = {
                            translationViewModel.speakText(
                                translationViewModel.sourceText.value,
                                translationViewModel.sourceLanguage.value
                            )
                        },
                        onCopy = {
                            translationViewModel.copyText(translationViewModel.sourceText.value)
                        },
                        isSourceText = true
                    )
                }
                item {
                    HorizontalDivider(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                    )
                }
                item {
                    TranslatedText(
                        error = translationViewModel.error.value,
                        translatedText = translationViewModel.translatedText.value
                    )
                }
                item {
                    ActionButtons(
                        onSpeak = {
                            translationViewModel.speakText(
                                translationViewModel.translatedText.value,
                                translationViewModel.targetLanguage.value
                            )
                        },
                        onCopy = {
                            translationViewModel.copyText(translationViewModel.translatedText.value)
                        },
                        isSourceText = false
                    )
                }
                item {
                    DictionaryAndCloseButtons(
                        isInDictionary = isInDictionary,
                        isAddingToDictionary = translationViewModel.isAddingToDictionary.value,
                        onToggleDictionary = {
                            translationViewModel.toggleDictionaryEntry(
                                isInDictionary,
                                dictionaryViewModel
                            )
                        },
                        onClose = onDismiss
                    )
                }
            }
        }
    }

    AnimatedVisibility(visible = showCollectionsSheet && addedWord != null) {
        addedWord?.let { word ->
            AddToCollectionsBottomSheet(
                word = word,
                viewModel = dictionaryViewModel,
                onDismiss = {
                    translationViewModel.showCollectionsSheet.value = false
                    translationViewModel.addedWord.value = null
                }
            )
        }
    }
}