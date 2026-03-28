package com.zuari.health.data.repository

import com.zuari.health.core.network.ApiResult
import com.zuari.health.data.datasource.MedicalTestRemoteDataSource
import com.zuari.health.data.model.ConfirmImportGroupDto
import com.zuari.health.data.model.ConfirmImportRequestDto
import com.zuari.health.data.model.CreateMedicalTestRequestDto
import com.zuari.health.data.model.ImportIdentityDto
import com.zuari.health.data.model.MedicalTestDto
import com.zuari.health.domain.model.DomainResult
import com.zuari.health.domain.model.ImportPatientGroup
import com.zuari.health.domain.model.ImportPatientIdentity
import com.zuari.health.domain.model.ImportPreview
import com.zuari.health.domain.model.PatientMedicalTest
import kotlinx.datetime.LocalDate

interface MedicalTestRepositoryContract {
    suspend fun getMedicalTests(patientId: String): DomainResult<List<PatientMedicalTest>>
    suspend fun createMedicalTest(test: PatientMedicalTest): DomainResult<PatientMedicalTest>
    suspend fun updateMedicalTest(testId: String, test: PatientMedicalTest): DomainResult<PatientMedicalTest>
    suspend fun deleteMedicalTest(testId: String): DomainResult<Unit>
    suspend fun previewImport(bytes: ByteArray, filename: String, startedFromPatientId: String? = null): DomainResult<ImportPreview>
    suspend fun confirmImport(patientId: String, rows: List<PatientMedicalTest>): DomainResult<Unit>
}

class MedicalTestRepository(
    private val remote: MedicalTestRemoteDataSource
) : MedicalTestRepositoryContract {

    override suspend fun getMedicalTests(patientId: String): DomainResult<List<PatientMedicalTest>> =
        when (val result = remote.getMedicalTests(patientId)) {
            is ApiResult.Success -> DomainResult.Success(result.data.map { it.toDomain() })
            is ApiResult.Error -> DomainResult.Error(result.exception.message ?: "Failed to get tests")
        }

    override suspend fun createMedicalTest(test: PatientMedicalTest): DomainResult<PatientMedicalTest> =
        when (val result = remote.createMedicalTest(test.toCreateRequest())) {
            is ApiResult.Success -> DomainResult.Success(result.data.toDomain())
            is ApiResult.Error -> DomainResult.Error(result.exception.message ?: "Failed to create test")
        }

    override suspend fun updateMedicalTest(
        testId: String, test: PatientMedicalTest
    ): DomainResult<PatientMedicalTest> =
        when (val result = remote.updateMedicalTest(testId, test.toCreateRequest())) {
            is ApiResult.Success -> DomainResult.Success(result.data.toDomain())
            is ApiResult.Error -> DomainResult.Error(result.exception.message ?: "Failed to update test")
        }

    override suspend fun deleteMedicalTest(testId: String): DomainResult<Unit> =
        when (val result = remote.deleteMedicalTest(testId)) {
            is ApiResult.Success -> DomainResult.Success(Unit)
            is ApiResult.Error -> DomainResult.Error(result.exception.message ?: "Failed to delete test")
        }

    override suspend fun previewImport(
        bytes: ByteArray,
        filename: String,
        startedFromPatientId: String?
    ): DomainResult<ImportPreview> =
        when (val result = remote.previewImport(bytes, filename, startedFromPatientId)) {
            is ApiResult.Success -> DomainResult.Success(
                ImportPreview(
                    startedFromPatientId = result.data.startedFromPatientId,
                    groups = result.data.groups.map { group ->
                        ImportPatientGroup(
                            identity = group.identity?.let {
                                ImportPatientIdentity(patientName = it.patientName, dob = it.dob, gender = it.gender)
                            },
                            rows = group.rows.map { it.toDomain() },
                            suggestedPatientId = group.suggestedPatientId,
                            suggestedMatchType = group.suggestedMatchType
                        )
                    }
                )
            )
            is ApiResult.Error -> DomainResult.Error(result.exception.message ?: "Failed to preview import")
        }

    override suspend fun confirmImport(patientId: String, rows: List<PatientMedicalTest>): DomainResult<Unit> {
        val request = ConfirmImportRequestDto(
            startedFromPatientId = patientId,
            groups = listOf(
                ConfirmImportGroupDto(
                    patientId = patientId,
                    createNewPatient = false,
                    rows = rows.map { it.toMedicalTestDto() }
                )
            )
        )
        return when (val result = remote.confirmImport(request)) {
            is ApiResult.Success -> DomainResult.Success(Unit)
            is ApiResult.Error -> DomainResult.Error(result.exception.message ?: "Failed to confirm import")
        }
    }
}

private fun MedicalTestDto.toDomain(): PatientMedicalTest = PatientMedicalTest(
    id = id,
    patientId = patientId,
    patientName = patientName,
    patientAge = patientAge,
    medicalBranch = medicalBranch,
    category = category,
    organ = organ,
    code = code,
    testName = testName,
    testResult = testResult,
    testReferenceRange = testReferenceRange,
    testUnit = testUnit,
    testFinding = testFinding,
    testOpinion = testOpinion,
    referringDr = referringDr,
    reportDate = reportDate?.toLocalDateOrNull(),
    testingLab = testingLab
)

private fun PatientMedicalTest.toCreateRequest(): CreateMedicalTestRequestDto = CreateMedicalTestRequestDto(
    patientId = patientId,
    testName = testName,
    testResult = testResult,
    testReferenceRange = testReferenceRange,
    testUnit = testUnit,
    organ = organ,
    category = category,
    medicalBranch = medicalBranch,
    code = code,
    testFinding = testFinding,
    testOpinion = testOpinion,
    referringDr = referringDr,
    reportDate = reportDate?.toString(),
    testingLab = testingLab,
    patientName = patientName,
    patientAge = patientAge
)

private fun PatientMedicalTest.toMedicalTestDto(): MedicalTestDto = MedicalTestDto(
    id = id,
    patientId = patientId,
    patientName = patientName,
    patientAge = patientAge,
    medicalBranch = medicalBranch,
    category = category,
    organ = organ,
    code = code,
    testName = testName,
    testResult = testResult,
    testReferenceRange = testReferenceRange,
    testUnit = testUnit,
    testFinding = testFinding,
    testOpinion = testOpinion,
    referringDr = referringDr,
    reportDate = reportDate?.toString(),
    testingLab = testingLab
)

private fun String.toLocalDateOrNull(): LocalDate? = try {
    LocalDate.parse(this.substringBefore('T'))
} catch (e: Exception) { null }
