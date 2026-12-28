package app.mono.android.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.mono.android.Day
import app.mono.android.MonoModel
import app.mono.android.Prefs
import app.mono.android.R
import app.mono.android.title
import kotlinx.coroutines.delay
import mono.routine.Routine
import mono.routine.RoutineStep
import mono.routine.Routines

/** Name, schedule, steps and icon of a routine. Everything is saved by itself; a new one without any content isn't. */
@Composable
fun RoutineEditor(model: MonoModel, host: AppHost, prefs: Prefs, routine: Routine, isNew: Boolean, onClose: () -> Unit, onStarted: () -> Unit) {
    val c = LocalMono.current
    val ctx = LocalContext.current
    val notify = LocalNotify.current
    var draft by remember { mutableStateOf(routine) }
    var newStep by remember { mutableStateOf("") }
    var editing by remember { mutableStateOf<Int?>(null) }
    var timing by remember { mutableStateOf(false) }
    var deleted by remember { mutableStateOf(false) }

    fun save() { if (!deleted && (draft.name.isNotBlank() || draft.steps.isNotEmpty())) model.save(draft) }
    fun addStep() {
        val text = newStep.trim()
        newStep = ""
        if (text.isNotEmpty()) draft = draft.copy(steps = draft.steps + RoutineStep(text))
    }
    // Not on every letter: each saving is also synced
    LaunchedEffect(draft) { delay(600); save() }
    val finish by rememberUpdatedState { addStep(); save() }
    DisposableEffect(Unit) { onDispose { finish() } }

    Column(Modifier.fillMaxSize().imePadding()) {
        ScreenHeader(stringResource(if (isNew) R.string.new_routine else R.string.routine), onClose)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp)) {
            MonoCard {
                LineField(draft.name, stringResource(R.string.routine_name_ph), "routineName", strong = true) { draft = draft.copy(name = it) }
                CardDivider()
                LineField(draft.trigger, stringResource(R.string.routine_when_ph), "routineWhen") { draft = draft.copy(trigger = it) }
            }
            Foot(R.string.routine_saved)

            SectionTitle(stringResource(R.string.steps), Modifier.padding(horizontal = 4.dp))
            MonoCard {
                draft.steps.forEachIndexed { i, s ->
                    if (i > 0) CardDivider()
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        StepLine(s, prefs, Modifier.weight(1f).clickable(role = Role.Button, onClickLabel = stringResource(R.string.step_edit)) { editing = i }.padding(start = 16.dp))
                        MoreMenu(stringResource(R.string.more_for, s.text)) { close ->
                            fun move(by: Int) { close(); draft = draft.copy(steps = draft.steps.toMutableList().apply { add(i + by, removeAt(i)) }) }
                            if (i > 0) MenuItem(stringResource(R.string.move_up), MonoIcons.Up) { move(-1) }
                            if (i < draft.steps.lastIndex) MenuItem(stringResource(R.string.move_down), MonoIcons.Down) { move(1) }
                            MenuItem(stringResource(R.string.step_remove), MonoIcons.Close, danger = true) { close(); draft = draft.copy(steps = draft.steps.filterIndexed { k, _ -> k != i }) }
                        }
                    }
                }
                if (draft.steps.isNotEmpty()) CardDivider()
                LineField(newStep, stringResource(R.string.step_add), "addStep", onDone = { addStep() }) { newStep = it }
            }
            Foot(R.string.steps_hint)

            SectionTitle(stringResource(R.string.weekdays), Modifier.padding(horizontal = 4.dp))
            MonoCard {
                Row(Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Day.weekdays(ctx).forEach { (day, name) ->
                        val on = day in draft.days
                        Chip(name, on, Modifier.weight(1f), pad = 2) { draft = draft.copy(days = (if (on) draft.days - day else draft.days + day).sorted()) }
                    }
                }
                CardDivider()
                SwitchRow(stringResource(R.string.due_time), draft.time != null) { draft = draft.copy(time = if (it) "08:00" else null) }
                draft.time?.let { ValueRow(stringResource(R.string.routine_at), Day.clock(ctx, it)) { timing = true } }
            }
            Foot(R.string.weekdays_hint)

            SectionTitle(stringResource(R.string.icon_color), Modifier.padding(horizontal = 4.dp))
            MonoCard {
                if (LocalMono.current.icons != IconMode.OFF) { IconRow(draft.icon, draft.color) { draft = draft.copy(icon = it) }; CardDivider() }
                ColorRow(draft.color) { draft = draft.copy(color = it) }
            }
            draft.source?.let { Column(Modifier.padding(top = 20.dp)) { MonoCard { SourceRow(host, it) } } }
            if (model.routine(draft.id) != null) Column(Modifier.padding(top = 20.dp)) {
                MonoCard {
                    if (draft.steps.isNotEmpty()) {
                        ActionRow(stringResource(R.string.start_link)) { host.copy(startLink(draft)); notify.show(ctx.getString(R.string.start_link_done), null) }
                        CardDivider()
                    }
                    ActionRow(stringResource(R.string.routine_delete), danger = true) {
                        deleted = true
                        notify.show(ctx.getString(R.string.deleted, draft.title(ctx)), model.deleteRoutine(draft))
                        onClose()
                    }
                }
            }
        }
        if (draft.steps.isNotEmpty()) StartRoutine(model, draft, onStarted, before = { addStep(); save() }) { start ->
            MonoButton(stringResource(R.string.routine_start), start, Kind.STEP, Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp).testTag("startThisRoutine"), icon = MonoIcons.Play, big = true)
        }
    }
    editing?.let { i ->
        draft.steps.getOrNull(i)?.let { step ->
            StepSheet(step, prefs, { editing = null }) { new ->
                draft = draft.copy(steps = draft.steps.mapIndexedNotNull { k, s -> if (k == i) new else s })
                editing = null
            }
        }
    }
    if (timing) TimeDialog(draft.time ?: "08:00", { timing = false }) { draft = draft.copy(time = it) }
}

@Composable
private fun Foot(text: Int) =
    Text(stringResource(text), color = LocalMono.current.muted, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp))

/** A row with a value that opens a choice. */
@Composable
fun ValueRow(title: String, value: String, onClick: () -> Unit) = Row(
    Modifier.fillMaxWidth().heightIn(min = 52.dp).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 16.dp),
    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween,
) {
    Text(title, fontSize = 16.sp)
    Text(value, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
}

/** A line of text in a card, without a frame of its own. */
@Composable
private fun LineField(value: String, hint: String, tag: String, strong: Boolean = false, onDone: (() -> Unit)? = null, onChange: (String) -> Unit) {
    val c = LocalMono.current
    val size = if (strong) 19.sp else 16.sp
    BasicTextField(
        value, onChange, singleLine = true, cursorBrush = SolidColor(c.fg),
        textStyle = TextStyle(color = c.fg, fontSize = size, fontWeight = if (strong) FontWeight.SemiBold else FontWeight.Normal),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = if (onDone != null) ImeAction.Next else ImeAction.Done),
        // Return adds the step and stays in the field for the next one
        keyboardActions = if (onDone != null) KeyboardActions(onNext = { onDone() }) else KeyboardActions.Default,
        decorationBox = { field ->
            androidx.compose.foundation.layout.Box(Modifier.heightIn(min = 52.dp).padding(horizontal = 16.dp, vertical = 14.dp), contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) Text(hint, color = c.muted, fontSize = size)
                field()
            }
        },
        modifier = Modifier.fillMaxWidth().testTag(tag).semantics { contentDescription = hint },
    )
}

/** One step: text, minutes, icon, and whether the short version leaves it out. [onDone] with null removes it. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StepSheet(before: RoutineStep, prefs: Prefs, onDismiss: () -> Unit, onDone: (RoutineStep?) -> Unit) {
    var step by remember { mutableStateOf(before) }
    var asks by remember { mutableStateOf(false) }
    val text = step.text.trim()
    val ctx = LocalContext.current
    FormSheet(
        stringResource(R.string.step), { if (text.isEmpty()) onDismiss() else onDone(step.copy(text = text)) }, onCancel = { if (step == before) onDismiss() else asks = true },
        action = stringResource(R.string.save), enabled = text.isNotEmpty(), onAction = { onDone(step.copy(text = text)) },
    ) {
        MonoCard { LineField(step.text, stringResource(R.string.step), "stepText") { step = step.copy(text = it) } }
        MonoCard {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                Stepper(stringResource(R.string.minutes_title), step.minutes, 0, Routines.MAX_MINUTES) { step = step.copy(minutes = it) }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0, 1, 2, 5, 10, 15, 20, 30, 45, 60).forEach { m ->
                        Chip(if (m == 0) stringResource(R.string.no_timer) else Day.duration(ctx, m), step.minutes == m, pad = 14) { step = step.copy(minutes = m) }
                    }
                }
            }
        }
        MonoCard {
            if (LocalMono.current.icons != IconMode.OFF) { IconRow(step.icon, null) { step = step.copy(icon = it) }; CardDivider() }
            SwitchRow(stringResource(R.string.optional), step.isOptional) { step = step.copy(isOptional = it) }
        }
        Foot(R.string.optional_hint)
        MonoCard { ActionRow(stringResource(R.string.step_remove), danger = true) { onDone(null) } }
    }
    if (asks) DiscardDialog(R.string.discard_changes, { asks = false }, onDismiss)
}
