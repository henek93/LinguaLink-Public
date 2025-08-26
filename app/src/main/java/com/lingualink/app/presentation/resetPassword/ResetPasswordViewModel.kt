package com.lingualink.app.presentation.resetPassword

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lingualink.app.R
import com.lingualink.app.domain.useCase.auth.ResetPasswordUseCase
import com.lingualink.app.utils.validateEmailUtil
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ResetPasswordViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val resetPasswordUseCase: ResetPasswordUseCase
) : ViewModel() {

    private val _screenState =
        MutableStateFlow<ResetPasswordScreenState>(ResetPasswordScreenState.Initial)
    val screenState: StateFlow<ResetPasswordScreenState> = _screenState.asStateFlow()

    fun resetPassword(email: String) {
        viewModelScope.launch {
            _screenState.value = ResetPasswordScreenState.Loading
            val result = resetPasswordUseCase(email)
            _screenState.value = if (result.isSuccess) {
                ResetPasswordScreenState.Success(context.getString(R.string.reset_password_success))
            } else {
                val errorMessage = result.exceptionOrNull()?.message
                    ?: context.getString(R.string.reset_password_error)
                Log.e("ResetPasswordViewModel", errorMessage)
                ResetPasswordScreenState.Error(errorMessage)
            }
        }
    }

    fun validateEmail(email: String): String? {
        return validateEmailUtil(email)
    }
}