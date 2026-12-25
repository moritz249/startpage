package mono.ios

import kotlinx.coroutines.Job
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import mono.Action
import mono.ActionResult
import mono.MonoController
import mono.MonoEvent
import mono.SyncStatus
import mono.ThisDevice
import mono.board.Board
import mono.board.DateWords
import mono.board.Due
import mono.board.FoundDate
import mono.board.TakenTasks
import mono.board.TaskDetails
import mono.board.TaskLink
import mono.look.CustomTheme
import mono.look.CustomThemes
import mono.look.SharedLook
import mono.look.SharedLooks
import mono.model.Column
import mono.model.MonoState
import mono.model.TimerMode
import mono.routine.Routine
import mono.routine.RoutineRun
import mono.routine.Routines
import mono.store.FileStateStore
import mono.store.Persisted
import mono.sync.DeviceEntry
import mono.sync.DeviceSelf
import mono.sync.SyncCode
import mono.timer.FocusTimer
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.Foundation.NSUserDefaults
import platform.Foundation.create
import platform.posix.memcpy

/**
 * This iPhone in the list of connected devices: a random id and an optional own name, kept in the user defaults.
 * [autoName] comes from the app (iOS only tells apps the general “iPhone”).
 */
class AppleDevice(private val autoName: String, private val kind: String) : ThisDevice {
    private val defaults = NSUserDefaults.standardUserDefaults

    /** Own name, null = [autoName]. */
    var name: String?
        get() = defaults.stringForKey("device.name")
        set(v) {
            val t = v?.trim()?.take(40)
            if (t.isNullOrEmpty() || t == autoName) defaults.removeObjectForKey("device.name") else defaults.setObject(t, "device.name")
        }

    override val self: DeviceSelf
        get() {
            val id = defaults.stringForKey("device.id") ?: DeviceSelf.newId().also { defaults.setObject(it, "device.id") }
            return DeviceSelf(id, name ?: autoName, kind, "ios")
        }

    override fun renew() = defaults.removeObjectForKey("device.id")
}

/** What a changed board action led to, flattened for Swift: [duplicate] is the section that already has the task. */
class Outcome(val ok: Boolean, val duplicate: Column?)

/** Sync for display: [phase] is `off`, `connecting`, `synced`, `newer` (only reading) or `failed`; [at] the last success. */
class SyncInfo(val phase: String, val code: String?, val at: Long)

/**
 * The core as the iPhone app sees it. Swift can't collect a `StateFlow` or call `suspend` functions comfortably, so this
 * class turns both into callbacks. Everything runs on the main thread; the callbacks arrive there too.
 */
class CoreBridge(path: String, val device: AppleDevice) {
    private val scope = MainScope()
    private val controller = MonoController(FileStateStore(path), scope, device = device)

    val state: MonoState get() = controller.state.value
    val sync: SyncInfo get() = info(controller.syncStatus.value)

    /** Calls back with the current values right away and after every change, for as long as the app lives. */
    fun watch(onState: (MonoState) -> Unit, onSync: (SyncInfo) -> Unit, onEvent: (MonoEvent) -> Unit): Job = scope.launch {
        launch { controller.state.collect { onState(it) } }
        launch { controller.syncStatus.collect { onSync(info(it)) } }
        launch { controller.events.collect { onEvent(it) } }
    }

    fun dispatch(action: Action): Outcome = when (val r = controller.dispatch(action)) {
        ActionResult.Ok -> Outcome(true, null)
        is ActionResult.Duplicate -> Outcome(false, r.column)
        ActionResult.Invalid -> Outcome(false, null)
    }

    fun undo(): Boolean = controller.undo()
    fun tick() = controller.tick()

    fun isBreak(): Boolean = state.timer.mode == TimerMode.BREAK
    /** For the [state] a view shows, which may be a moment older than the core's: mixing both leaves the timer drawn as paused. */
    fun isFresh(state: MonoState): Boolean = FocusTimer.isFresh(state)
    fun remainingMs(now: Long): Long = FocusTimer.remaining(state, now)
    fun phaseMs(): Long = FocusTimer.phaseMs(state)
    fun spentMs(text: String, now: Long): Long = FocusTimer.spentNow(state, text, now)
    fun suggestions(query: String): List<String> = Board.suggestions(state, query)

    /** The text as it is stored: one line, no spaces at the ends. */
    fun cleanText(text: String): String = Board.cleanText(text)
    fun icon(text: String): String? = TaskDetails.icon(state, text)
    fun due(text: String): Due? = TaskDetails.due(state, text)
    /** [today] as `2026-12-24`, [minute] since midnight. */
    fun findDate(text: String, today: String, minute: Int, english: Boolean): FoundDate? = DateWords.find(text, today, minute, english)

    // ---- Routines and custom themes ----

    fun routines(): List<Routine> = Routines.list(state)
    fun routine(id: String): Routine? = Routines.find(state, id)
    fun createRoutineId(now: Long): String = Routine.newId(now)
    /** Null if the routine has no steps. */
    fun startRun(routine: Routine, short: Boolean, now: Long): RoutineRun? = RoutineRun.start(routine, short, now)
    fun decodeRun(text: String): RoutineRun? = RoutineRun.decode(text)
    fun themes(): List<CustomTheme> = CustomThemes.list(state)
    fun createThemeId(now: Long): String = CustomTheme.newId(now)

    /** The look shared by all devices, null if none was chosen yet. */
    fun sharedLook(): SharedLook? = SharedLooks.read(state)

    // ---- Continue on another device ----

    /** The link with the open tasks; [deflate] compresses raw. If it can't, the link is longer, but every version reads it. */
    fun taskLink(deflate: (NSData) -> NSData?): String =
        try {
            TaskLink.link(state) { raw -> requireNotNull(deflate(raw.toData())).toBytes() }
        } catch (_: IllegalArgumentException) {
            TaskLink.link(state, null)
        }
    /** The tasks in such a link, null if it is none or damaged. [inflate] undoes raw deflate. */
    fun tasksIn(link: String, inflate: (NSData) -> NSData?): TakenTasks? {
        val code = TaskLink.codeOf(link) ?: return null
        return try {
            TaskLink.unpack(code) { packed -> requireNotNull(inflate(packed.toData())).toBytes() }
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    // ---- Sync ----

    fun startSync(input: String): Boolean = controller.startSync(input)
    fun isSyncCode(input: String): Boolean = SyncCode.parse(input) != null
    /** Turns sync on, or replaces the code and deletes the old data (not named `new…`: Objective-C reserves that prefix). */
    fun createSyncCode(): String = controller.newSyncCode()
    fun stopSync() = controller.stopSync()

    fun syncNow() {
        if (controller.syncCode != null) scope.launch { controller.syncNow() }
    }

    fun deleteSyncData(done: (Boolean) -> Unit) {
        scope.launch { done(controller.deleteSyncData()) }
    }

    fun formatCode(code: String): String = SyncCode.format(code)
    fun syncLink(code: String): String = SyncCode.link(code)

    /** This device first. */
    fun devices(): List<DeviceEntry> = controller.devices()
    fun isThisDevice(id: String): Boolean = id == device.self.id
    fun removeDevice(id: String) {
        controller.removeDevice(id)
    }

    fun renameDevice(name: String) {
        device.name = name
        controller.deviceChanged()
    }

    /** “Reset everything” on this device; the copy on the server stays for the other devices. */
    fun resetAll() {
        beforeReset = controller.resetAll()
    }

    /** Brings back what [resetAll] removed last, with sync if it was on. */
    fun undoReset() {
        beforeReset?.let { controller.restoreAll(it) }
        beforeReset = null
    }

    private var beforeReset: Persisted? = null

    private fun info(s: SyncStatus): SyncInfo = when (s) {
        SyncStatus.Off -> SyncInfo("off", null, 0)
        is SyncStatus.Connecting -> SyncInfo("connecting", s.code, 0)
        is SyncStatus.Synced -> SyncInfo(if (s.newer) "newer" else "synced", s.code, s.at)
        is SyncStatus.Failed -> SyncInfo("failed", s.code, s.lastAt)
    }
}

@OptIn(ExperimentalForeignApi::class, kotlinx.cinterop.BetaInteropApi::class)
private fun ByteArray.toData(): NSData =
    if (isEmpty()) NSData() else usePinned { NSData.create(bytes = it.addressOf(0), length = size.toULong()) }

@OptIn(ExperimentalForeignApi::class)
private fun NSData.toBytes(): ByteArray = ByteArray(length.toInt()).also { out ->
    if (out.isNotEmpty()) out.usePinned { memcpy(it.addressOf(0), bytes, length) }
}
