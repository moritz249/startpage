package app.mono.android

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import mono.ActionResult
import mono.model.Column
import mono.model.TimerMode
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

@RunWith(AndroidJUnit4::class)
@Config(sdk = [35])
class MonoModelTest {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private val settings = DeviceSettings(ApplicationProvider.getApplicationContext()).also { s -> s.update { Prefs() } }
    private val clock = TestClock()
    private val lock = FakeLock()
    private val model = testModel(scope, settings, clock, lock)

    @After fun done() = scope.cancel()

    @Test
    fun theFirstTaskBecomesTheFocusAndStartsTheTimer() {
        assertEquals(ActionResult.Ok, model.add("Write proposal"))
        assertEquals("Write proposal", model.state.value.focus)
        assertTrue(model.state.value.timer.running)
        model.add("Taxes")
        assertEquals(listOf("Taxes"), model.state.value.backlog)
        assertEquals(ActionResult.Duplicate(Column.BACKLOG), model.add("Taxes"))
    }

    @Test
    fun withTheTimerOffNothingStarts() {
        settings.update { it.copy(timerOn = false) }
        model.add("A")
        assertFalse(model.state.value.timer.running)
    }

    @Test
    fun completingShowsThePauseThenTheNextOneMovesUp() {
        model.add("A"); model.add("B", Column.NOW); model.add("C")
        assertEquals(listOf("B", "A"), model.state.value.now)
        assertEquals("B", model.completeFocus())
        assertEquals("B", model.state.value.doneText)
        model.endPause()
        assertNull(model.state.value.doneText)
        assertEquals("A", model.state.value.focus)
    }

    @Test
    fun nextTaskPullsFromNext() {
        settings.update { it.copy(timerOn = false) }
        model.add("X", Column.LATER)
        model.add("Y", Column.BACKLOG)
        model.nextTask()
        assertEquals(listOf("Y"), model.state.value.now)
        model.completeFocus(); model.endPause()
        model.nextTask()
        assertEquals(listOf("X"), model.state.value.now)
    }

    @Test
    fun siteBlockFollowsEveryFocusStart() {
        settings.update { it.withLockMode(LockMode.SITES).copy(blockOff = setOf("yt")) }
        model.add("A")
        val (end, sites) = lock.blocked.single()
        assertEquals(model.state.value.timer.endsAt, end)
        assertFalse("yt" in sites.split(","))
        model.skip()   // into the break: nothing more to block
        assertEquals(1, lock.blocked.size)
    }

    @Test
    fun deviceLockNeedsConfirmationAndAppliesOneRound() {
        settings.update { it.withLockMode(LockMode.DEVICE) }
        model.add("A")
        assertFalse(model.state.value.timer.running)   // no auto-start while the lock waits for its confirmation
        assertTrue(model.startNeedsConfirm())
        model.start(lockDevice = true)
        assertEquals(model.state.value.timer.endsAt, lock.lockedUntil.value)
        assertEquals(LockMode.OFF, settings.prefs.value.lockMode)   // back to what it was before
        assertEquals(TimerMode.FOCUS, model.state.value.timer.mode)
    }
}
