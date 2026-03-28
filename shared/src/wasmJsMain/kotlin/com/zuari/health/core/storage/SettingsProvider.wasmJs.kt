package com.zuari.health.core.storage

import com.russhwolf.settings.ExperimentalSettingsApi
import com.russhwolf.settings.ExperimentalSettingsImplementation
import com.russhwolf.settings.ObservableSettings
import com.russhwolf.settings.StorageSettings
import com.russhwolf.settings.coroutines.SuspendSettings
import com.russhwolf.settings.coroutines.toSuspendSettings

/**
 * WASM/JS uses localStorage via [StorageSettings].
 * [StorageSettings] does NOT implement [ObservableSettings] — it only
 * implements [SuspendSettings], so Flow-based observation is unavailable on web.
 *
 * Use [provideWasm] to get a [WasmAppSettings] instance for WASM targets.
 * Calling [provide] on WASM will throw [UnsupportedOperationException].
 */
@OptIn(ExperimentalSettingsApi::class, ExperimentalSettingsImplementation::class)
actual class SettingsProvider {

    actual fun provide(name: String): ObservableSettings =
        throw UnsupportedOperationException(
            "WASM does not support ObservableSettings / Flow-based observation. " +
                    "Use provideWasm() and WasmAppSettings instead."
        )

    fun provideWasm(name: String): WasmAppSettings =
        WasmAppSettings(StorageSettings().toSuspendSettings())
}