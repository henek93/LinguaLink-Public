package com.lingualink.app.presentation.learnWord

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lingualink.app.domain.entity.Word
import com.lingualink.app.domain.useCase.dictionary.word.GetWordsToLearnUseCase
import com.lingualink.app.domain.useCase.dictionary.word.ReviewWordUseCase
import com.lingualink.app.utils.TextToSpeechUtil
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@RequiresApi(Build.VERSION_CODES.O)
@HiltViewModel
class LearnWordViewModel @Inject constructor(
    private val getWordsToLearnUseCase: GetWordsToLearnUseCase,
    private val reviewWordUseCase: ReviewWordUseCase,
    private val textToSpeechUtil: TextToSpeechUtil
) : ViewModel() {

    private val _wordsToLearn = MutableStateFlow<List<Word>>(emptyList())
    val wordsToLearn: StateFlow<List<Word>> = _wordsToLearn

    private val _currentWordIndex = MutableStateFlow(0)
    val currentWordIndex: StateFlow<Int> = _currentWordIndex

    private val _isCorrect = MutableStateFlow<Boolean?>(null)
    val isCorrect: StateFlow<Boolean?> = _isCorrect
    val userInput = mutableStateOf("")

    init {
        loadWordsToLearn()
        textToSpeechUtil.initialize()
    }

    fun speakText(text: String, languageCode: String?) {
        textToSpeechUtil.speak(text, languageCode)
    }

    private fun loadWordsToLearn() {
        viewModelScope.launch {
            val words = getWordsToLearnUseCase()
            _wordsToLearn.value = words
            _currentWordIndex.value = 0
        }
    }

    fun nextWord(onFinished: () -> Unit = {}) {
        if (_currentWordIndex.value < _wordsToLearn.value.size - 1) {
            _currentWordIndex.value += 1
            userInput.value = ""
        } else {
            onFinished()
        }
    }

    fun checkInput() {
        val currentWord = _wordsToLearn.value.getOrNull(_currentWordIndex.value) ?: return
        val isCorrect = userInput.value.trim().equals(currentWord.translation, ignoreCase = true)
        viewModelScope.launch {
            _isCorrect.value = isCorrect
            if (isCorrect) {
                val newInterval = (currentWord.interval + 1).coerceAtMost(30)
                val updatedWord = currentWord.copy(
                    interval = newInterval,
                    easeFactor = (currentWord.easeFactor + 0.1f).coerceAtMost(3.0f)
                )
                reviewWordUseCase(updatedWord, 5)
            } else {
                val newInterval = (currentWord.interval - 1).coerceAtLeast(1)
                val updatedWord = currentWord.copy(
                    interval = newInterval,
                    easeFactor = (currentWord.easeFactor - 0.1f).coerceAtLeast(1.3f)
                )
                reviewWordUseCase(updatedWord, 0)
            }
            delay(1000) // Пауза для отображения результата
            _isCorrect.value = null
            userInput.value = ""
            nextWord()
        }
    }

    fun onSwipeRight() {
        val currentWord = _wordsToLearn.value.getOrNull(_currentWordIndex.value) ?: return
        viewModelScope.launch {
            val newInterval = (currentWord.interval + 1).coerceAtMost(30)
            val updatedWord = currentWord.copy(
                interval = newInterval,
                easeFactor = (currentWord.easeFactor + 0.1f).coerceAtMost(3.0f)
            )
            reviewWordUseCase(updatedWord, 5)
        }
    }

    fun onSwipeLeft() {
        val currentWord = _wordsToLearn.value.getOrNull(_currentWordIndex.value) ?: return
        viewModelScope.launch {
            val newInterval = (currentWord.interval - 1).coerceAtLeast(1)
            val updatedWord = currentWord.copy(
                interval = newInterval,
                easeFactor = (currentWord.easeFactor - 0.1f).coerceAtLeast(1.3f)
            )
            reviewWordUseCase(updatedWord, 0)
        }
    }

    override fun onCleared() {
        super.onCleared()
        textToSpeechUtil.shutdown()
    }
}