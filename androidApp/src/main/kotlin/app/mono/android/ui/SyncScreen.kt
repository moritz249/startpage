package app.mono.android.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.mono.android.MonoModel
import app.mono.android.R
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import kotlinx.coroutines.launch
import mono.SyncStatus
import mono.sync.SyncCode

/** Sync: turn on (code + QR for the other device), join with a code, link or QR scan, copy the code, new code, turn off, delete the data on the server. */
@Composable
fun SyncScreen(model: MonoModel, host: AppHost, onBack: () -> Unit) {
    val c = LocalMono.current
    val ctx = LocalContext.current
    val notify = LocalNotify.current
    val status by model.controller.syncStatus.collectAsStateWithLifecycle()
    val code = model.controller.syncCode
    var input by remember { mutableStateOf("") }
    var bad by remember { mutableStateOf(false) }
    var ask by remember { mutableStateOf<LinkAsk?>(null) }
    var adding by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    fun join(v: String) {
        if (model.controller.startSync(v)) { input = ""; bad = false } else bad = true
    }
    if (adding && code != null) {
        BackHandler { adding = false }
        AddDevice(code, host) { adding = false }
        return
    }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(stringResource(R.string.sync), onBack)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (code == null || status == SyncStatus.Off) {
                Text(stringResource(R.string.sync_how), color = c.muted, fontSize = 15.sp, modifier = Modifier.padding(vertical = 8.dp))
                Button(onClick = { model.controller.newSyncCode(); adding = true }, modifier = Modifier.fillMaxWidth().height(52.dp).padding(top = 4.dp)) {
                    Text(stringResource(R.string.sync_start))
                }
                SectionTitle(stringResource(R.string.sync_join_title), Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = input, onValueChange = { input = it; bad = false }, singleLine = true, isError = bad,
                    placeholder = { Text(stringResource(R.string.sync_join_ph)) },
                    supportingText = { if (bad) Text(stringResource(R.string.sync_bad)) },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None, autoCorrectEnabled = false, imeAction = ImeAction.Go),
                    keyboardActions = KeyboardActions(onGo = { join(input) }),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = { host.scanQr { join(it) } }, modifier = Modifier.weight(1f).height(48.dp)) { Text(stringResource(R.string.sync_scan)) }
                    Button(onClick = { join(input) }, modifier = Modifier.weight(1f).height(48.dp)) { Text(stringResource(R.string.sync_join)) }
                }
            } else {
                MonoCard {
                    Column(Modifier.fillMaxWidth().padding(16.dp)) {
                        Text(syncLine(status, model.clock.now()), color = if (status is SyncStatus.Failed) c.danger else c.fg, fontSize = 16.sp)
                        Text(stringResource(R.string.sync_safe), color = c.muted, fontSize = 14.sp)
                    }
                }
                DeviceList(model, host)
                Button(onClick = { adding = true }, modifier = Modifier.fillMaxWidth().padding(top = 12.dp).height(52.dp)) { Text("+ " + stringResource(R.string.dev_add)) }
                MonoCard(Modifier.padding(top = 24.dp)) {
                    ActionRow(stringResource(R.string.sync_lost)) {
                        ask = LinkAsk(ctx.getString(R.string.sync_new_title), ctx.getString(R.string.sync_new_body), ctx.getString(R.string.sync_new)) {
                            // may have ended while the question was open
                            if (model.controller.syncCode != null) { model.controller.newSyncCode(); adding = true }
                        }
                    }
                    CardDivider()
                    ActionRow(stringResource(R.string.sync_stop)) { model.controller.stopSync() }
                    CardDivider()
                    ActionRow(stringResource(R.string.sync_del), danger = true) {
                        if (!deleting) ask = LinkAsk(ctx.getString(R.string.sync_del_title), ctx.getString(R.string.sync_del_body), ctx.getString(R.string.delete)) {
                            deleting = true
                            scope.launch {
                                val ok = model.controller.deleteSyncData()
                                deleting = false
                                notify.show(ctx.getString(if (ok) R.string.sync_del_done else R.string.sync_del_fail), null)
                            }
                        }
                    }
                }
            }
        }
    }
    ask?.let { a -> LinkAskDialog(a, onDismiss = { ask = null }, onGo = { ask = null; a.onGo() }) }
}

/** The only place that shows the code: QR code to scan, or the code and the link to send. */
@Composable
private fun AddDevice(code: String, host: AppHost, onBack: () -> Unit) {
    val c = LocalMono.current
    val ctx = LocalContext.current
    val notify = LocalNotify.current
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(stringResource(R.string.dev_add), onBack)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val qr = remember(code) { qrBitmap(SyncCode.link(code)) }
            Image(
                qr, contentDescription = SyncCode.link(code), filterQuality = FilterQuality.None,
                modifier = Modifier.padding(top = 12.dp).size(220.dp).background(Color.White, RoundedCornerShape(8.dp)).padding(10.dp),
            )
            Text(stringResource(R.string.dev_scan), fontSize = 16.sp, modifier = Modifier.padding(top = 12.dp))
            Text(
                SyncCode.format(code), fontFamily = FontFamily.Monospace, fontSize = 16.sp, maxLines = 1, softWrap = false,
                modifier = Modifier.padding(top = 20.dp, bottom = 12.dp),
            )
            Button(
                onClick = { host.copy(SyncCode.format(code)); notify.show(ctx.getString(R.string.copied), null) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
            ) { Text(stringResource(R.string.copy_code)) }
            OutlinedButton(onClick = { host.share(SyncCode.link(code)) }, modifier = Modifier.fillMaxWidth().padding(top = 10.dp).height(52.dp)) {
                Text(stringResource(R.string.dev_send_link))
            }
            Text(stringResource(R.string.dev_add_hint), color = c.muted, fontSize = 14.sp, modifier = Modifier.padding(top = 16.dp))
        }
    }
}

/** Connected devices (the web app's #devSec): this device first with Rename, the others with Remove (undo). */
@Composable
private fun DeviceList(model: MonoModel, host: AppHost) {
    val c = LocalMono.current
    val ctx = LocalContext.current
    val notify = LocalNotify.current
    val state by model.state.collectAsStateWithLifecycle()
    val list = remember(state) { model.controller.devices() }
    val me = list.firstOrNull()?.id
    var rename by remember { mutableStateOf(false) }
    SectionTitle(stringResource(R.string.dev_sec), Modifier.fillMaxWidth().padding(top = 12.dp))
    val today = remember { java.time.LocalDate.now() }
    list.forEach { d ->
        val mine = d.id == me
        Row(Modifier.fillMaxWidth().heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(d.name, fontSize = 16.sp, maxLines = 1)
                val days = java.time.temporal.ChronoUnit.DAYS.between(
                    java.time.Instant.ofEpochMilli(d.seen).atZone(java.time.ZoneId.systemDefault()).toLocalDate(), today,
                ).toInt().coerceAtLeast(0)
                Text(
                    when {
                        mine -> stringResource(R.string.dev_this)
                        days == 0 -> stringResource(R.string.dev_today)
                        days == 1 -> stringResource(R.string.dev_yesterday)
                        else -> stringResource(R.string.dev_ago, days)
                    },
                    color = c.muted, fontSize = 14.sp,
                )
            }
            if (mine) {
                OutlinedButton(onClick = { rename = true }) { Text(stringResource(R.string.dev_rename)) }
            } else {
                OutlinedButton(onClick = {
                    val before = model.controller.removeDevice(d.id)
                    notify.show(ctx.getString(R.string.dev_removed, d.name)) { model.controller.undoRemoveDevice(d.id, before) }
                }) { Text(stringResource(R.string.dev_remove)) }
            }
        }
    }
    Text(
        stringResource(if (list.size < 2) R.string.dev_none else R.string.dev_hint),
        color = c.muted, fontSize = 13.sp, modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
    )
    if (rename) TextDialog(
        stringResource(R.string.dev_rename), host.deviceName, onDismiss = { rename = false },
        onSave = { host.renameDevice(it); rename = false }, placeholder = stringResource(R.string.dev_name_ph), maxLength = 40,
    )
}

/** QR code as a bitmap, one pixel per module (scaled up without smoothing). */
fun qrBitmap(text: String): ImageBitmap {
    val m = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, 0, 0, mapOf(EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M, EncodeHintType.MARGIN to 0))
    val bmp = android.graphics.Bitmap.createBitmap(m.width, m.height, android.graphics.Bitmap.Config.ARGB_8888)
    for (y in 0 until m.height) for (x in 0 until m.width) bmp.setPixel(x, y, if (m[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
    return bmp.asImageBitmap()
}
