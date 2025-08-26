package com.lingualink.app.presentation.mainScreen.components

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.DrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import com.lingualink.app.navigation.AppNavGraph
import com.lingualink.app.navigation.Graph
import com.lingualink.app.navigation.NavigationState
import com.lingualink.app.navigation.Screen
import com.lingualink.app.presentation.booksScreen.BooksScreen
import com.lingualink.app.presentation.cardScreen.FlashcardScreen
import com.lingualink.app.presentation.chatScreen.ChatBotScreen
import com.lingualink.app.presentation.chatsScreen.ChatsScreen
import com.lingualink.app.presentation.dictionaryScreen.DictionaryScreen
import com.lingualink.app.presentation.helloScreen.HelloScreenContent
import com.lingualink.app.presentation.learnWord.LearnScreen
import com.lingualink.app.presentation.mainScreen.MainViewModel
import com.lingualink.app.presentation.redingScreen.ReadingScreen
import com.lingualink.app.presentation.resetPassword.ResetPasswordScreen
import com.lingualink.app.presentation.signIn.LoginScreen
import com.lingualink.app.presentation.signUp.SignUpScreen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

private const val TAG = "AppNavGraphSection"

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun AppNavGraphSection(
    navigationState: NavigationState,
    startDestination: String,
    contentPadding: PaddingValues,
    drawerState: DrawerState,
    scope: CoroutineScope,
    isDarkTheme: MutableState<Boolean>,
    mainViewModel: MainViewModel
) {
    Log.d(TAG, "AppNavGraphSection composed with startDestination: $startDestination")
    AppNavGraph(
        navController = navigationState.navHostController,
        startDestination = startDestination,
        helloScreenContent = {
            Log.d(TAG, "Rendering HelloScreenContent")
            HelloScreenContent(
                onLoginClick = { navigationState.navigateTo(Screen.LoginScreen.route) },
                onCreateAccountClick = { navigationState.navigateTo(Screen.SignUpScreen.route) }
            )
        },
        loginScreenContent = {
            Log.d(TAG, "Rendering LoginScreen")
            LoginScreen(
                navigateToHome = { navigationState.navigateTo(Graph.ChatsGraph.route) },
                navigateToSignUp = { navigationState.navigateTo(Screen.SignUpScreen.route) },
                navigateToResetPassword = { navigationState.navigateTo(Screen.ResetPasswordScreen.route) }
            )
        },
        signUpScreenContent = {
            Log.d(TAG, "Rendering SignUpScreen")
            SignUpScreen(
                navigateToHomeScreen = { navigationState.navigateTo(Graph.ChatsGraph.route) },
                navigateToLoginScreen = { navigationState.navigateTo(Screen.LoginScreen.route) }
            )
        },
        chatsScreenContent = { navigateToChatBot, navigateToHelloScreen ->
            Log.d(TAG, "Rendering ChatsScreen")
            mainViewModel.checkAuthState()
            ChatsScreen(
                navigateToChatBot = navigateToChatBot,
                navigateToHelloScreen = navigateToHelloScreen,
                paddingValues = contentPadding,
                topAppBar = { searchQuery, onSearchQueryChange ->
                    GmailTopAppBar(
                        onMenuClick = {
                            scope.launch {
                                if (drawerState.isClosed) {
                                    drawerState.open()
                                    Log.d(TAG, "Drawer opened")
                                } else {
                                    drawerState.close()
                                    Log.d(TAG, "Drawer closed")
                                }
                            }
                        },
                        searchQuery = searchQuery,
                        onSearchQueryChange = onSearchQueryChange
                    )
                }
            )
        },
        booksScreenContent = { navigateToReading ->
            Log.d(TAG, "Rendering BooksScreen")
            BooksScreen(
                navigateToReading = navigateToReading,
                paddingValues = contentPadding
            )
        },
        dictionaryScreenContent = {
            Log.d(TAG, "Rendering DictionaryScreen")
            DictionaryScreen(
                paddingValues = contentPadding,
                isDarkTheme = isDarkTheme.value,
                onLearnClick = { navigationState.navigateTo(Screen.LearnScreen.route) },
                onTestClick = { navigationState.navigateTo(Screen.LearnScreen.route) },
                onItemClick = { navigationState.navigateToFlashcard(wordId = it) }
            )
        },
        chatBotScreenContent = { chatId, navigateBack, chatName ->
            Log.d(TAG, "Rendering ChatBotScreen for chatId: $chatId")
            mainViewModel.checkAuthState()
            ChatBotScreen(
                chatId = chatId,
                chatName = chatName,
                navigateBack = navigateBack,
                paddingValues = contentPadding
            )
        },
        readingScreenContent = { bookId, navigateBack ->
            Log.d(TAG, "Rendering ReadingScreen for bookId: $bookId")
            ReadingScreen(
                bookId = bookId,
                navigateBack = navigateBack,
                paddingValues = contentPadding
            )
        },
        navigateToChatBot = { chatId, chatName ->
            navigationState.navigateToChatBot(chatId, chatName)
        },
        navigateToReading = { bookId -> navigationState.navigateToReading(bookId) },
        navigateToHelloScreen = { navigationState.navigateTo(Screen.HelloScreen.route) },
        learnScreenContent = {
            Log.d(TAG, "Rendering LearnScreen")
            LearnScreen(
                onBack = { navigationState.navigateBack() }
            )
        },
        flashcardScreenContent = {
            Log.d(TAG, "Rendering FlashcardScreen for wordId: $it")
            FlashcardScreen(
                wordId = it,
                onBackRowClicked = { navigationState.navigateBack() }
            )
        },
        resetPasswordScreenContent = {
            Log.d(TAG, "Rendering ResetPasswordScreen")
            ResetPasswordScreen(
                navigateToLoginScreen = { navigationState.navigateTo(Screen.LoginScreen.route) },
                navigateBack = { navigationState.navigateBack() }
            )
        }
    )
}