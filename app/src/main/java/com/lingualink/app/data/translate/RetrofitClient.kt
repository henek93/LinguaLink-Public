package com.lingualink.app.data.translate

import com.lingualink.app.BuildConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RetrofitClient {

    private const val BASE_URL = "https://translate.api.cloud.yandex.net/translate/v2/"
    private const val API_KEY = BuildConfig.YANDEX_API_KEY

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .addHeader("Authorization", "Api-Key $API_KEY")
                    .addHeader("Content-Type", "application/json")
                    .build()
                val response = chain.proceed(request)
                println("Request URL: ${request.url}")
                println("Request Headers: ${request.headers}")
                println("Response Code: ${response.code}, Message: ${response.message}")
                if (!response.isSuccessful) {
                    println("Response Body: ${response.body?.string()}")
                }
                response
            }
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(
        client: OkHttpClient):
            Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

}

