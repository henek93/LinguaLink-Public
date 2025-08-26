package com.lingualink.app.presentation.signIn.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lingualink.app.R
import com.lingualink.app.presentation.signIn.LoginFormState
import com.lingualink.app.presentation.signIn.SignInViewModel

@Composable
fun InputFields(
    formState: LoginFormState,
    viewModel: SignInViewModel,
    onForgotPasswordClick: () -> Unit
) {
    Column {
        if (formState.isEmailTab.value) {
            Text(
                text = stringResource(R.string.email_label),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 8.dp)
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
                    focusedBorderColor = if (formState.emailError.value != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline,
                    unfocusedBorderColor = if (formState.emailError.value != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline.copy(
                        alpha = 0.5f
                    ),
                    focusedLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                    focusedPlaceholderColor = MaterialTheme.colorScheme.outline,
                    cursorColor = MaterialTheme.colorScheme.primary,
                    errorBorderColor = MaterialTheme.colorScheme.error
                )
            )
        } else {
            Text(
                text = stringResource(R.string.phone_label),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            OutlinedTextField(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                value = formState.phoneNumber.value,
                onValueChange = { formState.phoneNumber.value = it },
                label = { Text(stringResource(R.string.phone_label)) },
                placeholder = { Text(stringResource(R.string.phone_placeholder)) },
                keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.outline,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                    focusedLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                    unfocusedLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                    focusedPlaceholderColor = MaterialTheme.colorScheme.outline,
                    cursorColor = MaterialTheme.colorScheme.primary,
                    errorBorderColor = MaterialTheme.colorScheme.error
                )
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.password_label),
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(R.string.forgot_password),
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable { onForgotPasswordClick() }
            )
        }

        OutlinedTextField(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            value = formState.password.value,
            onValueChange = { newPassword ->
                formState.password.value = newPassword
                formState.passwordError.value = viewModel.validatePassword(newPassword)
            },
            label = { Text(stringResource(R.string.password_label)) },
            visualTransformation = if (!formState.passwordVisible.value) PasswordVisualTransformation() else VisualTransformation.None,
            trailingIcon = {
                IconButton(onClick = {
                    formState.passwordVisible.value = !formState.passwordVisible.value
                }) {
                    Icon(
                        imageVector = if (formState.passwordVisible.value) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = stringResource(R.string.password_visibility_toggle),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            isError = formState.passwordError.value != null,
            supportingText = {
                formState.passwordError.value?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            },
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Password),
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (formState.passwordError.value != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline,
                unfocusedBorderColor = if (formState.passwordError.value != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline.copy(
                    alpha = 0.5f
                ),
                focusedLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                unfocusedLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                cursorColor = MaterialTheme.colorScheme.primary,
                errorBorderColor = MaterialTheme.colorScheme.error
            )
        )
    }
}