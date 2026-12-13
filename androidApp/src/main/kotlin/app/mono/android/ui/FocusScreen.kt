package app.mono.android.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import app.mono.android.MonoModel
import app.mono.android.Prefs
import app.mono.android.R
import mono.Action
import mono.ActionResult
import mono.board.Board
import mono.model.MonoState
import mono.model.TimerMode
import mono.timer.FocusTimer

@Composable
fun FocusScreen(
    model: MonoModel, state: MonoState, prefs: Prefs, now: Long,
    pausing: Boolean, pauseLeft: Long,
    onComplete: () -> Unit, onEndPause: () -> Unit, onAdd: () -> Unit, onOpen: (Screen) -> Unit,
    calm: Calm = remember { Calm() },
) {
    val c = LocalMono.current
    val ctx = LocalContext.current
    val notify = LocalNotify.current
    var rename by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf(false) }
    var askLock by remember { mutableStateOf(false) }
    var sizeOpen by remember { mutableStateOf(false) }
    // calm view: everything but the task fades out slowly and comes back a little faster (#zen, #zenBack)
    val chrome by animateFloatAsState(if (calm.on) 0f else 1f, tween(if (calm.on) 1600 else 900), label = "calm")
    val focus = state.focus
    val showTask = focus != null && state.doneText == null && !pausing

    // The next step, as updateStep() in the web app: exactly one thing is coloured
    val t = state.timer
    val hasMore = state.backlog.isNotEmpty() || state.later.isNotEmpty()
    val step = when {
        pausing -> null
        state.doneText != null -> Step.NEXT
        focus == null -> if (hasMore) Step.NEXT else Step.ADD
        prefs.timerOn -> if (t.running) (if (t.mode == TimerMode.FOCUS) Step.DONE else null) else Step.TIMER
        else -> Step.DONE
    }

    val focusing = showTask && prefs.timerOn && t.running && t.mode == TimerMode.FOCUS
    Column(Modifier.fillMaxSize()) {
        // Top right: calm view and task size (#zenBtn, #sizeBtn); dimmed while the focus runs
        Row(
            Modifier.fillMaxWidth().padding(top = 6.dp, end = 8.dp).height(48.dp).alpha(chrome * if (focusing) .28f else 1f),
            horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically,
        ) {
            if (showTask) {
                MonoIconButton(MonoIcons.Zen, stringResource(R.string.zen_title), { sizeOpen = false; calm.turnOn() })
                Box {
                    val sizeLabel = stringResource(R.string.task_size)
                    TextButton(
                        onClick = { sizeOpen = !sizeOpen },
                        modifier = Modifier.size(48.dp).semantics { contentDescription = sizeLabel },
                        contentPadding = PaddingValues(0.dp),
                    ) {
                        Text("A", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = c.muted)
                        Text("A", fontSize = 19.sp, fontWeight = FontWeight.SemiBold, color = c.muted)
                    }
                    SizePop(sizeOpen, prefs.taskScale, onDismiss = { sizeOpen = false }) { v -> model.settings.update { it.copy(taskScale = v) } }
                }
            }
        }
        Column(
            Modifier.weight(1f).fillMaxWidth()
                .pinchToScale({ model.prefs.value.taskScale }) { v, done ->
                    if (showTask) {
                        model.settings.update { it.copy(taskScale = v) }
                        if (done) notify.show(ctx.getString(R.string.size_toast, v), null)
                    }
                }
                .verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
        ) {
            when {
                pausing -> {   // just completed: short pause, then the next one moves up
                    Text("✓", fontSize = 40.sp, color = c.muted)
                    Text(
                        stringResource(R.string.done_pause, state.doneText.orEmpty()), fontSize = 22.sp, color = c.muted,
                        textAlign = TextAlign.Center, modifier = Modifier.padding(top = 8.dp),
                    )
                    Spacer(Modifier.height(20.dp))
                    LinearProgressIndicator(
                        progress = { 1f - pauseLeft.toFloat() / PAUSE_MS }, color = c.muted, trackColor = c.line,
                        modifier = Modifier.widthIn(max = 220.dp).fillMaxWidth().height(2.dp),
                    )
                    Spacer(Modifier.height(36.dp))
                    MonoButton(stringResource(R.string.pause_continue), onEndPause, Kind.NEUTRAL)
                }
                state.doneText != null -> {   // completed on another device, or the pause ended elsewhere
                    Text(stringResource(R.string.done_pause, state.doneText.orEmpty()), fontSize = 22.sp, color = c.muted, textAlign = TextAlign.Center)
                }
                focus == null -> Text(stringResource(R.string.nothing_now), fontSize = 22.sp, color = c.muted, textAlign = TextAlign.Center)
                else -> {
                    if (prefs.timerOn) {
                        Box(Modifier.alpha(chrome)) {
                            TimerRow(model, state, now, startIsStep = step == Step.TIMER, onStart = { if (model.startNeedsConfirm()) askLock = true else model.start() })
                        }
                        Spacer(Modifier.height(28.dp))
                    }
                    val color = state.colors[focus]
                    if (color != null) Box(Modifier.padding(bottom = 14.dp).size(10.dp).background(color.color(), CircleShape))
                    TaskText(
                        focus, prefs.taskScale,
                        Modifier.onGloballyPositioned(calm::taskPlaced)
                            .clickable(role = Role.Button, onClickLabel = stringResource(R.string.rename)) { rename = true },
                    )
                    // progress line: only during focus, once started
                    val started = t.running || (t.left != null && t.left!! < FocusTimer.phaseMs(state))
                    if (prefs.timerOn && t.mode == TimerMode.FOCUS && started) {
                        val p = 1f - FocusTimer.remaining(state, now).toFloat() / FocusTimer.phaseMs(state)
                        LinearProgressIndicator(
                            progress = { p.coerceIn(0f, 1f) }, color = c.fg, trackColor = c.line,
                            modifier = Modifier.padding(top = 16.dp).widthIn(max = 260.dp).fillMaxWidth().height(2.dp).alpha(chrome),
                        )
                    }
                    val n = state.notes[focus]
                    TextButton(onClick = { note = true }, modifier = Modifier.padding(top = 8.dp).alpha(chrome)) {
                        Text(n ?: stringResource(R.string.note_add), color = c.muted, fontSize = 15.sp, textAlign = TextAlign.Center, maxLines = 8)
                    }
                }
            }
            // Done / next, and adding: centred under the task like the web app (#actions)
            if (!pausing) Column(Modifier.alpha(chrome), horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(24.dp))
                when {
                    showTask -> MonoButton(
                        stringResource(R.string.done_btn), onComplete, if (step == Step.DONE) Kind.STEP else Kind.SOFT,
                        Modifier.widthIn(min = 220.dp), icon = MonoIcons.Check, emoji = "✅", big = true,
                    )
                    state.doneText != null || hasMore -> MonoButton(
                        stringResource(R.string.next_task), { model.nextTask() }, Kind.STEP, Modifier.widthIn(min = 220.dp), big = true,
                    )
                }
                Spacer(Modifier.height(10.dp))
                MonoButton(
                    "+ " + stringResource(R.string.new_task), onAdd, if (step == Step.ADD) Kind.STEP else Kind.NEUTRAL,
                    big = step == Step.ADD, emoji = "➕",
                )
            }
        }

        // Up next, bottom centre (#upNext)
        val after = if (state.doneText != null) state.now.firstOrNull() else state.now.getOrNull(1) ?: state.backlog.firstOrNull()
        if (after != null && !pausing) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 12.dp, top = 8.dp).alpha(chrome),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SmallCaps(stringResource(R.string.up_next), lerp(c.muted, c.fg, .2f), size = 11)
                Text(after, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp))
            }
        }
    }

    if (rename && focus != null) TextDialog(stringResource(R.string.rename), focus, onDismiss = { rename = false }, onSave = { v ->
        when (val r = model.dispatch(Action.Rename(focus, v))) {
            is ActionResult.Duplicate -> notify.show(ctx.getString(R.string.dup, Board.cleanText(v), ctx.getString(colRes(r.column))), null)
            else -> rename = false
        }
    })
    if (note && focus != null) TextDialog(
        focus, state.notes[focus].orEmpty(), onDismiss = { note = false },
        onSave = { model.dispatch(Action.SetNote(focus, it)); note = false },
        placeholder = stringResource(R.string.note_ph), singleLine = false, maxLength = Board.NOTE_MAX,
    )
    if (askLock) ConfirmLockDialog(
        minutes = ((FocusTimer.remaining(state, now) + 59_999) / 60_000).toInt(),
        onDismiss = { askLock = false }, onLock = { askLock = false; model.start(lockDevice = true) },
    )
}

private enum class Step { TIMER, DONE, NEXT, ADD }

/** The task in the theme's display font: large, centred, balanced like #task. */
@Composable
fun TaskText(text: String, scale: Int, modifier: Modifier = Modifier) {
    val c = LocalMono.current
    val size = (if (c.display == "InstrumentSerif") 50 else 44) * scale / 100f
    Text(
        if (c.taskUpper) text.uppercase() else text,
        fontFamily = c.displayFont, fontWeight = c.displayWeight,
        fontSize = size.sp, lineHeight = (size * 1.1f).sp, letterSpacing = c.taskSpacing.em,
        textAlign = TextAlign.Center, style = LocalTextStyle.current.copy(lineBreak = LineBreak.Heading),
        modifier = modifier.semantics { heading() },
    )
}

/** The timer pill (#timer): mode, remaining time, start/pause in the step colour; skip and reset beside it. */
@Composable
fun TimerRow(model: MonoModel, state: MonoState, now: Long, startIsStep: Boolean, onStart: () -> Unit) {
    val c = LocalMono.current
    val t = state.timer
    val focus = t.mode == TimerMode.FOCUS
    val fresh = !t.running && (t.left == null || t.left!! >= FocusTimer.phaseMs(state))
    val shape = c.timerShape
    var edit by remember { mutableStateOf(false) }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Row(
            Modifier.clip(shape).background(c.timer, shape)
                .then(if (c.timerBorder != null) Modifier.border(1.dp, c.timerBorder, shape) else Modifier)
                .padding(start = if (c.timer.alpha == 0f) 0.dp else 16.dp, end = 5.dp, top = 5.dp, bottom = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SmallCaps(stringResource(if (focus) R.string.focus else R.string.break_mode), c.muted)
            Spacer(Modifier.size(10.dp))
            Box {   // tap the time → change the durations (#tTime, #tEdit)
                Text(
                    fmtTime(FocusTimer.remaining(state, now)), fontSize = if (c.timerMono) 17.sp else 19.sp, fontFamily = c.timeFont,
                    color = if (t.running) c.fg else c.muted, style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum"),
                    modifier = Modifier.clip(c.smallShape)
                        .clickable(role = Role.Button, onClickLabel = stringResource(R.string.t_edit_title)) { edit = !edit }
                        .padding(horizontal = 4.dp, vertical = 8.dp),
                )
                TimerEdit(
                    edit, state.focusMin, state.breakMin, onDismiss = { edit = false },
                    onFocus = { model.dispatch(Action.SetDuration(TimerMode.FOCUS, it)) },
                    onBreak = { model.dispatch(Action.SetDuration(TimerMode.BREAK, it)) },
                )
            }
            Spacer(Modifier.size(10.dp))
            val label = stringResource(
                when {
                    t.running -> R.string.hold
                    !fresh -> R.string.resume
                    focus -> R.string.start_focus
                    else -> R.string.start_break
                },
            )
            StepIconButton(
                if (t.running) MonoIcons.Pause else MonoIcons.Play, label,
                { if (t.running) model.hold() else onStart() }, step = startIsStep, size = 38,
            )
        }
        if (t.running) MonoIconButton(MonoIcons.Skip, stringResource(if (focus) R.string.skip_focus else R.string.skip_break), { model.skip() })
        if (!(fresh && focus)) MonoIconButton(MonoIcons.Reset, stringResource(R.string.reset_timer), { model.reset() })
    }
}
