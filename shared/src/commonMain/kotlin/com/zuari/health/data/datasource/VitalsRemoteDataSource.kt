package com.zuari.health.data.datasource

import com.zuari.health.core.network.ApiClient
import com.zuari.health.core.network.ApiResult
import com.zuari.health.data.model.SaveVitalRequestItemDto
import com.zuari.health.data.model.VitalsResponseDto

class VitalsRemoteDataSource(private val apiClient: ApiClient) {

    suspend fun getLatestVitals(patientId: String): ApiResult<VitalsResponseDto> =
        apiClient.get("/api/patients/$patientId/vitals/latest")

    suspend fun saveVitals(request: List<SaveVitalRequestItemDto>): ApiResult<Unit> =
        apiClient.post("/api/vitals", request)
}
