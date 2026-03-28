package com.zuari.health.core.storage

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.zuari.health.core.storage.db.HealthDatabase

actual class DatabaseDriverFactory(private val context: Context) {
    actual suspend fun createDriver(): SqlDriver =
        AndroidSqliteDriver(HealthDatabase.Schema, context, "health_database.db")
}
