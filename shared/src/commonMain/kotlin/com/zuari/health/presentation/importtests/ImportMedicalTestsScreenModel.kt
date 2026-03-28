package com.zuari.health.presentation.importtests

import com.zuari.health.domain.model.DomainResult
import com.zuari.health.domain.usecase.ConfirmImportUseCase
import com.zuari.health.domain.usecase.PreviewImportUseCase
import com.zuari.health.presentation.mvi.BaseMVIScreenModel
import kotlinx.coroutines.launch
import cafe.adriel.voyager.core.model.screenModelScope

class ImportMedicalTestsScreenModel(
    private val patientId: String,
    private val previewImportUseCase: PreviewImportUseCase,
    private val confirmImportUseCase: ConfirmImportUseCase
) : BaseMVIScreenModel<ImportMedicalTestsState, ImportMedicalTestsIntent, ImportMedicalTestsEffect>(
    initialState = ImportMedicalTestsState()
) {

    override fun handleIntent(intent: ImportMedicalTestsIntent) {
        when (intent) {
            is ImportMedicalTestsIntent.FileSelected -> previewFile(intent.bytes, intent.filename)
            ImportMedicalTestsIntent.ConfirmImport -> confirmImport()
            ImportMedicalTestsIntent.Reset -> updateState { ImportMedicalTestsState() }
            ImportMedicalTestsIntent.NavigateBack -> sendEffect(ImportMedicalTestsEffect.NavigateBack)
        }
    }

    private fun previewFile(bytes: ByteArray, filename: String) {
        updateState { copy(isLoading = true, error = null, selectedFilename = filename) }
        screenModelScope.launch {
            when (val result = previewImportUseCase(bytes, filename)) {
                is DomainResult.Success ->
                    updateState { copy(isLoading = false, preview = result.data, step = ImportStep.PREVIEW) }
                is DomainResult.Error ->
                    updateState { copy(isLoading = false, error = result.message) }
                else -> updateState { copy(isLoading = false) }
            }
        }
    }

    private fun confirmImport() {
        val preview = state.value.preview ?: return
        if (preview.rows.isEmpty()) {
            sendEffect(ImportMedicalTestsEffect.ShowError("No rows to import"))
            return
        }
        updateState { copy(isLoading = true) }
        screenModelScope.launch {
            when (val result = confirmImportUseCase(patientId, preview.rows)) {
                is DomainResult.Success ->
                    updateState { copy(isLoading = false, step = ImportStep.CONFIRMED) }
                is DomainResult.Error -> {
                    updateState { copy(isLoading = false) }
                    sendEffect(ImportMedicalTestsEffect.ShowError(result.message))
                }
                else -> updateState { copy(isLoading = false) }
            }
        }
    }
}
