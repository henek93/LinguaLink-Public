package com.lingualink.app.presentation.redingScreen.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TextDecrease
import androidx.compose.material.icons.filled.TextIncrease
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lingualink.app.R
import com.lingualink.app.presentation.redingScreen.ReadingViewModel

@Composable
fun ReadingMenu(
    modifier: Modifier = Modifier,
    isVisible: Boolean,
    viewModel: ReadingViewModel,
    onChapterMenuClick: () -> Unit,
    readingProgress: Float,
    chapterTitle: String,
    remainingPages: Int
) {
    val menuAlpha by animateFloatAsState(
        targetValue = if (isVisible) 1f else 0f,
        label = "MenuAlpha"
    )
    val menuOffset by animateDpAsState(
        targetValue = if (isVisible) 0.dp else 100.dp,
        label = "MenuOffset"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(if (isVisible) MaterialTheme.colorScheme.surface else Color.Transparent)
            .offset(y = menuOffset)
            .alpha(menuAlpha)
            .padding(12.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            ReadingProgress(
                currentProgress = readingProgress / 100f,
                chapterTitle = chapterTitle,
                remainingPages = remainingPages,
                modifier = Modifier.fillMaxWidth(),
                onChapterMenuClickListener = onChapterMenuClick
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IconButton(
                    onClick = { viewModel.decreaseFontSize() },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.TextDecrease,
                        contentDescription = stringResource(R.string.decrease_font),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                IconButton(
                    onClick = { viewModel.increaseFontSize() },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.TextIncrease,
                        contentDescription = stringResource(R.string.increase_font),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}