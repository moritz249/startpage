package mono

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.async
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import mono.board.Due
import mono.board.TaskDetails
import mono.model.Column
import mono.model.TaskColor
import mono.model.TimerMode
import mono.store.MemoryStateStore
import mono.sync.SyncCode
import mono.sync.SyncKeys
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class MonoControllerTest {
    private val start = 1_765_000_000_000L
    private fun TestScope.clock() = Clock { start + testScheduler.currentTime }
    private fun TestScope.controller(store: MemoryStateStore = MemoryStateStore(), server: FakeSyncServer = FakeSyncServer()) =
        MonoController(store, backgroundScope, clock(), server)

    @Test
    fun actionsChangeStateAndAreSaved() = runTest {
        val store = MemoryStateStore()
        val c = controller(store)
        assertEquals(ActionResult.Ok, c.dispatch(Action.Add("Write proposal")))
        assertEquals(ActionResult.Duplicate(Column.NOW), c.dispatch(Action.Add("Write proposal")))
        assertEquals(listOf("Write proposal"), store.data?.state?.now)
        val again = controller(store)
        assertEquals(c.state.value, again.state.value)
    }

    @Test
    fun undoBringsBackACompletedTask() = runTest {
        val c = controller()
        c.dispatch(Action.Add("A"))
        c.dispatch(Action.Add("B"))
        c.dispatch(Action.Complete("A"))
        assertEquals("A", c.state.value.doneText)
        assertTrue(c.undo())
        assertEquals(listOf("A"), c.state.value.now)
        assertEquals(listOf("B"), c.state.value.backlog)
        assertEquals(emptyList(), c.state.value.history)
    }

    @Test
    fun clearNextEmptiesNextAndUndoBringsItAllBack() = runTest {
        val c = controller()
        c.dispatch(Action.Add("A"))
        c.dispatch(Action.Add("B"))
        c.dispatch(Action.Add("C"))
        c.dispatch(Action.SetColor("B", TaskColor.RED))
        c.dispatch(Action.ClearNext)
        assertEquals(listOf("A"), c.state.value.now)
        assertEquals(emptyList(), c.state.value.backlog)
        assertEquals(emptyMap(), c.state.value.colors)
        assertTrue(c.undo())
        assertEquals(listOf("B", "C"), c.state.value.backlog)
        assertEquals(TaskColor.RED, c.state.value.colors["B"])
    }

    @Test
    fun clearingTheDoneListIsNotedForOtherDevicesAndCanBeUndone() = runTest {
        val c = controller()
        c.dispatch(Action.Add("A"))
        c.dispatch(Action.Complete("A"))
        c.dispatch(Action.ClearHistory)
        assertEquals(emptyList(), c.state.value.history)
        assertEquals(start.toString(), c.state.value.extras["historyDel"].toString())
        assertTrue(c.undo())
        assertEquals(listOf("A"), c.state.value.history.map { it.t })
        assertNull(c.state.value.extras["historyDel"])
    }

    @Test
    fun switchingSomedayOffMovesItsTasksToNext() = runTest {
        val c = controller()
        listOf("A", "B", "C").forEach { c.dispatch(Action.Add(it)) }
        c.dispatch(Action.Move("B", Column.SOMEDAY))
        c.dispatch(Action.EmptySomeday)
        assertEquals(listOf("C", "B"), c.state.value.backlog)
        assertEquals(emptyList(), c.state.value.later)
        assertTrue(c.undo())
        assertEquals(listOf("B"), c.state.value.later)
    }

    @Test
    fun takingALinkReplacesTheOpenTasksAndCanBeUndone() = runTest {
        val c = controller()
        c.dispatch(Action.Add("Old"))
        c.dispatch(Action.SetColor("Old", TaskColor.RED))
        val taken = mono.board.TakenTasks(listOf("New"), listOf("Next"), emptyList(), null, mapOf("New" to TaskColor.BLUE), mapOf("Next" to "a note"))
        c.dispatch(Action.Take(taken))
        assertEquals(listOf("New"), c.state.value.now)
        assertEquals(listOf("Next"), c.state.value.backlog)
        assertEquals(mapOf("New" to TaskColor.BLUE), c.state.value.colors)
        assertEquals("a note", c.state.value.notes["Next"])
        assertTrue(c.undo())
        assertEquals(listOf("Old"), c.state.value.now)
        assertEquals(TaskColor.RED, c.state.value.colors["Old"])
    }

    @Test
    fun resetAllEmptiesEverythingTurnsSyncOffAndCanBeRestored() = runTest {
        val store = MemoryStateStore()
        val c = controller(store)
        c.dispatch(Action.Add("A"))
        c.startSync(SyncCode.generate())
        val before = c.resetAll()
        assertEquals(emptyList(), c.state.value.open)
        assertNull(c.syncCode)
        assertEquals(SyncStatus.Off, c.syncStatus.value)
        assertNull(store.data?.sync)
        c.restoreAll(before)
        assertEquals(listOf("A"), c.state.value.now)
        assertNotNull(c.syncCode)
    }

    @Test
    fun thePhaseEndsOnTimeAndAnnouncesIt() = runTest {
        val c = controller()
        c.dispatch(Action.Add("A"))
        c.dispatch(Action.StartTimer)
        val ended = backgroundScope.async { c.events.first() }
        runCurrent()
        advanceTimeBy(25 * 60_000L + 100)
        runCurrent()
        assertEquals(MonoEvent.PhaseEnded(TimerMode.FOCUS, "A"), ended.await())
        assertEquals(TimerMode.BREAK, c.state.value.timer.mode)
        assertEquals(25 * 60_000L, c.state.value.spent["A"])
    }

    @Test
    fun syncRunsShortlyAfterAChange() = runTest {
        val server = FakeSyncServer()
        val c = controller(server = server)
        val code = c.newSyncCode()
        runCurrent()
        assertIs<SyncStatus.Synced>(c.syncStatus.value)
        val id = SyncKeys.derive(code).id
        assertEquals(1, server.blobs[id]?.rev)

        c.dispatch(Action.Add("A"))
        c.dispatch(Action.Add("B", Column.SOMEDAY))
        advanceTimeBy(1_000)
        assertEquals(1, server.blobs[id]?.rev)
        advanceTimeBy(600)
        runCurrent()
        assertEquals(2, server.blobs[id]?.rev)   // both changes in one upload

        // a second device with the same code gets the tasks
        val other = controller(server = server)
        assertTrue(other.startSync(SyncCode.link(code)))
        runCurrent()
        assertEquals(c.state.value.now, other.state.value.now)
        assertEquals(listOf("B"), other.state.value.later)
    }

    @Test
    fun offlineIsReportedAndSyncCanBeTurnedOff() = runTest {
        val server = FakeSyncServer().apply { offline = true }
        val c = controller(server = server)
        assertTrue(c.startSync("0123 4567 89ab cdef ghjk mnpq rs"))
        runCurrent()
        assertIs<SyncStatus.Failed>(c.syncStatus.value)
        c.stopSync()
        assertEquals(SyncStatus.Off, c.syncStatus.value)
        assertNull(c.syncCode)
        assertEquals(false, c.startSync("too short"))
    }

    @Test
    fun newCodeDeletesTheOldBlob() = runTest {
        val server = FakeSyncServer()
        val c = controller(server = server)
        c.dispatch(Action.Add("A"))
        val first = c.newSyncCode()
        runCurrent()
        assertNotNull(server.blobs[SyncKeys.derive(first).id])
        val second = c.newSyncCode()
        runCurrent()
        assertNull(server.blobs[SyncKeys.derive(first).id])
        assertNotNull(server.blobs[SyncKeys.derive(second).id])
    }

    @Test
    fun deletingTheSyncDataEndsSyncOnAllDevicesAndKeepsTheTasks() = runTest {
        val server = FakeSyncServer()
        val a = controller(server = server)
        val b = controller(server = server)
        a.dispatch(Action.Add("A"))
        val code = a.newSyncCode()
        runCurrent()
        assertTrue(b.startSync(code))
        runCurrent()

        server.offline = true
        assertEquals(false, a.deleteSyncData())   // not confirmed: sync stays on
        assertEquals(code, a.syncCode)
        server.offline = false
        assertTrue(a.deleteSyncData())
        assertNull(a.syncCode)
        assertEquals(SyncStatus.Off, a.syncStatus.value)
        assertEquals(listOf("A"), a.state.value.now)

        val event = backgroundScope.async { b.events.first() }
        b.dispatch(Action.Add("B"))
        assertEquals(false, b.syncNow())
        assertEquals(code, b.syncCode)
        advanceTimeBy(181_000)
        assertEquals(false, b.syncNow())
        runCurrent()
        assertEquals(MonoEvent.SyncDeleted, event.await())
        assertNull(b.syncCode)
        assertEquals(listOf("A"), b.state.value.now)
        assertEquals(listOf("B"), b.state.value.backlog)
        assertTrue(server.blobs.isEmpty())
    }

    @Test
    fun undoBringsBackIconAndDueDate() = runTest {
        val c = controller()
        c.dispatch(Action.Add("A"))
        c.dispatch(Action.SetIcon("A", "car"))
        c.dispatch(Action.SetDue("A", Due("2026-12-24")))
        val before = c.state.value
        c.dispatch(Action.Remove("A"))
        assertNull(TaskDetails.icon(c.state.value, "A"))
        assertTrue(c.undo())
        assertEquals(before, c.state.value)
    }
}
