package com.lingualink.app.data.repositories

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.lingualink.app.domain.entity.RequestLimit
import com.lingualink.app.domain.repository.RequestLimitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

val Context.requestLimitDataStore: DataStore<Preferences> by preferencesDataStore(name = "request_limit")

class RequestLimitRepositoryImpl @Inject constructor(
    private val context: Context
) : RequestLimitRepository {

    companion object {
        private val REQUEST_COUNT_KEY = intPreferencesKey("request_count")
        private val LAST_RESET_TIMESTAMP_KEY = longPreferencesKey("last_reset_timestamp")
        private val IS_AD_WATCHED_KEY = booleanPreferencesKey("is_ad_watched")
    }

    override fun getRequestLimit(): Flow<RequestLimit> {
        return context.requestLimitDataStore.data.map { preferences ->
            RequestLimit(
                requestCount = preferences[REQUEST_COUNT_KEY] ?: 0,
                lastResetTimestamp = preferences[LAST_RESET_TIMESTAMP_KEY] ?: 0L,
                isAdWatched = preferences[IS_AD_WATCHED_KEY] ?: false
            )
        }
    }

    override suspend fun incrementRequestCount() {
        context.requestLimitDataStore.edit { preferences ->
            val currentCount = preferences[REQUEST_COUNT_KEY] ?: 0
            preferences[REQUEST_COUNT_KEY] = currentCount + 1
        }
    }

    override suspend fun resetRequestCount() {
        context.requestLimitDataStore.edit { preferences ->
            preferences[REQUEST_COUNT_KEY] = 0
            preferences[LAST_RESET_TIMESTAMP_KEY] = System.currentTimeMillis()
            preferences[IS_AD_WATCHED_KEY] = false
        }
    }

    override suspend fun unlockWithAd() {
        context.requestLimitDataStore.edit { preferences ->
            preferences[REQUEST_COUNT_KEY] = 0
            preferences[IS_AD_WATCHED_KEY] = true
        }
    }
}