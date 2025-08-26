package com.lingualink.app.data.source

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import com.lingualink.app.domain.entity.Message
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@RequiresApi(Build.VERSION_CODES.O)
class FirebaseDataSource @Inject constructor() {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private val TAG = "FirebaseDataSource"

    suspend fun saveMessage(chatId: String, message: Message): String {
        val userId =
            auth.currentUser?.uid ?: throw IllegalStateException("Нет авторизованного пользователя")
        val messagesRef = firestore.collection("users").document(userId)
            .collection("chats").document(chatId).collection("messages")

        val messageDoc = messagesRef.document()
        val messageWithId = message.copy(
            id = messageDoc.id,
            timestamp = getCurrentTimestamp()
        )
        messageDoc.set(messageWithId).await()
        Log.d(TAG, "Сообщение сохранено с ID: ${messageDoc.id}")

        // Обновляем последнее сообщение в документе чата
        val chatRef =
            firestore.collection("users").document(userId).collection("chats").document(chatId)
        chatRef.update("lastMessage", messageWithId).await()
        Log.d(TAG, "Последнее сообщение обновлено для чата $chatId")

        return messageDoc.id
    }

    fun getMessages(chatId: String): Flow<List<Message>> = callbackFlow {
        val userId = auth.currentUser?.uid ?: run {
            close(IllegalStateException("Нет авторизованного пользователя"))
            return@callbackFlow
        }
        val messagesRef = firestore.collection("users").document(userId)
            .collection("chats").document(chatId).collection("messages")
            .orderBy("createdAt")
        Log.d(TAG, "Установка слушателя сообщений для пути: users/$userId/chats/$chatId/messages")

        val listener = messagesRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.e(TAG, "Слушатель сообщений отменен: ${error.message}")
                close(error)
                return@addSnapshotListener
            }
            val messages = snapshot?.documents?.mapNotNull { doc ->
                doc.toObject(Message::class.java)?.copy(id = doc.id)
            }?.distinctBy {
                Triple(it.content, it.sender, it.createdAt)
            } ?: emptyList()
            Log.d(TAG, "Сообщения обновлены: ${messages.size} сообщений")
            trySend(messages).isSuccess
        }

        awaitClose {
            Log.d(TAG, "Удаление слушателя сообщений")
            listener.remove()
        }
    }

    fun getCurrentTimestamp(): String {
        val timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
        Log.d(TAG, "Сгенерирован timestamp: $timestamp")
        return timestamp
    }

    suspend fun removeMessage(chatId: String, messageId: String) {
        val userId =
            auth.currentUser?.uid ?: throw IllegalStateException("Нет авторизованного пользователя")
        val messageRef = firestore.collection("users").document(userId)
            .collection("chats").document(chatId).collection("messages").document(messageId)
        messageRef.delete().await()
        Log.d(TAG, "Сообщение с ID $messageId удалено из чата $chatId")

        // После удаления сообщения обновляем lastMessage
        val messagesRef = firestore.collection("users").document(userId)
            .collection("chats").document(chatId).collection("messages")
            .orderBy("createdAt", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(1)
        val snapshot = messagesRef.get().await()
        val lastMessage = snapshot.documents.firstOrNull()?.toObject(Message::class.java)
        val chatRef =
            firestore.collection("users").document(userId).collection("chats").document(chatId)
        chatRef.update("lastMessage", lastMessage).await()
        Log.d(TAG, "Последнее сообщение обновлено после удаления для чата $chatId")
    }
}