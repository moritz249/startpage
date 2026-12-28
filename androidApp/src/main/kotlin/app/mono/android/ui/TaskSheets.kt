package app.mono.android.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.mono.android.Day
import app.mono.android.MonoModel
import app.mono.android.R
import mono.Action
import mono.ActionResult
import mono.board.Board
import mono.board.Due
import mono.model.MonoState
import mono.model.TaskColor
import mono.timer.FocusTimer
import java.time.Instant
import java.time.ZoneOffset
import mono.model.Column as BoardColumn

/** What was typed for a new task. It is kept when the sheet is swiped away, so that nothing gets lost. */
data class Draft(
    val text: String = "", val note: String = "", val icon: String? = null, val color: TaskColor? = null, val due: Due? = null,
    /** The date found in the text was taken away with a tap, so this task gets none from its text. */
    val skipFound: Boolean = false,
) {
    val isEmpty: Boolean get() = text.isBlank() && note.isBlank()
}

/** Is the app in English? Decides about dates in the text, as in the web app. */
@Composable
fun isEnglish(): Boolean = Day.locale(LocalContext.current).language != "de"

/** When a task is due, small below it: red once it is over, strong today. */
@Composable
fun DueLabel(due: Due, now: Long, size: Int = 14) {
    val c = LocalMono.current
    val ctx = LocalContext.current
    val today = Day.of(now)
    val over = due.day < today
    val text = Day.title(ctx, due.day, now) + due.time?.let { ", " + Day.clock(ctx, it) }.orEmpty()
    val color = if (over) c.danger else if (due.day == today) c.fg else c.muted
    val label = stringResource(if (over) R.string.due_over else R.string.due_label, text)
    Row(Modifier.semantics(mergeDescendants = true) { contentDescription = label }, verticalAlignment = Alignment.CenterVertically) {
        Icon(if (due.time == null) MonoIcons.Calendar else MonoIcons.Bell, null, tint = color, modifier = Modifier.padding(end = 6.dp).size((size + 1).dp))
        Text(text, color = color, fontSize = size.sp, fontWeight = if (over || due.day == today) FontWeight.SemiBold else FontWeight.Normal)
    }
}

/** The bottom sheet of a form: Cancel on the left, title, one action on the right. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormSheet(title: String, onDismiss: () -> Unit, onCancel: (() -> Unit)?, action: String, enabled: Boolean, onAction: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    val c = LocalMono.current
    @Suppress("DEPRECATION") val sheet = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss, sheetState = sheet, containerColor = c.bg, contentColor = c.fg,
        shape = RoundedCornerShape(topStart = maxOf(c.rCard, 16).dp, topEnd = maxOf(c.rCard, 16).dp),
    ) {
        Column(Modifier.fillMaxWidth().imePadding().navigationBarsPadding()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (onCancel == null) androidx.compose.foundation.layout.Spacer(Modifier.size(64.dp)) else TextButton(onCancel) { Text(stringResource(R.string.cancel), color = c.muted) }
                Text(title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, textAlign = androidx.compose.ui.text.style.TextAlign.Center, modifier = Modifier.weight(1f).semantics { heading() })
                TextButton(onAction, enabled = enabled) { Text(action, color = if (enabled) c.fg else c.muted, fontWeight = FontWeight.SemiBold) }
            }
            Column(
                Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp), content = content,
            )
        }
    }
}

/** The large field for the name of a task. */
@Composable
private fun NameField(value: String, onChange: (String) -> Unit, hint: String, tag: String, focus: FocusRequester? = null, onDone: () -> Unit) {
    val c = LocalMono.current
    BasicTextField(
        value = value,
        onValueChange = { v -> if ('\n' in v) { onChange(v.replace('\n', ' ').trim()); onDone() } else onChange(v) },
        textStyle = TextStyle(color = c.fg, fontSize = 20.sp, fontWeight = FontWeight.SemiBold), cursorBrush = SolidColor(c.fg),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        decorationBox = { field ->
            androidx.compose.foundation.layout.Box(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                if (value.isEmpty()) Text(hint, color = c.muted, fontSize = 20.sp)
                field()
            }
        },
        modifier = Modifier.fillMaxWidth().testTag(tag).then(if (focus != null) Modifier.focusRequester(focus) else Modifier).semantics { contentDescription = hint },
    )
}

/** New task: type, Return adds it. A date in the text (“tomorrow 3pm”) is recognised. Suggests tasks that were done before. */
@Composable
fun AddSheet(model: MonoModel, draft: Draft, onDraft: (Draft) -> Unit, onDismiss: () -> Unit) {
    val c = LocalMono.current
    val ctx = LocalContext.current
    val state by model.state.collectAsStateWithLifecycle()
    val prefs by model.prefs.collectAsStateWithLifecycle()
    val english = isEnglish()
    var problem by remember { mutableStateOf<String?>(null) }
    var asks by remember { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    val found = if (draft.skipFound || draft.due != null) null else model.findDate(draft.text, english)

    fun add(asFocus: Boolean) {
        if (draft.text.isBlank()) return
        val hit = if (draft.skipFound || draft.due != null) null else model.findDate(draft.text, english)   // midnight may have passed while typing
        val text = hit?.text ?: draft.text
        val due = draft.due ?: hit?.due
        val r = if (prefs.simple) model.addSimple(text, draft.note, draft.icon, due, draft.color)
        else model.add(text, if (asFocus) BoardColumn.NOW else BoardColumn.NEXT, draft.note, draft.icon, due, draft.color)
        if (r is ActionResult.Duplicate) problem = dupText(ctx, prefs.simple, Board.cleanText(text), r.column)
        if (r == ActionResult.Ok) {
            if (model.filter.value != app.mono.android.Filter.ALL) model.filter.value = app.mono.android.Filter.ALL   // a new task is always there to be seen
            onDraft(Draft())
            onDismiss()
        }
    }
    FormSheet(
        stringResource(R.string.new_task), onDismiss, onCancel = { if (draft.isEmpty) { onDraft(Draft()); onDismiss() } else asks = true },
        action = stringResource(R.string.add), enabled = draft.text.isNotBlank(), onAction = { add(false) },
    ) {
        MonoCard {
            NameField(draft.text, { problem = null; onDraft(draft.copy(text = it, skipFound = draft.skipFound && it.isNotBlank())) }, stringResource(R.string.add_ph), "newTaskText", focus) { add(false) }
            if (found != null) {
                CardDivider()
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.Button, onClickLabel = stringResource(R.string.due_remove)) { onDraft(draft.copy(skipFound = true)) }.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    DueLabel(found.due, model.clock.now(), 15)
                    Icon(MonoIcons.Close, null, tint = c.muted, modifier = Modifier.size(16.dp))
                }
            }
            CardDivider()
            NoteField(draft.note, { onDraft(draft.copy(note = it)) })
        }
        problem?.let { Text(it, color = c.danger, fontSize = 14.sp, modifier = Modifier.padding(horizontal = 4.dp)) }
        if (!prefs.simple) MonoButton(stringResource(R.string.make_focus), { add(true) }, Kind.NEUTRAL, Modifier.fillMaxWidth(), enabled = draft.text.isNotBlank())
        if (found == null) MonoCard { DueRows(draft.due, model.clock.now()) { onDraft(draft.copy(due = it)) } }
        MonoCard {
            if (LocalMono.current.icons != IconMode.OFF) { IconRow(draft.icon, draft.color) { onDraft(draft.copy(icon = it)) }; CardDivider() }
            ColorRow(draft.color) { onDraft(draft.copy(color = it)) }
        }
        val known = Board.suggestions(state, draft.text)
        if (known.isNotEmpty()) Column {
            SectionTitle(stringResource(R.string.known_tasks))
            MonoCard { known.forEachIndexed { i, s -> if (i > 0) CardDivider(); ActionRow(s) { onDraft(draft.copy(text = s)) } } }
        }
    }
    if (asks) DiscardDialog(R.string.discard_task, { asks = false }) { onDraft(Draft()); onDismiss() }
    LaunchedEffect(Unit) { focus.requestFocus() }
}

/** The simple list has no names for its sections. */
fun dupText(ctx: android.content.Context, simple: Boolean, text: String, column: BoardColumn): String =
    if (simple) ctx.getString(R.string.dup_list, text) else ctx.getString(R.string.dup, text, ctx.getString(colRes(column)))

/**
 * Everything about one task: name, note, due date, icon, colour, section, complete, delete. Changes are kept with Save or by
 * swiping the sheet down; Cancel leaves everything as it was.
 */
@Composable
fun TaskSheet(model: MonoModel, text: String, onComplete: (String) -> Unit, onDismiss: () -> Unit) {
    data class Details(val note: String, val due: Due?, val icon: String?, val color: TaskColor?, val column: BoardColumn)

    val c = LocalMono.current
    val ctx = LocalContext.current
    val notify = LocalNotify.current
    val state by model.state.collectAsStateWithLifecycle()
    val prefs by model.prefs.collectAsStateWithLifecycle()
    fun read(s: MonoState) = Details(s.notes[text].orEmpty(), model.due(text), model.icon(text), s.colors[text], s.columnOf(text) ?: BoardColumn.NEXT)
    var name by remember { mutableStateOf(text) }
    val before = remember { read(state) }
    var new by remember { mutableStateOf(before) }
    var problem by remember { mutableStateOf<String?>(null) }
    var asks by remember { mutableStateOf(false) }
    var saved by remember { mutableStateOf(false) }

    /** The task's name afterwards, or null if the new one was refused. [closing]: the rest is saved anyway. */
    fun save(closing: Boolean): String? {
        var key = text
        val wanted = Board.cleanText(name)
        saved = true
        if (wanted.isNotEmpty() && wanted != text) {
            val r = model.dispatch(Action.Rename(text, wanted))
            if (r is ActionResult.Duplicate) {
                problem = dupText(ctx, prefs.simple, wanted, r.column)
                if (!closing) { saved = false; return null }
                notify.show(problem!!, null)
            } else key = wanted
        }
        if (new.note != before.note) model.setNote(key, new.note)
        if (new.due != before.due) model.setDue(key, new.due)
        if (new.icon != before.icon) model.dispatch(Action.SetIcon(key, new.icon))
        if (new.color != before.color) model.dispatch(Action.SetColor(key, new.color))
        if (new.column != before.column) model.dispatch(Action.Move(key, new.column))
        return key
    }
    // completed, deleted or renamed on another device
    LaunchedEffect(state) { if (!saved && state.columnOf(text) == null) onDismiss() }
    fun finish() { if (save(closing = false) != null) onDismiss() }

    FormSheet(
        stringResource(R.string.edit_task), onDismiss = { if (!saved) save(closing = true); onDismiss() },
        onCancel = { if (new == before && Board.cleanText(name) == text) onDismiss() else asks = true },
        action = stringResource(R.string.save), enabled = true, onAction = ::finish,
    ) {
        MonoCard {
            NameField(name, { name = it; problem = null }, stringResource(R.string.task), "taskName") { finish() }
            CardDivider()
            NoteField(new.note, { new = new.copy(note = it) })
        }
        problem?.let { Text(it, color = c.danger, fontSize = 14.sp, modifier = Modifier.padding(horizontal = 4.dp)) }
        MonoCard { DueRows(new.due, model.clock.now()) { new = new.copy(due = it) } }
        MonoCard {
            if (LocalMono.current.icons != IconMode.OFF) { IconRow(new.icon, new.color) { new = new.copy(icon = it) }; CardDivider() }
            ColorRow(new.color) { new = new.copy(color = it) }
        }
        val minutes = (FocusTimer.spentNow(state, text, model.clock.now()) / 60_000).toInt()
        if (!prefs.simple || minutes > 0) MonoCard {
            if (!prefs.simple) Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BoardColumn.entries.filter { it != BoardColumn.SOMEDAY || prefs.somedayOn || before.column == it }.forEach { col ->
                    Chip(columnName(col), new.column == col, Modifier.weight(1f)) { new = new.copy(column = col) }
                }
            }
            if (minutes > 0) {
                if (!prefs.simple) CardDivider()
                Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(stringResource(R.string.focus_time), fontSize = 16.sp)
                    Text(Day.duration(ctx, minutes), color = c.muted, fontSize = 16.sp)
                }
            }
        }
        MonoCard {
            ActionRow(stringResource(R.string.complete)) { save(closing = true)?.let(onComplete); onDismiss() }
            CardDivider()
            ActionRow(stringResource(R.string.delete_task), danger = true) {
                save(closing = true)?.let { key ->
                    model.dispatch(Action.Remove(key))
                    notify.show(ctx.getString(R.string.deleted, key)) { model.controller.undo() }
                }
                onDismiss()
            }
        }
    }
    if (asks) DiscardDialog(R.string.discard_changes, { asks = false }) { saved = true; onDismiss() }
}

/** The rows for the due date: one tap for the usual days, a calendar for the others, then a reminder time. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DueRows(due: Due?, now: Long, onChange: (Due?) -> Unit) {
    val c = LocalMono.current
    val ctx = LocalContext.current
    var picking by remember { mutableStateOf(false) }
    var timing by remember { mutableStateOf(false) }
    val usual = listOf(0 to R.string.day_today, 1 to R.string.day_tomorrow, 7 to R.string.day_week).map { (n, title) -> Day.plus(now, n) to title }
    val other = due?.day?.takeIf { d -> usual.none { it.first == d } }
    Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.due_date), fontSize = 16.sp)
        (usual.map { (day, title) -> Triple(stringResource(title), due?.day == day) { onChange(Due(day, due?.time)) } } +
            Triple(other?.let { Day.title(ctx, it, now) } ?: stringResource(R.string.due_pick), other != null) { picking = true }).chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { row.forEach { (title, on, act) -> Chip(title, on, Modifier.weight(1f), onClick = act) } }
        }
    }
    if (due != null) {
        CardDivider()
        SwitchRow(stringResource(R.string.due_reminder), due.time != null) { onChange(Due(due.day, if (it) firstTime(due.day, now) else null)) }
        due.time?.let { time ->
            CardDivider()
            Row(
                Modifier.fillMaxWidth().heightIn(min = 52.dp).clickable(role = Role.Button) { timing = true }.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(stringResource(R.string.due_time), fontSize = 16.sp)
                Text(Day.clock(ctx, time), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
            if (Day.parse(due.day)?.let { Day.at(it, time) }.let { it != null && it <= now }) {
                Text(stringResource(R.string.due_past), color = c.muted, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 16.dp).padding(bottom = 10.dp))
            }
        }
        CardDivider()
        ActionRow(stringResource(R.string.due_remove)) { onChange(null) }
    }
    if (picking) {
        val start = Day.parse(due?.day ?: Day.of(now))?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()
        val pick = rememberDatePickerState(initialSelectedDateMillis = start)
        DatePickerDialog(
            onDismissRequest = { picking = false },
            confirmButton = {
                TextButton({
                    pick.selectedDateMillis?.let { ms -> onChange(Due(Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate().toString(), due?.time)) }
                    picking = false
                }) { Text(stringResource(R.string.ok), color = c.fg) }
            },
            dismissButton = { TextButton({ picking = false }) { Text(stringResource(R.string.cancel), color = c.muted) } },
        ) { DatePicker(pick) }
    }
    if (timing && due?.time != null) TimeDialog(due.time!!, { timing = false }) { onChange(Due(due.day, it)) }
}

/** 9:00, or the next full hour if that is already over today. */
fun firstTime(day: String, now: Long): String {
    val hour = Day.minute(now) / 60 + 1
    return if (day != Day.of(now) || hour <= 9) "09:00" else if (hour > 23) "23:59" else Day.time(hour, 0)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimeDialog(time: String, onDismiss: () -> Unit, onPick: (String) -> Unit) {
    val c = LocalMono.current
    val t = Day.parseTime(time)
    val pick = rememberTimePickerState(initialHour = t?.hour ?: 9, initialMinute = t?.minute ?: 0, is24Hour = android.text.format.DateFormat.is24HourFormat(LocalContext.current))
    AlertDialog(
        onDismissRequest = onDismiss, containerColor = c.panel,
        text = { TimePicker(pick) },
        confirmButton = { TextButton({ onPick(Day.time(pick.hour, pick.minute)); onDismiss() }) { Text(stringResource(R.string.ok), color = c.fg) } },
        dismissButton = { TextButton(onDismiss) { Text(stringResource(R.string.cancel), color = c.muted) } },
    )
}
