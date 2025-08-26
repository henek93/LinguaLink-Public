package com.lingualink.app.presentation.signIn.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import com.lingualink.app.R

@Composable
fun ConsentDialog(
    onConsentGiven: () -> Unit, onDecline: () -> Unit
) {
    val annotatedString = buildAnnotatedString {
        append(stringResource(R.string.consent_message))
        pushLink(
            LinkAnnotation.Url(
                url = "https://henek93.github.io/Lingua-Link-docs/privacy-policy.html",
                styles = TextLinkStyles(
                    SpanStyle(
                        color = MaterialTheme.colorScheme.primary,
                        textDecoration = TextDecoration.Underline
                    )
                )
            )
        )
        append(" ")
        append(stringResource(R.string.privacy_policy))
        pop()
        append(" ")
        append(stringResource(R.string.and))
        append(" ")
        pushLink(
            LinkAnnotation.Url(
                url = "https://henek93.github.io/Lingua-Link-docs/terms-of-service.html",
                styles = TextLinkStyles(
                    SpanStyle(
                        color = MaterialTheme.colorScheme.primary,
                        textDecoration = TextDecoration.Underline
                    )
                )
            )
        )
        append(stringResource(R.string.terms_of_service))
        pop()
    }

    AlertDialog(
        onDismissRequest = { onDecline() },
        title = { Text(stringResource(R.string.consent_title)) },
        text = {
            Text(
                text = annotatedString, style = MaterialTheme.typography.bodyMedium
            )
        },
        confirmButton = {
            TextButton(onClick = { onConsentGiven() }) {
                Text(stringResource(R.string.consent_agree))
            }
        },
        dismissButton = {
            TextButton(onClick = { onDecline() }) {
                Text(stringResource(R.string.consent_decline))
            }
        })
}