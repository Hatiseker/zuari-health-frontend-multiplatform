package com.zuari.health.data.datasource

import com.zuari.health.core.network.ApiClient
import com.zuari.health.core.network.ApiResult
import com.zuari.health.core.network.postMultipart
import com.zuari.health.data.model.ConfirmImportRequestDto
import com.zuari.health.data.model.CreateMedicalTestRequestDto
import com.zuari.health.data.model.ImportPreviewDto
import com.zuari.health.data.model.MedicalTestDto
class MedicalTestRemoteDataSource(private val apiClient: ApiClient) {

    suspend fun getMedicalTests(patientId: String): ApiResult<List<MedicalTestDto>> =
        apiClient.get("/api/patientMedTests/$patientId")

    suspend fun createMedicalTest(request: CreateMedicalTestRequestDto): ApiResult<MedicalTestDto> =
        apiClient.post("/api/patientMedTests", request)

    suspend fun updateMedicalTest(
        testId: String,
        request: CreateMedicalTestRequestDto
    ): ApiResult<MedicalTestDto> =
        apiClient.patch("/api/patientMedTests/$testId", request)

    suspend fun deleteMedicalTest(testId: String): ApiResult<Unit> =
        apiClient.delete("/api/patientMedTests/$testId")

    suspend fun previewImport(
        bytes: ByteArray,
        filename: String,
        startedFromPatientId: String? = null
    ): ApiResult<ImportPreviewDto> = apiClient.postMultipart(
        path = "/api/import/preview",
        fieldName = "file",
        bytes = bytes,
        filename = filename,
        contentType = when {
            filename.endsWith(".pdf", ignoreCase = true) -> "application/pdf"
            filename.endsWith(".xlsx", ignoreCase = true) ->
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            filename.endsWith(".xls", ignoreCase = true) -> "application/vnd.ms-excel"
            else -> "application/octet-stream"
        },
        extraFields = buildMap {
            startedFromPatientId?.let { put("startedFromPatientId", it) }
        }
    )

    suspend fun confirmImport(request: ConfirmImportRequestDto): ApiResult<Unit> =
        apiClient.post("/api/import/confirm", request)
}
