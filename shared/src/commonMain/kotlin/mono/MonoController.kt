package mono

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import mono.board.Board
import mono.board.BoardResult
import mono.board.Due
import mono.board.TakenTasks
import mono.board.TaskDetails
import mono.look.CustomTheme
import mono.look.CustomThemes
import mono.look.SharedLook
import mono.look.SharedLooks
import mono.model.Column
import mono.model.MonoState
import mono.model.TaskColor
import mono.model.TimerMode
import mono.routine.Routine
import mono.routine.RoutineRun
import mono.routine.Routines
import mono.store.Persisted
import mono.store.StateStore
import mono.sync.DeviceEntry
import mono.sync.DeviceSelf
import mono.sync.Devices
import mono.sync.HttpSyncApi
import mono.sync.LocalState
import mono.sync.Merger
import mono.sync.PayloadCodec
import mono.sync.SyncApi
import mono.sync.SyncCode
import mono.sync.SyncEngine
import mono.sync.SyncSession
import mono.timer.FocusTimer

/**
 * Everything the UI can ask for. Tasks are addressed by their text.
 *
 * Kotlin note: a `sealed interface` has a fixed set of subtypes, all in this file. A `when` over it (see
 * [MonoController.dispatch]) must handle every one, so adding an action makes the compiler point at the missing cases.
 * `data object` is a subtype without data (a single instance).
 */
sealed interface Action {
    /** [column] null: focus if Now is empty, otherwise Next. */
    data class Add(val text: String, val column: Column? = null) : Action
    data class Complete(val text: String) : Action
    data object ClearDone : Action
    data class Move(val text: String, val to: Column, val index: Int? = null) : Action
    data class Rename(val old: String, val new: String) : Action
    data class Remove(val text: String) : Action
    /** Empties Next (the web app's “Clear Next”), undoable as one step. */
    data object ClearNext : Action
    /** Someday is switched off: its tasks go to Next, undoable. */
    data object EmptySomeday : Action
    /** Empties the Done list on all devices, undoable. */
    data object ClearHistory : Action
    /** New order of the simple list, see [Board.arrange]. */
    data class Arrange(val columns: List<Column>, val order: List<String>) : Action
    data class SetColor(val text: String, val color: TaskColor?) : Action
    data class SetNote(val text: String, val note: String) : Action
    /** [icon] null: none. */
    data class SetIcon(val text: String, val icon: String?) : Action
    /** [due] null: no date. */
    data class SetDue(val text: String, val due: Due?) : Action
    data class Restore(val text: String) : Action
    data object StartTimer : Action
    data object HoldTimer : Action
    data object SkipPhase : Action
    data object ResetTimer : Action
    data class SetDuration(val kind: TimerMode, val minutes: Int) : Action
    /** Replaces the open tasks with those from a “continue on another device” link ([mono.board.TaskLink]), undoable. */
    data class Take(val tasks: TakenTasks) : Action
    /** Adds a routine or replaces the one with the same id. */
    data class SaveRoutine(val routine: Routine) : Action
    data class DeleteRoutine(val id: String) : Action
    /** Brings back a routine that was just deleted. */
    data class RestoreRoutine(val routine: Routine) : Action
    /** Notes a finished run in the routine's log. */
    data class LogRun(val run: RoutineRun) : Action
    /** Takes [LogRun] back (“Back” on the last screen). */
    data class UnlogRun(val run: RoutineRun) : Action
    /** Adds a custom theme or replaces the one with the same id. */
    data class SaveTheme(val theme: CustomTheme) : Action
    data class DeleteTheme(val id: String) : Action
    /** The look for all devices; its time is set here. */
    data class SetLook(val look: SharedLook) : Action
}

sealed interface ActionResult {
    data object Ok : ActionResult
    data class Duplicate(val column: Column) : ActionResult
    data object Invalid : ActionResult
}

sealed interface SyncStatus {
    data object Off : SyncStatus
    data class Connecting(val code: String) : SyncStatus
    /** [newer]: another device runs a newer app; this one only reads until it is updated. */
    data class Synced(val code: String, val at: Long, val newer: Boolean = false) : SyncStatus

    /** The last attempt failed (offline, server error); [lastAt] is the last success, 0 if none. */
    data class Failed(val code: String, val lastAt: Long, val reason: String?) : SyncStatus
}

sealed interface MonoEvent {
    /** A phase ran out on its own (not skipped): time for a sound or notification. */
    data class PhaseEnded(val mode: TimerMode, val focusTask: String?) : MonoEvent

    /** Another device removed this one from the device list: sync is off here now, the tasks stay. */
    data object SignedOut : MonoEvent

    /** The sync data was deleted from the server on another device (or expired): sync is off here now, the tasks stay. */
    data object SyncDeleted : MonoEvent
}

/**
 * This device for the list of connected devices: the app keeps the id and the name ([DeviceSelf]); after being removed
 * by another device, [renew] gives it a new id, as the web app does.
 */
interface ThisDevice {
    val self: DeviceSelf
    fun renew()
}

/**
 * The only place with side effects: holds the state, saves after every change, ends timer phases on time and syncs
 * 1.5 s after a change. Everything else in the core is pure functions.
 *
 * Every change, from the UI or from sync, goes through the private [change]: compute the new state, tidy it, check the
 * timer, save, schedule a sync. The UI observes [state] and redraws when it changes.
 *
 * Kotlin notes: constructor parameters marked `val` are fields at the same time. `_state` (mutable, private) and
 * `state` (read-only, public) are the usual pair for a value others observe. `suspend` functions may wait (network,
 * `delay`) without blocking a thread; `scope.launch { }` starts such work in the background.
 */
class MonoController(
    private val store: StateStore,
    private val scope: CoroutineScope,
    private val clock: Clock = Clock.System,
    syncApi: SyncApi = HttpSyncApi(),
    private val syncDelayMs: Long = 1500,
    /** Null: this client doesn't add itself to the device list (it still keeps and merges the list). */
    private val device: ThisDevice? = null,
) {
    private val engine = SyncEngine(syncApi, clock)
    private val saved = store.load()
    private var session: SyncSession? = saved?.sync

    private val _state = MutableStateFlow(Board.tidy(saved?.state ?: MonoState()))
    val state: StateFlow<MonoState> = _state.asStateFlow()

    private val _syncStatus = MutableStateFlow<SyncStatus>(statusFor(session))
    val syncStatus: StateFlow<SyncStatus> = _syncStatus.asStateFlow()

    private val _events = MutableSharedFlow<MonoEvent>(extraBufferCapacity = 16)
    val events: SharedFlow<MonoEvent> = _events.asSharedFlow()

    /** The board before the last completion, deletion or restore, for [undo]. */
    private var undoSnapshot: MonoState? = null

    private var endJob: Job? = null
    private var debounceJob: Job? = null
    private val syncMutex = Mutex()

    init {
        change { s, _ -> s }
        if (session != null) syncSoon(0)
    }

    /** The current sync code, or null if sync is off. */
    val syncCode: String? get() = session?.code

    fun dispatch(action: Action): ActionResult {
        var result: ActionResult = ActionResult.Ok
        fun board(r: BoardResult, s: MonoState): MonoState = when (r) {
            is BoardResult.Ok -> { result = ActionResult.Ok; r.state }
            is BoardResult.Duplicate -> { result = ActionResult.Duplicate(r.column); s }
            BoardResult.Invalid -> { result = ActionResult.Invalid; s }
        }
        val before = _state.value
        change { s, now ->
            when (action) {
                is Action.Add -> board(Board.add(s, action.text, action.column), s)
                is Action.Complete -> Board.complete(s, action.text, now)
                Action.ClearDone -> Board.clearDone(s)
                is Action.Move -> Board.move(s, action.text, action.to, action.index)
                is Action.Rename -> board(Board.rename(s, action.old, action.new), s)
                is Action.Remove -> Board.remove(s, action.text)
                Action.ClearNext -> Board.clearNext(s)
                Action.EmptySomeday -> Board.emptySomeday(s)
                Action.ClearHistory -> Board.clearHistory(s, now)
                is Action.Arrange -> Board.arrange(s, action.columns, action.order)
                is Action.SetColor -> Board.setColor(s, action.text, action.color)
                is Action.SetNote -> Board.setNote(s, action.text, action.note)
                is Action.SetIcon -> TaskDetails.setIcon(s, action.text, action.icon)
                is Action.SetDue -> TaskDetails.setDue(s, action.text, action.due)
                is Action.SaveRoutine -> Routines.save(s, action.routine, now)
                is Action.DeleteRoutine -> Routines.delete(s, action.id)
                is Action.RestoreRoutine -> Routines.restore(s, action.routine, now)
                is Action.LogRun -> Routines.log(s, action.run, now)
                is Action.UnlogRun -> Routines.unlog(s, action.run, now)
                is Action.SaveTheme -> CustomThemes.save(s, action.theme, now)
                is Action.DeleteTheme -> CustomThemes.delete(s, action.id)
                is Action.SetLook -> SharedLooks.choose(s, action.look, now)
                is Action.Restore -> board(Board.restore(s, action.text), s)
                Action.StartTimer -> if (s.timer.running) s else FocusTimer.start(s, now)
                Action.HoldTimer -> if (s.timer.running) FocusTimer.hold(s, now) else s
                Action.SkipPhase -> FocusTimer.skip(s, now)
                Action.ResetTimer -> FocusTimer.reset(s, now)
                is Action.SetDuration -> FocusTimer.setDuration(s, action.kind, action.minutes, now)
                is Action.Take -> action.tasks.let { t ->
                    s.copy(now = t.now, backlog = t.backlog, later = t.later, doneText = t.doneText, colors = t.colors, notes = t.notes)
                }
            }
        }
        if (action is Action.Complete || action is Action.Remove || action is Action.Restore || action == Action.ClearNext ||
            action == Action.EmptySomeday || action == Action.ClearHistory || action is Action.Take
        ) {
            if (_state.value != before) undoSnapshot = before
        }
        return result
    }

    /** Takes back the last completion, deletion, restore or taken link (the timer stays as it is). */
    fun undo(): Boolean {
        val snap = undoSnapshot ?: return false
        undoSnapshot = null
        change { s, _ ->
            val board = s.copy(
                now = snap.now, backlog = snap.backlog, later = snap.later, doneText = snap.doneText,
                history = snap.history, colors = snap.colors, spent = snap.spent, notes = snap.notes,
            )
            TaskDetails.restore(board, snap).let { it.copy(extras = it.extras.with(Board.CLEARED, snap.extras[Board.CLEARED])) }
        }
        return true
    }

    /** Checks the timer against the clock; the controller does this itself at the end of a phase. */
    fun tick() = change { s, _ -> s }

    // ---- Sync ----

    /** Turns sync on with a code (typed, pasted or a whole link). Returns false if it isn't a valid code. */
    fun startSync(input: String): Boolean {
        val code = SyncCode.parse(input) ?: return false
        if (session?.code != code) {
            session = SyncSession(code)
            change { s, _ -> SharedLooks.yield(Devices.clear(s)) }   // a new code starts with its own device list
            persist()
        }
        _syncStatus.value = SyncStatus.Connecting(code)
        scope.launch { syncNow() }
        return true
    }

    /** Turns sync on with a new code; the old code's data on the server is deleted. Returns the new code. */
    fun newSyncCode(): String {
        val old = session?.code
        val code = SyncCode.generate()
        startSync(code)
        if (old != null && old != code) scope.launch {
            try {
                engine.delete(old)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // offline: the old blob expires on its own after a year
            }
        }
        return code
    }

    /**
     * “Reset everything” on this device, as in the web app: empty board and timer, sync off (the server copy stays for
     * the other devices, otherwise the tasks would come straight back). Returns what was there, for [restoreAll].
     */
    fun resetAll(): Persisted {
        val before = Persisted(_state.value, session)
        session = null
        debounceJob?.cancel()
        undoSnapshot = null
        _syncStatus.value = SyncStatus.Off
        change { _, _ -> MonoState() }
        persist()   // also when the board was empty already: the session must go
        return before
    }

    /** Undoes [resetAll]: the old state and sync session come back. */
    fun restoreAll(p: Persisted) {
        session = p.sync
        change { _, _ -> p.state }
        persist()
        _syncStatus.value = statusFor(session)
        if (session != null) syncSoon(0)
    }

    /** Turns sync off on this device (the data on the server stays for the other devices). */
    fun stopSync() {
        val s = session
        session = null
        debounceJob?.cancel()
        _syncStatus.value = SyncStatus.Off
        val me = device?.self
        if (s == null || me == null || !Devices.of(_state.value).containsKey(me.id)) {
            change { st, _ -> Devices.clear(st) }
            persist()
            return
        }
        // Take this device off the others' list first (best effort, like the web app), then forget the list
        change { st, now -> Devices.markOut(st, me.id, now) }
        persist()
        scope.launch {
            try {
                syncMutex.withLock { engine.sync(s, local, me, leaving = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // offline: the others keep showing this device until it is stale
            }
            if (session == null) change { st, _ -> Devices.clear(st) }
        }
    }

    /**
     * “Delete data from the server”: deletes the encrypted blob and turns sync off here; the other devices notice and turn
     * it off too ([SyncEngine.GONE_MS]). The tasks stay everywhere. Returns false, with sync still on, if the server
     * hasn't confirmed it. Waits for a running round, which could otherwise upload the data again.
     */
    suspend fun deleteSyncData(): Boolean = syncMutex.withLock {
        val s = session ?: return false
        debounceJob?.cancel()
        try {
            engine.delete(s.code)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            return false
        }
        if (session?.code == s.code) endSession()
        true
    }

    /** Sync is over on this device: forgets the code and the device list, keeps the tasks. */
    private fun endSession() {
        session = null
        change { st, _ -> Devices.clear(st) }
        persist()
        _syncStatus.value = SyncStatus.Off
    }

    // ---- Connected devices ----

    /** The device list for display; this device first. */
    fun devices(): List<DeviceEntry> = Devices.list(_state.value, device?.self, clock.now())

    /** This device's name changed: write the new name with the next sync. */
    fun deviceChanged() {
        val me = device?.self ?: return
        if (session != null) change { s, now -> Devices.touch(s, me, now, force = false) }
    }

    /**
     * Removes another device from the list: it signs itself out at its next sync (only cooperative; “New code” really
     * locks others out). Returns the entry's previous `out` for [undoRemoveDevice].
     */
    fun removeDevice(id: String): Long? {
        val before = Devices.outOf(_state.value, id)
        change { s, now -> Devices.markOut(s, id, now) }
        return before
    }

    fun undoRemoveDevice(id: String, before: Long?) = change { s, _ -> Devices.markOut(s, id, before) }

    /** Syncs now; rounds never overlap. Returns false if it failed or sync is off. */
    suspend fun syncNow(): Boolean = syncMutex.withLock {
        val s = session ?: return false
        if (s.at == 0L) _syncStatus.value = SyncStatus.Connecting(s.code)
        val me = device?.self
        try {
            val next = engine.sync(s, local, me)
            if (session?.code != s.code) return false   // turned off or switched meanwhile
            if (next.signedOut) {   // removed on another device: disconnect, keep the tasks, new device id from now on
                endSession()
                device?.renew()
                _events.tryEmit(MonoEvent.SignedOut)
                return false
            }
            if (next.deleted) {   // deleted from the server on another device: uploading would bring it back
                endSession()
                _events.tryEmit(MonoEvent.SyncDeleted)
                return false
            }
            session = next
            persist()
            if (next.goneSince != 0L) return false   // not sure yet, see SyncEngine.GONE_MS
            _syncStatus.value = SyncStatus.Synced(next.code, next.at, next.newer)
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (session?.code == s.code) _syncStatus.value = SyncStatus.Failed(s.code, s.at, e.message)
            false
        }
    }

    private val local = object : LocalState {
        override fun read(): MonoState = _state.value
        override fun update(transform: (MonoState) -> MonoState) = change { s, now ->
            val next = transform(s)
            if (next === s) s else Merger.applyRemote(s, next, now)
        }
    }

    private fun syncSoon(delayMs: Long = syncDelayMs) {
        val s = session ?: return
        if (s.last != null && PayloadCodec.samePayload(_state.value, s.last)) return
        debounceJob?.cancel()
        debounceJob = scope.launch {
            delay(delayMs)
            scope.launch { syncNow() }   // its own job, so a later debounce doesn't cancel a running sync
        }
    }

    // ---- State changes ----

    private fun change(f: (MonoState, Long) -> MonoState) {
        val now = clock.now()
        var ended: MonoEvent? = null
        var old: MonoState
        var new: MonoState
        do {
            old = _state.value
            val settled = FocusTimer.settle(Board.tidy(f(old, now)), now)
            new = settled.state
            ended = settled.ended?.let { MonoEvent.PhaseEnded(it, new.focus) }
        } while (!_state.compareAndSet(old, new))
        if (new != old) {
            persist()
            syncSoon()
        }
        ended?.let { _events.tryEmit(it) }
        scheduleEnd(new, now)
    }

    private fun scheduleEnd(s: MonoState, now: Long) {
        endJob?.cancel()
        if (!s.timer.running) return
        endJob = scope.launch {
            delay(FocusTimer.remaining(s, now) + 50)
            tick()
        }
    }

    private fun persist() = store.save(Persisted(_state.value, session))

    private fun statusFor(s: SyncSession?): SyncStatus = when {
        s == null -> SyncStatus.Off
        s.at == 0L -> SyncStatus.Connecting(s.code)
        else -> SyncStatus.Synced(s.code, s.at, s.newer)
    }
}
