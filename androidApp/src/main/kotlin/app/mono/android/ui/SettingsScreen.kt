package app.mono.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.InputChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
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
import app.mono.android.Prefs
import app.mono.android.R
import app.mono.android.SITES
import app.mono.android.SITE_MAX
import app.mono.android.ThemeChoice
import app.mono.android.Updates
import mono.Action
import mono.SyncStatus
import mono.model.TimerMode
import mono.timer.FocusTimer
import mono.board.TaskLink
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(model: MonoModel, host: AppHost, prefs: Prefs, onSync: () -> Unit, onHelp: () -> Unit = {}, onMove: () -> Unit = {}) {
    val c = LocalMono.current
    val ctx = LocalContext.current
    val notify = LocalNotify.current
    val state by model.state.collectAsStateWithLifecycle()
    val sync by model.controller.syncStatus.collectAsStateWithLifecycle()
    val lockedUntil by model.lock.lockedUntil.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize()) {
        TitleRow(stringResource(R.string.settings))
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 32.dp)) {
            // Appearance first, like the web app (this device only)
            SectionTitle(stringResource(R.string.appearance))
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

            // Sync
            SectionTitle(stringResource(R.string.sync))
            Row(
                Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable(role = Role.Button, onClick = onSync),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.sync_sub), fontSize = 16.sp)
                    Text(syncLine(sync, model.clock.now()), color = c.muted, fontSize = 14.sp)
                }
                Icon(MonoIcons.Chevron, null, tint = c.muted)
            }
            HorizontalDivider(color = c.line)
            NavRow(stringResource(R.string.move_sec), stringResource(R.string.move_sub), onMove)
            HorizontalDivider(color = c.line)

            // Timer
            SectionTitle(stringResource(R.string.timer))
            Row(Modifier.fillMaxWidth().heightIn(min = 52.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.timer_on), fontSize = 16.sp, modifier = Modifier.weight(1f))
                Switch(colors = monoSwitchColors(), checked = prefs.timerOn, onCheckedChange = { on ->
                    model.settings.update { it.copy(timerOn = on) }
                    if (!on) model.reset()
                })
            }
            if (prefs.timerOn) {
                Stepper(stringResource(R.string.focus_len), state.focusMin, 1, FocusTimer.FOCUS_MAX_MIN) {
                    model.dispatch(Action.SetDuration(TimerMode.FOCUS, it))
                }
                Stepper(stringResource(R.string.break_len), state.breakMin, 1, FocusTimer.BREAK_MAX_MIN) {
                    model.dispatch(Action.SetDuration(TimerMode.BREAK, it))
                }
                Row(Modifier.fillMaxWidth().heightIn(min = 52.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.awake), fontSize = 16.sp, modifier = Modifier.weight(1f).padding(end = 12.dp))
                    Switch(colors = monoSwitchColors(), checked = prefs.awake, onCheckedChange = { on -> model.settings.update { it.copy(awake = on) } })
                }
                Row(Modifier.fillMaxWidth().heightIn(min = 52.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.notify), fontSize = 16.sp, modifier = Modifier.weight(1f).padding(end = 12.dp))
                    Switch(colors = monoSwitchColors(), checked = prefs.notify, onCheckedChange = { on -> model.settings.update { it.copy(notify = on) } })
                }
            }

            // Lock during focus
            SectionTitle(stringResource(R.string.lock))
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

            SectionTitle(stringResource(R.string.about))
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
            val update by Updates.available.collectAsStateWithLifecycle()
            update?.let { u ->
                Row(Modifier.fillMaxWidth().padding(top = 8.dp).heightIn(min = 52.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.upd_avail, u.alpha), fontSize = 16.sp, color = c.step, modifier = Modifier.weight(1f))
                    OutlinedButton(onClick = { host.open(u.apk) }) { Text(stringResource(R.string.upd_get)) }
                }
            }
            NavRow(stringResource(R.string.help), null, onHelp)
            NavRow(stringResource(R.string.share_app), null) {
                host.share(ctx.getString(R.string.share_text) + " " + TaskLink.APP_URL)
            }
            ResetRow(onReset = {
                val before = model.controller.resetAll()
                val prefsBefore = model.settings.reset()
                notify.show(ctx.getString(R.string.reset_done)) {
                    model.controller.restoreAll(before)
                    model.settings.update { prefsBefore }
                }
            })
            Text("Mono · " + stringResource(R.string.version, host.versionName), color = c.muted, fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp))
        }
    }
}

/** A row that opens something, with an optional second line. */
@Composable
private fun NavRow(title: String, sub: String?, onClick: () -> Unit) {
    val c = LocalMono.current
    Row(
        Modifier.fillMaxWidth().heightIn(min = 52.dp).clickable(role = Role.Button, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 16.sp)
            if (sub != null) Text(sub, color = c.muted, fontSize = 14.sp)
        }
        Icon(MonoIcons.Chevron, null, tint = c.muted)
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
