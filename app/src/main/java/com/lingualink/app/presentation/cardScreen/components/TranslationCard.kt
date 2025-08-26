package com.lingualink.app.presentation.cardScreen.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons.AutoMirrored
import androidx.compose.material.icons.Icons.Default
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lingualink.app.R
import com.lingualink.app.domain.entity.Word
import java.util.Locale

@Composable
fun TranslationCard(
    sourceText: String,
    translatedText: String,
    sourceLanguage: String?,
    targetLanguage: String,
    error: String?,
    isLoading: Boolean,
    word: Word?,
    isInDictionary: Boolean,
    onSourceTextChange: (String) -> Unit,
    onSwapLanguages: () -> Unit,
    onSpeakSource: () -> Unit,
    onSpeakTranslation: () -> Unit,
    onCopySource: () -> Unit,
    onCopyTranslation: () -> Unit,
    onToggleDictionary: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = sourceLanguage?.let { getLanguageName(it, Locale.getDefault()) }
                        ?: stringResource(R.string.detecting_language),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 16.sp
                )
                IconButton(
                    onClick = onSwapLanguages,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Default.SwapHoriz,
                        contentDescription = stringResource(R.string.swap_languages_content_description),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = getLanguageName(targetLanguage, Locale.getDefault()),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 16.sp
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 200.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                BasicTextField(
                    value = sourceText,
                    onValueChange = onSourceTextChange,
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    decorationBox = { innerTextField ->
                        if (sourceText.isEmpty()) {
                            Text(
                                text = stringResource(R.string.enter_word_placeholder),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        innerTextField()
                    }
                )
            }

            word?.transcription?.let {
                Text(
                    text = "[$it]",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Start
            ) {
                IconButton(
                    onClick = onSpeakSource,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = AutoMirrored.Default.VolumeUp,
                        contentDescription = stringResource(R.string.speak_original_content_description),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                IconButton(
                    onClick = onCopySource,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Default.ContentCopy,
                        contentDescription = stringResource(R.string.copy_original_content_description),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 200.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                when {
                    isLoading && translatedText.isEmpty() -> {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(24.dp)
                                .align(Alignment.CenterStart),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.dp
                        )
                    }

                    error != null && translatedText.isEmpty() -> {
                        Text(
                            text = when {
                                error.contains("403") -> stringResource(R.string.error_invalid_api_key)
                                error.contains("429") -> stringResource(R.string.error_rate_limit_exceeded)
                                else -> stringResource(R.string.error_translation_failed, error)
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 22.sp
                        )
                    }

                    else -> {
                        Text(
                            text = translatedText.replaceFirstChar { it.uppercase() },
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Start
            ) {
                IconButton(
                    onClick = onSpeakTranslation,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = AutoMirrored.Default.VolumeUp,
                        contentDescription = stringResource(R.string.speak_translation_content_description),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                IconButton(
                    onClick = onCopyTranslation,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Default.ContentCopy,
                        contentDescription = stringResource(R.string.copy_translation_content_description),
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                IconButton(
                    onClick = onToggleDictionary,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = if (isInDictionary) Default.Bookmark else Default.BookmarkBorder,
                        contentDescription = stringResource(
                            if (isInDictionary) R.string.remove_from_dictionary_content_description
                            else R.string.add_to_dictionary_content_description
                        ),
                        tint = if (isInDictionary) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(
                            alpha = 0.6f
                        )
                    )
                }
            }

            word?.partOfSpeech?.let {
                Text(
                    text = "$it${if (word.isRegular != null) " (${if (word.isRegular == true) "regular" else "irregular"})" else ""}",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
            }
        }
    }
}

fun getLanguageName(languageCode: String, locale: Locale): String {
    return when (languageCode) {
        "ru" -> if (locale.language == "ru") "Русский" else "Russian"
        "en" -> if (locale.language == "ru") "Английский" else "English"
        "tt" -> if (locale.language == "ru") "Татарский" else "Tatar"
        else -> languageCode
    }
}