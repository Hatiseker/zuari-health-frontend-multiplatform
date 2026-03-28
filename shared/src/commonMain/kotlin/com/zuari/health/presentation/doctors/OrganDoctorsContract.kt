package com.zuari.health.presentation.doctors

import com.zuari.health.domain.model.DoctorSuggestion
import com.zuari.health.domain.model.MedicalSystem
import com.zuari.health.presentation.mvi.MVIEffect
import com.zuari.health.presentation.mvi.MVIIntent
import com.zuari.health.presentation.mvi.MVIState

data class OrganDoctorsState(
    val organ: String = "",
    val allDoctors: List<DoctorSuggestion> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val systemFilter: MedicalSystem? = null,
    val locationQuery: String = ""
) : MVIState {
    val filteredDoctors: List<DoctorSuggestion>
        get() {
            var result = allDoctors
            if (systemFilter != null) {
                result = result.filter { it.system == systemFilter }
            }
            if (locationQuery.isNotBlank()) {
                val q = locationQuery.lowercase()
                result = result.filter {
                    it.city?.lowercase()?.contains(q) == true ||
                        it.state?.lowercase()?.contains(q) == true ||
                        it.country?.lowercase()?.contains(q) == true
                }
            }
            return result
        }
}

sealed interface OrganDoctorsIntent : MVIIntent {
    data object Load : OrganDoctorsIntent
    data class SystemFilterChanged(val system: MedicalSystem?) : OrganDoctorsIntent
    data class LocationQueryChanged(val query: String) : OrganDoctorsIntent
    data object NavigateBack : OrganDoctorsIntent
}

sealed interface OrganDoctorsEffect : MVIEffect {
    data object NavigateBack : OrganDoctorsEffect
    data class ShowError(val message: String) : OrganDoctorsEffect
}
