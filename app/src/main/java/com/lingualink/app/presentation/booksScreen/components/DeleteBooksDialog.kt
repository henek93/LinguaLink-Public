package com.lingualink.app.presentation.booksScreen.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.lingualink.app.R

@Composable
fun DeleteBooksDialog(
    visible: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    if (visible) {
        AlertDialog(
            onDismissRequest = onDismiss,
            confirmButton = {
                Button(onClick = onConfirm) {
                    Text(stringResource(R.string.delete_books_dialog_confirm))
                }
            },
            dismissButton = {
                Button(onClick = onDismiss) {
                    Text(stringResource(R.string.delete_books_dialog_cancel))
                }
            },
            title = { Text(stringResource(R.string.delete_books_dialog_title)) },
            text = { Text(stringResource(R.string.delete_books_dialog_message)) }
        )
    }
}