package mono.routine

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import mono.board.TaskDetails
import mono.fields
import mono.items
import mono.model.MonoState
import mono.model.TaskColor
import mono.number
import mono.text
import mono.with
import kotlin.random.Random

/** One step: [minutes] 0 = without a timer; [optional] steps are left out of the short version. */
data class RoutineStep(val text: String, val minutes: Int = 0, val icon: String? = null, val isOptional: Boolean = false)

/** Where a routine made from a template comes from; [url] is always https. */
data class RoutineSource(val title: String, val url: String? = null)

/**
 * A recurring sequence of steps. Unlike a task it has an [id] and stays after it was completed.
 * [days] as in JavaScript: 0 = Sunday … 6 = Saturday. [time] `HH:MM`. [last] = last completed (ms since 1970), 0 = never.
 */
data class Routine(
    val id: String,
    val name: String = "",
    val trigger: String = "",
    val steps: List<RoutineStep> = emptyList(),
    val icon: String? = null,
    val color: TaskColor? = null,
    val days: List<Int> = emptyList(),
    val time: String? = null,
    val source: RoutineSource? = null,
    val last: Long = 0,
) {
    val minutes: Int get() = steps.sumOf { it.minutes }

    /** Without the optional steps; all of them if every step is optional. */
    val shortSteps: List<RoutineStep> get() = steps.filter { !it.isOptional }.ifEmpty { steps }

    companion object {
        /** Like the web app: time and four random characters, base 36. */
        fun newId(now: Long): String = now.toString(36) + (1..4).map { "0123456789abcdefghijklmnopqrstuvwxyz"[Random.nextInt(36)] }.joinToString("")
    }
}

/**
 * Routines in the synced state (payload fields `routines` and `routinesDel`, docs/sync-format.md). They stay JSON in
 * [MonoState.extras], and every change keeps the fields it doesn't know.
 */
object Routines {
    const val MAX_MINUTES = 720
    private const val NAME_MAX = 80
    private const val STEP_MAX = 200
    private const val LOG_MAX = 30
    private const val DELETED_MAX = 200
    private const val LIST = "routines"
    private const val DELETED = "routinesDel"

    fun list(s: MonoState): List<Routine> = raw(s).mapNotNull(::read)

    fun find(s: MonoState, id: String): Routine? = list(s).firstOrNull { it.id == id }

    /** Adds [r] or changes the routine with its id. Unchanged: nothing happens, so that no sync is triggered. */
    fun save(s: MonoState, r: Routine, now: Long): MonoState {
        val old = raw(s).firstOrNull { idOf(it) == r.id }
        val clean = clean(r)
        if (old != null && read(old)?.copy(last = 0) == clean.copy(last = 0)) return s
        return put(s, write(clean, old ?: JsonObject(mapOf("id" to JsonPrimitive(r.id)))).with("at", JsonPrimitive(newer(old, now))))
    }

    /** The id is remembered, so that the routine doesn't come back from another device. */
    fun delete(s: MonoState, id: String): MonoState {
        if (raw(s).none { idOf(it) == id }) return s
        val deleted = (s.extras[DELETED].items().mapNotNull { it.text() } - id + id).takeLast(DELETED_MAX)
        return write(s, raw(s).filter { idOf(it) != id }, deleted)
    }

    /** Brings [r] back under a new id: the old one may already count as deleted on the other devices. */
    fun restore(s: MonoState, r: Routine, now: Long): MonoState {
        val id = Routine.newId(now)
        val n = save(s, r.copy(id = id), now)
        return if (r.last == 0L) n else edit(n, id, now) { it.with("last", JsonPrimitive(r.last)) }
    }

    /** Notes a finished run: when, how long it took, and how long each step really took (at most 30 runs are kept). */
    fun log(s: MonoState, run: RoutineRun, now: Long): MonoState = edit(s, run.routineId, now) { o ->
        val entry = JsonObject(buildMap {
            put("at", JsonPrimitive(run.finishedAt))
            put("ms", JsonPrimitive(seconds(run.finishedAt - run.startedAt)))
            put("s", JsonArray(run.marks.mapIndexedNotNull { i, m ->
                if (!m.done || m.ms <= 0) null else JsonArray(listOf(JsonPrimitive(run.steps[i].text), JsonPrimitive(seconds(m.ms))))
            }))
            if (run.isShort) put("short", JsonPrimitive(1))
        })
        o.with("log", JsonArray((o["log"].items() + entry).takeLast(LOG_MAX))).with("last", JsonPrimitive(run.finishedAt))
    }

    /** Takes back what [log] noted for [run]. */
    fun unlog(s: MonoState, run: RoutineRun, now: Long): MonoState = edit(s, run.routineId, now) { o ->
        val log = o["log"].items().filter { it.fields()["at"].number() != run.finishedAt }
        o.with("log", if (log.isEmpty()) null else JsonArray(log)).with("last", if (run.lastBefore == 0L) null else JsonPrimitive(run.lastBefore))
    }

    // ---- JSON ----

    private fun raw(s: MonoState): List<JsonObject> = s.extras[LIST].items().filterIsInstance<JsonObject>()

    private fun idOf(o: JsonObject): String? = o["id"].text()?.takeIf { it.isNotEmpty() }

    private fun seconds(ms: Long): Long = (ms + 500) / 1000 * 1000

    /** The newer change wins between devices; + 1: a device whose clock is behind can still change a routine. */
    private fun newer(old: JsonObject?, now: Long): Long = maxOf(now, (old?.get("at").number() ?: 0) + 1)

    private fun edit(s: MonoState, id: String, now: Long, change: (JsonObject) -> JsonObject): MonoState {
        val old = raw(s).firstOrNull { idOf(it) == id } ?: return s
        return put(s, change(old).with("at", JsonPrimitive(newer(old, now))))
    }

    /** Sorted by id, as the web app keeps them: the order must be the same on every device. */
    private fun put(s: MonoState, r: JsonObject): MonoState =
        write(s, (raw(s).filter { idOf(it) != idOf(r) } + r).sortedBy { idOf(it).orEmpty() }, s.extras[DELETED].items().mapNotNull { it.text() })

    private fun write(s: MonoState, list: List<JsonObject>, deleted: List<String>): MonoState =
        s.copy(extras = JsonObject(s.extras + (LIST to JsonArray(list)) + (DELETED to JsonArray(deleted.map(::JsonPrimitive)))))

    /** Tolerant: a step may also be a plain string, and minutes may be missing. */
    private fun read(o: JsonObject): Routine? {
        val id = idOf(o) ?: return null
        val source = o["src"].fields()
        return Routine(
            id = id,
            name = o["name"].text().orEmpty().trim(),
            trigger = o["when"].text().orEmpty().trim(),
            steps = o["steps"].items().mapNotNull(::readStep),
            icon = o["icon"].text()?.takeIf { it.isNotEmpty() },
            color = o["color"].text()?.let(TaskColor::fromKey),
            days = o["days"].items().mapNotNull { it.number()?.toInt() }.filter { it in 0..6 }.distinct().sorted(),
            time = o["time"].text()?.takeIf(TaskDetails::isTime),
            source = source["t"].text()?.takeIf { it.isNotEmpty() }?.let { t -> RoutineSource(t, source["u"].text()?.takeIf { it.startsWith("https://") }) },
            last = o["last"].number() ?: 0,
        )
    }

    private fun readStep(e: JsonElement): RoutineStep? {
        val o = e.fields()
        val text = (e.text() ?: o["t"].text().orEmpty()).trim()
        if (text.isEmpty()) return null
        val minutes = (o["min"].number() ?: 0).coerceIn(0, MAX_MINUTES.toLong()).toInt()
        val optional = o["opt"].let { (it.number() ?: 0) != 0L || (it as? JsonPrimitive)?.content == "true" }
        return RoutineStep(text, minutes, o["icon"].text()?.takeIf { it.isNotEmpty() }, optional)
    }

    private fun clean(r: Routine): Routine = r.copy(
        name = r.name.trim().take(NAME_MAX),
        trigger = r.trigger.trim().take(NAME_MAX),
        steps = r.steps.mapNotNull { s ->
            val t = s.text.trim().take(STEP_MAX)
            if (t.isEmpty()) null else s.copy(text = t, minutes = s.minutes.coerceIn(0, MAX_MINUTES))
        },
        days = r.days.filter { it in 0..6 }.distinct().sorted(),
        time = r.time?.takeIf(TaskDetails::isTime),
    )

    private fun write(r: Routine, old: JsonObject): JsonObject = old
        .with("name", JsonPrimitive(r.name))
        .with("icon", r.icon?.let(::JsonPrimitive))
        .with("color", r.color?.let { JsonPrimitive(it.key) })
        .with("when", r.trigger.takeIf { it.isNotEmpty() }?.let(::JsonPrimitive))
        .with("days", r.days.takeIf { it.isNotEmpty() }?.let { d -> JsonArray(d.map(::JsonPrimitive)) })
        .with("time", r.time?.let(::JsonPrimitive))
        .with("steps", JsonArray(r.steps.map { s ->
            JsonObject(buildMap {
                put("t", JsonPrimitive(s.text))
                put("min", JsonPrimitive(s.minutes))
                s.icon?.let { put("icon", JsonPrimitive(it)) }
                if (s.isOptional) put("opt", JsonPrimitive(1))
            })
        }))
        .with("src", r.source?.let { src ->
            JsonObject(buildMap {
                put("t", JsonPrimitive(src.title))
                src.url?.let { put("u", JsonPrimitive(it)) }
            })
        })
}
