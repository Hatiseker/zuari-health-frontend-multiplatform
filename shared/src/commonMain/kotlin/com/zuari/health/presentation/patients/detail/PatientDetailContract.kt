package com.zuari.health.presentation.patients.detail

import com.zuari.health.domain.model.Patient
import com.zuari.health.domain.model.PatientContact
import com.zuari.health.domain.model.VitalsData
import com.zuari.health.presentation.mvi.MVIEffect
import com.zuari.health.presentation.mvi.MVIIntent
import com.zuari.health.presentation.mvi.MVIState

data class PatientDetailState(
    val patient: Patient? = null,
    val contact: PatientContact? = null,
    val vitals: VitalsData? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    // Edit fields
    val isEditing: Boolean = false,
    val editFirstName: String = "",
    val editLastName: String = "",
    val editDateOfBirth: String = "",
    val editGender: String = "",
    val editBloodGroup: String = ""
) : MVIState

sealed interface PatientDetailIntent : MVIIntent {
    data object Load : PatientDetailIntent
    data object StartEditing : PatientDetailIntent
    data class EditFirstNameChanged(val v: String) : PatientDetailIntent
    data class EditLastNameChanged(val v: String) : PatientDetailIntent
    data class EditDobChanged(val v: String) : PatientDetailIntent
    data class EditGenderChanged(val v: String) : PatientDetailIntent
    data class EditBloodGroupChanged(val v: String) : PatientDetailIntent
    data object SaveChanges : PatientDetailIntent
    data object CancelEditing : PatientDetailIntent
    data object NavigateToMedicalTests : PatientDetailIntent
    data object NavigateToHealthStatus : PatientDetailIntent
    data object NavigateToAiAnalysis : PatientDetailIntent
    data object NavigateBack : PatientDetailIntent
}

sealed interface PatientDetailEffect : MVIEffect {
    data object NavigateBack : PatientDetailEffect
    data class NavigateToMedicalTests(val patientId: String) : PatientDetailEffect
    data class NavigateToHealthStatus(val patientId: String) : PatientDetailEffect
    data class NavigateToAiAnalysis(val patientId: String) : PatientDetailEffect
    data class ShowError(val message: String) : PatientDetailEffect
    data class ShowToast(val message: String) : PatientDetailEffect
}
