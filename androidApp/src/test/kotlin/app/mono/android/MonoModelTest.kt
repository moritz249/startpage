package app.mono.android

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import mono.ActionResult
import mono.board.Due
import mono.model.Column
import mono.model.TaskColor
import mono.model.TimerMode
import mono.routine.Routine
import mono.routine.RoutineStep
import mono.routine.Routines
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import mono.Action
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
    fun newTasksGoToNextUnlessTheyAreMeantAsFocus() {
        assertEquals(ActionResult.Ok, model.add("Write proposal"))
        assertEquals(listOf("Write proposal"), model.state.value.backlog)
        assertEquals(ActionResult.Duplicate(Column.NEXT), model.add("Write proposal"))
        model.add("Taxes", Column.NOW, note = "- ", icon = "house", due = Due("2025-12-11", "15:00"), color = TaskColor.RED)
        assertEquals("Taxes", model.state.value.focus)
        assertFalse(model.state.value.timer.running)
        assertEquals("house", model.icon("Taxes"))
        assertEquals(Due("2025-12-11", "15:00"), model.due("Taxes"))
        assertNull(model.state.value.notes["Taxes"], "only the beginning of a list")
    }

    @Test
    fun theSimpleListShowsNowAndNextAsOne() {
        settings.update { it.copy(simple = true, simpleLater = true, simpleOnTop = true) }
        listOf("A", "B", "C", "D").forEach { model.addSimple(it) }
        fun list() = model.simpleColumns().flatMap { model.state.value.column(it) }
        assertEquals(listOf("D", "C", "B", "A"), list())
        model.shift("A", -1, model.simpleColumns())
        assertEquals(listOf("D", "C", "A", "B"), list())
        model.complete("D")
        assertNull(model.state.value.doneText, "no pause in the simple list")
        assertTrue(model.restore("D"))
        assertTrue("D" in model.state.value.backlog)
    }

    @Test
    fun sortingAndFilteringByDate() {
        val today = Day.of(clock.now())
        model.add("Zebra", due = Due(Day.plus(clock.now(), 3)))
        model.add("apple")
        model.add("Bear", due = Due(today, "09:00"))
        val undo = model.sort(listOf(Column.NEXT, Column.SOMEDAY), Order.DUE, asOne = false)
        assertEquals(listOf("Bear", "Zebra", "apple"), model.state.value.backlog)
        undo!!()
        assertEquals(listOf("Zebra", "apple", "Bear"), model.state.value.backlog)
        model.sort(listOf(Column.NEXT), Order.NAME, asOne = false)
        assertEquals(listOf("apple", "Bear", "Zebra"), model.state.value.backlog)
        assertNull(model.sort(listOf(Column.NEXT), Order.NAME, asOne = false), "nothing to change")
        assertEquals(listOf("Bear"), model.state.value.backlog.filter { model.isShown(it, Filter.TODAY, today) })
    }

    @Test
    fun aRoutineRunsStepByStepAndCanBeCaughtUp() {
        val r = Routine("r1", "Morning", steps = listOf(RoutineStep("Water", 1), RoutineStep("Shower", 5), RoutineStep("Read", 10, isOptional = true)))
        model.save(r)
        assertTrue(model.startRun(r))
        clock.t += 30_000
        assertEquals("0:30", model.run.value!!.clock(clock.t))
        clock.t += 42_000
        assertEquals("+0:12", model.run.value!!.clock(clock.t))
        model.advanceRun(done = true)
        model.advanceRun(done = false)
        assertEquals("Read", model.run.value!!.step.text)
        assertEquals(model.run.value, DeviceSettings(ApplicationProvider.getApplicationContext()).run.value, "goes on after Android closed the app")
        model.advanceRun(done = true)
        assertTrue(model.run.value!!.isFinished)
        assertEquals(clock.t, model.routine("r1")!!.last)
        model.catchUpRun()
        assertEquals("Shower", model.run.value!!.step.text)
        val undo = model.deleteRoutine(r)
        assertNull(model.run.value)
        assertNull(model.routine("r1"))
        undo()
        assertEquals(listOf("Morning"), Routines.list(model.state.value).map { it.name })
    }

    @Test
    fun completingShowsThePauseThenTheNextOneMovesUp() {
        model.add("A", Column.NOW); model.add("B", Column.NOW); model.add("C")
        assertEquals(listOf("B", "A"), model.state.value.now)
        assertEquals("B", model.completeFocus())
        assertEquals("B", model.state.value.doneText)
        model.endPause()
        assertNull(model.state.value.doneText)
        assertEquals("A", model.state.value.focus)
    }

    @Test
    fun continuingPullsFromNextThenFromSomeday() {
        settings.update { it.copy(timerOn = false) }
        model.add("X", Column.SOMEDAY)
        model.add("Y", Column.NEXT)
        model.pullNext()
        assertEquals(listOf("Y"), model.state.value.now)
        model.completeFocus(); model.endPause()
        model.pullNext()
        assertEquals(listOf("X"), model.state.value.now)
    }

    @Test
    fun siteBlockFollowsEveryFocusStart() {
        settings.update { it.withLockMode(LockMode.SITES).copy(blockOff = setOf("yt")) }
        model.add("A", Column.NOW)
        model.start()
        val (end, sites) = lock.blocked.single()
        assertEquals(model.state.value.timer.endsAt, end)
        assertFalse("yt" in sites.split(","))
        model.skip()   // into the break: nothing more to block
        assertEquals(1, lock.blocked.size)
    }

    @Test
    fun deviceLockNeedsConfirmationAndAppliesOneRound() {
        settings.update { it.withLockMode(LockMode.DEVICE) }
        model.add("A", Column.NOW)
        assertTrue(model.startNeedsConfirm())
        model.start(lockDevice = true)
        assertEquals(model.state.value.timer.endsAt, lock.lockedUntil.value)
        assertEquals(LockMode.OFF, settings.prefs.value.lockMode)   // back to what it was before
        assertEquals(TimerMode.FOCUS, model.state.value.timer.mode)
    }

    @Test
    fun theLookGoesToTheOtherDevicesAndBack() {
        model.looks.setWallpaper("sterne")
        model.looks.setMode(ThemeChoice.DARK)
        model.looks.share()
        val first = mono.look.SharedLooks.read(model.state.value)!!
        assertEquals(listOf("papier", "sterne", "dark"), listOf(first.theme, first.wallpaper, first.mode))
        // Another device chooses Bauhaus in the style Stijl
        model.dispatch(Action.SetLook(mono.look.SharedLook(0, "bauhaus", "stijl", "light", null, "Serif", mapOf("stijl" to "#2457e6"))))
        model.looks.take()
        val p = model.prefs.value
        assertEquals("bauhaus", p.tile)
        assertEquals("stijl", p.variants["bauhaus"])
        assertEquals(LookChoice(ThemeChoice.LIGHT, null, "Serif"), p.looks["bauhaus"])
        assertEquals("#2457e6", p.accents["stijl"])
        // Switched off, this phone goes its own way
        model.settings.update { it.copy(sameLook = false, tile = "nord") }
        model.looks.share()
        assertEquals("bauhaus", mono.look.SharedLooks.read(model.state.value)?.theme)
        model.looks.take()
        assertEquals("nord", model.prefs.value.tile)
    }
}
