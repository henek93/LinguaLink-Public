package com.lingualink.app.presentation.chatsScreen.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lingualink.app.domain.entity.Chat
import com.lingualink.app.presentation.chatsScreen.ChatWithDismissState

@Composable
fun ChatList(
    chats: List<Chat>,
    searchQuery: String,
    chatToDelete: ChatWithDismissState?,
    onChatClick: (Chat) -> Unit,
    onDelete: (ChatWithDismissState) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val filteredChats = chats.filter { chat ->
            val matchesQuery = chat.title.contains(searchQuery, ignoreCase = true) ||
                    chat.lastMessage?.content?.contains(searchQuery, ignoreCase = true) ?: false
            matchesQuery
        }
        items(filteredChats, key = { it.id }) { chat ->
            ChatListItem(
                chat = chat,
                chatToDelete = chatToDelete,
                onClick = { onChatClick(chat) },
                onDelete = onDelete
            )
        }
    }
}