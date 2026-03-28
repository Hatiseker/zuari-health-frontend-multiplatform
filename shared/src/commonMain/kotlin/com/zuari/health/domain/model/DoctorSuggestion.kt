package com.zuari.health.domain.model

enum class MedicalSystem {
    Allopathy, Homeopathy, Ayurveda, TCM, Unani, Naturopathy, Chiropractic, Other;

    companion object {
        fun fromString(value: String?): MedicalSystem =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: Other
    }
}

data class DoctorSuggestion(
    val name: String,
    val speciality: String? = null,
    val system: MedicalSystem = MedicalSystem.Other,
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
