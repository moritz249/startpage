package app.mono.android.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.mono.android.Hex
import app.mono.android.MonoModel
import app.mono.android.Prefs
import app.mono.android.R
import app.mono.android.ThemeChoice
import app.mono.android.pair
import mono.SyncStatus
import mono.look.CustomTheme
import mono.model.MonoState
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** Everything about the look. It applies to the chosen theme; the sizes apply to all of them. */
@Composable
fun AppearancePage(model: MonoModel, prefs: Prefs, onOpen: (Screen) -> Unit) {
    val c = LocalMono.current
    val ctx = LocalContext.current
    val sync by model.controller.syncStatus.collectAsStateWithLifecycle()
    val looks = model.looks
    val own = looks.own()
    val themes = looks.themes

    Title(R.string.look_mode)
    Segments(listOf(ThemeChoice.SYSTEM to R.string.theme_system, ThemeChoice.LIGHT to R.string.theme_light, ThemeChoice.DARK to R.string.theme_dark).map { it.first to stringResource(it.second) }, looks.mode()) { looks.setMode(it) }

    Title(R.string.theme)
    Tiles(TILES.keys.toList()) { ThemeTile(Look.of(prefs, themes, it), tileName(it), prefs, it == prefs.tile) { model.settings.update { p -> p.copy(tile = it) } } }
    val styles = if (own == null) TILES[prefs.tile]?.keys?.toList().orEmpty() else emptyList()
    if (styles.size > 1) {
        Title(R.string.bauhaus_style)
        Segments(styles.map { it to styleName(it) }, prefs.variants[prefs.tile]?.takeIf { it in styles } ?: styles.first()) { model.settings.update { p -> p.copy(variants = p.variants + (p.tile to it)) } }
    }

    Title(R.string.own_themes)
    if (themes.isNotEmpty()) Tiles(themes.map { it.id }) { id ->
        val look = Look.of(prefs, themes, id)
        ThemeTile(look, look.name.orEmpty(), prefs, id == prefs.tile) { model.settings.update { it.copy(tile = id) } }
    }
    MonoCard(Modifier.padding(top = if (themes.isEmpty()) 0.dp else 12.dp)) {
        if (own != null) { LinkRow(stringResource(R.string.theme_edit, own.name), tag = "editTheme") { onOpen(Screen.OWN_THEME) }; CardDivider() }
        Box(Modifier.testTag("newTheme")) { ActionRow(stringResource(R.string.theme_new)) { looks.copy(ctx.getString(R.string.theme_my, looks.themes.size + 1)) } }
    }
    Hint(R.string.own_themes_hint)

    Title(R.string.for_theme)
    MonoCard {
        AccentRow(model, prefs, own)
        CardDivider()
        LinkRow(stringResource(R.string.wallpaper), wallpaperName(c.wallpaper), "wallpaper") { onOpen(Screen.WALLPAPER) }
        CardDivider()
        LinkRow(stringResource(R.string.font), fontName(looks.font()), "font") { onOpen(Screen.FONT) }
        CardDivider()
        LinkRow(stringResource(R.string.icons), tag = "icons") { onOpen(Screen.ICONS) }
    }

    Title(R.string.sizes)
    MonoCard {
        Column(Modifier.padding(start = 16.dp)) {
            Stepper(stringResource(R.string.task), prefs.taskScale, Prefs.SCALE_MIN, Prefs.SCALE_MAX, step = 10, suffix = " %") { v -> model.settings.update { it.copy(taskScale = v) } }
            Stepper(stringResource(R.string.buttons), prefs.buttonScale, Prefs.SCALE_MIN, Prefs.OTHER_MAX, step = 10, suffix = " %") { v -> model.settings.update { it.copy(buttonScale = v) } }
            if (!prefs.simple) Stepper(stringResource(R.string.timer), prefs.timerScale, Prefs.SCALE_MIN, Prefs.OTHER_MAX, step = 10, suffix = " %") { v -> model.settings.update { it.copy(timerScale = v) } }
        }
    }
    if (!prefs.simple) {
        Title(R.string.alignment)
        Segments(listOf(false to stringResource(R.string.centered), true to stringResource(R.string.left)), prefs.alignLeft) { v -> model.settings.update { it.copy(alignLeft = v) } }
    }

    if (sync !is SyncStatus.Off) {
        MonoCard(Modifier.padding(top = 24.dp)) {
            SwitchRow(stringResource(R.string.same_look), prefs.sameLook, Modifier.testTag("sameLook")) { on ->
                model.settings.update { it.copy(sameLook = on) }
                if (on) looks.take()
            }
        }
        Hint(R.string.same_look_hint)
    }
}

/** How the background looks and moves, with a preview as on Start. */
@Composable
fun WallpaperPage(model: MonoModel, state: MonoState, prefs: Prefs) {
    val c = LocalMono.current
    Box(
        Modifier.fillMaxWidth().height(240.dp).clip(RoundedCornerShape(16.dp)).border(1.dp, c.line, RoundedCornerShape(16.dp)).clearAndSetSemantics {},
        contentAlignment = Alignment.Center,
    ) {
        Backdrop(prefs)
        Text(
            state.focus ?: stringResource(R.string.one_at_a_time), fontFamily = c.displayFont, fontWeight = c.displayWeight, fontSize = 28.sp, lineHeight = 33.sp,
            textAlign = TextAlign.Center, maxLines = 3, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(20.dp),
        )
    }
    Box(Modifier.padding(top = 16.dp)) {
        Tiles(listOf<Wallpaper?>(null) + Wallpaper.entries) { w ->
            Tile(wallpaperName(w), w == c.wallpaper, 112.dp, "wallpaper-" + (w?.key ?: "none"), { model.looks.setWallpaper(w?.key) }) {
                Box(Modifier.fillMaxWidth().height(112.dp).background(c.bg)) { if (w != null) WallpaperView(w, c, prefs) }
            }
        }
    }
    Title(R.string.strength)
    Segments(Prefs.WALLPAPER_STRENGTHS.zip(listOf(R.string.soft, R.string.normal, R.string.strong)).map { it.first to stringResource(it.second) }, prefs.wallpaperStrength) { v -> model.settings.update { it.copy(wallpaperStrength = v) } }
    MonoCard(Modifier.padding(top = 20.dp)) { SwitchRow(stringResource(R.string.wall_moves), prefs.wallpaperMoves) { on -> model.settings.update { it.copy(wallpaperMoves = on) } } }
    if (prefs.wallpaperMoves) {
        Title(R.string.speed)
        Segments(Prefs.WALLPAPER_SPEEDS.zip(listOf(R.string.calm, R.string.medium, R.string.lively)).map { it.first to stringResource(it.second) }, prefs.wallpaperSpeed) { v -> model.settings.update { it.copy(wallpaperSpeed = v) } }
    }
    Hint(R.string.wall_hint)
}

@Composable
fun FontPage(model: MonoModel) {
    val c = LocalMono.current
    val now = model.looks.font()
    val base = model.looks.own()?.let { Look.base(it) } ?: model.prefs.value.let { p -> p.pair(p.tile.takeIf { it in TILES } ?: DEFAULT_TILE) }
    @Composable
    fun rows(names: List<String>) = MonoCard {
        names.forEachIndexed { i, name ->
            if (i > 0) CardDivider()
            val t = THEMES.getValue(base.first).lettered(name)
            Row(
                Modifier.fillMaxWidth().heightIn(min = 54.dp).clickable(role = Role.RadioButton) { model.looks.setFont(name) }
                    .semantics { selected = name == now }.testTag("font-$name").padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(fontName(name), fontFamily = t.displayFont, fontWeight = t.displayWeight, fontSize = 20.sp, modifier = Modifier.weight(1f))
                if (name == now) Icon(MonoIcons.Check, null, tint = c.fg, modifier = Modifier.size(20.dp))
            }
        }
    }
    rows(FONT_CHOICES)
    Title(R.string.easy_fonts)
    rows(EASY_FONTS)
    Hint(R.string.easy_fonts_hint)
}

@Composable
fun IconsPage(model: MonoModel) {
    val c = LocalMono.current
    val now = model.looks.icons()
    val kiosk = c.tile == "kiosk"
    MonoCard {
        SwitchRow(stringResource(R.string.opt_icons), !now.isOff) { model.looks.setIcons(off = !it) }
        if (!now.isOff && !kiosk) { CardDivider(); SwitchRow(stringResource(R.string.emoji), now.emoji, Modifier.testTag("emoji")) { model.looks.setIcons(emoji = it) } }
        CardDivider()
        SwitchRow(stringResource(R.string.shapes), now.shapes, Modifier.testTag("shapes")) { model.looks.setIcons(shapes = it) }
    }
    if (kiosk) Hint(R.string.kiosk_emoji)
}

/** Name and colours of the chosen theme of one's own. Every change shows at once. */
@Composable
fun OwnThemePage(model: MonoModel, onBack: () -> Unit) {
    val c = LocalMono.current
    val ctx = LocalContext.current
    val notify = LocalNotify.current
    val own = model.looks.own() ?: return   // deleted, also by another device
    var name by remember(own.id) { mutableStateOf(own.name) }
    Title(R.string.name)
    OutlinedTextField(
        name, { new ->
            name = new.take(40)
            if (name.isNotBlank()) model.looks.own()?.let { model.looks.save(it.copy(name = name)) }
        },
        singleLine = true, shape = c.buttonShape, colors = monoFieldColors(), keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        modifier = Modifier.fillMaxWidth().testTag("themeName"),
    )
    val pair = Look.base(own)
    Colors(model, R.string.colors_light, own, pair.first)
    Colors(model, R.string.colors_dark, own, pair.second)
    MonoCard(Modifier.padding(top = 24.dp)) {
        ActionRow(stringResource(R.string.theme_delete), danger = true) {
            val undo = model.looks.delete(own)
            notify.show(ctx.getString(R.string.deleted_name, own.name), undo)
            onBack()
        }
    }
    Text(stringResource(R.string.theme_based_on, tileName(own.base)), color = c.muted, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp))
}

@Composable
private fun Colors(model: MonoModel, title: Int, own: CustomTheme, concrete: String) {
    val now = THEMES.getValue(concrete).changed(Hex.of(own.accents[concrete]), Hex.of(own.backgrounds[concrete]))
    fun save(f: (CustomTheme) -> CustomTheme) { model.looks.own()?.let { model.looks.save(f(it)) } }
    Title(title)
    MonoCard {
        ColorPickRow(stringResource(R.string.next_step), now.step.hex(), "accent-$concrete") { new -> save { it.copy(accents = it.accents + (concrete to new.text)) } }
        CardDivider()
        ColorPickRow(stringResource(R.string.background), now.bg.hex(), "background-$concrete") { new -> save { it.copy(backgrounds = it.backgrounds + (concrete to new.text)) } }
        if (concrete in own.accents || concrete in own.backgrounds) {
            CardDivider()
            ActionRow(stringResource(R.string.colors_back)) { save { it.copy(accents = it.accents - concrete, backgrounds = it.backgrounds - concrete) } }
        }
    }
}

@Composable
private fun ColorPickRow(title: String, color: Hex, tag: String, onPick: (Hex) -> Unit) {
    val c = LocalMono.current
    var picking by remember { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    Row(
        // The keyboard of the name must not stay open below the dialog
        Modifier.fillMaxWidth().heightIn(min = 54.dp).clickable(role = Role.Button) { focus.clearFocus(); picking = true }.testTag(tag).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, fontSize = 16.sp, modifier = Modifier.weight(1f))
        Text(color.text, color = c.muted, fontSize = 14.sp, modifier = Modifier.padding(end = 12.dp))
        Box(Modifier.size(30.dp).background(color.color(), CircleShape).border(1.dp, c.line, CircleShape))
    }
    if (picking) ColorDialog(title, color, { picking = false }) { picking = false; onPick(it) }
}

/** The colour of the next step: the theme's own, some suggestions, or any other. Light and dark each have theirs. */
@Composable
private fun AccentRow(model: MonoModel, prefs: Prefs, own: CustomTheme?) {
    val c = LocalMono.current
    val now = model.looks.accent(c.id)
    val plain = THEMES.getValue(c.id).changed(null, own?.let { Hex.of(it.backgrounds[c.id]) }).step.hex()
    var picking by remember { mutableStateOf(false) }
    val title = stringResource(R.string.accent)
    val isOther = now != null && now !in c.accentChoices
    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
        Text(title, fontSize = 16.sp, modifier = Modifier.padding(horizontal = 4.dp))
        FlowRow(Modifier.padding(top = 4.dp)) {
            Dot(plain.color(), now == null, stringResource(R.string.from_theme)) { model.looks.setAccent(c.id, null) }
            c.accentChoices.forEach { color -> Dot(color.color(), color == now, color.text) { model.looks.setAccent(c.id, color) } }
            Dot(if (isOther) c.step else c.button, isOther, stringResource(R.string.other_color), plus = true) { picking = true }
        }
    }
    if (picking) ColorDialog(title, c.step.hex(), { picking = false }) { picking = false; model.looks.setAccent(c.id, it) }
}

@Composable
private fun Dot(color: Color, on: Boolean, label: String, plus: Boolean = false, onClick: () -> Unit) {
    val c = LocalMono.current
    Box(
        Modifier.size(48.dp).clip(CircleShape).clickable(role = Role.RadioButton, onClick = onClick).semantics { contentDescription = label; selected = on },
        contentAlignment = Alignment.Center,
    ) {
        if (on) Box(Modifier.size(42.dp).border(2.5.dp, c.fg, CircleShape))
        Box(Modifier.size(32.dp).background(color, CircleShape).border(1.dp, c.line, CircleShape), contentAlignment = Alignment.Center) {
            if (plus) Icon(MonoIcons.Plus, null, tint = color.hex().readable.color().takeIf { on } ?: c.fg, modifier = Modifier.size(16.dp))
        }
    }
}

private val HUES = (0..6).map { Color.hsv(it * 60f, 1f, 1f) }

/** Any colour: by hue, saturation and brightness, or typed as `#rrggbb`. */
@Composable
fun ColorDialog(title: String, initial: Hex, onDismiss: () -> Unit, onPick: (Hex) -> Unit) {
    val c = LocalMono.current
    val start = remember { FloatArray(3).also { android.graphics.Color.colorToHSV(initial.argb, it) } }
    var hue by remember { mutableFloatStateOf(start[0]) }
    var saturation by remember { mutableFloatStateOf(start[1]) }
    var brightness by remember { mutableFloatStateOf(start[2]) }
    var typed by remember { mutableStateOf(initial.text) }
    fun hsv(s: Float = saturation, v: Float = brightness) = Color.hsv(hue.coerceIn(0f, 360f), s, v)
    val color = Hex.of(typed)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                val shown = color ?: hsv().hex()
                Box(Modifier.fillMaxWidth().height(64.dp).clip(c.buttonShape).background(shown.color()).border(1.dp, c.line, c.buttonShape), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.next_step), color = shown.readable.color(), fontWeight = FontWeight.SemiBold)
                }
                ColorSlider(stringResource(R.string.hue), hue / 360, HUES) { hue = it * 360; typed = hsv().hex().text }
                ColorSlider(stringResource(R.string.saturation), saturation, listOf(hsv(s = 0f), hsv(s = 1f))) { saturation = it; typed = hsv().hex().text }
                ColorSlider(stringResource(R.string.brightness), brightness, listOf(Color.Black, hsv(v = 1f))) { brightness = it; typed = hsv().hex().text }
                OutlinedTextField(
                    typed, { new ->
                        typed = new.trim().take(7)
                        Hex.of(typed)?.let { h ->
                            val v = FloatArray(3)
                            android.graphics.Color.colorToHSV(h.argb, v)
                            hue = v[0]; saturation = v[1]; brightness = v[2]
                        }
                    },
                    singleLine = true, isError = color == null, shape = c.buttonShape, colors = monoFieldColors(), label = { Text("#rrggbb") }, modifier = Modifier.fillMaxWidth().testTag("hex"),
                )
            }
        },
        confirmButton = { MonoButton(stringResource(R.string.ok), { color?.let(onPick) }, Kind.STEP, enabled = color != null) },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel), color = c.fg) } },
        containerColor = c.panel, shape = c.cardShape,
    )
}

/** A bar in the [colors] from 0 to 1 with a round handle; tap or drag. */
@Composable
private fun ColorSlider(label: String, value: Float, colors: List<Color>, onChange: (Float) -> Unit) {
    val c = LocalMono.current
    val change by rememberUpdatedState(onChange)
    Column {
        Text(label, fontSize = 13.sp, color = c.muted)
        Canvas(
            Modifier.fillMaxWidth().height(48.dp)
                .semantics {
                    contentDescription = label
                    progressBarRangeInfo = ProgressBarRangeInfo(value, 0f..1f)
                    setProgress { change(it.coerceIn(0f, 1f)); true }
                }
                .pointerInput(Unit) {
                    val edge = 14.dp.toPx()
                    fun pick(x: Float) = change(((x - edge) / (size.width - 2 * edge)).coerceIn(0f, 1f))
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        down.consume()
                        pick(down.position.x)
                        drag(down.id) { it.consume(); pick(it.position.x) }
                    }
                },
        ) {
            val edge = 14.dp.toPx()
            val thick = 16.dp.toPx()
            drawRoundRect(
                Brush.horizontalGradient(colors, edge, size.width - edge), Offset(0f, center.y - thick / 2), Size(size.width, thick), CornerRadius(thick / 2),
            )
            val handle = Offset(edge + value * (size.width - 2 * edge), center.y)
            drawCircle(c.fg, edge, handle)
            drawCircle(c.panel, edge - 3.dp.toPx(), handle)
        }
    }
}

// ---- Parts ----

@Composable
private fun Title(text: Int) = SectionTitle(stringResource(text), Modifier.padding(horizontal = 4.dp))

/** A few choices next to each other. */
@Composable
private fun <T> Segments(options: List<Pair<T, String>>, current: T, onPick: (T) -> Unit) = SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
    options.forEachIndexed { i, (value, label) ->
        SegmentedButton(
            selected = value == current, onClick = { onPick(value) }, shape = SegmentedButtonDefaults.itemShape(i, options.size), colors = monoSegColors(),
        ) { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) }
    }
}

/** A row that opens a page, with what is chosen there. */
@Composable
private fun LinkRow(title: String, value: String? = null, tag: String, onClick: () -> Unit) {
    val c = LocalMono.current
    Row(
        Modifier.fillMaxWidth().heightIn(min = 54.dp).clickable(role = Role.Button, onClick = onClick).testTag(tag).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, fontSize = 16.sp, modifier = Modifier.weight(1f).padding(end = 12.dp))
        if (value != null) Text(value, color = c.muted, fontSize = 15.sp, maxLines = 1, modifier = Modifier.padding(end = 8.dp))
        Icon(MonoIcons.Chevron, null, tint = c.muted, modifier = Modifier.size(16.dp))
    }
}

@Composable
private fun <T> Tiles(items: List<T>, tile: @Composable (T) -> Unit) =
    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) { items.forEach { tile(it) } }

/** A small picture with its name; the chosen one has an outline. */
@Composable
private fun Tile(name: String, on: Boolean, height: Dp, tag: String, onClick: () -> Unit, content: @Composable () -> Unit) {
    val c = LocalMono.current
    val shape = RoundedCornerShape(8.dp)
    Column(
        Modifier.width(96.dp).clip(RoundedCornerShape(10.dp)).clickable(role = Role.RadioButton, onClick = onClick)
            .semantics { selected = on; contentDescription = name }.testTag(tag).padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.fillMaxWidth().height(height).clip(shape).border(if (on) 2.5.dp else 1.dp, if (on) c.fg else c.line, shape)) { content() }
        Text(name, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal, modifier = Modifier.padding(top = 4.dp))
    }
}

/** A theme as it looks with everything chosen for it. */
@Composable
private fun ThemeTile(look: Look, name: String, prefs: Prefs, on: Boolean, onClick: () -> Unit) {
    val t = look.tokens(look.isDark())
    Tile(name, on, 60.dp, "theme-" + look.id, onClick) {
        Box(Modifier.fillMaxWidth().height(60.dp).background(t.bg)) {
            t.wallpaper?.let { WallpaperView(it, t, prefs) }
            Text("Aa", color = t.fg, fontFamily = t.displayFont, fontWeight = t.displayWeight, fontSize = 18.sp, modifier = Modifier.align(Alignment.TopStart).padding(start = 9.dp, top = 6.dp))
            Row(Modifier.align(Alignment.BottomStart).padding(8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                val shape = RoundedCornerShape(t.rSmall.coerceAtMost(5).dp)
                Box(Modifier.size(width = 22.dp, height = 10.dp).clip(shape).background(t.step))
                Box(Modifier.size(width = 14.dp, height = 10.dp).clip(shape).background(t.button))
            }
        }
    }
}

@Composable
fun fontName(name: String): String = when (name) {
    "Theme" -> stringResource(R.string.from_theme)
    "Standard" -> stringResource(R.string.font_android)
    "Schmal" -> stringResource(R.string.font_narrow)
    "Elegant" -> stringResource(R.string.font_elegant)
    "Grotesk" -> "Space Grotesk"
    "Instrument" -> "Instrument Serif"
    "Mono" -> "Monospace"
    else -> name
}
