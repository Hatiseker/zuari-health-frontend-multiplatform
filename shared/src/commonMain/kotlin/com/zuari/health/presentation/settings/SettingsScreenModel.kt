package com.zuari.health.presentation.settings

import com.zuari.health.core.storage.AppSettings
import com.zuari.health.presentation.mvi.BaseMVIScreenModel
import kotlinx.coroutines.launch
import cafe.adriel.voyager.core.model.screenModelScope

class SettingsScreenModel(
    private val appSettings: AppSettings
) : BaseMVIScreenModel<SettingsState, SettingsIntent, SettingsEffect>(
    initialState = SettingsState()
) {

    init {
        dispatch(SettingsIntent.Load)
    }

    override fun handleIntent(intent: SettingsIntent) {
        when (intent) {
            SettingsIntent.Load -> load()
            is SettingsIntent.ApiUrlChanged -> updateState { copy(apiBaseUrl = intent.url) }
            is SettingsIntent.DarkModeChanged -> updateState { copy(isDarkMode = intent.enabled) }
            SettingsIntent.Save -> save()
        }
    }

    private fun load() {
        screenModelScope.launch {
            val url = appSettings.getApiBaseUrl()
            val dark = appSettings.isDarkMode()
            updateState { copy(apiBaseUrl = url, isDarkMode = dark) }
        }
    }

    private fun save() {
        val s = state.value
        updateState { copy(isSaving = true) }
        screenModelScope.launch {
            appSettings.setApiBaseUrl(s.apiBaseUrl.ifBlank { AppSettings.DEFAULT_API_URL })
            appSettings.setDarkMode(s.isDarkMode)
            updateState { copy(isSaving = false) }
            sendEffect(SettingsEffect.ShowToast("Settings saved"))
        }
    }
}
