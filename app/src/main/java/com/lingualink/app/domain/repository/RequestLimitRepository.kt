package com.lingualink.app.domain.repository

import com.lingualink.app.domain.entity.RequestLimit
import kotlinx.coroutines.flow.Flow

interface RequestLimitRepository {
    fun getRequestLimit(): Flow<RequestLimit>
    suspend fun incrementRequestCount()
    suspend fun resetRequestCount()
    suspend fun unlockWithAd()
}