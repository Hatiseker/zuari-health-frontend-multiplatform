package com.zuari.health.core.storage

import android.content.Context
import com.russhwolf.settings.ObservableSettings
import com.russhwolf.settings.SharedPreferencesSettings

actual class SettingsProvider(private val context: Context) {
    actual fun provide(name: String): ObservableSettings =
        SharedPreferencesSettings(context.getSharedPreferences(name, Context.MODE_PRIVATE))
}