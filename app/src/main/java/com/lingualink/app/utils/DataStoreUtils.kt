package com.lingualink.app.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Создаём Preferences DataStore с именем "settings"
// Это должно быть на верхнем уровне файла
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

// Ключ для хранения состояния темы
val IS_DARK_THEME_KEY = booleanPreferencesKey("is_dark_theme")

// Функция для чтения состояния темы (не композабельная)
fun Context.getThemePreference(defaultValue: Boolean): Flow<Boolean> = dataStore.data
    .map { preferences ->
        preferences[IS_DARK_THEME_KEY]
            ?: defaultValue // Используем переданное значение по умолчанию
    }

// Функция для сохранения состояния темы
suspend fun Context.saveThemePreference(isDarkTheme: Boolean) {
    dataStore.edit { preferences ->
        preferences[IS_DARK_THEME_KEY] = isDarkTheme
    }
}

val LANGUAGE_KEY = stringPreferencesKey("app_language")

fun Context.getAppLanguage(): Flow<String> = dataStore.data.map {
    it[LANGUAGE_KEY] ?: "en"
}

suspend fun Context.saveAppLanguage(langCode: String) {
    dataStore.edit { it[LANGUAGE_KEY] = langCode }
}