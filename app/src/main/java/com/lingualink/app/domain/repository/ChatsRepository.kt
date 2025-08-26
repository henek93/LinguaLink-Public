package com.lingualink.app.domain.repository

import com.lingualink.app.domain.entity.Chat
import kotlinx.coroutines.flow.Flow

interface ChatsRepository {
    fun getChats(userId: String): Flow<List<Chat>>
    suspend fun createChat(userId: String, title: String): String
    suspend fun deleteChat(userId: String, chatId: String)
}