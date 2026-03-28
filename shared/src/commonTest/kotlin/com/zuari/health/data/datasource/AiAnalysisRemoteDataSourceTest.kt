package com.zuari.health.data.datasource

import com.zuari.health.core.network.ApiClient
import com.zuari.health.core.network.ApiResult
import io.ktor.client.engine.mock.*
import io.ktor.http.*
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AiAnalysisRemoteDataSourceTest {

    private fun source(handler: MockRequestHandler) =
        AiAnalysisRemoteDataSource(ApiClient(baseUrl = "https://test.example.com", engine = MockEngine(handler)))

    @Test
    fun runInitialAnalysis_callsCorrectPath() = runTest {
        var path = ""
        val src = source { request ->
            path = request.url.encodedPath
            respond("""{"health_status_overview":"Good","triage_level":"LOW"}""",
                HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        assertTrue(src.runInitialAnalysis("p1").isSuccess)
        assertEquals("/api/patients/p1/initial-analysis", path)
    }

    @Test
    fun runInitialAnalysis_usesPostMethod() = runTest {
        var method = ""
        val src = source { request ->
            method = request.method.value
            respond("""{"health_status_overview":"Good"}""",
                HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        src.runInitialAnalysis("p1")
        assertEquals("POST", method)
    }

    @Test
    fun runInitialAnalysis_deserializesResponse() = runTest {
        val src = source {
            respond("""{"health_status_overview":"Stable","triage_level":"MEDIUM","risk_flags":["hypertension"]}""",
                HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        val data = (src.runInitialAnalysis("p1") as ApiResult.Success).data
        assertEquals("Stable", data.healthStatusOverview)
        assertEquals("MEDIUM", data.triageLevel)
        assertEquals(listOf("hypertension"), data.riskFlags)
    }

    @Test
    fun getHealthStatus_callsCorrectPath() = runTest {
        var path = ""
        val src = source { request ->
            path = request.url.encodedPath
            respond("""{"organs":[{"organ":"liver","status":"NORMAL","health_index":0.85}]}""",
                HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        assertTrue(src.getHealthStatus("p1").isSuccess)
        assertEquals("/api/patients/p1/health-status", path)
    }

    @Test
    fun getHealthStatus_usesGetMethod() = runTest {
        var method = ""
        val src = source { request ->
            method = request.method.value
            respond("""{"organs":[]}""", HttpStatusCode.OK,
                headersOf(HttpHeaders.ContentType, "application/json"))
        }
        src.getHealthStatus("p1")
        assertEquals("GET", method)
    }

    @Test
    fun getHealthStatus_deserializesOrgans() = runTest {
        val src = source {
            respond("""{"organs":[{"organ":"kidney","status":"ABNORMAL","health_index":0.4,"summary":"Low function"}]}""",
                HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        val organs = (src.getHealthStatus("p1") as ApiResult.Success).data.allOrgans
        assertEquals(1, organs.size)
        assertEquals("kidney", organs[0].organ)
        assertEquals("ABNORMAL", organs[0].status)
        assertEquals(0.4, organs[0].healthIndex)
    }

    @Test
    fun getOrganComparison_callsCorrectPath() = runTest {
        var path = ""
        val src = source { request ->
            path = request.url.encodedPath
            respond("""{"organ":"liver","tests":[]}""", HttpStatusCode.OK,
                headersOf(HttpHeaders.ContentType, "application/json"))
        }
        assertTrue(src.getOrganComparison("p1").isSuccess)
        assertEquals("/api/patients/p1/organ-comparison", path)
    }

    @Test
    fun getOrganComparison_usesGetMethod() = runTest {
        var method = ""
        val src = source { request ->
            method = request.method.value
            respond("""{"organ":"liver","tests":[]}""", HttpStatusCode.OK,
                headersOf(HttpHeaders.ContentType, "application/json"))
        }
        src.getOrganComparison("p1")
        assertEquals("GET", method)
    }

    @Test
    fun getAiDoctors_callsCorrectPath() = runTest {
        var path = ""
        val src = source { request ->
            path = request.url.encodedPath
            respond("""{"doctors":[],"data":[]}""", HttpStatusCode.OK,
                headersOf(HttpHeaders.ContentType, "application/json"))
        }
        assertTrue(src.getAiDoctors("liver").isSuccess)
        assertEquals("/api/organs/liver/ai-doctors", path)
    }

    @Test
    fun getAiDoctors_appendsQueryParams() = runTest {
        var fullUrl = ""
        val src = source { request ->
            fullUrl = request.url.toString()
            respond("""{"doctors":[],"data":[]}""", HttpStatusCode.OK,
                headersOf(HttpHeaders.ContentType, "application/json"))
        }
        src.getAiDoctors(organ = "kidney", system = "allopathy", scope = "country", country = "IN")
        assertTrue(fullUrl.contains("system=allopathy"))
        assertTrue(fullUrl.contains("scope=country"))
        assertTrue(fullUrl.contains("country=IN"))
    }

    @Test
    fun getAiDoctors_noQueryParams_whenAllNull() = runTest {
        var query = ""
        val src = source { request ->
            query = request.url.encodedQuery
            respond("""{"doctors":[],"data":[]}""", HttpStatusCode.OK,
                headersOf(HttpHeaders.ContentType, "application/json"))
        }
        src.getAiDoctors("liver")
        assertEquals("", query)
    }

    @Test
    fun getAiDoctors_deserializesDoctors() = runTest {
        val src = source {
            respond("""{"doctors":[{"name":"Dr. Smith","speciality":"Hepatology","organ":"liver"}],"data":[]}""",
                HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        val doctors = (src.getAiDoctors("liver") as ApiResult.Success).data.allDoctors
        assertEquals(1, doctors.size)
        assertEquals("Dr. Smith", doctors[0].name)
        assertEquals("Hepatology", doctors[0].speciality)
    }

    @Test
    fun getHealthStatus_returnsError_on500() = runTest {
        val src = source {
            respond("Internal Server Error", HttpStatusCode.InternalServerError,
                headersOf(HttpHeaders.ContentType, "text/plain"))
        }
        assertTrue(src.getHealthStatus("p1").isError)
    }

    // ── 304 Not Modified ──────────────────────────────────────────────────────

    @Test
    fun getHealthStatus_returnsCachedData_on304() = runTest {
        var callCount = 0
        val src = source {
            callCount++
            if (callCount == 1) {
                respond(
                    """{"organs":[{"organ":"liver","status":"NORMAL","health_index":0.9}]}""",
                    HttpStatusCode.OK,
                    headersOf(
                        HttpHeaders.ContentType to listOf("application/json"),
                        HttpHeaders.ETag to listOf("\"health-etag-1\""),
                        HttpHeaders.CacheControl to listOf("no-cache"),
                    )
                )
            } else {
                respond("", HttpStatusCode.NotModified, headersOf())
            }
        }
        val first = src.getHealthStatus("p1")
        val second = src.getHealthStatus("p1")
        assertTrue(first.isSuccess)
        assertTrue(second.isSuccess)
        assertEquals(
            (first as ApiResult.Success).data.allOrgans.size,
            (second as ApiResult.Success).data.allOrgans.size,
        )
    }

    @Test
    fun getOrganComparison_returnsCachedData_on304() = runTest {
        var callCount = 0
        val src = source {
            callCount++
            if (callCount == 1) {
                respond(
                    """{"organ":"liver","tests":[]}""",
                    HttpStatusCode.OK,
                    headersOf(
                        HttpHeaders.ContentType to listOf("application/json"),
                        HttpHeaders.ETag to listOf("\"comparison-etag-1\""),
                        HttpHeaders.CacheControl to listOf("no-cache"),
                    )
                )
            } else {
                respond("", HttpStatusCode.NotModified, headersOf())
            }
        }
        val first = src.getOrganComparison("p1")
        val second = src.getOrganComparison("p1")
        assertTrue(first.isSuccess)
        assertTrue(second.isSuccess)
    }
}
