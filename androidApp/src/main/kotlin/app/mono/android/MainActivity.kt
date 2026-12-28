package app.mono.android

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.net.VpnService
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import app.mono.android.ui.AppHost
import app.mono.android.ui.LinkAsk
import app.mono.android.ui.MonoRoot
import app.mono.android.ui.PapierLight
import app.mono.android.ui.Undoable
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import mono.Action
import mono.ActionResult
import mono.board.RawDeflate
import mono.board.TaskLink
import mono.sync.SyncCode
import java.text.DateFormat

/**
 * Hosts the Compose UI and everything only an activity can do: the device lock (Lock Task, window flags), the VPN
 * consent for the site block, the QR scanner, the notification permission, and shared text / sync links coming in.
 */
class MainActivity : ComponentActivity(), AppHost {
    private val app get() = application as MonoApp
    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    override val messages: SharedFlow<String> = _messages
    private val _undoables = MutableSharedFlow<Undoable>(replay = 1, extraBufferCapacity = 4)
    override val undoables: SharedFlow<Undoable> = _undoables
    private val _linkAsks = MutableSharedFlow<LinkAsk>(replay = 1, extraBufferCapacity = 2)
    override val linkAsks: SharedFlow<LinkAsk> = _linkAsks
    override val versionName: String
        get() = runCatching { packageManager.getPackageInfo(packageName, 0).versionName }.getOrNull().orEmpty()

    private val _goTo = MutableSharedFlow<String>(replay = 1, extraBufferCapacity = 2)
    override val goTo: SharedFlow<String> = _goTo
    private var model: MonoModel? = null
    private val speaker by lazy { Speaker(this) }

    /** Seen by the user right now: then a routine step that is over needs no notification. */
    var inFront = false
        private set

    private var onScan: ((String) -> Unit)? = null
    private val scanner = registerForActivityResult(ScanContract()) { r -> r.contents?.let { onScan?.invoke(it) } }
    private val notifyPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { if (it) app.showTimer() }
    private val vpnConsent = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
        if (r.resultCode == RESULT_OK) FocusLock.quiet { startService(Intent(this, BlockVpn::class.java)) }
        reportBlock()
    }

    private val lock = object : LockPort {
        override val lockedUntil: StateFlow<Long> = FocusLock.lockedUntil
        override fun lockDevice(end: Long): Boolean = FocusLock.lock(this@MainActivity, end).also { if (it) checkLock() }
        override fun blockSites(end: Long, sites: String) {
            FocusLock.blockSites(this@MainActivity, end, sites)
            startBlock(ask = true)
        }
        override fun isOwner() = FocusLock.isOwner(this@MainActivity)
        override fun releaseOwner() = FocusLock.releaseOwner(this@MainActivity)
    }

    override fun attachBaseContext(newBase: Context) = super.attachBaseContext(Lang.wrap(newBase))

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (app.needsImport) {
            setContent { Box(Modifier.fillMaxSize().background(PapierLight.bg)) }
            app.runImport { start() }
        } else start()
    }

    private fun start() {
        val model = MonoModel(app.controller, app.settings, lock, app.clock, askNotify = ::askNotify, voice = speaker).also { this.model = it }
        setContent { MonoRoot(model, this) }
        handle(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handle(intent)
    }

    /** Shared text → a task in Next; a sync link (…#sync=code) → join; a task link (…#take=…) → take the tasks over. */
    private fun handle(i: Intent?) {
        i ?: return
        i.getStringExtra(Notifications.GO)?.let { _goTo.tryEmit(it); i.removeExtra(Notifications.GO) }
        when (i.action) {
            Intent.ACTION_SEND -> {
                val text = i.getStringExtra(Intent.EXTRA_TEXT)?.lines()?.firstOrNull { it.isNotBlank() } ?: return
                if (app.controller.dispatch(mono.Action.Add(text, mono.model.Column.NEXT)) == ActionResult.Ok) {
                    _messages.tryEmit(getString(if (app.settings.prefs.value.simple) R.string.shared_added_list else R.string.shared_added, mono.board.Board.cleanText(text)))
                }
                setIntent(Intent())
            }
            Intent.ACTION_VIEW -> {
                val data = i.dataString ?: return
                if (i.scheme == "mono-focus") openOwn(data)
                // Never join or take over silently: any app or message can hand us such a link
                if ("#sync=" in data) SyncCode.parse(data)?.takeIf { it != app.controller.syncCode }?.let {
                    _linkAsks.tryEmit(LinkAsk(
                        getString(R.string.sync_ask_title),
                        getString(if (app.controller.syncCode != null) R.string.sync_ask_switch else R.string.sync_ask_body),
                        getString(R.string.sync_ask_go),
                    ) { app.controller.startSync(data) })
                }
                if ("#take=" in data) take(data)
                setIntent(Intent())
            }
        }
    }

    /** `mono-focus:start` opens Start, `mono-focus:routine=<id>` starts a routine, e.g. from the calendar. */
    private fun openOwn(link: String) {
        if (link == "mono-focus:start") { _goTo.tryEmit("start"); return }
        val id = Regex("mono-focus:routine=([a-z0-9]+)").matchEntire(link)?.groupValues?.get(1) ?: return
        val m = model ?: return
        val routine = m.routine(id)?.takeIf { it.steps.isNotEmpty() } ?: return
        if (m.run.value != null) return
        app.settings.update { it.copy(routinesOn = true) }
        if (m.startRun(routine)) _goTo.tryEmit("start")
    }

    /** As `takeFromHash()` in the web app: the link's tasks replace the open ones, with undo. */
    private fun take(link: String) {
        val tasks = TaskLink.codeOf(link)?.let { code -> runCatching { TaskLink.unpack(code, RawDeflate::inflate) }.getOrNull() }
        if (tasks == null) {
            _messages.tryEmit(getString(R.string.take_bad))
            return
        }
        _linkAsks.tryEmit(LinkAsk(getString(R.string.take_ask_title), getString(R.string.take_ask_body, tasks.count), getString(R.string.take_ask_go)) {
            app.controller.dispatch(Action.Take(tasks))
            _undoables.tryEmit(Undoable(getString(R.string.take_done, tasks.count)) { app.controller.undo() })
        })
    }

    override fun onResume() {
        super.onResume()
        Updates.check(app.scope, versionName)
        current = this
        inFront = true
        app.clearPhaseNotification()
        app.controller.tick()
        checkLock()
    }

    override fun onPause() {
        inFront = false
        super.onPause()
    }

    override fun onDestroy() {
        speaker.close()
        if (current == this) current = null
        super.onDestroy()
    }

    // ---- AppHost ----

    override fun scanQr(onCode: (String) -> Unit) {
        onScan = onCode
        scanner.launch(
            ScanOptions().setDesiredBarcodeFormats(ScanOptions.QR_CODE).setBeepEnabled(false)
                .setOrientationLocked(true).setPrompt(getString(R.string.scan_prompt)),
        )
    }

    override fun copy(text: String) {
        getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("Mono", text))
    }

    override fun share(text: String) {
        val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
        FocusLock.quiet { startActivity(Intent.createChooser(send, null)) }
    }

    override fun open(url: String) {
        FocusLock.quiet { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
    }

    override fun openNotificationSettings() {
        FocusLock.quiet { startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName)) }
    }

    override fun restart() = recreate()

    override val deviceName: String get() = app.device.self.name

    override fun renameDevice(name: String) {
        app.device.name = name
        app.controller.deviceChanged()
    }

    /** On the first timer start: ask for notifications (Android 13+), once. */
    private fun askNotify() {
        if (Build.VERSION.SDK_INT < 33 || app.settings.notifyAsked) return
        app.settings.notifyAsked = true
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            notifyPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // ---- Lock (as in the WebView shell) ----

    /** Lock on or off, depending on whether the stored end is still in the future. */
    fun checkLock() {
        val until = FocusLock.until(this)
        val on = until > System.currentTimeMillis()
        FocusLock.refreshState(this)
        val lp = window.attributes
        if (on) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            lp.screenBrightness = 0.05f   // dimmed
            window.attributes = lp
            if (FocusLock.isOwner(this)) {
                FocusLock.applyOwnerLock(this)
                BlockVpn.refresh(this)
            }
            FocusLock.quiet { if (!FocusLock.inLockTask(this)) startLockTask() }   // without device owner: screen pinning
            FocusLock.alarm(this, until, 0, null)
        } else {
            if (until != 0L) FocusLock.prefs(this).edit().remove("until").apply()
            window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            lp.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
            window.attributes = lp
            FocusLock.release(this)
            FocusLock.quiet { if (FocusLock.inLockTask(this)) stopLockTask() }
            // site block still active but the VPN isn't running (app killed, switched off): start it again
            if (BlockVpn.blockUntil(this) > System.currentTimeMillis() && BlockVpn.running == null) startBlock(ask = false)
        }
    }

    /** Site block: start the VPN. The first time, Android asks once (only with [ask], otherwise silently nothing). */
    private fun startBlock(ask: Boolean) {
        val consent = try {
            VpnService.prepare(this)
        } catch (_: Exception) {
            return
        }
        if (consent == null) {
            FocusLock.quiet { startService(Intent(this, BlockVpn::class.java)) }
            if (ask) reportBlock()
        } else if (ask) {
            FocusLock.quiet { vpnConsent.launch(consent) }
        }
    }

    /** Tells the user whether the site block really runs. */
    private fun reportBlock() {
        lifecycleScope.launch {
            delay(1500)
            val end = BlockVpn.blockUntil(this@MainActivity)
            _messages.tryEmit(
                if (FocusLock.blockRunning(this@MainActivity)) getString(R.string.block_ok, DateFormat.getTimeInstance(DateFormat.SHORT).format(end))
                else getString(R.string.block_failed),
            )
        }
    }

    @Deprecated("Back during a lock does nothing; Compose handles the rest")
    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        if (FocusLock.locked(this)) return
        super.onBackPressed()
    }

    companion object {
        @Volatile
        var current: MainActivity? = null
    }
}
