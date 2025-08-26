package com.lingualink.app.utils

import android.content.Context
import java.util.Locale

fun getLanguageName(languageCode: String, locale: Locale): String {
    return when (languageCode) {
        "ru" -> if (locale.language == "ru") "Russian" else "Russian"
        "en" -> if (locale.language == "ru") "English" else "English"
        "es" -> if (locale.language == "ru") "Spanish" else "Spanish"
        "fr" -> if (locale.language == "ru") "French" else "French"
        "de" -> if (locale.language == "ru") "German" else "German"
        "it" -> if (locale.language == "ru") "Italian" else "Italian"
        "zh" -> if (locale.language == "ru") "Chinese" else "Chinese"
        "ja" -> if (locale.language == "ru") "Japanese" else "Japanese"
        "tt" -> if (locale.language == "ru") "Tatar" else "Tatar"
        else -> languageCode.uppercase()
    }
}

fun getTargetLanguage(context: Context): String {
    val locale = context.resources.configuration.locales[0]
    return when (locale.language) {
        "ru" -> "ru"
        "en" -> "en"
        "es" -> "es"
        "fr" -> "fr"
        "de" -> "de"
        "it" -> "it"
        "zh" -> "zh"
        "ja" -> "ja"
        "tt" -> "tt"
        else -> "en" // Default to English
    }
}