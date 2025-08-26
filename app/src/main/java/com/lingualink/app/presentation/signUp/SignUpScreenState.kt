package com.lingualink.app.presentation.signUp

/**
 * Состояния экрана регистрации.
 */
sealed class SignUpScreenState {
    /**
     * Состояние, когда пользователь не вошёл (форма регистрации активна).
     */
    object NotLogin : SignUpScreenState()
    object Loading : SignUpScreenState()

    /**
     * Состояние, когда пользователь успешно зарегистрирован и вошёл.
     *
     * @param firebaseUserId ID пользователя Firebase.
     */
    data class Login(val firebaseUserId: String) : SignUpScreenState()

    /**
     * Состояние, когда произошла ошибка при регистрации.
     *
     * @param message Текст ошибки.
     */
    data class Error(val message: String) : SignUpScreenState()
}