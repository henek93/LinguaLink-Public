package com.lingualink.app.presentation.mainScreen.components

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lingualink.app.utils.WormLoadingIndicator

private const val TAG = "WormLoadingScreen"

@Composable
fun WormLoadingScreen() {
    Log.d(TAG, "WormLoadingScreen composed")
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        WormLoadingIndicator(
            durationMillis = 950,
            modifier = Modifier
                .fillMaxWidth(0.7f)
                .height(8.dp)
                .padding(horizontal = 16.dp)
        )
    }
}