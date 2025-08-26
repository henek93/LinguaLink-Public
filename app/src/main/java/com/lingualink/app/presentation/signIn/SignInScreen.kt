package com.lingualink.app.presentation.signIn

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import com.lingualink.app.presentation.signIn.components.LoginForm

@Composable

fun LoginScreen(
    navigateToSignUp: () -> Unit,
    navigateToHome: () -> Unit,
    navigateToResetPassword: () -> Unit
) {
    val viewModel: SignInViewModel = hiltViewModel()
    val screenState = viewModel.screenState.collectAsState()

    LoginScreenContent(
        screenState = screenState.value,
        viewModel = viewModel,
        onNavigateToSignUp = navigateToSignUp,
        navigateToHome = navigateToHome,
        navigateToResetPassword = navigateToResetPassword
    )
}

@Composable
fun LoginScreenContent(
    screenState: SignInScreenState,
    viewModel: SignInViewModel,
    onNavigateToSignUp: () -> Unit,
    navigateToResetPassword: () -> Unit,
    navigateToHome: () -> Unit
) {
    val context = LocalContext.current
    val formState = LoginFormState.rememberLoginFormState()

    LaunchedEffect(screenState) {
        when (screenState) {
            is SignInScreenState.SignIn -> navigateToHome()
            is SignInScreenState.Error -> {
                Toast.makeText(context, screenState.message, Toast.LENGTH_SHORT).show()
            }

            else -> Unit
        }
    }

    when (screenState) {
        SignInScreenState.Initial, is SignInScreenState.Error -> {
            LoginForm(
                formState = formState,
                viewModel = viewModel,
                onNavigateToSignUp = onNavigateToSignUp,
                isLoading = false,
                navigateToResetPassword = navigateToResetPassword
            )
        }

        SignInScreenState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is SignInScreenState.SignIn -> Unit
    }
}

