package com.lingualink.app.utils

import android.content.Context
import android.util.Log
import android.util.Patterns
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.lingualink.app.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.util.UUID


fun onGoogleSignInClicked(
    signInWithGoogle: (String) -> Unit,
    context: Context,
    coroutineScope: CoroutineScope
) {

    coroutineScope.launch {
        try {
            val credentialManager = CredentialManager.create(context)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setServerClientId(context.getString(R.string.default_web_client_id))
                .setFilterByAuthorizedAccounts(true)
                .setAutoSelectEnabled(false)
                .setNonce(UUID.randomUUID().toString())
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = credentialManager.getCredential(context, request)
            val credential = result.credential

            if (credential is CustomCredential &&
                credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                val googleIdTokenCredential =
                    GoogleIdTokenCredential.createFrom(credential.data)
                signInWithGoogle(googleIdTokenCredential.idToken)
            } else {
                Log.d("GoogleSignIn", "Invalid credential type: ${credential.type})")
            }
        } catch (e: GetCredentialException) {
            Log.d("GoogleSignIn", "Google Sign-in failed: ${e.message}")
        } catch (e: Exception) {
            Log.d("GoogleSignIn", "Google Sign-in failed: ${e.message}")
        }
    }
}

/**
 * Валидация имени: цифры могут быть только в начале, далее только буквы и пробелы, минимум 2 символа.
 */
fun validateNameUtil(name: String): String? {
    return when {
        name.isBlank() -> "Name cannot be empty"
        !name.matches(Regex("^[0-9]*[a-zA-Z\\s]+$")) -> "Name can only start with numbers, followed by letters and spaces"
        name.length < 2 -> "Name must be at least 2 characters long"
        else -> null
    }
}

/**
 * Валидация email: должен соответствовать стандартному формату email.
 */
fun validateEmailUtil(email: String): String? {
    return if (email.isBlank()) {
        "Email cannot be empty"
    } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
        "Invalid email format"
    } else {
        null
    }
}

/**
 * Валидация пароля: минимум 6 символов, должен содержать буквы и цифры.
 */
fun validatePasswordUtil(password: String): String? {
    return when {
        password.isBlank() -> "Password cannot be empty"
        password.length < 6 -> "Password must be at least 6 characters long"
        !password.matches(Regex("^(?=.*[A-Za-z])(?=.*\\d).+$")) -> "Password must contain letters and numbers"
        else -> null
    }
}