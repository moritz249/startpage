package app.mono.android.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.mono.android.Day
import app.mono.android.MonoModel
import app.mono.android.Prefs
import app.mono.android.R
import app.mono.android.clock
import app.mono.android.title
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import mono.routine.RoutineRun
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * A running routine on Start: one step, large, with its own timer, and below it back, done and skip. The tab bar is gone
 * meanwhile; the arrow at the top or pulling the step down leads to the board, the bar on the other tabs back in. Everything
 * else is behind ⋯.
 */
@Composable
fun RunScreen(model: MonoModel, run: RoutineRun, prefs: Prefs, now: Long, onLeave: () -> Unit) {
    val c = LocalMono.current
    val ctx = LocalContext.current
    var options by remember { mutableStateOf(false) }
    val routine = model.routine(run.routineId)
    val name = routine?.title(ctx) ?: stringResource(R.string.routine)
    val color = routine?.color?.color()

    LaunchedEffect(run.endsAt, prefs.runTimer) {
        if (!prefs.runTimer || run.isFinished || run.endsAt <= model.clock.now()) return@LaunchedEffect
        delay(run.endsAt - model.clock.now())
        if (prefs.readSteps) model.voice?.say(ctx.getString(R.string.time_up))
    }
    /** A double tap must not take the next step along, too. */
    fun advance(done: Boolean) { if (model.clock.now() - run.stepAt > 600) model.advanceRun(done) }

    val scroll = rememberScrollState()
    val pull = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val leave by rememberUpdatedState(onLeave)

    // Rises with every step
    val level by animateFloatAsState(if (run.isFinished) 1f else run.index / run.steps.size.toFloat(), tween(800), label = "water")
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().fillMaxHeight(level).background((color ?: c.step).copy(alpha = .12f)))
        Column(
            Modifier.fillMaxSize().pullDown(scroll, onPull = { scope.launch { pull.snapTo(it) } }, onBack = { scope.launch { pull.animateTo(0f) } }, onLeave = { leave() })
                .graphicsLayer { translationY = pull.value }.padding(horizontal = 20.dp).padding(bottom = 16.dp),
        ) {
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                RoundButton(MonoIcons.Down, stringResource(R.string.run_leave), onLeave)
                // The name and the step are only read out: the dashes show them, too
                val place = if (run.isFinished) name else name + ", " + stringResource(R.string.step_of, run.index + 1, run.steps.size)
                Row(Modifier.weight(1f).clearAndSetSemantics { contentDescription = place }, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    run.steps.indices.forEach { i ->
                        val mark = run.marks.getOrNull(i)
                        Box(Modifier.weight(1f).height(4.dp).background(if (mark == null) c.line else if (mark.done) c.fg else c.muted, CircleShape))
                    }
                }
                if (!run.isFinished) RoundButton(MonoIcons.More, stringResource(R.string.options), { options = true })
            }
            BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                Column(
                    Modifier.fillMaxWidth().verticalScroll(scroll).heightIn(min = maxHeight).padding(vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
                ) {
                    if (run.isFinished) Summary(run, prefs, color ?: c.fg) else {
                        if (c.icons != IconMode.OFF && IconSet.has(run.step.icon)) TaskIcon(run.step.icon!!, color ?: c.fg, (52 * prefs.runScale / 100).dp)
                        TaskText(run.step.text, prefs.runScale, Modifier.testTag("runText"))
                        if (prefs.runTimer && run.stepMs > 0) {
                            val time = run.clock(now)
                            val label = stringResource(if (run.isPaused) R.string.resume else R.string.hold)
                            ClockCapsule(
                                !run.isPaused, time, muted = run.isPaused || run.remaining(now) <= 0,
                                modifier = Modifier.clickable(role = Role.Button) { model.toggleRun() }.semantics { contentDescription = label; stateDescription = time },
                            )
                        }
                        if (prefs.runNext) Text(run.next?.let { stringResource(R.string.then, it.text) } ?: stringResource(R.string.last_step), color = c.muted, fontSize = 15.sp, textAlign = TextAlign.Center)
                    }
                }
            }
            if (run.isFinished) Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MonoButton(stringResource(R.string.close), { model.closeRun() }, Kind.STEP, Modifier.fillMaxWidth().testTag("closeRun"), big = true)
                val n = run.skippedCount
                if (n > 0) MonoButton(pluralStringResource(R.plurals.catch_up, n, n), { model.catchUpRun() }, Kind.NEUTRAL, Modifier.fillMaxWidth())
                MonoButton(stringResource(R.string.step_back), { model.backInRun() }, Kind.NEUTRAL, Modifier.fillMaxWidth())
            } else Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                RoundButton(MonoIcons.Previous, stringResource(R.string.step_back), { model.backInRun() }, size = 56, enabled = run.index > 0)
                MonoButton(stringResource(R.string.done_btn), { advance(true) }, Kind.STEP, Modifier.weight(1f).testTag("stepDone"), icon = MonoIcons.Check, emoji = "✅", big = true)
                RoundButton(MonoIcons.Next, stringResource(R.string.skip), { advance(false) }, size = 56)
            }
        }
    }
    if (options) RunSheet(model, run, prefs, name) { options = false }
}

/**
 * Pulling the step down leaves it, with nothing left to scroll back to. It only watches the finger: buttons and scrolling below it
 * stay as they are, and a button lets go by itself once the finger has left it.
 */
private fun Modifier.pullDown(scroll: ScrollState, onPull: (Float) -> Unit, onBack: () -> Unit, onLeave: () -> Unit): Modifier = pointerInput(scroll) {
    val far = 110.dp.toPx()
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        if (scroll.value > 0) return@awaitEachGesture
        var pulling = false
        var dy = 0f
        try {
            while (true) {
                val change = awaitPointerEvent(PointerEventPass.Initial).changes.singleOrNull() ?: break
                val d = change.position - down.position
                if (!pulling && d.getDistance() > viewConfiguration.touchSlop) {
                    if (d.y <= abs(d.x)) return@awaitEachGesture
                    pulling = true
                }
                dy = d.y.coerceAtLeast(0f)
                if (!change.pressed) {
                    if (pulling && dy > far) return@awaitEachGesture onLeave()
                    break
                }
                if (pulling) onPull(dy)
            }
        } finally {
            if (pulling) onBack()   // also when Android takes the gesture away
        }
    }
}

@Composable
private fun Summary(run: RoutineRun, prefs: Prefs, tint: androidx.compose.ui.graphics.Color) {
    val c = LocalMono.current
    val ctx = LocalContext.current
    Box(Modifier.size(48.dp).background(tint, CircleShape), contentAlignment = Alignment.Center) { Icon(MonoIcons.Check, null, tint = c.bg, modifier = Modifier.size(28.dp)) }
    TaskText(stringResource(R.string.all_done), prefs.runScale)
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        val time = Day.duration(ctx, ((run.finishedAt - run.startedAt + 30_000) / 60_000).toInt())
        Text(listOf(pluralStringResource(R.plurals.steps_done, run.doneCount, run.doneCount), time).filter { it.isNotEmpty() }.joinToString(" · "), fontSize = 15.sp)
        // Only the steps that had a time and were done count
        val timed = run.steps.zip(run.marks).filter { (s, m) -> s.minutes > 0 && m.done }
        if (timed.isNotEmpty()) {
            val over = timed.sumOf { (s, m) -> m.ms - s.minutes * 60_000L }
            val minutes = (abs(over) / 60_000.0).roundToInt()
            val text = Day.duration(ctx, minutes)
            Text(if (minutes == 0) stringResource(R.string.on_plan) else stringResource(if (over < 0) R.string.faster else R.string.longer, text), color = c.muted, fontSize = 15.sp)
        }
    }
    Column(Modifier.fillMaxWidth()) {
        run.marks.forEachIndexed { i, m ->
            Row(Modifier.fillMaxWidth().heightIn(min = 36.dp).semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically) {
                Text(run.steps[i].text, color = if (m.done) c.fg else c.muted, fontSize = 15.sp, modifier = Modifier.weight(1f).padding(end = 12.dp))
                Text(if (m.done) Day.countdown(m.ms / 1000) else stringResource(R.string.skipped), color = c.muted, fontSize = 15.sp, style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum"))
            }
        }
    }
}

/** What a running routine shows, how large, and its end. */
@Composable
private fun RunSheet(model: MonoModel, run: RoutineRun, prefs: Prefs, name: String, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    val notify = LocalNotify.current
    FormSheet(stringResource(R.string.view), onDismiss, onCancel = null, action = stringResource(R.string.ok), enabled = true, onAction = onDismiss) {
        MonoCard {
            RunOptions(prefs) { title, on, change ->
                SwitchRow(title, on) { v ->
                    model.settings.update { it.change(v) }
                    if (model.prefs.value.readSteps != prefs.readSteps) model.sayStep()
                }
            }
            CardDivider()
            Column(Modifier.padding(start = 16.dp)) {
                if (prefs.runTimer && !run.isFinished && run.stepMs > 0) {
                    val minutes = ((run.stepMs + 30_000) / 60_000).toInt()
                    Stepper(stringResource(R.string.this_step), minutes, 1, mono.routine.Routines.MAX_MINUTES) { v -> model.changeRun { if (v > minutes) addMinute(it) else removeMinute(it) } }
                }
                Stepper(stringResource(R.string.text_size), prefs.runScale, Prefs.SCALE_MIN, Prefs.SCALE_MAX, step = 10, suffix = " %") { v -> model.settings.update { it.copy(runScale = v) } }
            }
        }
        MonoCard {
            ActionRow(stringResource(R.string.run_end), danger = true) {
                onDismiss()
                model.closeRun()
                notify.show(ctx.getString(R.string.run_ended, name)) { model.settings.setRun(run) }
            }
        }
    }
}

/** On the other tabs: a bar with the running step that leads back to it. */
@Composable
fun RunBar(run: RoutineRun, prefs: Prefs, now: Long, onOpen: () -> Unit) {
    val c = LocalMono.current
    val shape = RoundedCornerShape(14.dp)
    Row(
        Modifier.fillMaxWidth().background(c.bg).padding(horizontal = 16.dp).padding(bottom = 8.dp).heightIn(min = 48.dp).clip(shape).background(c.panel).border(1.dp, c.line, shape)
            .clickable(role = Role.Button, onClickLabel = stringResource(R.string.run_open), onClick = onOpen).padding(horizontal = 16.dp).testTag("runBar"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(MonoIcons.Repeat, null, tint = c.muted, modifier = Modifier.size(18.dp))
        Text(
            if (run.isFinished) stringResource(R.string.all_done) else run.step.text, fontSize = 15.sp, fontWeight = FontWeight.Medium,
            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
        )
        if (prefs.runTimer && !run.isFinished && run.stepMs > 0) Text(run.clock(now), color = c.muted, fontSize = 15.sp, style = LocalTextStyle.current.copy(fontFeatureSettings = "tnum"))
    }
}
