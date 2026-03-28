package com.zuari.health.core.storage

import com.russhwolf.settings.ExperimentalSettingsApi
import com.zuari.health.core.BuildConfig
import com.russhwolf.settings.coroutines.FlowSettings
import com.russhwolf.settings.coroutines.toFlowSettings
import kotlinx.coroutines.flow.Flow

/**
 * Persistent key-value storage backed by multiplatform-settings.
 * Constructed via [SettingsProvider] so platform-specific wiring
 * (e.g. Android Context) never leaks into commonMain.
 *
 * For complex/relational data use AppDatabase (SQLDelight).
 *
 * ⚠️ WASM: [SettingsProvider.provide] throws on WASM — use [WasmAppSettings]
 * via [SettingsProvider.provideWasm] in your WASM Koin module instead.
 */
@OptIn(ExperimentalSettingsApi::class)
class AppSettings(provider: SettingsProvider, name: String = "app_prefs") {

    private val flowSettings: FlowSettings = provider.provide(name).toFlowSettings()

    // ─── Token / Auth ────────────────────────────────────────────────────────────

    suspend fun setAccessToken(token: String) =
        flowSettings.putString(KEY_ACCESS_TOKEN, token)

    suspend fun getAccessToken(): String =
        flowSettings.getString(KEY_ACCESS_TOKEN, "")

    fun accessTokenFlow(): Flow<String> =
        flowSettings.getStringFlow(KEY_ACCESS_TOKEN, "")

    suspend fun setRefreshToken(token: String) =
        flowSettings.putString(KEY_REFRESH_TOKEN, token)

    suspend fun getRefreshToken(): String =
        flowSettings.getString(KEY_REFRESH_TOKEN, "")

    // ─── User Prefs ──────────────────────────────────────────────────────────────

    suspend fun setUserId(id: String) =
        flowSettings.putString(KEY_USER_ID, id)

    suspend fun getUserId(): String =
        flowSettings.getString(KEY_USER_ID, "")

    suspend fun setDarkMode(enabled: Boolean) =
        flowSettings.putBoolean(KEY_DARK_MODE, enabled)

    suspend fun isDarkMode(): Boolean =
        flowSettings.getBoolean(KEY_DARK_MODE, false)

    fun darkModeFlow(): Flow<Boolean> =
        flowSettings.getBooleanFlow(KEY_DARK_MODE, false)

    suspend fun setOnboardingCompleted(completed: Boolean) =
        flowSettings.putBoolean(KEY_ONBOARDING_DONE, completed)

    suspend fun isOnboardingCompleted(): Boolean =
        flowSettings.getBoolean(KEY_ONBOARDING_DONE, false)

    // ─── Misc ────────────────────────────────────────────────────────────────────

    suspend fun setLanguage(code: String) =
        flowSettings.putString(KEY_LANGUAGE, code)

    suspend fun getLanguage(): String =
        flowSettings.getString(KEY_LANGUAGE, "en")

    // ─── API Config ──────────────────────────────────────────────────────────────

    suspend fun setApiBaseUrl(url: String) =
        flowSettings.putString(KEY_API_URL, url)

    suspend fun getApiBaseUrl(): String =
        flowSettings.getString(KEY_API_URL, DEFAULT_API_URL)

    fun apiBaseUrlFlow(): Flow<String> =
        flowSettings.getStringFlow(KEY_API_URL, DEFAULT_API_URL)

    suspend fun clearAll() = flowSettings.clear()

    companion object {
        private const val KEY_ACCESS_TOKEN    = "access_token"
        private const val KEY_REFRESH_TOKEN   = "refresh_token"
        private const val KEY_USER_ID         = "user_id"
        private const val KEY_DARK_MODE       = "dark_mode"
        private const val KEY_ONBOARDING_DONE = "onboarding_done"
        private const val KEY_LANGUAGE        = "language"
        private const val KEY_API_URL         = "api_base_url"
        const val DEFAULT_API_URL             = BuildConfig.API_BASE_URL
    }
}