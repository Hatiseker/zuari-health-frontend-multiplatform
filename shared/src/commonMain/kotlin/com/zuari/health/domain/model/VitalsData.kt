package com.zuari.health.domain.model

import kotlinx.datetime.Instant

enum class VitalType {
    HEIGHT, WEIGHT, BMI,
    BP_SYSTOLIC, BP_DIASTOLIC,
    PULSE, TEMP, SPO2,
    SUGAR_RANDOM, SUGAR_FASTING,
    BLOOD_GROUP, RESP_RATE,
    PAIN_SCORE, CAP_REFILL, OXYGEN_DEVICE;

    val displayName: String get() = when (this) {
        HEIGHT -> "Height (cm)"
        WEIGHT -> "Weight (kg)"
        BMI -> "BMI"
        BP_SYSTOLIC -> "BP Systolic (mmHg)"
        BP_DIASTOLIC -> "BP Diastolic (mmHg)"
        PULSE -> "Pulse (bpm)"
        TEMP -> "Temperature (°C)"
        SPO2 -> "SpO₂ (%)"
        SUGAR_RANDOM -> "Blood Sugar Random (mg/dL)"
        SUGAR_FASTING -> "Blood Sugar Fasting (mg/dL)"
        BLOOD_GROUP -> "Blood Group"
        RESP_RATE -> "Respiratory Rate"
        PAIN_SCORE -> "Pain Score (0-10)"
        CAP_REFILL -> "Capillary Refill (sec)"
        OXYGEN_DEVICE -> "Oxygen Device"
    }

    val apiKey: String get() = name // matches API field names
}

data class VitalDatum(
    val valueNumeric: Double? = null,
    val valueText: String? = null,
    val unit: String? = null,
    val recordedAt: Instant? = null
) {
    val displayValue: String get() = when {
        valueNumeric != null -> {
            val v = if (valueNumeric == valueNumeric.toLong().toDouble())
                valueNumeric.toLong().toString() else valueNumeric.toString()
            if (unit != null) "$v $unit" else v
        }
        valueText != null -> valueText
        else -> "—"
    }
}

typealias VitalsData = Map<VitalType, VitalDatum>
