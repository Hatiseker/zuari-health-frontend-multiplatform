package com.zuari.health.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PatientDto(
    val id: String,
    val firstName: String,
    val lastName: String,
    val dateOfBirth: String? = null,
    val gender: String? = null,
    val bloodGroup: String? = null,
    val ethnicity: String? = null,
    val smokingStatus: String? = null,
    val alcoholUse: String? = null,
    val lmpDate: String? = null,
    val otherHistoryNotes: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

@Serializable
data class PatientListResponseDto(
    val items: List<PatientDto> = emptyList(),
    val data: List<PatientDto> = emptyList(),
    val total: Int? = null
) {
    val allPatients: List<PatientDto> get() = if (items.isNotEmpty()) items else data
}

@Serializable
data class CreatePatientRequestDto(
    val firstName: String,
    val lastName: String,
    val dateOfBirth: String? = null,
    val gender: String? = null,
    val bloodGroup: String? = null,
    val ethnicity: String? = null,
    val smokingStatus: String? = null,
    val alcoholUse: String? = null,
    val lmpDate: String? = null,
    val otherHistoryNotes: String? = null,
    val address1: String? = null,
    val address2: String? = null,
    val city: String? = null,
    val state: String? = null,
    val postalCode: String? = null,
    val country: String? = null,
    val phone: String? = null,
    val email: String? = null
)

@Serializable
data class PatientContactDto(
    val id: String,
    val address1: String? = null,
    val address2: String? = null,
    val city: String? = null,
    val state: String? = null,
    val postalCode: String? = null,
    val country: String? = null,
    val phone: String? = null,
    val email: String? = null,
    @SerialName("is_primary")
    val isPrimary: Boolean = false
)

@Serializable
data class UpdateContactRequestDto(
    val address1: String? = null,
    val address2: String? = null,
    val city: String? = null,
    val state: String? = null,
    val postalCode: String? = null,
    val country: String? = null,
    val phone: String? = null,
    val email: String? = null
)

@Serializable
data class CreatePatientResponseDto(
    val id: String
)
