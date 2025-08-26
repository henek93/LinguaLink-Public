package com.lingualink.app.data.repositories

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.util.Log
import androidx.core.content.ContextCompat
import com.lingualink.app.domain.entity.NetworkState
import com.lingualink.app.domain.repository.NetworkRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NetworkRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : NetworkRepository {

    private val TAG = "NetworkRepositoryImpl"
    private val connectivityManager =
        ContextCompat.getSystemService(context, ConnectivityManager::class.java)
    private var networkCallback: ConnectivityManager.NetworkCallback? = null
    private val _networkState = MutableStateFlow(getInitialNetworkState())
    private val networkState: StateFlow<NetworkState> = _networkState.asStateFlow()

    init {
        startNetworkMonitoring()
    }

    private fun startNetworkMonitoring() {
        Log.d(TAG, "Запуск мониторинга сети")
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                val newState = NetworkState(true)
                if (_networkState.value != newState) {
                    Log.d(TAG, "Сеть доступна")
                    _networkState.value = newState
                } else {
                    Log.d(TAG, "Сеть уже была доступна, пропускаем повторное событие")
                }
            }

            override fun onLost(network: Network) {
                val newState = NetworkState(false)
                if (_networkState.value != newState) { // Проверяем, изменилось ли состояние
                    Log.d(TAG, "Сеть потеряна")
                    _networkState.value = newState
                } else {
                    Log.d(TAG, "Сеть уже была потеряна, пропускаем повторное событие")
                }
            }

            override fun onUnavailable() {
                val newState = NetworkState(false)
                if (_networkState.value != newState) { // Проверяем, изменилось ли состояние
                    Log.d(TAG, "Сеть недоступна")
                    _networkState.value = newState
                }
            }
        }

        networkCallback = callback

        try {
            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            connectivityManager?.registerNetworkCallback(request, callback)
            Log.d(TAG, "Слушатель сети успешно зарегистрирован")
        } catch (e: Exception) {
            Log.e(TAG, "Ошибка регистрации слушателя сети: ${e.message}", e)
            _networkState.value = NetworkState(false)
        }
    }

    override suspend fun getNetworkStateFlow(): Flow<NetworkState> {
        return networkState
    }

    override fun getNetworkState(): NetworkState {
        return networkState.value
    }

    private fun getInitialNetworkState(): NetworkState {
        val isConnected = connectivityManager?.activeNetwork != null &&
                connectivityManager.getNetworkCapabilities(connectivityManager.activeNetwork)
                    ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        Log.d(TAG, "Начальное состояние сети: $isConnected")
        return NetworkState(isConnected)
    }

    fun cleanup() {
        Log.d(TAG, "Очистка NetworkRepository")
        networkCallback?.let {
            try {
                connectivityManager?.unregisterNetworkCallback(it)
                Log.d(TAG, "Слушатель сети успешно удален")
            } catch (e: Exception) {
                Log.e(TAG, "Ошибка при удалении слушателя сети: ${e.message}", e)
            }
            networkCallback = null
        }
    }
}