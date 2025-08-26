package com.lingualink.app.presentation.mainScreen

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lingualink.app.data.repositories.NetworkRepositoryImpl
import com.lingualink.app.domain.repository.CollectionRepository
import com.lingualink.app.domain.repository.DictionaryRepository
import com.lingualink.app.domain.repository.NetworkRepository
import com.lingualink.app.domain.useCase.auth.GetCurrentUserUseCase
import com.lingualink.app.domain.useCase.auth.SignOutUseCase
import com.lingualink.app.domain.useCase.dictionary.SyncDataUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@RequiresApi(Build.VERSION_CODES.O)
@HiltViewModel
class MainViewModel @Inject constructor(
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val signOutUseCase: SignOutUseCase,
    private val syncDataUseCase: SyncDataUseCase,
    private val dictionaryRepository: DictionaryRepository,
    private val collectionRepository: CollectionRepository,
    private val networkRepository: NetworkRepository,
) : ViewModel() {

    private val TAG = "MainViewModel"

    private val _Main_authState = MutableStateFlow<MainAuthState>(MainAuthState.Loading)
    val mainAuthState: StateFlow<MainAuthState> = _Main_authState.asStateFlow()
    private var lastSyncTime = 0L
    private val SYNC_INTERVAL = 30_000L // 30 секунд
    private var isInitialCheck = true // Флаг для первого запуска

    init {
        Log.d(TAG, "AuthViewModel initialized")
        checkAuthState()
    }

    fun checkAuthState() {
        viewModelScope.launch {
            Log.d(TAG, "Checking auth state, isInitialCheck: $isInitialCheck")
            val result = getCurrentUserUseCase()
            _Main_authState.value = when {
                result.isSuccess && result.getOrNull() != null -> {
                    Log.d(TAG, "User authenticated: ${result.getOrNull()}")
                    if (isInitialCheck) {
                        syncData()
                        isInitialCheck = false
                    }
                    MainAuthState.Authenticated(result.getOrNull()!!)
                }

                else -> {
                    Log.d(TAG, "User not authenticated")
                    isInitialCheck = false
                    MainAuthState.Unauthenticated
                }
            }
            Log.d(TAG, "Auth state updated to: ${_Main_authState.value}")
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun signOut() {
        viewModelScope.launch {
            Log.d(TAG, "Signing out")
            try {
                signOutUseCase()
                dictionaryRepository.cancelSync()
                collectionRepository.cancelSync()
                collectionRepository.clearCache()
                (networkRepository as? NetworkRepositoryImpl)?.cleanup()
                _Main_authState.value = MainAuthState.Unauthenticated
                Log.d(TAG, "Sign out completed")
            } catch (e: Exception) {
                Log.e(TAG, "Sign out error: ${e.message}", e)
                _Main_authState.value = MainAuthState.Error("Ошибка выхода: ${e.message}")
            }
        }
    }

    suspend fun syncData() {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastSyncTime < SYNC_INTERVAL) {
            Log.d(
                TAG,
                "Sync skipped: too frequent, lastSyncTime: $lastSyncTime, currentTime: $currentTime"
            )
            return
        }
        Log.d(TAG, "Starting data sync")
        if (networkRepository.getNetworkState().isConnected) {
            syncDataUseCase()
            lastSyncTime = currentTime
            Log.d(TAG, "Data sync completed, new lastSyncTime: $lastSyncTime")
        } else {
            Log.d(TAG, "No network connection, sync skipped")
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCleared() {
        super.onCleared()
        Log.d(TAG, "ViewModel cleared")
        dictionaryRepository.cancelSync()
        collectionRepository.cancelSync()
        (networkRepository as? NetworkRepositoryImpl)?.cleanup()
    }
}