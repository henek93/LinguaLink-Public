package com.lingualink.app.workers

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.lingualink.app.data.local.AppDatabase
import com.lingualink.app.data.local.collections.toDomain
import com.lingualink.app.data.local.collections.toEntity
import com.lingualink.app.data.local.dictionary.WordCollectionCrossRefEntity
import com.lingualink.app.data.local.dictionary.toDomain
import com.lingualink.app.data.local.dictionary.toEntity
import com.lingualink.app.data.local.operations.EntityType
import com.lingualink.app.data.local.operations.OperationType
import com.lingualink.app.data.local.operations.PendingOperation
import com.lingualink.app.data.repositories.FirebaseAuthRepository
import com.lingualink.app.data.source.FirebaseCollectionDataSource
import com.lingualink.app.data.source.FirebaseDictionaryDataSource
import com.lingualink.app.domain.entity.AddWordToCollectionData
import com.lingualink.app.domain.entity.Collection
import com.lingualink.app.domain.entity.RemoveWordsFromCollectionData
import com.lingualink.app.domain.entity.Word
import com.google.firebase.Timestamp
import com.google.gson.Gson
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

@RequiresApi(Build.VERSION_CODES.O)
@HiltWorker
class SyncWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted params: WorkerParameters,
    private val db: AppDatabase,
    private val firebaseCollectionDataSource: FirebaseCollectionDataSource,
    private val firebaseDictionaryDataSource: FirebaseDictionaryDataSource,
    private val authRepository: FirebaseAuthRepository,
    private val gson: Gson
) : CoroutineWorker(context, params) {

    private val TAG = "SyncWorker"

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        Log.d(TAG, "doWork: Начало синхронизации")
        try {
            val pendingOperations = db.pendingOperationDao().getAll()
            Log.i(TAG, "doWork: Найдено ${pendingOperations.size} отложенных операций")

            for (operation in pendingOperations) {
                when (operation.entityType) {
                    EntityType.COLLECTION -> handleCollectionOperation(operation)
                    EntityType.WORD -> handleWordOperation(operation)
                }
                db.pendingOperationDao().delete(operation)
            }

            // Обновляем данные из Firestore после обработки локальных операций
            syncFromFirestore()

            Log.i(TAG, "doWork: Синхронизация завершена успешно")
            Result.success()
        } catch (e: Exception) {
            Log.e(TAG, "doWork: Ошибка синхронизации: ${e.message}", e)
            Result.retry()
        }
    }

    private suspend fun handleCollectionOperation(operation: PendingOperation) {
        when (operation.type) {
            OperationType.ADD_COLLECTION -> {
                val collection = gson.fromJson(operation.data, Collection::class.java)
                val firebaseId = firebaseCollectionDataSource.saveCollection(collection)
                db.collectionDao().update(collection.copy(firebaseId = firebaseId).toEntity())
                Log.d(
                    TAG,
                    "handleCollectionOperation: Коллекция ${collection.name} синхронизирована с firebaseId=$firebaseId"
                )
            }

            OperationType.DELETE_COLLECTION -> {
                val collection = gson.fromJson(operation.data, Collection::class.java)
                if (collection.firebaseId != null) {
                    firebaseCollectionDataSource.deleteCollection(collection.firebaseId!!)
                    Log.d(
                        TAG,
                        "handleCollectionOperation: Коллекция ${collection.name} удалена из Firestore"
                    )
                }
            }

            OperationType.ADD_WORD_TO_COLLECTION -> {
                try {
                    val data = gson.fromJson(operation.data, AddWordToCollectionData::class.java)
                    val collectionId = data.collectionId
                    val addedAt = data.addedAt
                    val collection = db.collectionDao().getAllCollections().first()
                        .find { it.id == collectionId }

                    if (collection?.firebaseId == null) {
                        Log.w(
                            TAG,
                            "handleCollectionOperation: Коллекция с id=$collectionId не найдена или нет firebaseId"
                        )
                        return
                    }

                    if (operation.isPendingWordSync) {
                        // Операция зависит от синхронизации слова
                        val localWordId = data.wordId
                        if (localWordId == null) {
                            Log.w(TAG, "handleCollectionOperation: wordId отсутствует в операции")
                            return
                        }
                        val word = db.wordDao().getWordById(localWordId)
                        if (word?.firebaseId.isNullOrEmpty()) {
                            Log.d(
                                TAG,
                                "handleCollectionOperation: Слово с локальным id=$localWordId еще не синхронизировано, операция отложена"
                            )
                            return
                        }
                        firebaseCollectionDataSource.addWordToCollection(
                            collection.firebaseId!!,
                            word.firebaseId!!,
                            addedAt
                        )
                        Log.d(
                            TAG,
                            "handleCollectionOperation: Слово ${word.firebaseId} добавлено в коллекцию $collectionId с addedAt=$addedAt"
                        )
                    } else {
                        // Стандартная операция
                        val wordFirebaseId = data.wordFirebaseId
                        if (wordFirebaseId == null) {
                            Log.w(
                                TAG,
                                "handleCollectionOperation: wordFirebaseId отсутствует в операции"
                            )
                            return
                        }
                        firebaseCollectionDataSource.addWordToCollection(
                            collection.firebaseId!!,
                            wordFirebaseId,
                            addedAt
                        )
                        Log.d(
                            TAG,
                            "handleCollectionOperation: Слово $wordFirebaseId добавлено в коллекцию $collectionId с addedAt=$addedAt"
                        )
                    }
                } catch (e: Exception) {
                    Log.e(
                        TAG,
                        "handleCollectionOperation: Ошибка обработки ADD_WORD_TO_COLLECTION: ${e.message}",
                        e
                    )
                }
            }

            OperationType.REMOVE_WORD_FROM_COLLECTION -> {
                val data = gson.fromJson(operation.data, RemoveWordsFromCollectionData::class.java)
                Log.d(
                    TAG,
                    "handleCollectionOperation: Обработка REMOVE_WORD_FROM_COLLECTION с данными: $data"
                )
                val wordFirebaseIds = data.wordIds
                val collectionId = data.collectionId
                Log.d(
                    TAG,
                    "handleCollectionOperation: Удаление слов $wordFirebaseIds из коллекции $collectionId"
                )
                val collection =
                    db.collectionDao().getAllCollections().first().find { it.id == collectionId }
                if (collection?.firebaseId != null) {
                    firebaseCollectionDataSource.removeWordsFromCollection(
                        collection.firebaseId!!,
                        wordFirebaseIds
                    )
                    Log.d(
                        TAG,
                        "handleCollectionOperation: Слова $wordFirebaseIds удалены из коллекции $collectionId в Firestore"
                    )
                } else {
                    Log.w(
                        TAG,
                        "handleCollectionOperation: Коллекция с id=$collectionId не найдена или нет firebaseId"
                    )
                }
            }
        }
    }

    private suspend fun handleWordOperation(operation: PendingOperation) {
        when (operation.type) {
            OperationType.ADD_WORD -> {
                val word = gson.fromJson(operation.data, Word::class.java)
                if (word.firebaseId.isNullOrEmpty()) {
                    val firebaseId = firebaseDictionaryDataSource.saveWord(word)
                    db.wordDao().update(word.copy(firebaseId = firebaseId).toEntity())
                    Log.d(
                        TAG,
                        "handleWordOperation: Слово ${word.original} синхронизировано с firebaseId=$firebaseId"
                    )
                } else {
                    Log.w(
                        TAG,
                        "handleWordOperation: Слово ${word.original} уже имеет firebaseId, пропускаем создание"
                    )
                }
            }

            OperationType.UPDATE_WORD -> {
                val word = gson.fromJson(operation.data, Word::class.java)
                if (!word.firebaseId.isNullOrEmpty()) {
                    firebaseDictionaryDataSource.saveWord(word)
                    Log.d(TAG, "handleWordOperation: Слово ${word.original} обновлено в Firestore")
                } else {
                    Log.w(
                        TAG,
                        "handleWordOperation: Слово ${word.original} не имеет firebaseId, создаем новое"
                    )
                    val firebaseId = firebaseDictionaryDataSource.saveWord(word)
                    db.wordDao().update(word.copy(firebaseId = firebaseId).toEntity())
                }
            }

            OperationType.DELETE_WORD -> {
                val word = gson.fromJson(operation.data, Word::class.java)
                if (!word.firebaseId.isNullOrEmpty()) {
                    firebaseDictionaryDataSource.deleteWord(word.firebaseId!!)
                    Log.d(TAG, "handleWordOperation: Слово ${word.original} удалено из Firestore")
                }
            }
        }
    }

    private suspend fun syncFromFirestore() {
        // Синхронизация коллекций
        firebaseCollectionDataSource.getCollections().first().let { firebaseCollections ->
            val localCollections =
                db.collectionDao().getAllCollections().first().map { it.toDomain(emptyList()) }
            Log.d(
                TAG,
                "syncFromFirestore: Получено ${firebaseCollections.size} коллекций из Firestore: ${firebaseCollections.map { it.name }}"
            )
            firebaseCollections.forEach { firebaseCollection ->
                Log.d(TAG, "syncFromFirestore: Синхронизация коллекции: $firebaseCollection")
                val localCollection =
                    localCollections.find { it.firebaseId == firebaseCollection.firebaseId }
                if (localCollection == null) {
                    val insertedId =
                        db.collectionDao().insertCollection(firebaseCollection.toEntity())
                    syncWordsForCollection(
                        insertedId,
                        firebaseCollection.words?.map { it["id"] ?: "" }?.filter { it.isNotEmpty() }
                    )
                } else {
                    db.collectionDao()
                        .update(firebaseCollection.toEntity().copy(id = localCollection.id))
                    syncWordsForCollection(
                        localCollection.id,
                        firebaseCollection.words?.map { it["id"] ?: "" }?.filter { it.isNotEmpty() }
                    )
                }
            }
            localCollections.forEach { localCollection ->
                if (localCollection.firebaseId != null && firebaseCollections.none { it.firebaseId == localCollection.firebaseId }) {
                    db.collectionDao().delete(localCollection.id)
                    Log.d(
                        TAG,
                        "syncFromFirestore: Удалена локальная коллекция ${localCollection.name} с id=${localCollection.id}"
                    )
                }
            }
        }

        // Синхронизация слов
        firebaseDictionaryDataSource.getWords().first().let { firebaseWords ->
            val localWords = db.wordDao().getAllWords().first().map { it.toDomain() }
            Log.d(
                TAG,
                "syncFromFirestore: Получено ${firebaseWords.size} слов из Firestore: ${firebaseWords.map { it.original }}"
            )
            Log.d(
                TAG,
                "syncFromFirestore: Локально найдено ${localWords.size} слов: ${localWords.map { it.original }}"
            )
            firebaseWords.forEach { firebaseWord ->
                val localWord = localWords.find { it.firebaseId == firebaseWord.firebaseId }
                if (localWord == null) {
                    val insertedId = db.wordDao().insert(firebaseWord.toEntity())
                    Log.d(
                        TAG,
                        "syncFromFirestore: Добавлено слово ${firebaseWord.original} с локальным id=$insertedId"
                    )
                } else {
                    db.wordDao().update(firebaseWord.toEntity().copy(id = localWord.id))
                    Log.d(
                        TAG,
                        "syncFromFirestore: Обновлено слово ${firebaseWord.original} с локальным id=${localWord.id}"
                    )
                }
            }
            localWords.forEach { localWord ->
                if (localWord.firebaseId != null && firebaseWords.none { it.firebaseId == localWord.firebaseId }) {
                    db.wordDao().delete(localWord.id)
                    Log.d(
                        TAG,
                        "syncFromFirestore: Удалено слово ${localWord.original} с локальным id=${localWord.id}"
                    )
                }
            }
        }
        try {
            authRepository.updateLastActionTimestamp(Timestamp.now())
        } catch (e: Exception) {
            Log.e(TAG, "syncFromFirestore: Ошибка обновления lastActionTimestamp: ${e.message}", e)
        }
        Log.i(TAG, "syncFromFirestore: Синхронизация завершена")
    }

    private suspend fun syncWordsForCollection(collectionId: Long, firebaseWordIds: List<String>?) {
        val localWordIds =
            db.collectionDao().getWordsForCollection(collectionId).first().map { it.id }
        val targetWordFirebaseIds = firebaseWordIds ?: emptyList()
        val existingWords = db.wordDao().getAllWords().first()
        targetWordFirebaseIds.forEach { wordFirebaseId ->
            val word = existingWords.find { it.firebaseId == wordFirebaseId }
            if (word != null && !localWordIds.contains(word.id)) {
                db.collectionDao().insertWordCollectionCrossRef(
                    WordCollectionCrossRefEntity(word.id, collectionId)
                )
                Log.d(
                    TAG,
                    "syncWordsForCollection: Добавлена связь слова ${word.original} с коллекцией $collectionId"
                )
            }
        }
        localWordIds.forEach { localWordId ->
            val localWord = existingWords.find { it.id == localWordId }
            if (localWord?.firebaseId != null && !targetWordFirebaseIds.contains(localWord.firebaseId)) {
                db.collectionDao().removeWordFromCollection(localWordId, collectionId)
                Log.d(
                    TAG,
                    "syncWordsForCollection: Удалена связь слова ${localWord.original} из коллекции $collectionId"
                )
            }
        }
    }
}