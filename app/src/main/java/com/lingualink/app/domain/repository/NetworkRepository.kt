package com.lingualink.app.domain.repository

import com.lingualink.app.domain.entity.NetworkState
import kotlinx.coroutines.flow.Flow


interface NetworkRepository {
    fun getNetworkState(): NetworkState
    suspend fun getNetworkStateFlow(): Flow<NetworkState>
}
