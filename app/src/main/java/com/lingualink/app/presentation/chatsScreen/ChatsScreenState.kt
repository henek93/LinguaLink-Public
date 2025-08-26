package com.lingualink.app.presentation.chatsScreen

import com.lingualink.app.domain.entity.Chat
import com.lingualink.app.domain.entity.UserData

sealed class ChatsScreenState {
    object Initial : ChatsScreenState()
    data class Loaded(val chats: List<Chat>, val user: UserData) : ChatsScreenState()
    data class Error(val message: String) : ChatsScreenState()
    object IsLogOut : ChatsScreenState()
}