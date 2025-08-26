package com.lingualink.app.presentation.signUp

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lingualink.app.presentation.signUp.compoenents.ActionButtons
import com.lingualink.app.presentation.signUp.compoenents.HeaderSection
import com.lingualink.app.presentation.signUp.compoenents.InputFields
import com.lingualink.app.utils.onGoogleSignInClicked

@Composable
fun SignUpScreen(
    navigateToHomeScreen: () -> Unit, navigateToLoginScreen: () -> Unit
) {
    val viewModel: SignUpViewModel = hiltViewModel()
    val screenState = viewModel.screenState.collectAsState()

    SignUpScreenContent(
        screenState = screenState.value,
        viewModel = viewModel,
        navigateToHomeScreen = navigateToHomeScreen,
        navigateToLoginScreen = navigateToLoginScreen
    )
}

@Composable
fun SignUpScreenContent(
    screenState: SignUpScreenState,
    viewModel: SignUpViewModel,
    navigateToHomeScreen: () -> Unit,
    navigateToLoginScreen: () -> Unit
) {
    val context = LocalContext.current
    val formState = FormState.rememberFormState()

    LaunchedEffect(screenState) {
        when (screenState) {
            is SignUpScreenState.Login -> navigateToHomeScreen()
            is SignUpScreenState.Error -> {
                Toast.makeText(context, screenState.message, Toast.LENGTH_SHORT).show()
            }

            else -> Unit
        }
    }

    when (screenState) {
        SignUpScreenState.NotLogin, is SignUpScreenState.Error -> {
            RegistrationForm(
                formState = formState,
                viewModel = viewModel,
                navigateToLoginScreen = navigateToLoginScreen,
                isLoading = false,
                context = context
            )
        }

        SignUpScreenState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.CircularProgressIndicator()
            }
        }

        is SignUpScreenState.Login -> Unit // Навигация уже обработана в LaunchedEffect
    }
}

@Composable
fun RegistrationForm(
    formState: FormState,
    viewModel: SignUpViewModel,
    navigateToLoginScreen: () -> Unit,
    isLoading: Boolean,
    context: Context
) {
    val scrollState = androidx.compose.foundation.rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
            .imePadding()
            .verticalScroll(scrollState),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        HeaderSection()
        InputFields(formState = formState, viewModel = viewModel)
        ActionButtons(
            onSignUpClick = {
                formState.nameError.value = viewModel.validateName(formState.name.value)
                formState.emailError.value = viewModel.validateEmail(formState.email.value)
                formState.passwordError.value = viewModel.validatePassword(formState.password.value)

                if (formState.nameError.value == null && formState.emailError.value == null && formState.passwordError.value == null) {
                    if (formState.name.value.isNotEmpty() && formState.email.value.isNotEmpty() && formState.password.value.isNotEmpty()) {
                        viewModel.signUp(
                            formState.email.value, formState.password.value, formState.name.value
                        )
                    }
                }
            },
            onGoogleSignInClick = {
                onGoogleSignInClicked(
                    signInWithGoogle = { viewModel.signInWithGoogle(it) },
                    context = context,
                    coroutineScope = coroutineScope
                )
            },
            navigateToLoginScreen = navigateToLoginScreen,
            isLoading = isLoading,
            formState = formState
        )
    }
}