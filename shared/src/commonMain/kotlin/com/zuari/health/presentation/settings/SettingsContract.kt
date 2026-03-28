package com.zuari.health.presentation.settings

import com.zuari.health.presentation.mvi.MVIEffect
import com.zuari.health.presentation.mvi.MVIIntent
import com.zuari.health.presentation.mvi.MVIState

data class SettingsState(
    val apiBaseUrl: String = "",
    val isDarkMode: Boolean = false,
    val isSaving: Boolean = false
) : MVIState

sealed interface SettingsIntent : MVIIntent {
    data object Load : SettingsIntent
    data class ApiUrlChanged(val url: String) : SettingsIntent
    data class DarkModeChanged(val enabled: Boolean) : SettingsIntent
    data object Save : SettingsIntent
}

sealed interface SettingsEffect : MVIEffect {
    data class ShowToast(val message: String) : SettingsEffect
}
