package app.mono.android.ui

import android.content.res.AssetManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextOverflow
import app.mono.android.Day
import app.mono.android.R
import app.mono.android.str
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import mono.model.TaskColor
import java.text.Normalizer

/**
 * The icons for tasks and routines: the web app's selection from Lucide, generated into iosApp/Mono/Data/icons.json by
 * tests/app-data.mjs; both phone apps use the file. What is saved and synced is the name.
 */
object IconSet {
    class Info(val name: String, val de: String, val en: String, val words: List<String>, val line: String, val fill: String?, val emoji: String?)

    /** Set once by the application. */
    lateinit var assets: AssetManager

    val all: List<Info> by lazy {
        (Json.parseToJsonElement(assets.open("icons.json").use { it.reader().readText() }) as JsonArray).map { e ->
            val o = e as JsonObject
            Info(o.str("name").orEmpty(), o.str("de").orEmpty(), o.str("en").orEmpty(), o.str("words").orEmpty().split(" "), o.str("line").orEmpty(), o.str("fill"), o.str("emoji"))
        }
    }
    private val byName by lazy { all.associateBy { it.name } }
    private val drawn = HashMap<String, ImageVector>()

    fun has(name: String?): Boolean = name != null && name in byName
    fun find(name: String): Info? = byName[name]

    fun vector(name: String): ImageVector? = drawn[name] ?: byName[name]?.let { i ->
        ImageVector.Builder(defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f).apply {
            addPath(
                addPathNodes(i.line), stroke = SolidColor(Color.Black), strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round,
            )
            i.fill?.let { addPath(addPathNodes(it), fill = SolidColor(Color.Black)) }
        }.build().also { drawn[name] = it }
    }

    private val MARKS = Regex("\\p{Mn}+")

    /** Every word typed must begin a word of the icon, so that “sport” doesn't find “transport”. */
    fun search(text: String): List<Info> {
        val typed = Normalizer.normalize(text.lowercase(), Normalizer.Form.NFD).replace(MARKS, "").replace("ß", "ss").split(" ").filter { it.isNotEmpty() }
        return if (typed.isEmpty()) all else all.filter { i -> typed.all { t -> i.words.any { it.startsWith(t) } } }
    }
}

/** One icon of a task or routine. A name this version doesn't know shows nothing. */
@Composable
fun TaskIcon(name: String, tint: Color, size: Dp = 20.dp, modifier: Modifier = Modifier) {
    val emoji = if (LocalMono.current.icons == IconMode.EMOJI) IconSet.find(name)?.emoji else null
    // As large as the drawing, whatever font size the phone is set to
    if (emoji != null) Box(modifier.size(size).clearAndSetSemantics {}, contentAlignment = Alignment.Center) {
        val letters = with(LocalDensity.current) { (size * .8f).toSp() }
        Text(emoji, fontSize = letters, lineHeight = letters, maxLines = 1, softWrap = false, overflow = TextOverflow.Visible)
    } else IconSet.vector(name)?.let { Icon(it, null, tint = tint, modifier = modifier.size(size)) }
}

@Composable
fun iconLabel(i: IconSet.Info): String = if (Day.locale(LocalContext.current).language == "de") i.de else i.en

/** All icons with a search field; a tap picks one and closes the page. */
@Composable
fun IconPicker(current: String?, color: TaskColor?, onDismiss: () -> Unit, onPick: (String?) -> Unit) {
    val c = LocalMono.current
    var search by remember { mutableStateOf("") }
    FullDialog(
        stringResource(R.string.icon), onDismiss,
        action = { if (current != null) TextButton({ onPick(null); onDismiss() }) { Text(stringResource(R.string.icon_none), color = c.fg) } },
    ) {
        OutlinedTextField(
            value = search, onValueChange = { search = it }, singleLine = true, shape = c.buttonShape, colors = monoFieldColors(),
            placeholder = { Text(stringResource(R.string.icon_search)) }, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        )
        val found = remember(search) { IconSet.search(search) }
        if (found.isEmpty()) Text(stringResource(R.string.icon_not_found), color = c.muted, modifier = Modifier.padding(24.dp))
        LazyVerticalGrid(
            GridCells.Adaptive(52.dp), Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(found, key = { it.name }) { i ->
                val label = iconLabel(i)
                Box(
                    Modifier.heightIn(min = 52.dp).clip(RoundedCornerShape(10.dp)).background(if (i.name == current) c.selected else Color.Transparent)
                        .clickable(role = Role.Button) { onPick(i.name); onDismiss() }
                        .semantics { contentDescription = label; selected = i.name == current },
                    contentAlignment = Alignment.Center,
                ) { TaskIcon(i.name, color?.color() ?: c.fg, 26.dp) }
            }
        }
    }
}

/** The row in a form that shows the icon and opens the picker. */
@Composable
fun IconRow(icon: String?, color: TaskColor?, onPick: (String?) -> Unit) {
    val c = LocalMono.current
    var picking by remember { mutableStateOf(false) }
    Row(
        Modifier.fillMaxWidth().heightIn(min = 52.dp).clickable(role = Role.Button) { picking = true }.padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(R.string.icon), fontSize = 16.sp, modifier = Modifier.weight(1f))
        if (icon != null && IconSet.has(icon)) TaskIcon(icon, color?.color() ?: c.fg, 24.dp)
        else Text(stringResource(R.string.none), color = c.muted, fontSize = 15.sp)
        Icon(MonoIcons.Chevron, null, tint = c.muted, modifier = Modifier.padding(start = 8.dp).size(18.dp))
    }
    if (picking) IconPicker(icon, color, { picking = false }, onPick)
}

/** The colours for tasks and routines in one row, first “no colour”. */
@Composable
fun ColorRow(selected: TaskColor?, onPick: (TaskColor?) -> Unit) {
    val c = LocalMono.current
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
        (listOf<TaskColor?>(null) + TaskColor.entries).forEach { color ->
            val on = color == selected
            val label = if (color == null) stringResource(R.string.color_none) else colorName(color)
            Box(
                Modifier.weight(1f).heightIn(min = 52.dp).clickable(role = Role.RadioButton) { onPick(color) }
                    .semantics { contentDescription = label; this.selected = on },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier.size(30.dp).then(if (color == null) Modifier.border(1.5.dp, c.muted, CircleShape) else Modifier.background(color.color(), CircleShape)),
                    contentAlignment = Alignment.Center,
                ) { if (on) Icon(MonoIcons.Check, null, tint = if (color == null) c.fg else Color.White, modifier = Modifier.size(16.dp)) }
            }
        }
    }
}

/** The icon on a tile tinted in the routine's colour. */
@Composable
fun RoutineIcon(icon: String?, color: TaskColor?, size: Dp = 40.dp) {
    val c = LocalMono.current
    Box(
        Modifier.size(size).background(color?.color()?.copy(alpha = .16f) ?: c.button, RoundedCornerShape(size / 4)),
        contentAlignment = Alignment.Center,
    ) {
        val tint = color?.color() ?: c.fg
        if (icon != null && IconSet.has(icon)) TaskIcon(icon, tint, size * .55f) else Icon(MonoIcons.Repeat, null, tint = tint, modifier = Modifier.size(size * .55f))
    }
}
