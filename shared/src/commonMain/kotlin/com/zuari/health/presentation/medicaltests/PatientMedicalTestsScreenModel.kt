package com.zuari.health.presentation.medicaltests

import com.zuari.health.domain.model.DomainResult
import com.zuari.health.domain.model.PatientMedicalTest
import com.zuari.health.domain.usecase.CreateMedicalTestUseCase
import com.zuari.health.domain.usecase.DeleteMedicalTestUseCase
import com.zuari.health.domain.usecase.GetMedicalTestsUseCase
import com.zuari.health.domain.usecase.UpdateMedicalTestUseCase
import com.zuari.health.presentation.mvi.BaseMVIScreenModel
import kotlinx.coroutines.launch
import cafe.adriel.voyager.core.model.screenModelScope
import kotlinx.datetime.LocalDate

class PatientMedicalTestsScreenModel(
    private val patientId: String,
    private val getMedicalTestsUseCase: GetMedicalTestsUseCase,
    private val createMedicalTestUseCase: CreateMedicalTestUseCase,
    private val updateMedicalTestUseCase: UpdateMedicalTestUseCase,
    private val deleteMedicalTestUseCase: DeleteMedicalTestUseCase
) : BaseMVIScreenModel<PatientMedicalTestsState, PatientMedicalTestsIntent, PatientMedicalTestsEffect>(
    initialState = PatientMedicalTestsState()
) {

    init {
        dispatch(PatientMedicalTestsIntent.Load)
    }

    override fun handleIntent(intent: PatientMedicalTestsIntent) {
        when (intent) {
            PatientMedicalTestsIntent.Load -> load()
            PatientMedicalTestsIntent.AddTestClicked -> updateState {
                copy(
                    showDialog = true, editingTestId = null,
                    formTestName = "", formTestResult = "", formTestReferenceRange = "",
                    formTestUnit = "", formOrgan = "", formCategory = "", formMedicalBranch = "",
                    formReportDate = "", formTestingLab = "", formReferringDr = "",
                    formTestFinding = "", formTestOpinion = ""
                )
            }
            is PatientMedicalTestsIntent.EditTestClicked -> populateFormForEdit(intent.test)
            is PatientMedicalTestsIntent.DeleteTestClicked -> deleteTest(intent.testId)
            PatientMedicalTestsIntent.DismissDialog -> updateState { copy(showDialog = false) }
            is PatientMedicalTestsIntent.FormTestNameChanged -> updateState { copy(formTestName = intent.v) }
            is PatientMedicalTestsIntent.FormTestResultChanged -> updateState { copy(formTestResult = intent.v) }
            is PatientMedicalTestsIntent.FormTestReferenceRangeChanged -> updateState { copy(formTestReferenceRange = intent.v) }
            is PatientMedicalTestsIntent.FormTestUnitChanged -> updateState { copy(formTestUnit = intent.v) }
            is PatientMedicalTestsIntent.FormOrganChanged -> updateState { copy(formOrgan = intent.v) }
            is PatientMedicalTestsIntent.FormCategoryChanged -> updateState { copy(formCategory = intent.v) }
            is PatientMedicalTestsIntent.FormMedicalBranchChanged -> updateState { copy(formMedicalBranch = intent.v) }
            is PatientMedicalTestsIntent.FormReportDateChanged -> updateState { copy(formReportDate = intent.v) }
            is PatientMedicalTestsIntent.FormTestingLabChanged -> updateState { copy(formTestingLab = intent.v) }
            is PatientMedicalTestsIntent.FormReferringDrChanged -> updateState { copy(formReferringDr = intent.v) }
            is PatientMedicalTestsIntent.FormTestFindingChanged -> updateState { copy(formTestFinding = intent.v) }
            is PatientMedicalTestsIntent.FormTestOpinionChanged -> updateState { copy(formTestOpinion = intent.v) }
            PatientMedicalTestsIntent.SaveTest -> saveTest()
            PatientMedicalTestsIntent.NavigateToImport ->
                sendEffect(PatientMedicalTestsEffect.NavigateToImport(patientId))
            PatientMedicalTestsIntent.NavigateBack ->
                sendEffect(PatientMedicalTestsEffect.NavigateBack)
        }
    }

    private fun load() {
        updateState { copy(isLoading = true, error = null) }
        screenModelScope.launch {
            when (val result = getMedicalTestsUseCase(patientId)) {
                is DomainResult.Success ->
                    updateState { copy(isLoading = false, tests = result.data) }
                is DomainResult.Error ->
                    updateState { copy(isLoading = false, error = result.message) }
                else -> updateState { copy(isLoading = false) }
            }
        }
    }

    private fun populateFormForEdit(test: PatientMedicalTest) {
        updateState {
            copy(
                showDialog = true,
                editingTestId = test.id,
                formTestName = test.testName,
                formTestResult = test.testResult ?: "",
                formTestReferenceRange = test.testReferenceRange ?: "",
                formTestUnit = test.testUnit ?: "",
                formOrgan = test.organ ?: "",
                formCategory = test.category ?: "",
                formMedicalBranch = test.medicalBranch ?: "",
                formReportDate = test.reportDate?.toString() ?: "",
                formTestingLab = test.testingLab ?: "",
                formReferringDr = test.referringDr ?: "",
                formTestFinding = test.testFinding ?: "",
                formTestOpinion = test.testOpinion ?: ""
            )
        }
    }

    private fun saveTest() {
        val s = state.value
        if (s.formTestName.isBlank()) {
            sendEffect(PatientMedicalTestsEffect.ShowError("Test name is required"))
            return
        }
        updateState { copy(isSaving = true) }
        val reportDate = s.formReportDate.ifBlank { null }?.let {
            runCatching { LocalDate.parse(it) }.getOrNull()
        }
        val test = PatientMedicalTest(
            id = s.editingTestId ?: "",
            patientId = patientId,
            testName = s.formTestName.trim(),
            testResult = s.formTestResult.ifBlank { null },
            testReferenceRange = s.formTestReferenceRange.ifBlank { null },
            testUnit = s.formTestUnit.ifBlank { null },
            organ = s.formOrgan.ifBlank { null },
            category = s.formCategory.ifBlank { null },
            medicalBranch = s.formMedicalBranch.ifBlank { null },
            reportDate = reportDate,
            testingLab = s.formTestingLab.ifBlank { null },
            referringDr = s.formReferringDr.ifBlank { null },
            testFinding = s.formTestFinding.ifBlank { null },
            testOpinion = s.formTestOpinion.ifBlank { null }
        )
        screenModelScope.launch {
            val result = if (s.editingTestId != null) {
                updateMedicalTestUseCase(s.editingTestId, test)
            } else {
                createMedicalTestUseCase(test)
            }
            when (result) {
                is DomainResult.Success -> {
                    updateState { copy(isSaving = false, showDialog = false) }
                    sendEffect(PatientMedicalTestsEffect.ShowToast(
                        if (s.editingTestId != null) "Test updated" else "Test added"
                    ))
                    load()
                }
                is DomainResult.Error -> {
                    updateState { copy(isSaving = false) }
                    sendEffect(PatientMedicalTestsEffect.ShowError(result.message))
                }
                else -> updateState { copy(isSaving = false) }
            }
        }
    }

    private fun deleteTest(testId: String) {
        screenModelScope.launch {
            when (val result = deleteMedicalTestUseCase(testId)) {
                is DomainResult.Success -> {
                    sendEffect(PatientMedicalTestsEffect.ShowToast("Test deleted"))
                    load()
                }
                is DomainResult.Error ->
                    sendEffect(PatientMedicalTestsEffect.ShowError(result.message))
                else -> {}
            }
        }
    }
}
