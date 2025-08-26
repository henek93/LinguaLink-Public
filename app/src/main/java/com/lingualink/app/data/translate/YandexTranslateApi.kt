package com.lingualink.app.data.translate

import com.lingualink.app.data.model.TranslationRequest
import com.lingualink.app.data.model.TranslationResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface YandexTranslateApi {
    @POST("translate")
    suspend fun translate(
        @Body request: TranslationRequest
    ): Response<TranslationResponse>
}