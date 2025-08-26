package com.lingualink.app.presentation.signIn

import com.google.firebase.auth.FirebaseUser

/**
 * Состояния экрана входа.
 */
sealed class SignInScreenState {
    /**
     * Начальное состояние, когда форма входа отображается.
     */
    object Initial : SignInScreenState()
    object Loading : SignInScreenState()

    /**
     * Состояние, когда пользователь успешно вошёл.
     *
     * @param firebaseUser Пользователь Firebase (nullable).
     */
    data class SignIn(val firebaseUser: FirebaseUser?) : SignInScreenState()

    /**
     * Состояние, когда произошла ошибка при входе.
     *
     * @param message Текст ошибки.
     */
    data class Error(val message: String) : SignInScreenState()
}