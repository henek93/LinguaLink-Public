package com.lingualink.app.presentation.mainScreen

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import com.lingualink.app.presentation.mainScreen.components.MainScreenContent
import com.lingualink.app.presentation.mainScreen.components.SetSystemBarsColor
import com.lingualink.app.presentation.mainScreen.components.WormLoadingScreen
import com.lingualink.app.theme.LinguaLinkTheme
import com.lingualink.app.utils.LocaleAndThemeContextWrapper
import com.lingualink.app.utils.getThemePreference
import com.lingualink.app.utils.saveThemePreference
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

private const val TAG = "MainActivity"

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun attachBaseContext(base: Context) {
        val updatedContext = runBlocking {
            LocaleAndThemeContextWrapper.wrap(base)
        }
        super.attachBaseContext(updatedContext)
    }

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate called, savedInstanceState: $savedInstanceState")
        enableEdgeToEdge()
        PDFBoxResourceLoader.init(applicationContext)
        if (checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE), 1)
        }

        setContent {
            val mainViewModel: MainViewModel = hiltViewModel()
            val isSystemInDarkTheme = isSystemInDarkTheme()
            val isDarkTheme = rememberSaveable { mutableStateOf(isSystemInDarkTheme) }
            var isLoading by rememberSaveable { mutableStateOf(true) }
            val scope = CoroutineScope(Dispatchers.IO)

            LaunchedEffect(Unit) {
                Log.d(TAG, "LaunchedEffect for theme check")
                applicationContext.getThemePreference(isSystemInDarkTheme)
                    .collectLatest { savedTheme ->
                        isDarkTheme.value = savedTheme
                        Log.d(TAG, "Theme preference collected: $savedTheme")
                    }
            }

            val authState by mainViewModel.mainAuthState.collectAsState()
            LaunchedEffect(authState) {
                Log.d(TAG, "Auth state changed: $authState")
                isLoading = authState is MainAuthState.Loading
            }

            LinguaLinkTheme(darkTheme = isDarkTheme.value) {
                if (isLoading) {
                    Log.d(TAG, "Showing WormLoadingScreen")
                    WormLoadingScreen()
                } else {
                    Log.d(TAG, "Showing MainScreenContent")
                    SetSystemBarsColor(isDarkTheme = isDarkTheme.value)
                    MainScreenContent(
                        isDarkTheme = isDarkTheme,
                        onThemeToggle = { newTheme ->
                            Log.d(TAG, "Toggling theme to $newTheme")
                            isDarkTheme.value = newTheme
                            scope.launch {
                                applicationContext.saveThemePreference(newTheme)
                            }

                        },
                        mainViewModel = mainViewModel
                    )
                }
            }
        }
    }
}