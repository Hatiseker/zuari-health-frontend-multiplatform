package com.zuari.health.presentation.patients.list

import com.zuari.health.domain.model.Patient
import com.zuari.health.presentation.mvi.MVIEffect
import com.zuari.health.presentation.mvi.MVIIntent
import com.zuari.health.presentation.mvi.MVIState

data class PatientListState(
    val patients: List<Patient> = emptyList(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val searchQuery: String = ""
) : MVIState {
    val filteredPatients: List<Patient>
        get() = if (searchQuery.isBlank()) patients
        else patients.filter { p ->
            p.fullName.contains(searchQuery, ignoreCase = true) ||
                p.id.contains(searchQuery, ignoreCase = true) ||
                p.bloodGroup?.contains(searchQuery, ignoreCase = true) == true
        }
}

sealed interface PatientListIntent : MVIIntent {
    data object LoadPatients : PatientListIntent
    data object RefreshPatients : PatientListIntent
    data class SearchQueryChanged(val query: String) : PatientListIntent
    data class PatientClicked(val patient: Patient) : PatientListIntent
    data class OpenMedicalTestsClicked(val patient: Patient) : PatientListIntent
    data class ImportClicked(val patient: Patient) : PatientListIntent
    data class DeletePatientClicked(val id: String) : PatientListIntent
    data object AddPatientClicked : PatientListIntent
}

sealed interface PatientListEffect : MVIEffect {
    data class NavigateToDetail(val patientId: String) : PatientListEffect
    data class NavigateToMedicalTests(val patientId: String) : PatientListEffect
    data class NavigateToImport(val patientId: String) : PatientListEffect
    data object NavigateToAddPatient : PatientListEffect
    data class ShowError(val message: String) : PatientListEffect
    data class ShowToast(val message: String) : PatientListEffect
}
