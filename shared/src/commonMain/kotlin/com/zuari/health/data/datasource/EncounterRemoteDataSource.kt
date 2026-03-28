package com.zuari.health.data.datasource

import com.zuari.health.core.network.ApiClient
import com.zuari.health.core.network.ApiResult
import com.zuari.health.data.model.CreateEncounterRequestDto
import com.zuari.health.data.model.EncounterDto

class EncounterRemoteDataSource(private val apiClient: ApiClient) {

    suspend fun createEncounter(request: CreateEncounterRequestDto): ApiResult<EncounterDto> =
        apiClient.post("/api/encounters", request)
}
