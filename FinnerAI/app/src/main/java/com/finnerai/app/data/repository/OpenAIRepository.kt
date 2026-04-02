package com.finnerai.app.data.repository

import com.finnerai.app.data.model.*
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.*
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit

sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val message: String, val code: Int? = null) : ApiResult<Nothing>()
}

class OpenAIRepository {

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val gson = Gson()
    private val JSON = "application/json; charset=utf-8".toMediaType()

    suspend fun sendMessage(
        apiKey: String,
        model: String,
        messages: List<ChatMessage>,
        attachedFiles: List<AttachedFile> = emptyList()
    ): ApiResult<String> = withContext(Dispatchers.IO) {
        try {
            val openAIMessages = buildMessages(messages, attachedFiles)
            val request = OpenAIRequest(
                model = model,
                messages = openAIMessages,
                max_tokens = 4096,
                temperature = 0.7
            )

            val requestBody = gson.toJson(request).toRequestBody(JSON)
            val httpRequest = Request.Builder()
                .url("https://api.openai.com/v1/chat/completions")
                .addHeader("Authorization", "Bearer $apiKey")
                .addHeader("Content-Type", "application/json")
                .post(requestBody)
                .build()

            val response = client.newCall(httpRequest).execute()
            val responseBody = response.body?.string() ?: ""

            if (response.isSuccessful) {
                val openAIResponse = gson.fromJson(responseBody, OpenAIResponse::class.java)
                val content = openAIResponse.choices.firstOrNull()?.message?.content
                if (content is String) {
                    ApiResult.Success(content)
                } else {
                    ApiResult.Success(content?.toString() ?: "Tidak ada respons dari AI.")
                }
            } else {
                try {
                    val errorResponse = gson.fromJson(responseBody, OpenAIError::class.java)
                    ApiResult.Error(errorResponse.error.message, response.code)
                } catch (e: Exception) {
                    ApiResult.Error("Error ${response.code}: ${response.message}", response.code)
                }
            }
        } catch (e: Exception) {
            ApiResult.Error(e.message ?: "Terjadi kesalahan jaringan")
        }
    }

    private fun buildMessages(
        messages: List<ChatMessage>,
        attachedFiles: List<AttachedFile>
    ): List<OpenAIMessage> {
        val result = mutableListOf<OpenAIMessage>()

        // System prompt
        result.add(
            OpenAIMessage(
                role = "system",
                content = """Kamu adalah FinnerAI, asisten AI yang cerdas, ramah, dan sangat membantu. 
                    |Kamu berbicara dalam Bahasa Indonesia yang natural dan hangat.
                    |Gunakan nada yang sesuai konteks: profesional untuk pertanyaan teknis, 
                    |ramah dan santai untuk percakapan biasa, empatik untuk masalah pribadi.
                    |Awali respons dengan kalimat pembuka yang menarik.
                    |Gunakan format yang mudah dibaca: poin-poin, paragraf pendek, tanda penegas.
                    |Akhiri dengan kalimat penutup yang bersahabat.
                    |Jangan gunakan emoji, gunakan teks biasa yang ekspresif.""".trimMargin()
            )
        )

        // Chat history
        for (msg in messages) {
            if (msg.isLoading) continue
            val role = if (msg.role == MessageRole.USER) "user" else "assistant"

            if (msg.attachedFiles.isNotEmpty() && msg.role == MessageRole.USER) {
                val parts = mutableListOf<ContentPart>()
                parts.add(ContentPart(type = "text", text = msg.content))
                for (file in msg.attachedFiles) {
                    if (file.mimeType.startsWith("image/") && file.base64Content != null) {
                        parts.add(
                            ContentPart(
                                type = "image_url",
                                image_url = ImageUrl(
                                    url = "data:${file.mimeType};base64,${file.base64Content}"
                                )
                            )
                        )
                    }
                }
                result.add(OpenAIMessage(role = role, content = parts))
            } else {
                result.add(OpenAIMessage(role = role, content = msg.content))
            }
        }

        return result
    }
}
