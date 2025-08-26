package com.lingualink.app.utils

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import kotlinx.coroutines.flow.first

object LocaleAndThemeContextWrapper {

    suspend fun wrap(base: Context): Context {
        val prefs = base.dataStore.data.first()
        val langCode = prefs[LANGUAGE_KEY] ?: "en"
        val isDarkMode = prefs[IS_DARK_THEME_KEY] ?: false

        // Применяем язык
        var context = LanguageManager.applyLocale(base, langCode)

        // Применяем тему через AppCompatDelegate (влияет на ресурсы до onCreate)
        AppCompatDelegate.setDefaultNightMode(
            if (isDarkMode) AppCompatDelegate.MODE_NIGHT_YES
            else AppCompatDelegate.MODE_NIGHT_NO
        )

        return context
    }
}