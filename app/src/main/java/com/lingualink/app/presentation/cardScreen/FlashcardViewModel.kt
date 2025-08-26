package com.lingualink.app.presentation.cardScreen

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lingualink.app.domain.entity.Word
import com.lingualink.app.domain.useCase.dictionary.word.AddWordUseCase
import com.lingualink.app.domain.useCase.dictionary.word.DeleteWordUseCase
import com.lingualink.app.domain.useCase.dictionary.word.GetWordDetailsUseCase
import com.lingualink.app.domain.useCase.dictionary.word.GetWordsUseCase
import com.lingualink.app.domain.useCase.translate.TranslateTextUseCase
import com.lingualink.app.utils.TextToSpeechUtil
import com.lingualink.app.utils.getTargetLanguage
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.time.LocalDate

@RequiresApi(Build.VERSION_CODES.O)
@HiltViewModel(assistedFactory = FlashcardViewModel.Factory::class)
class FlashcardViewModel @AssistedInject constructor(
    @Assisted("wordId") private val wordId: Long,
    private val translateTextUseCase: TranslateTextUseCase,
    private val getWordDetailsUseCase: GetWordDetailsUseCase,
    private val addWordUseCase: AddWordUseCase,
    private val deleteWordUseCase: DeleteWordUseCase,
    private val getWordsUseCase: GetWordsUseCase,
    @ApplicationContext private val context: Context,
    private val textToSpeechUtil: TextToSpeechUtil
) : ViewModel() {

    private val _screenState = MutableStateFlow<FlashcardScreenState>(FlashcardScreenState.Initial)
    val screenState: StateFlow<FlashcardScreenState> = _screenState.asStateFlow()

    private val _sourceText = MutableStateFlow("")
    val sourceText: StateFlow<String> = _sourceText.asStateFlow()

    private val _translatedText = MutableStateFlow("")
    val translatedText: StateFlow<String> = _translatedText.asStateFlow()

    private val _detectedLanguage = MutableStateFlow<String?>(null)
    val detectedLanguage: StateFlow<String?> = _detectedLanguage.asStateFlow()

    private val _sourceLanguage = MutableStateFlow<String?>(null)
    val sourceLanguage: StateFlow<String?> = _sourceLanguage.asStateFlow()

    private val _targetLanguage = MutableStateFlow(getTargetLanguage(context))
    val targetLanguage: StateFlow<String> = _targetLanguage.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _wordDetails = MutableStateFlow<Word?>(null)
    val wordDetails: StateFlow<Word?> = _wordDetails.asStateFlow()

    private val _isInDictionary = MutableStateFlow(false)
    val isInDictionary: StateFlow<Boolean> = _isInDictionary.asStateFlow()

    private val textInputFlow = MutableStateFlow("")
    private var debounceJob: Job? = null

    init {
        setupTextDebounce()
        loadInitialWord()
        observeWordUpdates()
        textToSpeechUtil.initialize()
    }

    private fun observeWordUpdates() {
        viewModelScope.launch {
            getWordsUseCase().collect { words ->
                val currentWord = words.find { it.id == wordId }
                if (currentWord != null) {
                    _wordDetails.value = currentWord
                    _sourceText.value = currentWord.original
                    _translatedText.value = currentWord.translation
                    _sourceLanguage.value = currentWord.sourceLanguage
                    _targetLanguage.value = currentWord.targetLanguage ?: getTargetLanguage(context)
                    _isLoading.value =
                        !isWordDataComplete(currentWord) // Проверяем, полные ли данные
                    checkIfInDictionary(currentWord.original, currentWord.translation)
                }
            }
        }
    }


    @OptIn(FlowPreview::class)
    private fun setupTextDebounce() {
        viewModelScope.launch {
            textInputFlow
                .debounce(900L)
                .collectLatest { newText ->
                    if (_sourceText.value.isBlank()) {
                        return@collectLatest
                    }
                    if (newText.isNotBlank() && newText != _wordDetails.value?.original) {
                        val words = getWordsUseCase().firstOrNull() ?: emptyList()
                        val localWord =
                            words.find { it.original == newText && isWordDataComplete(it) }
                        if (localWord != null) {
                            _wordDetails.value = localWord
                            _translatedText.value = localWord.translation
                            _sourceLanguage.value = localWord.sourceLanguage
                            _targetLanguage.value =
                                localWord.targetLanguage ?: getTargetLanguage(context)
                            _error.value = null
                            _isLoading.value = false
                            _screenState.value = FlashcardScreenState.Loaded
                            checkIfInDictionary(localWord.original, localWord.translation)
                        } else {
                            _isLoading.value = true
                            translate(newText)
                            fetchWordDetails(newText)
                        }
                    }
                }
        }
    }

    private fun loadInitialWord() {
        viewModelScope.launch {
            try {
                _screenState.value = FlashcardScreenState.Initial
                val words = getWordsUseCase().firstOrNull() ?: emptyList()
                val initialWord = words.find { it.id == wordId }
                if (initialWord != null) {
                    _sourceText.value = initialWord.original
                    _translatedText.value = initialWord.translation
                    _sourceLanguage.value = initialWord.sourceLanguage
                    _targetLanguage.value = initialWord.targetLanguage ?: getTargetLanguage(context)
                    _wordDetails.value = initialWord
                    _error.value = null
                    _isLoading.value = false
                    checkIfInDictionary(initialWord.original, initialWord.translation)

                    if (!isWordDataComplete(initialWord)) {
                        _isLoading.value = true
                        fetchWordDetails(initialWord.original)
                    }
                } else {
                    _error.value = "Слово не найдено"
                }
                _screenState.value = FlashcardScreenState.Loaded
            } catch (e: Exception) {
                _error.value = "Ошибка загрузки слова: ${e.message}"
                _screenState.value = FlashcardScreenState.Loaded
            }
        }
    }

    private fun isWordDataComplete(word: Word): Boolean {
        val hasBasicDetails = word.transcription != null && word.partOfSpeech != null
        val isVerb = word.partOfSpeech?.lowercase() == "verb"
        val isModalVerb = isVerb && word.original.lowercase() in listOf(
            "can", "could", "may", "might", "shall", "should", "will", "would", "must"
        )
        val hasVerbForms = if (isVerb && !isModalVerb) {
            word.forms != null && word.forms.isNotEmpty()
        } else {
            true // Для модальных глаголов и неглаголов формы не требуются
        }
        val hasOptionalDetails = word.examples != null && word.exampleTranslations != null &&
                word.synonyms != null && word.synonymTranslations != null &&
                word.phrases != null && word.phraseTranslations != null
        return hasBasicDetails && hasVerbForms && hasOptionalDetails
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun updateSourceText(newText: String) {
        _sourceText.value = newText
        if (newText.isBlank()) {
            debounceJob?.cancel()
            _translatedText.value = ""
            _wordDetails.value = null
            _detectedLanguage.value = null
            _sourceLanguage.value = null
            _error.value = null
            _isInDictionary.value = false
            _isLoading.value = false
            _screenState.value = FlashcardScreenState.Loaded
        } else {
            _isLoading.value = true
            _detectedLanguage.value = null // Сбрасываем при новом вводе
            textInputFlow.value = newText
        }
    }

    private fun translate(text: String) {
        debounceJob?.cancel()
        debounceJob = viewModelScope.launch {
            translateTextUseCase(
                text,
                _sourceLanguage.value,
                _targetLanguage.value
            ).onSuccess { result ->
                if (_sourceText.value.isBlank()) return@onSuccess
                _translatedText.value = result.translatedText
                _detectedLanguage.value = result.detectedLanguage
                if (_sourceLanguage.value == null && result.detectedLanguage != null) {
                    _sourceLanguage.value = result.detectedLanguage
                }
                _error.value = null
                checkIfInDictionary(_sourceText.value, result.translatedText)
            }.onFailure { throwable ->
                if (_sourceText.value.isBlank()) return@onFailure
                if (_translatedText.value.isEmpty()) {
                    _error.value = throwable.message
                }
            }
            if (_sourceText.value.isNotBlank()) {
                _isLoading.value = _wordDetails.value == null
                _screenState.value = FlashcardScreenState.Loaded
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun swapLanguagesAndTexts() {
        val tempText = _sourceText.value
        val tempLang = _sourceLanguage.value
        _sourceText.value = _translatedText.value
        _sourceLanguage.value = _targetLanguage.value
        _targetLanguage.value = tempLang ?: getTargetLanguage(context)
        _translatedText.value = tempText
        if (_sourceText.value.isNotBlank()) {
            _isLoading.value = true
            _detectedLanguage.value = null // Сбрасываем при переключении
            viewModelScope.launch {
                val words = getWordsUseCase().firstOrNull() ?: emptyList()
                val localWord =
                    words.find { it.original == _sourceText.value && isWordDataComplete(it) }
                if (localWord != null) {
                    _wordDetails.value = localWord
                    _translatedText.value = localWord.translation
                    _sourceLanguage.value = localWord.sourceLanguage
                    _targetLanguage.value = localWord.targetLanguage ?: getTargetLanguage(context)
                    _error.value = null
                    _isLoading.value = false
                    _screenState.value = FlashcardScreenState.Loaded
                    checkIfInDictionary(localWord.original, localWord.translation)
                } else {
                    translate(_sourceText.value)
                    fetchWordDetails(_sourceText.value)
                }
            }
        } else {
            _translatedText.value = ""
            _wordDetails.value = null
            _detectedLanguage.value = null
            _sourceLanguage.value = null
            _error.value = null
            _isInDictionary.value = false
            _isLoading.value = false
            _screenState.value = FlashcardScreenState.Loaded
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun fetchWordDetails(word: String) {
        viewModelScope.launch {
            getWordDetailsUseCase(
                word = word,
                sourceLanguage = _sourceLanguage.value ?: "en",
                targetLanguage = _targetLanguage.value
            ).collect { result ->
                if (_sourceText.value != word) return@collect
                result.onSuccess { detailedWord ->
                    val updatedWord = detailedWord.copy(
                        id = wordId,
                        isLearned = _wordDetails.value?.isLearned ?: false,
                        sourceLanguage = _sourceLanguage.value,
                        targetLanguage = _targetLanguage.value,
                        dueDate = _wordDetails.value?.dueDate ?: LocalDate.now().toString(),
                        lastReviewed = _wordDetails.value?.lastReviewed,
                        firebaseId = _wordDetails.value?.firebaseId
                    )
                    _wordDetails.value = updatedWord
                    if (_translatedText.value.isEmpty()) {
                        _translatedText.value = updatedWord.translation
                    }
                    _error.value = null
                    checkIfInDictionary(updatedWord.original, updatedWord.translation)
                }.onFailure { throwable ->
                    if (_wordDetails.value == null) {
                        _error.value = throwable.message
                    }
                }
                _isLoading.value = false
                _screenState.value = FlashcardScreenState.Loaded
            }
        }
    }

    private fun checkIfInDictionary(original: String, translation: String) {
        viewModelScope.launch {
            val words = getWordsUseCase().firstOrNull() ?: emptyList()
            _isInDictionary.value = words.any { it.original.trim() == original.trim() }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun toggleDictionaryEntry() {
        val currentWordDetails = _wordDetails.value
        if (currentWordDetails == null || _sourceText.value.isBlank() || _translatedText.value.isBlank()) {
            Toast.makeText(context, "Ошибка: текст или перевод пусты", Toast.LENGTH_SHORT).show()
            return
        }

        viewModelScope.launch {
            try {
                if (_isInDictionary.value) {
                    val wordToDelete = getWordsUseCase().firstOrNull()
                        ?.find { it.original.trim() == _sourceText.value.trim() }
                    wordToDelete?.let {
                        deleteWordUseCase(it)
                        _isInDictionary.value = false
                        Toast.makeText(context, "Слово удалено из словаря", Toast.LENGTH_SHORT)
                            .show()
                    }
                } else {
                    val wordToAdd = currentWordDetails.copy(
                        id = 0,
                        isLearned = false,
                        sourceLanguage = _sourceLanguage.value,
                        targetLanguage = _targetLanguage.value,
                        dueDate = LocalDate.now().toString(),
                        lastReviewed = null
                    )
                    addWordUseCase(wordToAdd)
                    _isInDictionary.value = true
                    Toast.makeText(context, "Слово добавлено в словарь", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Ошибка: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun speakText(text: String, languageCode: String?) {
        textToSpeechUtil.speak(text, languageCode)
    }

    fun copyText(text: String) {
        if (text.isBlank()) return
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val clip = ClipData.newPlainText("Flashcard Text", text)
        clipboard.setPrimaryClip(clip)
    }

    override fun onCleared() {
        super.onCleared()
        textToSpeechUtil.shutdown()
        debounceJob?.cancel()
    }

    @AssistedFactory
    interface Factory {
        fun create(@Assisted("wordId") wordId: Long): FlashcardViewModel
    }
}


sealed class FlashcardScreenState {
    object Initial : FlashcardScreenState()
    object Loaded : FlashcardScreenState()
}