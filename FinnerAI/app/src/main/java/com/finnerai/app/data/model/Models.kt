package com.finnerai.app.data.model

import java.util.UUID

// ─── Chat & Message Models ───────────────────────────────────────────────────

enum class MessageRole { USER, ASSISTANT, SYSTEM }

data class AttachedFile(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val mimeType: String,
    val uri: String,
    val size: Long = 0L,
    val base64Content: String? = null
)

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val role: MessageRole,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val attachedFiles: List<AttachedFile> = emptyList(),
    val isLiked: Boolean = false,
    val isDisliked: Boolean = false,
    val isLoading: Boolean = false
)

data class ChatSession(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "Chat Baru",
    val messages: List<ChatMessage> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

// ─── OpenAI API Models ────────────────────────────────────────────────────────

data class OpenAIMessage(
    val role: String,
    val content: Any // String or List<ContentPart>
)

data class ContentPart(
    val type: String, // "text" or "image_url"
    val text: String? = null,
    val image_url: ImageUrl? = null
)

data class ImageUrl(
    val url: String,
    val detail: String = "auto"
)

data class OpenAIRequest(
    val model: String,
    val messages: List<OpenAIMessage>,
    val max_tokens: Int = 4096,
    val temperature: Double = 0.7,
    val stream: Boolean = false
)

data class OpenAIChoice(
    val index: Int,
    val message: OpenAIMessage,
    val finish_reason: String?
)

data class OpenAIUsage(
    val prompt_tokens: Int,
    val completion_tokens: Int,
    val total_tokens: Int
)

data class OpenAIResponse(
    val id: String,
    val `object`: String,
    val created: Long,
    val model: String,
    val choices: List<OpenAIChoice>,
    val usage: OpenAIUsage?
)

data class OpenAIError(
    val error: ErrorDetail
)

data class ErrorDetail(
    val message: String,
    val type: String?,
    val code: String?
)

// ─── Settings Models ──────────────────────────────────────────────────────────

enum class AIModel(val id: String, val displayName: String, val description: String) {
    AUTO("auto", "Auto (Routing Cerdas)", "Pilih model terbaik otomatis"),
    GPT_35_TURBO("gpt-3.5-turbo", "GPT-3.5 Turbo", "Cepat & hemat"),
    GPT_4("gpt-4", "GPT-4", "Cerdas & akurat"),
    GPT_4O("gpt-4o", "GPT-4o", "Multimodal terbaik"),
    GPT_4_TURBO("gpt-4-turbo", "GPT-4 Turbo", "Konteks panjang"),
    GPT_4O_MINI("gpt-4o-mini", "GPT-4o Mini", "Ringan & cepat"),
    GPT_5("gpt-5", "GPT-5", "Generasi terbaru"),
    GPT_5_THINKING("gpt-5-thinking", "GPT-5 Thinking", "Penalaran mendalam"),
    GPT_5_1("gpt-5.1", "GPT-5.1", "Versi terbaru")
}

enum class TextStyle(val displayName: String) {
    NORMAL("Normal"),
    BOLD("Tebal"),
    LIGHT("Tipis"),
    ITALIC("Miring")
}

enum class TextSize(val displayName: String, val sp: Float) {
    SMALL("Kecil", 13f),
    MEDIUM("Sedang", 15f),
    LARGE("Besar", 17f),
    XLARGE("Sangat Besar", 19f)
}

enum class AppLanguage(val displayName: String, val code: String) {
    INDONESIAN("Bahasa Indonesia", "id"),
    ENGLISH("English", "en"),
    JAPANESE("日本語", "ja"),
    ARABIC("العربية", "ar")
}

enum class AppTheme(val displayName: String) {
    LIGHT("Terang"),
    DARK("Gelap"),
    SYSTEM("Ikuti Sistem"),
    CUSTOM("Kustom")
}

data class AppSettings(
    val apiKey: String = "",
    val selectedModel: AIModel = AIModel.AUTO,
    val textStyle: TextStyle = TextStyle.NORMAL,
    val textSize: TextSize = TextSize.MEDIUM,
    val language: AppLanguage = AppLanguage.INDONESIAN,
    val theme: AppTheme = AppTheme.LIGHT,
    val customPrimaryColor: String = "#007BFF",
    val customFontFamily: String = "Inter",
    val notificationsEnabled: Boolean = true,
    val notifyNewMessages: Boolean = true,
    val notifyUpdates: Boolean = false,
    val userName: String = "",
    val userEmail: String = "",
    val userAvatarUri: String = ""
)

// ─── UI State Models ──────────────────────────────────────────────────────────

sealed class ChatUiState {
    object Welcome : ChatUiState()
    object Loading : ChatUiState()
    data class Active(val session: ChatSession) : ChatUiState()
    data class Error(val message: String) : ChatUiState()
}

data class UploadProgress(
    val fileId: String,
    val progress: Float,
    val isComplete: Boolean = false
)

// ─── Smart Routing ────────────────────────────────────────────────────────────

object ModelRouter {
    fun selectModel(userMessage: String, preferredModel: AIModel): String {
        if (preferredModel != AIModel.AUTO) return preferredModel.id

        val lower = userMessage.lowercase()
        return when {
            // Vision / image tasks
            lower.contains("gambar") || lower.contains("image") ||
            lower.contains("foto") || lower.contains("lihat") ||
            lower.contains("analisis gambar") -> AIModel.GPT_4O.id

            // Complex reasoning / math / code
            lower.contains("kode") || lower.contains("code") ||
            lower.contains("program") || lower.contains("debug") ||
            lower.contains("algoritma") || lower.contains("matematika") ||
            lower.contains("rumus") || lower.contains("analisis mendalam") ||
            lower.contains("jelaskan secara detail") -> AIModel.GPT_4_TURBO.id

            // Creative writing
            lower.contains("tulis") || lower.contains("cerita") ||
            lower.contains("puisi") || lower.contains("kreatif") ||
            lower.contains("essay") -> AIModel.GPT_4O.id

            // Simple / quick questions
            lower.length < 100 && !lower.contains("?") -> AIModel.GPT_4O_MINI.id

            // Default
            else -> AIModel.GPT_4O.id
        }
    }
}
