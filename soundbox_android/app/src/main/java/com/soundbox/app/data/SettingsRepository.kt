package com.soundbox.app.data

import android.content.Context

class SettingsRepository(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isSoundboxEnabled(): Boolean = prefs.getBoolean(KEY_ENABLE_SOUNDBOX, false)

    fun setSoundboxEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ENABLE_SOUNDBOX, enabled).apply()
    }

    fun isLoudModeEnabled(): Boolean = prefs.getBoolean(KEY_ENABLE_LOUD_MODE, true)

    fun setLoudModeEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ENABLE_LOUD_MODE, enabled).apply()
    }

    fun getLanguage(): String = prefs.getString(KEY_LANGUAGE, LANGUAGE_ENGLISH) ?: LANGUAGE_ENGLISH

    fun setLanguage(language: String) {
        prefs.edit().putString(KEY_LANGUAGE, language).apply()
    }

    fun getBackendUrl(): String = prefs.getString(KEY_BACKEND_URL, DEFAULT_BACKEND_URL) ?: DEFAULT_BACKEND_URL

    fun setBackendUrl(rawUrl: String) {
        prefs.edit().putString(KEY_BACKEND_URL, normalizeBaseUrl(rawUrl)).apply()
    }

    fun getApiKey(): String = prefs.getString(KEY_API_KEY, DEFAULT_API_KEY) ?: DEFAULT_API_KEY

    fun setApiKey(apiKey: String) {
        prefs.edit().putString(KEY_API_KEY, apiKey.trim()).apply()
    }

    fun hasServerConfiguration(): Boolean {
        return getBackendUrl().isNotBlank() && getApiKey().isNotBlank()
    }

    private fun normalizeBaseUrl(rawUrl: String): String {
        val trimmed = rawUrl.trim()
        if (trimmed.isBlank()) {
            return DEFAULT_BACKEND_URL
        }

        val withScheme = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "http://$trimmed"
        }

        return if (withScheme.endsWith("/")) withScheme else "$withScheme/"
    }

    companion object {
        const val LANGUAGE_ENGLISH = "en"
        const val LANGUAGE_HINDI = "hi"

        private const val PREFS_NAME = "soundbox_settings"
        private const val KEY_ENABLE_SOUNDBOX = "enable_soundbox"
        private const val KEY_ENABLE_LOUD_MODE = "enable_loud_mode"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_BACKEND_URL = "backend_url"
        private const val KEY_API_KEY = "api_key"

        private const val DEFAULT_BACKEND_URL = "http://10.0.2.2:8000/"
        private const val DEFAULT_API_KEY = "sk_soundbox_secure_123456"
    }
}
