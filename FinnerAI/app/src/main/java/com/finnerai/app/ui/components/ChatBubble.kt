package com.finnerai.app.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.finnerai.app.data.model.ChatMessage
import com.finnerai.app.data.model.MessageRole
import com.finnerai.app.ui.theme.*

@Composable
fun ChatBubble(
    message: ChatMessage,
    onLike: () -> Unit,
    onDislike: () -> Unit,
    onRegenerate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isUser = message.role == MessageRole.USER

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        if (isUser) {
            UserBubble(message = message)
        } else {
            AiBubble(
                message = message,
                onCopy = {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("FinnerAI", message.content))
                },
                onShare = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, message.content)
                    }
                    context.startActivity(Intent.createChooser(intent, "Bagikan pesan"))
                },
                onLike = onLike,
                onDislike = onDislike,
                onRegenerate = onRegenerate
            )
        }
    }
}

@Composable
private fun UserBubble(message: ChatMessage) {
    Column(horizontalAlignment = Alignment.End) {
        // File attachments preview
        if (message.attachedFiles.isNotEmpty()) {
            Row(
                modifier = Modifier.padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                message.attachedFiles.take(3).forEach { file ->
                    AttachmentChip(fileName = file.name, mimeType = file.mimeType)
                }
            }
        }

        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .shadow(
                    elevation = 2.dp,
                    shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomStart = 10.dp, bottomEnd = 2.dp),
                    ambientColor = Color(0x26000000),
                    spotColor = Color(0x26000000)
                )
                .background(
                    color = UserBubbleColor,
                    shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp, bottomStart = 10.dp, bottomEnd = 2.dp)
                )
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Text(
                text = message.content,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary,
                lineHeight = 22.sp
            )
        }

        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = formatTime(message.timestamp),
            style = MaterialTheme.typography.labelSmall,
            color = TextHint,
            modifier = Modifier.padding(end = 4.dp)
        )
    }
}

@Composable
private fun AiBubble(
    message: ChatMessage,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    onLike: () -> Unit,
    onDislike: () -> Unit,
    onRegenerate: () -> Unit
) {
    Column(
        modifier = Modifier.widthIn(max = 300.dp),
        horizontalAlignment = Alignment.Start
    ) {
        // AI Label
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(bottom = 4.dp, start = 2.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .background(PrimaryBlue, RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text("F", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                "FinnerAI",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
                fontWeight = FontWeight.SemiBold
            )
        }

        if (message.isLoading) {
            LoadingBubble()
        } else {
            Box(
                modifier = Modifier
                    .shadow(
                        elevation = 2.dp,
                        shape = RoundedCornerShape(topStart = 2.dp, topEnd = 10.dp, bottomStart = 10.dp, bottomEnd = 10.dp),
                        ambientColor = Color(0x1A000000),
                        spotColor = Color(0x1A000000)
                    )
                    .background(
                        color = AiBubbleColor,
                        shape = RoundedCornerShape(topStart = 2.dp, topEnd = 10.dp, bottomStart = 10.dp, bottomEnd = 10.dp)
                    )
                    .border(
                        width = 0.5.dp,
                        color = DividerColor,
                        shape = RoundedCornerShape(topStart = 2.dp, topEnd = 10.dp, bottomStart = 10.dp, bottomEnd = 10.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                FormattedText(text = message.content)
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Action buttons below bubble
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ActionButton(onClick = onCopy, tooltip = "Salin") {
                    CopyIcon(color = IconColor, size = 15.dp)
                }
                ActionButton(onClick = onRegenerate, tooltip = "Buat ulang") {
                    RegenerateIcon(color = IconColor, size = 15.dp)
                }
                ActionButton(onClick = onShare, tooltip = "Bagikan") {
                    ShareIcon(color = IconColor, size = 15.dp)
                }
                ActionButton(
                    onClick = onLike,
                    tooltip = "Suka"
                ) {
                    HeartIcon(
                        color = if (message.isLiked) Color(0xFFE53E3E) else IconColor,
                        filled = message.isLiked,
                        size = 15.dp
                    )
                }
                ActionButton(
                    onClick = onDislike,
                    tooltip = "Tidak suka"
                ) {
                    // Dislike = crossed heart
                    Box(modifier = Modifier.size(15.dp)) {
                        HeartIcon(
                            color = if (message.isDisliked) Color(0xFF6B7280) else IconColor,
                            filled = false,
                            size = 15.dp
                        )
                        if (message.isDisliked) {
                            // Strike through line
                            androidx.compose.foundation.Canvas(modifier = Modifier.size(15.dp)) {
                                drawLine(
                                    Color(0xFF6B7280),
                                    androidx.compose.ui.geometry.Offset(size.width * 0.1f, size.height * 0.9f),
                                    androidx.compose.ui.geometry.Offset(size.width * 0.9f, size.height * 0.1f),
                                    strokeWidth = size.width * 0.12f,
                                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = formatTime(message.timestamp),
                style = MaterialTheme.typography.labelSmall,
                color = TextHint,
                modifier = Modifier.padding(start = 4.dp)
            )
        }
    }
}

@Composable
private fun LoadingBubble() {
    var dotCount by remember { mutableStateOf(1) }

    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(400)
            dotCount = (dotCount % 3) + 1
        }
    }

    Box(
        modifier = Modifier
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(topStart = 2.dp, topEnd = 10.dp, bottomStart = 10.dp, bottomEnd = 10.dp),
                ambientColor = Color(0x1A000000)
            )
            .background(
                color = AiBubbleColor,
                shape = RoundedCornerShape(topStart = 2.dp, topEnd = 10.dp, bottomStart = 10.dp, bottomEnd = 10.dp)
            )
            .border(0.5.dp, DividerColor, RoundedCornerShape(topStart = 2.dp, topEnd = 10.dp, bottomStart = 10.dp, bottomEnd = 10.dp))
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(3) { index ->
                val isActive = index < dotCount
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .background(
                            if (isActive) PrimaryBlue else DividerColor,
                            RoundedCornerShape(50)
                        )
                )
            }
        }
    }
}

@Composable
private fun ActionButton(
    onClick: () -> Unit,
    tooltip: String,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .background(Color.Transparent),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

@Composable
private fun AttachmentChip(fileName: String, mimeType: String) {
    Row(
        modifier = Modifier
            .background(Color(0xFFEFF6FF), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        when {
            mimeType.startsWith("image/") -> ImageIcon(color = PrimaryBlue, size = 14.dp)
            else -> FileIcon(color = PrimaryBlue, size = 14.dp)
        }
        Text(
            text = if (fileName.length > 15) fileName.take(12) + "..." else fileName,
            style = MaterialTheme.typography.labelSmall,
            color = PrimaryBlue
        )
    }
}

@Composable
private fun FormattedText(text: String) {
    // Simple markdown-like formatting
    val lines = text.split("\n")
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        lines.forEach { line ->
            when {
                line.startsWith("**") && line.endsWith("**") -> {
                    Text(
                        text = line.removeSurrounding("**"),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        lineHeight = 22.sp
                    )
                }
                line.startsWith("• ") || line.startsWith("- ") -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("•", color = PrimaryBlue, fontWeight = FontWeight.Bold)
                        Text(
                            text = line.removePrefix("• ").removePrefix("- "),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            lineHeight = 22.sp
                        )
                    }
                }
                line.matches(Regex("^\\d+\\..*")) -> {
                    Text(
                        text = line,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        lineHeight = 22.sp
                    )
                }
                line.startsWith("# ") -> {
                    Text(
                        text = line.removePrefix("# "),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
                line.startsWith("## ") -> {
                    Text(
                        text = line.removePrefix("## "),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary
                    )
                }
                line.isBlank() -> Spacer(modifier = Modifier.height(4.dp))
                else -> {
                    // Handle inline bold **text**
                    val processedText = processInlineBold(line)
                    Text(
                        text = processedText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        lineHeight = 22.sp
                    )
                }
            }
        }
    }
}

private fun processInlineBold(text: String): String {
    return text.replace(Regex("\\*\\*(.*?)\\*\\*"), "$1")
}

private fun formatTime(timestamp: Long): String {
    val sdf = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(timestamp))
}
