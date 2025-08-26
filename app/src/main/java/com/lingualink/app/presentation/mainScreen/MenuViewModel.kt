package com.lingualink.app.presentation.mainScreen

import android.content.Context
import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lingualink.app.domain.entity.AppLanguage
import com.lingualink.app.domain.entity.UserData
import com.lingualink.app.domain.useCase.auth.DeleteAccountUseCase
import com.lingualink.app.domain.useCase.auth.GetCurrentUserUseCase
import com.lingualink.app.domain.useCase.auth.SignOutUseCase
import com.lingualink.app.utils.LANGUAGE_KEY
import com.lingualink.app.utils.dataStore
import com.lingualink.app.utils.saveAppLanguage
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MenuViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getUserDataUseCase: GetCurrentUserUseCase,
    private val signOutUseCase: SignOutUseCase,
    private val deleteAccountUseCase: DeleteAccountUseCase
) : ViewModel() {

    private val _selectedLanguage = MutableStateFlow(AppLanguage.ENGLISH)
    val selectedLanguage: StateFlow<AppLanguage> = _selectedLanguage
    private val _userData = mutableStateOf<UserData?>(null)
    val userData: State<UserData?> = _userData

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _signOutEvent = MutableStateFlow(false)
    val signOutEvent: StateFlow<Boolean> = _signOutEvent.asStateFlow()

    private val _deleteAccountEvent = MutableStateFlow(false)
    val deleteAccountEvent: StateFlow<Boolean> = _deleteAccountEvent.asStateFlow()

    private val _showDeleteDialog = MutableStateFlow(false)
    val showDeleteDialog: StateFlow<Boolean> = _showDeleteDialog.asStateFlow()

    init {
        Log.d(TAG, "MenuViewModel initialized, loading user data")
        loadUserData()
        viewModelScope.launch {
            val code = context.dataStore.data.first()[LANGUAGE_KEY] ?: "en"
            _selectedLanguage.value = AppLanguage.fromCode(code)
        }
    }


    private val _showLanguageDialog = MutableStateFlow(false)
    val showLanguageDialog: StateFlow<Boolean> = _showLanguageDialog

    fun showLanguageSelectionDialog() {
        _showLanguageDialog.value = true
    }

    fun dismissLanguageDialog() {
        _showLanguageDialog.value = false
    }

    private val _shouldRecreateActivity = MutableStateFlow(false)
    val shouldRecreateActivity: StateFlow<Boolean> = _shouldRecreateActivity.asStateFlow()

    fun selectLanguage(lang: AppLanguage) {
        viewModelScope.launch {
            context.saveAppLanguage(lang.localeCode)
            _selectedLanguage.value = lang
            _showLanguageDialog.value = false
            _shouldRecreateActivity.value = true
        }
    }

    fun resetRecreateFlag() {
        _shouldRecreateActivity.value = false
    }

    fun loadUserData() {
        viewModelScope.launch {
            Log.d(TAG, "Loading user data")
            _isLoading.value = true
            val result = getUserDataUseCase()
            _userData.value = if (result.isSuccess) {
                val data = result.getOrNull()
                Log.d(TAG, "User data loaded successfully: $data")
                data
            } else {
                Log.e(TAG, "Failed to load user data: ${result.exceptionOrNull()?.message}")
                null
            }
            _isLoading.value = false
        }
    }

    fun signOut() {
        viewModelScope.launch {
            Log.d(TAG, "Signing out from MenuViewModel")
            signOutUseCase()
            _userData.value = null
            _signOutEvent.value = true
            Log.d(TAG, "Sign out complete, user data reset")
        }
    }

    fun showDeleteAccountDialog() {
        _showDeleteDialog.value = true
        Log.d(TAG, "Showing delete account dialog")
    }

    fun dismissDeleteAccountDialog() {
        _showDeleteDialog.value = false
        Log.d(TAG, "Delete account dialog dismissed")
    }

    fun deleteAccount() {
        viewModelScope.launch {
            Log.d(TAG, "Deleting account from MenuViewModel")
            val result = deleteAccountUseCase()
            if (result.isSuccess) {
                _userData.value = null
                _deleteAccountEvent.value = true
                Log.d(TAG, "Account deletion complete, user data reset")
            } else {
                Log.e(TAG, "Failed to delete account: ${result.exceptionOrNull()?.message}")
            }
            _showDeleteDialog.value = false
        }
    }

    fun resetSignOutEvent() {
        _signOutEvent.value = false
        Log.d(TAG, "Sign out event reset")
    }

    fun resetDeleteAccountEvent() {
        _deleteAccountEvent.value = false
        Log.d(TAG, "Delete account event reset")
    }

    companion object {
        private const val TAG = "MenuViewModel"
    }
}