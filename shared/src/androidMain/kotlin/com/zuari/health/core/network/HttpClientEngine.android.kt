package com.zuari.health.core.network

import io.ktor.client.engine.HttpClientEngineFactory
import io.ktor.client.engine.android.Android

actual fun httpClientEngine(): HttpClientEngineFactory<*> = Android
