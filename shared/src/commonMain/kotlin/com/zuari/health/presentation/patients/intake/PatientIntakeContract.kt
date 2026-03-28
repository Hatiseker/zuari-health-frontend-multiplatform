package com.zuari.health.presentation.patients.intake

import com.zuari.health.domain.model.VitalType
import com.zuari.health.presentation.mvi.MVIEffect
import com.zuari.health.presentation.mvi.MVIIntent
import com.zuari.health.presentation.mvi.MVIState

data class PatientIntakeState(
    // Personal Info
    val firstName: String = "",
    val lastName: String = "",
    val dateOfBirth: String = "",
    val gender: String = "",
    val bloodGroup: String = "",
    // Medical History
    val ethnicity: String = "",
    val smokingStatus: String = "",
    val alcoholUse: String = "",
    val lmpDate: String = "",
    val otherHistoryNotes: String = "",
    // Address
    val address1: String = "",
    val address2: String = "",
    val city: String = "",
    val state: String = "",
    val postalCode: String = "",
    val country: String = "",
    // Contact
    val phone: String = "",
    val email: String = "",
    // Photo
    val photoBytes: ByteArray? = null,
    val photoFilename: String? = null,
    // Vitals (text inputs, keyed by VitalType)
    val vitals: Map<VitalType, String> = emptyMap(),
    // UI
    val isSubmitting: Boolean = false,
    val error: String? = null,
    val validationErrors: Map<String, String> = emptyMap()
) : MVIState {
    val isValid: Boolean get() = firstName.isNotBlank() && lastName.isNotBlank()
}

sealed interface PatientIntakeIntent : MVIIntent {
    data class FirstNameChanged(val v: String) : PatientIntakeIntent
    data class LastNameChanged(val v: String) : PatientIntakeIntent
    data class DateOfBirthChanged(val v: String) : PatientIntakeIntent
    data class GenderChanged(val v: String) : PatientIntakeIntent
    data class BloodGroupChanged(val v: String) : PatientIntakeIntent
    data class EthnicityChanged(val v: String) : PatientIntakeIntent
    data class SmokingStatusChanged(val v: String) : PatientIntakeIntent
    data class AlcoholUseChanged(val v: String) : PatientIntakeIntent
    data class LmpDateChanged(val v: String) : PatientIntakeIntent
    data class OtherHistoryChanged(val v: String) : PatientIntakeIntent
    data class Address1Changed(val v: String) : PatientIntakeIntent
    data class Address2Changed(val v: String) : PatientIntakeIntent
    data class CityChanged(val v: String) : PatientIntakeIntent
    data class StateChanged(val v: String) : PatientIntakeIntent
    data class PostalCodeChanged(val v: String) : PatientIntakeIntent
    data class CountryChanged(val v: String) : PatientIntakeIntent
    data class PhoneChanged(val v: String) : PatientIntakeIntent
    data class EmailChanged(val v: String) : PatientIntakeIntent
    data class PhotoSelected(val bytes: ByteArray, val filename: String) : PatientIntakeIntent
    data class VitalChanged(val type: VitalType, val value: String) : PatientIntakeIntent
    data object Submit : PatientIntakeIntent
    data object NavigateBack : PatientIntakeIntent
}

sealed interface PatientIntakeEffect : MVIEffect {
    data object NavigateBack : PatientIntakeEffect
    data class ShowError(val message: String) : PatientIntakeEffect
    data class NavigateToDetail(val patientId: String) : PatientIntakeEffect
}
