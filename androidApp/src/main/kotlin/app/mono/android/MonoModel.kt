package app.mono.android

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import mono.Clock
import mono.MonoController
import mono.board.Board
import mono.board.DateWords
import mono.board.Due
import mono.board.FoundDate
import mono.board.TaskDetails
import mono.model.Column
import mono.model.MonoState
import mono.model.TaskColor
import mono.model.TimerMode
import mono.routine.Routine
import mono.routine.RoutineRun
import mono.routine.Routines
import mono.timer.FocusTimer
import mono.Action
import mono.ActionResult
import java.text.Collator

/** What the UI needs from the focus lock; the activity implements it with [FocusLock], a fake in tests. */
interface LockPort {
    val lockedUntil: StateFlow<Long>
    fun lockDevice(end: Long): Boolean
    fun blockSites(end: Long, sites: String)
    fun isOwner(): Boolean
    fun releaseOwner(): Boolean
}

/** Reads the steps of a routine aloud. */
interface Voice {
    fun say(text: String)
    /** The step with its minutes, or that all of them are done. */
    fun say(run: RoutineRun)
    fun stop()
}

/** Which tasks the lists show; what is overdue counts as today. */
enum class Filter { ALL, TODAY, WEEK }
enum class Order { DUE, NAME }

/**
 * The app's behaviour around the core, as in the iPhone app (AppModel.swift): where new tasks go, the simple list, sorting,
 * the running routine, the lock when focus starts. The screens call this; plain data changes go straight to [controller].
 *
 * Unlike the core, this class may differ per platform: an iPhone app would have its own version of it.
 */
class MonoModel(
    val controller: MonoController,
    val settings: DeviceSettings,
    val lock: LockPort,
    val clock: Clock,
    /** Called before the first thing that needs notifications (timer, reminder, routine), to ask for the permission once. */
    var askNotify: () -> Unit = {},
    var voice: Voice? = null,
) {
    val state: StateFlow<MonoState> get() = controller.state
    val prefs: StateFlow<Prefs> get() = settings.prefs
    val looks = Looks(this)

    fun dispatch(a: Action): ActionResult = controller.dispatch(a)

    /** Whether starting now needs the lock confirmation first (whole device armed, focus phase). */
    fun startNeedsConfirm(): Boolean = prefs.value.lockArm && state.value.timer.mode == TimerMode.FOCUS

    /** Starts or resumes the timer; with [lockDevice] the phone is locked until the end of this focus. */
    fun start(lockDevice: Boolean = false) {
        askNotify()
        controller.dispatch(Action.StartTimer)
        afterStart(lockDevice)
    }

    private fun afterStart(lockDevice: Boolean) {
        val t = state.value.timer
        if (!t.running || t.mode != TimerMode.FOCUS) return
        if (lockDevice) {
            if (lock.lockDevice(t.endsAt)) settings.update { it.copy(lockArm = false) }   // one round only
        } else if (prefs.value.siteBlock) {
            lock.blockSites(t.endsAt, prefs.value.blockList())
        }
    }

    fun hold() = controller.dispatch(Action.HoldTimer)
    fun reset() = controller.dispatch(Action.ResetTimer)

    /** Skips into the next phase, which keeps running (the site block follows a new focus). */
    fun skip() {
        controller.dispatch(Action.SkipPhase)
        afterStart(lockDevice = false)
    }

    // ---- Tasks ----

    /** New tasks go to Next; [Column.NOW] makes it the large task. A note with nothing but the beginning of a list is none. */
    fun add(text: String, column: Column = Column.NEXT, note: String = "", icon: String? = null, due: Due? = null, color: TaskColor? = null): ActionResult {
        val r = controller.dispatch(Action.Add(text, column))
        if (r != ActionResult.Ok) return r
        val key = Board.cleanText(text)
        if (column == Column.NOW) {
            controller.dispatch(Action.Move(key, Column.NOW, 0))
            endPause()
        }
        if (!NoteFormat.isEmpty(note)) setNote(key, note.trim())
        if (icon != null) controller.dispatch(Action.SetIcon(key, icon))
        if (due != null) setDue(key, due)
        if (color != null) controller.dispatch(Action.SetColor(key, color))
        return r
    }

    /** To the end of the simple list, or to its top. The list starts with Now, so there a task goes in front; a fourth one moves on to Next. */
    fun addSimple(text: String, note: String = "", icon: String? = null, due: Due? = null, color: TaskColor? = null): ActionResult {
        val r = add(text, Column.NEXT, note, icon, due, color)
        if (r == ActionResult.Ok && prefs.value.simpleOnTop) {
            controller.dispatch(Action.Move(Board.cleanText(text), if (state.value.now.isEmpty()) Column.NEXT else Column.NOW, 0))
        }
        return r
    }

    fun setNote(text: String, note: String) = controller.dispatch(Action.SetNote(text, if (NoteFormat.isEmpty(note)) "" else note))

    fun setDue(text: String, due: Due?) {
        if (due?.time != null) askNotify()
        controller.dispatch(Action.SetDue(text, due))
    }

    fun due(text: String): Due? = TaskDetails.due(state.value, text)
    fun icon(text: String): String? = TaskDetails.icon(state.value, text)

    /** A date in the text of a new task, like “Dentist tomorrow 3pm”. */
    fun findDate(text: String, english: Boolean): FoundDate? = clock.now().let { DateWords.find(text, Day.of(it), Day.minute(it), english) }

    /** Completes a task in a list. The simple list has no pause afterwards. */
    fun complete(text: String) {
        controller.dispatch(Action.Complete(text))
        if (prefs.value.simple) endPause()
    }

    /** Brings a task back from the Done list; like a new one it goes to Next. */
    fun restore(text: String): Boolean {
        if (controller.dispatch(Action.Restore(text)) != ActionResult.Ok) return false
        if (text in state.value.now) controller.dispatch(Action.Move(text, Column.NEXT))
        return true
    }

    /** The first task from Next, otherwise from Someday, becomes the large one. */
    fun pullNext() {
        val s = state.value
        val t = s.backlog.firstOrNull() ?: s.later.firstOrNull() ?: return
        controller.dispatch(Action.Move(t, Column.NOW, 0))
    }

    // ---- Lists ----

    /** Now, Next and (unless it has its own section) Someday, drawn as one list. Nothing is moved by switching to it. */
    fun simpleColumns(): List<Column> = if (prefs.value.simpleLater) listOf(Column.NOW, Column.NEXT) else Column.entries

    fun arrange(columns: List<Column>, order: List<String>) = controller.dispatch(Action.Arrange(columns, order))

    /** One place up (-1) or down (1) within what the list shows as one. */
    fun shift(text: String, by: Int, columns: List<Column>) {
        val order = columns.flatMap { state.value.column(it) }.toMutableList()
        val at = order.indexOf(text)
        if (at < 0 || at + by !in order.indices) return
        order.add(at + by, order.removeAt(at))
        arrange(columns, order)
    }

    /** Only until Mono is closed, so that nothing seems lost. */
    val filter = MutableStateFlow(Filter.ALL)

    fun isShown(text: String, f: Filter, endOfWeek: String): Boolean = when (f) {
        Filter.ALL -> true
        Filter.TODAY -> due(text).let { it != null && it.day <= Day.of(clock.now()) }
        Filter.WEEK -> due(text).let { it != null && it.day <= endOfWeek }
    }

    /**
     * Sorts once, each section for itself or all of them as one list; tasks without a date keep their order behind the others.
     * Returns how to take it back, or null if nothing changed.
     */
    fun sort(columns: List<Column>, by: Order, asOne: Boolean): (() -> Unit)? {
        fun sorted(tasks: List<String>) = when (by) {
            Order.DUE -> tasks.sortedBy { t -> due(t)?.let { it.day + (it.time ?: "99") } ?: "~" }
            Order.NAME -> Collator.getInstance().let { c -> tasks.sortedWith { a, b -> c.compare(a, b) } }
        }
        val old = columns.flatMap { state.value.column(it) }
        val new = if (asOne) sorted(old) else columns.flatMap { sorted(state.value.column(it)) }
        if (new == old) return null
        arrange(columns, new)
        return { arrange(columns, old) }
    }

    // ---- Routines ----

    val run: StateFlow<RoutineRun?> get() = settings.run

    fun routine(id: String): Routine? = Routines.find(state.value, id)

    fun save(r: Routine) {
        if (r.time != null && r.days.isNotEmpty()) askNotify()
        controller.dispatch(Action.SaveRoutine(r))
    }

    /** A copy without its schedule, so that it doesn't remind twice. */
    fun duplicate(r: Routine, name: String) =
        controller.dispatch(Action.SaveRoutine(r.copy(id = Routine.newId(clock.now()), name = name, days = emptyList(), time = null, last = 0)))

    /** Returns how to take it back. */
    fun deleteRoutine(r: Routine): () -> Unit {
        val saved = routine(r.id) ?: r
        if (run.value?.routineId == r.id) closeRun()
        controller.dispatch(Action.DeleteRoutine(r.id))
        return { controller.dispatch(Action.RestoreRoutine(saved)) }
    }

    fun startRun(r: Routine, short: Boolean = false): Boolean {
        val new = RoutineRun.start(r, short, clock.now()) ?: return false
        askNotify()
        settings.setRun(new)
        sayStep()
        return true
    }

    /** The end of a routine, also before its last step. */
    fun closeRun() {
        settings.setRun(null)
        voice?.stop()
    }

    /** Reads the current step aloud if that is switched on. */
    fun sayStep() {
        val r = run.value
        if (prefs.value.readSteps && r != null) voice?.say(r) else voice?.stop()
    }

    /** Step done or skipped. After the last one the routine notes when it was completed and how long the steps took. */
    fun advanceRun(done: Boolean) {
        val r = run.value ?: return
        if (r.isFinished) return
        val new = r.advance(done, clock.now())
        settings.setRun(new)
        if (new.isFinished) controller.dispatch(Action.LogRun(new))
        sayStep()
    }

    /** The previous step again; after the end, the last one. */
    fun backInRun() {
        val r = run.value ?: return
        if (r.isFinished) controller.dispatch(Action.UnlogRun(r))
        settings.setRun(r.back(clock.now()))
        sayStep()
    }

    fun catchUpRun() {
        val r = run.value ?: return
        if (!r.isFinished) return
        controller.dispatch(Action.UnlogRun(r))
        settings.setRun(r.catchUp(clock.now()))
        sayStep()
    }

    fun changeRun(f: RoutineRun.(Long) -> RoutineRun) { run.value?.let { settings.setRun(it.f(clock.now())) } }

    fun toggleRun() = changeRun { if (isPaused) resume(it) else pause(it) }

    // ---- Done ----

    /** Completes the focus task; the UI then shows the short pause and calls [endPause]. */
    fun completeFocus(): String? {
        val f = state.value.focus ?: return null
        if (state.value.doneText != null) return null
        controller.dispatch(Action.Complete(f))
        return f
    }

    fun endPause() {
        if (state.value.doneText != null) controller.dispatch(Action.ClearDone)
    }

    fun remaining(now: Long = clock.now()): Long = FocusTimer.remaining(state.value, now)
}
