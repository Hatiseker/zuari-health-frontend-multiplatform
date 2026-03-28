package com.zuari.health.data.datasource

import com.zuari.health.core.network.ApiClient
import com.zuari.health.core.network.ApiResult
import com.zuari.health.data.model.CreatePatientRequestDto
import com.zuari.health.data.model.UpdateContactRequestDto
import io.ktor.client.engine.mock.*
import io.ktor.http.*
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PatientRemoteDataSourceTest {

    private fun source(handler: MockRequestHandler) =
        PatientRemoteDataSource(ApiClient(baseUrl = "https://test.example.com", engine = MockEngine(handler)))

    @Test
    fun getPatients_callsCorrectPath() = runTest {
        var path = ""
        val src = source { request ->
            path = request.url.encodedPath
            respond("""{"items":[{"id":"1","firstName":"John","lastName":"Doe"}],"total":1}""",
                HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        assertTrue(src.getPatients(200).isSuccess)
        assertEquals("/api/patients", path)
    }

    @Test
    fun getPatients_passesLimitParam() = runTest {
        var query = ""
        val src = source { request ->
            query = request.url.encodedQuery
            respond("""{"items":[],"total":0}""", HttpStatusCode.OK,
                headersOf(HttpHeaders.ContentType, "application/json"))
        }
        src.getPatients(50)
        assertEquals("limit=50", query)
    }

    @Test
    fun getPatients_deserializesResponse() = runTest {
        val src = source {
            respond("""{"items":[{"id":"abc","firstName":"Jane","lastName":"Smith"}],"total":1}""",
                HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        val patients = (src.getPatients() as ApiResult.Success).data.allPatients
        assertEquals(1, patients.size)
        assertEquals("abc", patients[0].id)
        assertEquals("Jane", patients[0].firstName)
    }

    @Test
    fun getPatient_callsCorrectPath() = runTest {
        var path = ""
        val src = source { request ->
            path = request.url.encodedPath
            respond("""{"id":"p1","firstName":"John","lastName":"Doe"}""",
                HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        val result = src.getPatient("p1")
        assertTrue(result.isSuccess)
        assertEquals("/api/patients/p1", path)
        assertEquals("p1", result.getOrNull()?.id)
    }

    @Test
    fun createPatient_usesPostMethod() = runTest {
        var method = ""
        val src = source { request ->
            method = request.method.value
            respond("""{"id":"new-1","firstName":"Alice","lastName":"Wonder"}""",
                HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        src.createPatient(CreatePatientRequestDto(firstName = "Alice", lastName = "Wonder"))
        assertEquals("POST", method)
    }

    @Test
    fun createPatient_callsCorrectPath() = runTest {
        var path = ""
        val src = source { request ->
            path = request.url.encodedPath
            respond("""{"id":"new-1","firstName":"Alice","lastName":"Wonder"}""",
                HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        assertTrue(src.createPatient(CreatePatientRequestDto(firstName = "Alice", lastName = "Wonder")).isSuccess)
        assertEquals("/api/patients", path)
    }

    @Test
    fun updatePatient_usesPatchMethod() = runTest {
        var method = ""
        val src = source { request ->
            method = request.method.value
            respond("""{"id":"p1","firstName":"Bob","lastName":"Updated"}""",
                HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        src.updatePatient("p1", CreatePatientRequestDto(firstName = "Bob", lastName = "Updated"))
        assertEquals("PATCH", method)
    }

    @Test
    fun updatePatient_callsCorrectPath() = runTest {
        var path = ""
        val src = source { request ->
            path = request.url.encodedPath
            respond("""{"id":"p1","firstName":"Bob","lastName":"Updated"}""",
                HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        src.updatePatient("p1", CreatePatientRequestDto(firstName = "Bob", lastName = "Updated"))
        assertEquals("/api/patients/p1", path)
    }

    @Test
    fun deletePatient_usesDeleteMethod() = runTest {
        var method = ""
        val src = source { request ->
            method = request.method.value
            respond("{}", HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        src.deletePatient("p1")
        assertEquals("DELETE", method)
    }

    @Test
    fun deletePatient_callsCorrectPath() = runTest {
        var path = ""
        val src = source { request ->
            path = request.url.encodedPath
            respond("{}", HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        src.deletePatient("p1")
        assertEquals("/api/patients/p1", path)
    }

    @Test
    fun getLatestPhotoBytes_callsCorrectPath() = runTest {
        var path = ""
        val src = source { request ->
            path = request.url.encodedPath
            respond(byteArrayOf(1, 2, 3), HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "image/jpeg"))
        }
        src.getLatestPhotoBytes("p1")
        assertEquals("/api/patients/p1/photos/latest", path)
    }

    @Test
    fun getPrimaryContact_callsCorrectPath() = runTest {
        var path = ""
        val src = source { request ->
            path = request.url.encodedPath
            respond("""{"id":"c1","is_primary":true}""", HttpStatusCode.OK,
                headersOf(HttpHeaders.ContentType, "application/json"))
        }
        assertTrue(src.getPrimaryContact("p1").isSuccess)
        assertEquals("/api/patients/p1/primary-contact", path)
    }

    @Test
    fun updateContact_callsCorrectPath() = runTest {
        var path = ""
        val src = source { request ->
            path = request.url.encodedPath
            respond("""{"id":"c1","phone":"123","is_primary":true}""", HttpStatusCode.OK,
                headersOf(HttpHeaders.ContentType, "application/json"))
        }
        src.updateContact("c1", UpdateContactRequestDto(phone = "123"))
        assertEquals("/api/patients/contacts/c1", path)
    }

    @Test
    fun getPatient_returnsError_on404() = runTest {
        val src = source {
            respond("Not Found", HttpStatusCode.NotFound,
                headersOf(HttpHeaders.ContentType, "text/plain"))
        }
        assertTrue(src.getPatient("missing").isError)
    }

    // ── 304 Not Modified ──────────────────────────────────────────────────────
    // Ktor's HttpCache plugin stores the ETag from the first 200 response and
    // re-sends If-None-Match on the next call.  When the server replies 304 the
    // plugin returns the cached body so the caller always sees ApiResult.Success.

    @Test
    fun getPatients_returnsCachedData_on304() = runTest {
        var callCount = 0
        val src = source {
            callCount++
            if (callCount == 1) {
                respond(
                    """{"items":[{"id":"p1","firstName":"John","lastName":"Doe"}],"total":1}""",
                    HttpStatusCode.OK,
                    headersOf(
                        HttpHeaders.ContentType to listOf("application/json"),
                        HttpHeaders.ETag to listOf("\"patients-etag-1\""),
                        HttpHeaders.CacheControl to listOf("no-cache"),
                    )
                )
            } else {
                respond("", HttpStatusCode.NotModified, headersOf())
            }
        }
        val first = src.getPatients()
        val second = src.getPatients()
        assertTrue(first.isSuccess)
        assertTrue(second.isSuccess)
        assertEquals(
            (first as ApiResult.Success).data.allPatients.size,
            (second as ApiResult.Success).data.allPatients.size,
        )
    }
}
