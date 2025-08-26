package com.lingualink.app.presentation.learnWord

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import com.lingualink.app.presentation.learnWord.components.LearnContent
import com.lingualink.app.utils.AdCounterManager
import com.lingualink.app.utils.InterstitialAdManager

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun LearnScreen(
    viewModel: LearnWordViewModel = hiltViewModel(), onBack: () -> Unit
) {
    val context = LocalContext.current
    val offsetX = remember { Animatable(0f) }

    val adCounterManager = remember { AdCounterManager(context) }
    val interstitialAdManager = remember {
        InterstitialAdManager(
            context, adUnitId = "R-M-16080346-2"
        )
    }

    LaunchedEffect(Unit) {
        interstitialAdManager.loadAd()
        adCounterManager.increment()
    }

    LearnContent(
        viewModel = viewModel,
        offsetX = offsetX,
        onBack = {
            val count = adCounterManager.get()
            if (count >= 2) {
                adCounterManager.reset()
                interstitialAdManager.loadAndShow {
                    onBack()
                }
            } else {
                onBack()
            }
        },
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.9f))
    )
}