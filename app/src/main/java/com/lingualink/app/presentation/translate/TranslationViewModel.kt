package com.lingualink.app.presentation.translate

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lingualink.app.domain.entity.Word
import com.lingualink.app.domain.useCase.dictionary.word.LoadWordDetailsInBackgroundUseCase
import com.lingualink.app.domain.useCase.translate.TranslateTextUseCase
import com.lingualink.app.presentation.dictionaryScreen.DictionaryViewModel
import com.lingualink.app.utils.TextToSpeechUtil
import com.lingualink.app.utils.getTargetLanguage
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TranslationViewModel @Inject constructor(
    private val translateTextUseCase: TranslateTextUseCase,
    @ApplicationContext private val context: Context,
    private val textToSpeechUtil: TextToSpeechUtil,
    private val loadWordDetailsInBackgroundUseCase: LoadWordDetailsInBackgroundUseCase
) : ViewModel() {

    private val TAG = "TranslationViewModel"

    val sourceText = mutableStateOf("")
    val translatedText = mutableStateOf("")
    val detectedLanguage = mutableStateOf<String?>(null)
    val sourceLanguage = mutableStateOf<String?>(null)
    val targetLanguage = mutableStateOf(getTargetLanguage(context))
    val error = mutableStateOf<String?>(null)
    val isLoading = mutableStateOf(false)
    val wordDetails = mutableStateOf<Word?>(null)
    val isAddingToDictionary = mutableStateOf(false)
    val addedWord = mutableStateOf<Word?>(null)
    val showCollectionsSheet = mutableStateOf(false)

    init {
        textToSpeechUtil.initialize()
    }


    fun updateSourceText(newText: String) {
        Log.d(TAG, "Updating source text to: $newText")
        sourceText.value = newText
        wordDetails.value = null
        detectedLanguage.value = null
        translate(newText)
    }

    fun translate(text: String) {
        Log.d(TAG, "Translating text: $text")
        if (text.isBlank()) {
            Log.d(TAG, "Text is blank, clearing translated text")
            translatedText.value = ""
            detectedLanguage.value = null
            sourceLanguage.value = null
            return
        }
        viewModelScope.launch {
            isLoading.value = true
            translateTextUseCase(
                text,
                sourceLanguage.value,
                targetLanguage.value
            ).onSuccess { result ->
                Log.d(TAG, "Translation successful: ${result.translatedText}")
                translatedText.value = result.translatedText
                detectedLanguage.value = result.detectedLanguage
                if (sourceLanguage.value == null && result.detectedLanguage != null) {
                    sourceLanguage.value = result.detectedLanguage
                    Log.d(TAG, "Source language auto-detected as: ${result.detectedLanguage}")
                }
                error.value = null
            }.onFailure { throwable ->
                Log.e(TAG, "Translation failed: ${throwable.message}")
                error.value = throwable.message
                translatedText.value = ""
                detectedLanguage.value = null
            }
            isLoading.value = false
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun toggleDictionaryEntry(
        isInDictionary: Boolean,
        dictionaryViewModel: DictionaryViewModel,
        onWordAdded: (Word) -> Unit = {}
    ) {
        Log.d(TAG, "toggleDictionaryEntry called, isInDictionary: $isInDictionary")
        if (sourceText.value.isNotBlank() && translatedText.value.isNotBlank()) {
            viewModelScope.launch {
                isAddingToDictionary.value = true
                try {
                    if (isInDictionary) {
                        Log.d(TAG, "Word is in dictionary, attempting to delete")
                        val wordToDelete = dictionaryViewModel.words.value.find {
                            it.original == sourceText.value && it.translation == translatedText.value
                        }
                        wordToDelete?.let {
                            Log.d(TAG, "Deleting word: ${it.original}")
                            dictionaryViewModel.deleteWord(it)
                            Toast.makeText(context, "Слово удалено из словаря", Toast.LENGTH_SHORT)
                                .show()
                        }
                    } else {
                        Log.d(TAG, "Word not in dictionary, adding via DictionaryViewModel")
                        dictionaryViewModel.addWordFromTranslation(
                            original = sourceText.value,
                            translation = translatedText.value,
                            sourceLanguage = sourceLanguage.value,
                            targetLanguage = targetLanguage.value
                        ) { savedWord ->
                            addedWord.value = savedWord
                            showCollectionsSheet.value = true
                            Toast.makeText(context, "Слово добавлено в словарь", Toast.LENGTH_SHORT)
                                .show()
                            viewModelScope.launch {
                                Log.d(
                                    TAG,
                                    "Launching loadWordDetailsInBackgroundUseCase for word: ${savedWord.id}"
                                )
                                loadWordDetailsInBackgroundUseCase(savedWord)
                            }
                            onWordAdded(savedWord)
                        }
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error in toggleDictionaryEntry: ${e.message}", e)
                    Toast.makeText(context, "Ошибка: ${e.message}", Toast.LENGTH_SHORT).show()
                } finally {
                    isAddingToDictionary.value = false
                }
            }
        } else if (isAddingToDictionary.value) {
            Log.w(TAG, "Operation in progress, showing wait toast")
            Toast.makeText(context, "Подождите, операция выполняется", Toast.LENGTH_SHORT).show()
        } else {
            Log.w(TAG, "Source or translated text is empty")
            Toast.makeText(context, "Ошибка: текст или перевод пусты", Toast.LENGTH_SHORT).show()
        }
    }

    fun speakText(text: String, languageCode: String?) {
        Log.d(TAG, "Speaking text: $text, languageCode: $languageCode")
        textToSpeechUtil.speak(text, languageCode)
    }

    fun copyText(text: String) {
        Log.d(TAG, "Copying text: $text")
        if (text.isBlank()) return
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Translated Text", text)
        clipboard.setPrimaryClip(clip)
        Log.d(TAG, "Text copied to clipboard")
    }

    override fun onCleared() {
        Log.d(TAG, "ViewModel cleared, shutting down TextToSpeechUtil")
        super.onCleared()
        textToSpeechUtil.shutdown()
    }
}