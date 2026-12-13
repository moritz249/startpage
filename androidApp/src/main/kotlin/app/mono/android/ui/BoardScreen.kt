package app.mono.android.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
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

/** Now (at most 3, the first is the focus) · Next · Someday. Tap a task for its actions. */
@Composable
fun BoardScreen(model: MonoModel, state: MonoState, prefs: Prefs, now: Long, onBack: () -> Unit, onAdd: (BoardColumn) -> Unit) {
    val c = LocalMono.current
    var tipSeen by remember { mutableStateOf(prefs.boardTip) }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(stringResource(R.string.board), onBack)
        LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            if (!tipSeen) item {
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 8.dp).background(c.tint2, androidx.compose.foundation.shape.RoundedCornerShape(8.dp)).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(R.string.board_tip), fontSize = 14.sp, modifier = Modifier.weight(1f))
                    TextButton(onClick = { tipSeen = true; model.settings.update { it.copy(boardTip = true) } }) { Text(stringResource(R.string.got_it)) }
                }
            }
            for (col in BoardColumn.entries) {
                val list = state.column(col)
                item(key = "h-${col.key}") {
                    Row(Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            columnName(col) + if (col == BoardColumn.NOW) "  ${list.size}/${Board.MAX_NOW}" else if (list.isNotEmpty()) "  ${list.size}" else "",
                            fontWeight = FontWeight.SemiBold, fontSize = 15.sp, modifier = Modifier.weight(1f).semantics { heading() },
                        )
                        MonoIconButton(MonoIcons.Plus, stringResource(R.string.new_task) + " – " + columnName(col), { onAdd(col) })
                    }
                    HorizontalDivider(color = c.line)
                }
                if (list.isEmpty()) item(key = "e-${col.key}") {
                    Text(
                        stringResource(when (col) { BoardColumn.NOW -> R.string.empty_now; BoardColumn.BACKLOG -> R.string.empty_backlog; BoardColumn.LATER -> R.string.empty_later }),
                        color = c.muted, fontSize = 14.sp, modifier = Modifier.padding(vertical = 12.dp),
                    )
                }
                items(list, key = { "t-$it" }) { t -> TaskRow(model, state, col, t, now) }
            }
            item { Box(Modifier.heightIn(min = 40.dp)) }
        }
    }
}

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
            Modifier.fillMaxWidth().heightIn(min = 52.dp).clickable(role = Role.Button) { menu = true },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = {
                model.dispatch(Action.Complete(text))
                notify.show(ctx.getString(R.string.completed, text)) { model.controller.undo() }
            }, modifier = Modifier.size(44.dp).semantics { contentDescription = ctx.getString(R.string.complete) + ": " + text }) {
                Icon(MonoIcons.Circle, contentDescription = null, tint = color?.color() ?: c.muted, modifier = Modifier.size(22.dp))
            }
            Text(
                text, fontSize = 16.sp, fontWeight = if (isFocus) FontWeight.SemiBold else FontWeight.Normal,
                maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f).padding(end = 8.dp),
            )
            if (state.notes[text] != null) Icon(MonoIcons.Note, stringResource(R.string.note), tint = c.muted, modifier = Modifier.size(16.dp))
            val d = durText(live, running)
            if (d.isNotEmpty()) Text(d, color = c.muted, fontSize = 13.sp, modifier = Modifier.padding(start = 8.dp))
            Icon(MonoIcons.More, null, tint = c.muted, modifier = Modifier.padding(start = 6.dp).size(18.dp))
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
    HorizontalDivider(color = c.line)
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
