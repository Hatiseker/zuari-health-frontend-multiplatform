package com.zuari.health.data.datasource

import com.zuari.health.core.storage.db.HealthDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.datetime.Clock

class PatientLocalDataSource(private val db: HealthDatabase) {

    private val queries get() = db.healthDatabaseQueries

    suspend fun insertOrReplace(
        id: String,
        firstName: String,
        lastName: String,
        dateOfBirth: String?,
        gender: String?,
        bloodGroup: String?,
        ethnicity: String?,
        smokingStatus: String?,
        alcoholUse: String?,
        otherHistoryNotes: String?
    ) = withContext(Dispatchers.Default) {
        val now = Clock.System.now().toEpochMilliseconds()
        queries.insert(
            id = id,
            firstName = firstName,
            lastName = lastName,
            dateOfBirth = dateOfBirth,
            gender = gender,
            bloodGroup = bloodGroup,
            ethnicity = ethnicity,
            smokingStatus = smokingStatus,
            alcoholUse = alcoholUse,
            otherHistoryNotes = otherHistoryNotes,
            createdAt = now,
            updatedAt = now
        )
    }

    suspend fun selectAll() = withContext(Dispatchers.Default) {
        queries.selectAll().executeAsList()
    }

    suspend fun selectById(id: String) = withContext(Dispatchers.Default) {
        queries.selectById(id).executeAsOneOrNull()
    }

    suspend fun deleteById(id: String) = withContext(Dispatchers.Default) {
        queries.deleteById(id)
    }

    suspend fun deleteAll() = withContext(Dispatchers.Default) {
        queries.deleteAll()
    }

    suspend fun count() = withContext(Dispatchers.Default) {
        queries.count().executeAsOne()
    }
}
