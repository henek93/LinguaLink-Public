package com.lingualink.app.domain.useCase.chat

import com.lingualink.app.domain.entity.Message
import com.lingualink.app.domain.repository.ChatRepository
import javax.inject.Inject

class SaveUserMessageUseCase @Inject constructor(
    private val repository: ChatRepository
) {
    suspend operator fun invoke(chatId: String, content: String): String {
        val message = Message(
            sender = "You",
            content = content,
            timestamp = repository.getCurrentTimestamp(),
            isRead = true
        )
        return repository.saveMessage(chatId, message)
    }
}