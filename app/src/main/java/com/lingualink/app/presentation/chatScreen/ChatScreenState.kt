package com.lingualink.app.presentation.chatScreen

import com.lingualink.app.domain.entity.Message

sealed class ChatScreenState {
    object Initial : ChatScreenState()
    data class Loaded(val messages: List<Message>) : ChatScreenState()
    data class Typing(val messages: List<Message>) : ChatScreenState() // Состояние "ИИ печатает"
    data class Error(val message: String) : ChatScreenState()
}