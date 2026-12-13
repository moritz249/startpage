package mono.sync

import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.put

/** What the server holds for an ID: revision and encrypted blob (`rev` 0 and `data` null: nothing stored yet). */
data class RemoteBlob(val rev: Int, val data: String?)

sealed interface PutResult {
    data class Stored(val rev: Int) : PutResult

    /** Another device was faster; [remote] is what the server holds now. */
    data class Conflict(val remote: RemoteBlob) : PutResult
}

class SyncHttpException(val status: Int, message: String) : Exception(message)

/** The sync server's API (docs/sync-format.md, section 4). */
interface SyncApi {
    suspend fun get(id: String): RemoteBlob
    suspend fun put(id: String, base: Int, data: String): PutResult
    suspend fun delete(id: String)
}

/** [SyncApi] over HTTP (Ktor; the engine comes from the platform: CIO on the JVM, Darwin on iOS). */
class HttpSyncApi(
    baseUrl: String = DEFAULT_URL,
    private val client: HttpClient = HttpClient(),
) : SyncApi {
    private val base = baseUrl.trimEnd('/') + "/v1/"

    override suspend fun get(id: String): RemoteBlob {
        val res = client.get(base + id) { header(HttpHeaders.CacheControl, "no-store") }
        if (!res.status.isSuccess()) throw SyncHttpException(res.status.value, "GET failed: ${res.status}")
        return parseBlob(res.bodyAsText())
    }

    override suspend fun put(id: String, base: Int, data: String): PutResult {
        val body = buildJsonObject {
            put("base", base)
            put("data", data)
        }
        val res = client.put(this.base + id) {
            contentType(ContentType.Application.Json)
            setBody(body.toString())
        }
        if (res.status == HttpStatusCode.Conflict) return PutResult.Conflict(parseBlob(res.bodyAsText()))
        if (!res.status.isSuccess()) throw SyncHttpException(res.status.value, "PUT failed: ${res.status}")
        return PutResult.Stored(parseBlob(res.bodyAsText()).rev)
    }

    override suspend fun delete(id: String) {
        val res = client.delete(base + id)
        if (!res.status.isSuccess()) throw SyncHttpException(res.status.value, "DELETE failed: ${res.status}")
    }

    private fun parseBlob(text: String): RemoteBlob {
        val o = runCatching { Json.parseToJsonElement(text) as JsonObject }
            .getOrElse { throw SyncHttpException(200, "Unexpected response from the sync server") }
        val rev = (o["rev"] as? JsonPrimitive)?.intOrNull ?: throw SyncHttpException(200, "Response without rev")
        val data = (o["data"] as? JsonPrimitive)?.takeIf { it.isString }?.content
        return RemoteBlob(rev, data)
    }

    companion object {
        const val DEFAULT_URL = "https://mono-sync.info249.workers.dev"
    }
}
