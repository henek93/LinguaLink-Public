package com.lingualink.app.presentation.chatsScreen

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lingualink.app.domain.useCase.auth.GetCurrentUserUseCase
import com.lingualink.app.domain.useCase.auth.SignOutUseCase
import com.lingualink.app.domain.useCase.chat.CreateChatUseCase
import com.lingualink.app.domain.useCase.chat.DeleteChatUseCase
import com.lingualink.app.domain.useCase.chat.LoadChatsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatsViewModel @Inject constructor(
    private val loadChatsUseCase: LoadChatsUseCase,
    private val createChatUseCase: CreateChatUseCase,
    private val deleteChatUseCase: DeleteChatUseCase,
    private val signOutUseCase: SignOutUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase
) : ViewModel() {

    private val _screenState = MutableStateFlow<ChatsScreenState>(ChatsScreenState.Initial)
    val screenState: StateFlow<ChatsScreenState> = _screenState.asStateFlow()

    init {
        Log.d(TAG, "ChatsViewModel initialized")
        loadChats()
    }

    private fun loadChats() {
        viewModelScope.launch {
            val userResult = getCurrentUserUseCase()
            if (userResult.isFailure || userResult.getOrNull() == null) {
                Log.w(TAG, "No authenticated user found, setting state to IsLogOut")
                _screenState.value = ChatsScreenState.IsLogOut
                return@launch
            }

            val user = userResult.getOrNull()!!
            Log.d(TAG, "User authenticated: ${user.email}, loading chats")
            loadChatsUseCase(user.uid).collect { chats ->
                Log.d(TAG, "Chats loaded: ${chats.size} chats found")
                _screenState.value = ChatsScreenState.Loaded(chats, user)
            }
        }
    }

    fun createNewChat(title: String, onChatCreated: (String) -> Unit) {
        viewModelScope.launch {
            val userResult = getCurrentUserUseCase()
            if (userResult.isFailure || userResult.getOrNull() == null) {
                Log.w(TAG, "Cannot create chat: no authenticated user")
                _screenState.value = ChatsScreenState.IsLogOut
                return@launch
            }

            val user = userResult.getOrNull()!!
            Log.d(TAG, "Creating new chat for user: ${user.email} with title: $title")
            val result = createChatUseCase(user.uid, title)
            if (result.isSuccess) {
                val chatId = result.getOrThrow()
                Log.d(TAG, "New chat created with ID: $chatId")
                onChatCreated(chatId)
            } else {
                val errorMessage = "Error creating chat: ${result.exceptionOrNull()?.message}"
                Log.e(TAG, errorMessage)
                _screenState.value = ChatsScreenState.Error(errorMessage)
            }
        }
    }

    fun deleteChat(chatId: String) {
        viewModelScope.launch {
            val userResult = getCurrentUserUseCase()
            if (userResult.isFailure || userResult.getOrNull() == null) {
                Log.w(TAG, "Cannot delete chat: no authenticated user")
                _screenState.value = ChatsScreenState.IsLogOut
                return@launch
            }

            val user = userResult.getOrNull()!!
            Log.d(TAG, "Deleting chat with ID: $chatId for user: ${user.email}")
            val result = deleteChatUseCase(user.uid, chatId)
            if (result.isFailure) {
                val errorMessage = "Error deleting chat: ${result.exceptionOrNull()?.message}"
                Log.e(TAG, errorMessage)
                _screenState.value = ChatsScreenState.Error(errorMessage)
            } else {
                Log.d(TAG, "Chat deleted successfully")
            }
        }
    }

    fun logOut() {
        viewModelScope.launch {
            Log.d(TAG, "Logging out user")
            val result = signOutUseCase()
            if (result.isSuccess) {
                _screenState.value = ChatsScreenState.IsLogOut
            } else {
                val errorMessage = "Error logging out: ${result.exceptionOrNull()?.message}"
                Log.e(TAG, errorMessage)
                _screenState.value = ChatsScreenState.Error(errorMessage)
            }
        }
    }

    companion object {
        private const val TAG = "ChatsViewModel"
    }
}