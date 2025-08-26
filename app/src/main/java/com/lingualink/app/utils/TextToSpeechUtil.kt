package com.lingualink.app.utils

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject

class TextToSpeechUtil @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private var textToSpeech: TextToSpeech? = null
    private var isInitialized = false

    init {
        initialize()
    }

    fun initialize() {
        textToSpeech = TextToSpeech(context) { status ->
            isInitialized = status == TextToSpeech.SUCCESS
            if (isInitialized) {
                textToSpeech?.setLanguage(Locale.getDefault())
            } else {
                Log.e(TAG, "TextToSpeech initialization failed with status: $status")
            }
        }
    }

    fun speak(text: String, languageCode: String?) {
        if (!isInitialized || textToSpeech == null) {
            Log.w(TAG, "TextToSpeech not initialized")
            return
        }
        if (text.isBlank()) {
            return
        }

        val locale = when (languageCode) {
            "ru" -> Locale("ru", "RU")
            "en" -> Locale.US
            else -> Locale.getDefault()
        }

        try {
            val result = textToSpeech?.setLanguage(locale)
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.w(TAG, "Language $locale not supported")
                return
            }
            textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
        } catch (e: Exception) {
            Log.e(TAG, "Error speaking text: ${e.message}")
        }
    }

    fun stop() {
        textToSpeech?.stop()
    }

    fun shutdown() {
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        textToSpeech = null
        isInitialized = false
    }

    companion object {
        private const val TAG = "TextToSpeechUtil"
    }
}