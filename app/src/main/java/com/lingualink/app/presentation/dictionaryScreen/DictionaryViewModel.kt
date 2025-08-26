package com.lingualink.app.presentation.dictionaryScreen

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lingualink.app.domain.entity.Collection
import com.lingualink.app.domain.entity.Word
import com.lingualink.app.domain.useCase.dictionary.SyncDataUseCase
import com.lingualink.app.domain.useCase.dictionary.collection.CollectionUseCases
import com.lingualink.app.domain.useCase.dictionary.word.AddWordUseCase
import com.lingualink.app.domain.useCase.dictionary.word.DeleteWordUseCase
import com.lingualink.app.domain.useCase.dictionary.word.GetWordsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

private val TAG = "DictionaryViewModel"

@RequiresApi(Build.VERSION_CODES.O)
@HiltViewModel
class DictionaryViewModel @Inject constructor(
    private val getWordsUseCase: GetWordsUseCase,
    private val addWordUseCase: AddWordUseCase,
    private val deleteWordUseCase: DeleteWordUseCase,
    private val collectionUseCases: CollectionUseCases,
    private val syncDataUseCase: SyncDataUseCase
) : ViewModel() {

    private val _words = MutableStateFlow<List<Word>>(emptyList())
    val words: StateFlow<List<Word>> = _words.asStateFlow()

    private val _collections = MutableStateFlow<List<Collection>>(emptyList())
    val collections: StateFlow<List<Collection>> = _collections.asStateFlow()

    private val _isLoadingWords = MutableStateFlow(false)
    val isLoadingWords: StateFlow<Boolean> = _isLoadingWords.asStateFlow()

    private val _isLoadingCollections = MutableStateFlow(false)
    val isLoadingCollections: StateFlow<Boolean> = _isLoadingCollections.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _selectedCollectionId = mutableStateOf<Long?>(null)
    val selectedCollectionId: Long? get() = _selectedCollectionId.value

    private val _isInitialSyncComplete = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            syncDataInBackground()
            loadCollections()
            loadWordsForCollection(_selectedCollectionId.value)
        }
    }

    private suspend fun syncDataInBackground() {
        Log.d(TAG, "Starting background sync")
        _isLoadingWords.value = true
        _isLoadingCollections.value = true
        try {
            syncDataUseCase()
            _isInitialSyncComplete.value = true
            Log.d(TAG, "Sync completed")
        } catch (e: Exception) {
            Log.e(TAG, "Sync error: ${e.message}", e)
        } finally {
            _isLoadingWords.value = false
            _isLoadingCollections.value = false
        }
    }

    fun refreshData() {
        viewModelScope.launch {
            Log.d(TAG, "Starting refreshData")
            _isRefreshing.value = true
            try {
                syncDataUseCase()
                loadCollections()
                loadWordsForCollection(_selectedCollectionId.value)
                Log.d(TAG, "refreshData completed")
            } catch (e: Exception) {
                Log.e(TAG, "Error refreshing data: ${e.message}", e)
            } finally {
                _isLoadingWords.value = false
                _isLoadingCollections.value = false
                delay(300)
                _isRefreshing.value = false
                Log.d(TAG, "refreshData finished, isRefreshing set to false")
            }
        }
    }

    private fun loadCollections() {
        viewModelScope.launch {
            _isLoadingCollections.value = true
            try {
                collectionUseCases.getAllCollections()
                    .catch { e ->
                        Log.e(TAG, "Collections flow error: ${e.message}", e)
                        emit(emptyList())
                    }
                    .collect { collectionList ->
                        _collections.value = collectionList
                        Log.d(TAG, "Loaded collections: ${_collections.value}")
                        _isLoadingCollections.value = false
                    }
            } catch (e: Exception) {
                Log.e(TAG, "Critical error loading collections: ${e.message}", e)
                _collections.value = emptyList()
                _isLoadingCollections.value = false
            }
        }
    }

    fun addCollection(collection: Collection) {
        viewModelScope.launch {
            collectionUseCases.addCollection(collection)
            loadCollections()
        }
    }

    fun loadWordsForCollection(collectionId: Long?) {
        viewModelScope.launch {
            Log.d(TAG, "Loading words for collectionId: $collectionId")
            _isLoadingWords.value = true
            _selectedCollectionId.value = collectionId
            try {
                if (!_isInitialSyncComplete.value) {
                    Log.d(TAG, "Waiting for initial sync to complete")
                    _isInitialSyncComplete.first { it }
                }
                if (collectionId == null) {
                    val wordList = getWordsUseCase().first()
                    Log.d(TAG, "Retrieved all words: $wordList")
                    _words.value = wordList
                } else {
                    val wordsForCollection = collectionUseCases.getWordsForCollection(collectionId)
                    Log.d(TAG, "Retrieved words for collection $collectionId: $wordsForCollection")
                    _words.value = wordsForCollection
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error loading words: ${e.message}", e)
                _words.value = emptyList()
            } finally {
                _isLoadingWords.value = false
                Log.d(TAG, "Words loading completed")
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun deleteCollections(collections: List<Collection>) {
        viewModelScope.launch {
            try {
                _isLoadingCollections.value = true
                collectionUseCases.deleteCollections(collections)
                loadCollections()
                if (collections.any { it.id == _selectedCollectionId.value }) {
                    _selectedCollectionId.value = null
                    loadWordsForCollection(null)
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error deleting collections: ${e.message}", e)
            } finally {
                _isLoadingCollections.value = false
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun removeWordsFromCollection(words: List<Word>, collectionName: String) {
        viewModelScope.launch {
            val collection = _collections.value.find { it.name == collectionName }
            collection?.let {
                val wordIds = words.map { it.id }
                Log.d(TAG, "Removing words $wordIds from collection ${it.name}")
                try {
                    _isLoadingWords.value = true
                    collectionUseCases.removeWordsFromCollection(wordIds, it.id)
                    loadWordsForCollection(_selectedCollectionId.value)
                    loadCollections()
                } catch (e: Exception) {
                    Log.e(TAG, "Error removing words: ${e.message}", e)
                } finally {
                    _isLoadingWords.value = false
                }
            } ?: Log.w(TAG, "Collection $collectionName not found")
        }
    }

    fun addWordToCollections(word: Word, collectionIds: List<Long>) {
        viewModelScope.launch {
            try {
                _isLoadingCollections.value = true
                collectionUseCases.addWordToCollections(word, collectionIds)
                val updatedCollections = collectionUseCases.getAllCollections().first()
                _collections.value = updatedCollections
                loadWordsForCollection(_selectedCollectionId.value)
            } catch (e: Exception) {
                Log.e(TAG, "Error adding word: ${e.message}", e)
            } finally {
                _isLoadingCollections.value = false
            }
        }
    }

    fun deleteWord(word: Word) {
        viewModelScope.launch {
            Log.d(TAG, "Starting deletion of word: $word")
            _isLoadingWords.value = true
            deleteWordUseCase(word)
            Log.d(TAG, "Word deleted locally via use case")
            launch { syncDataUseCase() }
            loadWordsForCollection(_selectedCollectionId.value)
            _isLoadingWords.value = false
            Log.d(TAG, "Words updated in UI after deletion: ${_words.value}")
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun addWordFromTranslation(
        original: String,
        translation: String,
        sourceLanguage: String?,
        targetLanguage: String,
        onWordAdded: (Word) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val word = Word(
                    original = original,
                    translation = translation,
                    isLearned = false,
                    sourceLanguage = sourceLanguage,
                    targetLanguage = targetLanguage,
                    transcription = null,
                    partOfSpeech = null,
                    isRegular = null,
                    forms = emptyList(),
                    examples = emptyList(),
                    exampleTranslations = emptyList(),
                    synonyms = emptyList(),
                    synonymTranslations = emptyList(),
                    phrases = emptyList(),
                    phraseTranslations = emptyList(),
                    dueDate = LocalDate.now().toString(),
                    lastReviewed = null
                )
                val savedWord = addWordUseCase(word)
                Log.d(
                    TAG,
                    "Word added from translation: ${savedWord.original}, id: ${savedWord.id}"
                )
                loadWordsForCollection(_selectedCollectionId.value)
                launch { syncDataUseCase() }
                onWordAdded(savedWord)
            } catch (e: Exception) {
                Log.e(TAG, "Error adding word from translation: ${e.message}", e)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        _collections.value = emptyList()
        _words.value = emptyList()
        Log.d(TAG, "ViewModel cleared")
    }

}