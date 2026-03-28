package com.zuari.health.domain.usecase

import com.zuari.health.data.repository.AiAnalysisRepositoryContract
import com.zuari.health.domain.model.AiAnalysisResult
import com.zuari.health.domain.model.DoctorSuggestion
import com.zuari.health.domain.model.DomainResult
import com.zuari.health.domain.model.OrganComparison
import com.zuari.health.domain.model.OrganHealthStatus

class RunInitialAnalysisUseCase(private val repo: AiAnalysisRepositoryContract) {
    suspend operator fun invoke(patientId: String): DomainResult<AiAnalysisResult> =
        repo.runInitialAnalysis(patientId)
}

class GetHealthStatusUseCase(private val repo: AiAnalysisRepositoryContract) {
    suspend operator fun invoke(patientId: String): DomainResult<List<OrganHealthStatus>> =
        repo.getHealthStatus(patientId)
}

class GetOrganComparisonUseCase(private val repo: AiAnalysisRepositoryContract) {
    suspend operator fun invoke(patientId: String): DomainResult<OrganComparison> =
        repo.getOrganComparison(patientId)
}

class GetAiDoctorsUseCase(private val repo: AiAnalysisRepositoryContract) {
    suspend operator fun invoke(
        organ: String,
        system: String? = null,
        patientId: String? = null,
        state: String? = null,
        country: String? = null,
        scope: String? = null
    ): DomainResult<List<DoctorSuggestion>> =
        repo.getAiDoctors(organ, system, patientId, state, country, scope)
}
