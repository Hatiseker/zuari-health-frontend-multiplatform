package com.zuari.health.data.model

import kotlinx.serialization.Serializable

@Serializable
data class MedicalTestDto(
    val id: String = "",
    val patientId: String,
    val patientName: String? = null,
    val patientAge: Int? = null,
    val medicalBranch: String? = null,
    val category: String? = null,
    val organ: String? = null,
    val code: String? = null,
    val testName: String,
    val testResult: String? = null,
    val testReferenceRange: String? = null,
    val testUnit: String? = null,
    val testFinding: String? = null,
    val testOpinion: String? = null,
    val referringDr: String? = null,
    val reportDate: String? = null,
    val testingLab: String? = null
)

@Serializable
data class MedicalTestListResponseDto(
    val items: List<MedicalTestDto> = emptyList(),
    val data: List<MedicalTestDto> = emptyList()
) {
    val allTests: List<MedicalTestDto> get() = if (items.isNotEmpty()) items else data
}

@Serializable
data class CreateMedicalTestRequestDto(
    val patientId: String,
    val testName: String,
    val testResult: String? = null,
    val testReferenceRange: String? = null,
    val testUnit: String? = null,
    val organ: String? = null,
    val category: String? = null,
    val medicalBranch: String? = null,
    val code: String? = null,
    val testFinding: String? = null,
    val testOpinion: String? = null,
    val referringDr: String? = null,
    val reportDate: String? = null,
    val testingLab: String? = null,
    val patientName: String? = null,
    val patientAge: Int? = null
)

@Serializable
data class ImportIdentityDto(
    val patientName: String? = null,
    val dob: String? = null,
    val gender: String? = null
)

@Serializable
data class ImportPreviewGroupDto(
    val identity: ImportIdentityDto? = null,
    val rows: List<MedicalTestDto> = emptyList(),
    val suggestedPatientId: String? = null,
    val suggestedMatchType: String? = null
)

@Serializable
data class ImportPreviewDto(
    val startedFromPatientId: String? = null,
    val groups: List<ImportPreviewGroupDto> = emptyList()
)

@Serializable
data class ConfirmImportGroupDto(
    val identity: ImportIdentityDto? = null,
    val patientId: String? = null,
    val createNewPatient: Boolean = false,
    val rows: List<MedicalTestDto> = emptyList()
)

@Serializable
data class ConfirmImportRequestDto(
    val startedFromPatientId: String? = null,
    val sourceType: String? = null,
    val fileName: String? = null,
    val groups: List<ConfirmImportGroupDto> = emptyList()
)
