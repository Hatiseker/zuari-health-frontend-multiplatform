package com.zuari.health.data.datasource

import com.zuari.health.core.network.ApiClient
import com.zuari.health.core.network.ApiResult
import com.zuari.health.data.model.SaveVitalRequestItemDto
import io.ktor.client.engine.mock.*
import io.ktor.http.*
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class VitalsRemoteDataSourceTest {

    private fun source(handler: MockRequestHandler) =
        VitalsRemoteDataSource(ApiClient(baseUrl = "https://test.example.com", engine = MockEngine(handler)))

    @Test
    fun getLatestVitals_callsCorrectPath() = runTest {
        var path = ""
        val src = source { request ->
            path = request.url.encodedPath
            respond("""{"patient_id":"p1","vitals":{}}""", HttpStatusCode.OK,
                headersOf(HttpHeaders.ContentType, "application/json"))
        }
        assertTrue(src.getLatestVitals("p1").isSuccess)
        assertEquals("/api/patients/p1/vitals/latest", path)
    }

    @Test
    fun getLatestVitals_usesGetMethod() = runTest {
        var method = ""
        val src = source { request ->
            method = request.method.value
            respond("""{"patient_id":"p1","vitals":{}}""", HttpStatusCode.OK,
                headersOf(HttpHeaders.ContentType, "application/json"))
        }
        src.getLatestVitals("p1")
        assertEquals("GET", method)
    }

    @Test
    fun getLatestVitals_deserializesVitals() = runTest {
        val src = source {
            respond(
                """{"patient_id":"p1","vitals":{"heart_rate":{"value_numeric":72.0,"unit":"bpm","at":"2024-01-01"}}}""",
                HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json")
            )
        }
        val data = (src.getLatestVitals("p1") as ApiResult.Success).data
        assertEquals("p1", data.patientId)
        assertEquals(72.0, data.vitals["heart_rate"]?.valueNumeric)
        assertEquals("bpm", data.vitals["heart_rate"]?.unit)
    }

    @Test
    fun saveVitals_callsCorrectPath() = runTest {
        var path = ""
        val src = source { request ->
            path = request.url.encodedPath
            respond("{}", HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        src.saveVitals(listOf(SaveVitalRequestItemDto(patientId = "p1", type = "heart_rate", valueNumeric = 72.0)))
        assertEquals("/api/vitals", path)
    }

    @Test
    fun saveVitals_usesPostMethod() = runTest {
        var method = ""
        val src = source { request ->
            method = request.method.value
            respond("{}", HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        src.saveVitals(listOf(SaveVitalRequestItemDto(patientId = "p1", type = "bp")))
        assertEquals("POST", method)
    }

    @Test
    fun getLatestVitals_returnsError_on500() = runTest {
        val src = source {
            respond("Internal Server Error", HttpStatusCode.InternalServerError,
                headersOf(HttpHeaders.ContentType, "text/plain"))
        }
        assertTrue(src.getLatestVitals("p1").isError)
    }

    // ── 304 Not Modified ──────────────────────────────────────────────────────

    @Test
    fun getLatestVitals_returnsCachedData_on304() = runTest {
        var callCount = 0
        val src = source {
            callCount++
            if (callCount == 1) {
                respond(
                    """{"patient_id":"p1","vitals":{"heart_rate":{"value_numeric":72.0,"unit":"bpm","at":"2024-01-01"}}}""",
                    HttpStatusCode.OK,
                    headersOf(
                        HttpHeaders.ContentType to listOf("application/json"),
                        HttpHeaders.ETag to listOf("\"vitals-etag-1\""),
                        HttpHeaders.CacheControl to listOf("no-cache"),
                    )
                )
            } else {
                respond("", HttpStatusCode.NotModified, headersOf())
            }
        }
        val first = src.getLatestVitals("p1")
        val second = src.getLatestVitals("p1")
        assertTrue(first.isSuccess)
        assertTrue(second.isSuccess)
        assertEquals(
            (first as ApiResult.Success).data.patientId,
            (second as ApiResult.Success).data.patientId,
        )
    }
}
