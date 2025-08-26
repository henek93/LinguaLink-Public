package com.lingualink.app.presentation.mainScreen.components

import android.app.Activity
import android.util.Log
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lingualink.app.R
import com.lingualink.app.domain.entity.AppLanguage
import com.lingualink.app.presentation.mainScreen.MenuViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

private const val TAG = "MenuSheet"

@Composable
fun ModalMenuSheet(
    viewModel: MenuViewModel,
    onThemeToggle: (Boolean) -> Unit,
    isDarkTheme: MutableState<Boolean>,
    onSignOut: () -> Unit,
    drawerState: DrawerState,
    scope: CoroutineScope
) {
    val userData by viewModel.userData
    val isLoading by viewModel.isLoading.collectAsState()
    val signOutEvent by viewModel.signOutEvent.collectAsState()
    val deleteAccountEvent by viewModel.deleteAccountEvent.collectAsState()
    val showDeleteDialog by viewModel.showDeleteDialog.collectAsState()
    val showLanguageDialog by viewModel.showLanguageDialog.collectAsState()
    val selectedLanguage by viewModel.selectedLanguage.collectAsState()
    val context = LocalContext.current
    Log.d(TAG, "Current userData in MenuSheet: $userData, isLoading: $isLoading")

    val shouldRecreate by viewModel.shouldRecreateActivity.collectAsState()

    LaunchedEffect(shouldRecreate) {
        if (shouldRecreate) {
            (context as? Activity)?.recreate()
            viewModel.resetRecreateFlag()
        }
    }

    LaunchedEffect(signOutEvent) {
        if (signOutEvent) {
            scope.launch {
                drawerState.close()
                Log.d(TAG, "Drawer closed for sign out")
            }
            onSignOut()
            viewModel.resetSignOutEvent()
        }
    }

    LaunchedEffect(deleteAccountEvent) {
        if (deleteAccountEvent) {
            scope.launch {
                drawerState.close()
                Log.d(TAG, "Drawer closed for account deletion")
            }
            onSignOut() // Вызываем onSignOut, так как удаление аккаунта также завершает сессию
            viewModel.resetDeleteAccountEvent()
        }
    }

    ModalDrawerSheet(modifier = Modifier.padding(end = 100.dp)) {
        Column(
            modifier = Modifier
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
                .fillMaxHeight()
        ) {
            if (isLoading) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Loading user data...",
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primary)
                        .padding(start = 16.dp, end = 16.dp, top = 36.dp, bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            modifier = Modifier
                                .size(62.dp)
                                .border(
                                    width = 2.dp,
                                    shape = RoundedCornerShape(46.dp),
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                                ),
                            imageVector = Icons.Default.Person,
                            contentDescription = stringResource(R.string.avatar_content_description),
                            tint = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                        )
                        IconButton(onClick = {
                            isDarkTheme.value = !isDarkTheme.value
                            onThemeToggle(isDarkTheme.value)
                        }) {
                            val rotation by animateFloatAsState(
                                targetValue = if (isDarkTheme.value) 0f else 360f,
                                animationSpec = tween(
                                    durationMillis = 1300, easing = FastOutSlowInEasing
                                ),
                                label = "RotationAnimation"
                            )
                            AnimatedContent(
                                targetState = isDarkTheme.value, transitionSpec = {
                                    (scaleIn(
                                        tween(1300, easing = FastOutSlowInEasing),
                                        initialScale = 0.5f
                                    ) + fadeIn(tween(1300))) togetherWith (scaleOut(
                                        tween(1300, easing = FastOutSlowInEasing),
                                        targetScale = 0.5f
                                    ) + fadeOut(tween(1300)))
                                }, label = "ThemeToggleAnimation"
                            ) { isDark ->
                                Icon(
                                    imageVector = if (isDark) Icons.Default.WbSunny else Icons.Default.DarkMode,
                                    contentDescription = stringResource(
                                        if (isDark) R.string.switch_to_light_theme else R.string.switch_to_dark_theme
                                    ),
                                    tint = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                                    modifier = Modifier
                                        .size(28.dp)
                                        .rotate(rotation)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = userData?.name ?: "Guest",
                        fontSize = 20.sp,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = userData?.email ?: "No email",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.5f)
                    )
                }
            }
            NavigationDrawerItem(label = {
                Text(
                    stringResource(R.string.language_label),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.W400
                )
            }, selected = false, icon = {
                Icon(
                    modifier = Modifier
                        .size(28.dp)
                        .border(
                            width = 1.dp,
                            shape = RoundedCornerShape(46.dp),
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        ),
                    imageVector = Icons.Default.Language,
                    contentDescription = stringResource(R.string.avatar_content_description),
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }, onClick = { viewModel.showLanguageSelectionDialog() })
            NavigationDrawerItem(label = {
                Text(
                    stringResource(R.string.delete_account_label),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.W400,
                    color = MaterialTheme.colorScheme.error
                )
            }, selected = false, icon = {
                Icon(
                    modifier = Modifier.size(28.dp),
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.delete_account_label),
                    tint = MaterialTheme.colorScheme.error
                )
            }, onClick = { viewModel.showDeleteAccountDialog() })
            Spacer(modifier = Modifier.weight(1f))
            NavigationDrawerItem(label = {
                Text(
                    stringResource(R.string.sign_out_label),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.W400,
                    color = MaterialTheme.colorScheme.error
                )
            }, selected = false, icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Default.ExitToApp,
                    contentDescription = stringResource(R.string.sign_out_content_description),
                    tint = MaterialTheme.colorScheme.error
                )
            }, onClick = { viewModel.signOut() })

            if (showDeleteDialog) {
                AlertDialog(
                    onDismissRequest = { viewModel.dismissDeleteAccountDialog() },
                    title = { Text(text = stringResource(R.string.delete_account_confirm_title)) },
                    text = { Text(text = stringResource(R.string.delete_account_confirm_message)) },
                    confirmButton = {
                        TextButton(
                            onClick = { viewModel.deleteAccount() },
                        ) {
                            Text(
                                text = stringResource(R.string.delete),
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { viewModel.dismissDeleteAccountDialog() }) {
                            Text(text = stringResource(R.string.cancel))
                        }
                    })
            }
            if (showLanguageDialog) {
                AlertDialog(
                    onDismissRequest = { viewModel.dismissLanguageDialog() },
                    title = { Text(stringResource(R.string.choose_language_title)) },
                    text = {
                        Column(Modifier.verticalScroll(rememberScrollState())) {
                            AppLanguage.entries.forEach { lang ->
                                val isSelected = lang == selectedLanguage
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewModel.selectLanguage(lang) }
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically) {
                                    RadioButton(selected = isSelected, onClick = null)
                                    Spacer(Modifier.width(12.dp))
                                    Text(text = "${lang.emoji} ${lang.displayName}")
                                }
                            }
                        }
                    },
                    confirmButton = {},
                    dismissButton = {
                        TextButton(onClick = { viewModel.dismissLanguageDialog() }) {
                            Text(stringResource(R.string.cancel))
                        }
                    })
            }
        }
    }
}