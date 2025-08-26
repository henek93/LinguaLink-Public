package com.lingualink.app.data.source

import android.util.Log
import com.lingualink.app.data.model.ChatRequestDto
import com.lingualink.app.data.model.ChatResponseDto
import com.lingualink.app.data.network.ApiFactory
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import okhttp3.sse.EventSource
import okhttp3.sse.EventSourceListener
import javax.inject.Inject

class AiApiDataSource @Inject constructor() {

    private val TAG = "AiApiDataSource"
    private var eventSource: EventSource? = null

    fun streamChatResponse(request: ChatRequestDto): Flow<String> = flow {
        val incomingTextBuffer = Channel<String>(Channel.UNLIMITED)
        val listener = object : EventSourceListener() {
            override fun onEvent(
                eventSource: EventSource,
                id: String?,
                type: String?,
                data: String
            ) {
                Log.d(TAG, "Получено событие стриминга: $data")
                if (data == "[DONE]") {
                    incomingTextBuffer.close()
                } else if (data.startsWith("{")) {
                    try {
                        val jsonData = data.removePrefix("data: ").trim()
                        if (jsonData.isNotEmpty() && jsonData != "[DONE]" && jsonData != "OPENROUTER PROCESSING") {
                            val response = Gson().fromJson(jsonData, ChatResponseDto::class.java)
                            val content = response.choices?.firstOrNull()?.delta?.content.orEmpty()
                            Log.d(TAG, "Разобранный контент: $content")
                            incomingTextBuffer.trySend(content)
                        }
                    } catch (e: JsonSyntaxException) {
                        Log.e(TAG, "Ошибка парсинга JSON: ${e.message}", e)
                    }
                }
            }

            override fun onFailure(
                eventSource: EventSource,
                t: Throwable?,
                response: okhttp3.Response?
            ) {
                Log.e(TAG, "Сбой стриминга: ${t?.message}", t)
                val errorMessage = when (t) {
                    is java.net.UnknownHostException -> "Не удалось подключиться: нет интернета"
                    is javax.net.ssl.SSLException -> "Соединение прервано сервером"
                    else -> "Ошибка стриминга: ${t?.message ?: "неизвестная ошибка"}"
                }
                incomingTextBuffer.trySend(errorMessage) // Отправляем ошибку как часть потока
                incomingTextBuffer.close(t)
            }

            override fun onClosed(eventSource: EventSource) {
                Log.d(TAG, "Стриминг закрыт")
                incomingTextBuffer.close()
            }
        }

        eventSource?.cancel()
        eventSource = ApiFactory.createEventSource(request, listener)
        Log.d(TAG, "EventSource создан для стриминга")

        try {
            for (chunk in incomingTextBuffer) {
                emit(chunk)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка в потоке стриминга: ${e.message}", e)
            emit("Ошибка: не удалось получить ответ")
        }
    }

    suspend fun getChatResponse(request: ChatRequestDto): ChatResponseDto {
        return ApiFactory.getChatResponse(request)
    }

    fun cancelStreaming() {
        eventSource?.cancel()
        Log.d(TAG, "Стриминг отменен")
        eventSource = null
    }
}