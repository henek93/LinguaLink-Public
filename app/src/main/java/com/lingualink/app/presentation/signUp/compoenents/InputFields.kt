package com.lingualink.app.presentation.signUp.compoenents

import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lingualink.app.R
import com.lingualink.app.presentation.signUp.FormState
import com.lingualink.app.presentation.signUp.SignUpViewModel

@Composable
fun InputFields(
    formState: FormState,
    viewModel: SignUpViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp)
    ) {
        Text(
            text = stringResource(R.string.name_label),
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        OutlinedTextField(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .onFocusChanged { focusState ->
                    formState.isNameFocused.value = focusState.isFocused
                },
            value = formState.name.value,
            onValueChange = { newName ->
                formState.name.value = newName
                if (formState.isNameFocused.value) formState.nameError.value = null
            },
            label = { Text(stringResource(R.string.name_label)) },
            placeholder = {
                Text(
                    stringResource(R.string.name_placeholder),
                    color = MaterialTheme.colorScheme.outline
                )
            },
            isError = formState.nameError.value != null,
            supportingText = {
                formState.nameError.value?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            },
            keyboardOptions = KeyboardOptions.Default.copy(keyboardType = KeyboardType.Text),
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (formState.nameError.value != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline,
                unfocusedBorderColor = if (formState.nameError.value != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline.copy(
                    alpha = 0.5f
                ),
                focusedLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                unfocusedLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                focusedPlaceholderColor = MaterialTheme.colorScheme.outline,
                cursorColor = MaterialTheme.colorScheme.primary,
                errorBorderColor = MaterialTheme.colorScheme.error
            )
        )

        // Email Field
        Text(
            text = stringResource(R.string.email_label),
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        OutlinedTextField(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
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

        // Password Field
        Text(
            text = stringResource(R.string.password_label),
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        OutlinedTextField(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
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
                Column {
                    Text(
                        text = stringResource(R.string.password_requirements),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        fontSize = 12.sp,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    formState.passwordError.value?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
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