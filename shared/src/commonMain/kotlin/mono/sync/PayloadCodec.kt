package mono.sync

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.putJsonObject
import mono.board.Board
import mono.model.Done
import mono.model.MonoState
import mono.model.TaskColor
import mono.model.TimerMode
import mono.model.TimerState
import kotlin.math.roundToLong

class PayloadException(message: String, cause: Throwable? = null) : Exception(message, cause)

/**
 * The sync payload (docs/sync-format.md, section 5) ↔ [MonoState].
 * Writes the format version [FORMAT] as `v` and the fields in the web app's order (so the JSON matches `syncPayload()`),
 * drops blank notes and `ms: 0`, and writes unknown fields from [MonoState.extras] back unchanged. Reading is lenient: missing or malformed fields get
 * their defaults, as the web app would treat them.
 */
object PayloadCodec {
    /** Payload format version this client writes (`SYNC_V` in the web app). A payload with a higher `v` is only read. */
    const val FORMAT = 1

    /** Fields this client understands; everything else goes to [MonoState.extras]. */
    val KNOWN = setOf(
        "v", "now", "backlog", "later", "doneText", "history", "colors", "spent", "notes", "timer", "focusMin", "breakMin",
    )

    /** Payload as JSON text. */
    fun encode(s: MonoState): String = toJson(s).toString()

    /** Payload as JSON tree; [local] adds `timer.runFrom`, which only exists on this device (for local storage). */
    fun toJson(s: MonoState, local: Boolean = false): JsonObject = buildJsonObject {
        put("v", FORMAT)
        putJsonArray("now") { s.now.forEach { add(JsonPrimitive(it)) } }
        putJsonArray("backlog") { s.backlog.forEach { add(JsonPrimitive(it)) } }
        putJsonArray("later") { s.later.forEach { add(JsonPrimitive(it)) } }
        put("doneText", s.doneText)
        putJsonArray("history") {
            s.history.forEach { h ->
                addJsonObject {
                    put("t", h.t)
                    put("at", h.at)
                    if (h.ms != null && h.ms != 0L) put("ms", h.ms)
                }
            }
        }
        putJsonObject("colors") { s.colors.forEach { (k, v) -> put(k, v.key) } }
        putJsonObject("spent") { s.spent.forEach { (k, v) -> put(k, v) } }
        putJsonObject("notes") { s.notes.forEach { (k, v) -> if (v.isNotBlank()) put(k, v) } }
        putJsonObject("timer") {
            val t = s.timer
            put("mode", t.mode.key)
            put("running", t.running)
            put("endsAt", t.endsAt)
            put("left", t.left)
            put("task", t.task)
            put("at", t.at)
            if (local) put("runFrom", t.runFrom)
        }
        put("focusMin", s.focusMin)
        put("breakMin", s.breakMin)
        s.extras.forEach { (k, v) -> if (k !in KNOWN) put(k, v) }
    }

    /** Reads a payload; throws [PayloadException] if it isn't a JSON object. */
    fun decode(json: String): MonoState {
        val element = try {
            Json.parseToJsonElement(json)
        } catch (e: Exception) {
            throw PayloadException("Payload is not valid JSON", e)
        }
        return fromJson(element as? JsonObject ?: throw PayloadException("Payload is not a JSON object"))
    }

    fun fromJson(o: JsonObject): MonoState {
        val t = o["timer"] as? JsonObject ?: JsonObject(emptyMap())
        return MonoState(
            now = strings(o["now"]),
            backlog = strings(o["backlog"]),
            later = strings(o["later"]),
            doneText = o["doneText"].string(),
            history = (o["history"] as? JsonArray).orEmpty().mapNotNull { e ->
                val h = e as? JsonObject ?: return@mapNotNull null
                val text = h["t"].string() ?: return@mapNotNull null
                Done(text, h["at"].long() ?: 0L, h["ms"].long()?.takeIf { it != 0L })
            },
            colors = entries(o["colors"]) { it.string()?.let(TaskColor::fromKey) },
            spent = entries(o["spent"]) { it.long() },
            notes = entries(o["notes"]) { e -> e.string()?.takeIf { it.isNotBlank() }?.take(Board.NOTE_MAX) },
            timer = TimerState(
                mode = t["mode"].string()?.let(TimerMode::fromKey) ?: TimerMode.FOCUS,
                running = (t["running"] as? JsonPrimitive)?.booleanOrNull ?: false,
                endsAt = t["endsAt"].long() ?: 0L,
                left = t["left"].long(),
                task = t["task"].string(),
                at = t["at"].long() ?: 0L,
                runFrom = t["runFrom"].long() ?: 0L,
            ),
            focusMin = o["focusMin"].long()?.toInt() ?: 25,
            breakMin = o["breakMin"].long()?.toInt() ?: 5,
            extras = JsonObject(o.filterKeys { it !in KNOWN }),
        )
    }

    /** Format version of a payload as JSON text: its `v`, 0 if missing (web app before 13 Dec 2026) or unreadable. */
    fun formatOf(json: String): Int {
        val o = runCatching { Json.parseToJsonElement(json) }.getOrNull() as? JsonObject ?: return 0
        return o["v"].long()?.toInt() ?: 0
    }

    /** Same payload (ignores field order and anything that isn't synced). [last] is a payload as JSON text. */
    fun samePayload(s: MonoState, last: String?): Boolean =
        last != null && runCatching { Json.parseToJsonElement(last) }.getOrNull() == toJson(s)

    // Extension functions: called like methods on a JSON element, `o["now"].string()`; they return null for a wrong type.
    private fun JsonElement?.string(): String? = (this as? JsonPrimitive)?.takeIf { it.isString }?.content

    private fun JsonElement?.long(): Long? {
        val p = this as? JsonPrimitive ?: return null
        if (p is JsonNull || p.isString) return null
        return p.longOrNull ?: p.doubleOrNull?.takeIf { it.isFinite() }?.roundToLong()
    }

    private fun strings(e: JsonElement?): List<String> = (e as? JsonArray).orEmpty().mapNotNull { it.string() }.distinct()

    private fun <V : Any> entries(e: JsonElement?, value: (JsonElement) -> V?): Map<String, V> {
        val o = e as? JsonObject ?: return emptyMap()
        val out = LinkedHashMap<String, V>()
        o.forEach { (k, v) -> value(v)?.let { out[k] = it } }
        return out
    }
}
