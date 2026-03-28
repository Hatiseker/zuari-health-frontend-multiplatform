package com.zuari.health.core.di

import android.content.Context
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
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.dsl.module

actual fun platformModule(): Module = module {
    single { SettingsProvider(androidContext()) }
    single { DatabaseDriverFactory(androidContext()) }
    single { runBlocking { createDatabase(get<DatabaseDriverFactory>()) } }
    single {
        val context: Context = androidContext()
        val path = "${context.cacheDir.absolutePath}/patients_cache.json".toPath()
        val store = storeOf<CacheStore<List<Patient>>>(file = path, default = CacheStore())
        PatientCacheManager(store)
    }
    single { PatientLocalDataSource(get()) }
    single { PatientRepository(get(), get()) } bind PatientRepositoryContract::class
}
