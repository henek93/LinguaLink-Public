package com.lingualink.app.presentation.redingScreen.components

import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lingualink.app.R
import com.lingualink.app.presentation.redingScreen.PageElement
import com.lingualink.app.presentation.redingScreen.ReadingViewModel

private const val TAG = "ReadingContent"

@Composable
fun ReadingContent(
    bookContent: List<PageElement>,
    fontSize: Float,
    density: Density,
    scrollState: LazyListState,
    viewModel: ReadingViewModel
) {
    LazyColumn(
        state = scrollState,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(bookContent, key = { element ->
            when (element) {
                is PageElement.ChapterElement -> "chapter_${element.title}"
                is PageElement.TextElement -> "text_${element.text.text.hashCode()}"
                is PageElement.ImageElement -> "image_${element.altText ?: element.hashCode()}"
                is PageElement.SeparatorElement -> "separator_${element.text}"
            }
        }) { element ->
            when (element) {
                is PageElement.TextElement -> {
                    Text(
                        text = element.text,
                        fontSize = fontSize.sp,
                        lineHeight = if (element.isHeading) (fontSize * 1.8f).sp else (fontSize * 1.5f).sp,
                        textAlign = if (element.isHeading) TextAlign.Center else TextAlign.Justify,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(min = 100.dp)
                            .padding(bottom = if (element.isHeading) 8.dp else 2.dp),
                        color = MaterialTheme.colorScheme.onBackground,
                        softWrap = true,
                        maxLines = Int.MAX_VALUE,
                        onTextLayout = { textLayoutResult ->
                            val heightPx = textLayoutResult.size.height.toFloat()
                            Log.d(
                                TAG,
                                "Text '${element.text.text.take(30)}...', height=$heightPx, lines=${textLayoutResult.lineCount}"
                            )
                            viewModel.setTextHeight(element.text.text, heightPx)
                        }
                    )
                }

                is PageElement.ImageElement -> {
                    Image(
                        bitmap = element.image,
                        contentDescription = element.altText
                            ?: stringResource(R.string.book_image_description),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(with(density) { element.heightPx.toDp() })
                            .padding(vertical = 16.dp)
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f))
                    )
                    Log.d(
                        TAG,
                        "Image rendered, height=${element.heightPx}px, alt=${element.altText}"
                    )
                }

                is PageElement.SeparatorElement -> {
                    Text(
                        text = element.text,
                        fontSize = (fontSize - 2f).sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                    )
                }

                is PageElement.ChapterElement -> {
                    Text(
                        text = element.title,
                        fontSize = (fontSize + 4f).sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        lineHeight = (fontSize * 1.8f).sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(min = 100.dp)
                            .padding(vertical = 16.dp),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Log.d(TAG, "Chapter title rendered: ${element.title}")
                }
            }
        }
    }
}