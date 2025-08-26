package com.lingualink.app.utils

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color

@Composable
fun WormLoadingIndicator(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    durationMillis: Int = 1500 // Длительность одного цикла анимации
) {
    val leftEnd = remember { Animatable(0f) } // Левый конец линии
    val rightEnd = remember { Animatable(0f) } // Правый конец линии

    LaunchedEffect(Unit) {
        // Бесконечный цикл анимации
        while (true) {
            // Фаза 1: Правый конец доходит до 1.0
            rightEnd.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = durationMillis / 2,
                    easing = LinearEasing
                )
            )
            // Фаза 2: Левый конец догоняет правый
            leftEnd.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = durationMillis / 2,
                    easing = LinearEasing
                )
            )
            // Сброс обоих концов в 0 для повторения
            leftEnd.snapTo(0f)
            rightEnd.snapTo(0f)
        }
    }

    Canvas(modifier = modifier) {
        val canvasWidth = size.width
        val leftX = leftEnd.value * canvasWidth
        val rightX = rightEnd.value * canvasWidth

        drawLine(
            color = color,
            start = Offset(leftX, size.height / 2),
            end = Offset(rightX, size.height / 2),
            strokeWidth = 8f
        )
    }
}