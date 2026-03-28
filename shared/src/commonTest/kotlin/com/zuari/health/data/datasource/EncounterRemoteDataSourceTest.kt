package com.zuari.health.data.datasource

import com.zuari.health.core.network.ApiClient
import com.zuari.health.core.network.ApiResult
import com.zuari.health.data.model.CreateEncounterRequestDto
import io.ktor.client.engine.mock.*
import io.ktor.http.*
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class EncounterRemoteDataSourceTest {

    private fun source(handler: MockRequestHandler) =
        EncounterRemoteDataSource(ApiClient(baseUrl = "https://test.example.com", engine = MockEngine(handler)))

    @Test
    fun createEncounter_callsCorrectPath() = runTest {
        var path = ""
        val src = source { request ->
            path = request.url.encodedPath
            respond("""{"id":"e1","patient_id":"p1","encounter_type":"OUTPATIENT"}""",
                HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        assertTrue(src.createEncounter(CreateEncounterRequestDto(patientId = "p1", encounterType = "OUTPATIENT")).isSuccess)
        assertEquals("/api/encounters", path)
    }

    @Test
    fun createEncounter_usesPostMethod() = runTest {
        var method = ""
        val src = source { request ->
            method = request.method.value
            respond("""{"id":"e1","patient_id":"p1","encounter_type":"OUTPATIENT"}""",
                HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        src.createEncounter(CreateEncounterRequestDto(patientId = "p1", encounterType = "OUTPATIENT"))
        assertEquals("POST", method)
    }

    @Test
    fun createEncounter_deserializesResponse() = runTest {
        val src = source {
            respond("""{"id":"e1","patient_id":"p1","encounter_type":"INPATIENT"}""",
                HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        val encounter = (src.createEncounter(
            CreateEncounterRequestDto(patientId = "p1", encounterType = "INPATIENT")
        ) as ApiResult.Success).data
        assertEquals("e1", encounter.id)
        assertEquals("p1", encounter.patientId)
        assertEquals("INPATIENT", encounter.encounterType)
    }

    @Test
    fun createEncounter_returnsError_on400() = runTest {
        val src = source {
            respond("""{"error":"Bad Request"}""", HttpStatusCode.BadRequest,
                headersOf(HttpHeaders.ContentType, "application/json"))
        }
        assertTrue(src.createEncounter(CreateEncounterRequestDto(patientId = "", encounterType = "")).isError)
    }
}
