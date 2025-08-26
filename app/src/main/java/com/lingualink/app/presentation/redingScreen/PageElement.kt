package com.lingualink.app.presentation.redingScreen

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.text.AnnotatedString

sealed class PageElement {
    data class TextElement(
        val text: AnnotatedString,
        val isHeading: Boolean = false
    ) : PageElement()

    data class ImageElement(
        val image: ImageBitmap,
        val heightPx: Float,
        val altText: String? = null
    ) : PageElement()

    data class SeparatorElement(val text: String = "—") : PageElement()

    data class ChapterElement(val title: String) : PageElement()
}