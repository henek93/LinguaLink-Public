package com.lingualink.app.presentation.learnWord.components

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.lingualink.app.R
import com.lingualink.app.presentation.learnWord.LearnWordViewModel

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LearnContent(
    viewModel: LearnWordViewModel,
    offsetX: Animatable<Float, *>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val words = viewModel.wordsToLearn.collectAsState().value
    val currentWordIndex = viewModel.currentWordIndex.collectAsState().value

    Column(
        modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally
    ) {
        LearnHeader(
            currentWordIndex = currentWordIndex, totalWords = words.size, onBack = onBack
        )

        if (words.isEmpty()) {
            Text(
                text = stringResource(R.string.no_words_to_learn),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = androidx.compose.material3.MaterialTheme.colorScheme.onBackground
            )
        } else {
            CardStack(
                words = words,
                currentWordIndex = currentWordIndex,
                viewModel = viewModel,
                offsetX = offsetX,
                modifier = Modifier.weight(1f),
                onBack = onBack
            )
            InputSection(viewModel = viewModel)
            SwipeIndicators(offsetX = offsetX)
        }
    }
}
