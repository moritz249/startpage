package app.mono.android

import android.Manifest
import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.MainScope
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
 * whole app shares, the device settings and the notification channel, and schedules the alarm for the end of a phase.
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
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL, getString(R.string.channel_timer), NotificationManager.IMPORTANCE_HIGH).apply {
                setSound(null, null)   // the app rings itself, at alarm volume
                enableVibration(false)
            },
        )
    }

    /** Before the first start of this app over the WebView shell: take over the shell's data once. */
    val needsImport: Boolean get() = _controller == null && !settings.imported && !storeFile.exists()

    fun runImport(done: () -> Unit) {
        WebImport.read(this) { state, sync ->
            val result = WebImport.parse(state, sync)
            result.data?.let { FileStateStore(storeFile.path).save(it) }
            settings.update(result.prefs)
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
        return c
    }

    /** The phase alarm went off: bring the state up to date, then notify. */
    fun onPhaseAlarm(mode: TimerMode, endsAt: Long) {
        val now = System.currentTimeMillis()
        if (now < endsAt - 1500) return   // stale alarm
        controller.tick()
        val lockEnd = FocusLock.until(this)
        val lockEnds = kotlin.math.abs(lockEnd - endsAt) <= 2000   // a device lock ending now rings by itself
        if (!settings.prefs.value.notify) return   // switched off in the settings
        if (!lockEnds) FocusLock.signal(this)
        notifyPhaseEnd(mode)
    }

    private fun notifyPhaseEnd(ended: TimerMode) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        val s = controller.state.value
        val focus = s.focus.orEmpty()
        val (title, text) = if (ended == TimerMode.FOCUS) {
            getString(R.string.notif_focus_title) to getString(R.string.notif_focus_body, s.breakMin)
        } else {
            getString(R.string.notif_break_title) to (if (focus.isEmpty()) "" else getString(R.string.notif_break_body, focus))
        }
        val open = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE,
        )
        val n = NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(open)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .build()
        getSystemService(NotificationManager::class.java).notify(NOTIFICATION_ID, n)
    }

    fun clearPhaseNotification() = getSystemService(NotificationManager::class.java).cancel(NOTIFICATION_ID)

    companion object {
        const val CHANNEL = "timer"
        const val NOTIFICATION_ID = 1
    }
}
