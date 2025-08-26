package com.lingualink.app.presentation.learnWord.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lingualink.app.R
import com.lingualink.app.domain.entity.Word
import com.lingualink.app.presentation.learnWord.LearnWordViewModel
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun SwipeableCard(
    word: Word, viewModel: LearnWordViewModel, onBack: () -> Unit, offsetX: Animatable<Float, *>
) {
    var isSwiping by remember { mutableStateOf(false) }
    val offsetY = remember { Animatable(0f) }
    val rotation = remember { Animatable(0f) }
    val flipRotation = remember { Animatable(0f) }
    var isFlipped by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val swipeThreshold = 150f

    Box(
        modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
    ) {
        val x = if (isFlipped) -offsetX.value else offsetX.value
        Card(
            modifier = Modifier
                .size(height = 300.dp, width = 320.dp)
                .offset {
                    IntOffset(x.roundToInt(), offsetY.value.roundToInt())
                }
                .graphicsLayer(
                    rotationZ = if (isFlipped) -rotation.value else rotation.value,
                    rotationY = flipRotation.value
                )
                .shadow(
                    elevation = 8.dp, shape = RoundedCornerShape(8.dp), ambientColor = when {
                        x < -50f -> MaterialTheme.colorScheme.error
                        x > 50f -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                    }
                )
                .border(
                    width = 2.dp, color = when {
                        x < -50f -> MaterialTheme.colorScheme.error
                        x > 50f -> MaterialTheme.colorScheme.primary
                        else -> Color.Transparent
                    }, shape = RoundedCornerShape(8.dp)
                )
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = {
                            if (!isSwiping) {
                                coroutineScope.launch {
                                    isFlipped = !isFlipped
                                    flipRotation.animateTo(
                                        targetValue = if (isFlipped) 180f else 0f,
                                        animationSpec = tween(durationMillis = 500)
                                    )
                                }
                            }
                        })
                }
                .pointerInput(Unit) {
                    detectDragGestures(onDragStart = { isSwiping = true }, onDragEnd = {
                        coroutineScope.launch {
                            if (offsetX.value > swipeThreshold) {
                                offsetX.animateTo(1000f, tween(300))
                                rotation.animateTo(15f, tween(300))
                                viewModel.onSwipeRight()
                                offsetX.snapTo(0f)
                                offsetY.snapTo(0f)
                                rotation.snapTo(0f)
                                viewModel.nextWord(onBack)
                                flipRotation.snapTo(0f)
                                isFlipped = false
                            } else if (offsetX.value < -swipeThreshold) {
                                offsetX.animateTo(-1000f, tween(300))
                                rotation.animateTo(-15f, tween(300))
                                viewModel.onSwipeLeft()
                                offsetX.snapTo(0f)
                                offsetY.snapTo(0f)
                                rotation.snapTo(0f)
                                viewModel.nextWord(onBack)
                                flipRotation.snapTo(0f)
                                isFlipped = false
                            } else {
                                offsetX.animateTo(0f, tween(300))
                                offsetY.animateTo(0f, tween(300))
                                rotation.animateTo(0f, tween(300))
                            }
                            isSwiping = false
                        }
                    }, onDragCancel = {
                        coroutineScope.launch {
                            offsetX.animateTo(0f, tween(300))
                            offsetY.animateTo(0f, tween(300))
                            rotation.animateTo(0f, tween(300))
                            isSwiping = false
                        }
                    }) { change, dragAmount ->
                        change.consume()
                        coroutineScope.launch {
                            offsetX.snapTo(offsetX.value + dragAmount.x)
                            offsetY.snapTo(offsetY.value + dragAmount.y)
                            val rotationValue = (offsetX.value / 50f).coerceIn(-15f, 15f)
                            rotation.snapTo(rotationValue)
                        }
                    }
                },
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        if (MaterialTheme.colorScheme.background.luminance() < 0.5f) MaterialTheme.colorScheme.surface.copy(
                            alpha = 0.1f
                        )
                        else MaterialTheme.colorScheme.surface
                    ), contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            rotationY = if (isFlipped) 180f else 0f
                        }) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                    ) {
                        Text(
                            text = if (isFlipped) word.targetLanguage?.uppercase() ?: ""
                            else word.sourceLanguage?.uppercase() ?: "",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = if (isFlipped) word.translation else word.original,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            word.transcription?.let {
                                Spacer(modifier = Modifier.padding(vertical = 4.dp))
                                Text(
                                    text = "[$it]",
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                    textAlign = TextAlign.Center
                                )
                            }
                            word.partOfSpeech?.let {
                                Spacer(modifier = Modifier.padding(vertical = 4.dp))
                                Text(
                                    text = it,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                    textAlign = TextAlign.Center
                                )
                            }
                            if (isFlipped && !word.examples.isNullOrEmpty()) {
                                Spacer(modifier = Modifier.padding(vertical = 8.dp))
                                Text(
                                    text = stringResource(R.string.examples_section_title),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                word.examples.take(2).forEachIndexed { index, example ->
                                    Text(
                                        text = "• $example",
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(vertical = 2.dp),
                                        textAlign = TextAlign.Center
                                    )
                                    word.exampleTranslations?.getOrNull(index)?.let { translation ->
                                        Text(
                                            text = "  $translation",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                            modifier = Modifier.padding(bottom = 2.dp),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (!isFlipped) {
                        IconButton(
                            onClick = {
                                if (!isFlipped) {
                                    viewModel.speakText(word.original, word.sourceLanguage)
                                } else {
                                    viewModel.speakText(word.translation, word.targetLanguage)
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = stringResource(R.string.play_sound_content_description),
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}