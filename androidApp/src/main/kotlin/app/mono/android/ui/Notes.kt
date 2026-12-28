package app.mono.android.ui

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.mono.android.NoteFormat
import app.mono.android.R
import mono.board.Board

private fun look(p: NoteFormat.Part, strong: Color, mark: Color): SpanStyle = if (p.isMark) SpanStyle(color = mark) else SpanStyle(
    color = if (NoteFormat.Style.BOLD in p.styles) strong else Color.Unspecified,
    fontWeight = if (NoteFormat.Style.BOLD in p.styles) FontWeight.Bold else null,
    textDecoration = TextDecoration.combine(listOfNotNull(
        TextDecoration.Underline.takeIf { NoteFormat.Style.UNDERLINE in p.styles }, TextDecoration.LineThrough.takeIf { NoteFormat.Style.STRIKE in p.styles },
    )),
)

/** A note as it is read. One plain paragraph may be centred; everything else is a block that begins at the left. */
@Composable
fun NoteText(note: String, modifier: Modifier = Modifier, centered: Boolean = false, most: Int = 12) {
    val c = LocalMono.current
    val lines = remember(note) { NoteFormat.lines(note) }
    fun styled(l: NoteFormat.Line): AnnotatedString = buildAnnotatedString { l.runs.forEach { p -> withStyle(look(p, c.fg, c.muted)) { append(p.text) } } }
    val plain = lines.singleOrNull()?.takeIf { !it.isPoint }
    if (plain != null) {
        Text(styled(plain), color = c.muted, fontSize = 16.sp, textAlign = if (centered) TextAlign.Center else TextAlign.Start, maxLines = 6, overflow = TextOverflow.Ellipsis, modifier = modifier)
        return
    }
    Column(modifier) {
        lines.take(most).forEach { l ->
            Row(Modifier.padding(vertical = 2.dp)) {
                if (l.isPoint) Text("•  ", color = c.muted, fontSize = 16.sp)
                Text(styled(l), color = c.muted, fontSize = 16.sp, maxLines = 4, overflow = TextOverflow.Ellipsis)
            }
        }
        if (lines.size > most) Text("…", color = c.muted)
    }
}

/** Shows the format while typing. Every letter stays in its place: “- ” becomes “• ”, and the marks step back. */
private class NoteLook(private val strong: Color, private val mark: Color) : VisualTransformation {
    override fun filter(text: AnnotatedString) = TransformedText(
        buildAnnotatedString {
            text.text.split("\n").forEachIndexed { i, line ->
                if (i > 0) append("\n")
                val point = line.startsWith("- ") || line.startsWith("• ")
                if (point) append("• ")
                NoteFormat.parts(if (point) line.drop(2) else line).forEach { p -> withStyle(look(p, strong, mark)) { append(p.text) } }
            }
        },
        OffsetMapping.Identity,
    )
}

/** The field for a note, with the buttons for its format below it while it is used. */
@Composable
fun NoteField(note: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    val c = LocalMono.current
    var value by remember { mutableStateOf(TextFieldValue(note)) }
    if (value.text != note) value = TextFieldValue(note, TextRange(note.length))   // changed from outside
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    fun set(e: NoteFormat.Edit) {
        if (e.text.length > Board.NOTE_MAX) return
        value = TextFieldValue(e.text, TextRange(e.start, e.end))
        onChange(e.text)
    }
    val label = stringResource(R.string.note)
    Column(modifier.fillMaxWidth()) {
        Box(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            if (note.isEmpty()) Text(label, color = c.muted, fontSize = 16.sp)
            BasicTextField(
                value = value,
                onValueChange = { new ->
                    if (new.text == value.text) value = new
                    else {
                        val e = NoteFormat.typed(value.text, NoteFormat.Edit(new.text, new.selection.min, new.selection.max))
                        if (e.text == new.text && e.text.length <= Board.NOTE_MAX) { value = new; onChange(new.text) } else set(e)
                    }
                },
                textStyle = TextStyle(color = c.fg, fontSize = 16.sp, lineHeight = 23.sp), cursorBrush = SolidColor(c.fg),
                visualTransformation = remember(c) { NoteLook(c.fg, c.muted.copy(alpha = .45f)) },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences), interactionSource = source,
                modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp).semantics { contentDescription = label },
            )
        }
        if (focused) Row(Modifier.padding(horizontal = 4.dp)) {
            fun edit() = NoteFormat.Edit(value.text, value.selection.min, value.selection.max)
            FormatButton("•", R.string.fmt_list) { set(NoteFormat.togglePoints(edit())) }
            FormatButton("B", R.string.fmt_bold, TextStyle(fontWeight = FontWeight.Bold)) { set(NoteFormat.toggle(edit(), NoteFormat.Style.BOLD)) }
            FormatButton("U", R.string.fmt_underline, TextStyle(textDecoration = TextDecoration.Underline)) { set(NoteFormat.toggle(edit(), NoteFormat.Style.UNDERLINE)) }
            FormatButton("S", R.string.fmt_strike, TextStyle(textDecoration = TextDecoration.LineThrough)) { set(NoteFormat.toggle(edit(), NoteFormat.Style.STRIKE)) }
        }
    }
}

@Composable
private fun FormatButton(letter: String, label: Int, style: TextStyle = TextStyle.Default, onClick: () -> Unit) {
    val name = stringResource(label)
    TextButton(onClick, Modifier.semantics { contentDescription = name }) { Text(letter, style = style, fontSize = 18.sp, color = LocalMono.current.fg) }
}
