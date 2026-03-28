package com.zuari.health.core.di

import android.content.Context
import com.zuari.health.core.storage.DatabaseDriverFactory
import com.zuari.health.core.storage.SettingsProvider
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

/**
 * Android-specific Koin module wired from [ZuariHealthApplication].
 *
 * Note: [SettingsProvider] and [DatabaseDriverFactory] are already provided
 * by [platformModule] via [androidContext()]. This module exists so that
 * [ZuariHealthApplication] can bootstrap Koin without calling [platformModule] again
 * (Android calls startKoin directly to supply androidContext/androidLogger).
 *
 * If you use [initKoin] instead, do NOT also include this module — use
 * [platformModule] which reads androidContext() internally.
 */
fun androidModule(context: Context) = module {
    single<Context> { context }
    single { SettingsProvider(context) }
    single { DatabaseDriverFactory(context) }
}
