package com.lingualink.app.presentation.translate.сomponents

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.lingualink.app.R
import java.util.Locale

@Composable
fun TranslatedText(
    error: String?, translatedText: String, modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = error to translatedText, transitionSpec = {
            fadeIn(animationSpec = tween(300)) + scaleIn(initialScale = 0.8f) togetherWith fadeOut(
                animationSpec = tween(300)
            ) + scaleOut(targetScale = 0.8f)
        }, modifier = modifier.padding(top = 8.dp, bottom = 8.dp)
    ) { (error, translated) ->
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 200.dp)
                .verticalScroll(rememberScrollState())
        ) {
            if (error != null) {
                Text(
                    text = when {
                        error.contains("403") -> stringResource(R.string.error_invalid_api_key)
                        error.contains("429") -> stringResource(R.string.error_rate_limit_exceeded)
                        else -> stringResource(R.string.error_general, error)
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Start
                )
            } else {
                Text(
                    text = translated.replaceFirstChar {
                        if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Start
                )
            }
        }
    }
}