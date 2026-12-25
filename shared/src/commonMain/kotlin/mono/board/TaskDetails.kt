package mono.board

import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import mono.fields
import mono.model.MonoState
import mono.text

/** When a task is due: [day] as `2026-12-24`, [time] (`09:00`) if there is a reminder on that day. Local time, no time zone. */
data class Due(val day: String, val time: String? = null)

/**
 * Icon and due date of a task (payload fields `icons` and `due`, docs/sync-format.md). They stay in [MonoState.extras] as they
 * arrived, so nothing a newer client put in gets lost; these functions read and change single entries.
 */
object TaskDetails {
    const val ICONS = "icons"
    const val DUE = "due"

    /** The fields keyed by task text that live in [MonoState.extras]. */
    val FIELDS = listOf(ICONS, DUE)

    private val DAY = Regex("\\d{4}-\\d\\d-\\d\\d")
    private val TIME = Regex("([01]\\d|2[0-3]):[0-5]\\d")

    fun isTime(s: String?): Boolean = s != null && TIME.matches(s)

    /** Name of the icon (Lucide), also if this client can't draw it. */
    fun icon(s: MonoState, text: String): String? = s.extras[ICONS].fields()[text].text()?.takeIf { it.isNotEmpty() }

    fun due(s: MonoState, text: String): Due? {
        val o = s.extras[DUE].fields()[text].fields()
        val day = o["d"].text()?.takeIf { DAY.matches(it) } ?: return null
        return Due(day, o["r"].text()?.takeIf(::isTime))
    }

    fun setIcon(s: MonoState, text: String, icon: String?): MonoState = set(s, ICONS, text, icon?.let(::JsonPrimitive))

    fun setDue(s: MonoState, text: String, due: Due?): MonoState = set(s, DUE, text, due?.let { d ->
        JsonObject(buildMap {
            put("d", JsonPrimitive(d.day))
            d.time?.let { put("r", JsonPrimitive(it)) }
        })
    })

    private fun set(s: MonoState, field: String, text: String, value: JsonElement?): MonoState {
        if (value != null && s.columnOf(text) == null) return s
        val old = s.extras[field].fields()
        return Board.tidy(put(s, field, if (value == null) old - text else old + (text to value)))
    }

    /** Drops entries of tasks that are gone, as the web app does on every save. */
    internal fun tidy(s: MonoState, tasks: Set<String>): MonoState = FIELDS.fold(s) { n, field ->
        val old = n.extras[field].fields()
        val kept = old.filterKeys { it in tasks }
        if (kept.size == old.size) n else put(n, field, kept)
    }

    /** Both fields as they were in [from] (for undo). */
    internal fun restore(s: MonoState, from: MonoState): MonoState = FIELDS.fold(s) { n, field -> n.copy(extras = JsonObject(from.extras[field]?.let { n.extras + (field to it) } ?: (n.extras - field))) }

    /** `icons` stays as an empty object, `due` is only there once a task has a date: both as in the web app. */
    private fun put(s: MonoState, field: String, entries: Map<String, JsonElement>): MonoState =
        s.copy(extras = JsonObject(if (field == DUE && entries.isEmpty()) s.extras - field else s.extras + (field to JsonObject(entries))))
}
