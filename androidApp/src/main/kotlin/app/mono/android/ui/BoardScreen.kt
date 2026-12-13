package app.mono.android.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.mono.android.MonoModel
import app.mono.android.Prefs
import app.mono.android.R
import mono.Action
import mono.ActionResult
import mono.board.Board
import mono.model.MonoState
import mono.model.TaskColor
import mono.timer.FocusTimer
import mono.model.Column as BoardColumn

/** Now (at most 3, the first is the focus) · Next · Someday, as cards like the web app on a phone. Tap a task for its actions. */
@Composable
fun BoardScreen(model: MonoModel, state: MonoState, prefs: Prefs, now: Long, onDone: () -> Unit, onAdd: (BoardColumn?) -> Unit) {
    val c = LocalMono.current
    var tipSeen by remember { mutableStateOf(prefs.boardTip) }
    Column(Modifier.fillMaxSize()) {
        TitleRow(stringResource(R.string.board)) {
            StepIconButton(MonoIcons.Plus, stringResource(R.string.new_task), { onAdd(null) })
        }
        LazyColumn(Modifier.fillMaxSize().padding(horizontal = 14.dp)) {
            if (!tipSeen) item {
                // Tip in inverted colours (#boardTip)
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 6.dp).clip(c.cardShape).background(c.fg).padding(start = 14.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(R.string.board_tip), fontSize = 14.sp, color = c.bg, modifier = Modifier.weight(1f).padding(end = 8.dp))
                    Text(
                        stringResource(R.string.got_it), color = c.fg, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clip(c.smallShape).background(c.bg)
                            .clickable(role = Role.Button) { tipSeen = true; model.settings.update { it.copy(boardTip = true) } }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                    )
                }
            }
            for (col in BoardColumn.entries) {
                val list = state.column(col)
                val isNow = col == BoardColumn.NOW
                item(key = "h-${col.key}") {
                    Row(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 6.dp, start = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            when (col) { BoardColumn.NOW -> MonoIcons.SecNow; BoardColumn.BACKLOG -> MonoIcons.SecNext; BoardColumn.LATER -> MonoIcons.SecLater },
                            null, tint = if (isNow) c.step else c.fg, modifier = Modifier.size(15.dp),
                        )
                        Text(
                            columnName(col), fontWeight = FontWeight.Bold, fontSize = 15.sp, fontFamily = c.labelFont,
                            modifier = Modifier.padding(start = 8.dp).semantics { heading() },
                        )
                        Text(
                            if (isNow) "${list.size} / ${Board.MAX_NOW}" else if (list.isNotEmpty()) "${list.size}" else "",
                            color = c.muted, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 8.dp).weight(1f),
                        )
                        val addLabel = ctxLabel(col)
                        Box(Modifier.size(40.dp).clickable(role = Role.Button) { onAdd(col) }
                            .semantics { contentDescription = addLabel }, contentAlignment = Alignment.Center) {
                            Icon(MonoIcons.Plus, null, tint = c.muted, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                item(key = "g-${col.key}") {
                    if (list.isEmpty()) {
                        Box(
                            Modifier.fillMaxWidth().clip(c.cardShape).border(1.5.dp, c.line, c.cardShape).padding(horizontal = 16.dp, vertical = 14.dp),
                        ) {
                            Text(
                                stringResource(when (col) { BoardColumn.NOW -> R.string.empty_now; BoardColumn.BACKLOG -> R.string.empty_backlog; BoardColumn.LATER -> R.string.empty_later }),
                                color = c.muted, fontSize = 14.sp,
                            )
                        }
                    } else {
                        MonoCard(
                            fill = if (isNow) c.nowGroup else c.group,
                            border = if (isNow) BorderStroke(1.5.dp, c.nowBorder) else null,
                        ) {
                            list.forEachIndexed { i, t ->
                                if (i > 0) CardDivider(start = 56)
                                TaskRow(model, state, col, t, now)
                            }
                        }
                    }
                }
            }
            // Done list (#histBtn)
            item(key = "done") {
                Row(
                    Modifier.padding(top = 22.dp).fillMaxWidth().heightIn(min = 48.dp).clip(c.buttonShape).background(c.faint)
                        .clickable(role = Role.Button, onClick = onDone).padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(MonoIcons.Check, null, tint = c.muted, modifier = Modifier.size(16.dp))
                    Text(stringResource(R.string.done_list), fontSize = 15.sp, modifier = Modifier.padding(start = 10.dp).weight(1f))
                    if (state.history.isNotEmpty()) Text("${state.history.size}", color = c.muted, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Icon(MonoIcons.Chevron, null, tint = c.muted, modifier = Modifier.padding(start = 8.dp).size(16.dp))
                }
            }
            item { Box(Modifier.heightIn(min = 40.dp)) }
        }
    }
}

@Composable
private fun ctxLabel(col: BoardColumn) = stringResource(R.string.new_task) + " – " + columnName(col)

@Composable
private fun TaskRow(model: MonoModel, state: MonoState, col: BoardColumn, text: String, now: Long) {
    val c = LocalMono.current
    val ctx = LocalContext.current
    val notify = LocalNotify.current
    var menu by remember { mutableStateOf(false) }
    var rename by remember { mutableStateOf(false) }
    var note by remember { mutableStateOf(false) }
    val list = state.column(col)
    val i = list.indexOf(text)
    val isFocus = col == BoardColumn.NOW && i == 0
    val color = state.colors[text]
    val live = FocusTimer.spentNow(state, text, now)
    val running = state.timer.running && state.timer.task == text && state.timer.mode == mono.model.TimerMode.FOCUS
    Box {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 52.dp).clickable(role = Role.Button) { menu = true }.padding(start = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Round check box (.chk), tapping it completes the task
            Box(
                Modifier.size(44.dp).clickable(role = Role.Checkbox) {
                    model.dispatch(Action.Complete(text))
                    notify.show(ctx.getString(R.string.completed, text)) { model.controller.undo() }
                }.semantics { contentDescription = ctx.getString(R.string.complete) + ": " + text },
                contentAlignment = Alignment.Center,
            ) { Box(Modifier.size(26.dp).border(1.6.dp, c.muted, CircleShape)) }
            if (col == BoardColumn.NOW) {
                // Number badge: the focus in the step colour (.tag), the others neutral
                Text(
                    "${i + 1}", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isFocus) c.tagFg else c.muted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(start = 4.dp, end = 8.dp).clip(RoundedCornerShape(5.dp))
                        .background(if (isFocus) c.tag else c.selected).widthIn(min = 20.dp).padding(horizontal = 5.dp, vertical = 2.dp),
                )
            } else Box(Modifier.size(6.dp))
            if (color != null) Box(Modifier.padding(end = 8.dp).size(9.dp).background(color.color(), CircleShape))
            Text(
                text, fontSize = 16.sp, fontWeight = if (isFocus) FontWeight.Bold else FontWeight.Normal,
                color = if (col == BoardColumn.LATER) c.muted else c.fg,
                maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f).padding(end = 8.dp),
            )
            if (state.notes[text] != null) Icon(MonoIcons.Note, stringResource(R.string.note), tint = c.muted, modifier = Modifier.size(16.dp))
            val d = durText(live, running)
            if (d.isNotEmpty()) Text(d, color = c.muted, fontSize = 13.sp, modifier = Modifier.padding(start = 8.dp))
            Icon(MonoIcons.More, null, tint = c.muted, modifier = Modifier.padding(horizontal = 10.dp).size(18.dp))
        }
        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            fun act(f: () -> Unit) { menu = false; f() }
            if (!isFocus) DropdownMenuItem(text = { Text(stringResource(R.string.make_focus)) }, onClick = { act { model.dispatch(Action.Move(text, BoardColumn.NOW, 0)) } })
            if (i > 0) DropdownMenuItem(text = { Text(stringResource(R.string.move_up)) }, onClick = { act { model.dispatch(Action.Move(text, col, i - 1)) } })
            if (i < list.size - 1) DropdownMenuItem(text = { Text(stringResource(R.string.move_down)) }, onClick = { act { model.dispatch(Action.Move(text, col, i + 1)) } })
            for (other in BoardColumn.entries) if (other != col) DropdownMenuItem(
                text = { Text(stringResource(R.string.move_to, columnName(other))) },
                onClick = { act { model.dispatch(Action.Move(text, other)) } },
            )
            HorizontalDivider(color = c.line)
            Row(Modifier.padding(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                ColorDot(null, color == null, stringResource(R.string.color_none)) { act { model.dispatch(Action.SetColor(text, null)) } }
                TaskColor.entries.forEach { tc ->
                    ColorDot(tc, color == tc, colorName(tc)) { act { model.dispatch(Action.SetColor(text, tc)) } }
                }
            }
            HorizontalDivider(color = c.line)
            DropdownMenuItem(text = { Text(stringResource(R.string.rename)) }, onClick = { act { rename = true } })
            DropdownMenuItem(text = { Text(stringResource(R.string.note)) }, onClick = { act { note = true } })
            DropdownMenuItem(text = { Text(stringResource(R.string.complete)) }, onClick = {
                act {
                    model.dispatch(Action.Complete(text))
                    notify.show(ctx.getString(R.string.completed, text)) { model.controller.undo() }
                }
            })
            DropdownMenuItem(text = { Text(stringResource(R.string.delete), color = c.danger) }, onClick = {
                act {
                    model.dispatch(Action.Remove(text))
                    notify.show(ctx.getString(R.string.deleted, text)) { model.controller.undo() }
                }
            })
        }
    }
    if (rename) TextDialog(stringResource(R.string.rename), text, onDismiss = { rename = false }, onSave = { v ->
        when (val r = model.dispatch(Action.Rename(text, v))) {
            is ActionResult.Duplicate -> notify.show(ctx.getString(R.string.dup, Board.cleanText(v), ctx.getString(colRes(r.column))), null)
            else -> rename = false
        }
    })
    if (note) TextDialog(
        text, state.notes[text].orEmpty(), onDismiss = { note = false },
        onSave = { model.dispatch(Action.SetNote(text, it)); note = false },
        placeholder = stringResource(R.string.note_ph), singleLine = false, maxLength = Board.NOTE_MAX,
    )
}

@Composable
private fun ColorDot(color: TaskColor?, selected: Boolean, label: String, onClick: () -> Unit) {
    val c = LocalMono.current
    Box(
        Modifier.size(40.dp).clickable(role = Role.RadioButton, onClickLabel = label) { onClick() }.semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(if (selected) 24.dp else 18.dp)
                .background(color?.color() ?: Color.Transparent, CircleShape)
                .then(if (color == null) Modifier.background(c.tint2, CircleShape) else Modifier),
        )
        if (selected) Box(Modifier.size(6.dp).background(if (color == null) c.fg else Color.White, CircleShape))
    }
}

@Composable
fun colorName(t: TaskColor): String = stringResource(
    when (t) {
        TaskColor.RED -> R.string.colors_red
        TaskColor.ORANGE -> R.string.colors_orange
        TaskColor.YELLOW -> R.string.colors_yellow
        TaskColor.GREEN -> R.string.colors_green
        TaskColor.BLUE -> R.string.colors_blue
        TaskColor.PURPLE -> R.string.colors_purple
    },
)

/** Done list, newest first; ↺ brings a task back (with its focus time). */
@Composable
fun DoneScreen(model: MonoModel, state: MonoState, now: Long, onBack: () -> Unit) {
    val c = LocalMono.current
    val ctx = LocalContext.current
    val notify = LocalNotify.current
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(stringResource(R.string.done_list) + if (state.history.isNotEmpty()) "  ${state.history.size}" else "", onBack)
        if (state.history.isEmpty()) {
            Text(stringResource(R.string.hist_empty), color = c.muted, modifier = Modifier.padding(24.dp))
        }
        LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            items(state.history, key = { "${it.t}|${it.at}" }) { h ->
                Row(Modifier.fillMaxWidth().heightIn(min = 52.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(h.t, fontSize = 16.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        val d = durText(h.ms ?: 0)
                        Text((if (d.isNotEmpty()) "$d · " else "") + whenText(h.at, now), color = c.muted, fontSize = 13.sp)
                    }
                    val open = state.columnOf(h.t) != null
                    MonoIconButton(MonoIcons.Reset, stringResource(R.string.restore) + ": " + h.t, {
                        if (model.dispatch(Action.Restore(h.t)) == ActionResult.Ok) {
                            notify.show(ctx.getString(R.string.restored, h.t)) { model.controller.undo() }
                        }
                    }, enabled = !open)
                }
                HorizontalDivider(color = c.line)
            }
        }
    }
}
