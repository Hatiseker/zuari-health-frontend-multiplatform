package com.zuari.health.core.di

import org.koin.core.context.startKoin
import org.koin.core.module.Module

/**
 * Single entry point to start Koin from every platform.
 * Each platform entry point calls [initKoin] with any extra platform modules if needed.
 *
 * Usage:
 * ```
 * // Android — Application.onCreate() — handled by ZuariHealthApplication directly
 *
 * // iOS — iosApp entry
 * KoinInitializerKt.initKoin()
 *
 * // Desktop — main()
 * initKoin()
 *
 * // WASM — main()
 * initKoin()
 * ```
 */
fun initKoin(extraModules: List<Module> = emptyList()) {
    startKoin {
        modules(commonModules + platformModule() + extraModules)
    }
}
