package com.lingualink.app.presentation.chatScreen

import android.os.Build
import android.util.Log
import android.view.ActionMode
import android.view.Menu
import android.view.MenuItem
import android.widget.EditText
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.res.ResourcesCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.lingualink.app.R
import com.lingualink.app.domain.entity.Message
import com.lingualink.app.presentation.mainScreen.components.WormLoadingScreen
import com.lingualink.app.presentation.translate.TranslationDialog
import com.lingualink.app.utils.RewardedAdManager
import com.lingualink.app.utils.formatMessageContent
import kotlinx.coroutines.launch

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ChatBotScreen(
    chatId: String,
    chatName: String,
    navigateBack: () -> Unit,
    paddingValues: PaddingValues,
) {
    val context = LocalContext.current

    val viewModel = hiltViewModel<ChatBotViewModel, ChatBotViewModel.Factory> { factory ->
        factory.create(chatId)
    }

    val screenState by viewModel.screenState.collectAsState()
    val messageText by viewModel.messageText.collectAsState()
    val displayedAiMessage by viewModel.displayedAiMessage.collectAsState()
    val isSending by viewModel.isSending.collectAsState()
    val toastEvent by viewModel.toastEvent.collectAsState()
    val isNetworkAvailable by viewModel.isNetworkAvailable.collectAsState()
    val showLimitDialog by viewModel.showLimitDialog.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val rewardedAdManager = remember { RewardedAdManager(context, adUnitId = "R-M-16080346-3") }

    LaunchedEffect(Unit) {
        rewardedAdManager.loadAd()
    }

    LaunchedEffect(toastEvent) {
        toastEvent?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.onToastShown()
        }
    }

    LaunchedEffect(isNetworkAvailable) {
        if (!isNetworkAvailable) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar(
                    message = context.getString(R.string.no_internet_connection),
                    duration = SnackbarDuration.Indefinite
                )
            }
        } else {
            snackbarHostState.currentSnackbarData?.dismiss()
        }
    }

    if (showLimitDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissLimitDialog() },
            title = {
                Text(
                    stringResource(R.string.request_limit_reached),
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Text(
                    stringResource(R.string.request_limit_message),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        rewardedAdManager.loadAndShow {
                            coroutineScope.launch {
                                viewModel.unlockRequestsWithAd()
                                viewModel.sendMessage()
                            }
                        }
                        viewModel.dismissLimitDialog()
                    }
                ) {
                    Text(
                        stringResource(R.string.watch_ad),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissLimitDialog() }) {
                    Text(
                        stringResource(R.string.cancel),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            textContentColor = MaterialTheme.colorScheme.onSurface
        )
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
            .padding(paddingValues),
        topBar = {
            Column {
                ChatTopAppBar(
                    chatName = chatName,
                    onBackClick = navigateBack
                )
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Transparent)
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                ) { data ->
                    Snackbar(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.9f),
                        contentColor = MaterialTheme.colorScheme.onError,
                        actionContentColor = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = stringResource(R.string.info_image),
                            )
                            Text(
                                modifier = Modifier.padding(start = 4.dp),
                                text = data.visuals.message,
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            InputArea(
                messageText = messageText,
                viewModel = viewModel,
                isSending = isSending,
                isTyping = screenState is ChatScreenState.Typing,
                isNetworkAvailable = isNetworkAvailable,
                onSendMessage = { viewModel.sendMessage() }
            )
        }
    ) { innerPadding ->
        when (screenState) {
            is ChatScreenState.Initial -> WormLoadingScreen()
            is ChatScreenState.Loaded -> {
                val messages = (screenState as ChatScreenState.Loaded).messages
                ChatContent(
                    messages = messages,
                    displayedAiMessage = displayedAiMessage,
                    innerPadding = innerPadding,
                    isTyping = false,
                    viewModel = viewModel
                )
            }

            is ChatScreenState.Typing -> {
                val messages = (screenState as ChatScreenState.Typing).messages
                ChatContent(
                    messages = messages,
                    displayedAiMessage = displayedAiMessage,
                    innerPadding = innerPadding,
                    isTyping = true,
                    viewModel = viewModel
                )
            }

            is ChatScreenState.Error -> TODO()
        }
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun ChatContent(
    messages: List<Message>,
    displayedAiMessage: String,
    innerPadding: PaddingValues,
    isTyping: Boolean,
    viewModel: ChatBotViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
    ) {
        MessageList(
            messages = messages,
            displayedAiMessage = displayedAiMessage,
            isTyping = isTyping,
            viewModel = viewModel
        )
        Spacer(modifier = Modifier.height(4.dp))
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun ColumnScope.MessageList(
    messages: List<Message>,
    displayedAiMessage: String,
    isTyping: Boolean,
    viewModel: ChatBotViewModel,

    ) {
    val context = LocalContext.current
    LazyColumn(
        modifier = Modifier
            .weight(1f)
            .fillMaxWidth()
            .padding(horizontal = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        reverseLayout = true
    ) {
        if (isTyping) {
            item {
                ChatMessage(
                    message = Message(
                        sender = "AI",
                        content = displayedAiMessage,
                        timestamp = "",
                        isRead = true
                    ),
                    isStreaming = true,
                    showTypingIndicator = displayedAiMessage.isEmpty()
                )
            }
        }
        items(messages.reversed()) { message ->
            Column {
                ChatMessage(message = message, isStreaming = false)
                val isLast = messages.indexOfLast { it == message } == messages.size - 1
                if (message.sender == "AI" && isLast && viewModel.isRetryableMessage(message.content)) {
                    IconButton(
                        onClick = { viewModel.retry() },
                        modifier = Modifier
                            .align(Alignment.Start)
                            .padding(start = 8.dp, bottom = 8.dp)
                            .size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.retry),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}



@RequiresApi(Build.VERSION_CODES.O)
@Composable
private fun InputArea(
    messageText: String,
    viewModel: ChatBotViewModel,
    isSending: Boolean,
    isTyping: Boolean,
    isNetworkAvailable: Boolean,
    onSendMessage: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 10.dp, top = 8.dp, end = 10.dp, bottom = 8.dp)
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f),
                shape = RoundedCornerShape(24.dp)
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        var localMessageText by rememberSaveable { mutableStateOf(messageText) }

        BasicTextField(
            value = localMessageText,
            onValueChange = {
                localMessageText = it
                viewModel.updateMessageText(it)
            },
            modifier = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .clip(shape = RoundedCornerShape(24.dp))
                .padding(vertical = 12.dp, horizontal = 8.dp),
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurface
            ),
            decorationBox = { innerTextField ->
                if (localMessageText.isEmpty()) {
                    Text(
                        text = stringResource(R.string.message_hint),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                innerTextField()
            },
            singleLine = false,
            cursorBrush = SolidColor(MaterialTheme.colorScheme.onSurface),
            enabled = !isTyping
        )

        if (isTyping) {
            IconButton(
                onClick = { viewModel.stopTyping() },
                modifier = Modifier
                    .size(50.dp)
                    .padding(vertical = 8.dp)
                    .align(Alignment.Bottom)
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .border(
                            width = 2.dp,
                            color = MaterialTheme.colorScheme.primary,
                            shape = CircleShape
                        )
                ) {
                    Icon(
                        modifier = Modifier.padding(1.dp),
                        imageVector = Icons.Default.Stop,
                        contentDescription = stringResource(R.string.stop_typing),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        } else {
            IconButton(
                onClick = {
                    if (!isSending && isNetworkAvailable && messageText.isNotEmpty()) {
                        onSendMessage()
                        localMessageText = ""
                        viewModel.updateMessageText("")
                    }
                },
                enabled = !isSending && isNetworkAvailable && messageText.isNotEmpty(),
                modifier = Modifier
                    .size(50.dp)
                    .alpha(if (isNetworkAvailable && messageText.isNotEmpty()) 1f else 0.5f)
                    .padding(vertical = 8.dp)
                    .align(Alignment.Bottom)
            ) {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                            shape = CircleShape
                        )
                        .padding(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowUpward,
                        contentDescription = stringResource(R.string.send_message),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.R)
@Composable
fun ChatMessage(
    message: Message,
    isStreaming: Boolean = false,
    showTypingIndicator: Boolean = false
) {
    Log.d(
        "ChatMessage",
        "Rendering message: ${message.sender} - ${message.content}, isStreaming: $isStreaming, showTypingIndicator: $showTypingIndicator"
    )

    val context = LocalContext.current
    val colorSurface = MaterialTheme.colorScheme.onSurface.hashCode()
    val highlightColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f).hashCode()
    val typography = MaterialTheme.typography

    var showTranslationDialog by remember { mutableStateOf(false) }
    var selectedTextForTranslation by remember { mutableStateOf("") }

    if (showTranslationDialog) {
        TranslationDialog(
            selectedText = selectedTextForTranslation,
            onDismiss = { showTranslationDialog = false },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                if (message.sender == "You")
                    PaddingValues(start = 38.dp, top = 8.dp, end = 8.dp, bottom = 8.dp)
                else
                    PaddingValues(start = 8.dp, top = 8.dp, end = 38.dp, bottom = 8.dp)
            )
    ) {
        Box(
            modifier = if (message.sender == "You") {
                Modifier
                    .align(Alignment.End)
                    .background(
                        color = MaterialTheme.colorScheme.primary.copy(0.73f),
                        shape = RoundedCornerShape(
                            topStart = 8.dp,
                            topEnd = 8.dp,
                            bottomEnd = 0.dp,
                            bottomStart = 8.dp
                        )
                    )
                    .padding(8.dp)
            } else {
                Modifier
                    .align(Alignment.Start)
                    .background(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(
                            topStart = 8.dp,
                            topEnd = 8.dp,
                            bottomEnd = 8.dp,
                            bottomStart = 0.dp
                        )
                    )
                    .padding(8.dp)
            }
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (showTypingIndicator) {
                    Log.d("ChatMessage", "Showing typing indicator for AI")
                    WaveLoadingIndicator()
                } else {
                    Log.d("ChatMessage", "Showing message content: ${message.content}")
                    val parts = splitMessageByHorizontalLine(message.content)
                    Column {
                        parts.forEachIndexed { index, part ->
                            if (part.isNotEmpty()) {
                                AndroidView(
                                    factory = { ctx ->
                                        EditText(ctx).apply {
                                            setText(formatMessageContent(part))
                                            val typefaceRegular =
                                                ResourcesCompat.getFont(ctx, R.font.lato_regular)
                                            val typefaceBold =
                                                ResourcesCompat.getFont(ctx, R.font.lato_bold)
                                            val typefaceItalic =
                                                ResourcesCompat.getFont(ctx, R.font.lato_italic)
                                            textSize = typography.bodyMedium.fontSize.value + 1f
                                            typeface = typefaceRegular
                                            setTextColor(colorSurface)
                                            setBackgroundResource(android.R.color.transparent)
                                            setPadding(6, 6, 6, 0)
                                            setHighlightColor(highlightColor)
                                            setShowSoftInputOnFocus(false)
                                            isCursorVisible = false
                                            isSingleLine = false
                                            setLineSpacing(0f, 1.2f)

                                            customSelectionActionModeCallback =
                                                object : ActionMode.Callback {
                                                    override fun onCreateActionMode(
                                                        mode: ActionMode,
                                                        menu: Menu
                                                    ): Boolean {
                                                        menu.clear()
                                                        menu.add(
                                                            0,
                                                            1,
                                                            0,
                                                            context.getString(R.string.copy_action)
                                                        ).apply {
                                                            setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
                                                        }
                                                        menu.add(
                                                            0,
                                                            2,
                                                            0,
                                                            context.getString(R.string.translate_action)
                                                        ).apply {
                                                            setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
                                                        }
                                                        menu.add(
                                                            0,
                                                            3,
                                                            0,
                                                            context.getString(R.string.select_all_action)
                                                        ).apply {
                                                            setShowAsAction(MenuItem.SHOW_AS_ACTION_ALWAYS)
                                                        }
                                                        mode.title = null
                                                        Log.d(
                                                            "ChatMessage",
                                                            "Custom ActionMode created"
                                                        )
                                                        return true
                                                    }

                                                    override fun onPrepareActionMode(
                                                        mode: ActionMode,
                                                        menu: Menu
                                                    ): Boolean {
                                                        return true
                                                    }

                                                    override fun onActionItemClicked(
                                                        mode: ActionMode,
                                                        item: MenuItem
                                                    ): Boolean {
                                                        return when (item.itemId) {
                                                            1 -> {
                                                                val selectedText = text.toString()
                                                                    .substring(
                                                                        selectionStart,
                                                                        selectionEnd
                                                                    )
                                                                val clipboard =
                                                                    context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                                                                clipboard.setPrimaryClip(
                                                                    android.content.ClipData.newPlainText(
                                                                        "Copied Text",
                                                                        selectedText
                                                                    )
                                                                )
                                                                mode.finish()
                                                                Toast.makeText(
                                                                    context,
                                                                    context.getString(R.string.copied),
                                                                    Toast.LENGTH_SHORT
                                                                ).show()
                                                                Log.d(
                                                                    "ChatMessage",
                                                                    "Copy action: $selectedText"
                                                                )
                                                                true
                                                            }

                                                            2 -> {
                                                                val selectedText = text.toString()
                                                                    .substring(
                                                                        selectionStart,
                                                                        selectionEnd
                                                                    )
                                                                selectedTextForTranslation =
                                                                    selectedText
                                                                showTranslationDialog = true
                                                                mode.finish()
                                                                Log.d(
                                                                    "ChatMessage",
                                                                    "Translate action: $selectedText"
                                                                )
                                                                true
                                                            }

                                                            3 -> {
                                                                setSelection(0, text.length)
                                                                Log.d(
                                                                    "ChatMessage",
                                                                    "Select All action"
                                                                )
                                                                true
                                                            }

                                                            else -> false
                                                        }
                                                    }

                                                    override fun onDestroyActionMode(mode: ActionMode) {
                                                        Log.d("ChatMessage", "ActionMode destroyed")
                                                    }
                                                }
                                        }
                                    },
                                    update = { editText ->
                                        editText.setText(formatMessageContent(part))
                                        editText.isEnabled = !isStreaming
                                    }
                                )
                            }
                            if (index < parts.size - 1) {
                                HorizontalDivider(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 8.dp),
                                    thickness = 1.dp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                                )
                            }
                        }
                    }
                }
                if (isStreaming && !showTypingIndicator) {
                    Log.d("ChatMessage", "Showing blinking cursor")
                    BlinkingCursor()
                }
            }
        }
    }
}

private fun splitMessageByHorizontalLine(content: String): List<String> {
    val horizontalLineRegex = Regex("(?m)^-{3,}$|^\\*{3,}$|^_{3,}$")
    return content.split(horizontalLineRegex).map { it.trim() }.filter { it.isNotEmpty() }
}

@Composable
fun WaveLoadingIndicator() {
    val infiniteTransition = rememberInfiniteTransition()
    val delays = listOf(0, 200, 400)

    Row(
        modifier = Modifier.padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        repeat(3) { index ->
            val offset by infiniteTransition.animateFloat(
                initialValue = 1f,
                targetValue = 8f,
                animationSpec = infiniteRepeatable(
                    animation = tween(600, delayMillis = delays[index]),
                    repeatMode = RepeatMode.Reverse
                )
            )

            Box(
                modifier = Modifier
                    .size(8.dp)
                    .offset(y = offset.dp + 1.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primary,
                        shape = CircleShape
                    )
            )
        }
    }
}

@Composable
fun BlinkingCursor() {
    val infiniteTransition = rememberInfiniteTransition()
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(500),
            repeatMode = RepeatMode.Reverse
        )
    )
    Log.d("BlinkingCursor", "Rendering blinking cursor with alpha: $alpha")
    Box(
        modifier = Modifier
            .size(2.dp, 12.dp)
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = alpha))
            .padding(top = 2.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatTopAppBar(
    chatName: String,
    onBackClick: () -> Unit
) {
    Log.d("ChatTopAppBar", "Rendering top app bar")
    TopAppBar(
        title = {
            Text(
                text = chatName,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        navigationIcon = {
            IconButton(onClick = {
                Log.d("ChatTopAppBar", "Back button clicked")
                onBackClick()
            }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Default.ArrowBack,
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        colors = TopAppBarDefaults.mediumTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface
        )
    )
}