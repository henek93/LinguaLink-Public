package com.lingualink.app.presentation.resetPassword

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import com.lingualink.app.presentation.resetPassword.components.ResetPasswordForm

@Composable
fun ResetPasswordScreen(
    navigateToLoginScreen: () -> Unit,
    navigateBack: () -> Unit,
    viewModel: ResetPasswordViewModel = hiltViewModel()
) {
    val screenState by viewModel.screenState.collectAsState()
    val context = LocalContext.current


    LaunchedEffect(screenState) {
        when (screenState) {
            is ResetPasswordScreenState.Success -> {
                Toast.makeText(
                    context,
                    (screenState as ResetPasswordScreenState.Success).message,
                    Toast.LENGTH_LONG
                ).show()
            }

            is ResetPasswordScreenState.Error -> {
                Toast.makeText(
                    context,
                    (screenState as ResetPasswordScreenState.Error).message,
                    Toast.LENGTH_SHORT
                ).show()
            }

            else -> Unit
        }
    }

    when (screenState) {
        is ResetPasswordScreenState.Initial, is ResetPasswordScreenState.Error -> {
            ResetPasswordForm(
                viewModel = viewModel, onNavigateBack = navigateBack
            )
        }

        ResetPasswordScreenState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is ResetPasswordScreenState.Success -> {
            navigateToLoginScreen()
        }
    }
}