package com.zuari.health.presentation.doctors

import com.zuari.health.domain.model.DomainResult
import com.zuari.health.domain.usecase.GetAiDoctorsUseCase
import com.zuari.health.presentation.mvi.BaseMVIScreenModel
import kotlinx.coroutines.launch
import cafe.adriel.voyager.core.model.screenModelScope

class OrganDoctorsScreenModel(
    private val organ: String,
    private val getAiDoctorsUseCase: GetAiDoctorsUseCase
) : BaseMVIScreenModel<OrganDoctorsState, OrganDoctorsIntent, OrganDoctorsEffect>(
    initialState = OrganDoctorsState(organ = organ)
) {

    init {
        dispatch(OrganDoctorsIntent.Load)
    }

    override fun handleIntent(intent: OrganDoctorsIntent) {
        when (intent) {
            OrganDoctorsIntent.Load -> load()
            is OrganDoctorsIntent.SystemFilterChanged ->
                updateState { copy(systemFilter = intent.system) }
            is OrganDoctorsIntent.LocationQueryChanged ->
                updateState { copy(locationQuery = intent.query) }
            OrganDoctorsIntent.NavigateBack ->
                sendEffect(OrganDoctorsEffect.NavigateBack)
        }
    }

    private fun load() {
        updateState { copy(isLoading = true, error = null) }
        screenModelScope.launch {
            when (val result = getAiDoctorsUseCase(organ)) {
                is DomainResult.Success ->
                    updateState { copy(isLoading = false, allDoctors = result.data) }
                is DomainResult.Error ->
                    updateState { copy(isLoading = false, error = result.message) }
                else -> updateState { copy(isLoading = false) }
            }
        }
    }
}
