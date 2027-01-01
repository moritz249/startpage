package app.mono.android.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.mono.android.MonoModel
import app.mono.android.Prefs
import app.mono.android.R

/** A fixed collection inside the app, free and offline: add a theme with one tap, or look at it first. */
@Composable
fun ThemeStorePage(model: MonoModel, prefs: Prefs) {
    var trying by rememberSaveable { mutableStateOf<String?>(null) }
    // Adding also puts it on. Its adjustments are kept when it is removed again.
    fun add(tile: String) = model.settings.update { it.copy(added = it.added + tile, tile = tile) }
    fun drop(tile: String) = model.settings.update { it.copy(added = it.added - tile, tile = if (it.tile == tile) DEFAULT_TILE else it.tile) }

    trying?.let { tile ->
        BackHandler { trying = null }
        TryTheme(tile, prefs, onBack = { trying = null }) { add(tile); trying = null }
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        STORE_TILES.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                pair.forEach { tile ->
                    val isAdded = tile in prefs.added
                    StoreCard(tile, prefs, isAdded, Modifier.weight(1f), onTry = { trying = tile }) { if (isAdded) drop(tile) else add(tile) }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun StoreCard(tile: String, prefs: Prefs, isAdded: Boolean, modifier: Modifier, onTry: () -> Unit, onToggle: () -> Unit) {
    val c = LocalMono.current
    val look = Look.of(prefs, emptyList(), tile)
    val name = tileName(tile)
    val tryLabel = stringResource(R.string.store_try, name)
    val toggleLabel = stringResource(if (isAdded) R.string.store_drop else R.string.store_get, name)
    Column(modifier) {
        val shape = RoundedCornerShape(12.dp)
        Box(
            Modifier.fillMaxWidth().clip(shape).border(1.dp, c.line, shape).clickable(role = Role.Button, onClick = onTry)
                .testTag("try-$tile").clearAndSetSemantics { contentDescription = tryLabel },   // the tag first: what follows is cleared, too
        ) { Sample(look.tokens(look.isDark()), prefs, 20, 116) }
        Row(Modifier.fillMaxWidth().padding(start = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(name, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            Box(
                Modifier.size(48.dp).clip(CircleShape).toggleable(isAdded, role = Role.Switch) { onToggle() }
                    .semantics { contentDescription = toggleLabel }.testTag("get-$tile"),
                contentAlignment = Alignment.Center,
            ) {
                Box(Modifier.size(32.dp).clip(CircleShape).background(if (isAdded) c.fg else c.button), contentAlignment = Alignment.Center) {
                    Icon(if (isAdded) MonoIcons.Check else MonoIcons.Plus, null, tint = if (isAdded) c.bg else c.fg, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

/** Start in a theme, small or large: one task and the button for the next step. */
@Composable
private fun Sample(t: MonoTokens, prefs: Prefs, size: Int, height: Int) {
    Box(Modifier.fillMaxWidth().height(height.dp).background(t.bg)) {
        t.wallpaper?.let { WallpaperView(it, t, prefs) }
        val text = stringResource(R.string.store_task)
        Text(
            if (t.tile == "taktik") text.uppercase() else text, color = t.fg, fontFamily = t.displayFont, fontWeight = t.displayWeight, fontSize = size.sp, lineHeight = (size * 1.12f).sp,
            textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.align(if (height > 200) Alignment.Center else Alignment.TopCenter).padding(horizontal = 10.dp, vertical = 14.dp),
        )
        val pad = if (height > 200) 20.dp else 10.dp
        Box(
            Modifier.align(Alignment.BottomCenter).padding(pad).fillMaxWidth().heightIn(min = if (height > 200) 52.dp else 28.dp).clip(RoundedCornerShape(t.rButton.coerceAtMost(if (height > 200) 26 else 10).dp)).background(t.step),
            contentAlignment = Alignment.Center,
        ) { Text(stringResource(R.string.done_btn), color = t.stepFg, fontWeight = FontWeight.SemiBold, fontSize = if (height > 200) 17.sp else 12.sp) }
    }
}

/** A theme in large, light and dark, without choosing it yet. */
@Composable
private fun TryTheme(tile: String, prefs: Prefs, onBack: () -> Unit, onAdd: () -> Unit) {
    val c = LocalMono.current
    val look = Look.of(prefs, emptyList(), tile)
    val first = look.isDark()
    var isDark by rememberSaveable(tile) { mutableStateOf(first) }
    val shape = RoundedCornerShape(16.dp)
    Box(Modifier.fillMaxWidth().clip(shape).border(1.dp, c.line, shape).clearAndSetSemantics {}) { Sample(look.tokens(isDark), prefs, 40, 400) }
    Text(tileName(tile), fontSize = 20.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 16.dp, bottom = 10.dp, start = 4.dp))
    Segments(listOf(false to stringResource(R.string.theme_light), true to stringResource(R.string.theme_dark)), isDark) { isDark = it }
    Row(Modifier.padding(top = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        MonoButton(stringResource(R.string.back), onBack, Kind.NEUTRAL, Modifier.weight(1f).testTag("tryBack"))
        MonoButton(stringResource(if (tile in prefs.added) R.string.store_use else R.string.add), onAdd, Kind.STEP, Modifier.weight(2f).testTag("tryAdd"))
    }
}
