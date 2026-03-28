package com.zuari.health.data.datasource

import com.zuari.health.core.network.ApiClient
import com.zuari.health.core.network.ApiResult
import com.zuari.health.data.model.AiAnalysisResultDto
import com.zuari.health.data.model.DoctorsResponseDto
import com.zuari.health.data.model.OrganComparisonDto
import com.zuari.health.data.model.OrganHealthStatusListDto
import kotlinx.serialization.json.JsonObject

class AiAnalysisRemoteDataSource(private val apiClient: ApiClient) {

    suspend fun runInitialAnalysis(patientId: String): ApiResult<AiAnalysisResultDto> =
        apiClient.post("/api/patients/$patientId/initial-analysis", JsonObject(emptyMap()))

    suspend fun getHealthStatus(patientId: String): ApiResult<OrganHealthStatusListDto> =
        apiClient.get("/api/patients/$patientId/health-status")

    suspend fun getOrganComparison(patientId: String): ApiResult<OrganComparisonDto> =
        apiClient.get("/api/patients/$patientId/organ-comparison")

    suspend fun getAiDoctors(
        organ: String,
        system: String? = null,
        patientId: String? = null,
        state: String? = null,
        country: String? = null,
        scope: String? = null
    ): ApiResult<DoctorsResponseDto> {
        val params = buildList {
            system?.let { add("system=$it") }
            patientId?.let { add("patientId=$it") }
            state?.let { add("state=$it") }
            country?.let { add("country=$it") }
            scope?.let { add("scope=$it") }
        }
        val query = if (params.isEmpty()) "" else "?${params.joinToString("&")}"
        return apiClient.get("/api/organs/$organ/ai-doctors$query")
    }
}
