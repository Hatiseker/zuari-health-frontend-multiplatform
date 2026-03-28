package com.zuari.health.core.di

/**
 * Called from Swift iOSApp.init() to bootstrap Koin.
 * Delegates to the common [initKoin] which wires commonModules + platformModule().
 * platformModule() for iOS provides both SettingsProvider and DatabaseDriverFactory.
 */
class KoinInitializer {
    fun init() {
        initKoin()
    }
}
