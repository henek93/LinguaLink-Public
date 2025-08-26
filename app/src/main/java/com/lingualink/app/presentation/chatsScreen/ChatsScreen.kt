package com.lingualink.app.presentation.chatsScreen

import android.util.Log
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.lingualink.app.R
import com.lingualink.app.presentation.chatsScreen.components.ChatList
import com.lingualink.app.presentation.chatsScreen.components.CreateChatDialog
import com.lingualink.app.presentation.chatsScreen.components.DeleteChatDialog
import com.lingualink.app.presentation.mainScreen.components.WormLoadingScreen

private const val TAG = "ChatsScreen"

@Composable
fun ChatsScreen(
    paddingValues: PaddingValues,
    navigateToChatBot: (chatId: String, chatName: String) -> Unit,
    navigateToHelloScreen: () -> Unit,
    topAppBar: @Composable (String, (String) -> Unit) -> Unit
) {
    val viewModel: ChatsViewModel = hiltViewModel()
    val screenState by viewModel.screenState.collectAsState()
    var showCreateDialog by remember { mutableStateOf(false) }
    var chatTitle by remember { mutableStateOf("") }
    var chatToDelete by remember { mutableStateOf<ChatWithDismissState?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    LaunchedEffect(screenState) {
        if (screenState is ChatsScreenState.IsLogOut) {
            Log.d(TAG, "User logged out, navigating to HelloScreen")
            navigateToHelloScreen()
        }
    }

    when (screenState) {
        is ChatsScreenState.Initial -> {
            WormLoadingScreen()
        }

        is ChatsScreenState.Loaded -> {
            val state = screenState as ChatsScreenState.Loaded
            Scaffold(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                topBar = {
                    topAppBar(searchQuery) { newQuery ->
                        searchQuery = newQuery
                    }
                }, floatingActionButton = {
                    FloatingActionButton(
                        onClick = { showCreateDialog = true },
                        shape = CircleShape,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = stringResource(R.string.add_chat_content_description)
                        )
                    }
                }) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = 50.dp)
                ) {
                    ChatList(
                        chats = state.chats,
                        searchQuery = searchQuery,
                        chatToDelete = chatToDelete,
                        onChatClick = { chat ->
                            navigateToChatBot(chat.id, chat.title)
                        },
                        onDelete = { chatWithState -> chatToDelete = chatWithState },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }

            }

            CreateChatDialog(
                visible = showCreateDialog,
                chatTitle = chatTitle,
                onTitleChange = { chatTitle = it },
                onConfirm = {
                    if (chatTitle.isNotBlank()) {
                        viewModel.createNewChat(chatTitle) { chatId ->
                            Log.d(TAG, "Navigating to new chat with ID: $chatId")
                            navigateToChatBot(chatId, chatTitle)
                        }
                        showCreateDialog = false
                        chatTitle = ""
                    }
                },
                onDismiss = {
                    showCreateDialog = false
                    chatTitle = ""
                })

            DeleteChatDialog(
                visible = chatToDelete != null,
                chatTitle = chatToDelete?.chat?.title ?: "",
                onConfirm = {
                    chatToDelete?.let { chatWithState ->
                        viewModel.deleteChat(chatWithState.chat.id)
                        chatToDelete = null
                    }
                },
                onDismiss = { chatToDelete = null })
        }

        is ChatsScreenState.IsLogOut -> {
            // Handled in LaunchedEffect
        }

        is ChatsScreenState.Error -> {
            val errorMessage = (screenState as ChatsScreenState.Error).message
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}