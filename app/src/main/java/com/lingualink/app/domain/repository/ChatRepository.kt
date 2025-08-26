package com.lingualink.app.domain.repository

import com.lingualink.app.domain.entity.Message
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    suspend fun saveMessage(chatId: String, message: Message): String
    fun getMessages(chatId: String): Flow<List<Message>>
    fun streamAiResponse(messages: List<Message>, newMessage: String): Flow<String>
    fun getCurrentTimestamp(): String
    fun cancelAiStreaming()
    suspend fun removeMessage(chatId: String, messageId: String)
}