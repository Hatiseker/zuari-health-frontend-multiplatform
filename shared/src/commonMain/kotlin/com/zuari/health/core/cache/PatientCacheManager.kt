package com.zuari.health.core.cache

import com.zuari.health.domain.model.Patient
import io.github.xxfast.kstore.KStore
import kotlinx.coroutines.flow.Flow

/**
 * Concrete non-generic cache for List<Patient>.
 *
 * Koin cannot distinguish CacheManager<List<Patient>> from CacheManager<anything>
 * at runtime due to JVM type erasure. By wrapping in a concrete class with no
 * type parameters, Koin sees a unique unambiguous type and resolves it correctly.
 */
class PatientCacheManager(store: KStore<CacheStore<List<Patient>>>) {

    private val delegate = CacheManager(store)

    suspend fun set(key: String, patients: List<Patient>, ttlSeconds: Long = 300L) =
        delegate.set(key, patients, ttlSeconds)

    suspend fun get(key: String): List<Patient>? = delegate.get(key)

    fun observe(key: String): Flow<List<Patient>?> = delegate.observe(key)

    suspend fun invalidate(key: String) = delegate.invalidate(key)

    suspend fun invalidateAll() = delegate.invalidateAll()

    suspend fun isValid(key: String): Boolean = delegate.isValid(key)
}
