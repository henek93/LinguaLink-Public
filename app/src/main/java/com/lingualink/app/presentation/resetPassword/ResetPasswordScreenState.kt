package com.lingualink.app.presentation.resetPassword

sealed class ResetPasswordScreenState {
    object Initial : ResetPasswordScreenState()
    object Loading : ResetPasswordScreenState()
    data class Success(val message: String) : ResetPasswordScreenState()
    data class Error(val message: String) : ResetPasswordScreenState()
}