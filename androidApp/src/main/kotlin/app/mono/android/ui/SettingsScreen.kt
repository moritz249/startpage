package app.mono.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.mono.android.LockMode
import app.mono.android.MonoModel
import app.mono.android.Note
import app.mono.android.Prefs
import app.mono.android.R
import app.mono.android.SITES
import app.mono.android.SITE_MAX
import app.mono.android.ThemeChoice
import app.mono.android.Updates
import kotlinx.coroutines.delay
import mono.Action
import mono.SyncStatus
import mono.board.TaskLink
import mono.model.MonoState
import mono.model.TimerMode
import mono.timer.FocusTimer

/** The settings: simple or with focus on top, then a page for each part. The options of a screen are also in its own menu ⋯. */
@Composable
fun SettingsScreen(model: MonoModel, prefs: Prefs, onOpen: (Screen) -> Unit) {
    val c = LocalMono.current
    val sync by model.controller.syncStatus.collectAsStateWithLifecycle()
    val update by Updates.available.collectAsStateWithLifecycle()
    val on = stringResource(R.string.on)
    val off = stringResource(R.string.lock_off)
    Column(Modifier.fillMaxSize()) {
        TitleRow(stringResource(R.string.settings))
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ModeCard(MonoIcons.ListIcon, R.string.mode_simple, R.string.mode_simple_sub, prefs.simple, Modifier.weight(1f)) { model.settings.update { it.copy(simple = true) } }
                ModeCard(MonoIcons.Target, R.string.mode_focus, R.string.mode_focus_sub, !prefs.simple, Modifier.weight(1f)) { model.settings.update { it.copy(simple = false) } }
            }
            MonoCard {
                if (prefs.simple) NavRow(MonoIcons.ListIcon, 0xFFFF6B2C, R.string.list) { onOpen(Screen.LIST_OPTIONS) }
                else {
                    NavRow(MonoIcons.Target, 0xFFFF6B2C, R.string.focus) { onOpen(Screen.FOCUS_OPTIONS) }
                    CardDivider(60)
                    NavRow(MonoIcons.Columns, 0xFFF5A623, R.string.board) { onOpen(Screen.BOARD_OPTIONS) }
                }
                CardDivider(60)
                NavRow(MonoIcons.Repeat, 0xFF5E5CE6, R.string.routines, if (prefs.routinesOn) on else off) { onOpen(Screen.ROUTINE_OPTIONS) }
            }
            MonoCard {
                NavRow(MonoIcons.Look, 0xFF0A84FF, R.string.appearance, tileName(prefs.tile)) { onOpen(Screen.APPEARANCE) }
                CardDivider(60)
                NavRow(MonoIcons.Bell, 0xFFE5383B, R.string.notifications) { onOpen(Screen.NOTIFICATIONS) }
                if (!prefs.simple && prefs.timerOn) {
                    CardDivider(60)
                    NavRow(MonoIcons.Lock, 0xFF3A6B7E, R.string.lock, stringResource(when (prefs.lockMode) { LockMode.OFF -> R.string.lock_off; LockMode.SITES -> R.string.lock_sites; LockMode.DEVICE -> R.string.lock_device })) { onOpen(Screen.LOCK) }
                }
            }
            MonoCard {
                NavRow(MonoIcons.Sync, 0xFF30B158, R.string.sync, if (sync is SyncStatus.Off) off else on) { onOpen(Screen.SYNC) }
                CardDivider(60)
                NavRow(MonoIcons.Next, 0xFF00A5A5, R.string.move_sec) { onOpen(Screen.MOVE) }
                CardDivider(60)
                NavRow(MonoIcons.Gear, 0xFF8E8E93, R.string.general, update?.let { stringResource(R.string.upd_avail, it.alpha) }) { onOpen(Screen.GENERAL) }
                CardDivider(60)
                NavRow(MonoIcons.Help, 0xFFAF52DE, R.string.help) { onOpen(Screen.HELP) }
            }
        }
    }
}

@Composable
private fun ModeCard(icon: ImageVector, title: Int, sub: Int, on: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val c = LocalMono.current
    val shape = RoundedCornerShape(14.dp)
    Column(
        modifier.fillMaxHeight().clip(shape).background(c.group).border(if (on) 2.5.dp else 1.dp, if (on) c.fg else c.line, shape)
            .selectable(on, role = Role.RadioButton, onClick = onClick).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(icon, null, modifier = Modifier.size(22.dp))
        Text(stringResource(title), fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
        Text(stringResource(sub), color = c.muted, fontSize = 13.sp)
    }
}

/** A page of the settings with its rows in cards. */
@Composable
fun SettingsPage(page: Screen, model: MonoModel, host: AppHost, state: MonoState, prefs: Prefs, onBack: () -> Unit) {
    val row: OptionRow = { title, on, change -> SwitchRow(title, on) { v -> model.settings.update { it.change(v) } } }
    val title = when (page) {
        Screen.LIST_OPTIONS -> R.string.list
        Screen.FOCUS_OPTIONS -> R.string.focus
        Screen.BOARD_OPTIONS -> R.string.board
        Screen.ROUTINE_OPTIONS -> R.string.routines
        Screen.APPEARANCE -> R.string.appearance
        Screen.NOTIFICATIONS -> R.string.notifications
        Screen.LOCK -> R.string.lock
        else -> R.string.general
    }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(stringResource(title), onBack)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(top = 8.dp, bottom = 32.dp)) {
            when (page) {
                Screen.LIST_OPTIONS -> MonoCard { ListOptions(prefs, row) }
                Screen.FOCUS_OPTIONS -> {
                    MonoCard { FocusOptions(prefs, row) }
                    Hint(R.string.focus_hint)
                    if (prefs.timerOn) MonoCard {
                        Column(Modifier.padding(start = 16.dp)) {
                            Stepper(stringResource(R.string.focus_len), state.focusMin, 1, FocusTimer.FOCUS_MAX_MIN) { model.dispatch(Action.SetDuration(TimerMode.FOCUS, it)) }
                            Stepper(stringResource(R.string.break_len), state.breakMin, 1, FocusTimer.BREAK_MAX_MIN) { model.dispatch(Action.SetDuration(TimerMode.BREAK, it)) }
                        }
                    }
                }
                Screen.BOARD_OPTIONS -> {
                    MonoCard { BoardOptions(model, prefs, row) }
                    Hint(R.string.someday_hint)
                }
                Screen.ROUTINE_OPTIONS -> {
                    MonoCard { row(stringResource(R.string.routines_on), prefs.routinesOn) { copy(routinesOn = it) } }
                    if (prefs.routinesOn) {
                        SectionTitle(stringResource(R.string.while_running), Modifier.padding(horizontal = 4.dp))
                        MonoCard {
                            RunOptions(prefs, row)
                            Column(Modifier.padding(start = 16.dp)) {
                                Stepper(stringResource(R.string.text_size), prefs.runScale, Prefs.SCALE_MIN, Prefs.SCALE_MAX, step = 10, suffix = " %") { v -> model.settings.update { it.copy(runScale = v) } }
                            }
                        }
                    }
                }
                Screen.APPEARANCE -> Looks(model, prefs)
                Screen.NOTIFICATIONS -> NotificationOptions(model, host, prefs)
                Screen.LOCK -> LockOptions(model, prefs)
                else -> General(model, host, prefs)
            }
        }
    }
}

@Composable
private fun Hint(text: Int) =
    Text(stringResource(text), color = LocalMono.current.muted, fontSize = 13.sp, modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 8.dp, bottom = 16.dp))

@Composable
private fun Looks(model: MonoModel, prefs: Prefs) {
    val c = LocalMono.current
    ThemePicker(prefs) { f -> model.settings.update(f) }
    Text(stringResource(R.string.look_mode), fontSize = 14.sp, color = c.muted, modifier = Modifier.padding(top = 14.dp, bottom = 6.dp))
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        val themes = listOf(ThemeChoice.LIGHT to R.string.theme_light, ThemeChoice.DARK to R.string.theme_dark, ThemeChoice.SYSTEM to R.string.theme_system)
        themes.forEachIndexed { i, (t, label) ->
            SegmentedButton(
                selected = prefs.theme == t, onClick = { model.settings.update { it.copy(theme = t) } },
                shape = SegmentedButtonDefaults.itemShape(i, themes.size), colors = monoSegColors(),
            ) { Text(stringResource(label)) }
        }
    }
    TILES[prefs.tile]?.takeIf { it.size > 1 }?.let { styles ->
        Text(stringResource(R.string.bauhaus_style), fontSize = 14.sp, color = c.muted, modifier = Modifier.padding(top = 14.dp, bottom = 6.dp))
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            val keys = styles.keys.toList()
            val cur = prefs.style?.takeIf { it in styles } ?: keys.first()
            keys.forEachIndexed { i, k ->
                SegmentedButton(
                    selected = cur == k, onClick = { model.settings.update { it.copy(style = k) } },
                    shape = SegmentedButtonDefaults.itemShape(i, keys.size), colors = monoSegColors(),
                ) { Text(styleName(k)) }
            }
        }
    }
    Stepper(stringResource(R.string.task_size), prefs.taskScale, Prefs.SCALE_MIN, Prefs.SCALE_MAX, step = 10, suffix = "%") { v ->
        model.settings.update { it.copy(taskScale = v) }
    }
}

/** Which notifications Mono sends, and whether they make a sound. Only on this phone. */
@Composable
private fun NotificationOptions(model: MonoModel, host: AppHost, prefs: Prefs) {
    @Composable
    fun kind(title: Int, note: String) = SwitchRow(stringResource(title), note !in prefs.notesOff) { on -> model.settings.update { it.copy(notesOff = if (on) it.notesOff - note else it.notesOff + note) } }
    MonoCard {
        if (!prefs.simple) {
            kind(R.string.note_focus, Note.FOCUS)
            kind(R.string.note_break, Note.BREAK)
        }
        if (prefs.routinesOn) {
            kind(R.string.note_step, Note.STEP)
            kind(R.string.note_routine, Note.ROUTINE)
        }
        kind(R.string.note_due, Note.DUE)
    }
    Column(Modifier.padding(top = 16.dp)) {
        MonoCard {
            SwitchRow(stringResource(R.string.sound), prefs.sound) { on -> model.settings.update { it.copy(sound = on) } }
            CardDivider()
            ActionRow(stringResource(R.string.note_android)) { host.openNotificationSettings() }
        }
    }
    Hint(R.string.note_android_hint)
}

@Composable
private fun LockOptions(model: MonoModel, prefs: Prefs) {
    val c = LocalMono.current
    val ctx = LocalContext.current
    val notify = LocalNotify.current
    val lockedUntil by model.lock.lockedUntil.collectAsStateWithLifecycle()
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        val modes = listOf(LockMode.OFF to R.string.lock_off, LockMode.SITES to R.string.lock_sites, LockMode.DEVICE to R.string.lock_device)
        modes.forEachIndexed { i, (m, label) ->
            SegmentedButton(
                selected = prefs.lockMode == m,
                onClick = { model.settings.update { it.withLockMode(m) } },
                shape = SegmentedButtonDefaults.itemShape(i, modes.size), colors = monoSegColors(),
            ) { Text(stringResource(label)) }
        }
    }
    val owner = model.lock.isOwner()
    when (prefs.lockMode) {
        LockMode.SITES -> SiteChoice(model, prefs)
        LockMode.DEVICE -> Text(
            stringResource(if (owner) R.string.lock_device_hint_owner else R.string.lock_device_hint_pinning),
            color = c.muted, fontSize = 14.sp, modifier = Modifier.padding(top = 10.dp),
        )
        LockMode.OFF -> Unit
    }
    if (prefs.lockMode == LockMode.DEVICE && prefs.siteBlock) SiteChoice(model, prefs)
    if (owner && lockedUntil == 0L) {
        OutlinedButton(onClick = {
            if (model.lock.releaseOwner()) notify.show(ctx.getString(R.string.lock_released), null)
        }, modifier = Modifier.padding(top = 12.dp)) { Text(stringResource(R.string.lock_release)) }
    }
}

@Composable
private fun General(model: MonoModel, host: AppHost, prefs: Prefs) {
    val c = LocalMono.current
    val ctx = LocalContext.current
    val notify = LocalNotify.current
    val update by Updates.available.collectAsStateWithLifecycle()
    update?.let { u ->
        Row(Modifier.fillMaxWidth().padding(bottom = 12.dp).heightIn(min = 52.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.upd_avail, u.alpha), fontSize = 16.sp, modifier = Modifier.weight(1f))
            MonoButton(stringResource(R.string.upd_get), { host.open(u.apk) }, Kind.STEP)
        }
    }
    Text(stringResource(R.string.language), fontSize = 14.sp, color = c.muted, modifier = Modifier.padding(bottom = 6.dp))
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        val langs = listOf("" to stringResource(R.string.lang_system), "de" to "Deutsch", "en" to "English")
        langs.forEachIndexed { i, (l, label) ->
            SegmentedButton(
                selected = prefs.lang == l,
                onClick = { if (prefs.lang != l) { model.settings.update { it.copy(lang = l) }; host.restart() } },
                shape = SegmentedButtonDefaults.itemShape(i, langs.size), colors = monoSegColors(),
            ) { Text(label) }
        }
    }
    Column(Modifier.padding(top = 20.dp)) {
        MonoCard {
            if (!prefs.simple || prefs.routinesOn) {
                SwitchRow(stringResource(R.string.awake), prefs.awake) { on -> model.settings.update { it.copy(awake = on) } }
                CardDivider()
            }
            ActionRow(stringResource(R.string.share_app)) { host.share(ctx.getString(R.string.share_text) + " " + TaskLink.APP_URL) }
            CardDivider()
            Column(Modifier.padding(horizontal = 16.dp)) {
                ResetRow(onReset = {
                    val before = model.controller.resetAll()
                    val prefsBefore = model.settings.reset()
                    model.closeRun()
                    notify.show(ctx.getString(R.string.reset_done)) {
                        model.controller.restoreAll(before)
                        model.settings.update { prefsBefore }
                    }
                })
            }
        }
    }
    Text("Mono · " + stringResource(R.string.version, host.versionName), color = c.muted, fontSize = 14.sp, modifier = Modifier.padding(horizontal = 4.dp, vertical = 16.dp))
}

/** A row that opens a page: a white icon on its own colour, the name, and what is set. */
@Composable
private fun NavRow(icon: ImageVector, color: Long, title: Int, value: String? = null, onClick: () -> Unit) {
    val c = LocalMono.current
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(30.dp).background(Color(color), RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) { Icon(icon, null, tint = Color.White, modifier = Modifier.size(17.dp)) }
        Text(stringResource(title), fontSize = 16.sp, modifier = Modifier.weight(1f).padding(horizontal = 14.dp))
        if (value != null) Text(value, color = c.muted, fontSize = 15.sp, maxLines = 1, modifier = Modifier.padding(end = 8.dp))
        Icon(MonoIcons.Chevron, null, tint = c.muted, modifier = Modifier.size(16.dp))
    }
}

/** “Reset everything”: tap twice within 4 s (the web app's #resetBtn); undo comes as a notice afterwards. */
@Composable
private fun ResetRow(onReset: () -> Unit) {
    val c = LocalMono.current
    var armed by remember { mutableStateOf(false) }
    LaunchedEffect(armed) { if (armed) { delay(4000); armed = false } }
    Row(Modifier.fillMaxWidth().heightIn(min = 52.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(R.string.reset_all), fontSize = 16.sp, modifier = Modifier.weight(1f))
        OutlinedButton(onClick = { if (armed) { armed = false; onReset() } else armed = true }) {
            Text(stringResource(if (armed) R.string.reset_sure else R.string.reset_btn), color = if (armed) c.danger else c.fg)
        }
    }
}

@Composable
fun syncLine(s: SyncStatus, now: Long): String = when (s) {
    SyncStatus.Off -> stringResource(R.string.sync_off_state)
    is SyncStatus.Connecting -> stringResource(R.string.sync_connecting)
    is SyncStatus.Failed -> stringResource(R.string.sync_offline)
    is SyncStatus.Synced -> if (s.newer) stringResource(R.string.sync_newer) else {
        val min = ((now - s.at) / 60_000).toInt()
        if (min < 1) stringResource(R.string.sync_ok_now) else stringResource(R.string.sync_ok_ago, min)
    }
}

/** −  value  + with at least 48 dp targets. */
@Composable
fun Stepper(label: String, value: Int, min: Int, max: Int, step: Int = 1, suffix: String = " min", onChange: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 52.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 16.sp, modifier = Modifier.weight(1f))
        androidx.compose.material3.TextButton(onClick = { onChange((value - step).coerceAtLeast(min)) }, enabled = value > min) {
            Text("−", fontSize = 20.sp)
        }
        Text("$value$suffix", fontSize = 16.sp, modifier = Modifier.padding(horizontal = 4.dp))
        androidx.compose.material3.TextButton(onClick = { onChange((value + step).coerceAtMost(max)) }, enabled = value < max) {
            Text("+", fontSize = 20.sp)
        }
    }
}

/** Which sites are blocked: the fixed list (all on by default) plus custom domains. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SiteChoice(model: MonoModel, prefs: Prefs) {
    val c = LocalMono.current
    val ctx = LocalContext.current
    val notify = LocalNotify.current
    var input by remember { mutableStateOf("") }
    Column(Modifier.padding(top = 10.dp)) {
        Text(stringResource(R.string.lock_sites_hint), color = c.muted, fontSize = 14.sp)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
            SITES.forEach { (id, name) ->
                val on = id !in prefs.blockOff
                FilterChip(selected = on, onClick = {
                    model.settings.update { p -> p.copy(blockOff = if (on) p.blockOff + id else p.blockOff - id) }
                }, label = { Text(name) })
            }
            prefs.blockCustom.forEach { d ->
                InputChip(selected = true, onClick = {
                    model.settings.update { p -> p.copy(blockCustom = p.blockCustom - d) }
                }, label = { Text(d) }, trailingIcon = { Icon(MonoIcons.Close, stringResource(R.string.delete)) })
            }
        }
        fun addSite() {
            val d = Prefs.siteHost(input)
            if (d == null) { notify.show(ctx.getString(R.string.site_bad), null); return }
            model.settings.update { p -> if (d in p.blockCustom || p.blockCustom.size >= SITE_MAX) p else p.copy(blockCustom = p.blockCustom + d) }
            input = ""
        }
        OutlinedTextField(
            value = input, onValueChange = { input = it }, singleLine = true,
            placeholder = { Text(stringResource(R.string.site_add_ph)) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { addSite() }),
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        )
    }
}

/** One tile per theme (as #themes in the web app): a swatch of its background, surface and accent, plus the name. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ThemePicker(prefs: Prefs, update: ((Prefs) -> Prefs) -> Unit) {
    val c = LocalMono.current
    val dark = c.dark
    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TILES.forEach { (tile, styles) ->
            val pair = styles[if (tile == prefs.tile) prefs.style ?: "" else ""] ?: styles.values.first()
            val t = THEMES.getValue(if (dark) pair.second else pair.first)
            val on = tile == prefs.tile
            val name = tileName(tile)
            Column(
                Modifier.width(96.dp).clip(RoundedCornerShape(10.dp))
                    .clickable(role = Role.RadioButton) { update { it.copy(tile = tile, style = if (tile == it.tile) it.style else null) } }
                    .semantics { selected = on; contentDescription = name }
                    .padding(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(8.dp)).background(t.bg)
                        .border(if (on) 2.5.dp else 1.dp, if (on) c.fg else c.line, RoundedCornerShape(8.dp)),
                ) {
                    Text(
                        "Aa", color = t.fg, fontFamily = t.displayFont, fontWeight = t.displayWeight, fontSize = 18.sp,
                        modifier = Modifier.align(Alignment.TopStart).padding(start = 9.dp, top = 6.dp),
                    )
                    Row(Modifier.align(Alignment.BottomStart).padding(8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(Modifier.size(width = 22.dp, height = 10.dp).clip(RoundedCornerShape(t.rSmall.coerceAtMost(5).dp)).background(t.step))
                        Box(Modifier.size(width = 14.dp, height = 10.dp).clip(RoundedCornerShape(t.rSmall.coerceAtMost(5).dp)).background(t.button))
                    }
                }
                Text(name, fontSize = 13.sp, maxLines = 1, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal, modifier = Modifier.padding(top = 4.dp))
            }
        }
    }
}

@Composable
fun tileName(tile: String): String = when (tile) {
    "papier" -> stringResource(R.string.tile_papier)
    "kiosk" -> stringResource(R.string.tile_kiosk)
    "taktik" -> stringResource(R.string.tile_taktik)
    "anksbanks" -> stringResource(R.string.tile_anksbanks)
    "standard" -> stringResource(R.string.tile_standard)
    "dracula" -> stringResource(R.string.tile_dracula)
    "catppuccin" -> stringResource(R.string.tile_catppuccin)
    "bauhaus" -> stringResource(R.string.tile_bauhaus)
    "nord" -> stringResource(R.string.tile_nord)
    "ultra" -> stringResource(R.string.tile_ultra)
    "flieder" -> stringResource(R.string.tile_flieder)
    "signal" -> stringResource(R.string.tile_signal)
    "revue" -> stringResource(R.string.tile_revue)
    "coolnight" -> stringResource(R.string.tile_coolnight)
    "desert" -> stringResource(R.string.tile_desert)
    "duckbones" -> stringResource(R.string.tile_duckbones)
    "tokyonight" -> stringResource(R.string.tile_tokyonight)
    else -> tile
}

@Composable
private fun styleName(style: String): String = when (style) {
    "raster" -> stringResource(R.string.style_raster)
    "quadrat" -> stringResource(R.string.style_quadrat)
    "stijl" -> stringResource(R.string.style_stijl)
    else -> style
}

/** Segmented buttons stay neutral: the chosen one gets a light fill (.seg button.active). */
@Composable
private fun monoSegColors() = LocalMono.current.let { c ->
    SegmentedButtonDefaults.colors(
        activeContainerColor = c.selected, activeContentColor = c.fg, activeBorderColor = c.line,
        inactiveContainerColor = Color.Transparent, inactiveContentColor = c.muted, inactiveBorderColor = c.line,
    )
}
