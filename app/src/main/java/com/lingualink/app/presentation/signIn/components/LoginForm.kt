package com.lingualink.app.presentation.signIn.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.lingualink.app.presentation.signIn.LoginFormState
import com.lingualink.app.presentation.signIn.SignInViewModel
import com.lingualink.app.utils.onGoogleSignInClicked

@Composable
fun LoginForm(
    formState: LoginFormState,
    viewModel: SignInViewModel,
    onNavigateToSignUp: () -> Unit,
    navigateToResetPassword: () -> Unit,
    isLoading: Boolean
) {
    val scrollState = androidx.compose.foundation.rememberScrollState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 24.dp)
            .imePadding()
            .verticalScroll(scrollState),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Top
    ) {
        HeaderSection()
        LoginHeader()
        TabSelection(
            isEmailTab = formState.isEmailTab.value,
            onTabChange = { formState.isEmailTab.value = it }
        )
        InputFields(
            formState = formState,
            viewModel = viewModel,
            onForgotPasswordClick = { navigateToResetPassword() }
        )
        ButtonsGroup(
            onSignInClick = {
                formState.emailError.value = viewModel.validateEmail(formState.email.value)
                formState.passwordError.value = viewModel.validatePassword(formState.password.value)

                if (formState.emailError.value == null && formState.passwordError.value == null) {
                    if (formState.isEmailTab.value && formState.email.value.isNotEmpty() && formState.password.value.isNotEmpty()) {
                        viewModel.signInWithEmailAndPassword(
                            formState.email.value,
                            formState.password.value
                        )
                    } else if (!formState.isEmailTab.value && formState.phoneNumber.value.isNotEmpty() && formState.password.value.isNotEmpty()) {

                    }
                }
            },
            onGoogleSignInClick = {
                onGoogleSignInClicked(
                    signInWithGoogle = viewModel::signInWithGoogle,
                    context = context,
                    coroutineScope = coroutineScope
                )
            },
            onSignUpClick = onNavigateToSignUp,
            isLoading = isLoading
        )
    }

}

