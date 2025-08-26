package com.lingualink.app.data.repositories

import android.util.Log
import com.lingualink.app.domain.entity.Chat
import com.lingualink.app.domain.entity.Message
import com.lingualink.app.domain.repository.ChatsRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class ChatsRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : ChatsRepository {

    private val TAG = "ChatsRepositoryImpl"

    override fun getChats(userId: String): Flow<List<Chat>> = callbackFlow {
        val chatsRef = firestore.collection("users").document(userId).collection("chats")
        val listener = chatsRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e(TAG, "Ошибка получения чатов: ${error.message}", error)
                close(error)
                return@addSnapshotListener
            }
            val chats = snapshot?.documents?.mapNotNull { doc ->
                doc.toObject(Chat::class.java)?.copy(id = doc.id)
            } ?: emptyList()
            Log.d(TAG, "Получены чаты: ${chats.size}")
            trySend(chats).isSuccess
        }
        awaitClose {
            listener.remove()
            Log.d(TAG, "Слушатель чатов удален")
        }
    }

    override suspend fun createChat(userId: String, title: String): String {
        val chatsRef = firestore.collection("users").document(userId).collection("chats")
        val chatDoc = chatsRef.document()
        val chatId = chatDoc.id
        val chat = Chat(
            id = chatId,
            title = title,
            createdAt = System.currentTimeMillis(),
            lastMessage = null // Изначально последнее сообщение отсутствует
        )
        chatDoc.set(chat).await()
        Log.d(TAG, "Чат создан с ID: $chatId")
        return chatId
    }

    override suspend fun deleteChat(userId: String, chatId: String) {
        try {
            val chatRef = firestore.collection("users").document(userId)
                .collection("chats").document(chatId)

            // Удаляем сам документ чата
            chatRef.delete().await()
            Log.d(TAG, "Документ чата $chatId удален")

            // Удаляем все подколлекции (например, messages)
            val messagesRef = chatRef.collection("messages")
            val messagesSnapshot = messagesRef.get().await()
            val batch = firestore.batch()
            messagesSnapshot.documents.forEach { doc ->
                batch.delete(doc.reference)
            }
            batch.commit().await()
            Log.d(TAG, "Удалено ${messagesSnapshot.size()} сообщений из чата $chatId")
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка удаления чата $chatId: ${e.message}", e)
            throw e
        }
    }

    // Новый метод для обновления последнего сообщения
    suspend fun updateLastMessage(userId: String, chatId: String, message: Message) {
        try {
            val chatRef = firestore.collection("users").document(userId)
                .collection("chats").document(chatId)
            chatRef.update("lastMessage", message).await()
            Log.d(TAG, "Последнее сообщение обновлено для чата $chatId")
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка обновления lastMessage для чата $chatId: ${e.message}", e)
            throw e
        }
    }
}