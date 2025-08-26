package com.lingualink.app.data.repositories

import android.os.Build
import androidx.annotation.RequiresApi
import com.lingualink.app.data.model.ChatRequestDto
import com.lingualink.app.data.model.MessageDto
import com.lingualink.app.data.source.AiApiDataSource
import com.lingualink.app.data.source.FirebaseDataSource
import com.lingualink.app.domain.entity.Message
import com.lingualink.app.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@RequiresApi(Build.VERSION_CODES.O)
class ChatRepositoryImpl @Inject constructor(
    private val firebaseDataSource: FirebaseDataSource,
    private val aiApiDataSource: AiApiDataSource
) : ChatRepository {

    override suspend fun saveMessage(chatId: String, message: Message): String {
        return firebaseDataSource.saveMessage(chatId, message)
    }

    override fun getMessages(chatId: String): Flow<List<Message>> {
        return firebaseDataSource.getMessages(chatId)
    }

    override fun streamAiResponse(messages: List<Message>, newMessage: String): Flow<String> {
        val systemMessage = MessageDto(
            role = "system",
            content = "Это чат для общения на иностранном языке. Ты полезный ассистент и собеседник, который помогает пользователям практиковать язык, отвечает на их вопросы и поддерживает дружелюбный диалог. Твоя задача поддерживать диалог и давать комментарии и замечания на предложения пользователя говорить в чем он ошибся и как правильно сказать и почему так, если пользователь написал слово на своем родном языке дай переводы этого, а в конце поддерживать диалог дальше"
        )
        val messageDtos = listOf(systemMessage) + messages.takeLast(50).map {
            MessageDto(
                role = if (it.sender == "You") "user" else "assistant",
                content = it.content
            )
        } + MessageDto(role = "user", content = newMessage)

        val request = ChatRequestDto(
            model = "deepseek/deepseek-chat-v3-0324:free",
            messages = messageDtos,
            stream = true,
            transforms = if (messageDtos.size > 50) listOf("middle-out") else null,
            maxTokens = 500,
            temperature = 0.7f
        )
        return aiApiDataSource.streamChatResponse(request)
    }

    override fun getCurrentTimestamp(): String {
        return firebaseDataSource.getCurrentTimestamp()
    }

    override fun cancelAiStreaming() {
        aiApiDataSource.cancelStreaming()
    }

    override suspend fun removeMessage(chatId: String, messageId: String) {
        firebaseDataSource.removeMessage(chatId, messageId)
    }
}