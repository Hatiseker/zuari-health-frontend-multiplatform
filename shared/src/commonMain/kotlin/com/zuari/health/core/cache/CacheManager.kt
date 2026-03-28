package com.zuari.health.core.cache

import io.github.xxfast.kstore.KStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Clock
import kotlinx.serialization.Serializable

class CacheManager<T : Any>(
    private val store: KStore<CacheStore<T>>,
    private val defaultTtlSeconds: Long = 300L
) {
    /**
     * Store [value] under [key].
     *
     * @param etag Optional HTTP ETag returned by the server for this resource.
     *   Stored alongside the value so repositories can pass it back as
     *   `If-None-Match` on the next network request, enabling proper 304
     *   Not Modified handling at the HTTP layer.
     */
    suspend fun set(key: String, value: T, ttlSeconds: Long = defaultTtlSeconds, etag: String? = null) {
        val now = Clock.System.now().epochSeconds
        val expiresAt = now + ttlSeconds
        store.update { current ->
            val updated = (current ?: CacheStore()).entries.toMutableMap()
            updated[key] = CacheEntry(value, now, expiresAt, etag)
            CacheStore(updated)
        }
    }

    suspend fun get(key: String): T? {
        val entry = store.get()?.entries?.get(key) ?: return null
        return if (entry.isExpired()) { invalidate(key); null } else entry.value
    }

    /**
     * Returns the ETag stored with [key], or `null` if the entry is absent or
     * expired.  Use this value as the `If-None-Match` header on the next GET
     * request so the server can reply with 304 Not Modified when nothing has
     * changed.
     */
    suspend fun getEtag(key: String): String? {
        val entry = store.get()?.entries?.get(key) ?: return null
        return if (entry.isExpired()) null else entry.etag
    }

    fun observe(key: String): Flow<T?> = store.updates.map { cs ->
        cs?.entries?.get(key)?.takeIf { !it.isExpired() }?.value
    }

    suspend fun invalidate(key: String) {
        store.update { current ->
            CacheStore((current ?: CacheStore()).entries.toMutableMap().also { it.remove(key) })
        }
    }

    suspend fun invalidateAll() { store.set(CacheStore()) }

    suspend fun evictExpired() {
        store.update { current ->
            val now = Clock.System.now().epochSeconds
            CacheStore((current ?: CacheStore()).entries.filter { (_, e) -> e.expiresAt > now })
        }
    }

    suspend fun isValid(key: String): Boolean = get(key) != null
}

@Serializable
data class CacheStore<T>(val entries: Map<String, CacheEntry<T>> = emptyMap())

@Serializable
data class CacheEntry<T>(
    val value: T,
    val cachedAt: Long,
    val expiresAt: Long,
    /** HTTP ETag value from the server response, used for conditional GET requests. */
    val etag: String? = null,
) {
    fun isExpired(): Boolean = Clock.System.now().epochSeconds > expiresAt
}
