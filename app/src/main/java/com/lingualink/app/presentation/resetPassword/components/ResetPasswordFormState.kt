package com.lingualink.app.presentation.resetPassword.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable

data class ResetPasswordFormState(
    val email: MutableState<String> = mutableStateOf(""),
    val emailError: MutableState<String?> = mutableStateOf(null)
) {
    companion object {
        @Composable
        fun rememberResetPasswordFormState(): ResetPasswordFormState {
            return ResetPasswordFormState(
                email = rememberSaveable { mutableStateOf("") },
                emailError = rememberSaveable { mutableStateOf<String?>(null) }
            )
        }

        fun reset(formState: ResetPasswordFormState) {
            formState.email.value = ""
            formState.emailError.value = null
        }
    }
}