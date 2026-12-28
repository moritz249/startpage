package app.mono.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Surface
import androidx.compose.ui.graphics.Color
import app.mono.android.Prefs
import androidx.compose.material3.Switch
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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
        BoardColumn.NEXT -> R.string.backlog
        BoardColumn.SOMEDAY -> R.string.later
    },
)

/** An icon button with a label for screen readers, at least 48 dp. */
@Composable
fun MonoIconButton(icon: ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, tint: Color = LocalContentColor.current, size: Int = 22) {
    IconButton(onClick = onClick, modifier = modifier.size(48.dp), enabled = enabled) {
        Icon(icon, contentDescription = label, tint = if (enabled) tint else tint.copy(alpha = .35f), modifier = Modifier.size(size.dp))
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

/** A page of its own over everything: pickers that need the whole screen. */
@Composable
fun FullDialog(title: String, onDismiss: () -> Unit, action: @Composable () -> Unit = {}, content: @Composable ColumnScope.() -> Unit) {
    val c = LocalMono.current
    Dialog(onDismiss, DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Surface(Modifier.fillMaxSize(), color = c.bg, contentColor = c.fg) {
            Column(Modifier.safeDrawingPadding()) {
                ScreenHeader(title, onDismiss, action)
                content()
            }
        }
    }
}

/** Closing something would lose what was typed. */
@Composable
fun DiscardDialog(question: Int, onKeep: () -> Unit, onDiscard: () -> Unit) = AlertDialog(
    onDismissRequest = onKeep,
    title = { Text(stringResource(question)) },
    confirmButton = { TextButton(onClick = onDiscard) { Text(stringResource(R.string.discard), color = LocalMono.current.danger) } },
    dismissButton = { TextButton(onClick = onKeep) { Text(stringResource(R.string.keep_editing), color = LocalMono.current.fg) } },
    containerColor = LocalMono.current.panel,
)

/** A switch with its name; the whole row can be tapped. */
@Composable
fun SwitchRow(title: String, checked: Boolean, modifier: Modifier = Modifier, onChange: (Boolean) -> Unit) = Row(
    modifier.fillMaxWidth().heightIn(min = 52.dp).toggleable(checked, role = Role.Switch, onValueChange = onChange).padding(horizontal = 16.dp),
    verticalAlignment = Alignment.CenterVertically,
) {
    Text(title, fontSize = 16.sp, modifier = Modifier.weight(1f).padding(end = 12.dp))
    Switch(checked = checked, onCheckedChange = null, colors = monoSwitchColors())
}

/** A row that opens something or does something. */
@Composable
fun ActionRow(title: String, danger: Boolean = false, onClick: () -> Unit) = Row(
    Modifier.fillMaxWidth().heightIn(min = 52.dp).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 16.dp),
    verticalAlignment = Alignment.CenterVertically,
) { Text(title, fontSize = 16.sp, color = if (danger) LocalMono.current.danger else LocalMono.current.fg) }

/** The menu ⋯ of a screen. [content] gets a function that closes it. */
@Composable
fun MoreMenu(label: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.(() -> Unit) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        MonoIconButton(MonoIcons.More, label, { open = true })
        DropdownMenu(expanded = open, onDismissRequest = { open = false }, containerColor = LocalMono.current.panel) { content { open = false } }
    }
}

@Composable
fun MenuItem(text: String, icon: ImageVector? = null, danger: Boolean = false, onClick: () -> Unit) {
    val c = LocalMono.current
    DropdownMenuItem(
        text = { Text(text, color = if (danger) c.danger else c.fg, fontSize = 15.sp) }, onClick = onClick,
        leadingIcon = icon?.let { i -> { Icon(i, null, tint = if (danger) c.danger else c.muted, modifier = Modifier.size(18.dp)) } },
    )
}

/** An option in a menu; the check mark says that it is on. The menu stays open. */
@Composable
fun MenuCheck(text: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val c = LocalMono.current
    DropdownMenuItem(
        text = { Text(text, color = c.fg, fontSize = 15.sp) }, onClick = { onChange(!checked) },
        leadingIcon = { if (checked) Icon(MonoIcons.Check, null, tint = c.fg, modifier = Modifier.size(18.dp)) },
        modifier = Modifier.semantics { toggleableState = ToggleableState(checked) },
    )
}

/** How an option is drawn: as a line in a menu or as a row in the settings. The last parameter changes the settings. */
typealias OptionRow = @Composable (title: String, on: Boolean, change: Prefs.(Boolean) -> Prefs) -> Unit

/** A chip that is filled when it is on: days, filters. */
@Composable
fun Chip(text: String, on: Boolean, modifier: Modifier = Modifier, pad: Int = 8, onClick: () -> Unit) {
    val c = LocalMono.current
    Box(
        modifier.heightIn(min = 44.dp).clip(RoundedCornerShape(12.dp)).background(if (on) c.fg else c.button)
            .clickable(role = Role.Button, onClick = onClick).semantics { selected = on }.padding(horizontal = pad.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text, color = if (on) c.bg else c.fg, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis) }
}
