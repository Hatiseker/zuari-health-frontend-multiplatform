package com.zuari.health.core.di

import com.zuari.health.core.cache.CacheStore
import com.zuari.health.core.cache.PatientCacheManager
import com.zuari.health.core.storage.SettingsProvider
import com.zuari.health.data.repository.PatientRepository
import com.zuari.health.data.repository.PatientRepositoryContract
import com.zuari.health.domain.model.Patient
import io.github.xxfast.kstore.storage.storeOf
import org.koin.core.module.Module
import org.koin.dsl.bind
import org.koin.dsl.module

actual fun platformModule(): Module = module {
    single { SettingsProvider() }
    single { get<SettingsProvider>().provideWasm("app_prefs") }
    single {
        val store = storeOf<CacheStore<List<Patient>>>(key = "patients_cache", default = CacheStore())
        PatientCacheManager(store)
    }
    // Network-only PatientRepository for WASM (no SQLDelight)
    single { PatientRepository(get()) } bind PatientRepositoryContract::class
}
