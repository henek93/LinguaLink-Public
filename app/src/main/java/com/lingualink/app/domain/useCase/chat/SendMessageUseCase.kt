package com.lingualink.app.domain.useCase.chat

import android.util.Log
import com.lingualink.app.domain.entity.Message
import com.lingualink.app.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SendMessageUseCase @Inject constructor(
    private val repository: ChatRepository
) {

    private val TAG = "SendMessageUseCase"

    data class Result(val userMessageId: String, val aiResponseStream: Flow<String>)

    suspend operator fun invoke(chatId: String, text: String): Result {
        // Сохраняем сообщение пользователя
        val userMessage = Message(
            sender = "You",
            content = text,
            timestamp = repository.getCurrentTimestamp(),
            isRead = true
        )
        val messageId = repository.saveMessage(chatId, userMessage)
        Log.d(TAG, "Сообщение пользователя сохранено с id: $messageId")

        // Получаем текущую историю сообщений
        val currentMessages = repository.getMessages(chatId).first()

        // Получаем поток ответа ИИ с учетом всей истории
        val aiResponseStream = repository.streamAiResponse(currentMessages, text).map { chunk ->
            Log.d(TAG, "Получен кусок ответа ИИ: $chunk")
            chunk
        }

        return Result(messageId, aiResponseStream)
    }

    // Новый метод для повторной отправки без сохранения сообщения пользователя
    suspend fun invokeWithoutSavingUserMessage(chatId: String, text: String): Result {
        // Не сохраняем сообщение пользователя, используем уже существующее
        val currentMessages = repository.getMessages(chatId).first()
        val aiResponseStream = repository.streamAiResponse(currentMessages, text).map { chunk ->
            Log.d(TAG, "Получен кусок ответа ИИ: $chunk")
            chunk
        }
        // Возвращаем фиктивный ID, так как сообщение пользователя уже есть
        val lastUserMessageId = currentMessages.lastOrNull { it.sender == "You" }?.id
            ?: throw IllegalStateException("Нет последнего сообщения пользователя")
        return Result(lastUserMessageId, aiResponseStream)
    }
}