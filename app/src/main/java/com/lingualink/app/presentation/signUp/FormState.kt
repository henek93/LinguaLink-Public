package com.lingualink.app.presentation.signUp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable

data class FormState(
    val name: MutableState<String> = mutableStateOf(""),
    val email: MutableState<String> = mutableStateOf(""),
    val password: MutableState<String> = mutableStateOf(""),
    val nameError: MutableState<String?> = mutableStateOf(null),
    val emailError: MutableState<String?> = mutableStateOf(null),
    val passwordError: MutableState<String?> = mutableStateOf(null),
    val isNameFocused: MutableState<Boolean> = mutableStateOf(false),
    val passwordVisible: MutableState<Boolean> = mutableStateOf(false),
    val termsAccepted: MutableState<Boolean> = mutableStateOf(false)
) {
    companion object {
        @Composable
        fun rememberFormState(): FormState {
            return FormState(
                name = rememberSaveable { mutableStateOf("") },
                email = rememberSaveable { mutableStateOf("") },
                password = rememberSaveable { mutableStateOf("") },
                nameError = rememberSaveable { mutableStateOf<String?>(null) },
                emailError = rememberSaveable { mutableStateOf<String?>(null) },
                passwordError = rememberSaveable { mutableStateOf<String?>(null) },
                isNameFocused = rememberSaveable { mutableStateOf(false) },
                passwordVisible = rememberSaveable { mutableStateOf(false) },
                termsAccepted = rememberSaveable { mutableStateOf(false) }
            )
        }

        fun reset(formState: FormState) {
            formState.name.value = ""
            formState.email.value = ""
            formState.password.value = ""
            formState.nameError.value = null
            formState.emailError.value = null
            formState.passwordError.value = null
            formState.isNameFocused.value = false
            formState.passwordVisible.value = false
            formState.termsAccepted.value = false
        }
    }
}