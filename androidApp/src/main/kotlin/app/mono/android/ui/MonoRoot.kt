package app.mono.android.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.material3.LocalContentColor
import app.mono.android.MonoModel
import app.mono.android.NEW
import app.mono.android.Prefs
import app.mono.android.R
import java.time.Instant
import java.time.ZoneId
import kotlin.math.abs
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import mono.MonoEvent
import mono.look.SharedLooks
import mono.model.Column as BoardColumn
import mono.model.TimerMode
import mono.timer.FocusTimer

enum class Screen {
    FOCUS, BOARD, ROUTINES, DONE, SETTINGS, SYNC, HELP, MOVE,
    /** Pages of the settings. */
    LIST_OPTIONS, FOCUS_OPTIONS, BOARD_OPTIONS, ROUTINE_OPTIONS, APPEARANCE, WALLPAPER, FONT, ICONS, OWN_THEME, THEME_STORE, NOTIFICATIONS, LOCK, SHARE, GENERAL;

    val tab: Tab get() = when (this) {
        FOCUS -> Tab.START
        BOARD, DONE -> Tab.BOARD
        ROUTINES -> Tab.ROUTINES
        else -> Tab.SETTINGS
    }
}

/** A notice from outside the UI with “Undo”. */
class Undoable(val message: String, val undo: () -> Unit)

/** A question before a link changes data (sync code, tasks): a link can come from anyone. */
class LinkAsk(val title: String, val body: String, val go: String, val onGo: () -> Unit)

/** What only the activity can do. */
interface AppHost {
    /** Short notices from outside the UI (site block running, shared task added …). */
    val messages: SharedFlow<String>
    fun scanQr(onCode: (String) -> Unit)
    fun copy(text: String)
    val versionName: String

    /** Notices with “Undo” (tasks taken over from a link). */
    val undoables: SharedFlow<Undoable> get() = MutableSharedFlow()
    /** Links that change data, asked about before they act. */
    val linkAsks: SharedFlow<LinkAsk> get() = MutableSharedFlow()
    /** A tab to open, from a tapped notification or a link: start, board or routines. */
    val goTo: SharedFlow<String> get() = MutableSharedFlow()
    /** The page of Android's settings for the notifications of this app. */
    fun openNotificationSettings() {}
    /** The system share sheet with [text]. */
    fun share(text: String) {}
    /** Opens a link in the browser. */
    fun open(url: String) {}
    /** Applies a new language: the screen is built again. */
    fun restart() {}
    /** This device's name in the sync device list. */
    val deviceName: String get() = ""
    fun renameDevice(name: String) {}
}

/** Shows a short notice, optionally with “Undo”. */
fun interface Notify {
    fun show(message: String, undo: (() -> Unit)?)
}

val LocalNotify = staticCompositionLocalOf<Notify> { Notify { _, _ -> } }

@Composable
fun MonoRoot(model: MonoModel, host: AppHost, startScreen: Screen? = null) {
    val state by model.state.collectAsStateWithLifecycle()
    val prefs by model.prefs.collectAsStateWithLifecycle()
    val run by model.run.collectAsStateWithLifecycle()
    val lockedUntil by model.lock.lockedUntil.collectAsStateWithLifecycle()

    // Which tabs there are depends on the settings: the simple mode has no Start, only a running routine needs it
    fun tabs() = Tab.entries.filter { t ->
        when (t) {
            Tab.START -> !model.prefs.value.simple || model.run.value != null
            Tab.ROUTINES -> model.prefs.value.routinesOn
            else -> true
        }
    }
    /** The first tab lies below all others, so Back returns there. */
    fun base() = if (Tab.START in tabs()) Screen.FOCUS else Screen.BOARD
    val stack = remember { mutableStateListOf(startScreen ?: base()) }
    val screen = stack.last().let { if (it.tab in tabs()) it else base() }
    var routinePage by remember { mutableStateOf<RoutinePage?>(null) }
    var boardHint by remember { mutableStateOf<String?>(null) }   // why the board opened by itself
    fun go(s: Screen) { stack.add(s) }
    fun back() { if (stack.size > 1) stack.removeAt(stack.lastIndex) }
    fun tab(t: Tab) {
        boardHint = null
        routinePage = null
        // Seeing the board ends the tour
        if (t == Tab.BOARD && TourStep.of(model.prefs.value, model.state.value) == TourStep.BOARD) model.settings.update { it.copy(tour = Prefs.TOUR_OVER) }
        stack.clear()
        stack.add(base())
        val s = when (t) {
            Tab.START -> Screen.FOCUS
            Tab.BOARD -> Screen.BOARD
            Tab.ROUTINES -> Screen.ROUTINES
            Tab.SETTINGS -> Screen.SETTINGS
        }
        if (t in tabs() && s != base()) stack.add(s)
    }

    var adding by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf(Draft()) }
    var editing by remember { mutableStateOf<String?>(null) }
    val snack = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val ctx = LocalContext.current
    val undoLabel = stringResource(R.string.undo)
    val notify = remember(undoLabel) {
        Notify { message, undo ->
            scope.launch {
                snack.currentSnackbarData?.dismiss()
                val r = snack.showSnackbar(
                    message, actionLabel = if (undo != null) undoLabel else null,
                    duration = if (undo != null) SnackbarDuration.Long else SnackbarDuration.Short,
                )
                if (r == SnackbarResult.ActionPerformed) undo?.invoke()
            }
        }
    }
    LaunchedEffect(host) { host.messages.collect { notify.show(it, null) } }
    LaunchedEffect(host) { host.undoables.collect { notify.show(it.message, it.undo) } }
    LaunchedEffect(host) { host.goTo.collect { name -> if (name == NEW) adding = model.prefs.value.welcomed else Tab.entries.firstOrNull { it.name.equals(name, ignoreCase = true) }?.let(::tab) } }
    var linkAsk by remember { mutableStateOf<LinkAsk?>(null) }
    LaunchedEffect(host) { host.linkAsks.collect { linkAsk = it } }
    linkAsk?.let { a -> LinkAskDialog(a, onDismiss = { linkAsk = null }, onGo = { linkAsk = null; a.onGo() }) }
    LaunchedEffect(model) {   // sync ended by another device: this one removed, or the data deleted
        model.controller.events.collect {
            if (it == MonoEvent.SignedOut) notify.show(ctx.getString(R.string.dev_out), null)
            if (it == MonoEvent.SyncDeleted) notify.show(ctx.getString(R.string.sync_gone), null)
        }
    }

    var resumed by remember { mutableIntStateOf(0) }
    LifecycleResumeEffect(Unit) { resumed++; onPauseOrDispose {} }
    val stepRuns = prefs.runTimer && run.let { it != null && !it.isFinished && it.endsAt > 0 }
    val now = clockTicker(model, state.timer.running || stepRuns || lockedUntil > 0, resumed)
    val locked = lockedUntil > now

    // Calm view: only on the home screen with a task; by itself after 30 s of focus without a touch
    val calm = remember { Calm() }
    val onStage = !locked && screen == Screen.FOCUS && run == null && state.focus != null && state.doneText == null && !adding && editing == null
    val focusing = onStage && prefs.timerOn && state.timer.running && state.timer.mode == TimerMode.FOCUS
    LaunchedEffect(onStage, focusing) { calm.sync(onStage, focusing) }
    LaunchedEffect(focusing, calm.off, calm.on, calm.touches) {
        if (!focusing || calm.off || calm.on) return@LaunchedEffect
        delay(Calm.AUTO_MS)
        calm.auto()
    }

    // Keep the screen on while the timer runs (setting “awake”, on by default)
    val view = LocalView.current
    val awake = prefs.awake && (prefs.timerOn && !prefs.simple && state.timer.running || stepRuns)
    DisposableEffect(view, awake) {
        view.keepScreenOn = awake
        onDispose { view.keepScreenOn = false }
    }

    // A new day: open the board for tidying up, if there is something in Next (checkNewDay)
    val today = remember(resumed, now / 60_000) { dayOf(model.clock.now()) }
    LaunchedEffect(today, locked) {
        if (locked || prefs.lastDay == today) return@LaunchedEffect
        val isNewDay = prefs.lastDay != null
        model.settings.update { it.copy(lastDay = today) }
        if (isNewDay && !prefs.simple && model.run.value == null && model.state.value.backlog.isNotEmpty()) {
            tab(Tab.BOARD)
            boardHint = ctx.getString(R.string.new_day)
        }
    }

    // Wherever it was switched off: no timer goes on unseen, and the simple list has no pause
    LaunchedEffect(prefs.simple, prefs.timerOn) {
        if ((prefs.simple || !prefs.timerOn) && model.state.value.timer.running && model.lock.lockedUntil.value <= model.clock.now()) model.reset()
        if (prefs.simple) model.endPause()
    }
    // “How focus works”, when changing to the full mode for the first time
    var explaining by remember { mutableStateOf(false) }
    var wasSimple by remember { mutableStateOf(prefs.simple) }
    LaunchedEffect(prefs.simple) {
        if (wasSimple && !prefs.simple && !prefs.focusExplained) explaining = true
        wasSimple = prefs.simple
    }
    // After completing the large task there is a short pause, then the next one moves up
    LaunchedEffect(state.doneText) {
        if (state.doneText == null) return@LaunchedEffect
        delay(PAUSE_MS)
        model.endPause()
    }
    fun complete(text: String) {
        if (text == model.state.value.focus && !model.prefs.value.simple) model.completeFocus() else model.complete(text)
        notify.show(ctx.getString(R.string.completed, text)) { model.controller.undo() }
    }

    val look = remember(prefs, state.extras) { Look.of(prefs, model.looks.themes) }
    // The same look on all devices: what another one chose last comes here, what is chosen here goes there
    val shared = remember(state.extras) { SharedLooks.read(state) }
    LaunchedEffect(shared) { model.looks.take() }
    LaunchedEffect(model) {
        model.prefs.map { listOf(it.tile, it.looks, it.accents, it.variants) }.distinctUntilChanged().drop(1).collect { model.looks.share() }
    }

    CompositionLocalProvider(LocalNotify provides notify) {
        MonoTheme(look, prefs, forceDark = locked) {
            val c = LocalMono.current
            if (!prefs.welcomed && !locked) {
                CompositionLocalProvider(LocalContentColor provides c.fg) { WelcomeScreen(model, host, prefs, onStart = { adding = prefs.simple }) }
                return@MonoTheme
            }
            val running = run
            val inRun = running != null && screen == Screen.FOCUS && !locked
            Scaffold(
                modifier = Modifier.calmWatch(calm) { focusing },
                snackbarHost = { SnackbarHost(snack) },
                bottomBar = {
                    val chrome by animateFloatAsState(if (calm.on) 0f else 1f, tween(if (calm.on) 1600 else 900), label = "calmTabs")
                    if (!locked && !inRun) Column(Modifier.alpha(chrome)) {
                        if (running != null) RunBar(running, prefs, now) { tab(Tab.START) }
                        TabBar(tabs(), screen.tab, prefs.simple, clear = screen == Screen.FOCUS && running == null && c.wallpaper != null, onSelect = ::tab)
                    }
                },
                containerColor = c.bg,
                contentColor = c.fg,
            ) { pad ->
                val isTab = !locked && !inRun && screen in listOf(Screen.FOCUS, Screen.BOARD, Screen.ROUTINES, Screen.SETTINGS) && routinePage == null
                if (!locked && screen == Screen.FOCUS) Backdrop(prefs)
                Box(Modifier.fillMaxSize().padding(pad).tabSwipe(isTab) { by -> tabs().let { all -> all.getOrNull(all.indexOf(screen.tab) + by)?.let(::tab) } }) {
                    if (locked) {
                        BackHandler(true) {}
                        LockView(model, now, lockedUntil, onAdd = { adding = true })
                    } else {
                        BackHandler(stack.size > 1) { back() }
                        when (screen) {
                            Screen.FOCUS -> if (running != null) {
                                fun leave() = tab(Tab.BOARD)   // a step can be “write the to-do list”; the bar leads back
                                BackHandler { leave() }
                                RunScreen(model, running, prefs, now, ::leave)
                            } else FocusScreen(
                                model, state, prefs, now, onComplete = { state.focus?.let(::complete) }, onEndPause = model::endPause,
                                onAdd = { adding = true }, onEdit = { editing = it }, onBoard = { tab(Tab.BOARD) }, calm = calm,
                            )
                            Screen.BOARD -> BoardScreen(
                                model, state, prefs, now, onDone = { go(Screen.DONE) }, onAdd = { adding = true }, onEdit = { editing = it }, onComplete = ::complete, hint = boardHint,
                            )
                            Screen.ROUTINES -> {
                                BackHandler(routinePage != null) { routinePage = if (routinePage is RoutinePage.Template) RoutinePage.New else null }
                                RoutinesScreen(model, host, state, prefs, now, routinePage, { routinePage = it }, onStarted = { tab(Tab.START) })
                            }
                            Screen.DONE -> DoneScreen(model, state, now, onBack = ::back, simple = prefs.simple)
                            Screen.SETTINGS -> SettingsScreen(model, prefs, ::go)
                            Screen.SYNC -> SyncScreen(model, host, onBack = ::back)
                            Screen.HELP -> HelpScreen(prefs, onBack = ::back)
                            Screen.MOVE -> MoveScreen(model, host, onBack = ::back, onSync = { back(); go(Screen.SYNC) })
                            else -> SettingsPage(screen, model, host, state, prefs, onBack = ::back, onOpen = ::go)
                        }
                    }
                }
            }
            if (explaining) {
                fun explained() { explaining = false; model.settings.update { it.copy(focusExplained = true) } }
                FocusIntro(onDismiss = ::explained, onTry = { explained(); tab(Tab.START) })
            }
            if (adding) AddSheet(model, draft, { draft = it }) { adding = false }
            editing?.let { t -> key(t) { TaskSheet(model, t, ::complete) { editing = null } } }
        }
    }
}

/** How long “Done” stays before the next task moves up; a tap on “Continue” is faster. */
const val PAUSE_MS = 1_800L

/** A swipe to the side changes the tab, unless something below the finger uses it itself. */
private fun Modifier.tabSwipe(on: Boolean, onSwipe: (Int) -> Unit): Modifier = if (!on) this else pointerInput(Unit) {
    val far = 70.dp.toPx()
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        if (down.position.x < 24.dp.toPx() || down.position.x > size.width - 24.dp.toPx()) return@awaitEachGesture   // Android's own back gesture
        while (true) {
            val e = awaitPointerEvent()
            val change = e.changes.singleOrNull() ?: return@awaitEachGesture
            if (change.isConsumed) return@awaitEachGesture
            if (!change.pressed) {
                val d = change.position - down.position
                if (abs(d.x) > far && abs(d.x) > 2 * abs(d.y)) onSwipe(if (d.x < 0) 1 else -1)
                return@awaitEachGesture
            }
        }
    }
}

/** Local day as yyyy-mm-dd, like today() in the web app. */
fun dayOf(ms: Long): String = Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).toLocalDate().toString()

/** Current time, updated every 250 ms while something is counting down, otherwise now and then for the due dates. */
@Composable
fun clockTicker(model: MonoModel, active: Boolean, refresh: Int = 0): Long {
    var now by remember { mutableLongStateOf(model.clock.now()) }
    LaunchedEffect(active, refresh) {
        while (true) {
            now = model.clock.now()
            delay(if (active) 250 else 30_000)
        }
    }
    return now
}

fun colRes(c: BoardColumn) = when (c) {
    BoardColumn.NOW -> R.string.now
    BoardColumn.NEXT -> R.string.backlog
    BoardColumn.SOMEDAY -> R.string.later
}

/** The device lock: only the task, progress and minutes, black and dimmed; “+ New task” still works. */
@Composable
fun LockView(model: MonoModel, now: Long, until: Long, onAdd: () -> Unit) {
    val state by model.state.collectAsStateWithLifecycle()
    val left = (until - now).coerceAtLeast(0)
    val phase = FocusTimer.phaseMs(state).coerceAtLeast(1)
    Column(
        Modifier.fillMaxSize().background(Color.Black).safeDrawingPadding().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
    ) {
        Text(
            state.focus.orEmpty(), color = Color(0xFFE8E8E8), fontSize = 30.sp, fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center, lineHeight = 36.sp,
        )
        Spacer(Modifier.height(28.dp))
        LinearProgressIndicator(
            progress = { (1f - left.toFloat() / phase).coerceIn(0f, 1f) },
            color = Color(0xFF9A9A9A), trackColor = Color(0xFF262626),
            modifier = Modifier.fillMaxWidth(0.7f).height(3.dp),
        )
        Spacer(Modifier.height(16.dp))
        val minutes = ((left + 59_999) / 60_000).toInt()
        Text(
            stringResource(R.string.locked_left, minutes), color = Color(0xFF8A8A8A), fontSize = 16.sp,
            modifier = Modifier.semantics { contentDescription = "$minutes min" },
        )
        Spacer(Modifier.height(48.dp))
        TextButton(onClick = onAdd) { Text("+ " + stringResource(R.string.new_task), color = Color(0xFFBDBDBD)) }
    }
}

/** Locking asks twice: what it means, then a last confirmation with the length, so nobody locks by accident (same as the web app). */
@Composable
fun LinkAskDialog(ask: LinkAsk, onDismiss: () -> Unit, onGo: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(ask.title) },
        text = { Text(ask.body) },
        confirmButton = { Button(onClick = onGo) { Text(ask.go) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}

@Composable
fun ConfirmLockDialog(minutes: Int, onDismiss: () -> Unit, onLock: () -> Unit) {
    var sure by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (sure) R.string.lock_ask2_title else R.string.lock_ask_title)) },
        text = { Text(if (sure) stringResource(R.string.lock_ask2_body, minutes) else stringResource(R.string.lock_ask_body, minutes)) },
        confirmButton = {
            Button(onClick = { if (sure) onLock() else sure = true }) {
                Text(if (sure) stringResource(R.string.lock_go2, minutes) else stringResource(R.string.lock_go))
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } },
    )
}
