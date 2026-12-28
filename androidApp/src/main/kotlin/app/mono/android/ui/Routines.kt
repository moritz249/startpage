package app.mono.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.mono.android.Day
import app.mono.android.MonoModel
import app.mono.android.Prefs
import app.mono.android.R
import app.mono.android.RoutineTemplate
import app.mono.android.amount
import app.mono.android.doneToday
import app.mono.android.hasShort
import app.mono.android.isPlanned
import app.mono.android.schedule
import app.mono.android.title
import mono.model.MonoState
import mono.model.TaskColor
import mono.routine.Routine
import mono.routine.RoutineSource
import mono.routine.RoutineStep
import mono.routine.Routines

/** What the Routines tab shows on top of its list. */
sealed interface RoutinePage {
    data object New : RoutinePage
    data class Template(val template: RoutineTemplate) : RoutinePage
    data class Edit(val routine: Routine, val isNew: Boolean) : RoutinePage
}

/** Recurring sequences: the ones planned for today on top, then the rest. ▶ starts one, a tap edits it. */
@Composable
fun RoutinesScreen(model: MonoModel, host: AppHost, state: MonoState, prefs: Prefs, now: Long, page: RoutinePage?, onPage: (RoutinePage?) -> Unit, onStarted: () -> Unit) {
    when (page) {
        null -> RoutineList(model, host, state, prefs, now, onPage, onStarted)
        RoutinePage.New -> NewRoutine(model, onPage)
        is RoutinePage.Template -> TemplatePage(model, host, prefs, page.template, onPage)
        is RoutinePage.Edit -> RoutineEditor(model, host, prefs, page.routine, page.isNew, { onPage(null) }, onStarted)
    }
}

@Composable
private fun RoutineList(model: MonoModel, host: AppHost, state: MonoState, prefs: Prefs, now: Long, onPage: (RoutinePage?) -> Unit, onStarted: () -> Unit) {
    val all = remember(state.extras) { Routines.list(state) }
    val today = all.filter { it.isPlanned(now) }.sortedBy { it.time ?: "99" }
    val rest = all.filter { it !in today }
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            TitleRow(stringResource(R.string.routines)) {
                MoreMenu(stringResource(R.string.options)) { RunOptions(prefs) { title, on, change -> MenuCheck(title, on) { v -> model.settings.update { it.change(v) } } } }
            }
            if (all.isEmpty()) FirstRoutine { onPage(RoutinePage.New) }
            else LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf(R.string.day_today to today, (if (today.isEmpty()) R.string.all else R.string.other) to rest).forEach { (title, list) ->
                    if (list.isEmpty()) return@forEach
                    item(key = "t$title") { SectionTitle(stringResource(title), Modifier.padding(horizontal = 4.dp)) }
                    items(list, key = { it.id }) { RoutineCard(model, host, prefs, it, now, { onPage(RoutinePage.Edit(it, isNew = false)) }, onStarted) }
                }
            }
        }
        if (all.isNotEmpty()) PlusButton(stringResource(R.string.new_routine), Modifier.align(Alignment.BottomEnd)) { onPage(RoutinePage.New) }
    }
}

/** What a running routine shows. */
@Composable
fun RunOptions(prefs: Prefs, row: OptionRow) {
    row(stringResource(R.string.timer), prefs.runTimer) { copy(runTimer = it) }
    row(stringResource(R.string.opt_run_next), prefs.runNext) { copy(runNext = it) }
    row(stringResource(R.string.opt_read), prefs.readSteps) { copy(readSteps = it) }
}

/** Before the first routine: what one is, as a picture. */
@Composable
private fun FirstRoutine(onNew: () -> Unit) {
    val c = LocalMono.current
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Row(Modifier.clearAndSetSemantics {}, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf("glass-water" to TaskColor.BLUE, "shower-head" to TaskColor.YELLOW, "notebook-pen" to TaskColor.GREEN).forEachIndexed { i, (icon, color) ->
                if (i > 0) Icon(MonoIcons.Chevron, null, tint = c.muted, modifier = Modifier.size(16.dp))
                RoutineIcon(icon, color, 64.dp)
            }
        }
        Text(stringResource(R.string.routine_first), fontSize = 22.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(vertical = 24.dp))
        MonoButton(stringResource(R.string.routine_create), onNew, Kind.STEP, big = true)
    }
}

@Composable
private fun RoutineCard(model: MonoModel, host: AppHost, prefs: Prefs, r: Routine, now: Long, onEdit: () -> Unit, onStarted: () -> Unit) {
    val c = LocalMono.current
    val ctx = LocalContext.current
    val name = r.title(ctx)
    MonoCard {
        Row(Modifier.fillMaxWidth().padding(end = 8.dp), verticalAlignment = Alignment.Top) {
            Column(
                Modifier.weight(1f).clickable(role = Role.Button, onClickLabel = stringResource(R.string.routine_edit), onClick = onEdit).padding(start = 14.dp, top = 14.dp, bottom = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (LocalMono.current.icons != IconMode.OFF) Box(Modifier.padding(end = 14.dp)) { RoutineIcon(r.icon, r.color, 52.dp) }
                    Column {
                        Text(name, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                        // “daily, 07:00 · 21 min”; without either, how many steps there are
                        val parts = listOf(r.schedule(ctx), Day.duration(ctx, r.minutes)).filter { it.isNotEmpty() }
                        Text(
                            if (r.steps.isEmpty()) stringResource(R.string.no_steps) else if (parts.isEmpty()) amount(ctx, r.steps) else parts.joinToString(" · "),
                            color = c.muted, fontSize = 14.sp,
                        )
                        if (r.doneToday(now)) Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(MonoIcons.Check, null, tint = c.muted, modifier = Modifier.padding(end = 4.dp).size(14.dp))
                            Text(stringResource(R.string.done_today), color = c.muted, fontSize = 13.sp)
                        }
                    }
                }
                if (LocalMono.current.icons != IconMode.OFF && r.steps.isNotEmpty()) StepChain(r.steps)
            }
            Row(Modifier.padding(top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                MoreMenu(stringResource(R.string.more_for, name)) { close ->
                    val copy = stringResource(R.string.copy_name, name)
                    MenuItem(stringResource(R.string.duplicate), MonoIcons.Plus) { close(); model.duplicate(r, copy) }
                    if (r.steps.isNotEmpty()) CopyStartLink(host, r, close)
                    val notify = LocalNotify.current
                    MenuItem(stringResource(R.string.delete), MonoIcons.Close, danger = true) {
                        close()
                        notify.show(ctx.getString(R.string.deleted, name), model.deleteRoutine(r))
                    }
                }
                if (r.steps.isNotEmpty()) StartRoutine(model, r, onStarted) { start ->
                    val label = stringResource(R.string.start_named, name)
                    Box(
                        Modifier.size(50.dp).clip(CircleShape).background(c.step).clickable(role = Role.Button, onClick = start).semantics { contentDescription = label }.testTag("startRoutine"),
                        contentAlignment = Alignment.Center,
                    ) { Icon(MonoIcons.Play, null, tint = c.stepFg, modifier = Modifier.size(22.dp)) }
                }
            }
        }
    }
}

@Composable
private fun CopyStartLink(host: AppHost, r: Routine, close: () -> Unit) {
    val ctx = LocalContext.current
    val notify = LocalNotify.current
    MenuItem(stringResource(R.string.start_link), MonoIcons.Next) { close(); host.copy(startLink(r)); notify.show(ctx.getString(R.string.start_link_done), null) }
}

/** Opening it starts the routine, e.g. from the calendar. */
fun startLink(r: Routine): String = "mono-focus:routine=" + r.id

/** The steps of a routine as a row of icons; a step without one is a dot. */
@Composable
private fun StepChain(steps: List<RoutineStep>) {
    val c = LocalMono.current
    val label = amount(LocalContext.current, steps)
    val shown = if (steps.size > 6) 5 else steps.size
    Row(
        Modifier.padding(start = 4.dp).clearAndSetSemantics { contentDescription = label },
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        steps.take(shown).forEachIndexed { i, s ->
            if (i > 0) Box(Modifier.size(12.dp, 2.dp).background(c.line, CircleShape))
            if (IconSet.has(s.icon)) TaskIcon(s.icon!!, c.muted, 20.dp) else Box(Modifier.size(7.dp).background(c.muted, CircleShape))
        }
        if (steps.size > shown) Text("+${steps.size - shown}", color = c.muted, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}

/** Starts right away, or asks for the full or the short version if some steps are optional. */
@Composable
fun StartRoutine(model: MonoModel, r: Routine, onStarted: () -> Unit, before: () -> Unit = {}, button: @Composable (start: () -> Unit) -> Unit) {
    val ctx = LocalContext.current
    var asks by remember { mutableStateOf(false) }
    fun start(short: Boolean) {
        asks = false
        before()
        if (model.startRun(model.routine(r.id) ?: r, short)) onStarted()
    }
    Box {
        button { if (r.hasShort) asks = true else start(false) }
        DropdownMenu(asks, { asks = false }, containerColor = LocalMono.current.panel) {
            MenuItem(stringResource(R.string.start_full, amount(ctx, r.steps)), MonoIcons.Play) { start(false) }
            MenuItem(stringResource(R.string.start_short, amount(ctx, r.shortSteps)), MonoIcons.Skip) { start(true) }
        }
    }
}

/** Start empty or from a template. */
@Composable
private fun NewRoutine(model: MonoModel, onPage: (RoutinePage?) -> Unit) {
    val c = LocalMono.current
    val ctx = LocalContext.current
    val (famous, usual) = remember(Day.locale(ctx)) { RoutineTemplate.all(ctx) }.partition { it.famous }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(stringResource(R.string.new_routine), { onPage(null) })
        LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 32.dp)) {
            item {
                MonoCard {
                    PickRow({ Box(Modifier.size(40.dp).background(c.button, RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) { Icon(MonoIcons.Plus, null, tint = c.fg, modifier = Modifier.size(20.dp)) } },
                        stringResource(R.string.routine_empty), stringResource(R.string.routine_empty_sub)) { onPage(RoutinePage.Edit(Routine(Routine.newId(model.clock.now())), isNew = true)) }
                }
            }
            listOf(Triple(R.string.templates, usual, R.string.templates_sub), Triple(R.string.famous, famous, R.string.famous_sub)).forEach { (title, list, sub) ->
                item {
                    SectionTitle(stringResource(title), Modifier.padding(horizontal = 4.dp))
                    MonoCard {
                        list.forEachIndexed { i, t ->
                            if (i > 0) CardDivider(68)
                            PickRow({ RoutineIcon(t.icon, t.color) }, t.name, t.trigger) { onPage(RoutinePage.Template(t)) }
                        }
                    }
                    Text(stringResource(sub), color = c.muted, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp))
                }
            }
        }
    }
}

@Composable
private fun PickRow(icon: @Composable () -> Unit, title: String, detail: String, onClick: () -> Unit) {
    val c = LocalMono.current
    Row(Modifier.fillMaxWidth().heightIn(min = 64.dp).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        icon()
        Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
            Text(title, fontSize = 16.sp)
            Text(detail, color = c.muted, fontSize = 13.sp)
        }
        Icon(MonoIcons.Chevron, null, tint = c.muted, modifier = Modifier.size(16.dp))
    }
}

/** A template's steps: take all of them or only the ones tapped. */
@Composable
private fun TemplatePage(model: MonoModel, host: AppHost, prefs: Prefs, t: RoutineTemplate, onPage: (RoutinePage?) -> Unit) {
    val c = LocalMono.current
    var picked by remember { mutableStateOf(emptySet<Int>()) }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(t.name, { onPage(RoutinePage.New) })
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 16.dp)) {
            item {
                MonoCard {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        RoutineIcon(t.icon, t.color)
                        Text(t.trigger, color = c.muted, fontSize = 15.sp, modifier = Modifier.padding(start = 14.dp))
                    }
                    t.source?.let { CardDivider(); SourceRow(host, it) }
                }
                SectionTitle(stringResource(R.string.steps), Modifier.padding(horizontal = 4.dp))
                Text(stringResource(R.string.steps_pick), color = c.muted, fontSize = 13.sp, modifier = Modifier.padding(start = 4.dp, end = 4.dp, bottom = 8.dp))
            }
            itemsIndexed(t.steps) { i, s ->
                val on = i in picked
                Row(
                    Modifier.fillMaxWidth().clickable(role = Role.Checkbox) { picked = if (on) picked - i else picked + i }.semantics { selected = on }.padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StepLine(s, prefs, Modifier.weight(1f))
                    Box(Modifier.padding(start = 12.dp).size(24.dp).background(if (on) c.fg else c.button, CircleShape), contentAlignment = Alignment.Center) {
                        if (on) Icon(MonoIcons.Check, null, tint = c.bg, modifier = Modifier.size(14.dp))
                    }
                }
                CardDivider(0)
            }
        }
        MonoButton(
            if (picked.isEmpty()) stringResource(R.string.use_all) else pluralStringResource(R.plurals.use_steps, picked.size, picked.size),
            { onPage(RoutinePage.Edit(t.routine(Routine.newId(model.clock.now()), picked), isNew = true)) }, Kind.STEP,
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp).testTag("useTemplate"), big = true,
        )
    }
}

/** Where a template comes from, with the link to read it up. */
@Composable
fun SourceRow(host: AppHost, source: RoutineSource) {
    val c = LocalMono.current
    val url = source.url
    Column(Modifier.fillMaxWidth().then(if (url != null) Modifier.clickable(role = Role.Button) { host.open(url) } else Modifier).padding(horizontal = 16.dp, vertical = 12.dp)) {
        Text(stringResource(R.string.based_on), color = c.muted, fontSize = 13.sp)
        Text(source.title, fontSize = 14.sp, textDecoration = if (url != null) TextDecoration.Underline else null)
    }
}

/** Icon, text and minutes of a step. */
@Composable
fun StepLine(s: RoutineStep, prefs: Prefs, modifier: Modifier = Modifier) {
    val c = LocalMono.current
    Row(modifier.heightIn(min = 52.dp).padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        if (LocalMono.current.icons != IconMode.OFF && IconSet.has(s.icon)) { TaskIcon(s.icon!!, c.muted); Spacer(Modifier.size(12.dp)) }
        Column(Modifier.weight(1f)) {
            Text(s.text, fontSize = 16.sp)
            if (s.isOptional) Text(stringResource(R.string.optional), color = c.muted, fontSize = 13.sp)
        }
        if (s.minutes > 0) Text(Day.duration(LocalContext.current, s.minutes), color = c.muted, fontSize = 14.sp, modifier = Modifier.padding(start = 12.dp))
    }
}
