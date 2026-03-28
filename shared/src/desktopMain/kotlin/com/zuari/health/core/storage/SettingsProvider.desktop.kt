package com.zuari.health.core.storage

import com.russhwolf.settings.ObservableSettings
import com.russhwolf.settings.PreferencesSettings
import java.util.prefs.Preferences

actual class SettingsProvider {
    actual fun provide(name: String): ObservableSettings =
        PreferencesSettings(Preferences.userRoot().node(name))
}