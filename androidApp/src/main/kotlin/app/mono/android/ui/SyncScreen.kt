package app.mono.android.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import mono.SyncStatus
import mono.sync.SyncCode

/** Sync: turn on (code + QR for the other device), join with a code, link or QR scan, new code, turn off. */
@Composable
fun SyncScreen(model: MonoModel, host: AppHost, onBack: () -> Unit) {
    val c = LocalMono.current
    val ctx = LocalContext.current
    val notify = LocalNotify.current
    val status by model.controller.syncStatus.collectAsStateWithLifecycle()
    val code = model.controller.syncCode
    var input by remember { mutableStateOf("") }
    var bad by remember { mutableStateOf(false) }
    fun join(v: String) {
        if (model.controller.startSync(v)) { input = ""; bad = false } else bad = true
    }
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(stringResource(R.string.sync), onBack)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(stringResource(R.string.sync_how), color = c.muted, fontSize = 15.sp, modifier = Modifier.padding(vertical = 8.dp))
            if (code == null || status == SyncStatus.Off) {
                Button(onClick = { model.controller.newSyncCode() }, modifier = Modifier.fillMaxWidth().height(52.dp).padding(top = 4.dp)) {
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
                val qr = remember(code) { qrBitmap(SyncCode.link(code)) }
                Image(
                    qr, contentDescription = SyncCode.link(code), filterQuality = FilterQuality.None,
                    modifier = Modifier.padding(top = 12.dp).size(220.dp).background(Color.White, RoundedCornerShape(8.dp)).padding(10.dp),
                )
                Text(
                    SyncCode.format(code), fontFamily = FontFamily.Monospace, fontSize = 16.sp, maxLines = 1, softWrap = false,
                    modifier = Modifier.padding(top = 16.dp).clickable(role = Role.Button) {
                        host.copy(SyncCode.format(code)); notify.show(ctx.getString(R.string.copied), null)
                    }.padding(8.dp),
                )
                Text(syncLine(status, model.clock.now()), color = if (status is SyncStatus.Failed) c.danger else c.muted, fontSize = 14.sp)
                Row(Modifier.fillMaxWidth().padding(top = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(onClick = { host.copy(SyncCode.link(code)); notify.show(ctx.getString(R.string.copied), null) }, modifier = Modifier.weight(1f).height(48.dp)) {
                        Text(stringResource(R.string.copy_link))
                    }
                    OutlinedButton(onClick = { model.controller.newSyncCode() }, modifier = Modifier.weight(1f).height(48.dp)) {
                        Text(stringResource(R.string.sync_new))
                    }
                }
                Text(stringResource(R.string.sync_new_hint), color = c.muted, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
                TextButton(onClick = { model.controller.stopSync() }, modifier = Modifier.padding(top = 16.dp)) {
                    Text(stringResource(R.string.sync_stop), color = c.danger)
                }
            }
        }
    }
}

/** QR code as a bitmap, one pixel per module (scaled up without smoothing). */
fun qrBitmap(text: String): ImageBitmap {
    val m = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, 0, 0, mapOf(EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M, EncodeHintType.MARGIN to 0))
    val bmp = android.graphics.Bitmap.createBitmap(m.width, m.height, android.graphics.Bitmap.Config.ARGB_8888)
    for (y in 0 until m.height) for (x in 0 until m.width) bmp.setPixel(x, y, if (m[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
    return bmp.asImageBitmap()
}
