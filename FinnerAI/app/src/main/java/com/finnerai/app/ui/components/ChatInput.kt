package com.finnerai.app.ui.components

import android.Manifest
import android.content.Context
import android.net.Uri
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.*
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
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.finnerai.app.data.model.AttachedFile
import com.finnerai.app.ui.theme.*
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun ChatInput(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    onSend: () -> Unit,
    isLoading: Boolean,
    pendingFiles: List<AttachedFile>,
    onFileAdd: (Uri, String, String) -> Unit,
    onFileRemove: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showAttachMenu by remember { mutableStateOf(false) }
    var isRecording by remember { mutableStateOf(false) }

    val micPermission = rememberPermissionState(Manifest.permission.RECORD_AUDIO)
    val cameraPermission = rememberPermissionState(Manifest.permission.CAMERA)

    // File picker
    val filePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val mimeType = context.contentResolver.getType(uri) ?: "application/octet-stream"
            val name = getFileName(context, uri)
            onFileAdd(uri, mimeType, name)
        }
        showAttachMenu = false
    }

    // Image picker
    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            val mimeType = context.contentResolver.getType(uri) ?: "image/jpeg"
            val name = getFileName(context, uri)
            onFileAdd(uri, mimeType, name)
        }
        showAttachMenu = false
    }

    // Camera
    var cameraUri by remember { mutableStateOf<Uri?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            cameraUri?.let { uri ->
                onFileAdd(uri, "image/jpeg", "camera_photo.jpg")
            }
        }
        showAttachMenu = false
    }

    // Speech recognition
    val speechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        isRecording = false
        val spokenText = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!spokenText.isNullOrBlank()) {
            val newText = if (value.text.isBlank()) spokenText
            else "${value.text} $spokenText"
            onValueChange(TextFieldValue(newText))
        }
    }

    Column(modifier = modifier) {
        // Pending files preview
        if (pendingFiles.isNotEmpty()) {
            PendingFilesRow(
                files = pendingFiles,
                onRemove = onFileRemove
            )
        }

        // Input container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 8.dp,
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                    ambientColor = Color(0x1A000000)
                )
                .background(
                    Color.White,
                    RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                )
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Attach button
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showAttachMenu = true }
                        .background(InputBackground),
                    contentAlignment = Alignment.Center
                ) {
                    AttachIcon(color = IconColor, size = 20.dp)
                }

                // Text input
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(InputBackground)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    if (value.text.isEmpty()) {
                        Text(
                            "Ketik pesan...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextHint
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        modifier = Modifier.fillMaxWidth(),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                        maxLines = 6,
                        decorationBox = { innerTextField -> innerTextField() }
                    )
                }

                // Mic button
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            if (micPermission.status.isGranted) {
                                isRecording = true
                                val intent = android.content.Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, "id-ID")
                                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Bicara sekarang...")
                                }
                                speechLauncher.launch(intent)
                            } else {
                                micPermission.launchPermissionRequest()
                            }
                        }
                        .background(if (isRecording) Color(0xFFFFEBEB) else InputBackground),
                    contentAlignment = Alignment.Center
                ) {
                    MicIcon(
                        color = if (isRecording) Color(0xFFDC3545) else IconColor,
                        size = 20.dp
                    )
                }

                // Send / Stop button
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            if (!isLoading) onSend()
                        }
                        .background(
                            if (value.text.isNotBlank() || pendingFiles.isNotEmpty()) PrimaryBlue
                            else Color(0xFFCCDDFF)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoading) {
                        StopIcon(color = Color.White, size = 16.dp)
                    } else {
                        SendIcon(color = Color.White, size = 18.dp)
                    }
                }
            }
        }
    }

    // Attach menu dialog
    if (showAttachMenu) {
        AttachMenuDialog(
            onDismiss = { showAttachMenu = false },
            onPickFile = { filePicker.launch("*/*") },
            onPickImage = { imagePicker.launch("image/*") },
            onOpenCamera = {
                if (cameraPermission.status.isGranted) {
                    val uri = createCameraUri(context)
                    cameraUri = uri
                    cameraLauncher.launch(uri)
                } else {
                    cameraPermission.launchPermissionRequest()
                    showAttachMenu = false
                }
            }
        )
    }
}

@Composable
private fun PendingFilesRow(
    files: List<AttachedFile>,
    onRemove: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        files.forEach { file ->
            PendingFileChip(file = file, onRemove = { onRemove(file.id) })
        }
    }
}

@Composable
private fun PendingFileChip(file: AttachedFile, onRemove: () -> Unit) {
    Row(
        modifier = Modifier
            .background(Color(0xFFEFF6FF), RoundedCornerShape(10.dp))
            .border(1.dp, Color(0xFFBFDBFE), RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        when {
            file.mimeType.startsWith("image/") -> ImageIcon(color = PrimaryBlue, size = 16.dp)
            file.mimeType.startsWith("video/") -> FileIcon(color = Color(0xFF7C3AED), size = 16.dp)
            file.mimeType.startsWith("audio/") -> MicIcon(color = Color(0xFF059669), size = 16.dp)
            else -> FileIcon(color = PrimaryBlue, size = 16.dp)
        }
        Text(
            text = if (file.name.length > 12) file.name.take(10) + "..." else file.name,
            style = MaterialTheme.typography.labelSmall,
            color = PrimaryBlue
        )
        Box(
            modifier = Modifier
                .size(16.dp)
                .clip(RoundedCornerShape(50))
                .clickable(onClick = onRemove)
                .background(Color(0xFFBFDBFE)),
            contentAlignment = Alignment.Center
        ) {
            CloseIcon(color = PrimaryBlue, size = 10.dp)
        }
    }
}

@Composable
private fun AttachMenuDialog(
    onDismiss: () -> Unit,
    onPickFile: () -> Unit,
    onPickImage: () -> Unit,
    onOpenCamera: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
                .padding(24.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Lampirkan",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))

                AttachOption(
                    icon = { FileIcon(color = PrimaryBlue, size = 24.dp) },
                    title = "Upload File",
                    subtitle = "Dokumen, PDF, teks, dll.",
                    onClick = onPickFile
                )
                HorizontalDivider(color = DividerColor, thickness = 0.5.dp)
                AttachOption(
                    icon = { ImageIcon(color = Color(0xFF7C3AED), size = 24.dp) },
                    title = "Upload Gambar",
                    subtitle = "JPG, PNG, GIF, WebP",
                    onClick = onPickImage
                )
                HorizontalDivider(color = DividerColor, thickness = 0.5.dp)
                AttachOption(
                    icon = { CameraIcon(color = Color(0xFF059669), size = 24.dp) },
                    title = "Buka Kamera",
                    subtitle = "Ambil foto langsung",
                    onClick = onOpenCamera
                )

                Spacer(modifier = Modifier.height(8.dp))
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Batal", color = TextSecondary)
                }
            }
        }
    }
}

@Composable
private fun AttachOption(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(InputBackground, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }
        Column {
            Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}

private fun getFileName(context: Context, uri: Uri): String {
    var name = "file"
    context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
        val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
        if (cursor.moveToFirst() && nameIndex >= 0) {
            name = cursor.getString(nameIndex)
        }
    }
    return name
}

private fun createCameraUri(context: Context): Uri {
    val file = java.io.File(context.cacheDir, "camera_${System.currentTimeMillis()}.jpg")
    return androidx.core.content.FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )
}
