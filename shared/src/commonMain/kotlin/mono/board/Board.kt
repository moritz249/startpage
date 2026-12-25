package mono.board

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import mono.model.Column
import mono.model.Done
import mono.model.MonoState
import mono.model.TaskColor
import mono.timer.FocusTimer
import mono.with

/** Outcome of a board change that can be refused. */
sealed interface BoardResult {
    /** Changed (or already as wanted); [column] is where the task is now. */
    data class Ok(val state: MonoState, val column: Column?) : BoardResult

    /** The text is already an open task in [column]. */
    data class Duplicate(val column: Column) : BoardResult

    /** Empty text or unknown task. */
    data object Invalid : BoardResult
}

/**
 * Board rules: Now (at most [MAX_NOW], the first is the large task), Next, Someday and the Done list.
 * Pure functions mirroring deploy/index.html (addTask, finishTask, completeIn, moveTo, logDone, endEdit, save).
 *
 * Kotlin note: `object` is a singleton, used here like a Java class with only static methods (`Board.add(...)`).
 * Every function takes a state and returns a new one; `list + x`, `list - x` and `map + (k to v)` build new collections.
 */
object Board {
    const val MAX_NOW = 3
    const val HISTORY_MAX = 300
    const val NOTE_MAX = 2000

    /** Payload field: when the Done list was last cleared. */
    internal const val CLEARED = "historyDel"

    private val WHITESPACE = Regex("\\s+")

    /** Task texts are single-line: runs of whitespace become one space, ends are trimmed. */
    fun cleanText(text: String): String = text.replace(WHITESPACE, " ").trim()

    /**
     * Adds a task. [column] null: as in the web app, it becomes the focus if Now is empty, otherwise it goes to Next.
     * [Column.NOW]: it becomes the focus (front of Now); [Column.NEXT], [Column.SOMEDAY]: appended.
     * A text that is already open is refused; one from the Done list leaves the Done list.
     */
    fun add(s: MonoState, text: String, column: Column? = null): BoardResult {
        val t = cleanText(text)
        if (t.isEmpty()) return BoardResult.Invalid
        s.columnOf(t)?.let { return BoardResult.Duplicate(it) }
        val target = column ?: if (s.now.isEmpty()) Column.NOW else Column.NEXT
        var n = s.copy(history = s.history.filter { it.t != t })
        n = if (target == Column.NOW) n.copy(now = listOf(t) + n.now, doneText = null)
        else n.withColumn(target, n.column(target) + t)
        return BoardResult.Ok(tidy(n), target)
    }

    /** Brings a task back from the Done list, with its focus time; placed like [add] without a column. */
    fun restore(s: MonoState, text: String): BoardResult {
        val h = s.history.firstOrNull { it.t == text } ?: return BoardResult.Invalid
        s.columnOf(text)?.let { return BoardResult.Duplicate(it) }
        val withTime = if (h.ms != null && h.ms != 0L) s.copy(spent = s.spent + (text to h.ms)) else s
        return add(withTime, text)
    }

    /**
     * Completes an open task: it moves to the top of the Done list together with its focus time.
     * The focus task (Now[0], while no completed task is being shown) additionally becomes [MonoState.doneText]
     * (the short pause; [clearDone] ends it) and the timer is reset.
     */
    fun complete(s: MonoState, text: String, now: Long): MonoState {
        val col = s.columnOf(text) ?: return s
        if (col == Column.NOW && s.now.first() == text && s.doneText == null) {
            var n = FocusTimer.creditFocus(s, now)
            n = n.copy(now = n.now.drop(1), doneText = text)
            n = logDone(n, text, now)
            return tidy(FocusTimer.reset(n, now))
        }
        return tidy(logDone(s, text, now).withColumn(col, s.column(col) - text))
    }

    /** Ends the short pause after completing: the next task in Now becomes the focus. */
    fun clearDone(s: MonoState): MonoState = tidy(s.copy(doneText = null))

    /**
     * Moves an open task to [to] at [index] (null: at the end). Into Now at position 0 it becomes the focus.
     * If Now then has more than [MAX_NOW], the extra ones go to the front of Next.
     */
    fun move(s: MonoState, text: String, to: Column, index: Int? = null): MonoState {
        val from = s.columnOf(text) ?: return s
        var n = s.withColumn(from, s.column(from) - text)
        val list = n.column(to)
        val at = (index ?: list.size).coerceIn(0, list.size)
        n = n.withColumn(to, list.subList(0, at) + text + list.subList(at, list.size))
        if (to == Column.NOW && at == 0) n = n.copy(doneText = null)
        return tidy(n)
    }

    /** Deletes everything in Next, as the web app's “Clear Next” (colours, times and notes go with the tasks). */
    fun clearNext(s: MonoState): MonoState = tidy(s.copy(backlog = emptyList()))

    /**
     * The simple list shows several sections as one ([columns], in this order). It gets the new [order]; every section keeps its
     * number of tasks, so a task next to a border changes places with its neighbour. Ignored unless [order] has exactly these tasks.
     */
    fun arrange(s: MonoState, columns: List<Column>, order: List<String>): MonoState {
        val old = columns.flatMap { s.column(it) }
        if (order == old || order.size != old.size || order.toSet() != old.toSet()) return s
        var n = s
        var at = 0
        for (c in columns) {
            val size = s.column(c).size
            n = n.withColumn(c, order.subList(at, at + size))
            at += size
        }
        return tidy(n)
    }

    /** Someday is switched off: what is in there goes to the end of Next. */
    fun emptySomeday(s: MonoState): MonoState = if (s.later.isEmpty()) s else tidy(s.copy(backlog = s.backlog + s.later, later = emptyList()))

    /**
     * Clears the Done list. `historyDel` tells the other devices, otherwise merging would bring the entries back from there; it is
     * never before the newest entry, because a device whose clock is ahead may have written later times.
     */
    fun clearHistory(s: MonoState, now: Long): MonoState =
        if (s.history.isEmpty()) s
        else s.copy(history = emptyList(), extras = s.extras.with(CLEARED, JsonPrimitive(maxOf(now, s.history.maxOf { it.at }))))

    /** Deletes an open task (its colour, time and note go with it). */
    fun remove(s: MonoState, text: String): MonoState {
        val col = s.columnOf(text) ?: return s
        return tidy(s.withColumn(col, s.column(col) - text))
    }

    /** Renames an open task; colour, focus time, note, a running timer, icon and due date move along. */
    fun rename(s: MonoState, old: String, new: String): BoardResult {
        val v = cleanText(new)
        val col = s.columnOf(old) ?: return BoardResult.Invalid
        if (v.isEmpty()) return BoardResult.Invalid
        if (v == old) return BoardResult.Ok(s, col)
        s.columnOf(v)?.let { return BoardResult.Duplicate(it) }
        fun <V> Map<String, V>.moved(): Map<String, V> = this[old]?.let { (this - old) + (v to it) } ?: this
        val n = s.withColumn(col, s.column(col).map { if (it == old) v else it }).copy(
            colors = s.colors.moved(),
            spent = s.spent.moved(),
            notes = s.notes.moved(),
            timer = if (s.timer.task == old) s.timer.copy(task = v) else s.timer,
            extras = JsonObject(s.extras.mapValues { (k, e) -> if (k in TaskDetails.FIELDS && e is JsonObject) JsonObject(e.moved()) else e }),
        )
        return BoardResult.Ok(tidy(n), col)
    }

    /** Sets or (with null) removes the colour of a task. */
    fun setColor(s: MonoState, text: String, color: TaskColor?): MonoState =
        tidy(s.copy(colors = if (color == null) s.colors - text else s.colors + (text to color)))

    /** Sets the note of a task (at most [NOTE_MAX] characters); a blank note removes it. */
    fun setNote(s: MonoState, text: String, note: String): MonoState =
        tidy(s.copy(notes = if (note.isBlank()) s.notes - text else s.notes + (text to note.take(NOTE_MAX))))

    /** Puts a task at the top of the Done list; its focus time moves from [MonoState.spent] into the entry. */
    fun logDone(s: MonoState, text: String, now: Long): MonoState {
        val ms = s.spent[text] ?: 0L
        val entry = Done(text, now, ms.takeIf { it != 0L })
        return s.copy(
            history = (listOf(entry) + s.history.filter { it.t != text }).take(HISTORY_MAX),
            spent = s.spent - text,
        )
    }

    /** Completed tasks matching [query] that aren't open again, for suggestions while typing (like the web app). */
    fun suggestions(s: MonoState, query: String, limit: Int = 5): List<String> {
        val open = s.open.toSet()
        val known = s.history.map { it.t }.filter { it !in open }
        val q = query.trim().lowercase()
        if (q.isEmpty()) return known.take(limit)
        val starts = known.filter { it.lowercase().startsWith(q) }
        val contains = known.filter { !it.lowercase().startsWith(q) && it.lowercase().contains(q) }
        return (starts + contains).filter { it.lowercase() != q }.take(limit)
    }

    /**
     * Keeps the state consistent, as the web app does on every save: Now holds at most [MAX_NOW] (the rest goes to the
     * front of Next); colours, times, notes, icons and due dates of tasks that are neither open nor being shown as done are dropped,
     * and so are blank notes.
     */
    fun tidy(s: MonoState): MonoState {
        var n = s
        if (n.now.size > MAX_NOW) n = n.copy(now = n.now.take(MAX_NOW), backlog = n.now.drop(MAX_NOW) + n.backlog)
        val all = (n.open + listOfNotNull(n.doneText)).toSet()
        val colors = n.colors.filterKeys { it in all }
        val spent = n.spent.filterKeys { it in all }
        val notes = n.notes.filter { (k, v) -> k in all && v.isNotBlank() }
        n = TaskDetails.tidy(n, all)
        return if (colors.size == n.colors.size && spent.size == n.spent.size && notes.size == n.notes.size) n
        else n.copy(colors = colors, spent = spent, notes = notes)
    }
}
