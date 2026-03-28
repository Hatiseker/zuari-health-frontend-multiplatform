package com.zuari.health.presentation.medicaltests

import com.zuari.health.domain.model.PatientMedicalTest
import com.zuari.health.presentation.mvi.MVIEffect
import com.zuari.health.presentation.mvi.MVIIntent
import com.zuari.health.presentation.mvi.MVIState

data class PatientMedicalTestsState(
    val tests: List<PatientMedicalTest> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    // Add/Edit dialog
    val showDialog: Boolean = false,
    val editingTestId: String? = null,
    val formTestName: String = "",
    val formTestResult: String = "",
    val formTestReferenceRange: String = "",
    val formTestUnit: String = "",
    val formOrgan: String = "",
    val formCategory: String = "",
    val formMedicalBranch: String = "",
    val formReportDate: String = "",
    val formTestingLab: String = "",
    val formReferringDr: String = "",
    val formTestFinding: String = "",
    val formTestOpinion: String = "",
    val isSaving: Boolean = false
) : MVIState

sealed interface PatientMedicalTestsIntent : MVIIntent {
    data object Load : PatientMedicalTestsIntent
    data object AddTestClicked : PatientMedicalTestsIntent
    data class EditTestClicked(val test: PatientMedicalTest) : PatientMedicalTestsIntent
    data class DeleteTestClicked(val testId: String) : PatientMedicalTestsIntent
    data object DismissDialog : PatientMedicalTestsIntent
    data class FormTestNameChanged(val v: String) : PatientMedicalTestsIntent
    data class FormTestResultChanged(val v: String) : PatientMedicalTestsIntent
    data class FormTestReferenceRangeChanged(val v: String) : PatientMedicalTestsIntent
    data class FormTestUnitChanged(val v: String) : PatientMedicalTestsIntent
    data class FormOrganChanged(val v: String) : PatientMedicalTestsIntent
    data class FormCategoryChanged(val v: String) : PatientMedicalTestsIntent
    data class FormMedicalBranchChanged(val v: String) : PatientMedicalTestsIntent
    data class FormReportDateChanged(val v: String) : PatientMedicalTestsIntent
    data class FormTestingLabChanged(val v: String) : PatientMedicalTestsIntent
    data class FormReferringDrChanged(val v: String) : PatientMedicalTestsIntent
    data class FormTestFindingChanged(val v: String) : PatientMedicalTestsIntent
    data class FormTestOpinionChanged(val v: String) : PatientMedicalTestsIntent
    data object SaveTest : PatientMedicalTestsIntent
    data object NavigateToImport : PatientMedicalTestsIntent
    data object NavigateBack : PatientMedicalTestsIntent
}

sealed interface PatientMedicalTestsEffect : MVIEffect {
    data object NavigateBack : PatientMedicalTestsEffect
    data class NavigateToImport(val patientId: String) : PatientMedicalTestsEffect
    data class ShowError(val message: String) : PatientMedicalTestsEffect
    data class ShowToast(val message: String) : PatientMedicalTestsEffect
}
