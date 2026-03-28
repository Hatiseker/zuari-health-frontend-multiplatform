package com.zuari.health.core.storage

import app.cash.sqldelight.db.SqlDriver
import com.zuari.health.core.storage.db.HealthDatabase

expect class DatabaseDriverFactory {
    suspend fun createDriver(): SqlDriver
}

suspend fun createDatabase(driverFactory: DatabaseDriverFactory): HealthDatabase {
    val driver = driverFactory.createDriver()
    return HealthDatabase(driver)
}
