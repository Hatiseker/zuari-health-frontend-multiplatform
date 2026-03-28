package com.zuari.health.core.di

import com.zuari.health.core.cache.CacheStore
import com.zuari.health.core.cache.PatientCacheManager
import com.zuari.health.core.storage.DatabaseDriverFactory
import com.zuari.health.core.storage.SettingsProvider
import com.zuari.health.core.storage.createDatabase
import com.zuari.health.data.datasource.PatientLocalDataSource
import com.zuari.health.data.repository.PatientRepository
import com.zuari.health.data.repository.PatientRepositoryContract
import com.zuari.health.domain.model.Patient
import io.github.xxfast.kstore.file.storeOf
import kotlinx.coroutines.runBlocking
import okio.Path.Companion.toPath
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.dsl.module
import platform.Foundation.NSCachesDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

actual fun platformModule(): Module = module {
    single { SettingsProvider() }
    single { DatabaseDriverFactory() }
    single { runBlocking { createDatabase(get<DatabaseDriverFactory>()) } }
    single {
        val paths = NSFileManager.defaultManager.URLsForDirectory(
            directory = NSCachesDirectory, inDomains = NSUserDomainMask
        )
        val cacheDir = (paths.first() as platform.Foundation.NSURL).path ?: ""
        val store = storeOf<CacheStore<List<Patient>>>(
            file = "$cacheDir/patients_cache.json".toPath(),
            default = CacheStore()
        )
        PatientCacheManager(store)
    }
    single { PatientLocalDataSource(get()) }
    single { PatientRepository(get(), get()) } bind PatientRepositoryContract::class
}
