package com.zuari.health.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VitalDatumDto(
    @SerialName("value_numeric") val valueNumeric: Double? = null,
    @SerialName("value_text") val valueText: String? = null,
    val unit: String? = null,
    val at: String? = null
)

@Serializable
data class VitalsResponseDto(
    @SerialName("patient_id") val patientId: String,
    val vitals: Map<String, VitalDatumDto> = emptyMap()
)

@Serializable
data class SaveVitalRequestItemDto(
    @SerialName("patient_id") val patientId: String,
    @SerialName("encounter_id") val encounterId: String? = null,
    val type: String,
    @SerialName("value_numeric") val valueNumeric: Double? = null,
    @SerialName("value_text") val valueText: String? = null,
    val unit: String? = null,
    val at: String? = null,
    @SerialName("device_id") val deviceId: String? = null,
    val source: String? = null
)
