package com.finnerai.app.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finnerai.app.data.model.ChatSession
import com.finnerai.app.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun Sidebar(
    isOpen: Boolean,
    sessions: List<ChatSession>,
    currentSessionId: String?,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onSessionSelect: (ChatSession) -> Unit,
    onSessionDelete: (String) -> Unit,
    onNewChat: () -> Unit,
    onSettings: () -> Unit,
    onProfile: () -> Unit,
    onHistory: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = isOpen,
        enter = slideInHorizontally(initialOffsetX = { -it }) + fadeIn(),
        exit = slideOutHorizontally(targetOffsetX = { -it }) + fadeOut()
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Scrim
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x66000000))
                    .clickable(onClick = onClose)
            )

            // Sidebar panel
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(300.dp)
                    .shadow(16.dp)
                    .background(SidebarBackground)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    SidebarHeader(onClose = onClose)
                    NewChatButton(onClick = onNewChat)
                    SearchBar(
                        query = searchQuery,
                        onQueryChange = onSearchChange
                    )
                    HorizontalDivider(color = DividerColor, thickness = 0.5.dp)

                    // Chat history
                    if (sessions.isEmpty()) {
                        EmptyHistoryState()
                    } else {
                        ChatHistoryList(
                            sessions = sessions,
                            currentSessionId = currentSessionId,
                            onSelect = onSessionSelect,
                            onDelete = onSessionDelete,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    HorizontalDivider(color = DividerColor, thickness = 0.5.dp)
                    SidebarFooter(
                        onSettings = onSettings,
                        onProfile = onProfile,
                        onHistory = onHistory
                    )
                }
            }
        }
    }
}

@Composable
private fun SidebarHeader(onClose: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(PrimaryBlue, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("F", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                "FinnerAI",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onClose),
            contentAlignment = Alignment.Center
        ) {
            CloseIcon(color = TextSecondary, size = 18.dp)
        }
    }
}

@Composable
private fun NewChatButton(onClick: () -> Unit) {
    var showConfirm by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Button(
            onClick = { showConfirm = true },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
            contentPadding = PaddingValues(vertical = 12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("+", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                Text(
                    "Chat Baru",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title = { Text("Mulai Chat Baru?", style = MaterialTheme.typography.titleMedium) },
            text = { Text("Chat saat ini akan tetap tersimpan di riwayat.", style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(onClick = {
                    showConfirm = false
                    onClick()
                }) {
                    Text("Ya, Mulai", color = PrimaryBlue, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirm = false }) {
                    Text("Batal", color = TextSecondary)
                }
            },
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
private fun SearchBar(query: String, onQueryChange: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .background(InputBackground, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SearchIcon(color = TextHint, size = 16.dp)
        Box(modifier = Modifier.weight(1f)) {
            if (query.isEmpty()) {
                Text("Cari riwayat...", style = MaterialTheme.typography.bodySmall, color = TextHint)
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                textStyle = MaterialTheme.typography.bodySmall.copy(color = TextPrimary),
                singleLine = true,
                decorationBox = { innerTextField -> innerTextField() }
            )
        }
        if (query.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(RoundedCornerShape(50))
                    .clickable { onQueryChange("") }
                    .background(TextHint),
                contentAlignment = Alignment.Center
            ) {
                CloseIcon(color = Color.White, size = 10.dp)
            }
        }
    }
}

@Composable
private fun ChatHistoryList(
    sessions: List<ChatSession>,
    currentSessionId: String?,
    onSelect: (ChatSession) -> Unit,
    onDelete: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            "Riwayat Chat",
            style = MaterialTheme.typography.labelMedium,
            color = TextSecondary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )

        val scrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (sessions.size >= 5) Modifier.verticalScroll(scrollState)
                    else Modifier
                )
        ) {
            sessions.forEach { session ->
                ChatHistoryItem(
                    session = session,
                    isSelected = session.id == currentSessionId,
                    onSelect = { onSelect(session) },
                    onDelete = { onDelete(session.id) }
                )
            }
        }
    }
}

@Composable
private fun ChatHistoryItem(
    session: ChatSession,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (isSelected) SelectedItemColor else Color.Transparent
            )
            .clickable(onClick = onSelect)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Chat icon
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(
                    if (isSelected) PrimaryBlue.copy(alpha = 0.1f) else InputBackground,
                    RoundedCornerShape(10.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            HistoryIcon(
                color = if (isSelected) PrimaryBlue else TextSecondary,
                size = 18.dp
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = session.title,
                style = MaterialTheme.typography.titleSmall,
                color = if (isSelected) PrimaryBlue else TextPrimary,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val lastMsg = session.messages.lastOrNull { !it.isLoading }
            if (lastMsg != null) {
                Text(
                    text = lastMsg.content.take(40) + if (lastMsg.content.length > 40) "..." else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = formatDate(session.updatedAt),
                style = MaterialTheme.typography.labelSmall,
                color = TextHint
            )
        }

        // Delete button
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable { showDeleteConfirm = true },
            contentAlignment = Alignment.Center
        ) {
            TrashIcon(color = TextHint, size = 16.dp)
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Hapus Chat?", style = MaterialTheme.typography.titleMedium) },
            text = { Text("Riwayat chat \"${session.title}\" akan dihapus permanen.", style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    onDelete()
                }) {
                    Text("Hapus", color = Color(0xFFDC3545), fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Batal", color = TextSecondary)
                }
            },
            shape = RoundedCornerShape(16.dp)
        )
    }
}

@Composable
private fun EmptyHistoryState() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HistoryIcon(color = TextHint, size = 40.dp)
            Text(
                "Belum ada riwayat",
                style = MaterialTheme.typography.bodyMedium,
                color = TextHint
            )
            Text(
                "Mulai chat baru untuk memulai",
                style = MaterialTheme.typography.bodySmall,
                color = TextHint
            )
        }
    }
}

@Composable
private fun SidebarFooter(
    onSettings: () -> Unit,
    onProfile: () -> Unit,
    onHistory: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        FooterItem(
            icon = { ProfileIcon(color = TextSecondary, size = 20.dp) },
            label = "Profil",
            onClick = onProfile
        )
        FooterItem(
            icon = { HistoryIcon(color = TextSecondary, size = 20.dp) },
            label = "Aktivitas",
            onClick = onHistory
        )
        FooterItem(
            icon = { SettingsIcon(color = TextSecondary, size = 20.dp) },
            label = "Pengaturan",
            onClick = onSettings
        )
    }
}

@Composable
private fun FooterItem(
    icon: @Composable () -> Unit,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        icon()
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
    }
}

private fun formatDate(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    return when {
        diff < 60_000 -> "Baru saja"
        diff < 3_600_000 -> "${diff / 60_000} menit lalu"
        diff < 86_400_000 -> "${diff / 3_600_000} jam lalu"
        diff < 604_800_000 -> "${diff / 86_400_000} hari lalu"
        else -> SimpleDateFormat("dd MMM", Locale("id")).format(Date(timestamp))
    }
}
