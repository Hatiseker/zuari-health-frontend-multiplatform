package com.zuari.health.data.datasource

import com.zuari.health.core.network.ApiClient
import com.zuari.health.core.network.ApiResult
import com.zuari.health.data.model.ConfirmImportRequestDto
import com.zuari.health.data.model.CreateMedicalTestRequestDto
import io.ktor.client.engine.mock.*
import io.ktor.http.*
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MedicalTestRemoteDataSourceTest {

    private fun source(handler: MockRequestHandler) =
        MedicalTestRemoteDataSource(ApiClient(baseUrl = "https://test.example.com", engine = MockEngine(handler)))

    @Test
    fun getMedicalTests_callsCorrectPath() = runTest {
        var path = ""
        val src = source { request ->
            path = request.url.encodedPath
            respond("""{"items":[{"id":"t1","patientId":"p1","testName":"CBC"}],"data":[]}""",
                HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        assertTrue(src.getMedicalTests("p1").isSuccess)
        assertEquals("/api/patientMedTests/p1", path)
    }

    @Test
    fun getMedicalTests_usesGetMethod() = runTest {
        var method = ""
        val src = source { request ->
            method = request.method.value
            respond("""{"items":[],"data":[]}""", HttpStatusCode.OK,
                headersOf(HttpHeaders.ContentType, "application/json"))
        }
        src.getMedicalTests("p1")
        assertEquals("GET", method)
    }

    @Test
    fun getMedicalTests_deserializesTests() = runTest {
        val src = source {
            respond("""{"items":[{"id":"t1","patientId":"p1","testName":"CBC","testResult":"Normal"}],"data":[]}""",
                HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        val tests = (src.getMedicalTests("p1") as ApiResult.Success).data.allTests
        assertEquals(1, tests.size)
        assertEquals("t1", tests[0].id)
        assertEquals("CBC", tests[0].testName)
        assertEquals("Normal", tests[0].testResult)
    }

    @Test
    fun createMedicalTest_callsCorrectPath() = runTest {
        var path = ""
        val src = source { request ->
            path = request.url.encodedPath
            respond("""{"id":"t2","patientId":"p1","testName":"HbA1c"}""",
                HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        assertTrue(src.createMedicalTest(CreateMedicalTestRequestDto(patientId = "p1", testName = "HbA1c")).isSuccess)
        assertEquals("/api/patientMedTests", path)
    }

    @Test
    fun createMedicalTest_usesPostMethod() = runTest {
        var method = ""
        val src = source { request ->
            method = request.method.value
            respond("""{"id":"t2","patientId":"p1","testName":"HbA1c"}""",
                HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        src.createMedicalTest(CreateMedicalTestRequestDto(patientId = "p1", testName = "HbA1c"))
        assertEquals("POST", method)
    }

    @Test
    fun updateMedicalTest_callsCorrectPath() = runTest {
        var path = ""
        val src = source { request ->
            path = request.url.encodedPath
            respond("""{"id":"t1","patientId":"p1","testName":"CBC Updated"}""",
                HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        src.updateMedicalTest("t1", CreateMedicalTestRequestDto(patientId = "p1", testName = "CBC Updated"))
        assertEquals("/api/patientMedTests/t1", path)
    }

    @Test
    fun updateMedicalTest_usesPatchMethod() = runTest {
        var method = ""
        val src = source { request ->
            method = request.method.value
            respond("""{"id":"t1","patientId":"p1","testName":"CBC"}""",
                HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        src.updateMedicalTest("t1", CreateMedicalTestRequestDto(patientId = "p1", testName = "CBC"))
        assertEquals("PATCH", method)
    }

    @Test
    fun deleteMedicalTest_callsCorrectPath() = runTest {
        var path = ""
        val src = source { request ->
            path = request.url.encodedPath
            respond("{}", HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        src.deleteMedicalTest("t1")
        assertEquals("/api/patientMedTests/t1", path)
    }

    @Test
    fun deleteMedicalTest_usesDeleteMethod() = runTest {
        var method = ""
        val src = source { request ->
            method = request.method.value
            respond("{}", HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        src.deleteMedicalTest("t1")
        assertEquals("DELETE", method)
    }

    @Test
    fun confirmImport_callsCorrectPath() = runTest {
        var path = ""
        val src = source { request ->
            path = request.url.encodedPath
            respond("{}", HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        src.confirmImport(ConfirmImportRequestDto())
        assertEquals("/api/import/confirm", path)
    }

    @Test
    fun confirmImport_usesPostMethod() = runTest {
        var method = ""
        val src = source { request ->
            method = request.method.value
            respond("{}", HttpStatusCode.OK, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        src.confirmImport(ConfirmImportRequestDto())
        assertEquals("POST", method)
    }

    @Test
    fun getMedicalTests_returnsError_on404() = runTest {
        val src = source {
            respond("Not Found", HttpStatusCode.NotFound, headersOf(HttpHeaders.ContentType, "text/plain"))
        }
        assertTrue(src.getMedicalTests("missing").isError)
    }

    // ── 304 Not Modified ──────────────────────────────────────────────────────

    @Test
    fun getMedicalTests_returnsCachedData_on304() = runTest {
        var callCount = 0
        val src = source {
            callCount++
            if (callCount == 1) {
                respond(
                    """{"items":[{"id":"t1","patientId":"p1","testName":"CBC","testResult":"Normal"}],"data":[]}""",
                    HttpStatusCode.OK,
                    headersOf(
                        HttpHeaders.ContentType to listOf("application/json"),
                        HttpHeaders.ETag to listOf("\"medtests-etag-1\""),
                        HttpHeaders.CacheControl to listOf("no-cache"),
                    )
                )
            } else {
                respond("", HttpStatusCode.NotModified, headersOf())
            }
        }
        val first = src.getMedicalTests("p1")
        val second = src.getMedicalTests("p1")
        assertTrue(first.isSuccess)
        assertTrue(second.isSuccess)
        assertEquals(
            (first as ApiResult.Success).data.allTests.size,
            (second as ApiResult.Success).data.allTests.size,
        )
    }
}
