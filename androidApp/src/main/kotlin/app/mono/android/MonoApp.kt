package app.mono.android

import android.app.Application
import android.content.Context
import kotlinx.coroutines.MainScope
import app.mono.android.ui.IconSet
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import mono.Clock
import mono.MonoController
import mono.model.TimerMode
import mono.store.FileStateStore
import mono.sync.HttpSyncApi
import mono.sync.SyncApi
import java.io.File

/**
 * The Android `Application`, created once per process before any activity. Owns the single [MonoController] the
 * whole app shares, the device settings and the notification channels, and sets the alarms (end of a phase or step, reminders).
 */
class MonoApp : Application() {
    val scope = MainScope()
    lateinit var settings: DeviceSettings
        private set
    private var _controller: MonoController? = null

    /** The core; created on first use (after a possible import from the WebView shell). */
    val controller: MonoController get() = _controller ?: createController()

    /** Replaced in tests. */
    var syncApi: SyncApi = HttpSyncApi()
    var clock: Clock = Clock.System

    val storeFile: File get() = File(filesDir, "mono.json")

    /** This phone in the sync device list. */
    val device: AndroidDevice by lazy { AndroidDevice(this) }

    /** The chosen language also for notification texts. */
    override fun attachBaseContext(base: Context) = super.attachBaseContext(Lang.wrap(base))

    override fun onCreate() {
        super.onCreate()
        settings = DeviceSettings(this)
        FocusLock.refreshState(this)
        Notifications.createChannels(this)
        IconSet.assets = assets
        offerShortcut(this)
        if (!needsImport) controller   // the alarms also need it when only a receiver or the widget woke the app
    }

    /** Before the first start of this app over the WebView shell: take over the shell's data once. */
    val needsImport: Boolean get() = _controller == null && !settings.imported && !storeFile.exists()

    fun runImport(done: () -> Unit) {
        WebImport.read(this) { state, sync ->
            val result = WebImport.parse(state, sync)
            result.data?.let { FileStateStore(storeFile.path).save(it) }
            // Whoever used the old app keeps what they know; everybody else begins as a new user
            if (result.data != null) settings.update { result.prefs(Prefs()) }
            settings.imported = true
            done()
        }
    }

    private fun createController(): MonoController {
        settings.imported = true   // from now on the app's own data counts
        val c = MonoController(FileStateStore(storeFile.path), scope, clock, syncApi, device = device)
        _controller = c
        // Alarm at the end of every running phase, so it is announced even when the app is closed
        scope.launch {
            c.state.map { it.timer }.distinctUntilChanged().collect { t ->
                if (t.running) PhaseAlarm.schedule(this@MonoApp, t.endsAt, t.mode, c.state.value.focus)
                else PhaseAlarm.cancel(this@MonoApp)
            }
        }
        scope.launch {
            combine(settings.run, settings.prefs) { r, p -> if (r == null || r.isFinished || !p.runTimer || Note.STEP in p.notesOff) 0 else r.endsAt }
                .distinctUntilChanged().collect { StepAlarm.update(this@MonoApp, it) }
        }
        scope.launch {
            combine(c.state.map { Triple(it.now + it.backlog + it.later, it.extras, it.doneText) }, settings.prefs.map { it.notesOff to it.routinesOn }) { a, b -> a to b }
                .distinctUntilChanged().collect { Reminders.check(this@MonoApp) }
        }
        // What is seen outside the app
        scope.launch {
            combine(c.state, settings.prefs) { s, p -> Triple(Glance.of(s, p), p.liveTimer, p.taskWhenLocked) }.distinctUntilChanged().collect { (g, live, open) ->
                TaskWidget.update(this@MonoApp, g)
                Notifications.timer(this@MonoApp, g.takeIf { live }, taskWhenLocked = open)
            }
        }
        return c
    }

    /** The routine step's time is over; the step itself goes on until it is marked as done. */
    fun onStepAlarm(endsAt: Long) {
        val run = settings.run.value ?: return
        val p = settings.prefs.value
        if (run.isFinished || run.endsAt != endsAt || !p.runTimer || Note.STEP in p.notesOff) return
        if (p.sound) FocusLock.signal(this)
        if (MainActivity.current?.inFront != true) Notifications.stepOver(this, run.step.text)
    }

    /** The phase alarm went off: bring the state up to date, then notify. */
    fun onPhaseAlarm(mode: TimerMode, endsAt: Long) {
        val now = System.currentTimeMillis()
        if (now < endsAt - 1500) return   // stale alarm
        controller.tick()
        val lockEnd = FocusLock.until(this)
        val lockEnds = kotlin.math.abs(lockEnd - endsAt) <= 2000   // a device lock ending now rings by itself
        val p = settings.prefs.value
        if (p.simple || !p.timerOn) return   // another device's timer: here is none
        if ((if (mode == TimerMode.FOCUS) Note.FOCUS else Note.BREAK) in p.notesOff) return
        if (!lockEnds && p.sound) FocusLock.signal(this)
        val s = controller.state.value
        if (mode == TimerMode.FOCUS) Notifications.focusOver(this, s.breakMin) else Notifications.breakOver(this, s.focus)
    }

    /** Notifications were just allowed, maybe with the timer already running. */
    fun showTimer() {
        val p = settings.prefs.value
        if (p.liveTimer) Notifications.timer(this, Glance.of(controller.state.value, p), p.taskWhenLocked)
    }

    fun clearPhaseNotification() {
        Notifications.clear(this, Notifications.PHASE_ID)
        Notifications.clear(this, Notifications.STEP_ID)
    }
}
