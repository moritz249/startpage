package mono.model

import kotlinx.serialization.json.JsonObject

/** The three board sections. [key] is the field name in the sync payload. */
enum class Column(val key: String) {
    NOW("now"), BACKLOG("backlog"), LATER("later");

    companion object {
        fun fromKey(key: String): Column? = entries.firstOrNull { it.key == key }
    }
}

/** Task colours; [key] is the value in the payload's `colors` map. */
enum class TaskColor(val key: String) {
    RED("red"), ORANGE("orange"), YELLOW("yellow"), GREEN("green"), BLUE("blue"), PURPLE("purple");

    companion object {
        fun fromKey(key: String): TaskColor? = entries.firstOrNull { it.key == key }
    }
}

enum class TimerMode(val key: String) {
    FOCUS("focus"), BREAK("break");

    val other: TimerMode get() = if (this == FOCUS) BREAK else FOCUS

    companion object {
        fun fromKey(key: String): TimerMode? = entries.firstOrNull { it.key == key }
    }
}

/** An entry of the Done list: text [t], completion time [at] (ms since 1970), focus time [ms] (null if none). */
data class Done(val t: String, val at: Long, val ms: Long? = null)

/**
 * The focus timer. Running: [endsAt] is set and the remaining time is `endsAt - now`.
 * Paused: [left] holds the remaining time. Fresh (never started in this phase): not running and [left] is null.
 * [at] is the time of the last change (the newer one wins when syncing).
 * [runFrom] exists only on this device: from when the running focus time has not yet been credited to the task.
 */
data class TimerState(
    val mode: TimerMode = TimerMode.FOCUS,
    val running: Boolean = false,
    val endsAt: Long = 0,
    val left: Long? = null,
    val task: String? = null,
    val at: Long = 0,
    val runFrom: Long = 0,
)

/**
 * Everything that is synced between devices, field for field as in docs/sync-format.md.
 * Tasks have no IDs: the text is the key for [colors], [spent], [notes] and [TimerState.task].
 * [extras] holds payload fields this client doesn't know (e.g. `themes`); they are written back unchanged.
 *
 * Kotlin note: a `data class` gets equals/hashCode/toString and `copy(...)` for free. Every field is a `val` and every
 * collection read-only, so a state is never changed in place: changes create a new one with `copy(now = …)`.
 * Types ending in `?` (`String?`) may be null; all others never are.
 */
data class MonoState(
    val now: List<String> = emptyList(),
    val backlog: List<String> = emptyList(),
    val later: List<String> = emptyList(),
    val doneText: String? = null,
    val history: List<Done> = emptyList(),
    val colors: Map<String, TaskColor> = emptyMap(),
    val spent: Map<String, Long> = emptyMap(),
    val notes: Map<String, String> = emptyMap(),
    val timer: TimerState = TimerState(),
    val focusMin: Int = 25,
    val breakMin: Int = 5,
    val extras: JsonObject = JsonObject(emptyMap()),
) {
    /** The large task in the middle, if any. */
    val focus: String? get() = now.firstOrNull()

    fun column(c: Column): List<String> = when (c) {
        Column.NOW -> now
        Column.BACKLOG -> backlog
        Column.LATER -> later
    }

    fun withColumn(c: Column, list: List<String>): MonoState = when (c) {
        Column.NOW -> copy(now = list)
        Column.BACKLOG -> copy(backlog = list)
        Column.LATER -> copy(later = list)
    }

    /** The section an open task is in, or null. */
    fun columnOf(text: String): Column? = Column.entries.firstOrNull { text in column(it) }

    /** All open tasks: Now, then Next, then Someday. */
    val open: List<String> get() = now + backlog + later
}
