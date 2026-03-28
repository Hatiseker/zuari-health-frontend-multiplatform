package com.zuari.health.presentation.aianalysis

import com.zuari.health.domain.model.AiAnalysisResult
import com.zuari.health.presentation.mvi.MVIEffect
import com.zuari.health.presentation.mvi.MVIIntent
import com.zuari.health.presentation.mvi.MVIState

data class PatientAiAnalysisState(
    val result: AiAnalysisResult? = null,
    val isLoading: Boolean = false,
    val isRunningAnalysis: Boolean = false,
    val error: String? = null
) : MVIState

sealed interface PatientAiAnalysisIntent : MVIIntent {
    data object Load : PatientAiAnalysisIntent
    data object RunAnalysis : PatientAiAnalysisIntent
    data object NavigateBack : PatientAiAnalysisIntent
}

sealed interface PatientAiAnalysisEffect : MVIEffect {
    data object NavigateBack : PatientAiAnalysisEffect
    data class ShowError(val message: String) : PatientAiAnalysisEffect
}
