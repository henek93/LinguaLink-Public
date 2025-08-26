package com.lingualink.app.presentation.mainScreen.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lingualink.app.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GmailTopAppBar(
    onMenuClick: () -> Unit,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit
) {
    SearchBar(
        inputField = {
            SearchBarDefaults.InputField(
                query = searchQuery,
                onQueryChange = onSearchQueryChange,
                onSearch = { /* Не требуется */ },
                expanded = false,
                onExpandedChange = { /* Не требуется */ },
                placeholder = {
                    Text(
                        stringResource(R.string.search_in_chat_placeholder),
                        style = TextStyle(fontSize = 14.sp),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.padding(start = 1.dp)
                    )
                },
                colors = SearchBarDefaults.inputFieldColors(
                    focusedPlaceholderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    focusedTextColor = MaterialTheme.colorScheme.onSurface,
                    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                    cursorColor = MaterialTheme.colorScheme.primary
                ),
                leadingIcon = {
                    IconButton(onClick = onMenuClick) {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = stringResource(R.string.menu_open_content_description),
                            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            )
        },
        expanded = false,
        onExpandedChange = { /* Не требуется */ },
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(120.dp))
            .padding(start = 14.dp, top = 4.dp, end = 14.dp, bottom = 14.dp)
            .background(MaterialTheme.colorScheme.background.copy(0.9f)),
        shape = RoundedCornerShape(120.dp),
        colors = SearchBarDefaults.colors(
            containerColor = MaterialTheme.colorScheme.onSurface.copy(0.05f)
        ),
        content = {}
    )
}