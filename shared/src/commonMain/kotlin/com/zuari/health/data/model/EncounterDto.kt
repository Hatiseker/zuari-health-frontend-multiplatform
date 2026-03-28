package com.zuari.health.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CreateEncounterRequestDto(
    @SerialName("patient_id") val patientId: String,
    @SerialName("encounter_type") val encounterType: String
)

@Serializable
data class EncounterDto(
    val id: String,
    @SerialName("patient_id") val patientId: String? = null,
    @SerialName("encounter_type") val encounterType: String? = null
)
