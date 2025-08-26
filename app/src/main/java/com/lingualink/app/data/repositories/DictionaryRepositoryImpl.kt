package com.lingualink.app.data.repositories

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.lingualink.app.data.local.AppDatabase
import com.lingualink.app.data.local.dictionary.toDomain
import com.lingualink.app.data.local.dictionary.toEntity
import com.lingualink.app.data.local.operations.EntityType
import com.lingualink.app.data.local.operations.OperationType
import com.lingualink.app.data.local.operations.PendingOperation
import com.lingualink.app.data.source.FirebaseDictionaryDataSource
import com.lingualink.app.domain.entity.RemoveWordsFromCollectionData
import com.lingualink.app.domain.entity.Word
import com.lingualink.app.domain.repository.AuthRepository
import com.lingualink.app.domain.repository.DictionaryRepository
import com.lingualink.app.domain.repository.NetworkRepository
import com.lingualink.app.utils.SpacedRepetitionScheduler
import com.lingualink.app.workers.SyncWorker
import com.lingualink.app.workers.WordDetailsWorker
import com.google.firebase.Timestamp
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@RequiresApi(Build.VERSION_CODES.O)
@Singleton
class DictionaryRepositoryImpl @Inject constructor(
    private val db: AppDatabase,
    private val firebaseDataSource: FirebaseDictionaryDataSource,
    private val networkRepository: NetworkRepository,
    private val authRepository: AuthRepository,
    private val spacedRepetitionScheduler: SpacedRepetitionScheduler,
    private val workManager: WorkManager,
    private val gson: Gson
) : DictionaryRepository {

    private val TAG = "DictionaryRepositoryImpl"
    private val wordDao = db.wordDao()
    private val pendingOperationDao = db.pendingOperationDao()
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    init {
        Log.d(TAG, "DictionaryRepositoryImpl: Инициализация репозитория")
        startSyncMonitoring()
    }

    private fun startSyncMonitoring() {
        scope.launch {
            Log.d(TAG, "startSyncMonitoring: Запуск мониторинга сети")
            networkRepository.getNetworkStateFlow().collect { state ->
                Log.d(
                    TAG,
                    "startSyncMonitoring: Состояние сети: isConnected = ${state.isConnected}"
                )
                if (state.isConnected) {
                    scheduleSyncWork()
                }
            }
        }
    }

    override suspend fun syncWithFirebase() {
        Log.d(TAG, "syncWithFirebase: Запуск синхронизации")
        scheduleSyncWork()
    }

    override suspend fun getAllWords(): Flow<List<Word>> {
        Log.d(TAG, "getAllWords: Получение всех слов")
        return wordDao.getAllWordsSortedByCreatedAt().map { entities ->
            val words = entities.map { it.toDomain() }
            Log.i(TAG, "getAllWords: Возвращено ${words.size} слов")
            words
        }
    }

    override suspend fun addWord(word: Word): Word {
        Log.d(TAG, "addWord: Добавление слова: ${word.original}")
        val wordWithTimestamp = word.copy(createdAt = Instant.now().toString())
        Log.d(TAG, "addWord: Время добавления: ${Instant.now()}")
        val entity = spacedRepetitionScheduler.initializeNewWord(wordWithTimestamp).toEntity()
        val insertedId = wordDao.insert(entity)
        val newWord = wordWithTimestamp.copy(id = insertedId)

        val operation = PendingOperation(
            type = OperationType.ADD_WORD,
            entityId = insertedId,
            entityType = EntityType.WORD,
            data = gson.toJson(newWord),
            timestamp = System.currentTimeMillis()
        )
        pendingOperationDao.insert(operation)

        loadWordDetailsInBackground(newWord)

        authRepository.updateLocalLastActionTimestamp(Timestamp.now())
        scheduleSyncWork()

        Log.i(TAG, "addWord: Слово добавлено локально с id = $insertedId")
        return newWord
    }

    override suspend fun loadWordDetailsInBackground(word: Word) {
        Log.d(
            TAG,
            "loadWordDetailsInBackground: Запуск фоновой загрузки деталей для слова ${word.id}"
        )
        val workRequest = OneTimeWorkRequestBuilder<WordDetailsWorker>()
            .setInputData(workDataOf(WordDetailsWorker.KEY_WORD_ID to word.id))
            .build()
        workManager.enqueueUniqueWork(
            "load_word_detail_${word.id}",
            ExistingWorkPolicy.APPEND,
            workRequest
        )
        Log.i(TAG, "loadWordDetailsInBackground: Запрос на загрузку деталей добавлен в очередь")
    }

    override suspend fun updateWord(word: Word) {
        Log.d(TAG, "updateWord: Обновление слова: ${word.original}, firebaseId: ${word.firebaseId}")

        // Проверяем, есть ли слово в локальной базе с firebaseId
        val existingWord = db.wordDao().getWordById(word.id)?.toDomain()
        val wordToUpdate =
            if (existingWord?.firebaseId != null && word.firebaseId.isNullOrEmpty()) {
                word.copy(firebaseId = existingWord.firebaseId) // Сохраняем существующий firebaseId
            } else {
                word
            }

        // Обновляем слово в локальной базе данных
        db.wordDao().update(wordToUpdate.toEntity())

        // Создаем операцию для синхронизации
        val operation = PendingOperation(
            type = OperationType.UPDATE_WORD,
            entityId = wordToUpdate.id,
            entityType = EntityType.WORD,
            data = gson.toJson(wordToUpdate),
            timestamp = System.currentTimeMillis()
        )
        db.pendingOperationDao().insert(operation)

        // Если есть сеть, пытаемся синхронизировать сразу
        if (networkRepository.getNetworkState().isConnected) {
            try {
                val firebaseId = firebaseDataSource.saveWord(wordToUpdate)
                if (wordToUpdate.firebaseId.isNullOrEmpty()) {
                    // Обновляем локальную базу с новым firebaseId, если он был пустым
                    db.wordDao().update(wordToUpdate.copy(firebaseId = firebaseId).toEntity())
                }
                Log.d(
                    TAG,
                    "updateWord: Слово синхронизировано с Firestore, firebaseId = $firebaseId"
                )
            } catch (e: Exception) {
                Log.e(TAG, "updateWord: Ошибка синхронизации с Firestore: ${e.message}")
            }
        }

        scheduleSyncWork()
        authRepository.updateLocalLastActionTimestamp(Timestamp.now())
    }

    override suspend fun deleteWord(word: Word) {
        Log.d(TAG, "deleteWord: Удаление слова: ${word.original}")

        // Получаем коллекции, в которых содержится слово
        val collectionIds = db.collectionDao().getCollectionsForWord(word.id).map { it.id }
        Log.d(TAG, "deleteWord: Слово ${word.original} найдено в коллекциях: $collectionIds")

        // Удаляем локальные связи слова с коллекциями
        db.collectionDao().clearWordCollectionCrossRefsForWord(word.id)

        // Удаляем слово из локальной базы данных
        wordDao.delete(word.id)

        // Создаем PendingOperation для удаления слова
        val wordOperation = PendingOperation(
            type = OperationType.DELETE_WORD,
            entityId = word.id,
            entityType = EntityType.WORD,
            data = gson.toJson(word),
            timestamp = System.currentTimeMillis()
        )
        pendingOperationDao.insert(wordOperation)

        // Создаем PendingOperation для удаления слова из коллекций в Firestore
        collectionIds.forEach { collectionId ->
            if (word.firebaseId != null) {
                val operation = PendingOperation(
                    type = OperationType.REMOVE_WORD_FROM_COLLECTION,
                    entityId = collectionId,
                    entityType = EntityType.COLLECTION,
                    data = gson.toJson(
                        RemoveWordsFromCollectionData(
                            wordIds = listOf(word.firebaseId!!),
                            collectionId = collectionId
                        )
                    ),
                    timestamp = System.currentTimeMillis()
                )
                pendingOperationDao.insert(operation)
                Log.d(
                    TAG,
                    "deleteWord: Создана операция для удаления слова ${word.firebaseId} из коллекции $collectionId"
                )
            }
        }

        authRepository.updateLocalLastActionTimestamp(Timestamp.now())
        scheduleSyncWork()
    }

    private fun scheduleSyncWork() {
        Log.d(TAG, "scheduleSyncWork: Планирование синхронизации")
        val syncRequest = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(
                Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            )
            .build()
        workManager.enqueueUniqueWork(
            "sync_all",
            ExistingWorkPolicy.REPLACE,
            syncRequest
        )
    }

    override suspend fun clearCache() {
        Log.d(TAG, "clearCache: Очистка кэша")
        cancelSync()
        pendingOperationDao.deleteAll()
    }

    override fun cancelSync() {
        Log.d(TAG, "cancelSync: Отмена синхронизации")
        scope.cancel()
        workManager.cancelUniqueWork("sync_all")
    }
}