package mono.board

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject
import mono.model.MonoState
import mono.model.TaskColor
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

/** The open tasks carried by a “continue on another device” link. */
data class TakenTasks(
    val now: List<String>,
    val backlog: List<String>,
    val later: List<String>,
    val doneText: String?,
    val colors: Map<String, TaskColor>,
    val notes: Map<String, String>,
) {
    val count: Int get() = now.size + backlog.size + later.size
}

/**
 * “Continue on another device” without a server, as in the web app (`packTasks` / `unpackTasks`): the open tasks with
 * colours and notes as JSON in the link `https://…/startpage/#take=<code>`. The code is `z` + base64url of raw deflate
 * (RFC 1951), or `j` + base64url of the plain JSON where nothing can compress. Everything after `#` stays on the device.
 *
 * Compression isn't in the Kotlin standard library for every platform, so the app passes it in
 * (`java.util.zip.Deflater(…, true)` on Android, `Compression` on iOS).
 */
@OptIn(ExperimentalEncodingApi::class)
object TaskLink {
    const val APP_URL = "https://moritz249.github.io/startpage/"
    private val B64 = Base64.UrlSafe.withPadding(Base64.PaddingOption.ABSENT_OPTIONAL)
    private val LINK = Regex("#take=([A-Za-z0-9_-]+)")

    /** The JSON the web app puts into the link (same fields, same order). */
    fun json(s: MonoState): String = buildJsonObject {
        put("v", 1)
        putJsonArray("now") { s.now.forEach { add(JsonPrimitive(it)) } }
        putJsonArray("backlog") { s.backlog.forEach { add(JsonPrimitive(it)) } }
        putJsonArray("later") { s.later.forEach { add(JsonPrimitive(it)) } }
        put("doneText", s.doneText)
        putJsonObject("colors") { s.colors.forEach { (k, v) -> put(k, v.key) } }
        putJsonObject("notes") { s.notes.forEach { (k, v) -> if (v.isNotBlank()) put(k, v) } }
    }.toString()

    /** The whole link; [deflate] compresses raw (no zlib header), null sends the JSON uncompressed. */
    fun link(s: MonoState, deflate: ((ByteArray) -> ByteArray)?): String {
        val raw = json(s).encodeToByteArray()
        val code = if (deflate != null) "z" + B64.encode(deflate(raw)) else "j" + B64.encode(raw)
        return "$APP_URL#take=$code"
    }

    /** The code from a link (or the code itself), null if there is none. */
    fun codeOf(input: String): String? =
        LINK.find(input)?.groupValues?.get(1) ?: input.trim().takeIf { it.length > 1 && it[0] in "zj" && it.all { c -> c.isLetterOrDigit() || c == '-' || c == '_' } }

    /**
     * Reads a code; [inflate] undoes raw deflate. Lenient like the web app: wrong types become empty, texts are cut to
     * 200 characters, notes to [Board.NOTE_MAX]. Throws [IllegalArgumentException] if the code can't be read at all.
     */
    fun unpack(code: String, inflate: (ByteArray) -> ByteArray): TakenTasks {
        require(code.length > 1 && (code[0] == 'z' || code[0] == 'j')) { "not a task link" }
        val bytes = try { B64.decode(code.substring(1)) } catch (e: Exception) { throw IllegalArgumentException("bad base64", e) }
        val text = try {
            (if (code[0] == 'z') inflate(bytes) else bytes).decodeToString(throwOnInvalidSequence = true)
        } catch (e: Exception) {
            throw IllegalArgumentException("can't unpack", e)
        }
        val o = try { Json.parseToJsonElement(text) as? JsonObject } catch (e: Exception) { null }
            ?: throw IllegalArgumentException("not a JSON object")
        fun str(k: String) = (o[k] as? JsonPrimitive)?.takeIf { it.isString }?.content
        fun list(k: String) = (o[k] as? JsonArray).orEmpty()
            .mapNotNull { (it as? JsonPrimitive)?.takeIf { p -> p.isString }?.content?.take(200) }
            .filter { it.isNotBlank() }.distinct()
        val colors = (o["colors"] as? JsonObject).orEmpty().mapNotNull { (k, v) ->
            (v as? JsonPrimitive)?.takeIf { it.isString }?.content?.let(TaskColor::fromKey)?.let { k to it }
        }.toMap()
        val notes = (o["notes"] as? JsonObject).orEmpty().mapNotNull { (k, v) ->
            (v as? JsonPrimitive)?.takeIf { it.isString && it.content.isNotBlank() }?.let { k.take(200) to it.content.take(Board.NOTE_MAX) }
        }.toMap()
        return TakenTasks(list("now"), list("backlog"), list("later"), str("doneText"), colors, notes)
    }
}
