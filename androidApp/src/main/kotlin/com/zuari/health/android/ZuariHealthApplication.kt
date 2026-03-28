package com.zuari.health.android

import android.app.Application
import com.zuari.health.core.di.commonModules
import com.zuari.health.core.di.platformModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class ZuariHealthApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger(Level.DEBUG)
            androidContext(this@ZuariHealthApplication)
            modules(commonModules + platformModule())
        }
    }
}
