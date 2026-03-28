package com.zuari.health.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AiAnalysisResultDto(
    @SerialName("health_status_overview") val healthStatusOverview: String? = null,
    @SerialName("risk_flags") val riskFlags: List<String> = emptyList(),
    @SerialName("recommended_tests") val recommendedTests: List<String> = emptyList(),
    @SerialName("possible_differential_diagnoses") val possibleDifferentials: List<String> = emptyList(),
    @SerialName("medication_considerations") val medicationConsiderations: List<String> = emptyList(),
    @SerialName("referral_recommendations") val referralRecommendations: List<String> = emptyList(),
    @SerialName("triage_level") val triageLevel: String? = null,
    val disclaimer: String? = null
)

@Serializable
data class AnalyzedTestDto(
    val testName: String? = null,
    val testResult: String? = null,
    val referenceRange: String? = null,
    val severity: String? = null,
    val reportDate: String? = null
)

@Serializable
data class OrganHealthStatusDto(
    val organ: String,
    val status: String = "UNKNOWN",
    @SerialName("health_index") val healthIndex: Double = 0.0,
    val summary: String? = null,
    @SerialName("top_abnormal_tests") val topAbnormalTests: List<AnalyzedTestDto> = emptyList(),
    @SerialName("all_tests") val allTests: List<AnalyzedTestDto> = emptyList()
)

@Serializable
data class OrganHealthStatusListDto(
    val organs: List<OrganHealthStatusDto> = emptyList(),
    val data: List<OrganHealthStatusDto> = emptyList()
) {
    val allOrgans: List<OrganHealthStatusDto> get() = if (organs.isNotEmpty()) organs else data
}

@Serializable
data class OrganTestComparisonDto(
    val testName: String,
    val status: String? = null,
    val normalRange: String? = null,
    val patientValue: String? = null,
    val recommendation: String? = null
)

@Serializable
data class OrganComparisonDto(
    val organ: String,
    val tests: List<OrganTestComparisonDto> = emptyList()
)
