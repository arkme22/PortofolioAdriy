package com.finnerai.app.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.finnerai.app.data.model.ChatSession
import com.finnerai.app.ui.components.*
import com.finnerai.app.ui.theme.*
import com.finnerai.app.viewmodel.ChatViewModel
import kotlinx.coroutines.launch

@Composable
fun ChatScreen(
    viewModel: ChatViewModel = viewModel(),
    onNavigateToSettings: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToHistory: () -> Unit
) {
    val currentSession by viewModel.currentSession.collectAsStateWithLifecycle()
    val filteredSessions by viewModel.filteredSessions.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    val pendingFiles by viewModel.pendingFiles.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val suggestions by viewModel.suggestions.collectAsStateWithLifecycle()

    var inputValue by remember { mutableStateOf(TextFieldValue("")) }
    var isSidebarOpen by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    // Auto-scroll to bottom on new messages
    val messages = currentSession?.messages ?: emptyList()
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            coroutineScope.launch {
                listState.animateScrollToItem(messages.size - 1)
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.White)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            ChatHeader(
                sessionTitle = currentSession?.title,
                onMenuClick = { isSidebarOpen = true },
                onNewChat = { viewModel.startNewChat() }
            )

            HorizontalDivider(color = DividerColor, thickness = 0.5.dp)

            // Chat area
            Box(modifier = Modifier.weight(1f)) {
                if (currentSession == null || currentSession!!.messages.isEmpty()) {
                    WelcomeScreen(
                        suggestions = suggestions,
                        onSuggestionClick = { suggestion ->
                            inputValue = TextFieldValue(suggestion)
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 12.dp)
                    ) {
                        items(
                            items = messages,
                            key = { it.id }
                        ) { message ->
                            ChatBubble(
                                message = message,
                                onLike = { viewModel.toggleLike(message.id) },
                                onDislike = { viewModel.toggleDislike(message.id) },
                                onRegenerate = { viewModel.regenerateLastResponse() }
                            )

                            // Divider between messages
                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = DividerColor.copy(alpha = 0.5f),
                                thickness = 0.3.dp
                            )
                        }
                    }
                }
            }

            // Input area
            ChatInput(
                value = inputValue,
                onValueChange = { inputValue = it },
                onSend = {
                    if (inputValue.text.isNotBlank() || pendingFiles.isNotEmpty()) {
                        viewModel.sendMessage(inputValue.text)
                        inputValue = TextFieldValue("")
                    }
                },
                isLoading = isLoading,
                pendingFiles = pendingFiles,
                onFileAdd = { uri, mimeType, name ->
                    viewModel.addFile(context, uri, mimeType, name)
                },
                onFileRemove = { fileId -> viewModel.removeFile(fileId) }
            )
        }

        // Sidebar overlay
        Sidebar(
            isOpen = isSidebarOpen,
            sessions = filteredSessions,
            currentSessionId = currentSession?.id,
            searchQuery = searchQuery,
            onSearchChange = { viewModel.updateSearchQuery(it) },
            onSessionSelect = { session ->
                viewModel.selectSession(session)
                isSidebarOpen = false
            },
            onSessionDelete = { sessionId -> viewModel.deleteSession(sessionId) },
            onNewChat = {
                viewModel.startNewChat()
                isSidebarOpen = false
            },
            onSettings = {
                isSidebarOpen = false
                onNavigateToSettings()
            },
            onProfile = {
                isSidebarOpen = false
                onNavigateToProfile()
            },
            onHistory = {
                isSidebarOpen = false
                onNavigateToHistory()
            },
            onClose = { isSidebarOpen = false }
        )

        // Error snackbar
        errorMessage?.let { error ->
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 100.dp, start = 16.dp, end = 16.dp)
            ) {
                ErrorSnackbar(
                    message = error,
                    onDismiss = { viewModel.clearError() }
                )
            }
        }
    }
}

@Composable
private fun ChatHeader(
    sessionTitle: String?,
    onMenuClick: () -> Unit,
    onNewChat: () -> Unit
) {
    var showNewChatConfirm by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Menu button
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onMenuClick),
            contentAlignment = Alignment.Center
        ) {
            MenuIcon(color = TextPrimary, size = 22.dp)
        }

        // Title
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "FinnerAI",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            if (sessionTitle != null) {
                Text(
                    text = sessionTitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1
                )
            }
        }

        // New chat button
        Box(
            modifier = Modifier
                .size(40.dp)
                .shadow(2.dp, RoundedCornerShape(12.dp), ambientColor = Color(0x1A007BFF))
                .background(PrimaryBlue, RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))
                .clickable { showNewChatConfirm = true },
            contentAlignment = Alignment.Center
        ) {
            NewChatIcon(color = Color.White, size = 22.dp)
        }
    }

    if (showNewChatConfirm) {
        AlertDialog(
            onDismissRequest = { showNewChatConfirm = false },
            title = { Text("Mulai Chat Baru?", style = MaterialTheme.typography.titleMedium) },
            text = { Text("Chat saat ini akan tetap tersimpan di riwayat.", style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(onClick = {
                    showNewChatConfirm = false
                    onNewChat()
                }) {
                    Text("Ya, Mulai", color = PrimaryBlue, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewChatConfirm = false }) {
                    Text("Batal", color = TextSecondary)
                }
            },
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
private fun ErrorSnackbar(message: String, onDismiss: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(12.dp))
            .background(Color(0xFF1A1A1A), RoundedCornerShape(12.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(RoundedCornerShape(6.dp))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            CloseIcon(color = Color.White.copy(alpha = 0.7f), size = 14.dp)
        }
    }
}
