package com.zuari.health.presentation.patients.detail

import com.zuari.health.domain.model.DomainResult
import com.zuari.health.domain.usecase.GetLatestVitalsUseCase
import com.zuari.health.domain.usecase.GetPatientUseCase
import com.zuari.health.domain.usecase.GetPrimaryContactUseCase
import com.zuari.health.domain.usecase.UpdatePatientUseCase
import com.zuari.health.presentation.mvi.BaseMVIScreenModel
import kotlinx.coroutines.launch
import cafe.adriel.voyager.core.model.screenModelScope

class PatientDetailScreenModel(
    private val patientId: String,
    private val getPatientUseCase: GetPatientUseCase,
    private val getPrimaryContactUseCase: GetPrimaryContactUseCase,
    private val getLatestVitalsUseCase: GetLatestVitalsUseCase,
    private val updatePatientUseCase: UpdatePatientUseCase
) : BaseMVIScreenModel<PatientDetailState, PatientDetailIntent, PatientDetailEffect>(
    initialState = PatientDetailState()
) {

    init {
        dispatch(PatientDetailIntent.Load)
    }

    override fun handleIntent(intent: PatientDetailIntent) {
        when (intent) {
            PatientDetailIntent.Load -> load()
            PatientDetailIntent.StartEditing -> startEditing()
            PatientDetailIntent.CancelEditing -> updateState { copy(isEditing = false) }
            is PatientDetailIntent.EditFirstNameChanged -> updateState { copy(editFirstName = intent.v) }
            is PatientDetailIntent.EditLastNameChanged -> updateState { copy(editLastName = intent.v) }
            is PatientDetailIntent.EditDobChanged -> updateState { copy(editDateOfBirth = intent.v) }
            is PatientDetailIntent.EditGenderChanged -> updateState { copy(editGender = intent.v) }
            is PatientDetailIntent.EditBloodGroupChanged -> updateState { copy(editBloodGroup = intent.v) }
            PatientDetailIntent.SaveChanges -> saveChanges()
            PatientDetailIntent.NavigateToMedicalTests ->
                sendEffect(PatientDetailEffect.NavigateToMedicalTests(patientId))
            PatientDetailIntent.NavigateToHealthStatus ->
                sendEffect(PatientDetailEffect.NavigateToHealthStatus(patientId))
            PatientDetailIntent.NavigateToAiAnalysis ->
                sendEffect(PatientDetailEffect.NavigateToAiAnalysis(patientId))
            PatientDetailIntent.NavigateBack -> sendEffect(PatientDetailEffect.NavigateBack)
        }
    }

    private fun load() {
        updateState { copy(isLoading = true, error = null) }
        screenModelScope.launch {
            val patientResult = getPatientUseCase(patientId)
            when (patientResult) {
                is DomainResult.Success -> updateState { copy(patient = patientResult.data) }
                is DomainResult.Error -> {
                    updateState { copy(isLoading = false, error = patientResult.message) }
                    return@launch
                }
                else -> {}
            }

            val contactResult = getPrimaryContactUseCase(patientId)
            if (contactResult is DomainResult.Success) {
                updateState { copy(contact = contactResult.data) }
            }

            val vitalsResult = getLatestVitalsUseCase(patientId)
            if (vitalsResult is DomainResult.Success) {
                updateState { copy(vitals = vitalsResult.data) }
            }

            updateState { copy(isLoading = false) }
        }
    }

    private fun startEditing() {
        val p = state.value.patient ?: return
        updateState {
            copy(
                isEditing = true,
                editFirstName = p.firstName,
                editLastName = p.lastName,
                editDateOfBirth = p.dateOfBirth?.toString() ?: "",
                editGender = p.gender ?: "",
                editBloodGroup = p.bloodGroup ?: ""
            )
        }
    }

    private fun saveChanges() {
        val s = state.value
        if (s.editFirstName.isBlank()) {
            sendEffect(PatientDetailEffect.ShowError("First name is required"))
            return
        }
        updateState { copy(isSaving = true) }
        screenModelScope.launch {
            val result = updatePatientUseCase(
                id = patientId,
                firstName = s.editFirstName,
                lastName = s.editLastName,
                dateOfBirth = s.editDateOfBirth.ifBlank { null },
                gender = s.editGender.ifBlank { null },
                bloodGroup = s.editBloodGroup.ifBlank { null }
            )
            when (result) {
                is DomainResult.Success -> {
                    updateState { copy(isSaving = false, isEditing = false, patient = result.data) }
                    sendEffect(PatientDetailEffect.ShowToast("Patient updated"))
                }
                is DomainResult.Error -> {
                    updateState { copy(isSaving = false) }
                    sendEffect(PatientDetailEffect.ShowError(result.message))
                }
                else -> updateState { copy(isSaving = false) }
            }
        }
    }
}
