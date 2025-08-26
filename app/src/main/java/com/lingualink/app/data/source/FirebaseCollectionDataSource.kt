package com.lingualink.app.data.source

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import com.lingualink.app.domain.entity.Collection
import com.lingualink.app.domain.repository.AuthRepository
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Source
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.time.Instant
import javax.inject.Inject

class FirebaseCollectionDataSource @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firebaseFirestore: FirebaseFirestore,
    private val authRepository: AuthRepository
) {

    private val TAG = "FirebaseCollectionDataSource"

    private fun getUserId(): String? {
        val userId = firebaseAuth.currentUser?.uid
        if (userId == null) {
            Log.w(TAG, "getUserId: Нет авторизованного пользователя")
        } else {
            Log.d(TAG, "getUserId: Получен userId = $userId")
        }
        return userId
    }

    suspend fun saveCollection(collection: Collection): String {
        Log.d(TAG, "saveCollection: Попытка сохранить коллекцию: $collection")
        val userId = getUserId() ?: throw IllegalStateException("Нет авторизованного пользователя")
        val collectionsRef = firebaseFirestore.collection("users").document(userId).collection("collections")
        val collectionDoc = if (collection.firebaseId.isNullOrEmpty()) {
            Log.d(TAG, "saveCollection: Создание новой коллекции для userId = $userId")
            collectionsRef.document()
        } else {
            Log.d(TAG, "saveCollection: Обновление существующей коллекции с firebaseId = ${collection.firebaseId}")
            collectionsRef.document(collection.firebaseId!!)
        }
        val firebaseId = collectionDoc.id
        val collectionWithFirebaseId = collection.copy(firebaseId = firebaseId)
        try {
            collectionDoc.set(collectionWithFirebaseId).await()
            authRepository.updateLastActionTimestamp(Timestamp.now())
            Log.d(TAG, "saveCollection: Коллекция успешно сохранена с firebaseId = $firebaseId")
        } catch (e: Exception) {
            Log.e(TAG, "saveCollection: Ошибка сохранения коллекции с firebaseId = $firebaseId: ${e.message}", e)
            throw e
        }
        return firebaseId
    }

    fun getCollections(): Flow<List<Collection>> = callbackFlow {
        Log.d(TAG, "getCollections: Запуск получения коллекций")
        val userId = getUserId() ?: run {
            Log.w(TAG, "getCollections: Нет userId, возвращаем пустой список")
            trySend(emptyList()).isSuccess
            close()
            return@callbackFlow
        }
        val collectionsRef = firebaseFirestore.collection("users").document(userId).collection("collections")
        Log.d(TAG, "getCollections: Установка слушателя для userId = $userId с источником SERVER")

        val listener = collectionsRef
            .addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
                if (error != null) {
                    Log.e(TAG, "getCollections: Ошибка получения коллекций: ${error.message}", error)
                    close(error)
                    return@addSnapshotListener
                }
                val isFromCache = snapshot?.metadata?.isFromCache ?: true
                Log.d(TAG, "getCollections: Снимок получен, метаданные: isFromCache=$isFromCache, документов=${snapshot?.documents?.size ?: 0}")

                if (isFromCache) {
                    Log.d(TAG, "getCollections: Данные из кэша, ожидаем серверные данные")
                    return@addSnapshotListener
                }

                val collections = snapshot?.documents?.mapNotNull { doc ->
                    val collection = doc.toObject(Collection::class.java)?.copy(firebaseId = doc.id)
                    Log.d(TAG, "getCollections: Обработана коллекция: $collection")
                    collection
                } ?: emptyList()
                Log.i(TAG, "getCollections: Отправлено ${collections.size} коллекций в Flow")
                trySend(collections).isSuccess
            }

        collectionsRef.get(Source.SERVER).addOnSuccessListener { snapshot ->
            val initialCollections = snapshot.documents.mapNotNull { doc ->
                val collection = doc.toObject(Collection::class.java)?.copy(firebaseId = doc.id)
                Log.d(TAG, "getCollections: Изначально обработана коллекция: $collection")
                collection
            }
            Log.i(TAG, "getCollections: Изначально отправлено ${initialCollections.size} коллекций в Flow")
            trySend(initialCollections).isSuccess
        }.addOnFailureListener { error ->
            Log.e(TAG, "getCollections: Ошибка получения данных с сервера: ${error.message}", error)
            close(error)
        }

        awaitClose {
            Log.d(TAG, "getCollections: Слушатель удалён")
            listener.remove()
        }
    }

    suspend fun deleteCollection(firebaseId: String) {
        Log.d(TAG, "deleteCollection: Попытка удалить коллекцию с firebaseId = $firebaseId")
        val userId = getUserId() ?: return
        try {
            firebaseFirestore.collection("users").document(userId)
                .collection("collections").document(firebaseId).delete().await()
            authRepository.updateLastActionTimestamp(Timestamp.now())
            Log.d(TAG, "deleteCollection: Коллекция успешно удалена: $firebaseId")
        } catch (e: Exception) {
            Log.e(TAG, "deleteCollection: Ошибка удаления коллекции с firebaseId = $firebaseId: ${e.message}", e)
            throw e
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun addWordToCollection(collectionFirebaseId: String, wordFirebaseId: String, addedAt: String = Instant.now().toString()) {
        Log.d(TAG, "addWordToCollection: Добавление слова $wordFirebaseId в коллекцию $collectionFirebaseId")
        val userId = getUserId() ?: return
        val collectionRef = firebaseFirestore.collection("users").document(userId)
            .collection("collections").document(collectionFirebaseId)

        try {
            firebaseFirestore.runTransaction { transaction ->
                val snapshot = transaction.get(collectionRef)
                val currentWords = snapshot.get("words") as? List<Map<String, String>> ?: emptyList()
                Log.d(TAG, "addWordToCollection: Текущие слова в коллекции: $currentWords")
                if (!currentWords.any { it["id"] == wordFirebaseId }) {
                    val newWord = mapOf(
                        "id" to wordFirebaseId,
                        "addedAt" to addedAt
                    )
                    transaction.update(collectionRef, "words", currentWords + newWord)
                    Log.d(TAG, "addWordToCollection: Слово $wordFirebaseId добавлено с addedAt=$addedAt")
                } else {
                    Log.d(TAG, "addWordToCollection: Слово $wordFirebaseId уже есть в коллекции")
                }
            }.await()
            authRepository.updateLastActionTimestamp(Timestamp.now())
            Log.i(TAG, "addWordToCollection: Время последнего действия обновлено в Firebase")
        } catch (e: Exception) {
            Log.e(TAG, "addWordToCollection: Ошибка добавления слова $wordFirebaseId в коллекцию $collectionFirebaseId: ${e.message}", e)
            throw e
        }
    }

    suspend fun addWordsToCollection(collectionFirebaseId: String, words: List<Map<String, String>>) {
        Log.d(TAG, "addWordsToCollection: Добавление слов $words в коллекцию $collectionFirebaseId")
        val userId = getUserId() ?: return
        val collectionRef = firebaseFirestore.collection("users").document(userId)
            .collection("collections").document(collectionFirebaseId)

        try {
            firebaseFirestore.runTransaction { transaction ->
                val snapshot = transaction.get(collectionRef)
                val currentWords = snapshot.get("words") as? List<Map<String, String>> ?: emptyList()
                Log.d(TAG, "addWordsToCollection: Текущие слова: $currentWords")
                val newWords = (currentWords + words).distinctBy { it["id"] }
                transaction.update(collectionRef, "words", newWords)
                Log.d(TAG, "addWordsToCollection: Обновленные слова: $newWords")
            }.await()
            authRepository.updateLastActionTimestamp(Timestamp.now())
            Log.i(TAG, "addWordsToCollection: Время последнего действия обновлено в Firebase")
        } catch (e: Exception) {
            Log.e(TAG, "addWordsToCollection: Ошибка добавления слов $words в коллекцию $collectionFirebaseId: ${e.message}", e)
            throw e
        }
    }

    suspend fun removeWordFromCollection(collectionFirebaseId: String, wordFirebaseId: String) {
        Log.d(TAG, "removeWordFromCollection: Удаление слова $wordFirebaseId из коллекции $collectionFirebaseId")
        val userId = getUserId() ?: return
        val collectionRef = firebaseFirestore.collection("users").document(userId)
            .collection("collections").document(collectionFirebaseId)

        try {
            firebaseFirestore.runTransaction { transaction ->
                val snapshot = transaction.get(collectionRef)
                val currentWords = snapshot.get("words") as? List<Map<String, String>> ?: emptyList()
                Log.d(TAG, "removeWordFromCollection: Текущие слова: $currentWords")
                val updatedWords = currentWords.filterNot { it["id"] == wordFirebaseId }
                transaction.update(collectionRef, "words", updatedWords)
                Log.d(TAG, "removeWordFromCollection: Обновленные слова: $updatedWords")
            }.await()
            authRepository.updateLastActionTimestamp(Timestamp.now())
            Log.i(TAG, "removeWordFromCollection: Время последнего действия обновлено в Firebase")
        } catch (e: Exception) {
            Log.e(TAG, "removeWordFromCollection: Ошибка удаления слова $wordFirebaseId из коллекции $collectionFirebaseId: ${e.message}", e)
            throw e
        }
    }

    suspend fun removeWordsFromCollection(collectionFirebaseId: String, wordFirebaseIds: List<String>) {
        Log.d(TAG, "removeWordsFromCollection: Удаление слов $wordFirebaseIds из коллекции $collectionFirebaseId")
        val userId = getUserId() ?: return
        val collectionRef = firebaseFirestore.collection("users").document(userId)
            .collection("collections").document(collectionFirebaseId)

        try {
            firebaseFirestore.runTransaction { transaction ->
                val snapshot = transaction.get(collectionRef)
                val currentWords = snapshot.get("words") as? List<Map<String, String>> ?: emptyList()
                Log.d(TAG, "removeWordsFromCollection: Текущие слова: $currentWords")
                val updatedWords = currentWords.filterNot { it["id"] in wordFirebaseIds }
                transaction.update(collectionRef, "words", updatedWords)
                Log.d(TAG, "removeWordsFromCollection: Обновленные слова: $updatedWords")
            }.await()
            authRepository.updateLastActionTimestamp(Timestamp.now())
            Log.i(TAG, "removeWordsFromCollection: Время последнего действия обновлено в Firebase")
        } catch (e: Exception) {
            Log.e(TAG, "removeWordsFromCollection: Ошибка удаления слов $wordFirebaseIds из коллекции $collectionFirebaseId: ${e.message}", e)
            throw e
        }
    }
}