package mono.sync

import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.doubleOrNull
import mono.model.MonoState
import kotlin.random.Random

/**
 * This device in the list of connected devices: a random [id] (16 hex characters, kept by the app), a [name]
 * (at most 40 characters), [kind] `phone`/`tablet`/`desktop` and [app] (`android`, `ios`).
 */
data class DeviceSelf(val id: String, val name: String, val kind: String, val app: String) {
    companion object {
        fun newId(random: Random = Random.Default): String =
            random.nextBytes(8).joinToString("") { (it.toInt() and 0xff).toString(16).padStart(2, '0') }
    }
}

/** One entry of the list, for display. */
data class DeviceEntry(val id: String, val name: String, val kind: String?, val app: String?, val seen: Long, val out: Long?)

/**
 * The connected devices (payload field `devices`, docs/sync-format.md), as `syncDevices` / `removeDevice` in the web app.
 * The core keeps the list in [MonoState.extras] under `devices`, so it is saved and synced with the rest; [Merger]
 * merges two lists. Every function is pure.
 */
object Devices {
    const val KEY = "devices"
    /** Own `seen` is refreshed with every upload, otherwise at most this often (a reading device doesn't write). */
    const val FRESH_MS = 6 * 3600_000L
    /** Other entries not seen for this long are dropped when writing. */
    const val KEEP_MS = 180 * 86_400_000L
    /** Removed entries are dropped this long after removal. */
    const val OUT_KEEP_MS = 30 * 86_400_000L
    private const val MAX_NAME = 40   // not NAME_MAX: that is a macro in the C headers of iOS

    fun of(s: MonoState): JsonObject = s.extras[KEY] as? JsonObject ?: JsonObject(emptyMap())

    private fun with(s: MonoState, d: JsonObject): MonoState = s.copy(extras = JsonObject(s.extras + (KEY to d)))

    /** Without the list (sync turned off, or a new code: the list starts empty). */
    fun clear(s: MonoState): MonoState = if (KEY in s.extras) s.copy(extras = JsonObject(s.extras - KEY)) else s

    private fun num(o: JsonObject?, key: String): Long =
        ((o?.get(key) as? JsonPrimitive)?.takeIf { !it.isString })?.doubleOrNull?.toLong() ?: 0L

    /**
     * Writes this device's entry: when it is missing, its name changed, [force] (before an upload) or it is older than
     * [FRESH_MS]; keeps an `out` already on it. Drops stale and long-removed entries of other devices.
     */
    fun touch(s: MonoState, self: DeviceSelf, now: Long, force: Boolean): MonoState {
        val d = of(s)
        val e = d[self.id] as? JsonObject
        val name = self.name.take(MAX_NAME)
        val out = LinkedHashMap<String, JsonElement>()
        for ((k, v) in d) {
            if (k == self.id) continue
            val o = v as? JsonObject
            val outAt = num(o, "out")
            if (now - num(o, "seen") > KEEP_MS || (outAt > 0 && now - outAt > OUT_KEEP_MS)) continue
            out[k] = v
        }
        val stale = e == null || (e["name"] as? JsonPrimitive)?.content != name || force || now - num(e, "seen") > FRESH_MS
        out[self.id] = if (stale) {
            JsonObject((e ?: JsonObject(emptyMap())) + mapOf(
                "name" to JsonPrimitive(name), "kind" to JsonPrimitive(self.kind), "app" to JsonPrimitive(self.app), "seen" to JsonPrimitive(now),
            ))
        } else e!!
        val next = JsonObject(out.entries.sortedBy { it.key }.associate { it.key to it.value })
        return if (next == d) s else with(s, next)
    }

    /** When [id] was removed by another device (its entry's `out`), null if not. */
    fun outOf(s: MonoState, id: String): Long? = num(of(s)[id] as? JsonObject, "out").takeIf { it > 0 }

    /** Whether another device removed [id]. */
    fun isOut(s: MonoState, id: String): Boolean = outOf(s, id) != null

    /** Sets `out` on an entry ([at] = time of removal), or takes it away again ([at] null, for undo). */
    fun markOut(s: MonoState, id: String, at: Long?): MonoState {
        val d = of(s)
        val e = d[id] as? JsonObject ?: return s
        val next = if (at != null) JsonObject(e + ("out" to JsonPrimitive(at))) else JsonObject(e - "out")
        return with(s, JsonObject(d + (id to next)))
    }

    /** The list for display: entries not removed (and always this device, first), then most recently active. */
    fun list(s: MonoState, self: DeviceSelf?, now: Long): List<DeviceEntry> {
        val all = of(s).mapNotNull { (k, v) ->
            val o = v as? JsonObject ?: return@mapNotNull null
            if (num(o, "out") > 0 && k != self?.id) return@mapNotNull null
            fun str(key: String) = (o[key] as? JsonPrimitive)?.takeIf { it.isString && it !is JsonNull }?.content
            DeviceEntry(k, str("name") ?: "?", str("kind"), str("app"), num(o, "seen"), num(o, "out").takeIf { it > 0 })
        }.toMutableList()
        if (self != null && all.none { it.id == self.id }) all += DeviceEntry(self.id, self.name, self.kind, self.app, now, null)
        return all.sortedWith(compareByDescending<DeviceEntry> { it.id == self?.id }.thenByDescending { it.seen })
    }
}
