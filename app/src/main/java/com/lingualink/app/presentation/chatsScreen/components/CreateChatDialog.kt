package com.lingualink.app.presentation.chatsScreen.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.lingualink.app.R

@Composable
fun CreateChatDialog(
    visible: Boolean,
    chatTitle: String,
    onTitleChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (visible) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(stringResource(R.string.create_chat_dialog_title)) },
            text = {
                OutlinedTextField(
                    value = chatTitle,
                    onValueChange = onTitleChange,
                    label = { Text(stringResource(R.string.create_chat_dialog_label)) },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = onConfirm) {
                    Text(stringResource(R.string.create_chat_dialog_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text(stringResource(R.string.create_chat_dialog_cancel))
                }
            },
            modifier = modifier
        )
    }
}