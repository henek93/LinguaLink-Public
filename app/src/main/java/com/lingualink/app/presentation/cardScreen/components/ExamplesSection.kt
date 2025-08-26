package com.lingualink.app.presentation.cardScreen.components

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lingualink.app.R

@Composable
fun ExamplesSection(examples: List<String>, translations: List<String>?) {
    SectionCard(title = stringResource(R.string.examples_section_title)) {
        examples.forEachIndexed { index, example ->
            Text(
                text = example,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            translations?.getOrNull(index)?.let { translation ->
                Text(
                    text = translation,
                    fontSize = 14.sp,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}