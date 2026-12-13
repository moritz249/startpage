package app.mono.android

import kotlinx.coroutines.flow.StateFlow
import mono.Clock
import mono.MonoController
import mono.model.Column
import mono.model.MonoState
import mono.model.TimerMode
import mono.timer.FocusTimer
import mono.Action
import mono.ActionResult

/** What the UI needs from the focus lock; the activity implements it with [FocusLock], a fake in tests. */
interface LockPort {
    val lockedUntil: StateFlow<Long>
    fun lockDevice(end: Long): Boolean
    fun blockSites(end: Long, sites: String)
    fun isOwner(): Boolean
    fun releaseOwner(): Boolean
}

/**
 * The app's behaviour around the core, as in the web app: auto-start of the timer when a task becomes the focus,
 * the lock when focus starts, the pull of the next task. The screens call this; plain data changes go straight to
 * [controller].
 *
 * Unlike the core, this class may differ per platform: an iPhone app would have its own version of it.
 */
class MonoModel(
    val controller: MonoController,
    val settings: DeviceSettings,
    val lock: LockPort,
    val clock: Clock,
    /** Called before a timer start, e.g. to ask for the notification permission once. */
    var beforeStart: () -> Unit = {},
) {
    val state: StateFlow<MonoState> get() = controller.state
    val prefs: StateFlow<Prefs> get() = settings.prefs

    fun dispatch(a: Action): ActionResult = controller.dispatch(a)

    /** Whether starting now needs the lock confirmation first (whole device armed, focus phase). */
    fun startNeedsConfirm(): Boolean = prefs.value.lockArm && state.value.timer.mode == TimerMode.FOCUS

    /** Starts or resumes the timer; with [lockDevice] the phone is locked until the end of this focus. */
    fun start(lockDevice: Boolean = false) {
        beforeStart()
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

    /** Auto-start as in the web app: only with the timer on and no device lock waiting for its confirmation. */
    private fun autoStart() {
        val s = state.value
        if (prefs.value.timerOn && !prefs.value.lockArm && !s.timer.running && s.focus != null && s.doneText == null) start()
    }

    /** Adds a task. Without a column it becomes the focus if Now is empty (then the timer starts), else goes to Next. */
    fun add(text: String, column: Column? = null): ActionResult {
        val becomesFocus = column == Column.NOW || (column == null && state.value.now.isEmpty())
        val r = controller.dispatch(Action.Add(text, column))
        if (r == ActionResult.Ok && becomesFocus) {
            if (state.value.doneText != null) controller.dispatch(Action.ClearDone)
            autoStart()
        }
        return r
    }

    /** “Next task”: ends the done display, or pulls the first task from Next (or Someday) into focus. */
    fun nextTask() {
        val s = state.value
        if (s.doneText != null) {
            controller.dispatch(Action.ClearDone)
            return
        }
        if (s.now.isNotEmpty()) return
        val t = s.backlog.firstOrNull() ?: s.later.firstOrNull() ?: return
        controller.dispatch(Action.Move(t, Column.NOW, 0))
        autoStart()
    }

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
