package com.zuari.health.presentation.organcomparison

import com.zuari.health.domain.model.DomainResult
import com.zuari.health.domain.usecase.GetOrganComparisonUseCase
import com.zuari.health.presentation.mvi.BaseMVIScreenModel
import kotlinx.coroutines.launch
import cafe.adriel.voyager.core.model.screenModelScope

class OrganComparisonScreenModel(
    private val patientId: String,
    private val initialOrgan: String,
    private val getOrganComparisonUseCase: GetOrganComparisonUseCase
) : BaseMVIScreenModel<OrganComparisonState, OrganComparisonIntent, OrganComparisonEffect>(
    initialState = OrganComparisonState(selectedOrgan = initialOrgan)
) {

    init {
        dispatch(OrganComparisonIntent.Load)
    }

    override fun handleIntent(intent: OrganComparisonIntent) {
        when (intent) {
            OrganComparisonIntent.Load -> load()
            is OrganComparisonIntent.NavigateToDoctors ->
                sendEffect(OrganComparisonEffect.NavigateToDoctors(intent.organ))
            OrganComparisonIntent.NavigateBack ->
                sendEffect(OrganComparisonEffect.NavigateBack)
        }
    }

    private fun load() {
        updateState { copy(isLoading = true, error = null) }
        screenModelScope.launch {
            when (val result = getOrganComparisonUseCase(patientId)) {
                is DomainResult.Success ->
                    updateState { copy(isLoading = false, comparison = result.data) }
                is DomainResult.Error ->
                    updateState { copy(isLoading = false, error = result.message) }
                else -> updateState { copy(isLoading = false) }
            }
        }
    }
}
