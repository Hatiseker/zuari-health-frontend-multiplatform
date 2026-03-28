package com.zuari.health.presentation.organcomparison

import com.zuari.health.domain.model.OrganComparison
import com.zuari.health.presentation.mvi.MVIEffect
import com.zuari.health.presentation.mvi.MVIIntent
import com.zuari.health.presentation.mvi.MVIState

data class OrganComparisonState(
    val selectedOrgan: String = "",
    val comparison: OrganComparison? = null,
    val isLoading: Boolean = false,
    val error: String? = null
) : MVIState

sealed interface OrganComparisonIntent : MVIIntent {
    data object Load : OrganComparisonIntent
    data class NavigateToDoctors(val organ: String) : OrganComparisonIntent
    data object NavigateBack : OrganComparisonIntent
}

sealed interface OrganComparisonEffect : MVIEffect {
    data object NavigateBack : OrganComparisonEffect
    data class NavigateToDoctors(val organ: String) : OrganComparisonEffect
    data class ShowError(val message: String) : OrganComparisonEffect
}
