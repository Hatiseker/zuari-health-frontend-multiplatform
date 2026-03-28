package com.zuari.health.core.storage

import com.russhwolf.settings.ExperimentalSettingsApi
import com.russhwolf.settings.coroutines.SuspendSettings

/**
 * WASM-safe AppSettings using suspend-only API (no Flow observation).
 * Mirrors [AppSettings] API exactly but without Flow variants, since
 * [StorageSettings] (localStorage) does not support change listeners.
 *
 * Constructed via [SettingsProvider.provideWasm].
 */
@OptIn(ExperimentalSettingsApi::class)
class WasmAppSettings(private val settings: SuspendSettings) {

    // ─── Token / Auth ────────────────────────────────────────────────────────────

    suspend fun setAccessToken(token: String) =
        settings.putString(KEY_ACCESS_TOKEN, token)

    suspend fun getAccessToken(): String =
        settings.getString(KEY_ACCESS_TOKEN, "")

    suspend fun setRefreshToken(token: String) =
        settings.putString(KEY_REFRESH_TOKEN, token)

    suspend fun getRefreshToken(): String =
        settings.getString(KEY_REFRESH_TOKEN, "")

    // ─── User Prefs ──────────────────────────────────────────────────────────────

    suspend fun setUserId(id: String) =
        settings.putString(KEY_USER_ID, id)

    suspend fun getUserId(): String =
        settings.getString(KEY_USER_ID, "")

    suspend fun setDarkMode(enabled: Boolean) =
        settings.putBoolean(KEY_DARK_MODE, enabled)

    suspend fun isDarkMode(): Boolean =
        settings.getBoolean(KEY_DARK_MODE, false)

    suspend fun setOnboardingCompleted(completed: Boolean) =
        settings.putBoolean(KEY_ONBOARDING_DONE, completed)

    suspend fun isOnboardingCompleted(): Boolean =
        settings.getBoolean(KEY_ONBOARDING_DONE, false)

    // ─── Misc ────────────────────────────────────────────────────────────────────

    suspend fun setLanguage(code: String) =
        settings.putString(KEY_LANGUAGE, code)

    suspend fun getLanguage(): String =
        settings.getString(KEY_LANGUAGE, "en")

    suspend fun clearAll() = settings.clear()

    companion object {
        private const val KEY_ACCESS_TOKEN    = "access_token"
        private const val KEY_REFRESH_TOKEN   = "refresh_token"
        private const val KEY_USER_ID         = "user_id"
        private const val KEY_DARK_MODE       = "dark_mode"
        private const val KEY_ONBOARDING_DONE = "onboarding_done"
        private const val KEY_LANGUAGE        = "language"
    }
}