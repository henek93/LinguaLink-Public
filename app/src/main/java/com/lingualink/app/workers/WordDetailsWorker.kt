package com.lingualink.app.workers

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.lingualink.app.data.local.AppDatabase
import com.lingualink.app.data.local.dictionary.toDomain
import com.lingualink.app.domain.entity.Word
import com.lingualink.app.domain.repository.DictionaryRepository
import com.lingualink.app.domain.repository.NetworkRepository
import com.lingualink.app.domain.repository.TranslationRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@HiltWorker
class WordDetailsWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted private val params: WorkerParameters,
    private val db: AppDatabase,
    private val translationRepository: TranslationRepository,
    private val dictionaryRepository: DictionaryRepository,
    private val networkRepository: NetworkRepository
) : CoroutineWorker(context, params) {

    private val TAG = "WordDetailsWorker"

    @RequiresApi(Build.VERSION_CODES.O)
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        try {
            val wordId = inputData.getLong(KEY_WORD_ID, 0L)
            if (wordId == 0L) {
                Log.e(TAG, "Invalid word ID")
                return@withContext Result.failure()
            }

            val word = db.wordDao().getWordById(wordId)?.toDomain()
            if (word == null) {
                Log.e(TAG, "Word with ID $wordId not found")
                return@withContext Result.failure()
            }
            Log.d(TAG, "Found word: $word, firebaseId: ${word.firebaseId}")

            // Проверяем, полные ли данные
            if (isWordDataComplete(word)) {
                Log.d(TAG, "Word $wordId already has complete details")
                return@withContext Result.success()
            }

            if (!networkRepository.getNetworkState().isConnected) {
                Log.d(TAG, "No network, retrying later")
                return@withContext Result.retry()
            }

            translationRepository.getWordInfo(
                word = word.original,
                sourceLanguage = word.sourceLanguage ?: "en",
                targetLanguage = word.targetLanguage ?: "ru"
            ).collect { result ->
                result.onSuccess { detailedWord ->
                    val updatedWord = word.copy(
                        transcription = detailedWord.transcription,
                        partOfSpeech = detailedWord.partOfSpeech,
                        isRegular = detailedWord.isRegular,
                        forms = detailedWord.forms,
                        examples = detailedWord.examples,
                        exampleTranslations = detailedWord.exampleTranslations,
                        synonyms = detailedWord.synonyms,
                        synonymTranslations = detailedWord.synonymTranslations,
                        phrases = detailedWord.phrases,
                        phraseTranslations = detailedWord.phraseTranslations,
                        firebaseId = word.firebaseId // Сохраняем существующий firebaseId
                    )
                    Log.d(TAG, "Updating word with new details: $updatedWord")
                    dictionaryRepository.updateWord(updatedWord)
                    Log.d(TAG, "Successfully updated word details for ${word.id}")
                }.onFailure { error ->
                    Log.e(TAG, "Failed to load word details: ${error.message}", error)
                    throw error
                }
            }
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "Error in WordDetailsWorker: ${e.message}", e)
            // Повторяем только для сетевых ошибок
            if (e is java.net.UnknownHostException || e is java.net.SocketTimeoutException) {
                Result.retry()
            } else {
                Result.failure()
            }
        }
    }

    private fun isWordDataComplete(word: Word): Boolean {
        val hasBasicDetails = word.transcription != null && word.partOfSpeech != null
        val isVerb = word.partOfSpeech?.lowercase() == "verb"
        val hasVerbForms = if (isVerb) {
            word.forms != null && word.forms.isNotEmpty()
        } else {
            true
        }
        val hasOptionalDetails = word.examples != null && word.exampleTranslations != null &&
                word.synonyms != null && word.synonymTranslations != null &&
                word.phrases != null && word.phraseTranslations != null
        return hasBasicDetails && hasVerbForms && hasOptionalDetails
    }

    companion object {
        const val KEY_WORD_ID = "word_id"
    }
}