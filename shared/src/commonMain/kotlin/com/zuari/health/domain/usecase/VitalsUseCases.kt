package com.zuari.health.domain.usecase

import com.zuari.health.data.repository.VitalsRepositoryContract
import com.zuari.health.domain.model.DomainResult
import com.zuari.health.domain.model.VitalDatum
import com.zuari.health.domain.model.VitalType
import com.zuari.health.domain.model.VitalsData

class GetLatestVitalsUseCase(private val repo: VitalsRepositoryContract) {
    suspend operator fun invoke(patientId: String): DomainResult<VitalsData> =
        repo.getLatestVitals(patientId)
}

class SaveVitalsUseCase(private val repo: VitalsRepositoryContract) {
    suspend operator fun invoke(
        patientId: String,
        vitals: Map<VitalType, VitalDatum>
    ): DomainResult<Unit> {
        if (vitals.isEmpty()) return DomainResult.Error("At least one vital sign is required")
        return repo.saveVitals(patientId, vitals)
    }
}
