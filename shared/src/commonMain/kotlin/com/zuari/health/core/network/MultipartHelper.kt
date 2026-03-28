package com.zuari.health.core.network

import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.call.body
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders

/**
 * Sends a multipart/form-data POST request.
 *
 * @param path API path relative to the base URL
 * @param fieldName form field name for the file
 * @param bytes file bytes
 * @param filename file name including extension
 * @param contentType MIME type (e.g. "image/jpeg", "application/pdf")
 * @param extraFields additional string fields to include in the multipart body
 */
suspend inline fun <reified T> ApiClient.postMultipart(
    path: String,
    fieldName: String,
    bytes: ByteArray,
    filename: String,
    contentType: String = "application/octet-stream",
    extraFields: Map<String, String> = emptyMap()
): ApiResult<T> = safeCall {
    httpClient.post(path) {
        setBody(
            MultiPartFormDataContent(
                formData {
                    extraFields.forEach { (key, value) -> append(key, value) }
                    append(
                        key = fieldName,
                        value = bytes,
                        headers = Headers.build {
                            append(HttpHeaders.ContentType, contentType)
                            append(HttpHeaders.ContentDisposition, "filename=\"$filename\"")
                        }
                    )
                }
            )
        )
    }.body()
}
