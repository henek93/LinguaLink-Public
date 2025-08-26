package com.lingualink.app.domain.useCase.chat

import com.lingualink.app.domain.repository.ChatsRepository
import javax.inject.Inject

class DeleteChatUseCase @Inject constructor(
    private val chatsRepository: ChatsRepository
) {
    suspend operator fun invoke(userId: String, chatId: String): Result<Unit> {
        return try {
            chatsRepository.deleteChat(userId, chatId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}