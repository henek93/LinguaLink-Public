package com.lingualink.app.presentation.redingScreen.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lingualink.app.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReadingProgress(
    currentProgress: Float,
    chapterTitle: String,
    remainingPages: Int,
    modifier: Modifier = Modifier,
    onChapterMenuClickListener: () -> Unit
) {
    val activeColor = MaterialTheme.colorScheme.onSurface

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(
                    onClick = onChapterMenuClickListener,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = stringResource(R.string.menu_content_description),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = chapterTitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 14.sp
                    )
                )
            }

            Text(
                text = stringResource(R.string.remaining_pages, remainingPages),
                style = MaterialTheme.typography.bodySmall.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 12.sp
                )
            )
        }

        Slider(
            modifier = Modifier
                .fillMaxWidth()
                .height(16.dp)
                .padding(start = 8.dp),
            value = currentProgress,
            onValueChange = { },
            valueRange = 0f..1f,
            steps = 0,
            thumb = {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .offset(y = 2.dp)
                        .clip(CircleShape)
                        .background(color = MaterialTheme.colorScheme.onSurface)
                )
            },
            track = { sliderState ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))
                        .drawWithContent {
                            val activeWidth = size.width * sliderState.value
                            drawRect(
                                color = activeColor,
                                size = androidx.compose.ui.geometry.Size(
                                    width = activeWidth,
                                    height = size.height
                                )
                            )
                        }
                )
            }
        )

        Text(
            text = stringResource(R.string.book_progress, (currentProgress * 100).toInt()),
            style = MaterialTheme.typography.bodySmall.copy(
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 12.sp
            ),
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(top = 4.dp)
        )
    }
}