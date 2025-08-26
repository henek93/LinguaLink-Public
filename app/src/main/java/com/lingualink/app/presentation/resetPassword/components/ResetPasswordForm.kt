package com.lingualink.app.presentation.resetPassword.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults.buttonColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lingualink.app.R
import com.lingualink.app.presentation.resetPassword.ResetPasswordViewModel

@Composable
fun ResetPasswordForm(
    viewModel: ResetPasswordViewModel, onNavigateBack: () -> Unit
) {
    val formState = ResetPasswordFormState.rememberResetPasswordFormState()
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 24.dp)
            .imePadding()
            .verticalScroll(scrollState)
    ) {
        Text(
            text = stringResource(R.string.reset_password_title),
            fontSize = 32.sp,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            text = stringResource(R.string.reset_password_subtitle),
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 24.dp)
        )
        OutlinedTextField(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            value = formState.email.value,
            onValueChange = { newEmail ->
                formState.email.value = newEmail
                formState.emailError.value = viewModel.validateEmail(newEmail)
            },
            label = { Text(stringResource(R.string.email_label)) },
            placeholder = {
                Text(
                    stringResource(R.string.email_placeholder),
                    color = MaterialTheme.colorScheme.outline
                )
            },
            isError = formState.emailError.value != null,
            supportingText = {
                formState.emailError.value?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            },
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Email),
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (formState.emailError.value != null)
                    MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.outline,
                unfocusedBorderColor = if (formState.emailError.value != null)
                    MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.outline.copy(
                    alpha = 0.5f
                ),
                focusedLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                unfocusedLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                focusedPlaceholderColor = MaterialTheme.colorScheme.outline,
                cursorColor = MaterialTheme.colorScheme.primary,
                errorBorderColor = MaterialTheme.colorScheme.error
            )
        )
        Button(
            onClick = {
                formState.emailError.value = viewModel.validateEmail(formState.email.value)
                if (formState.emailError.value == null && formState.email.value.isNotEmpty()) {
                    viewModel.resetPassword(formState.email.value)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            contentPadding = PaddingValues(8.dp),
            colors = buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Text(
                text = stringResource(R.string.reset_password_button),
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
        TextButton(
            onClick = onNavigateBack, modifier = Modifier.padding(top = 8.dp)
        ) {
            Text(
                text = stringResource(R.string.back_to_login),
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}