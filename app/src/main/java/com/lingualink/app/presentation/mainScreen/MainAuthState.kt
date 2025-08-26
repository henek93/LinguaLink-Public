package com.lingualink.app.presentation.mainScreen

import com.lingualink.app.domain.entity.UserData

sealed class MainAuthState {
    object Loading : MainAuthState()
    data class Authenticated(val userData: UserData) : MainAuthState()
    object Unauthenticated : MainAuthState()
    data class Error(val message: String) : MainAuthState()
}