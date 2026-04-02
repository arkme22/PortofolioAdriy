package com.finnerai.app.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.finnerai.app.data.model.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class ChatRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("finnerai_chats", Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val KEY_SESSIONS = "chat_sessions"
        private const val KEY_ACTIVE_SESSION = "active_session_id"
    }

    fun getAllSessions(): List<ChatSession> {
        val json = prefs.getString(KEY_SESSIONS, null) ?: return emptyList()
        return try {
            val type = object : TypeToken<List<ChatSession>>() {}.type
            gson.fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun saveSession(session: ChatSession) {
        val sessions = getAllSessions().toMutableList()
        val index = sessions.indexOfFirst { it.id == session.id }
        if (index >= 0) {
            sessions[index] = session
        } else {
            sessions.add(0, session)
        }
        prefs.edit().putString(KEY_SESSIONS, gson.toJson(sessions)).apply()
    }

    fun deleteSession(sessionId: String) {
        val sessions = getAllSessions().filter { it.id != sessionId }
        prefs.edit().putString(KEY_SESSIONS, gson.toJson(sessions)).apply()
    }

    fun getActiveSessionId(): String? = prefs.getString(KEY_ACTIVE_SESSION, null)

    fun setActiveSessionId(sessionId: String?) {
        if (sessionId == null) {
            prefs.edit().remove(KEY_ACTIVE_SESSION).apply()
        } else {
            prefs.edit().putString(KEY_ACTIVE_SESSION, sessionId).apply()
        }
    }

    fun searchSessions(query: String): List<ChatSession> {
        if (query.isBlank()) return getAllSessions()
        val lower = query.lowercase()
        return getAllSessions().filter { session ->
            session.title.lowercase().contains(lower) ||
            session.messages.any { msg ->
                msg.content.lowercase().contains(lower)
            }
        }
    }

    fun generateTitle(firstMessage: String): String {
        return if (firstMessage.length > 40) {
            firstMessage.take(40) + "..."
        } else {
            firstMessage
        }
    }
}
