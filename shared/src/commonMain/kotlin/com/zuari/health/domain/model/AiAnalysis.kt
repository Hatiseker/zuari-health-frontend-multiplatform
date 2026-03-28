package com.zuari.health.domain.model

data class AiAnalysisResult(
    val healthStatusOverview: String? = null,
    val riskFlags: List<String> = emptyList(),
    val recommendedTests: List<String> = emptyList(),
    val possibleDifferentials: List<String> = emptyList(),
    val medicationConsiderations: List<String> = emptyList(),
    val referralRecommendations: List<String> = emptyList(),
    val triageLevel: String? = null,
    val disclaimer: String? = null
)

enum class OrganStatus {
    NORMAL, BORDERLINE, AT_RISK, HIGH_RISK, UNKNOWN;

    companion object {
        fun fromString(value: String): OrganStatus =
            entries.firstOrNull { it.name.equals(value, ignoreCase = true) } ?: UNKNOWN
    }
}

data class AnalyzedTest(
    val testName: String,
    val testResult: String? = null,
    val referenceRange: String? = null,
    val severity: String? = null,
    val reportDate: String? = null
)

data class OrganHealthStatus(
    val organ: String,
    val status: OrganStatus,
    val healthIndex: Double = 0.0,
    val summary: String? = null,
    val topAbnormalTests: List<AnalyzedTest> = emptyList(),
    val allTests: List<AnalyzedTest> = emptyList()
)

data class OrganTestComparison(
    val testName: String,
    val status: String? = null,
    val normalRange: String? = null,
    val patientValue: String? = null,
    val recommendation: String? = null
)

data class OrganComparison(
    val organ: String,
    val tests: List<OrganTestComparison> = emptyList()
)
