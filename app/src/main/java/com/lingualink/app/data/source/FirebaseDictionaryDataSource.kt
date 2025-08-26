package com.lingualink.app.data.source

import android.util.Log
import com.lingualink.app.domain.entity.Word
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirebaseDictionaryDataSource @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firebaseFirestore: FirebaseFirestore
) {

    private val TAG = "FirebaseDictionaryDataSource"

    private fun getUserId(): String {
        val userId = firebaseAuth.currentUser?.uid
            ?: throw IllegalStateException("Нет авторизованного пользователя. Вызов getUserId()")
        Log.d(TAG, "getUserId: Получен userId = $userId")
        return userId
    }

    suspend fun saveWord(word: Word): String {
        Log.d(TAG, "saveWord: Попытка сохранить слово: ${word.original}")
        val userId = getUserId()
        val wordsRef = firebaseFirestore.collection("users").document(userId).collection("words")

        try {
            // Проверяем, существует ли слово с таким же original, если firebaseId отсутствует
            if (word.firebaseId.isNullOrEmpty()) {
                val existingWordSnapshot = wordsRef.whereEqualTo("original", word.original).get().await()
                if (!existingWordSnapshot.isEmpty) {
                    val existingWord = existingWordSnapshot.documents.first()
                    val firebaseId = existingWord.id
                    Log.d(TAG, "saveWord: Слово ${word.original} уже существует с firebaseId = $firebaseId")
                    // Обновляем существующий документ
                    val wordToSave = word.copy(firebaseId = firebaseId)
                    firebaseFirestore.runBatch { batch ->
                        batch.set(wordsRef.document(firebaseId), wordToSave)
                    }.await()
                    return firebaseId
                }
            }

            val wordDoc = if (!word.firebaseId.isNullOrEmpty()) {
                wordsRef.document(word.firebaseId!!)
            } else {
                wordsRef.document()
            }
            val firebaseId = wordDoc.id
            val wordToSave = word.copy(firebaseId = firebaseId)

            firebaseFirestore.runBatch { batch ->
                batch.set(wordDoc, wordToSave)
            }.await()
            Log.d(TAG, "saveWord: Слово сохранено с firebaseId = $firebaseId")
            return firebaseId
        } catch (e: Exception) {
            Log.e(TAG, "saveWord: Ошибка сохранения слова: ${e.message}", e)
            throw e
        }
    }

    fun getWords(): Flow<List<Word>> = flow {
        Log.d(TAG, "getWords: Запуск получения слов")
        val userId = getUserId()
        val wordsRef = firebaseFirestore.collection("users").document(userId).collection("words")
        Log.d(TAG, "getWords: Запрос данных с сервера для userId = $userId")
        try {
            val snapshot = wordsRef.get(Source.SERVER).await()
            val words = snapshot.documents.mapNotNull { doc ->
                try {
                    val word = doc.toObject(Word::class.java)?.copy(firebaseId = doc.id)
                    if (word == null) {
                        Log.w(TAG, "getWords: Не удалось десериализовать слово с id ${doc.id}")
                    } else {
                        Log.d(TAG, "getWords: Получено слово: ${word.original} с firebaseId: ${word.firebaseId}")
                    }
                    word
                } catch (e: Exception) {
                    Log.e(TAG, "getWords: Ошибка десериализации слова ${doc.id}: ${e.message}", e)
                    null
                }
            }
            Log.i(TAG, "getWords: Успешно получено ${words.size} слов с сервера")
            emit(words)
        } catch (e: Exception) {
            Log.e(TAG, "getWords: Ошибка получения слов с сервера: ${e.message}", e)
            throw e
        }
    }

    suspend fun deleteWord(firebaseId: String) {
        Log.d(TAG, "deleteWord: Попытка удалить слово с firebaseId = $firebaseId")
        val userId = getUserId()
        try {
            firebaseFirestore.collection("users").document(userId)
                .collection("words").document(firebaseId).delete().await()
            Log.d(TAG, "deleteWord: Слово успешно удалено: $firebaseId")
        } catch (e: Exception) {
            Log.e(TAG, "deleteWord: Ошибка удаления слова с firebaseId = $firebaseId: ${e.message}", e)
            throw e
        }
    }
}