package com.zuari.health.core.di

import org.koin.core.module.Module

/**
 * Platform-specific Koin bindings.
 * Keep this as small as possible — only bindings that genuinely require
 * platform constructor arguments belong here:
 *   - [SettingsProvider]        → Android needs Context
 *   - [DatabaseDriverFactory]   → Android needs Context
 *
 * Everything else goes in [appModule].
 */
expect fun platformModule(): Module