package com.zuari.health.presentation.healthstatus

import com.zuari.health.domain.model.DomainResult
import com.zuari.health.domain.usecase.GetHealthStatusUseCase
import com.zuari.health.presentation.mvi.BaseMVIScreenModel
import kotlinx.coroutines.launch
import cafe.adriel.voyager.core.model.screenModelScope

class PatientHealthStatusScreenModel(
    private val patientId: String,
    private val getHealthStatusUseCase: GetHealthStatusUseCase
) : BaseMVIScreenModel<PatientHealthStatusState, PatientHealthStatusIntent, PatientHealthStatusEffect>(
    initialState = PatientHealthStatusState()
) {

    init {
        dispatch(PatientHealthStatusIntent.Load)
    }

    override fun handleIntent(intent: PatientHealthStatusIntent) {
        when (intent) {
            PatientHealthStatusIntent.Load -> load()
            is PatientHealthStatusIntent.ToggleOrganExpanded -> {
                val current = state.value.expandedOrgans
                val updated = if (intent.organ in current) current - intent.organ else current + intent.organ
                updateState { copy(expandedOrgans = updated) }
            }
            is PatientHealthStatusIntent.ShowOrganDetail ->
                updateState { copy(detailOrgan = intent.organStatus) }
            PatientHealthStatusIntent.DismissDetail ->
                updateState { copy(detailOrgan = null) }
            is PatientHealthStatusIntent.NavigateToOrganComparison ->
                sendEffect(PatientHealthStatusEffect.NavigateToOrganComparison(patientId, intent.organ))
            PatientHealthStatusIntent.NavigateBack ->
                sendEffect(PatientHealthStatusEffect.NavigateBack)
        }
    }

    private fun load() {
        updateState { copy(isLoading = true, error = null) }
        screenModelScope.launch {
            when (val result = getHealthStatusUseCase(patientId)) {
                is DomainResult.Success ->
                    updateState { copy(isLoading = false, organStatuses = result.data) }
                is DomainResult.Error ->
                    updateState { copy(isLoading = false, error = result.message) }
                else -> updateState { copy(isLoading = false) }
            }
        }
    }
}
