package com.zuari.health.core.storage

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.zuari.health.core.storage.db.HealthDatabase

actual class DatabaseDriverFactory {
    actual suspend fun createDriver(): SqlDriver =
        NativeSqliteDriver(HealthDatabase.Schema, "health_database.db")
}
