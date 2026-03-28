package com.zuari.health.core.storage

import com.russhwolf.settings.NSUserDefaultsSettings
import com.russhwolf.settings.ObservableSettings
import platform.Foundation.NSUserDefaults

actual class SettingsProvider {
    actual fun provide(name: String): ObservableSettings =
        NSUserDefaultsSettings(NSUserDefaults(suiteName = name))
}