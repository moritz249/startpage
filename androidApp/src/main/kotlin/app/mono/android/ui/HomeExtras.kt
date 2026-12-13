package app.mono.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.maxLengthReject
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.text.input.then
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Slider
import androidx.compose.material3.rememberSliderState
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.mono.android.Prefs
import app.mono.android.R
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * Calm view (body.zen in the web app): only the task stays. On by hand with the four-corners button, or by itself after
 * [AUTO_MS] of running focus without a touch. A touch beside the task turns it off (and, during focus, keeps it off until
 * the focus ends); a touch on the task brings everything back for now. The touch that wakes it does nothing else.
 */
@Stable
class Calm {
    var on by mutableStateOf(false)
        private set
    /** Switched on by hand: stays without a running timer. */
    var manual by mutableStateOf(false)
        private set
    /** Switched off during this focus time: no automatic calm view until it ends. */
    var off by mutableStateOf(false)
        private set
    /** Counts touches, so the 30 s start again after each one. */
    var touches by mutableIntStateOf(0)
        private set
    /** Where the task is, in root coordinates. */
    var task: Rect = Rect.Zero

    fun taskPlaced(coords: LayoutCoordinates) { task = coords.boundsInRoot() }

    fun turnOn() { off = false; manual = true; on = true }
    fun auto() { if (!off) on = true }

    /** Off, and during focus not again by itself (zenStop). */
    fun stop(focusing: Boolean) { manual = false; off = focusing; on = false }

    /** Something changed on the home screen (zenWake / renderTimer): [onStage] the task is shown, [focusing] the focus runs. */
    fun sync(onStage: Boolean, focusing: Boolean) {
        if (!onStage) { manual = false; off = false; on = false }
        else if (!focusing) { off = false; if (!manual) on = false }
    }

    /** A touch at [p] (any finger, any screen); true if it only woke the calm view and must do nothing else. */
    fun touched(p: Offset, focusing: Boolean): Boolean {
        touches++
        if (!on) return false
        if (task.contains(p)) { manual = false; on = false } else stop(focusing)
        return true
    }

    companion object { const val AUTO_MS = 30_000L }
}

/** Watches every touch on the screen for [calm], before the buttons see it; swallows the one that wakes the calm view. */
fun Modifier.calmWatch(calm: Calm, focusing: () -> Boolean): Modifier = pointerInput(calm) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        if (!calm.touched(down.position, focusing())) return@awaitEachGesture
        down.consume()
        while (true) {   // the rest of this touch, too
            val e = awaitPointerEvent(PointerEventPass.Initial)
            e.changes.forEach { it.consume() }
            if (e.changes.none { it.pressed }) break
        }
    }
}

/**
 * Two fingers on the home screen change the task size (setTaskScale in the web app): live while pinching, rounded to
 * 5 % when the fingers lift. One finger is left alone, for scrolling and taps.
 */
fun Modifier.pinchToScale(current: () -> Int, onScale: (Int, Boolean) -> Unit): Modifier = pointerInput(Unit) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false)
        var start: Pair<Float, Int>? = null
        var last = current()
        while (true) {
            val e = awaitPointerEvent()
            val fingers = e.changes.filter { it.pressed }
            if (fingers.size >= 2) {
                val gap = hypot(fingers[0].position.x - fingers[1].position.x, fingers[0].position.y - fingers[1].position.y)
                if (start == null) start = gap.coerceAtLeast(1f) to current()
                else {
                    last = (start.second * gap / start.first).roundToInt().coerceIn(Prefs.SCALE_MIN, Prefs.SCALE_MAX)
                    onScale(last, false)
                }
                e.changes.forEach { it.consume() }
            } else if (start != null) {   // a finger lifted: done
                onScale(((last / 5f).roundToInt() * 5).coerceIn(Prefs.SCALE_MIN, Prefs.SCALE_MAX), true)
                start = null
            }
            if (fingers.isEmpty()) break
        }
    }
}

/** Aa at the top right: small A, slider (60–250 %), large A, value (#sizePop). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SizePop(open: Boolean, scale: Int, onDismiss: () -> Unit, onScale: (Int) -> Unit) {
    val c = LocalMono.current
    DropdownMenu(
        expanded = open, onDismissRequest = onDismiss, offset = DpOffset(0.dp, 6.dp),
        containerColor = c.panel, shape = c.cardShape,
    ) {
        Row(Modifier.width(300.dp).padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            fun step(d: Int) = onScale(((scale + d) / 5f).roundToInt().times(5).coerceIn(Prefs.SCALE_MIN, Prefs.SCALE_MAX))
            val smaller = stringResource(R.string.smaller)
            val larger = stringResource(R.string.larger)
            val title = stringResource(R.string.task_size)
            TextButton({ step(-10) }, enabled = scale > Prefs.SCALE_MIN, modifier = Modifier.semantics { contentDescription = smaller }) {
                Text("A", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = c.fg)
            }
            val slider = rememberSliderState(scale.toFloat(), (Prefs.SCALE_MAX - Prefs.SCALE_MIN) / 5 - 1, Prefs.SCALE_MIN.toFloat()..Prefs.SCALE_MAX.toFloat())
            SideEffect { if (slider.value.roundToInt() != scale) slider.value = scale.toFloat() }
            Slider(
                slider, onValueChange = { slider.value = it; onScale((it / 5f).roundToInt() * 5) },
                colors = SliderDefaults.colors(
                    thumbColor = c.fg, activeTrackColor = c.fg, inactiveTrackColor = c.line,
                    activeTickColor = c.fg.copy(alpha = 0f), inactiveTickColor = c.fg.copy(alpha = 0f),
                ),
                modifier = Modifier.weight(1f).semantics { contentDescription = title },
            )
            TextButton({ step(10) }, enabled = scale < Prefs.SCALE_MAX, modifier = Modifier.semantics { contentDescription = larger }) {
                Text("A", fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = c.fg)
            }
            Text("$scale %", fontSize = 13.sp, color = c.muted, modifier = Modifier.widthIn(min = 44.dp), textAlign = TextAlign.End)
        }
    }
}

/** Tap the time → change the durations right there (#tEdit): chips plus a field, focus 1–120, break 1–60 min. */
@Composable
fun TimerEdit(open: Boolean, focusMin: Int, breakMin: Int, onDismiss: () -> Unit, onFocus: (Int) -> Unit, onBreak: (Int) -> Unit) {
    val c = LocalMono.current
    DropdownMenu(
        expanded = open, onDismissRequest = onDismiss, offset = DpOffset(0.dp, 10.dp),
        containerColor = c.panel, shape = c.cardShape,
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DurationRow(stringResource(R.string.focus), listOf(15, 25, 45, 60), focusMin, 120, stringResource(R.string.focus_minutes), onFocus)
            DurationRow(stringResource(R.string.break_mode), listOf(5, 10, 15), breakMin, 60, stringResource(R.string.break_minutes), onBreak)
        }
    }
}

@Composable
private fun DurationRow(label: String, chips: List<Int>, value: Int, max: Int, fieldLabel: String, onSet: (Int) -> Unit) {
    val c = LocalMono.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 14.sp, color = c.muted, modifier = Modifier.width(52.dp))
        Row(Modifier.widthIn(min = 172.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            chips.forEach { m ->
                val on = m == value
                Text(
                    "$m", fontSize = 15.sp, textAlign = TextAlign.Center,
                    color = if (on) c.stepFg else c.fg, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                    modifier = Modifier.clip(c.smallShape)
                        .background(if (on) c.step else c.faint)
                        .clickable(role = Role.Button) { onSet(m) }
                        .semantics { selected = on }
                        .heightIn(min = 40.dp).widthIn(min = 38.dp).padding(horizontal = 6.dp, vertical = 10.dp),
                )
            }
        }
        Spacer(Modifier.size(10.dp))
        NumberField(value, max, fieldLabel, onSet)
        Text(" " + stringResource(R.string.min_short), fontSize = 14.sp, color = c.muted)
    }
}

/** A small number field that applies on Done or when it loses focus; empty or invalid input changes nothing. */
@Composable
private fun NumberField(value: Int, max: Int, label: String, onSet: (Int) -> Unit) {
    val c = LocalMono.current
    val field = remember(value) { TextFieldState(value.toString()) }
    fun apply() {
        val v = field.text.toString().trim().toIntOrNull()
        val n = v?.coerceIn(1, max) ?: value
        field.setTextAndPlaceCursorAtEnd(n.toString())
        if (n != value) onSet(n)
    }
    BasicTextField(
        field, lineLimits = TextFieldLineLimits.SingleLine,
        inputTransformation = InputTransformation.maxLengthReject(3).then {
            if (!asCharSequence().all(Char::isDigit)) revertAllChanges()
        },
        textStyle = TextStyle(fontSize = 15.sp, color = c.fg, textAlign = TextAlign.End),
        cursorBrush = SolidColor(c.fg),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
        onKeyboardAction = { apply() },
        modifier = Modifier.width(56.dp).heightIn(min = 40.dp)
            .border(1.dp, c.line, c.smallShape).padding(horizontal = 8.dp, vertical = 10.dp)
            .onFocusChanged { if (!it.isFocused) apply() }
            .semantics { contentDescription = label },
    )
}
