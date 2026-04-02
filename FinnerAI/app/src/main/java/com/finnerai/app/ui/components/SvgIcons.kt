package com.finnerai.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// ─── Custom SVG-style Icons ───────────────────────────────────────────────────

@Composable
fun SendIcon(modifier: Modifier = Modifier, color: Color = Color.White, size: Dp = 20.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.1f, h * 0.5f)
            lineTo(w * 0.9f, h * 0.5f)
            moveTo(w * 0.6f, h * 0.2f)
            lineTo(w * 0.9f, h * 0.5f)
            lineTo(w * 0.6f, h * 0.8f)
        }
        drawPath(path, color, style = Stroke(width = w * 0.1f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun StopIcon(modifier: Modifier = Modifier, color: Color = Color.White, size: Dp = 20.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val padding = w * 0.2f
        drawRoundRect(
            color = color,
            topLeft = Offset(padding, padding),
            size = Size(w - padding * 2, w - padding * 2),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.1f)
        )
    }
}

@Composable
fun MicIcon(modifier: Modifier = Modifier, color: Color = Color(0xFF6B7280), size: Dp = 22.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        // Mic body
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.35f, h * 0.05f),
            size = Size(w * 0.3f, h * 0.5f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.15f)
        )
        // Arc
        val arcPath = Path().apply {
            moveTo(w * 0.15f, h * 0.45f)
            cubicTo(w * 0.15f, h * 0.75f, w * 0.85f, h * 0.75f, w * 0.85f, h * 0.45f)
        }
        drawPath(arcPath, color, style = Stroke(width = w * 0.08f, cap = StrokeCap.Round))
        // Stand
        drawLine(color, Offset(w * 0.5f, h * 0.75f), Offset(w * 0.5f, h * 0.92f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.3f, h * 0.92f), Offset(w * 0.7f, h * 0.92f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
    }
}

@Composable
fun AttachIcon(modifier: Modifier = Modifier, color: Color = Color(0xFF6B7280), size: Dp = 22.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.75f, h * 0.35f)
            lineTo(w * 0.4f, h * 0.7f)
            cubicTo(w * 0.25f, h * 0.85f, w * 0.05f, h * 0.65f, w * 0.2f, h * 0.5f)
            lineTo(w * 0.6f, h * 0.1f)
            cubicTo(w * 0.8f, h * -0.05f, w * 1.0f, h * 0.2f, w * 0.85f, h * 0.35f)
            lineTo(w * 0.45f, h * 0.75f)
            cubicTo(w * 0.35f, h * 0.85f, w * 0.2f, h * 0.75f, w * 0.3f, h * 0.65f)
            lineTo(w * 0.65f, h * 0.3f)
        }
        drawPath(path, color, style = Stroke(width = w * 0.08f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun CopyIcon(modifier: Modifier = Modifier, color: Color = Color(0xFF6B7280), size: Dp = 18.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        // Back rect
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.25f, h * 0.0f),
            size = Size(w * 0.75f, h * 0.75f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.1f),
            style = Stroke(width = w * 0.1f)
        )
        // Front rect
        drawRoundRect(
            color = color,
            topLeft = Offset(w * 0.0f, h * 0.25f),
            size = Size(w * 0.75f, h * 0.75f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.1f),
            style = Stroke(width = w * 0.1f)
        )
    }
}

@Composable
fun RegenerateIcon(modifier: Modifier = Modifier, color: Color = Color(0xFF6B7280), size: Dp = 18.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.85f, h * 0.3f)
            cubicTo(w * 0.7f, h * 0.05f, w * 0.35f, h * 0.0f, w * 0.15f, h * 0.25f)
            cubicTo(w * -0.05f, h * 0.5f, w * 0.05f, h * 0.85f, w * 0.3f, h * 0.95f)
            cubicTo(w * 0.55f, h * 1.05f, w * 0.85f, h * 0.9f, w * 0.9f, h * 0.65f)
        }
        drawPath(path, color, style = Stroke(width = w * 0.1f, cap = StrokeCap.Round))
        // Arrow head
        val arrowPath = Path().apply {
            moveTo(w * 0.65f, h * 0.15f)
            lineTo(w * 0.85f, h * 0.3f)
            lineTo(w * 0.7f, h * 0.5f)
        }
        drawPath(arrowPath, color, style = Stroke(width = w * 0.1f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun ShareIcon(modifier: Modifier = Modifier, color: Color = Color(0xFF6B7280), size: Dp = 18.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        // Three dots
        drawCircle(color, w * 0.1f, Offset(w * 0.85f, h * 0.15f))
        drawCircle(color, w * 0.1f, Offset(w * 0.15f, h * 0.5f))
        drawCircle(color, w * 0.1f, Offset(w * 0.85f, h * 0.85f))
        // Lines
        drawLine(color, Offset(w * 0.85f, h * 0.15f), Offset(w * 0.15f, h * 0.5f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.15f, h * 0.5f), Offset(w * 0.85f, h * 0.85f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
    }
}

@Composable
fun HeartIcon(modifier: Modifier = Modifier, color: Color = Color(0xFF6B7280), filled: Boolean = false, size: Dp = 18.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.5f, h * 0.85f)
            cubicTo(w * 0.1f, h * 0.55f, w * -0.1f, h * 0.3f, w * 0.15f, h * 0.15f)
            cubicTo(w * 0.3f, h * 0.05f, w * 0.45f, h * 0.1f, w * 0.5f, h * 0.25f)
            cubicTo(w * 0.55f, h * 0.1f, w * 0.7f, h * 0.05f, w * 0.85f, h * 0.15f)
            cubicTo(w * 1.1f, h * 0.3f, w * 0.9f, h * 0.55f, w * 0.5f, h * 0.85f)
            close()
        }
        if (filled) {
            drawPath(path, color)
        } else {
            drawPath(path, color, style = Stroke(width = w * 0.1f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

@Composable
fun MenuIcon(modifier: Modifier = Modifier, color: Color = Color(0xFF1A1A1A), size: Dp = 22.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokeW = h * 0.1f
        drawLine(color, Offset(w * 0.1f, h * 0.25f), Offset(w * 0.9f, h * 0.25f), strokeWidth = strokeW, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.1f, h * 0.5f), Offset(w * 0.9f, h * 0.5f), strokeWidth = strokeW, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.1f, h * 0.75f), Offset(w * 0.9f, h * 0.75f), strokeWidth = strokeW, cap = StrokeCap.Round)
    }
}

@Composable
fun NewChatIcon(modifier: Modifier = Modifier, color: Color = Color.White, size: Dp = 22.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        // Chat bubble
        val bubblePath = Path().apply {
            moveTo(w * 0.1f, h * 0.1f)
            lineTo(w * 0.9f, h * 0.1f)
            cubicTo(w * 0.95f, h * 0.1f, w * 1.0f, h * 0.15f, w * 1.0f, h * 0.2f)
            lineTo(w * 1.0f, h * 0.65f)
            cubicTo(w * 1.0f, h * 0.7f, w * 0.95f, h * 0.75f, w * 0.9f, h * 0.75f)
            lineTo(w * 0.35f, h * 0.75f)
            lineTo(w * 0.15f, h * 0.95f)
            lineTo(w * 0.15f, h * 0.75f)
            lineTo(w * 0.1f, h * 0.75f)
            cubicTo(w * 0.05f, h * 0.75f, w * 0.0f, h * 0.7f, w * 0.0f, h * 0.65f)
            lineTo(w * 0.0f, h * 0.2f)
            cubicTo(w * 0.0f, h * 0.15f, w * 0.05f, h * 0.1f, w * 0.1f, h * 0.1f)
            close()
        }
        drawPath(bubblePath, color)
        // Plus sign
        val plusColor = Color(0xFF007BFF)
        drawLine(plusColor, Offset(w * 0.5f, h * 0.3f), Offset(w * 0.5f, h * 0.55f), strokeWidth = w * 0.1f, cap = StrokeCap.Round)
        drawLine(plusColor, Offset(w * 0.375f, h * 0.425f), Offset(w * 0.625f, h * 0.425f), strokeWidth = w * 0.1f, cap = StrokeCap.Round)
    }
}

@Composable
fun SearchIcon(modifier: Modifier = Modifier, color: Color = Color(0xFF9CA3AF), size: Dp = 18.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawCircle(color, w * 0.3f, Offset(w * 0.4f, h * 0.4f), style = Stroke(width = w * 0.1f))
        drawLine(color, Offset(w * 0.62f, h * 0.62f), Offset(w * 0.9f, h * 0.9f), strokeWidth = w * 0.1f, cap = StrokeCap.Round)
    }
}

@Composable
fun TrashIcon(modifier: Modifier = Modifier, color: Color = Color(0xFF9CA3AF), size: Dp = 18.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        // Lid
        drawLine(color, Offset(w * 0.1f, h * 0.25f), Offset(w * 0.9f, h * 0.25f), strokeWidth = w * 0.1f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.35f, h * 0.1f), Offset(w * 0.65f, h * 0.1f), strokeWidth = w * 0.1f, cap = StrokeCap.Round)
        // Body
        val bodyPath = Path().apply {
            moveTo(w * 0.2f, h * 0.3f)
            lineTo(w * 0.25f, h * 0.9f)
            lineTo(w * 0.75f, h * 0.9f)
            lineTo(w * 0.8f, h * 0.3f)
        }
        drawPath(bodyPath, color, style = Stroke(width = w * 0.1f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        // Lines inside
        drawLine(color, Offset(w * 0.4f, h * 0.45f), Offset(w * 0.4f, h * 0.78f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.6f, h * 0.45f), Offset(w * 0.6f, h * 0.78f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
    }
}

@Composable
fun SettingsIcon(modifier: Modifier = Modifier, color: Color = Color(0xFF6B7280), size: Dp = 22.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        // Gear circle
        drawCircle(color, w * 0.18f, Offset(w * 0.5f, h * 0.5f), style = Stroke(width = w * 0.1f))
        // Gear teeth
        val teeth = 8
        for (i in 0 until teeth) {
            val angle = (i * 360f / teeth)
            val rad = Math.toRadians(angle.toDouble())
            val innerR = w * 0.3f
            val outerR = w * 0.45f
            val cx = w * 0.5f
            val cy = h * 0.5f
            val x1 = cx + innerR * Math.cos(rad).toFloat()
            val y1 = cy + innerR * Math.sin(rad).toFloat()
            val x2 = cx + outerR * Math.cos(rad).toFloat()
            val y2 = cy + outerR * Math.sin(rad).toFloat()
            drawLine(color, Offset(x1, y1), Offset(x2, y2), strokeWidth = w * 0.12f, cap = StrokeCap.Round)
        }
    }
}

@Composable
fun ProfileIcon(modifier: Modifier = Modifier, color: Color = Color(0xFF6B7280), size: Dp = 22.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        // Head
        drawCircle(color, w * 0.2f, Offset(w * 0.5f, h * 0.3f), style = Stroke(width = w * 0.1f))
        // Body arc
        val bodyPath = Path().apply {
            moveTo(w * 0.1f, h * 0.95f)
            cubicTo(w * 0.1f, h * 0.65f, w * 0.9f, h * 0.65f, w * 0.9f, h * 0.95f)
        }
        drawPath(bodyPath, color, style = Stroke(width = w * 0.1f, cap = StrokeCap.Round))
    }
}

@Composable
fun HistoryIcon(modifier: Modifier = Modifier, color: Color = Color(0xFF6B7280), size: Dp = 22.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        // Clock circle
        drawCircle(color, w * 0.4f, Offset(w * 0.5f, h * 0.5f), style = Stroke(width = w * 0.1f))
        // Clock hands
        drawLine(color, Offset(w * 0.5f, h * 0.5f), Offset(w * 0.5f, h * 0.25f), strokeWidth = w * 0.1f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.5f, h * 0.5f), Offset(w * 0.7f, h * 0.5f), strokeWidth = w * 0.1f, cap = StrokeCap.Round)
    }
}

@Composable
fun BackIcon(modifier: Modifier = Modifier, color: Color = Color(0xFF1A1A1A), size: Dp = 22.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.6f, h * 0.15f)
            lineTo(w * 0.25f, h * 0.5f)
            lineTo(w * 0.6f, h * 0.85f)
        }
        drawPath(path, color, style = Stroke(width = w * 0.12f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun CloseIcon(modifier: Modifier = Modifier, color: Color = Color(0xFF6B7280), size: Dp = 18.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawLine(color, Offset(w * 0.15f, h * 0.15f), Offset(w * 0.85f, h * 0.85f), strokeWidth = w * 0.12f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.85f, h * 0.15f), Offset(w * 0.15f, h * 0.85f), strokeWidth = w * 0.12f, cap = StrokeCap.Round)
    }
}

@Composable
fun ImageIcon(modifier: Modifier = Modifier, color: Color = Color(0xFF6B7280), size: Dp = 22.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawRoundRect(color, Offset(w * 0.05f, h * 0.1f), Size(w * 0.9f, h * 0.8f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.1f),
            style = Stroke(width = w * 0.1f))
        drawCircle(color, w * 0.1f, Offset(w * 0.3f, h * 0.35f))
        val mountainPath = Path().apply {
            moveTo(w * 0.05f, h * 0.85f)
            lineTo(w * 0.45f, h * 0.45f)
            lineTo(w * 0.65f, h * 0.65f)
            lineTo(w * 0.8f, h * 0.5f)
            lineTo(w * 0.95f, h * 0.85f)
            close()
        }
        drawPath(mountainPath, color.copy(alpha = 0.5f))
    }
}

@Composable
fun CameraIcon(modifier: Modifier = Modifier, color: Color = Color(0xFF6B7280), size: Dp = 22.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        // Camera body
        drawRoundRect(color, Offset(w * 0.05f, h * 0.25f), Size(w * 0.9f, h * 0.6f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.1f),
            style = Stroke(width = w * 0.1f))
        // Lens
        drawCircle(color, w * 0.18f, Offset(w * 0.5f, h * 0.55f), style = Stroke(width = w * 0.1f))
        // Top notch
        val notchPath = Path().apply {
            moveTo(w * 0.3f, h * 0.25f)
            lineTo(w * 0.35f, h * 0.1f)
            lineTo(w * 0.65f, h * 0.1f)
            lineTo(w * 0.7f, h * 0.25f)
        }
        drawPath(notchPath, color, style = Stroke(width = w * 0.1f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun FileIcon(modifier: Modifier = Modifier, color: Color = Color(0xFF6B7280), size: Dp = 22.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val filePath = Path().apply {
            moveTo(w * 0.15f, h * 0.05f)
            lineTo(w * 0.65f, h * 0.05f)
            lineTo(w * 0.9f, h * 0.3f)
            lineTo(w * 0.9f, h * 0.95f)
            lineTo(w * 0.15f, h * 0.95f)
            close()
        }
        drawPath(filePath, color, style = Stroke(width = w * 0.1f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        // Fold
        val foldPath = Path().apply {
            moveTo(w * 0.65f, h * 0.05f)
            lineTo(w * 0.65f, h * 0.3f)
            lineTo(w * 0.9f, h * 0.3f)
        }
        drawPath(foldPath, color, style = Stroke(width = w * 0.1f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        // Lines
        drawLine(color, Offset(w * 0.3f, h * 0.5f), Offset(w * 0.7f, h * 0.5f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.3f, h * 0.65f), Offset(w * 0.7f, h * 0.65f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.3f, h * 0.8f), Offset(w * 0.55f, h * 0.8f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
    }
}

@Composable
fun CheckIcon(modifier: Modifier = Modifier, color: Color = Color(0xFF28A745), size: Dp = 18.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val path = Path().apply {
            moveTo(w * 0.15f, h * 0.5f)
            lineTo(w * 0.4f, h * 0.75f)
            lineTo(w * 0.85f, h * 0.25f)
        }
        drawPath(path, color, style = Stroke(width = w * 0.12f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun EyeIcon(modifier: Modifier = Modifier, color: Color = Color(0xFF6B7280), size: Dp = 18.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val eyePath = Path().apply {
            moveTo(w * 0.05f, h * 0.5f)
            cubicTo(w * 0.25f, h * 0.15f, w * 0.75f, h * 0.15f, w * 0.95f, h * 0.5f)
            cubicTo(w * 0.75f, h * 0.85f, w * 0.25f, h * 0.85f, w * 0.05f, h * 0.5f)
        }
        drawPath(eyePath, color, style = Stroke(width = w * 0.1f, cap = StrokeCap.Round))
        drawCircle(color, w * 0.12f, Offset(w * 0.5f, h * 0.5f))
    }
}

@Composable
fun EyeOffIcon(modifier: Modifier = Modifier, color: Color = Color(0xFF6B7280), size: Dp = 18.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val eyePath = Path().apply {
            moveTo(w * 0.05f, h * 0.5f)
            cubicTo(w * 0.25f, h * 0.15f, w * 0.75f, h * 0.15f, w * 0.95f, h * 0.5f)
            cubicTo(w * 0.75f, h * 0.85f, w * 0.25f, h * 0.85f, w * 0.05f, h * 0.5f)
        }
        drawPath(eyePath, color, style = Stroke(width = w * 0.1f, cap = StrokeCap.Round))
        drawLine(color, Offset(w * 0.1f, h * 0.1f), Offset(w * 0.9f, h * 0.9f), strokeWidth = w * 0.1f, cap = StrokeCap.Round)
    }
}

@Composable
fun NotificationIcon(modifier: Modifier = Modifier, color: Color = Color(0xFF6B7280), size: Dp = 22.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val bellPath = Path().apply {
            moveTo(w * 0.5f, h * 0.05f)
            cubicTo(w * 0.25f, h * 0.05f, w * 0.15f, h * 0.25f, w * 0.15f, h * 0.5f)
            lineTo(w * 0.1f, h * 0.75f)
            lineTo(w * 0.9f, h * 0.75f)
            lineTo(w * 0.85f, h * 0.5f)
            cubicTo(w * 0.85f, h * 0.25f, w * 0.75f, h * 0.05f, w * 0.5f, h * 0.05f)
            close()
        }
        drawPath(bellPath, color, style = Stroke(width = w * 0.1f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(color, Offset(w * 0.1f, h * 0.75f), Offset(w * 0.9f, h * 0.75f), strokeWidth = w * 0.1f, cap = StrokeCap.Round)
        drawLine(color, Offset(w * 0.4f, h * 0.85f), Offset(w * 0.6f, h * 0.85f), strokeWidth = w * 0.1f, cap = StrokeCap.Round)
    }
}

@Composable
fun PaletteIcon(modifier: Modifier = Modifier, color: Color = Color(0xFF6B7280), size: Dp = 22.dp) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        drawCircle(color, w * 0.42f, Offset(w * 0.5f, h * 0.5f), style = Stroke(width = w * 0.1f))
        drawCircle(Color(0xFFFF6B6B), w * 0.07f, Offset(w * 0.3f, h * 0.3f))
        drawCircle(Color(0xFF4ECDC4), w * 0.07f, Offset(w * 0.7f, h * 0.3f))
        drawCircle(Color(0xFF45B7D1), w * 0.07f, Offset(w * 0.3f, h * 0.7f))
        drawCircle(Color(0xFFFFA07A), w * 0.07f, Offset(w * 0.7f, h * 0.7f))
    }
}
