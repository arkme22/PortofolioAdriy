package com.finnerai.app.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.finnerai.app.ui.components.*
import com.finnerai.app.ui.theme.*
import com.finnerai.app.viewmodel.ChatViewModel

@Composable
fun ProfileScreen(
    viewModel: ChatViewModel = viewModel(),
    onBack: () -> Unit
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    var nameInput by remember(settings.userName) { mutableStateOf(settings.userName) }
    var emailInput by remember(settings.userEmail) { mutableStateOf(settings.userEmail) }
    var avatarUri by remember(settings.userAvatarUri) { mutableStateOf(settings.userAvatarUri) }
    var savedIndicator by remember { mutableStateOf(false) }

    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { avatarUri = it.toString() }
    }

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
            Text(
                "Profil",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }
        HorizontalDivider(color = DividerColor, thickness = 0.5.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Avatar
            Box(contentAlignment = Alignment.BottomEnd) {
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .shadow(4.dp, CircleShape)
                        .clip(CircleShape)
                        .background(InputBackground)
                        .clickable { imagePicker.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    if (avatarUri.isNotEmpty()) {
                        AsyncImage(
                            model = avatarUri,
                            contentDescription = "Avatar",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            ProfileIcon(color = TextSecondary, size = 40.dp)
                        }
                    }
                }

                // Edit badge
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .shadow(2.dp, CircleShape)
                        .background(PrimaryBlue, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    CameraIcon(color = Color.White, size = 14.dp)
                }
            }

            Text(
                text = if (nameInput.isNotEmpty()) nameInput else "Pengguna FinnerAI",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            if (emailInput.isNotEmpty()) {
                Text(
                    text = emailInput,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Form
            SettingsCard(title = "Informasi Akun") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ProfileField(
                        label = "Nama",
                        value = nameInput,
                        placeholder = "Masukkan nama Anda",
                        onValueChange = { nameInput = it }
                    )
                    ProfileField(
                        label = "Email",
                        value = emailInput,
                        placeholder = "email@contoh.com",
                        onValueChange = { emailInput = it }
                    )
                }
            }

            Button(
                onClick = {
                    viewModel.saveSettings(
                        settings.copy(
                            userName = nameInput,
                            userEmail = emailInput,
                            userAvatarUri = avatarUri
                        )
                    )
                    savedIndicator = true
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                contentPadding = PaddingValues(vertical = 14.dp)
            ) {
                if (savedIndicator) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CheckIcon(color = Color.White, size = 16.dp)
                        Text("Profil Tersimpan!", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                    LaunchedEffect(savedIndicator) {
                        kotlinx.coroutines.delay(2000)
                        savedIndicator = false
                    }
                } else {
                    Text("Simpan Profil", color = Color.White, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ProfileField(
    label: String,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, BorderColor, RoundedCornerShape(10.dp))
                .background(Color.White, RoundedCornerShape(10.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                if (value.isEmpty()) {
                    Text(placeholder, style = MaterialTheme.typography.bodyMedium, color = TextHint)
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                    singleLine = true,
                    decorationBox = { innerTextField -> innerTextField() }
                )
            }
        }
    }
}
