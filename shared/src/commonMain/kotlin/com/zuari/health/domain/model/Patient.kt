package com.zuari.health.domain.model

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

data class Patient(
    val id: String,
    val firstName: String,
    val lastName: String,
    val dateOfBirth: LocalDate? = null,
    val gender: String? = null,
    val bloodGroup: String? = null,
    val ethnicity: String? = null,
    val smokingStatus: String? = null,
    val alcoholUse: String? = null,
    val lmpDate: LocalDate? = null,
    val otherHistoryNotes: String? = null,
    val createdAt: Instant = Clock.System.now()
) {
    val fullName: String get() = "$firstName $lastName".trim()

    val age: Int?
        get() = dateOfBirth?.let { dob ->
            val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
            var years = today.year - dob.year
            val monthDiff = today.monthNumber - dob.monthNumber
            if (monthDiff < 0 || (monthDiff == 0 && today.dayOfMonth < dob.dayOfMonth)) years--
            years
        }
}
