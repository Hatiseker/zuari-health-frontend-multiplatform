package com.zuari.health.presentation.aianalysis

import com.zuari.health.domain.model.DomainResult
import com.zuari.health.domain.usecase.RunInitialAnalysisUseCase
import com.zuari.health.presentation.mvi.BaseMVIScreenModel
import kotlinx.coroutines.launch
import cafe.adriel.voyager.core.model.screenModelScope

class PatientAiAnalysisScreenModel(
    private val patientId: String,
    private val runInitialAnalysisUseCase: RunInitialAnalysisUseCase
) : BaseMVIScreenModel<PatientAiAnalysisState, PatientAiAnalysisIntent, PatientAiAnalysisEffect>(
    initialState = PatientAiAnalysisState()
) {

    override fun handleIntent(intent: PatientAiAnalysisIntent) {
        when (intent) {
            PatientAiAnalysisIntent.Load -> {} // no pre-load; wait for user action
            PatientAiAnalysisIntent.RunAnalysis -> runAnalysis()
            PatientAiAnalysisIntent.NavigateBack ->
                sendEffect(PatientAiAnalysisEffect.NavigateBack)
        }
    }

    private fun runAnalysis() {
        updateState { copy(isRunningAnalysis = true, error = null) }
        screenModelScope.launch {
            when (val result = runInitialAnalysisUseCase(patientId)) {
                is DomainResult.Success ->
                    updateState { copy(isRunningAnalysis = false, result = result.data) }
                is DomainResult.Error -> {
                    updateState { copy(isRunningAnalysis = false, error = result.message) }
                    sendEffect(PatientAiAnalysisEffect.ShowError(result.message))
                }
                else -> updateState { copy(isRunningAnalysis = false) }
            }
        }
    }
}
