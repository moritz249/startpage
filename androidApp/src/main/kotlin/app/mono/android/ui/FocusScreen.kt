package app.mono.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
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
) {
    val c = LocalMono.current
    val ctx = LocalContext.current
    val notify = LocalNotify.current
    var rename by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf(false) }
    var askLock by remember { mutableStateOf(false) }
    val focus = state.focus
    val showTask = focus != null && state.doneText == null && !pausing

    Column(Modifier.fillMaxSize()) {
        // Top: board, Done list, settings
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            MonoIconButton(MonoIcons.Board, stringResource(R.string.board), { onOpen(Screen.BOARD) })
            val open = state.open.size
            if (open > 0) Text("$open", color = c.muted, fontSize = 13.sp)
            Spacer(Modifier.weight(1f))
            MonoIconButton(MonoIcons.History, stringResource(R.string.done_list), { onOpen(Screen.DONE) })
            MonoIconButton(MonoIcons.Settings, stringResource(R.string.settings), { onOpen(Screen.SETTINGS) })
        }

        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 28.dp),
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
                }
                state.doneText != null -> {   // completed on another device, or the pause ended elsewhere
                    Text(stringResource(R.string.done_pause, state.doneText.orEmpty()), fontSize = 22.sp, color = c.muted, textAlign = TextAlign.Center)
                }
                focus == null -> Text(stringResource(R.string.nothing_now), fontSize = 22.sp, color = c.muted, textAlign = TextAlign.Center)
                else -> {
                    if (prefs.timerOn) TimerRow(model, state, now, onStart = { if (model.startNeedsConfirm()) askLock = true else model.start() })
                    Spacer(Modifier.height(20.dp))
                    val color = state.colors[focus]
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (color != null) Box(Modifier.padding(end = 12.dp).size(12.dp).background(color.color(), CircleShape))
                        Text(
                            focus,
                            fontSize = (34 * prefs.taskScale / 100f).sp, lineHeight = (40 * prefs.taskScale / 100f).sp,
                            fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
                            modifier = Modifier.clickable(role = Role.Button, onClickLabel = stringResource(R.string.rename)) { rename = true }
                                .semantics { heading() },
                        )
                    }
                    // progress line: only during focus, once started
                    val t = state.timer
                    val started = t.running || (t.left != null && t.left!! < FocusTimer.phaseMs(state))
                    if (prefs.timerOn && t.mode == TimerMode.FOCUS && started) {
                        val p = 1f - FocusTimer.remaining(state, now).toFloat() / FocusTimer.phaseMs(state)
                        LinearProgressIndicator(
                            progress = { p.coerceIn(0f, 1f) }, color = c.fg, trackColor = c.line,
                            modifier = Modifier.padding(top = 16.dp).widthIn(max = 260.dp).fillMaxWidth().height(2.dp),
                        )
                    }
                    val n = state.notes[focus]
                    TextButton(onClick = { note = true }, modifier = Modifier.padding(top = 12.dp)) {
                        Text(n ?: stringResource(R.string.note_add), color = c.muted, fontSize = 15.sp, textAlign = TextAlign.Start, maxLines = 8)
                    }
                    val upNext = state.now.getOrNull(1)
                    if (upNext != null) {
                        Text("${stringResource(R.string.up_next)}: $upNext", color = c.muted, fontSize = 14.sp, modifier = Modifier.padding(top = 20.dp))
                    }
                }
            }
        }

        // Bottom: the next step, and adding
        Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            when {
                pausing -> OutlinedButton(onClick = onEndPause, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                    Text(stringResource(R.string.pause_continue))
                }
                showTask -> Button(onClick = onComplete, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                    Text(stringResource(R.string.done_btn), fontSize = 17.sp)
                }
                state.doneText != null || state.backlog.isNotEmpty() || state.later.isNotEmpty() ->
                    Button(onClick = { model.nextTask() }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                        Text(stringResource(R.string.next_task), fontSize = 17.sp)
                    }
            }
            val primary = !showTask && !pausing && state.doneText == null && state.backlog.isEmpty() && state.later.isEmpty()
            if (primary) {
                Button(onClick = onAdd, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text("+ " + stringResource(R.string.new_task), fontSize = 17.sp) }
            } else {
                OutlinedButton(onClick = onAdd, modifier = Modifier.fillMaxWidth().height(52.dp), colors = ButtonDefaults.outlinedButtonColors(contentColor = c.fg)) {
                    Text("+ " + stringResource(R.string.new_task))
                }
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

/** Mode, remaining time and the controls: start/pause, skip (while running), reset (once started). */
@Composable
fun TimerRow(model: MonoModel, state: MonoState, now: Long, onStart: () -> Unit) {
    val c = LocalMono.current
    val t = state.timer
    val focus = t.mode == TimerMode.FOCUS
    val fresh = !t.running && (t.left == null || t.left!! >= FocusTimer.phaseMs(state))
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(if (focus) R.string.focus else R.string.break_mode).uppercase(),
            fontSize = 12.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.SemiBold,
            color = if (t.running) c.accentFg else c.muted,
            modifier = Modifier
                .background(if (t.running) c.accent else c.tint2, CircleShape)
                .padding(horizontal = 10.dp, vertical = 4.dp),
        )
        Spacer(Modifier.size(12.dp))
        Text(fmtTime(FocusTimer.remaining(state, now)), fontSize = 22.sp, fontWeight = FontWeight.Medium)
        Spacer(Modifier.size(4.dp))
        val label = stringResource(
            when {
                t.running -> R.string.hold
                !fresh -> R.string.resume
                focus -> R.string.start_focus
                else -> R.string.start_break
            },
        )
        MonoIconButton(if (t.running) MonoIcons.Pause else MonoIcons.Play, label, { if (t.running) model.hold() else onStart() })
        if (t.running) MonoIconButton(MonoIcons.Skip, stringResource(if (focus) R.string.skip_focus else R.string.skip_break), { model.skip() })
        if (!(fresh && focus)) MonoIconButton(MonoIcons.Reset, stringResource(R.string.reset_timer), { model.reset() })
    }
}
