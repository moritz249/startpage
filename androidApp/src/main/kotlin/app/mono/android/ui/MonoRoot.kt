package app.mono.android.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.mono.android.MonoModel
import app.mono.android.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import mono.ActionResult
import mono.MonoEvent
import mono.board.Board
import mono.model.Column as BoardColumn
import mono.model.TimerMode
import mono.timer.FocusTimer
import java.time.Instant
import java.time.ZoneId

enum class Screen { FOCUS, BOARD, DONE, SETTINGS, SYNC, HELP, MOVE }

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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonoRoot(model: MonoModel, host: AppHost, startScreen: Screen = Screen.FOCUS) {
    val state by model.state.collectAsStateWithLifecycle()
    val prefs by model.prefs.collectAsStateWithLifecycle()
    val lockedUntil by model.lock.lockedUntil.collectAsStateWithLifecycle()
    val stack = remember { mutableStateListOf(startScreen) }
    val screen = stack.last()
    fun go(s: Screen) { stack.add(s) }
    fun back() { if (stack.size > 1) stack.removeAt(stack.lastIndex) }
    // Tabs as in the web app on a phone; Board and Settings sit on top of Start, so Back returns there
    var boardHint by remember { mutableStateOf<String?>(null) }   // why the board opened by itself
    fun tab(t: Tab) {
        boardHint = null
        stack.clear()
        stack.add(Screen.FOCUS)
        when (t) {
            Tab.START -> Unit
            Tab.BOARD -> stack.add(Screen.BOARD)
            Tab.SETTINGS -> stack.add(Screen.SETTINGS)
        }
    }

    var addFor by remember { mutableStateOf<AddTarget?>(null) }
    var pauseUntil by remember { mutableLongStateOf(0L) }   // short pause after completing the focus, this device only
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
    var linkAsk by remember { mutableStateOf<LinkAsk?>(null) }
    LaunchedEffect(host) { host.linkAsks.collect { linkAsk = it } }
    linkAsk?.let { a -> LinkAskDialog(a, onDismiss = { linkAsk = null }, onGo = { linkAsk = null; a.onGo() }) }
    LaunchedEffect(model) {   // sync ended by another device: this one removed, or the data deleted
        model.controller.events.collect {
            if (it == MonoEvent.SignedOut) notify.show(ctx.getString(R.string.dev_out), null)
            if (it == MonoEvent.SyncDeleted) notify.show(ctx.getString(R.string.sync_gone), null)
        }
    }

    val now = clockTicker(model, state.timer.running || pauseUntil > 0 || lockedUntil > 0)
    val locked = lockedUntil > now

    // Calm view: only on the home screen with a task; by itself after 30 s of focus without a touch
    val calm = remember { Calm() }
    val onStage = !locked && screen == Screen.FOCUS && state.focus != null && state.doneText == null && pauseUntil <= now && addFor == null
    val focusing = onStage && prefs.timerOn && state.timer.running && state.timer.mode == TimerMode.FOCUS
    LaunchedEffect(onStage, focusing) { calm.sync(onStage, focusing) }
    LaunchedEffect(focusing, calm.off, calm.on, calm.touches) {
        if (!focusing || calm.off || calm.on) return@LaunchedEffect
        delay(Calm.AUTO_MS)
        calm.auto()
    }

    // Keep the screen on while the timer runs (setting “awake”, on by default)
    val view = LocalView.current
    val awake = prefs.awake && prefs.timerOn && state.timer.running
    DisposableEffect(view, awake) {
        view.keepScreenOn = awake
        onDispose { view.keepScreenOn = false }
    }

    // A new day: open the board for tidying up, if there is something in Next (checkNewDay)
    var resumed by remember { mutableIntStateOf(0) }
    LifecycleResumeEffect(Unit) { resumed++; onPauseOrDispose {} }
    val today = remember(resumed, now / 60_000) { dayOf(model.clock.now()) }
    LaunchedEffect(today, locked) {
        if (locked || prefs.lastDay == today) return@LaunchedEffect
        val isNewDay = prefs.lastDay != null
        model.settings.update { it.copy(lastDay = today) }
        if (isNewDay && model.state.value.backlog.isNotEmpty()) {
            tab(Tab.BOARD)
            boardHint = ctx.getString(R.string.new_day)
        }
    }

    CompositionLocalProvider(LocalNotify provides notify) {
        MonoTheme(prefs.theme, prefs.tile, prefs.style, forceDark = locked) {
            val c = LocalMono.current
            Scaffold(
                modifier = Modifier.calmWatch(calm) { focusing },
                snackbarHost = { SnackbarHost(snack) },
                bottomBar = {
                    val chrome by animateFloatAsState(if (calm.on) 0f else 1f, tween(if (calm.on) 1600 else 900), label = "calmTabs")
                    if (!locked) Box(Modifier.alpha(chrome)) { TabBar(
                        when (screen) {
                            Screen.FOCUS -> Tab.START
                            Screen.BOARD, Screen.DONE -> Tab.BOARD
                            Screen.SETTINGS, Screen.SYNC, Screen.HELP, Screen.MOVE -> Tab.SETTINGS
                        },
                        ::tab,
                    ) }
                },
                containerColor = c.bg,
                contentColor = c.fg,
            ) { pad ->
                Box(Modifier.fillMaxSize().background(c.bg).padding(pad)) {
                    if (locked) {
                        BackHandler(true) {}
                        LockView(model, now, lockedUntil, onAdd = { addFor = AddTarget(null) })
                    } else {
                        BackHandler(stack.size > 1) { back() }
                        when (screen) {
                            Screen.FOCUS -> FocusScreen(
                                model, state, prefs, now,
                                pausing = pauseUntil > now,
                                pauseLeft = (pauseUntil - now).coerceAtLeast(0),
                                onComplete = {
                                    val done = model.completeFocus()
                                    if (done != null) {
                                        pauseUntil = model.clock.now() + PAUSE_MS
                                        notify.show(ctx.getString(R.string.completed, done)) { pauseUntil = 0; model.controller.undo() }
                                    }
                                },
                                onEndPause = { pauseUntil = 0; model.endPause() },
                                onAdd = { addFor = AddTarget(null) },
                                onOpen = ::go,
                                calm = calm,
                            )
                            Screen.BOARD -> BoardScreen(model, state, prefs, now, onDone = { go(Screen.DONE) }, onAdd = { addFor = AddTarget(it) }, hint = boardHint)
                            Screen.DONE -> DoneScreen(model, state, now, onBack = ::back)
                            Screen.SETTINGS -> SettingsScreen(
                                model, host, prefs, onSync = { go(Screen.SYNC) }, onHelp = { go(Screen.HELP) }, onMove = { go(Screen.MOVE) },
                            )
                            Screen.SYNC -> SyncScreen(model, host, onBack = ::back)
                            Screen.HELP -> HelpScreen(state, onBack = ::back)
                            Screen.MOVE -> MoveScreen(model, host, onBack = ::back, onSync = { back(); go(Screen.SYNC) })
                        }
                    }
                }
            }
            addFor?.let { t -> AddSheet(model, t, onDismiss = { addFor = null }) }
        }
    }
    // the pause runs out by itself
    LaunchedEffect(pauseUntil) {
        if (pauseUntil == 0L) return@LaunchedEffect
        delay((pauseUntil - model.clock.now()).coerceAtLeast(0))
        if (pauseUntil != 0L) { pauseUntil = 0; model.endPause() }
    }
    // a done task from another device, or the pause was undone: no local pause
    LaunchedEffect(state.doneText) { if (state.doneText == null) pauseUntil = 0 }
}

const val PAUSE_MS = 5_000L

/** Local day as yyyy-mm-dd, like today() in the web app. */
fun dayOf(ms: Long): String = Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).toLocalDate().toString()

/** Current time, updated every 250 ms while something is counting down. */
@Composable
fun clockTicker(model: MonoModel, active: Boolean): Long {
    var now by remember { mutableLongStateOf(model.clock.now()) }
    LaunchedEffect(active) {
        now = model.clock.now()
        while (active) {
            delay(250)
            now = model.clock.now()
        }
    }
    return now
}

data class AddTarget(val column: BoardColumn?)

/** New task: Enter adds and closes, “+ More” keeps the field open. Suggestions come from the Done list. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddSheet(model: MonoModel, target: AddTarget, onDismiss: () -> Unit) {
    @Suppress("DEPRECATION") val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var text by remember { mutableStateOf("") }
    var hint by remember { mutableStateOf("") }
    val focus = remember { FocusRequester() }
    val state by model.state.collectAsStateWithLifecycle()
    val ctx = LocalContext.current
    fun submit(v: String, more: Boolean) {
        val t = Board.cleanText(v)
        if (t.isEmpty()) { if (!more) onDismiss(); return }
        val becomesFocus = target.column == BoardColumn.NOW || (target.column == null && state.now.isEmpty())
        when (val r = model.add(t, target.column)) {
            is ActionResult.Duplicate -> hint = ctx.getString(R.string.dup, t, ctx.getString(colRes(r.column)))
            ActionResult.Invalid -> Unit
            ActionResult.Ok -> {
                if (more) {
                    text = ""
                    hint = ctx.getString(if (becomesFocus) R.string.added_focus else R.string.added_backlog, t)
                } else onDismiss()
            }
        }
    }
    val c = LocalMono.current
    ModalBottomSheet(
        onDismissRequest = onDismiss, sheetState = sheet, containerColor = c.panel,
        shape = RoundedCornerShape(topStart = maxOf(c.rCard, 4).dp, topEnd = maxOf(c.rCard, 4).dp),
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 16.dp).imePadding()) {
            Text(
                target.column?.let { columnName(it) } ?: stringResource(R.string.new_task),
                fontWeight = FontWeight.SemiBold, fontSize = 20.sp, fontFamily = c.displayFont,
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = text,
                onValueChange = { text = it; hint = "" },
                placeholder = { Text(stringResource(R.string.add_ph)) },
                singleLine = true,
                shape = c.buttonShape,
                colors = monoFieldColors(),
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { submit(text, false) }),
                modifier = Modifier.fillMaxWidth().focusRequester(focus),
            )
            if (hint.isNotEmpty()) Text(hint, color = LocalMono.current.muted, fontSize = 14.sp, modifier = Modifier.padding(top = 6.dp))
            val sugg = Board.suggestions(state, text)
            if (sugg.isNotEmpty()) {
                Text(stringResource(R.string.known_tasks), color = LocalMono.current.muted, fontSize = 12.sp, modifier = Modifier.padding(top = 12.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    sugg.forEach { s -> SuggestionChip(onClick = { submit(s, false) }, label = { Text(s, maxLines = 1) }) }
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MonoButton(stringResource(R.string.add_more), { submit(text, true) }, Kind.NEUTRAL, Modifier.weight(1f))
                MonoButton(stringResource(R.string.add), { submit(text, false) }, Kind.STEP, Modifier.weight(1f))
            }
        }
    }
    LaunchedEffect(Unit) { focus.requestFocus() }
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
