package com.zuari.health.core.storage

import com.russhwolf.settings.ObservableSettings

/**
 * Platform-specific provider for [ObservableSettings].
 * Each platform implements this to supply the correct Settings backend
 * without leaking platform types into commonMain.
 *
 * Android requires a Context, all other platforms need no arguments.
 * The expect class has no constructor parameters so commonMain stays clean.
 */
expect class SettingsProvider {
    fun provide(name: String): ObservableSettings
}