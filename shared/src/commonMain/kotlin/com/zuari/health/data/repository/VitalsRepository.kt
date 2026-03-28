package com.zuari.health.data.repository

import com.zuari.health.core.network.ApiResult
import com.zuari.health.data.datasource.VitalsRemoteDataSource
import com.zuari.health.data.model.SaveVitalRequestItemDto
import com.zuari.health.data.model.VitalDatumDto
import com.zuari.health.domain.model.DomainResult
import com.zuari.health.domain.model.VitalDatum
import com.zuari.health.domain.model.VitalType
import com.zuari.health.domain.model.VitalsData
import kotlinx.datetime.Instant

interface VitalsRepositoryContract {
    suspend fun getLatestVitals(patientId: String): DomainResult<VitalsData>
    suspend fun saveVitals(patientId: String, vitals: Map<VitalType, VitalDatum>): DomainResult<Unit>
}

class VitalsRepository(private val remote: VitalsRemoteDataSource) : VitalsRepositoryContract {

    override suspend fun getLatestVitals(patientId: String): DomainResult<VitalsData> =
        when (val result = remote.getLatestVitals(patientId)) {
            is ApiResult.Success -> {
                val vitalsMap = result.data.vitals.entries.mapNotNull { (key, dto) ->
                    val type = VitalType.entries.firstOrNull { it.name == key } ?: return@mapNotNull null
                    type to dto.toDomain()
                }.toMap()
                DomainResult.Success(vitalsMap)
            }
            is ApiResult.Error -> DomainResult.Error(result.exception.message ?: "Failed to get vitals")
        }

    override suspend fun saveVitals(patientId: String, vitals: Map<VitalType, VitalDatum>): DomainResult<Unit> {
        val request = vitals.entries.map { (type, datum) ->
            SaveVitalRequestItemDto(
                patientId = patientId,
                type = type.apiKey,
                valueNumeric = datum.valueNumeric,
                valueText = datum.valueText,
                unit = datum.unit,
                source = "MANUAL"
            )
        }
        return when (val result = remote.saveVitals(request)) {
            is ApiResult.Success -> DomainResult.Success(Unit)
            is ApiResult.Error -> DomainResult.Error(result.exception.message ?: "Failed to save vitals")
        }
    }
}

private fun VitalDatumDto.toDomain(): VitalDatum = VitalDatum(
    valueNumeric = valueNumeric,
    valueText = valueText,
    unit = unit,
    recordedAt = at?.let { try { Instant.parse(it) } catch (e: Exception) { null } }
)
