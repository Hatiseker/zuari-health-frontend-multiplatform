package com.zuari.health.core.storage

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import com.zuari.health.core.storage.db.HealthDatabase
import java.io.File

actual class DatabaseDriverFactory {
    actual suspend fun createDriver(): SqlDriver {
        val dbPath = File(System.getProperty("user.home"), ".kmptemplate/health_database.db")
        dbPath.parentFile?.mkdirs()
        val driver = JdbcSqliteDriver("jdbc:sqlite:${dbPath.absolutePath}")
        HealthDatabase.Schema.create(driver)
        return driver
    }
}
