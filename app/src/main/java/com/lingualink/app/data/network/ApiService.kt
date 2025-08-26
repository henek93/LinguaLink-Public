package com.lingualink.app.data.network

import com.lingualink.app.data.model.ChatRequestDto
import com.lingualink.app.data.model.ChatResponseDto
import okhttp3.ResponseBody
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface ApiService {

    // Chat endpoint (streaming)
    @POST("v1/chat/completions")
    fun sendMessageStream(
        @Header("Authorization") token: String,
        @Header("Content-Type") referer: String,
        @Body request: ChatRequestDto
    ): Call<ResponseBody>

    @POST("v1/chat/completions")
    fun sendMessage(
        @Header("Authorization") token: String,
        @Header("Content-Type") referer: String,
        @Body request: ChatRequestDto
    ): Call<ChatResponseDto>

}