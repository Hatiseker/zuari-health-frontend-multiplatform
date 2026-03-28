package com.zuari.health.presentation.healthstatus

import com.zuari.health.domain.model.OrganHealthStatus
import com.zuari.health.presentation.mvi.MVIEffect
import com.zuari.health.presentation.mvi.MVIIntent
import com.zuari.health.presentation.mvi.MVIState

data class PatientHealthStatusState(
    val organStatuses: List<OrganHealthStatus> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val expandedOrgans: Set<String> = emptySet(),
    val detailOrgan: OrganHealthStatus? = null
) : MVIState

sealed interface PatientHealthStatusIntent : MVIIntent {
    data object Load : PatientHealthStatusIntent
    data class ToggleOrganExpanded(val organ: String) : PatientHealthStatusIntent
    data class ShowOrganDetail(val organStatus: OrganHealthStatus) : PatientHealthStatusIntent
    data object DismissDetail : PatientHealthStatusIntent
    data class NavigateToOrganComparison(val organ: String) : PatientHealthStatusIntent
    data object NavigateBack : PatientHealthStatusIntent
}

sealed interface PatientHealthStatusEffect : MVIEffect {
    data object NavigateBack : PatientHealthStatusEffect
    data class NavigateToOrganComparison(val patientId: String, val organ: String) : PatientHealthStatusEffect
    data class ShowError(val message: String) : PatientHealthStatusEffect
}
