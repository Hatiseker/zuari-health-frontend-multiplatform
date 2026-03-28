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
import java.io.File

actual fun platformModule(): Module = module {
    single { SettingsProvider() }
    single { DatabaseDriverFactory() }
    single { runBlocking { createDatabase(get<DatabaseDriverFactory>()) } }
    single {
        val cacheDir = File(System.getProperty("user.home"), ".zuarihealth/cache").also { it.mkdirs() }
        val store = storeOf<CacheStore<List<Patient>>>(
            file = "${cacheDir.absolutePath}/patients_cache.json".toPath(),
            default = CacheStore()
        )
        PatientCacheManager(store)
    }
    single { PatientLocalDataSource(get()) }
    single { PatientRepository(get(), get()) } bind PatientRepositoryContract::class
}
