package com.lingualink.app.presentation.mainScreen.components

import android.util.Log
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lingualink.app.R
import com.lingualink.app.navigation.Graph
import com.lingualink.app.navigation.Screen

private const val TAG = "BottomBar"

@Composable
fun BottomBar(
    currentRoute: String?, onClick: (String, Boolean) -> Unit
) {
    Log.d(TAG, "Rendering BottomBar with currentRoute: $currentRoute")
    var selectedItem by remember { mutableIntStateOf(1) }
    val items = listOf(
        BottomBarItem(
            title = stringResource(R.string.books_label),
            selectedIcon = R.drawable.ic_book,
            unselectedIcon = R.drawable.ic_book,
            route = Graph.BookGraph.route,
            screenRoute = Screen.BooksScreen.route
        ), BottomBarItem(
            title = stringResource(R.string.chats_label),
            selectedIcon = R.drawable.ic_chat,
            unselectedIcon = R.drawable.ic_chat,
            route = Graph.ChatsGraph.route,
            screenRoute = Screen.ChatsScreen.route
        ), BottomBarItem(
            title = stringResource(R.string.dictionary_label),
            selectedIcon = R.drawable.ic_dictionary,
            unselectedIcon = R.drawable.ic_dictionary,
            route = Graph.DictionaryGraph.route,
            screenRoute = Screen.DictionaryScreen.route
        )
    )

    selectedItem = when (currentRoute) {
        Graph.BookGraph.route, Screen.BooksScreen.route -> 0
        Graph.ChatsGraph.route, Screen.ChatsScreen.route -> 1
        Graph.DictionaryGraph.route, Screen.DictionaryScreen.route -> 2
        else -> {
            Log.w(TAG, "Unknown currentRoute: $currentRoute, defaulting to Chats (index 1)")
            1
        }
    }
    Log.d(TAG, "Selected item index: $selectedItem, Route: ${items[selectedItem].route}")

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                clip = true,
                spotColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                ambientColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
            )
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .background(color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)),
        contentAlignment = Alignment.BottomCenter
    ) {
        NavigationBar(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)),
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
        ) {
            items.forEachIndexed { index, item ->
                Log.d(TAG, "Rendering item: ${item.title}, isSelected: ${selectedItem == index}")
                NavigationBarItem(
                    icon = {
                    Icon(
                        painter = painterResource(if (selectedItem == index) item.selectedIcon else item.unselectedIcon),
                        contentDescription = item.title,
                        modifier = Modifier.size(32.dp),
                        tint = if (selectedItem == index) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(
                            alpha = 0.6f
                        )
                    )
                }, label = {
                    AnimatedContent(
                        targetState = selectedItem == index,
                        transitionSpec = { fadeIn(tween(500)) togetherWith fadeOut(tween(500)) },
                        label = "LabelAnimation"
                    ) { isSelected ->
                        if (isSelected) Text(
                            item.title,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }, selected = selectedItem == index, onClick = {
                    if (selectedItem != index) {
                        val isRightTransition = index > selectedItem
                        Log.d(
                            TAG,
                            "Item clicked: ${item.title}, index: $index, isRightTransition: $isRightTransition"
                        )
                        selectedItem = index
                        onClick(item.route, isRightTransition)
                    } else {
                        Log.d(TAG, "Item ${item.title} already selected, ignoring click")
                    }
                }, alwaysShowLabel = false
                )
            }
        }
    }
}

data class BottomBarItem(
    val title: String,
    val selectedIcon: Int,
    val unselectedIcon: Int,
    val route: String,
    val screenRoute: String
)