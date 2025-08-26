package com.lingualink.app.presentation.chatScreen

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lingualink.app.domain.entity.Message
import com.lingualink.app.domain.entity.RequestLimit
import com.lingualink.app.domain.repository.ChatRepository
import com.lingualink.app.domain.repository.NetworkRepository
import com.lingualink.app.domain.useCase.adv.CheckRequestLimitUseCase
import com.lingualink.app.domain.useCase.adv.IncrementRequestCountUseCase
import com.lingualink.app.domain.useCase.adv.UnlockRequestsWithAdUseCase
import com.lingualink.app.domain.useCase.chat.LoadMessagesUseCase
import com.lingualink.app.domain.useCase.chat.SaveAiResponseUseCase
import com.lingualink.app.domain.useCase.chat.SaveUserMessageUseCase
import com.lingualink.app.domain.useCase.chat.SendMessageUseCase
import com.lingualink.app.utils.Logger
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.SocketException
import javax.net.ssl.SSLException
import kotlin.coroutines.cancellation.CancellationException

@RequiresApi(Build.VERSION_CODES.O)
@HiltViewModel(assistedFactory = ChatBotViewModel.Factory::class)
class ChatBotViewModel @AssistedInject constructor(
    @Assisted("chatId") private val chatId: String,
    private val chatRepository: ChatRepository,
    private val networkRepository: NetworkRepository,
    private val loadMessagesUseCase: LoadMessagesUseCase,
    private val sendMessageUseCase: SendMessageUseCase,
    private val saveAiResponseUseCase: SaveAiResponseUseCase,
    private val saveUserMessageUseCase: SaveUserMessageUseCase,
    private val checkRequestLimitUseCase: CheckRequestLimitUseCase,
    private val incrementRequestCountUseCase: IncrementRequestCountUseCase,
    private val unlockRequestsWithAdUseCase: UnlockRequestsWithAdUseCase
) : ViewModel() {

    private val _screenState = MutableStateFlow<ChatScreenState>(ChatScreenState.Initial)
    val screenState: StateFlow<ChatScreenState> = _screenState.asStateFlow()

    private val _messageText = MutableStateFlow("")
    val messageText: StateFlow<String> = _messageText.asStateFlow()

    private val _displayedAiMessage = MutableStateFlow("")
    val displayedAiMessage: StateFlow<String> = _displayedAiMessage.asStateFlow()

    private val _isSending = MutableStateFlow(false)
    val isSending: StateFlow<Boolean> = _isSending.asStateFlow()

    private val _toastEvent = MutableStateFlow<String?>(null)
    val toastEvent: StateFlow<String?> = _toastEvent.asStateFlow()

    private val _isNetworkAvailable =
        MutableStateFlow(networkRepository.getNetworkState().isConnected)
    val isNetworkAvailable: StateFlow<Boolean> = _isNetworkAvailable.asStateFlow()

    // Добавляем состояние для диалогового окна
    private val _showLimitDialog = MutableStateFlow(false)
    val showLimitDialog: StateFlow<Boolean> = _showLimitDialog.asStateFlow()

    private var streamingJob: Job? = null
    private var lastFailedUserMessage: Message? = null
    private var lastAiMessageId: String? = null
    private val _isStreaming = MutableStateFlow(false)
    private val _isStopped = MutableStateFlow(false)

    init {
        if (chatId.isBlank()) {
            Logger.e("ChatBotViewModel: chatId пустой или некорректный: $chatId")
            _toastEvent.value = "Ошибка: некорректный ID чата"
        }
        loadMessages()
        monitorNetworkState()
    }

    private fun monitorNetworkState() {
        viewModelScope.launch {
            while (true) {
                _isNetworkAvailable.value = networkRepository.getNetworkState().isConnected
                delay(1000)
            }
        }
    }

    private fun loadMessages() {
        viewModelScope.launch {
            try {
                loadMessagesUseCase(chatId).collect { messages ->
                    _screenState.value = ChatScreenState.Loaded(messages)
                    if (messages.isEmpty() && _isNetworkAvailable.value) {
                        sendInitialMessage()
                    }
                }
            } catch (e: Exception) {
                if (e is CancellationException) {
                    Logger.d("loadMessages: Корутина была отменена")
                    return@launch
                }
                val currentMessages =
                    (_screenState.value as? ChatScreenState.Loaded)?.messages?.toMutableList()
                        ?: mutableListOf()
                val errorMessage = when (e) {
                    is IOException -> "Ошибка сети: не удалось загрузить сообщения"
                    else -> "Не удалось загрузить сообщения: ${e.message}"
                }
                val aiErrorMessageId = saveAiResponseUseCase(chatId, errorMessage)
                currentMessages.add(
                    Message(
                        id = aiErrorMessageId,
                        sender = "AI",
                        content = errorMessage,
                        timestamp = chatRepository.getCurrentTimestamp(),
                        createdAt = null,
                        isRead = true
                    )
                )
                _screenState.value = ChatScreenState.Loaded(currentMessages)
                _toastEvent.value = errorMessage
            }
        }
    }

    private fun sendInitialMessage() {
        viewModelScope.launch {
            val currentMessages = mutableListOf<Message>()
            _screenState.value = ChatScreenState.Typing(currentMessages)
            val buffer = StringBuilder()

            streamingJob = launch {
                try {
                    chatRepository.streamAiResponse(
                        emptyList(),
                        "Write start message and explain your function"
                    ).collect { chunk ->
                        buffer.append(chunk)
                        _displayedAiMessage.value = buffer.toString()
                        delay(50)
                    }
                } catch (e: Exception) {
                    val errorMessage = when (e) {
                        is SocketException, is IOException -> "Ошибка сети: не удалось начать чат"
                        is SSLException -> "Ошибка соединения: сервер прервал связь"
                        else -> "Не удалось начать чат: ${e.message}"
                    }
                    Logger.e("Ошибка в sendInitialMessage: ${e.message}")
                    buffer.clear()
                    buffer.append(errorMessage)
                    _displayedAiMessage.value = errorMessage
                    this.cancel()
                }
            }

            streamingJob?.join()

            val finalContent = buffer.toString().trim()
            if (finalContent.isNotEmpty()) {
                val aiMessageId = saveAiResponseUseCase(chatId, finalContent)
                currentMessages.add(
                    Message(
                        id = aiMessageId,
                        sender = "AI",
                        content = finalContent,
                        timestamp = chatRepository.getCurrentTimestamp(),
                        createdAt = null,
                        isRead = true
                    )
                )
            }
            _displayedAiMessage.value = ""
            _screenState.value = ChatScreenState.Loaded(currentMessages)
        }
    }

    fun updateMessageText(text: String) {
        _messageText.value = text
    }

    fun sendMessage(isRetry: Boolean = false) {
        val text =
            if (!isRetry) _messageText.value.trim() else lastFailedUserMessage?.content?.trim()
                ?: ""
        if (text.isBlank() || _isSending.value) return

        viewModelScope.launch {
            val requestLimit = checkRequestLimitUseCase().first()
            if (requestLimit.requestCount >= RequestLimit.DAILY_REQUEST_LIMIT &&
                !requestLimit.isAdWatched
            ) {
                _showLimitDialog.value = true
                return@launch
            }

            _isSending.value = true
            _isStopped.value = false
            _isStreaming.value = true

            // Увеличиваем счетчик запросов
            incrementRequestCountUseCase()
            val currentMessages =
                (_screenState.value as? ChatScreenState.Loaded)?.messages?.toMutableList()
                    ?: mutableListOf()
            val buffer = StringBuilder()

            try {


                val result = if (isRetry && lastFailedUserMessage != null) {
                    sendMessageUseCase.invokeWithoutSavingUserMessage(chatId, text)
                } else {
                    val result = sendMessageUseCase(chatId, text)
                    currentMessages.add(
                        Message(
                            id = result.userMessageId,
                            sender = "You",
                            content = text,
                            timestamp = chatRepository.getCurrentTimestamp(),
                            createdAt = null,
                            isRead = true
                        )
                    )
                    _messageText.value = ""
                    result
                }

                _screenState.value = ChatScreenState.Typing(currentMessages)
                delay(100)
                _displayedAiMessage.value = ""

                streamingJob?.cancel()
                streamingJob = launch {
                    try {
                        if (!_isNetworkAvailable.value) {
                            throw IOException("Нет подключения к интернету")
                        }
                        result.aiResponseStream.collect { chunk ->
                            if (_isStopped.value) {
                                this.cancel()
                                return@collect
                            }
                            if (!_isNetworkAvailable.value) {
                                throw IOException("Соединение потеряно во время стриминга")
                            }
                            if (chunk.startsWith("Ошибка:") || chunk.contains("не удалось подключиться")) {
                                buffer.clear()
                                buffer.append(chunk)
                                throw IOException(chunk)
                            }
                            buffer.append(chunk)
                            _displayedAiMessage.value = buffer.toString()
                            delay(50)
                        }
                    } catch (e: Exception) {
                        Logger.e("Ошибка в стриминге: ${e.message}")
                        val errorMessage = when (e) {
                            is SSLException -> "Ошибка соединения: сервер прервал связь"
                            is SocketException -> "Ошибка сети: соединение потеряно"
                            is IOException -> e.message ?: "Не удалось получить ответ"
                            else -> "Что-то пошло не так: ${e.message}"
                        }
                        buffer.clear()
                        buffer.append(errorMessage)
                        _displayedAiMessage.value = errorMessage
                        this.cancel()
                    }
                }

                streamingJob?.join()

                if (!_isStopped.value && _isStreaming.value) {
                    val finalContent = buffer.toString().trim()
                    if (finalContent.isNotEmpty()) {
                        val aiMessageId = saveAiResponseUseCase(chatId, finalContent)
                        currentMessages.add(
                            Message(
                                id = aiMessageId,
                                sender = "AI",
                                content = finalContent,
                                timestamp = chatRepository.getCurrentTimestamp(),
                                createdAt = null,
                                isRead = true
                            )
                        )
                        lastAiMessageId = aiMessageId
                        lastFailedUserMessage = null
                    }
                }
                _displayedAiMessage.value = ""
                _screenState.value = ChatScreenState.Loaded(currentMessages)
            } catch (e: Exception) {
                val errorMessage = when (e) {
                    is SSLException -> "Ошибка соединения: сервер прервал связь"
                    is SocketException -> "Ошибка сети: соединение потеряно"
                    is IOException -> e.message ?: "Не удалось получить ответ"
                    else -> "Что-то пошло не так: ${e.message}"
                }
                Logger.e("Ошибка в sendMessage: ${e.message}")
                val aiErrorMessageId = saveAiResponseUseCase(chatId, errorMessage)
                currentMessages.add(
                    Message(
                        id = aiErrorMessageId,
                        sender = "AI",
                        content = errorMessage,
                        timestamp = chatRepository.getCurrentTimestamp(),
                        createdAt = null,
                        isRead = true
                    )
                )
                lastAiMessageId = aiErrorMessageId
                lastFailedUserMessage = currentMessages.lastOrNull { it.sender == "You" }
                _displayedAiMessage.value = ""
                _screenState.value = ChatScreenState.Loaded(currentMessages)
                _toastEvent.value = errorMessage
            } finally {
                _isSending.value = false
                _isStreaming.value = false
            }
        }
    }

    fun stopTyping() {
        viewModelScope.launch {
            chatRepository.cancelAiStreaming()
            streamingJob?.cancel()
            streamingJob = null
            _isStopped.value = true
            _isStreaming.value = false

            val currentMessages =
                (_screenState.value as? ChatScreenState.Typing)?.messages?.toMutableList()
                    ?: (_screenState.value as? ChatScreenState.Loaded)?.messages?.toMutableList()
                    ?: mutableListOf()

            if (_messageText.value.isNotBlank() && currentMessages.lastOrNull { it.sender == "You" }?.content != _messageText.value.trim()) {
                val userMessageId = saveUserMessageUseCase(chatId, _messageText.value.trim())
                val userMessage = Message(
                    id = userMessageId,
                    sender = "You",
                    content = _messageText.value.trim(),
                    timestamp = chatRepository.getCurrentTimestamp(),
                    createdAt = null,
                    isRead = true
                )
                currentMessages.add(userMessage)
                Logger.d("Добавлено сообщение пользователя: $userMessage")
                _messageText.value = ""
            }

            val currentAiText = _displayedAiMessage.value.trim()
            val lastAiMessage = currentMessages.lastOrNull { it.sender == "AI" }

            if (currentAiText.isNotEmpty() && lastAiMessage?.content != currentAiText) {
                val aiMessageId = saveAiResponseUseCase(chatId, currentAiText)
                currentMessages.add(
                    Message(
                        id = aiMessageId,
                        sender = "AI",
                        content = currentAiText,
                        timestamp = chatRepository.getCurrentTimestamp(),
                        createdAt = null,
                        isRead = true
                    )
                )
                Logger.d("Добавлено AI-сообщение: $aiMessageId")
                lastAiMessageId = aiMessageId
            } else if (currentAiText.isEmpty() && _screenState.value is ChatScreenState.Typing) {
                val interruptedMessage = "Interrupted..."
                val aiMessageId = saveAiResponseUseCase(chatId, interruptedMessage)
                currentMessages.add(
                    Message(
                        id = aiMessageId,
                        sender = "AI",
                        content = interruptedMessage,
                        timestamp = chatRepository.getCurrentTimestamp(),
                        createdAt = null,
                        isRead = true
                    )
                )
                Logger.d("Добавлено сообщение об остановке: $aiMessageId")
                lastAiMessageId = aiMessageId
            }

            lastFailedUserMessage = currentMessages.lastOrNull { it.sender == "You" }
            _displayedAiMessage.value = ""
            _isSending.value = false
            _screenState.value = ChatScreenState.Loaded(currentMessages)
            _toastEvent.value =
                if (currentAiText.isEmpty()) "Печать остановлена: ответ не был получен" else "Печать остановлена"
        }
    }

    fun retry() {
        if (_screenState.value !is ChatScreenState.Typing && lastFailedUserMessage != null && _isNetworkAvailable.value) {
            viewModelScope.launch {
                val currentMessages =
                    (_screenState.value as? ChatScreenState.Loaded)?.messages?.toMutableList()
                        ?: mutableListOf()

                val lastMessage = currentMessages.lastOrNull()
                if (lastMessage?.sender == "AI" && isRetryableMessage(lastMessage.content)) {
                    currentMessages.removeAt(currentMessages.size - 1)
                    if (lastAiMessageId != null) {
                        chatRepository.removeMessage(chatId, lastAiMessageId!!)
                        lastAiMessageId = null
                    }
                }

                _screenState.value = ChatScreenState.Loaded(currentMessages)
                sendMessage(true)
            }
        }
    }

    fun isRetryableMessage(content: String): Boolean {
        val retryableMessages = listOf(
            "Нет подключения к интернету",
            "Ошибка сети",
            "Сервер не отвечает",
            "Соединение прервано",
            "Interrupted...",
            "Не удалось получить ответ",
            "Connection lost during streaming",
            "Connection error"
        )
        return retryableMessages.any { content.contains(it) }
    }

    fun onToastShown() {
        _toastEvent.value = null
    }

    // Новые функции для управления лимитом запросов
    fun dismissLimitDialog() {
        _showLimitDialog.value = false
    }

    fun unlockRequestsWithAd() {
        viewModelScope.launch {
            unlockRequestsWithAdUseCase()
        }
    }

    override fun onCleared() {
        super.onCleared()
        streamingJob?.cancel()
        streamingJob = null
        Logger.d("ViewModel очищен, стриминг и коллекция отменены")
    }

    @AssistedFactory
    interface Factory {
        fun create(@Assisted("chatId") chatId: String): ChatBotViewModel
    }
}