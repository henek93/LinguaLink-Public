package com.lingualink.app.domain.entity

enum class AppLanguage(val displayName: String, val localeCode: String, val emoji: String) {
    GERMAN("Немецкий", "de", "🇩🇪"),
    SPANISH("Испанский", "es", "🇪🇸"),
    FRENCH("Французский", "fr", "🇫🇷"),
    JAPANESE("Японский", "ja", "🇯🇵"),
    KOREAN("Корейский", "ko", "🇰🇷"),
    RUSSIAN("Русский", "ru", "🇷🇺"),
    CHINESE("Китайский", "zh", "🇨🇳"),
    ENGLISH("Английский", "en", "🇬🇧");

    companion object {
        fun fromCode(code: String): AppLanguage =
            entries.find { it.localeCode == code } ?: ENGLISH
    }
}