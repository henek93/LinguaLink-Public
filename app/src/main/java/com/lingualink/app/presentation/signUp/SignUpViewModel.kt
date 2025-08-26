package com.lingualink.app.presentation.signUp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lingualink.app.domain.useCase.auth.SignInWithGoogleUseCase
import com.lingualink.app.domain.useCase.auth.SignUpUseCase
import com.lingualink.app.utils.validateEmailUtil
import com.lingualink.app.utils.validateNameUtil
import com.lingualink.app.utils.validatePasswordUtil
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SignUpViewModel @Inject constructor(
    private val signUpUseCase: SignUpUseCase,
    private val signInWithGoogleUseCase: SignInWithGoogleUseCase
) : ViewModel() {

    private val _screenState = MutableStateFlow<SignUpScreenState>(SignUpScreenState.NotLogin)
    val screenState: StateFlow<SignUpScreenState> = _screenState.asStateFlow()

    fun signUp(email: String, password: String, name: String) {
        viewModelScope.launch {
            _screenState.value = SignUpScreenState.Loading
            val result = signUpUseCase(email.trim(), password.trim(), name.trim())
            _screenState.value = if (result.isSuccess) {
                SignUpScreenState.Login("new_user")
            } else {
                val errorMessage = result.exceptionOrNull()?.message ?: "Registration failed"
                SignUpScreenState.Error(errorMessage)
            }
        }
    }

    fun signInWithGoogle(idToken: String) {
        viewModelScope.launch {
            _screenState.value = SignUpScreenState.Loading
            val result = signInWithGoogleUseCase(idToken)
            _screenState.value = if (result.isSuccess) {
                SignUpScreenState.Login("new_user")
            } else {
                val errorMessage = result.exceptionOrNull()?.message ?: "Google sign-in failed"
                SignUpScreenState.Error(errorMessage)
            }
        }
    }

    fun validateName(name: String): String? {
        return validateNameUtil(name)
    }

    fun validateEmail(email: String): String? {
        return validateEmailUtil(email)
    }

    fun validatePassword(password: String): String? {
        return validatePasswordUtil(password)
    }
}