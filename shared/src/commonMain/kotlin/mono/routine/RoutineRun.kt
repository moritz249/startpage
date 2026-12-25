package mono.routine

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import mono.fields
import mono.items
import mono.number
import mono.text

/** How a step ended: [done] or skipped, and how long it really took. */
data class StepMark(val done: Boolean, val ms: Long)

/**
 * A routine while it runs, one step at a time. Pure like the timer: every change returns a new run, time comes in as a parameter.
 *
 * A step with minutes counts down and then on into overtime; it never jumps ahead by itself. [endsAt] is set while the clock
 * runs, [left] holds the rest while it is paused. The steps are a copy, so a change on another device doesn't disturb the run.
 * Only this device knows about it ([encode]/[decode] for keeping it across a restart); what is synced is the log at the end.
 */
data class RoutineRun(
    val routineId: String,
    val steps: List<RoutineStep>,
    val isShort: Boolean,
    val index: Int,
    val startedAt: Long,
    val endsAt: Long,
    val left: Long,
    val stepAt: Long,
    val pausedAt: Long = 0,
    val pausedMs: Long = 0,
    val marks: List<StepMark> = emptyList(),
    /** When the last step was finished, 0 while the run goes on. */
    val finishedAt: Long = 0,
    /** When the routine was completed before this run, for taking the end back. */
    val lastBefore: Long = 0,
    /** The skipped steps were already offered again once. */
    val caughtUp: Boolean = false,
) {
    val isFinished: Boolean get() = finishedAt != 0L
    val step: RoutineStep get() = steps[index]
    val next: RoutineStep? get() = steps.getOrNull(index + 1)
    val stepMs: Long get() = step.minutes * MINUTE
    val isPaused: Boolean get() = stepMs > 0 && endsAt == 0L
    val doneCount: Int get() = marks.count { it.done }
    val skippedCount: Int get() = if (caughtUp) 0 else marks.count { !it.done }

    /** What is left of the step; negative = overtime. 0 for a step without a timer. */
    fun remaining(now: Long): Long = if (stepMs == 0L) 0 else if (endsAt != 0L) endsAt - now else left

    fun pause(now: Long): RoutineRun = if (stepMs == 0L || endsAt == 0L) this else copy(left = endsAt - now, endsAt = 0, pausedAt = now)

    fun resume(now: Long): RoutineRun =
        if (!isPaused) this else copy(endsAt = now + left, pausedMs = pausedMs + if (pausedAt > 0) now - pausedAt else 0, pausedAt = 0)

    /** One minute more; after the time is up, one minute from now. */
    fun addMinute(now: Long): RoutineRun = when {
        stepMs == 0L -> this
        endsAt != 0L -> copy(endsAt = maxOf(endsAt, now) + MINUTE)
        else -> copy(left = maxOf(left, 0) + MINUTE)
    }

    /** One minute less, at most down to now. */
    fun removeMinute(now: Long): RoutineRun = when {
        stepMs == 0L || remaining(now) <= 0 -> this
        endsAt != 0L -> copy(endsAt = maxOf(now, endsAt - MINUTE))
        else -> copy(left = maxOf(0, left - MINUTE))
    }

    /** Step done or skipped: the next one begins, after the last one the run is finished. */
    fun advance(done: Boolean, now: Long): RoutineRun {
        if (isFinished) return this
        val took = maxOf(0, now - stepAt - pausedMs - if (pausedAt > 0) now - pausedAt else 0)
        val marked = copy(marks = marks.take(index) + StepMark(done, if (done) took else 0))
        return if (index + 1 < steps.size) marked.begin(index + 1, now) else marked.copy(finishedAt = now, endsAt = 0, left = 0, pausedAt = 0)
    }

    /** The previous step begins again; on a finished run, the last one. */
    fun back(now: Long): RoutineRun {
        val to = if (isFinished) index else index - 1
        return if (to < 0) this else copy(marks = marks.take(to), finishedAt = 0).begin(to, now)
    }

    /** After the end: the skipped steps come once more. */
    fun catchUp(now: Long): RoutineRun {
        if (!isFinished || skippedCount == 0) return this
        val skipped = steps.filterIndexed { i, _ -> !marks[i].done }
        return copy(steps = steps + skipped, finishedAt = 0, caughtUp = true).begin(steps.size, now)
    }

    private fun begin(i: Int, now: Long): RoutineRun {
        val ms = steps[i].minutes * MINUTE
        return copy(index = i, stepAt = now, pausedAt = 0, pausedMs = 0, endsAt = if (ms > 0) now + ms else 0, left = ms)
    }

    fun encode(): String = JsonObject(mapOf(
        "id" to JsonPrimitive(routineId),
        "steps" to JsonArray(steps.map { JsonArray(listOf(JsonPrimitive(it.text), JsonPrimitive(it.minutes), JsonPrimitive(it.icon), JsonPrimitive(it.isOptional))) }),
        "short" to JsonPrimitive(isShort), "caughtUp" to JsonPrimitive(caughtUp),
        "marks" to JsonArray(marks.map { JsonArray(listOf(JsonPrimitive(it.done), JsonPrimitive(it.ms))) }),
        "n" to JsonArray(listOf(index.toLong(), startedAt, endsAt, left, stepAt, pausedAt, pausedMs, finishedAt, lastBefore).map(::JsonPrimitive)),
    )).toString()

    companion object {
        private const val MINUTE = 60_000L

        /** Null if the routine has no steps. */
        fun start(r: Routine, short: Boolean, now: Long): RoutineRun? {
            val steps = if (short) r.shortSteps else r.steps
            if (steps.isEmpty()) return null
            return RoutineRun(r.id, steps, short, 0, startedAt = now, endsAt = 0, left = 0, stepAt = now, lastBefore = r.last).begin(0, now)
        }

        /** Null if [text] isn't a run this version can read. */
        fun decode(text: String): RoutineRun? {
            val o = runCatching { Json.parseToJsonElement(text) }.getOrNull().fields()
            val n = o["n"].items().map { it.number() ?: return null }
            val steps = o["steps"].items().map { e ->
                val f = e.items()
                RoutineStep(f.getOrNull(0).text() ?: return null, f.getOrNull(1).number()?.toInt() ?: 0, f.getOrNull(2).text(), isTrue(f.getOrNull(3)))
            }
            val id = o["id"].text() ?: return null
            if (n.size != 9 || n[0].toInt() !in steps.indices) return null
            val marks = o["marks"].items().map { StepMark(isTrue(it.items().getOrNull(0)), it.items().getOrNull(1).number() ?: 0) }
            return RoutineRun(id, steps, isTrue(o["short"]), n[0].toInt(), n[1], n[2], n[3], n[4], n[5], n[6], marks, n[7], n[8], isTrue(o["caughtUp"]))
        }

        private fun isTrue(e: JsonElement?): Boolean = (e as? JsonPrimitive)?.content == "true"
    }
}
