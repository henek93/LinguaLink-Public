package com.lingualink.app.domain.useCase.chat

import com.lingualink.app.domain.repository.ChatsRepository
import javax.inject.Inject

class CreateChatUseCase @Inject constructor(
    private val chatsRepository: ChatsRepository
) {
    suspend operator fun invoke(userId: String, title: String): Result<String> {
        return try {
            val chatId = chatsRepository.createChat(userId, title)
            Result.success(chatId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}