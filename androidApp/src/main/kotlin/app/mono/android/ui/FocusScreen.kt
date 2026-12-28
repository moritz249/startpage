package app.mono.android.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import app.mono.android.Day
import app.mono.android.MonoModel
import app.mono.android.Prefs
import app.mono.android.R
import mono.Action
import mono.model.MonoState
import mono.model.TimerMode
import mono.timer.FocusTimer

/**
 * Start: one task, large in the middle, below it the time if the timer is on, and at the bottom “Done” with + next to it. After half
 * a minute of focus (or a double tap) everything but the task steps back; a tap brings it back.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FocusScreen(
    model: MonoModel, state: MonoState, prefs: Prefs, now: Long,
    onComplete: () -> Unit, onEndPause: () -> Unit, onAdd: () -> Unit, onEdit: (String) -> Unit, onBoard: () -> Unit,
    calm: Calm = remember { Calm() },
) {
    val c = LocalMono.current
    val ctx = LocalContext.current
    val notify = LocalNotify.current
    var askLock by remember { mutableStateOf(false) }
    var choosing by remember { mutableStateOf(false) }   // the minutes
    // calm view: everything but the task fades out slowly and comes back a little faster (#zen, #zenBack)
    val chrome by animateFloatAsState(if (calm.on) 0f else 1f, tween(if (calm.on) 1600 else 900), label = "calm")
    val focus = state.focus
    val done = state.doneText
    val timerReady = prefs.timerOn && focus != null && done == null
    val side = if (prefs.alignLeft) Alignment.Start else Alignment.CenterHorizontally
    fun quiet() { if (focus != null && done == null) calm.turnOn() }

    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp).padding(bottom = 12.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 12.dp).alpha(chrome), verticalAlignment = Alignment.CenterVertically) {
            val next = if (focus != null && done == null) state.now.getOrNull(1) ?: state.backlog.firstOrNull() else null
            if (prefs.upNext && next != null) UpNextRow(next, Modifier.weight(1f), onBoard) else Spacer(Modifier.weight(1f))
            Spacer(Modifier.size(8.dp))
            StartMenu(model, state, prefs, onComplete, onChoose = { choosing = true }, onCalm = ::quiet, canCalm = focus != null && done == null)
        }
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            Column(
                Modifier.fillMaxWidth()
                    .pinchToScale({ model.prefs.value.taskScale }) { v, end ->
                        if (focus != null) {
                            model.settings.update { it.copy(taskScale = v) }
                            if (end) notify.show(ctx.getString(R.string.size_toast, v), null)
                        }
                    }
                    .pointerInput(focus, done) { detectTapGestures(onDoubleTap = { quiet() }) }
                    .verticalScroll(rememberScrollState()).heightIn(min = maxHeight).padding(vertical = 16.dp),
                horizontalAlignment = side, verticalArrangement = Arrangement.Center,
            ) {
                when {
                    done != null -> {   // just completed: a short pause, then the next one moves up
                        val label = stringResource(R.string.done_pause, done)
                        Column(Modifier.semantics(mergeDescendants = true) { contentDescription = label }, horizontalAlignment = side) {
                            Box(Modifier.size(44.dp).background(c.muted, CircleShape), contentAlignment = Alignment.Center) { Icon(MonoIcons.Check, null, tint = c.bg, modifier = Modifier.size(26.dp)) }
                            TaskText(done, prefs.taskScale, Modifier.padding(top = 16.dp), done = true, left = prefs.alignLeft)
                        }
                    }
                    focus == null -> Text(stringResource(R.string.nothing_now), fontSize = 20.sp, color = c.muted, textAlign = if (prefs.alignLeft) TextAlign.Start else TextAlign.Center)
                    else -> {
                        Column(
                            Modifier.onGloballyPositioned(calm::taskPlaced).clip(RoundedCornerShape(16.dp)).testTag("focusTask")
                                .combinedClickable(role = Role.Button, onClickLabel = stringResource(R.string.edit_task), onDoubleClick = ::quiet) { onEdit(focus) },
                            horizontalAlignment = side, verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            val color = state.colors[focus]?.color()
                            val icon = model.icon(focus)?.takeIf { c.icons != IconMode.OFF && IconSet.has(it) }
                            if (icon != null) TaskIcon(icon, color ?: c.fg, (40 * prefs.taskScale / 100).dp)
                            else if (color != null) Box(Modifier.size(44.dp, 6.dp).background(color, CircleShape))
                            TaskText(focus, prefs.taskScale, left = prefs.alignLeft)
                            val due = model.due(focus)
                            if (prefs.startDue && due != null) Box(Modifier.alpha(chrome)) { DueLabel(due, now, 15) }
                        }
                        if (timerReady) Box(Modifier.padding(top = 20.dp).alpha(chrome)) {
                            TimerCapsule(model, state, now, choosing, { choosing = it }) { if (model.startNeedsConfirm()) askLock = true else model.start() }
                        }
                        val note = state.notes[focus]
                        if (prefs.startNote && note != null) Box(Modifier.padding(top = 12.dp).alpha(chrome)) {
                            StartNote(note, prefs.noteFolded, centered = !prefs.alignLeft) { v -> model.settings.update { it.copy(noteFolded = v) } }
                        }
                    }
                }
            }
        }
        TourStep.of(prefs, state)?.let { step ->
            Box(Modifier.alpha(chrome)) {
                TourBubble(step, onGo = {
                    when (step) { TourStep.ADD -> onAdd(); TourStep.PULL -> { model.pullNext() }; TourStep.BOARD -> onBoard() }
                }, onSkip = { model.settings.update { it.copy(tour = Prefs.TOUR_OVER) } })
            }
        }
        // Always one row, with the next step as the large button and + next to it
        Row(Modifier.fillMaxWidth().alpha(chrome), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            val next = state.backlog.firstOrNull() ?: state.later.firstOrNull()
            when {
                done != null -> MonoButton(stringResource(R.string.pause_continue), onEndPause, Kind.STEP, Modifier.weight(1f), big = true)
                focus == null && next == null -> MonoButton(stringResource(R.string.new_task), onAdd, Kind.STEP, Modifier.weight(1f), icon = if (c.shapes) MonoIcons.ShapeNew else MonoIcons.Plus, emoji = "➕", big = true)
                else -> {
                    if (focus == null) MonoButton(stringResource(R.string.continue_with, next.orEmpty()), { model.pullNext() }, Kind.STEP, Modifier.weight(1f), big = true)
                    else if (prefs.startDone) MonoButton(stringResource(R.string.done_btn), onComplete, Kind.STEP, Modifier.weight(1f), icon = if (c.shapes) MonoIcons.ShapeDone else MonoIcons.Check, emoji = "✅", big = true)
                    else Spacer(Modifier.weight(1f))
                    RoundButton(if (c.shapes) MonoIcons.ShapeNew else MonoIcons.Plus, stringResource(R.string.new_task), onAdd, size = (56 * prefs.buttonScale / 100).coerceAtLeast(48))
                }
            }
        }
    }
    if (askLock) ConfirmLockDialog(
        minutes = ((FocusTimer.remaining(state, now) + 59_999) / 60_000).toInt(),
        onDismiss = { askLock = false }, onLock = { askLock = false; model.start(lockDevice = true) },
    )
}

/** What comes after the current task; opens the board. */
@Composable
private fun UpNextRow(next: String, modifier: Modifier, onClick: () -> Unit) {
    val c = LocalMono.current
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier.heightIn(min = 48.dp).clip(shape).background(c.panel).border(1.dp, c.line, shape)
            .clickable(role = Role.Button, onClickLabel = stringResource(R.string.board), onClick = onClick).padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(R.string.up_next), color = c.muted, fontSize = 14.sp, maxLines = 1)
        Text(next, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f).padding(start = 10.dp))
        Icon(MonoIcons.Chevron, null, tint = c.muted, modifier = Modifier.size(16.dp))
    }
}

/** ⋯ at the top: what Start shows, and what the timer can do. */
@Composable
private fun StartMenu(model: MonoModel, state: MonoState, prefs: Prefs, onComplete: () -> Unit, onChoose: () -> Unit, onCalm: () -> Unit, canCalm: Boolean) {
    val c = LocalMono.current
    var size by remember { mutableStateOf(false) }
    Box {
        MoreMenu(stringResource(R.string.options), Modifier.background(c.panel, CircleShape).border(1.dp, c.line, CircleShape)) { close ->
            if (!prefs.startDone && canCalm) MenuItem(stringResource(R.string.done_btn), MonoIcons.Check) { close(); onComplete() }
            if (prefs.timerOn && canCalm) {
                MenuItem(stringResource(R.string.duration_is, state.focusMin), MonoIcons.Play) { close(); onChoose() }
                TimerItems(model, state, close)
            }
            if (canCalm) {
                MenuItem(stringResource(R.string.zen_title), MonoIcons.Zen) { close(); onCalm() }
                MenuItem(stringResource(R.string.task_size), MonoIcons.Zoom) { close(); size = true }
            }
            HorizontalDivider(color = c.line)
            FocusOptions(prefs) { title, on, change -> MenuCheck(title, on) { v -> model.settings.update { it.change(v) } } }
        }
        SizePop(size, prefs.taskScale, onDismiss = { size = false }) { v -> model.settings.update { it.copy(taskScale = v) } }
    }
}

/** What Start shows around the one task: in its menu ⋯ and in the settings. */
@Composable
fun FocusOptions(prefs: Prefs, row: OptionRow) {
    row(stringResource(R.string.timer_on), prefs.timerOn) { copy(timerOn = it) }
    row(stringResource(R.string.opt_done), prefs.startDone) { copy(startDone = it) }
    row(stringResource(R.string.opt_note), prefs.startNote) { copy(startNote = it) }
    row(stringResource(R.string.opt_due), prefs.startDue) { copy(startDue = it) }
    row(stringResource(R.string.opt_next), prefs.upNext) { copy(upNext = it) }
}

/** Skip and reset, as far as they do something now. */
@Composable
private fun TimerItems(model: MonoModel, state: MonoState, close: () -> Unit) {
    val isBreak = state.timer.mode == TimerMode.BREAK
    if (!state.timer.running && !isBreak && isFresh(state)) return
    MenuItem(stringResource(if (isBreak) R.string.skip_break else R.string.skip_focus), MonoIcons.Skip) { close(); model.skip() }
    MenuItem(stringResource(R.string.reset_timer), MonoIcons.Reset) { close(); model.reset() }
}

private fun isFresh(s: MonoState): Boolean = !s.timer.running && (s.timer.left == null || s.timer.left!! >= FocusTimer.phaseMs(s))

/** The note can be folded away; it then stays folded for every task. */
@Composable
private fun StartNote(note: String, folded: Boolean, centered: Boolean, onFold: (Boolean) -> Unit) {
    val c = LocalMono.current
    if (folded) Row(
        Modifier.heightIn(min = 48.dp).clip(CircleShape).clickable(role = Role.Button, onClickLabel = stringResource(R.string.note_show)) { onFold(false) }.padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(MonoIcons.Note, null, tint = c.muted, modifier = Modifier.padding(end = 8.dp).size(16.dp))
        Text(stringResource(R.string.note), color = c.muted, fontSize = 14.sp)
    } else Row(verticalAlignment = Alignment.Top) {
        NoteText(note, Modifier.weight(1f, fill = false).padding(vertical = 12.dp), centered = centered)
        MonoIconButton(MonoIcons.Close, stringResource(R.string.note_hide), { onFold(true) }, tint = c.muted, size = 16)
    }
}

/** The task in the theme's display font: large, centred, balanced like #task. */
@Composable
fun TaskText(text: String, scale: Int, modifier: Modifier = Modifier, done: Boolean = false, left: Boolean = false) {
    val c = LocalMono.current
    val size = (if (c.display == "InstrumentSerif") 50 else 44) * scale / 100f
    Text(
        if (c.taskUpper) text.uppercase() else text,
        fontFamily = c.displayFont, fontWeight = c.displayWeight,
        fontSize = size.sp, lineHeight = (size * 1.1f).sp, letterSpacing = c.taskSpacing.em,
        textAlign = if (left) TextAlign.Start else TextAlign.Center, style = LocalTextStyle.current.copy(lineBreak = LineBreak.Heading),
        color = if (done) c.muted else c.fg, textDecoration = if (done) TextDecoration.LineThrough else null,
        modifier = modifier.semantics { heading() },
    )
}

/** The time below the task: a tap starts, pauses or resumes. Held down, it offers the rest. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TimerCapsule(model: MonoModel, state: MonoState, now: Long, choosing: Boolean, onChoosing: (Boolean) -> Unit, onStart: () -> Unit) {
    val t = state.timer
    val isBreak = t.mode == TimerMode.BREAK
    var menu by remember { mutableStateOf(false) }
    val label = stringResource(when { t.running -> R.string.hold; !isFresh(state) -> R.string.resume; isBreak -> R.string.start_break; else -> R.string.start_focus })
    val time = Day.countdown((FocusTimer.remaining(state, now) + 999) / 1000)
    Box {
        ClockCapsule(
            t.running, time, title = if (isBreak) stringResource(R.string.break_mode) else null,
            modifier = Modifier.combinedClickable(role = Role.Button, onClickLabel = label, onLongClickLabel = stringResource(R.string.t_edit_title), onLongClick = { menu = true }) {
                if (t.running) model.hold() else onStart()
            }.semantics { contentDescription = label; stateDescription = time }.testTag("timer"),
        )
        DropdownMenu(menu, { menu = false }, containerColor = LocalMono.current.panel) {
            MenuItem(stringResource(R.string.t_edit_title), MonoIcons.Play) { menu = false; onChoosing(true) }
            TimerItems(model, state) { menu = false }
        }
        TimerEdit(
            choosing, state.focusMin, state.breakMin, onDismiss = { onChoosing(false) },
            onFocus = { model.dispatch(Action.SetDuration(TimerMode.FOCUS, it)) }, onBreak = { model.dispatch(Action.SetDuration(TimerMode.BREAK, it)) },
        )
    }
}

/** A time with ▶ or ⏸ in front of it: on Start and in a running routine. */
@Composable
fun ClockCapsule(running: Boolean, time: String, modifier: Modifier = Modifier, title: String? = null, muted: Boolean = false, scale: Int = LocalPrefs.current.timerScale) {
    val c = LocalMono.current
    val fg = if (muted) c.muted else c.fg
    Row(
        Modifier.heightIn(min = (52 * scale / 100).dp.coerceAtLeast(48.dp)).clip(CircleShape).background(c.button).border(1.dp, c.line, CircleShape).then(modifier).padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(if (running) MonoIcons.Pause else MonoIcons.Play, null, tint = fg, modifier = Modifier.size((20 * scale / 100).dp))
        if (title != null) Text(title, color = fg, fontSize = (17 * scale / 100f).sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 10.dp))
        Text(time, color = fg, fontSize = (26 * scale / 100f).sp, fontWeight = FontWeight.Medium, fontFamily = c.timeFont, maxLines = 1, style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum"), modifier = Modifier.padding(start = 10.dp))
    }
}

/** An icon in a neutral circle, next to the large button or at the top. */
@Composable
fun RoundButton(icon: ImageVector, label: String, onClick: () -> Unit, size: Int = 48, enabled: Boolean = true) {
    val c = LocalMono.current
    Box(
        Modifier.size(size.dp).alpha(if (enabled) 1f else .35f).clip(CircleShape).background(c.button).border(1.dp, c.line, CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick).semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) { Icon(icon, null, tint = c.fg, modifier = Modifier.size(22.dp)) }
}
