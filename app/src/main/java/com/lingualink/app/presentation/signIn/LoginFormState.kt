package com.lingualink.app.presentation.signIn

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable

data class LoginFormState(
    val email: MutableState<String> = mutableStateOf(""),
    val password: MutableState<String> = mutableStateOf(""),
    val phoneNumber: MutableState<String> = mutableStateOf(""),
    val isEmailTab: MutableState<Boolean> = mutableStateOf(true),
    val emailError: MutableState<String?> = mutableStateOf(null),
    val passwordError: MutableState<String?> = mutableStateOf(null),
    val passwordVisible: MutableState<Boolean> = mutableStateOf(false)
) {
    companion object {
        @Composable
        fun rememberLoginFormState(): LoginFormState {
            return LoginFormState(
                email = rememberSaveable { mutableStateOf("") },
                password = rememberSaveable { mutableStateOf("") },
                phoneNumber = rememberSaveable { mutableStateOf("") },
                isEmailTab = rememberSaveable { mutableStateOf(true) },
                emailError = rememberSaveable { mutableStateOf<String?>(null) },
                passwordError = rememberSaveable { mutableStateOf<String?>(null) },
                passwordVisible = rememberSaveable { mutableStateOf(false) }
            )
        }

        fun reset(formState: LoginFormState) {
            formState.email.value = ""
            formState.password.value = ""
            formState.phoneNumber.value = ""
            formState.isEmailTab.value = true
            formState.emailError.value = null
            formState.passwordError.value = null
            formState.passwordVisible.value = false
        }
    }
}