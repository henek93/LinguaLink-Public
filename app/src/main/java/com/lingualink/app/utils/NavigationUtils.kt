package com.lingualink.app.utils

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

private const val TAG = "ScreenComposable"

fun NavGraphBuilder.screenComposable(
    route: String,
    arguments: List<NamedNavArgument> = emptyList(),
    navController: NavController, // Обязательный параметр
    content: @Composable (NavBackStackEntry) -> Unit
) {
    composable(
        route = route,
        arguments = arguments,
//        enterTransition = {
//            val previousRoute = navController.previousBackStackEntry?.destination?.route
//            val isRightTransition = determineDirection(previousRoute, route)
//            Log.d(TAG, "Enter transition for $route from $previousRoute, isRightTransition: $isRightTransition")
//            when (isRightTransition) {
//                true -> slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(450))
//                false -> slideInHorizontally(initialOffsetX = { -it }, animationSpec = tween(450))
//                null -> slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(450)) // Дефолт вправо
//            }
//        },
//        exitTransition = {
//            val nextRoute = navController.currentBackStackEntry?.destination?.route
//            val isRightTransition = determineDirection(route, nextRoute)
//            Log.d(TAG, "Exit transition for $route to $nextRoute, isRightTransition: $isRightTransition")
//            when (isRightTransition) {
//                true -> slideOutHorizontally(targetOffsetX = { -it }, animationSpec = tween(450))
//                false -> slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(450))
//                null -> slideOutHorizontally(targetOffsetX = { -it }, animationSpec = tween(450)) // Дефолт влево
//            }
//        },
//        popEnterTransition = {
//            val previousRoute = navController.previousBackStackEntry?.destination?.route
//            val isRightTransition = determineDirection(previousRoute, route)
//            Log.d(TAG, "Pop enter transition for $route from $previousRoute, isRightTransition: $isRightTransition")
//            when (isRightTransition) {
//                true -> slideInHorizontally(initialOffsetX = { -it }, animationSpec = tween(450))
//                false -> slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(450))
//                null -> slideInHorizontally(initialOffsetX = { -it }, animationSpec = tween(450)) // Дефолт влево
//            }
//        },
//        popExitTransition = {
//            val nextRoute = navController.currentBackStackEntry?.destination?.route
//            val isRightTransition = determineDirection(route, nextRoute)
//            Log.d(TAG, "Pop exit transition for $route to $nextRoute, isRightTransition: $isRightTransition")
//            when (isRightTransition) {
//                true -> slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(450))
//                false -> slideOutHorizontally(targetOffsetX = { -it }, animationSpec = tween(450))
//                null -> slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(450)) // Дефолт вправо
//            }
//        }
    ) { backStackEntry ->
        Log.d(TAG, "Rendering content for route: $route")
        content(backStackEntry)
    }
}

private fun determineDirection(fromRoute: String?, toRoute: String?): Boolean? {
    val order = listOf(
        "book_graph", "books_screen",
        "chats_graph", "chats_screen",
        "dictionary_graph", "dictionary_screen"
    )
    val fromIndex = fromRoute?.let { order.indexOf(it) } ?: -1
    val toIndex = toRoute?.let { order.indexOf(it) } ?: -1
    Log.d(TAG, "Determining direction: from $fromRoute (index $fromIndex) to $toRoute (index $toIndex)")
    return when {
        fromIndex == -1 || toIndex == -1 -> null // Неизвестный маршрут
        fromIndex < toIndex -> true // Вправо
        fromIndex > toIndex -> false // Влево
        else -> null // Одинаковый маршрут
    }
}