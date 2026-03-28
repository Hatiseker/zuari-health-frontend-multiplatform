package com.zuari.health.domain.model

import kotlinx.datetime.LocalDate

data class PatientMedicalTest(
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
    val reportDate: LocalDate? = null,
    val testingLab: String? = null
)

data class ImportPatientIdentity(
    val patientName: String? = null,
    val dob: String? = null,
    val gender: String? = null
)

data class ImportPatientGroup(
    val identity: ImportPatientIdentity? = null,
    val rows: List<PatientMedicalTest> = emptyList(),
    val suggestedPatientId: String? = null,
    val suggestedMatchType: String? = null
)

data class ImportPreview(
    val startedFromPatientId: String? = null,
    val groups: List<ImportPatientGroup> = emptyList()
) {
    val rows: List<PatientMedicalTest> get() = groups.flatMap { it.rows }
}
