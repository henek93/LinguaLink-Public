package com.lingualink.app.domain.useCase.chat

import com.lingualink.app.domain.entity.Chat
import com.lingualink.app.domain.repository.ChatsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class LoadChatsUseCase @Inject constructor(
    private val chatsRepository: ChatsRepository
) {
    operator fun invoke(userId: String): Flow<List<Chat>> {
        return chatsRepository.getChats(userId)
    }
}