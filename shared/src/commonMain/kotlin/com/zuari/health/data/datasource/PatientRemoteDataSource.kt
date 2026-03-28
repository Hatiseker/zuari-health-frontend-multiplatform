package com.zuari.health.data.datasource

import com.zuari.health.core.network.ApiClient
import com.zuari.health.core.network.ApiResult
import com.zuari.health.core.network.postMultipart
import com.zuari.health.data.model.CreatePatientRequestDto
import com.zuari.health.data.model.CreatePatientResponseDto
import com.zuari.health.data.model.PatientContactDto
import com.zuari.health.data.model.PatientDto
import com.zuari.health.data.model.UpdateContactRequestDto

class PatientRemoteDataSource(private val apiClient: ApiClient) {

    suspend fun getPatients(limit: Int = 200): ApiResult<List<PatientDto>> =
        apiClient.get("/api/patients?limit=$limit")

    suspend fun getPatient(id: String): ApiResult<PatientDto> =
        apiClient.get("/api/patients/$id")

    suspend fun createPatient(request: CreatePatientRequestDto): ApiResult<PatientDto> =
        apiClient.post("/api/patients", request)

    suspend fun updatePatient(id: String, request: CreatePatientRequestDto): ApiResult<PatientDto> =
        apiClient.patch("/api/patients/$id", request)

    suspend fun deletePatient(id: String): ApiResult<Unit> =
        apiClient.delete("/api/patients/$id")

    suspend fun uploadPhoto(
        patientId: String,
        bytes: ByteArray,
        filename: String
    ): ApiResult<Unit> = apiClient.postMultipart(
        path = "/api/patients/$patientId/photos",
        fieldName = "photo",
        bytes = bytes,
        filename = filename,
        contentType = when {
            filename.endsWith(".png", ignoreCase = true) -> "image/png"
            filename.endsWith(".jpg", ignoreCase = true) ||
                filename.endsWith(".jpeg", ignoreCase = true) -> "image/jpeg"
            else -> "image/jpeg"
        }
    )

    suspend fun getLatestPhotoBytes(patientId: String): ApiResult<ByteArray> =
        apiClient.get("/api/patients/$patientId/photos/latest")

    suspend fun getPrimaryContact(patientId: String): ApiResult<PatientContactDto> =
        apiClient.get("/api/patients/$patientId/primary-contact")

    suspend fun updateContact(
        contactId: String,
        request: UpdateContactRequestDto
    ): ApiResult<PatientContactDto> =
        apiClient.patch("/api/patients/contacts/$contactId", request)
}
