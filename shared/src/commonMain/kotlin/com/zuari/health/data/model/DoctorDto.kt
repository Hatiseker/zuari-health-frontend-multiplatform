package com.zuari.health.data.model

import kotlinx.serialization.Serializable

@Serializable
data class DoctorSuggestionDto(
    val name: String,
    val speciality: String? = null,
    val system: String? = null,
    val organ: String? = null,
    val city: String? = null,
    val state: String? = null,
    val country: String? = null,
    val hospitalOrClinic: String? = null,
    val experienceYears: Int? = null,
    val ratingText: String? = null,
    val confidence: String? = null,
    val email: String? = null,
    val phoneNumber: String? = null,
    val fullAddress: String? = null
)

@Serializable
data class DoctorsResponseDto(
    val doctors: List<DoctorSuggestionDto> = emptyList(),
    val data: List<DoctorSuggestionDto> = emptyList()
) {
    val allDoctors: List<DoctorSuggestionDto> get() = if (doctors.isNotEmpty()) doctors else data
}
