package com.lingualink.app.utils

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class AdCounterManager(context: Context) {

    companion object {
        private const val PREFS_NAME = "ad_prefs"
        private const val KEY_LEARN_ENTRY_COUNT = "learn_entry_count"
    }

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun increment() {
        val current = prefs.getInt(KEY_LEARN_ENTRY_COUNT, 0) + 1
        prefs.edit { putInt(KEY_LEARN_ENTRY_COUNT, current) }
    }

    fun get(): Int {
        val current = prefs.getInt(KEY_LEARN_ENTRY_COUNT, 0)
        return current
    }

    fun reset() {
        prefs.edit { putInt(KEY_LEARN_ENTRY_COUNT, 0) }
    }
}