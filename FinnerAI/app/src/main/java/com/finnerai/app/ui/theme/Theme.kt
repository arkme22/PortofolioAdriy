package com.finnerai.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ─── Color Palette ────────────────────────────────────────────────────────────

val PrimaryBlue = Color(0xFF007BFF)
val PrimaryGreen = Color(0xFF28A745)
val BackgroundWhite = Color(0xFFFFFFFF)
val SurfaceWhite = Color(0xFFFFFFFF)
val AiBubbleColor = Color(0xFFFFFFFF)
val UserBubbleColor = Color(0xFFF0F0F0)
val DividerColor = Color(0xFFE0E0E0)
val TextPrimary = Color(0xFF1A1A1A)
val TextSecondary = Color(0xFF6B7280)
val TextHint = Color(0xFF9CA3AF)
val IconColor = Color(0xFF6B7280)
val ErrorColor = Color(0xFFDC3545)
val SuccessColor = Color(0xFF28A745)
val SidebarBackground = Color(0xFFF8F9FA)
val InputBackground = Color(0xFFF5F5F5)
val CardBackground = Color(0xFFFFFFFF)
val BorderColor = Color(0xFFE5E7EB)
val SelectedItemColor = Color(0xFFEFF6FF)

// Dark theme colors
val DarkBackground = Color(0xFF0F0F0F)
val DarkSurface = Color(0xFF1A1A1A)
val DarkAiBubble = Color(0xFF1E1E1E)
val DarkUserBubble = Color(0xFF2A2A2A)
val DarkTextPrimary = Color(0xFFF5F5F5)
val DarkTextSecondary = Color(0xFF9CA3AF)
val DarkBorder = Color(0xFF2D2D2D)
val DarkSidebar = Color(0xFF111111)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDEEAFF),
    secondary = PrimaryGreen,
    onSecondary = Color.White,
    background = BackgroundWhite,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = InputBackground,
    onSurfaceVariant = TextSecondary,
    outline = BorderColor,
    error = ErrorColor,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1A3A5C),
    secondary = PrimaryGreen,
    onSecondary = Color.White,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkAiBubble,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    error = ErrorColor,
    onError = Color.White
)

@Composable
fun FinnerAITheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = FinnerTypography,
        content = content
    )
}
