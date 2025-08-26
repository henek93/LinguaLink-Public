package com.lingualink.app.presentation.cardScreen.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lingualink.app.R

@Composable
fun CustomTimeline(
    tense: String,
    modifier: Modifier = Modifier
) {
    val (startProgress, endProgress) = getProgressRangeForTense(tense)
    val horColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
    val rowColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
    val verColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
    val prim = MaterialTheme.colorScheme.primary

    val eventText = stringResource(R.string.event_label)
    val nowText = stringResource(R.string.now_label)


    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(60.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        val lineHeight = 4.dp.toPx()
        val arrowSize = 12.dp.toPx()
        val markerHeight = 10.dp.toPx()
        val markerThickness = 2.dp.toPx()
        val centerY = size.height / 2 - 10.dp.toPx()
        val nowPosition = size.width * 0.5f

        drawLine(
            color = horColor,
            start = Offset(0f, centerY),
            end = Offset(size.width, centerY),
            strokeWidth = lineHeight
        )

        val arrowBaseX = size.width + 5.dp.toPx()
        val arrowBaseY = centerY
        val path = Path().apply {
            moveTo(arrowBaseX, arrowBaseY)
            lineTo(arrowBaseX - arrowSize, arrowBaseY - arrowSize / 2)
            lineTo(arrowBaseX - arrowSize, arrowBaseY + arrowSize / 2)
            close()
        }
        drawPath(
            path = path,
            color = rowColor,
            style = Fill
        )

        val startX = size.width * startProgress
        val endX = size.width * endProgress
        if (startProgress != endProgress) {
            drawLine(
                color = prim,
                start = Offset(startX, centerY),
                end = Offset(endX, centerY),
                strokeWidth = lineHeight
            )
        }

        drawLine(
            color = verColor,
            start = Offset(nowPosition, centerY - markerHeight),
            end = Offset(nowPosition, centerY + markerHeight),
            strokeWidth = markerThickness
        )

        val showEventMarker = when (tense.lowercase()) {
            "present simple", "present continuous", "present perfect" -> false
            else -> true
        }

        if (showEventMarker) {
            val eventPosition = when (tense.lowercase()) {
                "future simple", "past simple" -> size.width * if (tense.lowercase()
                        .contains("future")
                ) 0.85f else 0.25f

                "future continuous", "past continuous" -> size.width * if (tense.lowercase()
                        .contains("future")
                ) 0.85f else 0.25f

                "future perfect", "future perfect continuous" -> size.width * 0.85f
                "present perfect continuous" -> size.width * 0.30f
                else -> size.width * 0.25f
            }

            val minDistance = 40.dp.toPx()
            if (kotlin.math.abs(eventPosition - nowPosition) > minDistance) {
                drawLine(
                    color = verColor,
                    start = Offset(eventPosition, centerY - markerHeight),
                    end = Offset(eventPosition, centerY + markerHeight),
                    strokeWidth = markerThickness
                )
            }


            val eventTextPaint = androidx.compose.ui.graphics.Paint().asFrameworkPaint().apply {
                color = verColor.toArgb()
                textSize = 12.sp.toPx()
                textAlign = android.graphics.Paint.Align.CENTER
            }
            val eventLabelX = if (kotlin.math.abs(eventPosition - nowPosition) <= minDistance) {
                if (eventPosition < nowPosition) nowPosition - minDistance else nowPosition + minDistance
            } else {
                eventPosition
            }
            drawContext.canvas.nativeCanvas.drawText(
                eventText,
                eventLabelX,
                centerY + markerHeight + 16.dp.toPx(),
                eventTextPaint
            )
        }

        val nowTextPaint = androidx.compose.ui.graphics.Paint().asFrameworkPaint().apply {
            color = verColor.toArgb()
            textSize = 12.sp.toPx()
            textAlign = android.graphics.Paint.Align.CENTER
        }
        drawContext.canvas.nativeCanvas.drawText(
            nowText,
            nowPosition,
            centerY + markerHeight + 16.dp.toPx(),
            nowTextPaint
        )
    }
}

fun getProgressRangeForTense(tense: String): Pair<Float, Float> {
    return when (tense.lowercase()) {
        "future simple" -> Pair(0.85f, 0.85f)
        "future continuous" -> Pair(0.80f, 0.90f)
        "future perfect" -> Pair(0.7f, 0.91f)
        "future perfect continuous" -> Pair(0.78f, 0.96f)
        "present simple" -> Pair(0.0f, 0.98f)
        "present continuous" -> Pair(0.45f, 0.55f)
        "present perfect" -> Pair(0.0f, 0.5f)
        "present perfect continuous" -> Pair(0.25f, 0.5f)
        "past simple" -> Pair(0.25f, 0.25f)
        "past continuous" -> Pair(0.20f, 0.30f)
        "past perfect" -> Pair(0.0f, 0.32f)
        "past perfect continuous" -> Pair(0.21f, 0.4f)
        else -> Pair(0.5f, 0.5f)
    }
}