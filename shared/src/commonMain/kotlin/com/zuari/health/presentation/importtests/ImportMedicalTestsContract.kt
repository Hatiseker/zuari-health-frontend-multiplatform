package com.zuari.health.presentation.importtests

import com.zuari.health.domain.model.ImportPreview
import com.zuari.health.presentation.mvi.MVIEffect
import com.zuari.health.presentation.mvi.MVIIntent
import com.zuari.health.presentation.mvi.MVIState

enum class ImportStep { SELECT_FILE, PREVIEW, CONFIRMED }

data class ImportMedicalTestsState(
    val step: ImportStep = ImportStep.SELECT_FILE,
    val selectedFilename: String? = null,
    val preview: ImportPreview? = null,
    val isLoading: Boolean = false,
    val error: String? = null
) : MVIState

sealed interface ImportMedicalTestsIntent : MVIIntent {
    data class FileSelected(val bytes: ByteArray, val filename: String) : ImportMedicalTestsIntent
    data object ConfirmImport : ImportMedicalTestsIntent
    data object Reset : ImportMedicalTestsIntent
    data object NavigateBack : ImportMedicalTestsIntent
}

sealed interface ImportMedicalTestsEffect : MVIEffect {
    data object NavigateBack : ImportMedicalTestsEffect
    data class ShowError(val message: String) : ImportMedicalTestsEffect
}
