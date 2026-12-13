package mono

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import mono.sync.HttpSyncApi
import mono.sync.PutResult
import mono.sync.RemoteBlob
import mono.sync.SyncHttpException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class HttpSyncApiTest {
    private val json = headersOf("Content-Type", "application/json")
    private val seen = mutableListOf<String>()

    private fun api(status: HttpStatusCode, body: String) = HttpSyncApi(
        "https://sync.test/",
        HttpClient(MockEngine { req ->
            seen += "${req.method.value} ${req.url} ${req.body.toByteArray().decodeToString()}"
            respond(body, status, json)
        }),
    )

    @Test
    fun getReadsRevAndData() = runTest {
        assertEquals(RemoteBlob(0, null), api(HttpStatusCode.OK, """{"rev":0,"data":null}""").get("abc"))
        assertEquals(RemoteBlob(7, "xyz"), api(HttpStatusCode.OK, """{"rev":7,"data":"xyz"}""").get("abc"))
        assertEquals("GET https://sync.test/v1/abc ", seen.first())
    }

    @Test
    fun putSendsBaseAndData() = runTest {
        assertEquals(PutResult.Stored(8), api(HttpStatusCode.OK, """{"rev":8}""").put("abc", 7, "blob"))
        assertEquals("""PUT https://sync.test/v1/abc {"base":7,"data":"blob"}""", seen.single())
    }

    @Test
    fun conflictCarriesTheServerState() = runTest {
        assertEquals(
            PutResult.Conflict(RemoteBlob(9, "theirs")),
            api(HttpStatusCode.Conflict, """{"rev":9,"data":"theirs"}""").put("abc", 7, "blob"),
        )
    }

    @Test
    fun errorsAreThrown() = runTest {
        val e = assertFailsWith<SyncHttpException> { api(HttpStatusCode.PayloadTooLarge, """{"error":"too large"}""").put("abc", 1, "x") }
        assertEquals(413, e.status)
        api(HttpStatusCode.NoContent, "").delete("abc")
        assertEquals(HttpMethod.Delete.value, seen.last().substringBefore(' '))
    }
}
