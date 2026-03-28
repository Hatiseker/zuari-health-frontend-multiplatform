package com.zuari.health.core.network

import co.touchlab.kermit.Logger
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.auth.Auth
import io.ktor.client.plugins.auth.providers.BearerTokens
import io.ktor.client.plugins.auth.providers.bearer
import io.ktor.client.plugins.cache.HttpCache
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/**
 * Central HTTP client powered by Ktor.
 * Platform-specific engines are injected via [httpClientEngine].
 */
class ApiClient(
    private val baseUrl: String,
    private val tokenProvider: TokenProvider? = null,
    engine: io.ktor.client.engine.HttpClientEngine? = null
) {
    val httpClient: HttpClient = HttpClient(engine ?: httpClientEngine().create()) {

        // Cache GET responses using ETag / Last-Modified.
        // On repeat calls Ktor automatically adds If-None-Match / If-Modified-Since.
        // When the server responds 304 Not Modified the plugin returns the cached body
        // transparently — callers always receive a successful 200-equivalent result.
        install(HttpCache)

        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
                encodeDefaults = true
                prettyPrint = false
            })
        }

        install(Logging) {
            logger = object : io.ktor.client.plugins.logging.Logger {
                override fun log(message: String) {
                    Logger.d("KtorClient") { message }
                }
            }
            level = LogLevel.BODY
        }

        defaultRequest {
            contentType(ContentType.Application.Json)
            url(baseUrl)
        }

        tokenProvider?.let {
            install(Auth) {
                bearer {
                    loadTokens {
                        BearerTokens(
                            accessToken = it.getAccessToken(),
                            refreshToken = it.getRefreshToken()
                        )
                    }
                    refreshTokens {
                        val newTokens = it.refreshTokens()
                        BearerTokens(
                            accessToken = newTokens.first,
                            refreshToken = newTokens.second
                        )
                    }
                }
            }
        }
    }

    suspend inline fun <reified T> get(path: String): ApiResult<T> = safeCall {
        httpClient.get(path).body()
    }

    suspend inline fun <reified T, reified B : Any> post(path: String, body: B): ApiResult<T> = safeCall {
        httpClient.post(path) { setBody(body) }.body()
    }

    suspend inline fun <reified T, reified B : Any> put(path: String, body: B): ApiResult<T> = safeCall {
        httpClient.put(path) { setBody(body) }.body()
    }

    suspend inline fun <reified T, reified B : Any> patch(path: String, body: B): ApiResult<T> = safeCall {
        httpClient.patch(path) { setBody(body) }.body()
    }

    suspend inline fun <reified T> delete(path: String): ApiResult<T> = safeCall {
        httpClient.delete(path).body()
    }
}

/** Sealed result type for all API calls */
sealed class ApiResult<out T> {
    data class Success<T>(val data: T) : ApiResult<T>()
    data class Error(val exception: ApiException) : ApiResult<Nothing>()

    val isSuccess get() = this is Success
    val isError get() = this is Error

    fun getOrNull(): T? = (this as? Success)?.data
    fun errorOrNull(): ApiException? = (this as? Error)?.exception

    inline fun onSuccess(action: (T) -> Unit): ApiResult<T> {
        if (this is Success) action(data)
        return this
    }

    inline fun onError(action: (ApiException) -> Unit): ApiResult<T> {
        if (this is Error) action(exception)
        return this
    }
}

sealed class ApiException(message: String, cause: Throwable? = null) : Exception(message, cause) {
    data class NetworkException(val msg: String, val cause0: Throwable? = null) :
        ApiException(msg, cause0)
    data class HttpException(val code: Int, val msg: String) :
        ApiException("HTTP $code: $msg")
    data class SerializationException(val msg: String, val cause0: Throwable? = null) :
        ApiException(msg, cause0)
    data class UnknownException(val msg: String, val cause0: Throwable? = null) :
        ApiException(msg, cause0)
}

suspend fun <T> safeCall(call: suspend () -> T): ApiResult<T> {
    return try {
        ApiResult.Success(call())
    } catch (e: io.ktor.client.plugins.ClientRequestException) {
        ApiResult.Error(ApiException.HttpException(e.response.status.value, e.message ?: "Client error"))
    } catch (e: io.ktor.client.plugins.ServerResponseException) {
        ApiResult.Error(ApiException.HttpException(e.response.status.value, e.message ?: "Server error"))
    } catch (e: io.ktor.client.network.sockets.ConnectTimeoutException) {
        ApiResult.Error(ApiException.NetworkException("Connection timed out", e))
    } catch (e: kotlinx.serialization.SerializationException) {
        ApiResult.Error(ApiException.SerializationException(e.message ?: "Serialization error", e))
    } catch (e: Exception) {
        ApiResult.Error(ApiException.UnknownException(e.message ?: "Unknown error", e))
    }
}

/** Platform-provided auth token source */
interface TokenProvider {
    suspend fun getAccessToken(): String
    suspend fun getRefreshToken(): String
    suspend fun refreshTokens(): Pair<String, String>
}
