package com.zuari.health.data.repository

import com.zuari.health.core.network.ApiResult
import com.zuari.health.data.datasource.AiAnalysisRemoteDataSource
import com.zuari.health.data.model.AnalyzedTestDto
import com.zuari.health.data.model.AiAnalysisResultDto
import com.zuari.health.data.model.OrganHealthStatusDto
import com.zuari.health.data.model.OrganTestComparisonDto
import com.zuari.health.domain.model.AiAnalysisResult
import com.zuari.health.domain.model.AnalyzedTest
import com.zuari.health.domain.model.DomainResult
import com.zuari.health.domain.model.DoctorSuggestion
import com.zuari.health.domain.model.MedicalSystem
import com.zuari.health.domain.model.OrganComparison
import com.zuari.health.domain.model.OrganHealthStatus
import com.zuari.health.domain.model.OrganStatus
import com.zuari.health.domain.model.OrganTestComparison

interface AiAnalysisRepositoryContract {
    suspend fun runInitialAnalysis(patientId: String): DomainResult<AiAnalysisResult>
    suspend fun getHealthStatus(patientId: String): DomainResult<List<OrganHealthStatus>>
    suspend fun getOrganComparison(patientId: String): DomainResult<OrganComparison>
    suspend fun getAiDoctors(
        organ: String,
        system: String? = null,
        patientId: String? = null,
        state: String? = null,
        country: String? = null,
        scope: String? = null
    ): DomainResult<List<DoctorSuggestion>>
}

class AiAnalysisRepository(
    private val remote: AiAnalysisRemoteDataSource
) : AiAnalysisRepositoryContract {

    override suspend fun runInitialAnalysis(patientId: String): DomainResult<AiAnalysisResult> =
        when (val result = remote.runInitialAnalysis(patientId)) {
            is ApiResult.Success -> DomainResult.Success(result.data.toDomain())
            is ApiResult.Error -> DomainResult.Error(result.exception.message ?: "Failed to run analysis")
        }

    override suspend fun getHealthStatus(patientId: String): DomainResult<List<OrganHealthStatus>> =
        when (val result = remote.getHealthStatus(patientId)) {
            is ApiResult.Success -> DomainResult.Success(result.data.allOrgans.map { it.toDomain() })
            is ApiResult.Error -> DomainResult.Error(result.exception.message ?: "Failed to get health status")
        }

    override suspend fun getOrganComparison(patientId: String): DomainResult<OrganComparison> =
        when (val result = remote.getOrganComparison(patientId)) {
            is ApiResult.Success -> DomainResult.Success(
                OrganComparison(
                    organ = result.data.organ,
                    tests = result.data.tests.map { it.toDomain() }
                )
            )
            is ApiResult.Error -> DomainResult.Error(result.exception.message ?: "Failed to get organ comparison")
        }

    override suspend fun getAiDoctors(
        organ: String,
        system: String?,
        patientId: String?,
        state: String?,
        country: String?,
        scope: String?
    ): DomainResult<List<DoctorSuggestion>> =
        when (val result = remote.getAiDoctors(organ, system, patientId, state, country, scope)) {
            is ApiResult.Success -> DomainResult.Success(
                result.data.allDoctors.map { dto ->
                    DoctorSuggestion(
                        name = dto.name,
                        speciality = dto.speciality,
                        system = MedicalSystem.fromString(dto.system),
                        organ = dto.organ,
                        city = dto.city,
                        state = dto.state,
                        country = dto.country,
                        hospitalOrClinic = dto.hospitalOrClinic,
                        experienceYears = dto.experienceYears,
                        ratingText = dto.ratingText,
                        confidence = dto.confidence,
                        email = dto.email,
                        phoneNumber = dto.phoneNumber,
                        fullAddress = dto.fullAddress
                    )
                }
            )
            is ApiResult.Error -> DomainResult.Error(result.exception.message ?: "Failed to get AI doctors")
        }
}

private fun AiAnalysisResultDto.toDomain(): AiAnalysisResult = AiAnalysisResult(
    healthStatusOverview = healthStatusOverview,
    riskFlags = riskFlags,
    recommendedTests = recommendedTests,
    possibleDifferentials = possibleDifferentials,
    medicationConsiderations = medicationConsiderations,
    referralRecommendations = referralRecommendations,
    triageLevel = triageLevel,
    disclaimer = disclaimer
)

private fun OrganHealthStatusDto.toDomain(): OrganHealthStatus = OrganHealthStatus(
    organ = organ,
    status = OrganStatus.fromString(status),
    healthIndex = healthIndex,
    summary = summary,
    topAbnormalTests = topAbnormalTests.map { it.toDomain() },
    allTests = allTests.map { it.toDomain() }
)

private fun AnalyzedTestDto.toDomain(): AnalyzedTest = AnalyzedTest(
    testName = testName ?: "",
    testResult = testResult,
    referenceRange = referenceRange,
    severity = severity,
    reportDate = reportDate
)

private fun OrganTestComparisonDto.toDomain(): OrganTestComparison = OrganTestComparison(
    testName = testName,
    status = status,
    normalRange = normalRange,
    patientValue = patientValue,
    recommendation = recommendation
)
