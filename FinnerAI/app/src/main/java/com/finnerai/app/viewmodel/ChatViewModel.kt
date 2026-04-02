package com.finnerai.app.viewmodel

import android.app.Application
import android.content.Context
import android.net.Uri
import android.util.Base64
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.finnerai.app.data.model.*
import com.finnerai.app.data.repository.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.InputStream
import java.util.UUID

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val chatRepository = ChatRepository(application)
    private val openAIRepository = OpenAIRepository()
    val settingsRepository = SettingsRepository(application)

    // ─── State Flows ──────────────────────────────────────────────────────────

    private val _currentSession = MutableStateFlow<ChatSession?>(null)
    val currentSession: StateFlow<ChatSession?> = _currentSession.asStateFlow()

    private val _allSessions = MutableStateFlow<List<ChatSession>>(emptyList())
    val allSessions: StateFlow<List<ChatSession>> = _allSessions.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _pendingFiles = MutableStateFlow<List<AttachedFile>>(emptyList())
    val pendingFiles: StateFlow<List<AttachedFile>> = _pendingFiles.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _filteredSessions = MutableStateFlow<List<ChatSession>>(emptyList())
    val filteredSessions: StateFlow<List<ChatSession>> = _filteredSessions.asStateFlow()

    val settings: StateFlow<AppSettings> = settingsRepository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    // ─── Suggestions ──────────────────────────────────────────────────────────

    private val _suggestions = MutableStateFlow<List<String>>(emptyList())
    val suggestions: StateFlow<List<String>> = _suggestions.asStateFlow()

    init {
        loadSessions()
        observeSearch()
        generateInitialSuggestions()
    }

    private fun loadSessions() {
        val sessions = chatRepository.getAllSessions()
        _allSessions.value = sessions
        _filteredSessions.value = sessions

        val activeId = chatRepository.getActiveSessionId()
        if (activeId != null) {
            _currentSession.value = sessions.find { it.id == activeId }
        }
    }

    private fun observeSearch() {
        viewModelScope.launch {
            _searchQuery.debounce(300).collect { query ->
                _filteredSessions.value = chatRepository.searchSessions(query)
            }
        }
    }

    private fun generateInitialSuggestions() {
        val sessions = chatRepository.getAllSessions()
        val suggestions = if (sessions.isEmpty()) {
            listOf(
                "Apa itu kecerdasan buatan?",
                "Bantu saya menulis email profesional",
                "Jelaskan cara kerja machine learning",
                "Buatkan rencana belajar pemrograman"
            )
        } else {
            generateSmartSuggestions(sessions)
        }
        _suggestions.value = suggestions
    }

    private fun generateSmartSuggestions(sessions: List<ChatSession>): List<String> {
        val recentMessages = sessions.take(3).flatMap { it.messages }
            .filter { it.role == MessageRole.USER }
            .takeLast(10)

        val topics = mutableSetOf<String>()
        for (msg in recentMessages) {
            val lower = msg.content.lowercase()
            when {
                lower.contains("kode") || lower.contains("program") -> topics.add("code")
                lower.contains("tulis") || lower.contains("cerita") -> topics.add("writing")
                lower.contains("belajar") || lower.contains("pelajar") -> topics.add("learning")
                lower.contains("bisnis") || lower.contains("kerja") -> topics.add("business")
            }
        }

        return buildList {
            if ("code" in topics) add("Debug kode yang sedang saya kerjakan")
            if ("writing" in topics) add("Bantu saya menyempurnakan tulisan ini")
            if ("learning" in topics) add("Buat ringkasan materi yang mudah dipahami")
            if ("business" in topics) add("Analisis strategi bisnis saya")
            add("Apa yang bisa kamu bantu hari ini?")
            add("Jelaskan konsep ini dengan sederhana")
        }.take(4)
    }

    // ─── Chat Actions ─────────────────────────────────────────────────────────

    fun startNewChat() {
        _currentSession.value = null
        _pendingFiles.value = emptyList()
        chatRepository.setActiveSessionId(null)
        generateInitialSuggestions()
    }

    fun selectSession(session: ChatSession) {
        _currentSession.value = session
        chatRepository.setActiveSessionId(session.id)
        updateSuggestionsForSession(session)
    }

    private fun updateSuggestionsForSession(session: ChatSession) {
        val lastMessages = session.messages.takeLast(5)
        val suggestions = mutableListOf<String>()

        val lastUserMsg = lastMessages.lastOrNull { it.role == MessageRole.USER }
        if (lastUserMsg != null) {
            val lower = lastUserMsg.content.lowercase()
            when {
                lower.contains("kode") -> {
                    suggestions.add("Optimasi kode tersebut")
                    suggestions.add("Tambahkan error handling")
                }
                lower.contains("tulis") -> {
                    suggestions.add("Perbaiki gaya penulisan")
                    suggestions.add("Buat versi yang lebih formal")
                }
                else -> {
                    suggestions.add("Jelaskan lebih detail")
                    suggestions.add("Berikan contoh konkret")
                }
            }
        }
        suggestions.add("Mulai topik baru")
        _suggestions.value = suggestions.take(4)
    }

    fun sendMessage(content: String) {
        if (content.isBlank() && _pendingFiles.value.isEmpty()) return

        val currentSettings = settings.value
        if (currentSettings.apiKey.isBlank()) {
            _errorMessage.value = "API Key belum diatur. Silakan masuk ke Pengaturan untuk menambahkan API Key."
            return
        }

        viewModelScope.launch {
            val files = _pendingFiles.value.toList()
            _pendingFiles.value = emptyList()

            // Create or get session
            var session = _currentSession.value
            val isNewSession = session == null

            val userMessage = ChatMessage(
                role = MessageRole.USER,
                content = content,
                attachedFiles = files
            )

            if (session == null) {
                session = ChatSession(
                    title = chatRepository.generateTitle(content),
                    messages = listOf(userMessage)
                )
            } else {
                session = session.copy(
                    messages = session.messages + userMessage,
                    updatedAt = System.currentTimeMillis()
                )
            }

            // Add loading message
            val loadingMessage = ChatMessage(
                role = MessageRole.ASSISTANT,
                content = "",
                isLoading = true
            )
            session = session.copy(messages = session.messages + loadingMessage)
            _currentSession.value = session
            _isLoading.value = true

            // Save session
            chatRepository.saveSession(session)
            chatRepository.setActiveSessionId(session.id)

            // Select model
            val modelId = ModelRouter.selectModel(content, currentSettings.selectedModel)

            // Call API
            val result = openAIRepository.sendMessage(
                apiKey = currentSettings.apiKey,
                model = modelId,
                messages = session.messages.filter { !it.isLoading },
                attachedFiles = files
            )

            // Remove loading, add response
            val messagesWithoutLoading = session.messages.filter { !it.isLoading }

            session = when (result) {
                is ApiResult.Success -> {
                    val aiMessage = ChatMessage(
                        role = MessageRole.ASSISTANT,
                        content = result.data
                    )
                    session.copy(
                        messages = messagesWithoutLoading + aiMessage,
                        updatedAt = System.currentTimeMillis()
                    )
                }
                is ApiResult.Error -> {
                    val errorMsg = when (result.code) {
                        401 -> "API Key tidak valid. Periksa kembali API Key Anda di Pengaturan."
                        429 -> "Batas penggunaan API tercapai. Coba lagi beberapa saat."
                        500, 503 -> "Server OpenAI sedang bermasalah. Coba lagi nanti."
                        else -> "Terjadi kesalahan: ${result.message}"
                    }
                    val errorMessage = ChatMessage(
                        role = MessageRole.ASSISTANT,
                        content = errorMsg
                    )
                    session.copy(
                        messages = messagesWithoutLoading + errorMessage,
                        updatedAt = System.currentTimeMillis()
                    )
                }
            }

            _currentSession.value = session
            _isLoading.value = false
            chatRepository.saveSession(session)

            // Refresh sessions list
            val updatedSessions = chatRepository.getAllSessions()
            _allSessions.value = updatedSessions
            _filteredSessions.value = if (_searchQuery.value.isBlank()) updatedSessions
            else chatRepository.searchSessions(_searchQuery.value)

            if (isNewSession) {
                updateSuggestionsForSession(session)
            }
        }
    }

    fun regenerateLastResponse() {
        val session = _currentSession.value ?: return
        val messages = session.messages.toMutableList()

        // Remove last AI message
        val lastAiIndex = messages.indexOfLast { it.role == MessageRole.ASSISTANT }
        if (lastAiIndex < 0) return
        messages.removeAt(lastAiIndex)

        val lastUserMsg = messages.lastOrNull { it.role == MessageRole.USER } ?: return
        val updatedSession = session.copy(messages = messages)
        _currentSession.value = updatedSession

        sendMessage(lastUserMsg.content)
    }

    fun toggleLike(messageId: String) {
        val session = _currentSession.value ?: return
        val messages = session.messages.map { msg ->
            if (msg.id == messageId) {
                msg.copy(isLiked = !msg.isLiked, isDisliked = false)
            } else msg
        }
        val updated = session.copy(messages = messages)
        _currentSession.value = updated
        chatRepository.saveSession(updated)
    }

    fun toggleDislike(messageId: String) {
        val session = _currentSession.value ?: return
        val messages = session.messages.map { msg ->
            if (msg.id == messageId) {
                msg.copy(isDisliked = !msg.isDisliked, isLiked = false)
            } else msg
        }
        val updated = session.copy(messages = messages)
        _currentSession.value = updated
        chatRepository.saveSession(updated)
    }

    fun deleteSession(sessionId: String) {
        chatRepository.deleteSession(sessionId)
        if (_currentSession.value?.id == sessionId) {
            startNewChat()
        }
        val updatedSessions = chatRepository.getAllSessions()
        _allSessions.value = updatedSessions
        _filteredSessions.value = updatedSessions
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun clearError() {
        _errorMessage.value = null
    }

    // ─── File Handling ────────────────────────────────────────────────────────

    fun addFile(context: Context, uri: Uri, mimeType: String, name: String) {
        viewModelScope.launch {
            try {
                val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
                val bytes = inputStream?.readBytes()
                inputStream?.close()

                val base64 = if (bytes != null && mimeType.startsWith("image/")) {
                    Base64.encodeToString(bytes, Base64.NO_WRAP)
                } else null

                val file = AttachedFile(
                    id = UUID.randomUUID().toString(),
                    name = name,
                    mimeType = mimeType,
                    uri = uri.toString(),
                    size = bytes?.size?.toLong() ?: 0L,
                    base64Content = base64
                )
                _pendingFiles.value = _pendingFiles.value + file
            } catch (e: Exception) {
                _errorMessage.value = "Gagal memuat file: ${e.message}"
            }
        }
    }

    fun removeFile(fileId: String) {
        _pendingFiles.value = _pendingFiles.value.filter { it.id != fileId }
    }

    // ─── Settings ─────────────────────────────────────────────────────────────

    fun saveSettings(settings: AppSettings) {
        viewModelScope.launch {
            settingsRepository.saveSettings(settings)
        }
    }

    fun saveApiKey(apiKey: String) {
        viewModelScope.launch {
            settingsRepository.saveApiKey(apiKey)
        }
    }
}
