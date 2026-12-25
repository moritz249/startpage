package mono

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import mono.board.Board
import mono.board.DateWords
import mono.board.Due
import mono.board.FoundDate
import mono.sync.Merger
import mono.sync.PayloadCodec
import mono.sync.SyncCode
import mono.sync.SyncCrypto
import mono.sync.SyncDecryptException
import mono.sync.SyncKeys
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The text of docs/sync-testdata.json. */
expect fun syncTestData(): String

/**
 * Checks the core against docs/sync-testdata.json, which is generated from the web app's own functions (N-04).
 * Runs on the JVM and in the iPhone simulator, so both crypto providers (JDK, CryptoKit) are checked.
 */
@OptIn(ExperimentalEncodingApi::class)
class SyncTestDataTest {
    private val data: JsonObject = Json.parseToJsonElement(syncTestData()).jsonObject

    private fun list(key: String): List<JsonObject> = data.getValue(key).jsonArray.map { it.jsonObject }
    private fun JsonObject.str(key: String) = getValue(key).jsonPrimitive.content

    @Test
    fun maxNowMatches() = assertEquals(data.getValue("maxNow").jsonPrimitive.int, Board.MAX_NOW)

    @Test
    fun codes() {
        for (c in list("codes")) {
            val code = c.str("code")
            assertEquals(c.str("display"), SyncCode.format(code))
            assertEquals(c.str("link"), SyncCode.link(code))
            assertEquals(code, SyncCode.parse(c.str("link")))
            assertEquals(code, SyncCode.parse(c.str("display")))
            val keys = SyncKeys.derive(code)
            assertEquals(c.str("id"), keys.id)
            assertEquals(c.str("keyHex"), keys.key.joinToString("") { (it.toInt() and 0xff).toString(16).padStart(2, '0') })
        }
    }

    @Test
    fun normalize() {
        for (n in list("normalize")) assertEquals(n.str("code"), SyncCode.normalize(n.str("input")), n.str("input"))
    }

    @Test
    fun blobsFromTheWebAppDecrypt() {
        for (b in list("blocks")) {
            val key = SyncKeys.derive(b.str("code")).key
            assertEquals(b.str("plaintext"), SyncCrypto.decrypt(key, b.str("data")))
        }
    }

    @Test
    fun ownBlobsDecryptAndUseAFreshIv() {
        val b = list("blocks").first()
        val key = SyncKeys.derive(b.str("code")).key
        val one = SyncCrypto.encrypt(key, b.str("plaintext"))
        val two = SyncCrypto.encrypt(key, b.str("plaintext"))
        assertNotEquals(one, two)
        assertEquals(b.str("plaintext"), SyncCrypto.decrypt(key, one))
        // IV (12) + ciphertext + tag (16), as WebCrypto produces it
        assertEquals(12 + b.str("plaintext").encodeToByteArray().size + 16, Base64.decode(one).size)
    }

    @Test
    fun wrongCodeDoesNotDecrypt() {
        val b = list("blocks").first()
        val other = SyncKeys.derive(list("codes").last().str("code")).key
        assertFailsWith<SyncDecryptException> { SyncCrypto.decrypt(other, b.str("data")) }
    }

    /** The web app's `syncPayload()` puts `v` first; the hand-written test payloads and `mergeSync` results have none. */
    private fun withV(o: JsonObject): JsonObject =
        if ("v" in o) o else JsonObject(mapOf("v" to JsonPrimitive(PayloadCodec.FORMAT)) + o)

    @Test
    fun payloadIsWrittenExactlyLikeTheWebApp() {
        for (b in list("blocks")) {
            val expected = withV(Json.parseToJsonElement(b.str("plaintext")).jsonObject).toString()
            assertEquals(expected, PayloadCodec.encode(PayloadCodec.decode(b.str("plaintext"))))
        }
    }

    @Test
    fun mergeCases() {
        for (m in list("merge")) {
            val remote = PayloadCodec.fromJson(m.getValue("remote").jsonObject)
            val local = PayloadCodec.fromJson(m.getValue("local").jsonObject)
            val base = m["base"]?.let { PayloadCodec.fromJson(it.jsonObject) }
            val got = PayloadCodec.toJson(Merger.merge(remote, local, base))
            val expected = withV(m.getValue("expected").jsonObject)
            assertEquals(expected, got, m.str("name"))
            // same text, field for field, as JSON.stringify in the web app
            assertEquals(expected.toString(), got.toString(), m.str("name"))
        }
    }

    /** Dates in the text of a new task: the web app's `findDate` and [DateWords] find the same. */
    @Test
    fun datesInTheText() {
        for (group in list("dates")) for (c in group.getValue("cases").jsonArray.map { it.jsonObject }) {
            val input = c.str("input")
            val expected = (c["found"] as? JsonObject)?.let { FoundDate(it.str("text"), Due(it.str("d"), it["r"]?.jsonPrimitive?.content)) }
            val got = DateWords.find(input, group.str("today"), group.getValue("minute").jsonPrimitive.int, group.str("lang") == "en")
            assertEquals(expected, got, "“$input” (${group.str("lang")}, ${group.str("today")})")
        }
    }

    @Test
    fun invalidCodesAreRejected() {
        assertNull(SyncCode.parse("0123 4567"))
        assertNull(SyncCode.parse("https://moritz249.github.io/startpage/#sync="))
        assertTrue(SyncCode.generate().let { it.length == 26 && it.all { c -> c in SyncCode.ALPHABET } })
        assertTrue(data.getValue("merge") is JsonArray)
    }
}
