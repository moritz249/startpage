package mono.timer

import mono.model.MonoState
import mono.model.TimerMode
import mono.model.TimerState

/** Result of [FocusTimer.settle]: the new state and, if a phase just ran out, which one. */
data class Settled(val state: MonoState, val ended: TimerMode?)

/**
 * Focus timer: alternating focus and break. Pure functions; the current time is always passed in, so the timer stays
 * correct after the app is killed (everything is derived from timestamps). Mirrors the timer section of deploy/index.html.
 * Times are `Long` milliseconds since 1970, like `System.currentTimeMillis()`.
 */
object FocusTimer {
    const val FOCUS_MAX_MIN = 240
    const val BREAK_MAX_MIN = 60
    private const val MINUTE = 60_000L

    /** Length of the current phase in ms. */
    fun phaseMs(s: MonoState): Long = (if (s.timer.mode == TimerMode.FOCUS) s.focusMin else s.breakMin) * MINUTE

    /** Remaining time of the current phase in ms. */
    fun remaining(s: MonoState, now: Long): Long {
        val t = s.timer
        return if (t.running) maxOf(0L, t.endsAt - now) else t.left ?: phaseMs(s)
    }

    /** Not started in this phase (shows the full length, nothing to reset). */
    fun isFresh(s: MonoState): Boolean = !s.timer.running && (s.timer.left == null || s.timer.left >= phaseMs(s))

    /** Adds the focus time elapsed since the last credit to the task (on pause, phase end, skip, reset, done). */
    fun creditFocus(s: MonoState, now: Long): MonoState {
        val t = s.timer
        val task = t.task
        if (!t.running || t.mode != TimerMode.FOCUS || task == null || t.runFrom == 0L) return s
        val until = minOf(now, t.endsAt)
        val spent = if (until > t.runFrom) s.spent + (task to (s.spent[task] ?: 0L) + (until - t.runFrom)) else s.spent
        return s.copy(spent = spent, timer = t.copy(runFrom = until))
    }

    /** Focus time of [text] including the running focus phase. */
    fun spentNow(s: MonoState, text: String, now: Long): Long {
        val t = s.timer
        var ms = s.spent[text] ?: 0L
        if (t.running && t.mode == TimerMode.FOCUS && t.task == text && t.runFrom != 0L) {
            ms += maxOf(0L, minOf(now, t.endsAt) - t.runFrom)
        }
        return ms
    }

    /** Starts or resumes the current phase for the focus task. */
    fun start(s: MonoState, now: Long): MonoState = s.copy(
        timer = s.timer.copy(
            endsAt = now + remaining(s, now), running = true, left = null, task = s.focus, runFrom = now, at = now,
        ),
    )

    /** Pauses; the remaining time is kept in `left`. */
    fun hold(s: MonoState, now: Long): MonoState {
        val n = creditFocus(s, now)
        return n.copy(timer = n.timer.copy(left = remaining(n, now), running = false, at = now))
    }

    /** Skips straight into the next phase, which starts running. */
    fun skip(s: MonoState, now: Long): MonoState {
        val n = creditFocus(s, now)
        return start(n.copy(timer = n.timer.copy(mode = n.timer.mode.other, running = false, left = null)), now)
    }

    /** Back to a fresh focus phase. */
    fun reset(s: MonoState, now: Long): MonoState {
        val n = creditFocus(s, now)
        return n.copy(timer = TimerState(at = now))
    }

    /** The current phase ran out: switch to the other one, not running yet. */
    fun phaseEnd(s: MonoState, now: Long): MonoState {
        val n = creditFocus(s, now)
        return n.copy(timer = n.timer.copy(mode = n.timer.mode.other, running = false, left = null, at = now))
    }

    /**
     * Changes the focus or break length (clamped to 1..240 or 1..60 minutes). If that phase is under way, the time already
     * elapsed counts against the new length; if it is already exceeded, the phase ends now.
     */
    fun setDuration(s: MonoState, kind: TimerMode, minutes: Int, now: Long): MonoState {
        val max = if (kind == TimerMode.FOCUS) FOCUS_MAX_MIN else BREAK_MAX_MIN
        val next = minutes.coerceIn(1, max)
        val t = s.timer
        val affects = t.mode == kind
        val fresh = !t.running && t.left == null
        val elapsed = if (affects && !fresh) phaseMs(s) - remaining(s, now) else 0L
        var n = if (kind == TimerMode.FOCUS) s.copy(focusMin = next) else s.copy(breakMin = next)
        if (affects && !fresh) {
            val left = next * MINUTE - elapsed
            n = when {
                left <= 0 -> phaseEnd(if (t.running) n.copy(timer = n.timer.copy(endsAt = now)) else n, now)
                t.running -> n.copy(timer = n.timer.copy(endsAt = now + left))
                else -> n.copy(timer = n.timer.copy(left = left))
            }
        }
        return n.copy(timer = n.timer.copy(at = now))   // the new length applies on the other devices too
    }

    /**
     * Brings the timer in line with the board and the clock; call after every change and regularly while it runs.
     * If the focus task changed (completed, moved, deleted), the timer is reset; if the running phase is over, it ends.
     */
    fun settle(s: MonoState, now: Long): Settled {
        var n = s
        if (n.timer.task != null && n.timer.task != n.focus) n = reset(n, now)
        if (n.timer.running && remaining(n, now) == 0L) {
            val mode = n.timer.mode
            return Settled(phaseEnd(n, now), mode)
        }
        return Settled(n, null)
    }
}
