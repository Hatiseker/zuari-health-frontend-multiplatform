package com.zuari.health.core.network

import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.HttpClientEngineFactory

/** Returns the platform-appropriate Ktor HTTP engine */
expect fun httpClientEngine(): HttpClientEngineFactory<*>
