package com.finnerai.app.ui.screens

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.finnerai.app.data.model.*
import com.finnerai.app.ui.components.*
import com.finnerai.app.ui.theme.*
import com.finnerai.app.viewmodel.ChatViewModel

@Composable
fun SettingsScreen(
    viewModel: ChatViewModel = viewModel(),
    onBack: () -> Unit
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    var localSettings by remember(settings) { mutableStateOf(settings) }
    var apiKeyVisible by remember { mutableStateOf(false) }
    var apiKeyInput by remember(settings.apiKey) { mutableStateOf(settings.apiKey) }
    var savedIndicator by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
    ) {
        // Header
        SettingsHeader(onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // API Key Section
            SettingsCard(title = "API Key OpenAI") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Masukkan API Key dari platform.openai.com",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderColor, RoundedCornerShape(10.dp))
                            .background(Color.White, RoundedCornerShape(10.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            if (apiKeyInput.isEmpty()) {
                                Text("sk-...", style = MaterialTheme.typography.bodyMedium, color = TextHint)
                            }
                            BasicTextField(
                                value = apiKeyInput,
                                onValueChange = { apiKeyInput = it },
                                modifier = Modifier.fillMaxWidth(),
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                                visualTransformation = if (apiKeyVisible) VisualTransformation.None
                                else PasswordVisualTransformation(),
                                singleLine = true,
                                decorationBox = { innerTextField -> innerTextField() }
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { apiKeyVisible = !apiKeyVisible },
                            contentAlignment = Alignment.Center
                        ) {
                            if (apiKeyVisible) EyeOffIcon(color = TextSecondary, size = 18.dp)
                            else EyeIcon(color = TextSecondary, size = 18.dp)
                        }
                    }

                    Button(
                        onClick = {
                            viewModel.saveApiKey(apiKeyInput)
                            savedIndicator = true
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                    ) {
                        if (savedIndicator) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CheckIcon(color = Color.White, size = 16.dp)
                                Text("Tersimpan!", color = Color.White, fontWeight = FontWeight.SemiBold)
                            }
                            LaunchedEffect(savedIndicator) {
                                kotlinx.coroutines.delay(2000)
                                savedIndicator = false
                            }
                        } else {
                            Text("Simpan API Key", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            // Model Selection
            SettingsCard(title = "Model AI") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Pilih model atau gunakan routing otomatis",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    AIModel.values().forEach { model ->
                        ModelOption(
                            model = model,
                            isSelected = localSettings.selectedModel == model,
                            onSelect = {
                                localSettings = localSettings.copy(selectedModel = model)
                                viewModel.saveSettings(localSettings)
                            }
                        )
                    }
                }
            }

            // Text Appearance
            SettingsCard(title = "Tampilan Teks") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    DropdownSetting(
                        label = "Gaya Teks",
                        options = TextStyle.values().map { it.displayName },
                        selectedIndex = TextStyle.values().indexOf(localSettings.textStyle),
                        onSelect = { index ->
                            localSettings = localSettings.copy(textStyle = TextStyle.values()[index])
                            viewModel.saveSettings(localSettings)
                        }
                    )
                    DropdownSetting(
                        label = "Ukuran Teks",
                        options = TextSize.values().map { it.displayName },
                        selectedIndex = TextSize.values().indexOf(localSettings.textSize),
                        onSelect = { index ->
                            localSettings = localSettings.copy(textSize = TextSize.values()[index])
                            viewModel.saveSettings(localSettings)
                        }
                    )
                    DropdownSetting(
                        label = "Bahasa",
                        options = AppLanguage.values().map { it.displayName },
                        selectedIndex = AppLanguage.values().indexOf(localSettings.language),
                        onSelect = { index ->
                            localSettings = localSettings.copy(language = AppLanguage.values()[index])
                            viewModel.saveSettings(localSettings)
                        }
                    )
                }
            }

            // Theme
            SettingsCard(title = "Tema") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppTheme.values().forEach { theme ->
                        ThemeOption(
                            theme = theme,
                            isSelected = localSettings.theme == theme,
                            onSelect = {
                                localSettings = localSettings.copy(theme = theme)
                                viewModel.saveSettings(localSettings)
                            }
                        )
                    }

                    if (localSettings.theme == AppTheme.CUSTOM) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Warna Utama",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("#007BFF", "#28A745", "#DC3545", "#FFC107", "#6F42C1", "#20C997").forEach { colorHex ->
                                val color = try {
                                    Color(android.graphics.Color.parseColor(colorHex))
                                } catch (e: Exception) { PrimaryBlue }
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .shadow(2.dp, RoundedCornerShape(10.dp))
                                        .background(color, RoundedCornerShape(10.dp))
                                        .border(
                                            if (localSettings.customPrimaryColor == colorHex) 2.dp else 0.dp,
                                            Color.White,
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            localSettings = localSettings.copy(customPrimaryColor = colorHex)
                                            viewModel.saveSettings(localSettings)
                                        }
                                )
                            }
                        }
                    }
                }
            }

            // Notifications
            SettingsCard(title = "Notifikasi") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    SwitchSetting(
                        label = "Aktifkan Notifikasi",
                        checked = localSettings.notificationsEnabled,
                        onCheckedChange = {
                            localSettings = localSettings.copy(notificationsEnabled = it)
                            viewModel.saveSettings(localSettings)
                        }
                    )
                    if (localSettings.notificationsEnabled) {
                        SwitchSetting(
                            label = "Pesan Baru",
                            checked = localSettings.notifyNewMessages,
                            onCheckedChange = {
                                localSettings = localSettings.copy(notifyNewMessages = it)
                                viewModel.saveSettings(localSettings)
                            }
                        )
                        SwitchSetting(
                            label = "Pembaruan Aplikasi",
                            checked = localSettings.notifyUpdates,
                            onCheckedChange = {
                                localSettings = localSettings.copy(notifyUpdates = it)
                                viewModel.saveSettings(localSettings)
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SettingsHeader(onBack: () -> Unit) {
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
            "Pengaturan",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
    }
    HorizontalDivider(color = DividerColor, thickness = 0.5.dp)
}

@Composable
fun SettingsCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(1.dp, RoundedCornerShape(16.dp), ambientColor = Color(0x0D000000))
            .background(Color.White, RoundedCornerShape(16.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary
        )
        content()
    }
}

@Composable
private fun ModelOption(
    model: AIModel,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) SelectedItemColor else Color.Transparent)
            .border(
                if (isSelected) 1.dp else 0.dp,
                if (isSelected) PrimaryBlue.copy(alpha = 0.3f) else Color.Transparent,
                RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onSelect)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                model.displayName,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isSelected) PrimaryBlue else TextPrimary,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
            )
            Text(
                model.description,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
        if (isSelected) {
            CheckIcon(color = PrimaryBlue, size = 18.dp)
        }
    }
}

@Composable
private fun ThemeOption(
    theme: AppTheme,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (isSelected) SelectedItemColor else Color.Transparent)
            .clickable(onClick = onSelect)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PaletteIcon(color = if (isSelected) PrimaryBlue else TextSecondary, size = 20.dp)
            Text(
                theme.displayName,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isSelected) PrimaryBlue else TextPrimary,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
            )
        }
        if (isSelected) {
            CheckIcon(color = PrimaryBlue, size = 18.dp)
        }
    }
}

@Composable
private fun DropdownSetting(
    label: String,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        Box {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderColor, RoundedCornerShape(10.dp))
                    .background(Color.White, RoundedCornerShape(10.dp))
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { expanded = true }
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    options.getOrNull(selectedIndex) ?: "",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextPrimary
                )
                // Chevron down
                androidx.compose.foundation.Canvas(modifier = Modifier.size(16.dp)) {
                    val path = androidx.compose.ui.graphics.Path().apply {
                        moveTo(size.width * 0.2f, size.height * 0.35f)
                        lineTo(size.width * 0.5f, size.height * 0.65f)
                        lineTo(size.width * 0.8f, size.height * 0.35f)
                    }
                    drawPath(path, TextSecondary, style = androidx.compose.ui.graphics.drawscope.Stroke(
                        width = size.width * 0.12f,
                        cap = androidx.compose.ui.graphics.StrokeCap.Round,
                        join = androidx.compose.ui.graphics.StrokeJoin.Round
                    ))
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(Color.White)
            ) {
                options.forEachIndexed { index, option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                option,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (index == selectedIndex) PrimaryBlue else TextPrimary,
                                fontWeight = if (index == selectedIndex) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        onClick = {
                            onSelect(index)
                            expanded = false
                        },
                        trailingIcon = {
                            if (index == selectedIndex) CheckIcon(color = PrimaryBlue, size = 16.dp)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SwitchSetting(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = PrimaryBlue,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = DividerColor
            )
        )
    }
}
