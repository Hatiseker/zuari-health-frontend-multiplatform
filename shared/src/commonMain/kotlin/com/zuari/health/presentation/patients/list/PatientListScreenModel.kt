package com.zuari.health.presentation.patients.list

import com.zuari.health.domain.model.DomainResult
import com.zuari.health.domain.usecase.DeletePatientUseCase
import com.zuari.health.domain.usecase.GetPatientsUseCase
import com.zuari.health.presentation.mvi.BaseMVIScreenModel
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import cafe.adriel.voyager.core.model.screenModelScope

class PatientListScreenModel(
    private val getPatientsUseCase: GetPatientsUseCase,
    private val deletePatientUseCase: DeletePatientUseCase
) : BaseMVIScreenModel<PatientListState, PatientListIntent, PatientListEffect>(
    initialState = PatientListState(isLoading = true)
) {
    init {
        dispatch(PatientListIntent.LoadPatients)
    }

    override fun handleIntent(intent: PatientListIntent) {
        when (intent) {
            is PatientListIntent.LoadPatients -> loadPatients()
            is PatientListIntent.RefreshPatients -> refreshPatients()
            is PatientListIntent.SearchQueryChanged -> updateState { copy(searchQuery = intent.query) }
            is PatientListIntent.PatientClicked -> sendEffect(PatientListEffect.NavigateToDetail(intent.patient.id))
            is PatientListIntent.OpenMedicalTestsClicked -> sendEffect(PatientListEffect.NavigateToMedicalTests(intent.patient.id))
            is PatientListIntent.ImportClicked -> sendEffect(PatientListEffect.NavigateToImport(intent.patient.id))
            is PatientListIntent.DeletePatientClicked -> deletePatient(intent.id)
            is PatientListIntent.AddPatientClicked -> sendEffect(PatientListEffect.NavigateToAddPatient)
        }
    }

    private fun loadPatients() {
        getPatientsUseCase.observe()
            .onEach { patients ->
                updateState { copy(patients = patients, isLoading = false, error = null) }
            }
            .catch { e ->
                updateState { copy(isLoading = false, error = e.message ?: "Failed to load patients") }
            }
            .launchIn(screenModelScope)

        screenModelScope.launch {
            when (val result = getPatientsUseCase.refresh()) {
                is DomainResult.Error -> {
                    if (state.value.patients.isEmpty()) {
                        updateState { copy(isLoading = false, error = result.message) }
                    }
                }
                else -> {}
            }
        }
    }

    private fun refreshPatients() {
        updateState { copy(isRefreshing = true, error = null) }
        screenModelScope.launch {
            when (val result = getPatientsUseCase.refresh()) {
                is DomainResult.Error -> sendEffect(PatientListEffect.ShowError(result.message))
                else -> {}
            }
            updateState { copy(isRefreshing = false) }
        }
    }

    private fun deletePatient(id: String) {
        screenModelScope.launch {
            when (val result = deletePatientUseCase(id)) {
                is DomainResult.Success -> sendEffect(PatientListEffect.ShowToast("Patient deleted"))
                is DomainResult.Error -> sendEffect(PatientListEffect.ShowError(result.message))
                else -> {}
            }
        }
    }
}
