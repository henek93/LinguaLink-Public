package com.lingualink.app.presentation.mainScreen.components

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import com.lingualink.app.navigation.Graph
import com.lingualink.app.navigation.Screen
import com.lingualink.app.navigation.rememberNavigationState
import com.lingualink.app.presentation.adv.YandexFixedSizeBannerReload
import com.lingualink.app.presentation.mainScreen.MainAuthState
import com.lingualink.app.presentation.mainScreen.MainViewModel
import com.lingualink.app.presentation.mainScreen.MenuViewModel
import kotlinx.coroutines.launch

private const val TAG = "MainScreenContent"

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun MainScreenContent(
    isDarkTheme: MutableState<Boolean>,
    onThemeToggle: (Boolean) -> Unit,
    mainViewModel: MainViewModel
) {
    Log.d(TAG, "MainScreenContent composed")
    val navigationState = rememberNavigationState()
    val menuViewModel: MenuViewModel = hiltViewModel()
    val authState by mainViewModel.mainAuthState.collectAsState()

    val startDestination = when (authState) {
        is MainAuthState.Authenticated -> Graph.ChatsGraph.route
        is MainAuthState.Unauthenticated -> Graph.AuthGraph.route
        else -> Graph.AuthGraph.route
    }

    val navBackStackEntry by navigationState.navHostController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: startDestination
    Log.d(TAG, "Current route: $currentRoute, startDestination: $startDestination")

    val showBottomBar = currentRoute in listOf(
        Screen.BooksScreen.route,
        Screen.ChatsScreen.route,
        Screen.DictionaryScreen.route,
        Graph.BookGraph.route,
        Graph.ChatsGraph.route,
        Graph.DictionaryGraph.route
    )

    val showBannerAdv = currentRoute !in listOf(
        Screen.LoginScreen.route,
        Screen.HelloScreen.route,
        Screen.SignUpScreen.route,
        Screen.ResetPasswordScreen.route,
        Graph.AuthGraph.route,
    )

    val gesturesEnabled = currentRoute in listOf(
        Screen.BooksScreen.route,
        Screen.ChatsScreen.route,
        Screen.DictionaryScreen.route,
        Graph.BookGraph.route,
        Graph.ChatsGraph.route,
        Graph.DictionaryGraph.route
    )

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    LaunchedEffect(authState) {
        Log.d(TAG, "LaunchedEffect triggered with authState: $authState")
        when (authState) {
            is MainAuthState.Unauthenticated -> {
                if (!currentRoute.startsWith(Graph.AuthGraph.route)) {
                    Log.d(TAG, "Navigating to AuthGraph due to Unauthenticated state")
                    scope.launch {
                        drawerState.close()
                        Log.d(TAG, "Drawer closed for Unauthenticated state")
                    }
                    navigationState.navigateTo(Graph.AuthGraph.route) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }

            is MainAuthState.Authenticated -> {
                if (currentRoute.startsWith(Graph.AuthGraph.route)) {
                    Log.d(TAG, "Authenticated state, navigating to ChatsGraph")
                    menuViewModel.loadUserData()
                    mainViewModel.syncData()
                    navigationState.navigateTo(Graph.ChatsGraph.route) {
                        popUpTo(Graph.AuthGraph.route) { inclusive = true }
                        launchSingleTop = true
                    }
                } else {
                    menuViewModel.loadUserData()
                    mainViewModel.syncData()
                }
            }

            else -> Log.d(TAG, "AuthState is Loading or Error, waiting...")
        }
    }

    ModalNavigationDrawer(
        modifier = Modifier.background(androidx.compose.material3.MaterialTheme.colorScheme.background),
        drawerContent = {
            Log.d(TAG, "Rendering MenuSheet")
            ModalMenuSheet(
                viewModel = menuViewModel,
                isDarkTheme = isDarkTheme,
                onThemeToggle = onThemeToggle,
                onSignOut = { mainViewModel.signOut() },
                drawerState = drawerState,
                scope = scope
            )
        },
        drawerState = drawerState,
        gesturesEnabled = gesturesEnabled
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .windowInsetsPadding(WindowInsets.statusBars)
                .background(androidx.compose.material3.MaterialTheme.colorScheme.background),
            bottomBar = {
                if (showBottomBar) {
                    Log.d(TAG, "Showing BottomBar for route: $currentRoute")
                    Column {
                        BottomBar(
                            currentRoute = currentRoute,
                            onClick = { route, _ -> navigationState.navigateTo(route) })
                    }
                }
            },
            topBar = {
                if (showBannerAdv) {
                    YandexFixedSizeBannerReload(
                        adUnitId = "R-M-16080346-1", modifier = Modifier.fillMaxWidth()
                    )
                }
            }) { paddingValues ->
            Log.d(TAG, "Rendering AppNavGraphSection")
            AppNavGraphSection(
                navigationState = navigationState,
                startDestination = startDestination,
                contentPadding = paddingValues,
                drawerState = drawerState,
                scope = scope,
                isDarkTheme = isDarkTheme,
                mainViewModel = mainViewModel
            )
        }
    }
}