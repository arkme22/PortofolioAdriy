package com.finnerai.app.ui.screens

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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.finnerai.app.data.model.ChatSession
import com.finnerai.app.data.model.MessageRole
import com.finnerai.app.ui.components.*
import com.finnerai.app.ui.theme.*
import com.finnerai.app.viewmodel.ChatViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HistoryScreen(
    viewModel: ChatViewModel = viewModel(),
    onBack: () -> Unit,
    onSessionSelect: (ChatSession) -> Unit
) {
    val allSessions by viewModel.allSessions.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val filteredSessions by viewModel.filteredSessions.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                BackIcon(color = TextPrimary, size = 22.dp)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Riwayat Aktivitas",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    "${allSessions.size} percakapan",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
        HorizontalDivider(color = DividerColor, thickness = 0.5.dp)

        // Search
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .background(InputBackground, RoundedCornerShape(10.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SearchIcon(color = TextHint, size = 16.dp)
            Box(modifier = Modifier.weight(1f)) {
                if (searchQuery.isEmpty()) {
                    Text("Cari percakapan...", style = MaterialTheme.typography.bodySmall, color = TextHint)
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.updateSearchQuery(it) },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = MaterialTheme.typography.bodySmall.copy(color = TextPrimary),
                    singleLine = true,
                    decorationBox = { innerTextField -> innerTextField() }
                )
            }
        }

        if (filteredSessions.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HistoryIcon(color = TextHint, size = 48.dp)
                    Text(
                        if (searchQuery.isNotEmpty()) "Tidak ada hasil untuk \"$searchQuery\""
                        else "Belum ada riwayat chat",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextHint
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Group by date
                val grouped = filteredSessions.groupBy { session ->
                    val cal = Calendar.getInstance()
                    cal.timeInMillis = session.updatedAt
                    val today = Calendar.getInstance()
                    when {
                        isSameDay(cal, today) -> "Hari Ini"
                        isYesterday(cal, today) -> "Kemarin"
                        else -> SimpleDateFormat("dd MMMM yyyy", Locale("id")).format(Date(session.updatedAt))
                    }
                }

                grouped.forEach { (dateLabel, sessions) ->
                    item {
                        Text(
                            dateLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                    items(sessions, key = { it.id }) { session ->
                        HistorySessionCard(
                            session = session,
                            onSelect = {
                                viewModel.selectSession(session)
                                onSessionSelect(session)
                            },
                            onDelete = { viewModel.deleteSession(session.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HistorySessionCard(
    session: ChatSession,
    onSelect: () -> Unit,
    onDelete: () -> Unit
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val messageCount = session.messages.count { !it.isLoading }
    val lastMsg = session.messages.lastOrNull { !it.isLoading && it.role == MessageRole.ASSISTANT }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(1.dp, RoundedCornerShape(14.dp), ambientColor = Color(0x0D000000))
            .background(Color.White, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onSelect)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Icon
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(SelectedItemColor, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            HistoryIcon(color = PrimaryBlue, size = 22.dp)
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                session.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (lastMsg != null) {
                Text(
                    lastMsg.content.take(60) + if (lastMsg.content.length > 60) "..." else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "$messageCount pesan",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextHint
                )
                Text("•", style = MaterialTheme.typography.labelSmall, color = TextHint)
                Text(
                    formatRelativeTime(session.updatedAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextHint
                )
            }
        }

        Box(
            modifier = Modifier
                .size(32.dp)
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
            text = { Text("\"${session.title}\" akan dihapus permanen.", style = MaterialTheme.typography.bodyMedium) },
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

private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
            cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
}

private fun isYesterday(cal: Calendar, today: Calendar): Boolean {
    val yesterday = today.clone() as Calendar
    yesterday.add(Calendar.DAY_OF_YEAR, -1)
    return isSameDay(cal, yesterday)
}

private fun formatRelativeTime(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    return when {
        diff < 60_000 -> "Baru saja"
        diff < 3_600_000 -> "${diff / 60_000} mnt lalu"
        diff < 86_400_000 -> "${diff / 3_600_000} jam lalu"
        else -> SimpleDateFormat("dd MMM", Locale("id")).format(Date(timestamp))
    }
}
