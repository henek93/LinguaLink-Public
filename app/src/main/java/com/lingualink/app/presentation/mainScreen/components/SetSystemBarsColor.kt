package com.lingualink.app.presentation.mainScreen.components

import android.util.Log
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import com.google.accompanist.systemuicontroller.rememberSystemUiController

private const val TAG = "SetSystemBarsColor"

@Composable
fun SetSystemBarsColor(isDarkTheme: Boolean) {
    val systemUiController = rememberSystemUiController()
    val backgroundColor = MaterialTheme.colorScheme.background

    Log.d(TAG, "SetSystemBarsColor called, isDarkTheme: $isDarkTheme")
    SideEffect {
        systemUiController.setStatusBarColor(
            color = backgroundColor,
            darkIcons = !isDarkTheme
        )
        systemUiController.setNavigationBarColor(
            color = backgroundColor,
            darkIcons = !isDarkTheme
        )
    }
}