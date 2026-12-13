package app.mono.android.ui

import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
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
import mono.Action
import mono.SyncStatus
import mono.model.TimerMode
import mono.timer.FocusTimer

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(model: MonoModel, host: AppHost, prefs: Prefs, onBack: () -> Unit, onSync: () -> Unit) {
    val c = LocalMono.current
    val ctx = LocalContext.current
    val notify = LocalNotify.current
    val state by model.state.collectAsStateWithLifecycle()
    val sync by model.controller.syncStatus.collectAsStateWithLifecycle()
    val lockedUntil by model.lock.lockedUntil.collectAsStateWithLifecycle()
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(stringResource(R.string.settings), onBack)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 32.dp)) {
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

            // Timer
            SectionTitle(stringResource(R.string.timer))
            Row(Modifier.fillMaxWidth().heightIn(min = 52.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.timer_on), fontSize = 16.sp, modifier = Modifier.weight(1f))
                Switch(checked = prefs.timerOn, onCheckedChange = { on ->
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
            }

            // Lock during focus
            SectionTitle(stringResource(R.string.lock))
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                val modes = listOf(LockMode.OFF to R.string.lock_off, LockMode.SITES to R.string.lock_sites, LockMode.DEVICE to R.string.lock_device)
                modes.forEachIndexed { i, (m, label) ->
                    SegmentedButton(
                        selected = prefs.lockMode == m,
                        onClick = { model.settings.update { it.withLockMode(m) } },
                        shape = SegmentedButtonDefaults.itemShape(i, modes.size),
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

            // Appearance (this device only)
            SectionTitle(stringResource(R.string.appearance))
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                val themes = listOf(ThemeChoice.SYSTEM to R.string.theme_system, ThemeChoice.LIGHT to R.string.theme_light, ThemeChoice.DARK to R.string.theme_dark)
                themes.forEachIndexed { i, (t, label) ->
                    SegmentedButton(
                        selected = prefs.theme == t, onClick = { model.settings.update { it.copy(theme = t) } },
                        shape = SegmentedButtonDefaults.itemShape(i, themes.size),
                    ) { Text(stringResource(label)) }
                }
            }
            Stepper(stringResource(R.string.task_size), prefs.taskScale, Prefs.SCALE_MIN, Prefs.SCALE_MAX, step = 10, suffix = "%") { v ->
                model.settings.update { it.copy(taskScale = v) }
            }

            SectionTitle(stringResource(R.string.about))
            Text("Mono · " + stringResource(R.string.version, host.versionName), color = c.muted, fontSize = 14.sp)
        }
    }
}

@Composable
fun syncLine(s: SyncStatus, now: Long): String = when (s) {
    SyncStatus.Off -> stringResource(R.string.sync_off_state)
    is SyncStatus.Connecting -> stringResource(R.string.sync_connecting)
    is SyncStatus.Failed -> stringResource(R.string.sync_offline)
    is SyncStatus.Synced -> {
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
