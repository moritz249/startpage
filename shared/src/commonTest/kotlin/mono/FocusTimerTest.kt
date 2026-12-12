package mono

import mono.model.MonoState
import mono.model.TimerMode
import mono.timer.FocusTimer
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FocusTimerTest {
    private val min = 60_000L
    private val base = MonoState(now = listOf("A", "B"))
    private val t0 = 1_765_000_000_000L

    @Test
    fun startHoldResumeKeepsTheRemainingTime() {
        var s = FocusTimer.start(base, t0)
        assertEquals(t0 + 25 * min, s.timer.endsAt)
        assertEquals("A", s.timer.task)
        assertEquals(20 * min, FocusTimer.remaining(s, t0 + 5 * min))
        s = FocusTimer.hold(s, t0 + 5 * min)
        assertFalse(s.timer.running)
        assertEquals(20 * min, s.timer.left)
        assertEquals(5 * min, s.spent["A"])
        assertEquals(20 * min, FocusTimer.remaining(s, t0 + 99 * min))   // paused: the clock doesn't matter
        s = FocusTimer.start(s, t0 + 10 * min)
        assertEquals(t0 + 30 * min, s.timer.endsAt)
        assertEquals(7 * min, FocusTimer.spentNow(s, "A", t0 + 12 * min))
    }

    @Test
    fun phaseEndsByItselfAndCreditsOnlyUntilTheEnd() {
        val s = FocusTimer.start(base, t0)
        assertNull(FocusTimer.settle(s, t0 + 24 * min).ended)
        val settled = FocusTimer.settle(s, t0 + 40 * min)   // app was closed past the end
        assertEquals(TimerMode.FOCUS, settled.ended)
        assertEquals(TimerMode.BREAK, settled.state.timer.mode)
        assertFalse(settled.state.timer.running)
        assertEquals(25 * min, settled.state.spent["A"])
        assertEquals(5 * min, FocusTimer.remaining(settled.state, t0 + 41 * min))
    }

    @Test
    fun skipStartsTheNextPhase() {
        val s = FocusTimer.skip(FocusTimer.start(base, t0), t0 + 3 * min)
        assertEquals(TimerMode.BREAK, s.timer.mode)
        assertTrue(s.timer.running)
        assertEquals(t0 + 8 * min, s.timer.endsAt)
        assertEquals(3 * min, s.spent["A"])
    }

    @Test
    fun resetGoesBackToAFreshFocus() {
        val s = FocusTimer.reset(FocusTimer.skip(FocusTimer.start(base, t0), t0 + 1 * min), t0 + 2 * min)
        assertEquals(TimerMode.FOCUS, s.timer.mode)
        assertFalse(s.timer.running)
        assertNull(s.timer.task)
        assertEquals(t0 + 2 * min, s.timer.at)
        assertTrue(FocusTimer.isFresh(s))
    }

    @Test
    fun changingTheFocusTaskResetsTheTimer() {
        val s = FocusTimer.start(base, t0).copy(now = listOf("B", "A"))
        val settled = FocusTimer.settle(s, t0 + 2 * min)
        assertFalse(settled.state.timer.running)
        assertEquals(2 * min, settled.state.spent["A"])
    }

    @Test
    fun shorterLengthCountsElapsedTimeAndMayEndThePhase() {
        val s = FocusTimer.start(base, t0)
        val shorter = FocusTimer.setDuration(s, TimerMode.FOCUS, 15, t0 + 5 * min)
        assertEquals(t0 + 15 * min, shorter.timer.endsAt)
        assertEquals(15, shorter.focusMin)
        assertEquals(t0 + 5 * min, shorter.timer.at)
        val over = FocusTimer.setDuration(s, TimerMode.FOCUS, 3, t0 + 5 * min)
        assertEquals(TimerMode.BREAK, over.timer.mode)
        assertEquals(5 * min, over.spent["A"])   // the 5 minutes really ran
        val clamped = FocusTimer.setDuration(base, TimerMode.BREAK, 500, t0)
        assertEquals(60, clamped.breakMin)
        assertEquals(base.timer.copy(at = t0), clamped.timer)
    }
}
