package com.lingualink.app.data.network

import com.lingualink.app.BuildConfig
import com.lingualink.app.data.model.ChatRequestDto
import com.lingualink.app.data.model.ChatResponseDto
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import okhttp3.sse.EventSource
import okhttp3.sse.EventSourceListener
import okhttp3.sse.EventSources
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiFactory {
    private const val BASE_URL = "https://openrouter.ai/api/"
    private const val GPT_KEY = BuildConfig.GPT_API_KEY


    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)

            .addConverterFactory(GsonConverterFactory.create())
            .client(
                OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(0, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .addInterceptor(HttpLoggingInterceptor().apply {
                        level = HttpLoggingInterceptor.Level.BODY
                    })
                    .build()
            )
            .build()
    }

    val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }

    fun createEventSource(request: ChatRequestDto, listener: EventSourceListener): EventSource {
        val call = apiService.sendMessageStream(
            token = "Bearer $GPT_KEY",
            referer = "application/json",
            request = request
        )
        val client = retrofit.callFactory() as OkHttpClient
        return EventSources.createFactory(client).newEventSource(call.request(), listener)
    }

    fun getChatResponse(request: ChatRequestDto): ChatResponseDto {
        val call = apiService.sendMessage(
            token = "Bearer $GPT_KEY",
            referer = "application/json",
            request = request
        )
        return call.execute().body() ?: throw Exception("Empty response from AI")
    }

}