package com.lingualink.app.data.repositories

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.lingualink.app.data.local.AppDatabase
import com.lingualink.app.data.local.collections.toDomain
import com.lingualink.app.data.local.collections.toEntity
import com.lingualink.app.data.local.dictionary.WordCollectionCrossRefEntity
import com.lingualink.app.data.local.dictionary.toDomain
import com.lingualink.app.data.local.operations.EntityType
import com.lingualink.app.data.local.operations.OperationType
import com.lingualink.app.data.local.operations.PendingOperation
import com.lingualink.app.domain.entity.Collection
import com.lingualink.app.domain.entity.RemoveWordsFromCollectionData
import com.lingualink.app.domain.entity.Word
import com.lingualink.app.domain.repository.AuthRepository
import com.lingualink.app.domain.repository.CollectionRepository
import com.lingualink.app.domain.repository.NetworkRepository
import com.lingualink.app.workers.SyncWorker
import com.google.firebase.Timestamp
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@RequiresApi(Build.VERSION_CODES.O)
@Singleton
class CollectionRepositoryImpl @Inject constructor(
    private val db: AppDatabase,
    private val networkRepository: NetworkRepository,
    private val authRepository: AuthRepository,
    private val workManager: WorkManager,
    private val gson: Gson
) : CollectionRepository {

    private val TAG = "CollectionRepositoryImpl"
    private val collectionDao = db.collectionDao()
    private val pendingOperationDao = db.pendingOperationDao()
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    init {
        Log.d(TAG, "CollectionRepositoryImpl: Инициализация репозитория")
        startNetworkMonitoring()
    }

    private fun startNetworkMonitoring() {
        scope.launch {
            Log.d(TAG, "startNetworkMonitoring: Запуск мониторинга сети")
            networkRepository.getNetworkStateFlow()
                .debounce(2000)
                .collect { state ->
                    Log.d(
                        TAG,
                        "startNetworkMonitoring: Состояние сети: isConnected=${state.isConnected}"
                    )
                    if (state.isConnected) {
                        scheduleSyncWork()
                    }
                }
        }
    }

    override suspend fun syncCollectionsWithFirebase() {
        Log.d(TAG, "syncCollectionsWithFirebase: Начало синхронизации")
        scheduleSyncWork()
    }

    override suspend fun getAllCollections(): Flow<List<Collection>> {
        Log.d(TAG, "getAllCollections: Получение всех коллекций")
        return collectionDao.getAllCollectionsSortedByCreatedAt().map { entities ->
            val collections = entities.map { entity ->
                // Получаем слова с их addedAt из word_collection_cross_ref
                val crossRefs =
                    collectionDao.getWordsForCollection(entity.id).first().mapNotNull { word ->
                        val wordEntity = db.wordDao().getWordById(word.id)
                        if (wordEntity != null) {
                            val crossRef = db.collectionDao().getCollectionIdsForWord(word.id)
                                .map {
                                    WordCollectionCrossRefEntity(
                                        wordId = word.id,
                                        collectionId = it
                                    )
                                }
                                .find { it.collectionId == entity.id }
                            crossRef?.let {
                                mapOf(
                                    "id" to (wordEntity.firebaseId ?: ""),
                                    "addedAt" to crossRef.addedAt
                                )
                            }
                        } else {
                            null
                        }
                    }.filter { it["id"]?.isNotEmpty() == true }
                entity.toDomain(crossRefs)
            }
            Log.i(TAG, "getAllCollections: Возвращено ${collections.size} коллекций")
            collections
        }
    }

    override suspend fun addCollection(collection: Collection): Collection {
        Log.d(TAG, "addCollection: Добавление коллекции: ${collection.name}")
        val collectionWithTimestamp = collection.copy(createdAt = Instant.now().toString())
        val insertedId = collectionDao.insertCollection(collectionWithTimestamp.toEntity())
        val newCollection = collectionWithTimestamp.copy(id = insertedId)

        val operation = PendingOperation(
            type = OperationType.ADD_COLLECTION,
            entityId = insertedId,
            entityType = EntityType.COLLECTION,
            data = gson.toJson(newCollection),
            timestamp = System.currentTimeMillis()
        )
        pendingOperationDao.insert(operation)

        authRepository.updateLocalLastActionTimestamp(Timestamp.now())
        scheduleSyncWork()

        Log.i(TAG, "addCollection: Коллекция добавлена локально с id=$insertedId")
        return newCollection
    }

    override suspend fun addWordToCollections(word: Word, collectionIds: List<Long>) {
        Log.d(TAG, "addWordToCollections: Добавление слова ${word.id} в коллекции: $collectionIds")
        val addedAt = Instant.now().toString()
        collectionIds.forEach { collectionId ->
            collectionDao.insertWordCollectionCrossRef(
                WordCollectionCrossRefEntity(
                    wordId = word.id,
                    collectionId = collectionId,
                    addedAt = addedAt
                )
            )
            if (word.firebaseId.isNullOrEmpty()) {
                val operation = PendingOperation(
                    type = OperationType.ADD_WORD_TO_COLLECTION,
                    entityId = collectionId,
                    entityType = EntityType.COLLECTION,
                    data = gson.toJson(
                        mapOf(
                            "wordId" to word.id,
                            "collectionId" to collectionId,
                            "addedAt" to addedAt
                        )
                    ),
                    timestamp = System.currentTimeMillis(),
                    isPendingWordSync = true
                )
                pendingOperationDao.insert(operation)
            } else {
                val operation = PendingOperation(
                    type = OperationType.ADD_WORD_TO_COLLECTION,
                    entityId = collectionId,
                    entityType = EntityType.COLLECTION,
                    data = gson.toJson(
                        mapOf(
                            "wordFirebaseId" to word.firebaseId,
                            "collectionId" to collectionId,
                            "addedAt" to addedAt
                        )
                    ),
                    timestamp = System.currentTimeMillis(),
                    isPendingWordSync = false
                )
                pendingOperationDao.insert(operation)
            }
        }

        authRepository.updateLocalLastActionTimestamp(Timestamp.now())
        scheduleSyncWork()
    }

    override suspend fun removeWordFromCollection(word: Word, collectionId: Long) {
        Log.d(TAG, "removeWordFromCollection: Удаление слова ${word.id} из коллекции $collectionId")
        collectionDao.removeWordFromCollection(word.id, collectionId)

        val operation = PendingOperation(
            type = OperationType.REMOVE_WORD_FROM_COLLECTION,
            entityId = collectionId,
            entityType = EntityType.COLLECTION,
            data = gson.toJson(
                RemoveWordsFromCollectionData(
                    listOf(word.firebaseId ?: ""),
                    collectionId
                )
            ),
            timestamp = System.currentTimeMillis()
        )
        pendingOperationDao.insert(operation)

        authRepository.updateLocalLastActionTimestamp(Timestamp.now())
        scheduleSyncWork()
    }

    override suspend fun getWordsForCollection(collectionId: Long): List<Word> {
        Log.d(TAG, "getWordsForCollection: Получение слов для коллекции $collectionId")
        val words = collectionDao.getWordsForCollection(collectionId).first().map { it.toDomain() }
        Log.i(TAG, "getWordsForCollection: Возвращено ${words.size} слов")
        return words
    }

    override suspend fun removeWordsFromCollection(wordIds: List<Long>, collectionId: Long) {
        Log.d(TAG, "removeWordsFromCollection: Удаление слов $wordIds из коллекции $collectionId")
        val wordFirebaseIds = wordIds.mapNotNull { wordId ->
            db.wordDao().getWordById(wordId)?.firebaseId
        }
        wordIds.forEach { wordId ->
            collectionDao.removeWordFromCollection(wordId, collectionId)
        }
        val operationData = RemoveWordsFromCollectionData(wordFirebaseIds, collectionId)
        val operation = PendingOperation(
            type = OperationType.REMOVE_WORD_FROM_COLLECTION,
            entityId = collectionId,
            entityType = EntityType.COLLECTION,
            data = gson.toJson(operationData),
            timestamp = System.currentTimeMillis()
        )
        pendingOperationDao.insert(operation)
        authRepository.updateLocalLastActionTimestamp(Timestamp.now())
        scheduleSyncWork()
    }

    override suspend fun deleteCollections(collections: List<Collection>) {
        Log.d(TAG, "deleteCollections: Удаление коллекций: ${collections.map { it.name }}")
        collections.forEach { collection ->
            collectionDao.delete(collection.id)
            val operation = PendingOperation(
                type = OperationType.DELETE_COLLECTION,
                entityId = collection.id,
                entityType = EntityType.COLLECTION,
                data = gson.toJson(collection),
                timestamp = System.currentTimeMillis()
            )
            pendingOperationDao.insert(operation)
        }

        authRepository.updateLocalLastActionTimestamp(Timestamp.now())
        scheduleSyncWork()
    }

    private fun scheduleSyncWork() {
        Log.d(TAG, "scheduleSyncWork: Планирование фоновой синхронизации")
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val syncRequest = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(constraints)
            .build()
        workManager.enqueueUniqueWork(
            "sync_all",
            ExistingWorkPolicy.REPLACE,
            syncRequest
        )
        Log.i(TAG, "scheduleSyncWork: Запрос на синхронизацию добавлен в очередь")
    }

    override fun cancelSync() {
        Log.d(TAG, "cancelSync: Отмена синхронизации")
        scope.cancel()
        workManager.cancelUniqueWork("sync_all")
    }

    override suspend fun clearCache() {
        Log.d(TAG, "clearCache: Очистка кэша")
        cancelSync()
        pendingOperationDao.deleteAll()
    }
}