package com.zuari.health.domain.usecase

import com.zuari.health.data.repository.MedicalTestRepositoryContract
import com.zuari.health.domain.model.DomainResult
import com.zuari.health.domain.model.ImportPreview
import com.zuari.health.domain.model.PatientMedicalTest

class GetMedicalTestsUseCase(private val repo: MedicalTestRepositoryContract) {
    suspend operator fun invoke(patientId: String): DomainResult<List<PatientMedicalTest>> =
        repo.getMedicalTests(patientId)
}

class CreateMedicalTestUseCase(private val repo: MedicalTestRepositoryContract) {
    suspend operator fun invoke(test: PatientMedicalTest): DomainResult<PatientMedicalTest> {
        if (test.testName.isBlank()) return DomainResult.Error("Test name is required")
        return repo.createMedicalTest(test)
    }
}

class UpdateMedicalTestUseCase(private val repo: MedicalTestRepositoryContract) {
    suspend operator fun invoke(testId: String, test: PatientMedicalTest): DomainResult<PatientMedicalTest> =
        repo.updateMedicalTest(testId, test)
}

class DeleteMedicalTestUseCase(private val repo: MedicalTestRepositoryContract) {
    suspend operator fun invoke(testId: String): DomainResult<Unit> =
        repo.deleteMedicalTest(testId)
}

class PreviewImportUseCase(private val repo: MedicalTestRepositoryContract) {
    suspend operator fun invoke(bytes: ByteArray, filename: String): DomainResult<ImportPreview> =
        repo.previewImport(bytes, filename)
}

class ConfirmImportUseCase(private val repo: MedicalTestRepositoryContract) {
    suspend operator fun invoke(patientId: String, rows: List<PatientMedicalTest>): DomainResult<Unit> =
        repo.confirmImport(patientId, rows)
}
