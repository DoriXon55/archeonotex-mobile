package com.app.archeonotex.data.drive

import com.app.archeonotex.domain.error.Error
import com.app.archeonotex.domain.error.Result
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put

enum class DriveError : Error {
    NO_INTERNET,
    TIMEOUT,
    UNAUTHORIZED,
    FORBIDDEN,
    NOT_FOUND,
    STORAGE_FULL,
    RATE_LIMITED,
    SERVER_ERROR,
    BAD_RESPONSE;

    val isTransient: Boolean
        get() = this == NO_INTERNET || this == TIMEOUT || this == RATE_LIMITED || this == SERVER_ERROR
}

typealias DriveResult<T> = Result<T, DriveError>


class DriveApi(
    private val http: RawHttp,
    private val baseUrl: String = "https://www.googleapis.com",
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun accountEmail(token: String): DriveResult<String?> =
        call(RawRequest("GET", "$baseUrl/drive/v3/about?fields=" + encode("user(emailAddress)"), auth(token))) { body ->
            body.obj("user")?.str("emailAddress")
        }

    suspend fun findFolder(token: String, name: String): DriveResult<String?> {
        val q = "mimeType = '$FOLDER_MIME' and name = '${name.escapeQuery()}' and trashed = false"
        return call(RawRequest("GET", listUrl(q), auth(token))) { body -> body.firstFileId() }
    }

    suspend fun createFolder(token: String, name: String): DriveResult<String> {
        val metadata = buildJsonObject {
            put("name", name)
            put("mimeType", FOLDER_MIME)
        }
        return call(
            RawRequest("POST", "$baseUrl/drive/v3/files?fields=id", auth(token), metadata.bytes(), JSON_TYPE)
        ) { body -> body.str("id") ?: throw BadResponse() }
    }


    suspend fun findPhoto(token: String, photoId: String): DriveResult<String?> {
        val q = "appProperties has { key='$PHOTO_ID_KEY' and value='${photoId.escapeQuery()}' } and trashed = false"
        return call(RawRequest("GET", listUrl(q), auth(token))) { body -> body.firstFileId() }
    }


    suspend fun uploadPhoto(
        token: String,
        folderId: String,
        photoId: String,
        fileName: String,
        mimeType: String,
        bytes: ByteArray,
    ): DriveResult<String> {
        val metadata = buildJsonObject {
            put("name", fileName)
            put("mimeType", mimeType)
            put("parents", buildJsonArray { add(JsonPrimitive(folderId)) })
            put("appProperties", buildJsonObject { put(PHOTO_ID_KEY, photoId) })
        }
        val start = RawRequest(
            method = "POST",
            url = "$baseUrl/upload/drive/v3/files?uploadType=resumable&fields=id",
            headers = auth(token) + mapOf(
                "X-Upload-Content-Type" to mimeType,
                "X-Upload-Content-Length" to bytes.size.toString(),
            ),
            body = metadata.bytes(),
            contentType = JSON_TYPE,
        )
        val sessionUrl = when (val outcome = http.send(start)) {
            is RawOutcome.Unreachable -> return Result.Error(outcome.toError())
            is RawOutcome.Response -> {
                if (outcome.status !in 200..299) return Result.Error(outcome.toError())
                outcome.header("Location") ?: return Result.Error(DriveError.BAD_RESPONSE)
            }
        }
        val put = RawRequest(
            method = "PUT",
            url = sessionUrl,
            headers = auth(token),
            body = bytes,
            contentType = mimeType,
            timeoutMillis = UPLOAD_TIMEOUT_MILLIS,
        )
        return call(put) { body -> body.str("id") ?: throw BadResponse() }
    }

    suspend fun trash(token: String, fileId: String): DriveResult<Unit> {
        val body = buildJsonObject { put("trashed", true) }
        return call(
            RawRequest("PATCH", "$baseUrl/drive/v3/files/${encode(fileId)}?fields=id", auth(token), body.bytes(), JSON_TYPE)
        ) { }
    }

    suspend fun download(token: String, fileId: String): DriveResult<ByteArray> =
        when (val outcome = http.send(
            RawRequest("GET", "$baseUrl/drive/v3/files/${encode(fileId)}?alt=media", auth(token), timeoutMillis = UPLOAD_TIMEOUT_MILLIS)
        )) {
            is RawOutcome.Unreachable -> Result.Error(outcome.toError())
            is RawOutcome.Response ->
                if (outcome.status in 200..299) Result.Success(outcome.body) else Result.Error(outcome.toError())
        }

    // ---------------------------------------------------------------------------------------------------------------

    private class BadResponse : RuntimeException()

    private suspend fun <T> call(request: RawRequest, read: (JsonObject) -> T): DriveResult<T> =
        when (val outcome = http.send(request)) {
            is RawOutcome.Unreachable -> Result.Error(outcome.toError())
            is RawOutcome.Response -> {
                if (outcome.status !in 200..299) {
                    Result.Error(outcome.toError())
                } else {
                    try {
                        val text = outcome.bodyText()
                        val obj = if (text.isBlank()) JsonObject(emptyMap()) else json.parseToJsonElement(text).jsonObject
                        Result.Success(read(obj))
                    } catch (_: Exception) {
                        Result.Error(DriveError.BAD_RESPONSE)
                    }
                }
            }
        }

    private fun RawOutcome.Unreachable.toError() = if (timeout) DriveError.TIMEOUT else DriveError.NO_INTERNET

    private fun RawOutcome.Response.toError(): DriveError = when (status) {
        401 -> DriveError.UNAUTHORIZED
        403 -> when (errorReasons(bodyText()).firstOrNull { it in KNOWN_403 }) {
            "storageQuotaExceeded" -> DriveError.STORAGE_FULL
            "userRateLimitExceeded", "rateLimitExceeded" -> DriveError.RATE_LIMITED
            else -> DriveError.FORBIDDEN
        }
        404 -> DriveError.NOT_FOUND
        429 -> DriveError.RATE_LIMITED
        in 500..599 -> DriveError.SERVER_ERROR
        else -> DriveError.BAD_RESPONSE
    }

    private fun errorReasons(text: String): List<String> = try {
        json.parseToJsonElement(text).jsonObject["error"]?.jsonObject?.get("errors")?.jsonArray
            ?.mapNotNull { (it as? JsonObject)?.str("reason") }
            .orEmpty()
    } catch (_: Exception) {
        emptyList()
    }

    private fun listUrl(q: String) =
        "$baseUrl/drive/v3/files?q=${encode(q)}&spaces=drive&pageSize=1&fields=" + encode("files(id)")

    private fun auth(token: String) = mapOf("Authorization" to "Bearer $token")

    private fun JsonObject.bytes() = toString().encodeToByteArray()

    private fun JsonObject.str(key: String): String? = (this[key] as? JsonPrimitive)?.takeIf { it.isString }?.content

    private fun JsonObject.obj(key: String): JsonObject? = this[key] as? JsonObject

    private fun JsonObject.firstFileId(): String? =
        (this["files"] as? JsonArray)?.firstOrNull()?.let { (it as? JsonObject)?.str("id") }

    companion object {
        const val FOLDER_NAME = "ArcheoNoteX"
        const val FOLDER_MIME = "application/vnd.google-apps.folder"
        const val PHOTO_ID_KEY = "archeonotexPhotoId"
        private const val JSON_TYPE = "application/json; charset=UTF-8"
        private const val UPLOAD_TIMEOUT_MILLIS = 120_000L
        private val KNOWN_403 = setOf("storageQuotaExceeded", "userRateLimitExceeded", "rateLimitExceeded")

        fun encode(value: String): String = buildString {
            for (byte in value.encodeToByteArray()) {
                val c = byte.toInt() and 0xFF
                val ch = c.toChar()
                if (ch in 'A'..'Z' || ch in 'a'..'z' || ch in '0'..'9' || ch == '-' || ch == '.' || ch == '_' || ch == '~') {
                    append(ch)
                } else {
                    append('%')
                    append(HEX[c shr 4])
                    append(HEX[c and 0x0F])
                }
            }
        }

        private const val HEX = "0123456789ABCDEF"

        private fun String.escapeQuery(): String = replace("\\", "\\\\").replace("'", "\\'")
    }
}