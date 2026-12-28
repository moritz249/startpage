package app.mono.android.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.mono.android.Day
import app.mono.android.Filter
import app.mono.android.MonoModel
import app.mono.android.NoteFormat
import app.mono.android.Order
import app.mono.android.Prefs
import app.mono.android.R
import mono.Action
import mono.model.MonoState
import mono.model.TaskColor
import kotlin.math.roundToInt
import mono.model.Column as BoardColumn

/**
 * One surface of the list: on the board each section, in the simple list all tasks (and maybe Someday). [key] is the place for
 * dragging; [columns] are the sections drawn as one.
 */
private class Group(val key: BoardColumn, val columns: List<BoardColumn>, val title: String?)

/**
 * The tasks: the board with Now (at most 3, the first is the focus), Next and Someday, or the simple mode's one list. Now and Next
 * stay what they are there, too (also for the other devices), they are just drawn as one. Tap a task to edit it; press, hold and drag
 * it to sort it or move it to another section.
 */
@Composable
fun BoardScreen(
    model: MonoModel, state: MonoState, prefs: Prefs, now: Long, onDone: () -> Unit, onAdd: () -> Unit, onEdit: (String) -> Unit,
    onComplete: (String) -> Unit, hint: String? = null,
) {
    val c = LocalMono.current
    val ctx = LocalContext.current
    val notify = LocalNotify.current
    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    val filter by model.filter.collectAsStateWithLifecycle()
    val simple = prefs.simple
    val endOfWeek = Day.endOfWeek(now, ctx)
    fun tasks(g: Group) = g.columns.flatMap { state.column(it) }.filter { model.isShown(it, filter, endOfWeek) }

    val groups = if (simple) listOfNotNull(
        Group(BoardColumn.NEXT, model.simpleColumns(), null),
        if (prefs.simpleLater) Group(BoardColumn.SOMEDAY, listOf(BoardColumn.SOMEDAY), columnName(BoardColumn.SOMEDAY)) else null,
    ) else BoardColumn.entries
        // Someday can be switched off. It still shows if another device put something in
        .filter { it != BoardColumn.SOMEDAY || prefs.somedayOn || state.later.isNotEmpty() }
        .map { Group(it, listOf(it), columnName(it)) }

    val drag = remember { BoardDrag() }
    drag.order = groups.associate { it.key to tasks(it) }
    drag.enabled = filter == Filter.ALL
    val list = rememberLazyListState()
    var boardHeight by remember { mutableFloatStateOf(0f) }
    val d = drag.dragging

    // Scroll along while a task is held near the top or bottom edge (only then: a still finger elsewhere costs nothing)
    val edge = with(density) { 72.dp.toPx() }
    val atEdge = d != null && drag.edgeSpeed(boardHeight, edge) != 0f
    LaunchedEffect(atEdge) {
        while (atEdge) {
            val v = drag.edgeSpeed(boardHeight, edge)
            if (v == 0f) break
            list.scrollBy(v)
            drag.refresh()
            withFrameMillis { }
        }
    }

    fun drop(x: Dragging) {
        val t = x.target ?: return
        val s = model.state.value
        val from = s.columnOf(x.text) ?: return
        if (simple) {
            val columns = model.simpleColumns()
            when {
                t.column == BoardColumn.SOMEDAY -> model.dispatch(Action.Move(x.text, BoardColumn.SOMEDAY, t.index))
                from !in columns -> {   // from Someday into the list: behind the tasks in Now it belongs to Next
                    val n = s.now.size
                    model.dispatch(if (t.index < n) Action.Move(x.text, BoardColumn.NOW, t.index) else Action.Move(x.text, BoardColumn.NEXT, t.index - n))
                }
                else -> {
                    val order = (columns.flatMap { s.column(it) } - x.text).toMutableList()
                    order.add(t.index.coerceIn(0, order.size), x.text)
                    model.arrange(columns, order)
                }
            }
            return
        }
        if (t.column == from && t.index == s.column(from).indexOf(x.text)) return   // put back where it was
        val nowBefore = s.now
        model.dispatch(Action.Move(x.text, t.column, t.index))
        // A full “Now” gives up its last task, as in the web app
        val bumped = nowBefore.firstOrNull { it != x.text && it !in model.state.value.now }
        if (bumped != null) notify.show(ctx.getString(R.string.bumped, bumped), null)
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            TitleRow(stringResource(if (simple) R.string.tasks else R.string.board)) { ListMenu(model, state, prefs, filter, groups, onDone) }
            Box(
                Modifier.fillMaxSize()
                    .onGloballyPositioned { drag.boardPlaced(it); boardHeight = it.size.height.toFloat() }
                    .then(with(drag) { Modifier.boardGesture(onStart = { haptic.performHapticFeedback(HapticFeedbackType.LongPress) }, onDrop = ::drop) }),
            ) {
                LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp), state = list) {
                    // why the board opened by itself (#boardHint): a new day
                    if (hint != null) item(key = "hint") {
                        Text(hint, color = c.muted, fontSize = 14.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(start = 4.dp, end = 4.dp, bottom = 10.dp))
                    }
                    if (!simple && !prefs.boardTip) item(key = "tip") { Tip { model.settings.update { it.copy(boardTip = true) } } }
                    if (filter != Filter.ALL) item(key = "filter") { FilterNote(filter, isEmpty = groups.all { tasks(it).isEmpty() }) { model.filter.value = Filter.ALL } }
                    for (g in groups) {
                        val tasks = tasks(g)
                        if (filter != Filter.ALL && tasks.isEmpty()) continue
                        val folded = !simple && g.key == BoardColumn.SOMEDAY && !prefs.somedayOpen && filter == Filter.ALL
                        val target = d?.target?.takeIf { it.column == g.key }
                        if (g.title != null) item(key = "h-${g.key.key}") {
                            DisposableEffect(g.key) { onDispose { drag.areaGone(g.key, 0) } }
                            val canFold = !simple && g.key == BoardColumn.SOMEDAY && filter == Filter.ALL
                            Row(
                                Modifier.fillMaxWidth().heightIn(min = 48.dp).onGloballyPositioned { drag.areaPlaced(g.key, 0, it) }
                                    .then(if (!canFold) Modifier else Modifier.clip(c.smallShape).clickable(role = Role.Button, onClickLabel = stringResource(if (folded) R.string.unfold else R.string.fold)) {
                                        model.settings.update { it.copy(somedayOpen = folded) }
                                    })
                                    .padding(start = 4.dp, top = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    g.title, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = if (g.key == BoardColumn.SOMEDAY) c.muted else c.fg,
                                    fontFamily = c.labelFont, modifier = Modifier.semantics { heading() },
                                )
                                if (canFold) Icon(if (folded) MonoIcons.Chevron else MonoIcons.Down, null, tint = c.muted, modifier = Modifier.padding(start = 8.dp).size(16.dp))
                            }
                        }
                        if (!folded) item(key = "g-${g.key.key}") {
                            DisposableEffect(g.key) { onDispose { drag.areaGone(g.key, 1) } }
                            Box(Modifier.padding(bottom = 8.dp).onGloballyPositioned { drag.areaPlaced(g.key, 1, it) }) {
                                Surface(g.key, simple, target != null && tasks.isEmpty()) {
                                    if (tasks.isEmpty()) Text(
                                        stringResource(when { simple && g.title == null -> R.string.empty_list; g.key == BoardColumn.NOW -> R.string.empty_now; g.key == BoardColumn.NEXT -> R.string.empty_backlog; else -> R.string.empty_later }),
                                        color = c.muted, fontSize = 14.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                                    )
                                    var k = 0   // position among the rows other than the dragged one
                                    tasks.forEachIndexed { i, t ->
                                        val dragged = d?.text == t
                                        if (!dragged && target?.index == k) DropLine() else if (i > 0) CardDivider(start = 16)
                                        TaskRow(model, state, prefs, g, tasks, t, now, drag, dragged, others = groups.filter { it !== g }.map { it.key }, onEdit, onComplete)
                                        if (!dragged) k++
                                    }
                                    if (target != null && tasks.isNotEmpty() && target.index >= k) DropLine()
                                }
                            }
                        }
                    }
                    if (if (simple) prefs.simpleDone && state.history.isNotEmpty() else prefs.boardDone) item(key = "done") {
                        Row(
                            Modifier.fillMaxWidth().heightIn(min = 52.dp).clip(c.smallShape).clickable(role = Role.Button, onClick = onDone).padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(stringResource(R.string.done_list), color = c.muted, fontSize = 16.sp, modifier = Modifier.weight(1f))
                            Icon(MonoIcons.Chevron, null, tint = c.muted, modifier = Modifier.size(16.dp))
                        }
                    }
                    item(key = "end") { Box(Modifier.height(88.dp)) }   // the last row can still be scrolled above +
                }
                if (d != null) DragGhost(state, d)   // the lifted task follows the finger
            }
        }
        PlusButton(stringResource(R.string.new_task), Modifier.align(Alignment.BottomEnd), onAdd)
    }
}

/** + at the bottom right, over the list. */
@Composable
fun PlusButton(label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val c = LocalMono.current
    Box(
        modifier.padding(20.dp).size(58.dp).shadow(6.dp, CircleShape).clip(CircleShape).background(c.step)
            .clickable(role = Role.Button, onClick = onClick).semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) { Icon(if (c.shapes) MonoIcons.ShapeNew else MonoIcons.Plus, null, tint = c.stepFg, modifier = Modifier.size(26.dp)) }
}

/** The sections differ in their surface: Now is tinted, Next is a plain card, Someday only an outline. */
@Composable
private fun Surface(key: BoardColumn, simple: Boolean, isTarget: Boolean, content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit) {
    val c = LocalMono.current
    val look = if (simple && key != BoardColumn.SOMEDAY) BoardColumn.NEXT else key
    MonoCard(
        fill = when (look) { BoardColumn.NOW -> c.nowGroup; BoardColumn.NEXT -> c.group; BoardColumn.SOMEDAY -> Color.Transparent },
        border = when {
            isTarget -> BorderStroke(2.dp, c.step)
            look == BoardColumn.NOW -> BorderStroke(1.5.dp, c.nowBorder)
            look == BoardColumn.SOMEDAY -> BorderStroke(1.dp, c.line)
            else -> null
        },
        content = content,
    )
}

/** Tip in inverted colours (#boardTip). */
@Composable
private fun Tip(onSeen: () -> Unit) {
    val c = LocalMono.current
    Row(
        Modifier.fillMaxWidth().padding(vertical = 6.dp).clip(c.cardShape).background(c.fg).padding(start = 14.dp, end = 8.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(R.string.board_tip), fontSize = 14.sp, color = c.bg, modifier = Modifier.weight(1f).padding(end = 8.dp))
        Text(
            stringResource(R.string.got_it), color = c.fg, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.clip(c.smallShape).background(c.bg).clickable(role = Role.Button, onClick = onSeen).padding(horizontal = 12.dp, vertical = 12.dp),
        )
    }
}

/** Above a filtered list, so that no task seems lost. */
@Composable
private fun FilterNote(filter: Filter, isEmpty: Boolean, onOff: () -> Unit) {
    val c = LocalMono.current
    Column(Modifier.padding(bottom = 8.dp)) {
        Row(
            Modifier.heightIn(min = 44.dp).clip(CircleShape).background(c.fg).clickable(role = Role.Button, onClickLabel = stringResource(R.string.filter_all), onClick = onOff).padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(MonoIcons.Filter, null, tint = c.bg, modifier = Modifier.size(16.dp))
            Text(filterName(filter), color = c.bg, fontSize = 15.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(horizontal = 8.dp))
            Icon(MonoIcons.Close, null, tint = c.bg, modifier = Modifier.size(14.dp))
        }
        if (isEmpty) Text(stringResource(R.string.filter_empty), color = c.muted, fontSize = 15.sp, modifier = Modifier.padding(top = 12.dp))
    }
}

@Composable
private fun filterName(f: Filter): String =
    stringResource(when (f) { Filter.ALL -> R.string.filter_all; Filter.TODAY -> R.string.filter_today; Filter.WEEK -> R.string.filter_week })

/** ⋯ of the board and the simple list: sort, filter, what the rows show. */
@Composable
private fun ListMenu(model: MonoModel, state: MonoState, prefs: Prefs, filter: Filter, groups: List<Group>, onDone: () -> Unit) {
    val c = LocalMono.current
    val ctx = LocalContext.current
    val notify = LocalNotify.current
    var view by remember { mutableStateOf(false) }
    fun sort(by: Order) {
        // Now stays as it is on the board: its first task is the one on Start
        val columns = if (prefs.simple) model.simpleColumns() else groups.map { it.key }.filter { it != BoardColumn.NOW }
        model.sort(columns, by, asOne = prefs.simple)?.let { notify.show(ctx.getString(if (by == Order.DUE) R.string.sorted_due else R.string.sorted_name), it) }
    }
    MoreMenu(stringResource(R.string.options)) { close ->
        if (view) {
            val row: OptionRow = { title, on, change -> MenuCheck(title, on) { v -> model.settings.update { it.change(v) } } }
            if (prefs.simple) ListOptions(model, prefs, row) else BoardOptions(model, prefs, row)
            HorizontalDivider(color = c.line)
            MenuItem(stringResource(R.string.back), MonoIcons.Back) { view = false }
            return@MoreMenu
        }
        MenuItem(stringResource(R.string.sort_due), MonoIcons.Calendar) { close(); sort(Order.DUE) }
        MenuItem(stringResource(R.string.sort_name), MonoIcons.Note) { close(); sort(Order.NAME) }
        HorizontalDivider(color = c.line)
        Filter.entries.forEach { f -> MenuItem(filterName(f), if (f == filter) MonoIcons.Check else null) { close(); model.filter.value = f } }
        HorizontalDivider(color = c.line)
        MenuItem(stringResource(R.string.view), MonoIcons.Gear) { view = true }
        MenuItem(stringResource(R.string.done_tasks), MonoIcons.Check) { close(); onDone() }
        if (!prefs.simple && state.backlog.size > 1) MenuItem(stringResource(R.string.clear_next), MonoIcons.Close, danger = true) {
            close()
            val n = state.backlog.size
            model.dispatch(Action.ClearNext)
            notify.show(ctx.resources.getQuantityString(R.plurals.cleared, n, n)) { model.controller.undo() }
        }
    }
}

/** What stands in the row of a task. */
@Composable
private fun RowOptions(model: MonoModel, prefs: Prefs, row: OptionRow) {
    row(stringResource(R.string.opt_circle), prefs.rowCircle) { copy(rowCircle = it) }
    row(stringResource(R.string.opt_icons), LocalMono.current.icons != IconMode.OFF) { on ->
        // A theme of one's own can have its own choice
        val own = model.looks.own()?.icons
        if (own == null) copy(iconsOff = !on) else apply { model.looks.setIcons(off = !on) }
    }
    row(stringResource(R.string.opt_note), prefs.rowNotes) { copy(rowNotes = it) }
    row(stringResource(R.string.opt_due), prefs.rowDue) { copy(rowDue = it) }
}

@Composable
fun ListOptions(model: MonoModel, prefs: Prefs, row: OptionRow) {
    RowOptions(model, prefs, row)
    row(stringResource(R.string.opt_someday), prefs.simpleLater) { copy(simpleLater = it) }
    row(stringResource(R.string.opt_done_tasks), prefs.simpleDone) { copy(simpleDone = it) }
    row(stringResource(R.string.opt_on_top), prefs.simpleOnTop) { copy(simpleOnTop = it) }
    row(stringResource(R.string.opt_large), prefs.simpleLarge) { copy(simpleLarge = it) }
}

@Composable
fun BoardOptions(model: MonoModel, prefs: Prefs, row: OptionRow) {
    val ctx = LocalContext.current
    val notify = LocalNotify.current
    RowOptions(model, prefs, row)
    row(stringResource(R.string.opt_someday), prefs.somedayOn) { on ->
        val n = model.state.value.later.size
        if (!on && n > 0) {   // its tasks go to Next
            model.dispatch(Action.EmptySomeday)
            notify.show(ctx.resources.getQuantityString(R.plurals.someday_moved, n, n)) { model.controller.undo() }
        }
        copy(somedayOn = on)
    }
    row(stringResource(R.string.opt_done_tasks), prefs.boardDone) { copy(boardDone = it) }
}

/** Where the dragged task will land: a line in the step colour. */
@Composable
private fun DropLine() {
    val c = LocalMono.current
    Box(Modifier.fillMaxWidth().padding(horizontal = 10.dp).height(3.dp).clip(RoundedCornerShape(2.dp)).background(c.step))
}

/** The lifted copy of the dragged row, with a shadow, under the finger. */
@Composable
private fun DragGhost(state: MonoState, d: Dragging) {
    val c = LocalMono.current
    val density = LocalDensity.current
    val color = state.colors[d.text]
    Row(
        Modifier
            .offset { IntOffset(d.row.left.roundToInt(), (d.pointer.y - d.grab.y).roundToInt()) }
            .width(with(density) { d.row.width.toDp() })
            .heightIn(min = with(density) { d.row.height.toDp() })
            .shadow(10.dp, c.cardShape).clip(c.cardShape).background(c.panel)
            .border(1.5.dp, c.step, c.cardShape)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (color != null) Box(Modifier.padding(end = 10.dp).size(9.dp).background(color.color(), CircleShape))
        Text(d.text, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

/** One task on the board or in the simple list: complete, edit, and the rest behind ⋯. */
@Composable
private fun TaskRow(
    model: MonoModel, state: MonoState, prefs: Prefs, group: Group, list: List<String>, text: String, now: Long, drag: BoardDrag, dragged: Boolean,
    others: List<BoardColumn>, onEdit: (String) -> Unit, onComplete: (String) -> Unit,
) {
    val c = LocalMono.current
    val ctx = LocalContext.current
    val notify = LocalNotify.current
    var picking by remember { mutableStateOf(false) }
    val large = prefs.simple && prefs.simpleLarge
    val isLater = group.key == BoardColumn.SOMEDAY
    val color = state.colors[text]
    val tint = color?.color() ?: c.muted
    val icon = model.icon(text)?.takeIf { c.icons != IconMode.OFF && IconSet.has(it) }
    DisposableEffect(text) { onDispose { drag.rowGone(text) } }
    Row(
        Modifier.fillMaxWidth().onGloballyPositioned { drag.rowPlaced(text, group.key, it) }.alpha(if (dragged) .3f else 1f).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (prefs.rowCircle) {
            val label = ctx.getString(R.string.complete) + ": " + text
            Box(
                Modifier.size(48.dp).clip(CircleShape).clickable(role = Role.Checkbox) { onComplete(text) }.semantics { contentDescription = label },
                contentAlignment = Alignment.Center,
            ) { Box(Modifier.size(24.dp).border(1.5.dp, tint, CircleShape)) }
        }
        if (icon != null) {
            val label = stringResource(R.string.icon_change) + ": " + text
            Box(
                Modifier.size(width = 40.dp, height = 48.dp).clip(CircleShape).clickable(role = Role.Button) { picking = true }.semantics { contentDescription = label },
                contentAlignment = Alignment.Center,
            ) { TaskIcon(icon, tint, if (large) 24.dp else 20.dp) }
        }
        Row(
            Modifier.weight(1f).heightIn(min = if (large) 62.dp else 52.dp).clickable(role = Role.Button, onClickLabel = stringResource(R.string.edit_task)) { onEdit(text) }
                .padding(start = if (prefs.rowCircle || icon != null) 2.dp else 12.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Without circle and icon the colour of the task has no other place
            if (!prefs.rowCircle && icon == null && color != null) Box(Modifier.padding(end = 10.dp).size(9.dp).background(tint, CircleShape))
            Column {
                Text(
                    text, fontSize = if (large) 20.sp else 16.sp, maxLines = 4, overflow = TextOverflow.Ellipsis, color = if (isLater) c.muted else c.fg,
                    fontWeight = if (group.key == BoardColumn.NOW && !prefs.simple) FontWeight.SemiBold else FontWeight.Normal,
                )
                val due = model.due(text)
                if (prefs.rowDue && due != null) DueLabel(due, now, 13)
                val note = state.notes[text]
                if (prefs.rowNotes && note != null) Text(NoteFormat.plain(note), color = c.muted, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        MoreMenu(stringResource(R.string.more_for, text)) { close ->
            if (!prefs.rowCircle) MenuItem(stringResource(R.string.complete), MonoIcons.Check) { close(); onComplete(text) }
            if (c.icons != IconMode.OFF) MenuItem(stringResource(if (icon == null) R.string.icon_add else R.string.icon_change), MonoIcons.Look) { close(); picking = true }
            if (!prefs.simple && text != state.focus) MenuItem(stringResource(R.string.make_focus), MonoIcons.Target) { close(); model.dispatch(Action.Move(text, BoardColumn.NOW, 0)) }
            others.forEach { to ->
                val title = if (prefs.simple && to != BoardColumn.SOMEDAY) stringResource(R.string.move_to_list) else stringResource(R.string.move_to, columnName(to))
                MenuItem(title, when (to) { BoardColumn.NOW -> MonoIcons.SecNow; BoardColumn.NEXT -> MonoIcons.SecNext; BoardColumn.SOMEDAY -> MonoIcons.SecLater }) { close(); model.dispatch(Action.Move(text, to)) }
            }
            if (drag.enabled && text != list.first()) MenuItem(stringResource(R.string.move_up), MonoIcons.Up) { close(); model.shift(text, -1, group.columns) }
            if (drag.enabled && text != list.last()) MenuItem(stringResource(R.string.move_down), MonoIcons.Down) { close(); model.shift(text, 1, group.columns) }
            MenuItem(stringResource(R.string.delete_task), MonoIcons.Close, danger = true) {
                close()
                model.dispatch(Action.Remove(text))
                notify.show(ctx.getString(R.string.deleted, text)) { model.controller.undo() }
            }
        }
    }
    if (picking) IconPicker(icon, color, { picking = false }) { model.dispatch(Action.SetIcon(text, it)) }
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
fun DoneScreen(model: MonoModel, state: MonoState, now: Long, onBack: () -> Unit, simple: Boolean = false) {
    val c = LocalMono.current
    val ctx = LocalContext.current
    val notify = LocalNotify.current
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(stringResource(R.string.done_list), onBack) {
            if (state.history.isNotEmpty()) MoreMenu(stringResource(R.string.more)) { close ->
                MenuItem(stringResource(R.string.done_clear), MonoIcons.Close, danger = true) {
                    close()
                    model.dispatch(Action.ClearHistory)
                    notify.show(ctx.getString(R.string.done_cleared)) { model.controller.undo() }
                }
            }
        }
        if (state.history.isEmpty()) {
            Text(stringResource(R.string.hist_empty), color = c.muted, modifier = Modifier.padding(24.dp))
        }
        LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            items(state.history, key = { "${it.t}|${it.at}" }) { h ->
                Row(Modifier.fillMaxWidth().heightIn(min = 52.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(h.t, fontSize = 16.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        val d = Day.duration(ctx, ((h.ms ?: 0) / 60_000).toInt())
                        Text((if (d.isNotEmpty()) "$d · " else "") + whenText(h.at, now), color = c.muted, fontSize = 13.sp)
                    }
                    val open = state.columnOf(h.t) != null
                    MonoIconButton(MonoIcons.Reset, stringResource(R.string.restore) + ": " + h.t, {
                        if (model.restore(h.t)) {
                            notify.show(ctx.getString(if (simple) R.string.restored_list else R.string.restored, h.t)) { model.controller.undo() }
                        }
                    }, enabled = !open)
                }
                HorizontalDivider(color = c.line)
            }
        }
    }
}
