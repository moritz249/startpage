package app.mono.android.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.mono.android.R
import mono.model.Column as BoardColumn
import java.text.DateFormat
import java.util.Calendar

/** mm:ss, rounded up like the web app. */
fun fmtTime(ms: Long): String {
    val s = (ms + 999) / 1000
    return "%02d:%02d".format(s / 60, s % 60)
}

/** Readable focus time: “25 min”, “1 h 5 min”; nothing under a minute (while it runs: “< 1 min”). */
@Composable
fun durText(ms: Long, live: Boolean = false): String {
    val m = (ms / 60_000).toInt()
    if (m < 1) return if (live) stringResource(R.string.lt1) else ""
    if (m < 60) return stringResource(R.string.mins, m)
    val h = stringResource(R.string.hours, m / 60)
    return if (m % 60 == 0) h else h + " " + stringResource(R.string.mins, m % 60)
}

/** “today”, “yesterday” or a short date. */
@Composable
fun whenText(at: Long, now: Long): String {
    fun day(t: Long) = Calendar.getInstance().apply {
        timeInMillis = t; set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val days = Math.round((day(now) - day(at)) / 86_400_000.0)
    return when (days) {
        0L -> stringResource(R.string.today)
        1L -> stringResource(R.string.yesterday)
        else -> DateFormat.getDateInstance(DateFormat.MEDIUM).format(at)
    }
}

@Composable
fun columnName(c: BoardColumn): String = stringResource(
    when (c) {
        BoardColumn.NOW -> R.string.now
        BoardColumn.BACKLOG -> R.string.backlog
        BoardColumn.LATER -> R.string.later
    },
)

/** An icon button with a label for screen readers, at least 48 dp. */
@Composable
fun MonoIconButton(icon: ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    IconButton(onClick = onClick, modifier = modifier.size(48.dp), enabled = enabled) {
        Icon(icon, contentDescription = label, modifier = Modifier.size(22.dp))
    }
}

/** Header row of a sub-screen: back, title, optional action. */
@Composable
fun ScreenHeader(title: String, onBack: () -> Unit, action: @Composable () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        MonoIconButton(MonoIcons.Back, stringResource(R.string.back), onBack)
        Text(
            title, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, fontFamily = LocalMono.current.displayFont,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        action()
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp,
        color = LocalMono.current.muted, fontFamily = LocalMono.current.labelFont, modifier = modifier.padding(top = 20.dp, bottom = 6.dp).semantics { heading() },
    )
}

/** A dialog with one text field (rename, note). */
@Composable
fun TextDialog(
    title: String, initial: String, onDismiss: () -> Unit, onSave: (String) -> Unit,
    placeholder: String = "", singleLine: Boolean = true, maxLength: Int = Int.MAX_VALUE,
) {
    var value by remember { mutableStateOf(TextFieldValue(initial, TextRange(initial.length))) }
    val focus = remember { FocusRequester() }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, maxLines = 2) },
        text = {
            Box {
                OutlinedTextField(
                    value = value,
                    onValueChange = { if (it.text.length <= maxLength) value = it },
                    singleLine = singleLine,
                    minLines = if (singleLine) 1 else 4,
                    placeholder = { Text(placeholder) },
                    shape = LocalMono.current.buttonShape,
                    colors = monoFieldColors(),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).focusRequester(focus),
                )
            }
            LaunchedEffect(Unit) { focus.requestFocus() }
        },
        confirmButton = { MonoButton(stringResource(R.string.save), { onSave(value.text) }, Kind.STEP) },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel), color = LocalMono.current.fg) } },
        containerColor = LocalMono.current.panel,
        shape = LocalMono.current.cardShape,
    )
}

@Composable
fun Centered(content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        content()
    }
}
