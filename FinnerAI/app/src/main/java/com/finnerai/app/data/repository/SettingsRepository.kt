package com.finnerai.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.finnerai.app.data.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "finnerai_settings")

class SettingsRepository(private val context: Context) {

    companion object {
        val API_KEY = stringPreferencesKey("api_key")
        val SELECTED_MODEL = stringPreferencesKey("selected_model")
        val TEXT_STYLE = stringPreferencesKey("text_style")
        val TEXT_SIZE = stringPreferencesKey("text_size")
        val LANGUAGE = stringPreferencesKey("language")
        val THEME = stringPreferencesKey("theme")
        val CUSTOM_PRIMARY_COLOR = stringPreferencesKey("custom_primary_color")
        val CUSTOM_FONT_FAMILY = stringPreferencesKey("custom_font_family")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val NOTIFY_NEW_MESSAGES = booleanPreferencesKey("notify_new_messages")
        val NOTIFY_UPDATES = booleanPreferencesKey("notify_updates")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_AVATAR_URI = stringPreferencesKey("user_avatar_uri")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences())
            else throw exception
        }
        .map { preferences ->
            AppSettings(
                apiKey = preferences[API_KEY] ?: "",
                selectedModel = AIModel.values().find {
                    it.name == (preferences[SELECTED_MODEL] ?: "")
                } ?: AIModel.AUTO,
                textStyle = TextStyle.values().find {
                    it.name == (preferences[TEXT_STYLE] ?: "")
                } ?: TextStyle.NORMAL,
                textSize = TextSize.values().find {
                    it.name == (preferences[TEXT_SIZE] ?: "")
                } ?: TextSize.MEDIUM,
                language = AppLanguage.values().find {
                    it.name == (preferences[LANGUAGE] ?: "")
                } ?: AppLanguage.INDONESIAN,
                theme = AppTheme.values().find {
                    it.name == (preferences[THEME] ?: "")
                } ?: AppTheme.LIGHT,
                customPrimaryColor = preferences[CUSTOM_PRIMARY_COLOR] ?: "#007BFF",
                customFontFamily = preferences[CUSTOM_FONT_FAMILY] ?: "Inter",
                notificationsEnabled = preferences[NOTIFICATIONS_ENABLED] ?: true,
                notifyNewMessages = preferences[NOTIFY_NEW_MESSAGES] ?: true,
                notifyUpdates = preferences[NOTIFY_UPDATES] ?: false,
                userName = preferences[USER_NAME] ?: "",
                userEmail = preferences[USER_EMAIL] ?: "",
                userAvatarUri = preferences[USER_AVATAR_URI] ?: ""
            )
        }

    suspend fun saveSettings(settings: AppSettings) {
        context.dataStore.edit { preferences ->
            preferences[API_KEY] = settings.apiKey
            preferences[SELECTED_MODEL] = settings.selectedModel.name
            preferences[TEXT_STYLE] = settings.textStyle.name
            preferences[TEXT_SIZE] = settings.textSize.name
            preferences[LANGUAGE] = settings.language.name
            preferences[THEME] = settings.theme.name
            preferences[CUSTOM_PRIMARY_COLOR] = settings.customPrimaryColor
            preferences[CUSTOM_FONT_FAMILY] = settings.customFontFamily
            preferences[NOTIFICATIONS_ENABLED] = settings.notificationsEnabled
            preferences[NOTIFY_NEW_MESSAGES] = settings.notifyNewMessages
            preferences[NOTIFY_UPDATES] = settings.notifyUpdates
            preferences[USER_NAME] = settings.userName
            preferences[USER_EMAIL] = settings.userEmail
            preferences[USER_AVATAR_URI] = settings.userAvatarUri
        }
    }

    suspend fun saveApiKey(apiKey: String) {
        context.dataStore.edit { preferences ->
            preferences[API_KEY] = apiKey
        }
    }
}
