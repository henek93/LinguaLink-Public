package com.lingualink.app.presentation.signIn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lingualink.app.domain.useCase.auth.SignInUseCase
import com.lingualink.app.domain.useCase.auth.SignInWithGoogleUseCase
import com.lingualink.app.utils.validateEmailUtil
import com.lingualink.app.utils.validatePasswordUtil
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SignInViewModel @Inject constructor(
    private val signInUseCase: SignInUseCase,
    private val signInWithGoogleUseCase: SignInWithGoogleUseCase
) : ViewModel() {

    private val _screenState = MutableStateFlow<SignInScreenState>(SignInScreenState.Initial)
    val screenState: StateFlow<SignInScreenState> = _screenState.asStateFlow()

    fun signInWithEmailAndPassword(email: String, password: String) {
        viewModelScope.launch {
            _screenState.value = SignInScreenState.Loading
            val result = signInUseCase(email, password)
            _screenState.value = if (result.isSuccess) {
                SignInScreenState.SignIn(null)
            } else {
                val errorMessage = result.exceptionOrNull()?.message ?: "Login failed"
                SignInScreenState.Error(errorMessage)
            }
        }
    }

    fun signInWithGoogle(idToken: String) {
        viewModelScope.launch {
            _screenState.value = SignInScreenState.Loading
            val result = signInWithGoogleUseCase(idToken)
            _screenState.value = if (result.isSuccess) {
                SignInScreenState.SignIn(null)
            } else {
                val errorMessage = result.exceptionOrNull()?.message ?: "Google sign-in failed"
                SignInScreenState.Error(errorMessage)
            }
        }
    }

    fun validateEmail(email: String): String? {
        return validateEmailUtil(email)
    }

    fun validatePassword(password: String): String? {
        return validatePasswordUtil(password)
    }
}