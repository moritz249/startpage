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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.mono.android.MonoModel
import app.mono.android.R
import mono.SyncStatus
import mono.board.RawDeflate
import mono.board.TaskLink

/**
 * “Continue on another device” (the web app's #movePanel): the open tasks in a link, as QR code, to send or to copy.
 * Opening the link on the other device replaces its list (with undo); see [TaskLink].
 */
@Composable
fun MoveScreen(model: MonoModel, host: AppHost, onBack: () -> Unit, onSync: () -> Unit) {
    val c = LocalMono.current
    val ctx = LocalContext.current
    val notify = LocalNotify.current
    val state by model.state.collectAsStateWithLifecycle()
    val sync by model.controller.syncStatus.collectAsStateWithLifecycle()
    val link = remember(state.now, state.backlog, state.later, state.doneText, state.colors, state.notes) {
        TaskLink.link(state, RawDeflate::deflate)
    }
    val qr = remember(link) { runCatching { qrBitmap(link) }.getOrNull() }   // too much for a QR code → null
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(stringResource(R.string.move_sec), onBack)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (qr != null) {
                Image(
                    qr, contentDescription = stringResource(R.string.move_sec), filterQuality = FilterQuality.None,
                    modifier = Modifier.padding(top = 12.dp).size(240.dp).background(Color.White, RoundedCornerShape(8.dp)).padding(10.dp),
                )
            }
            Text(
                stringResource(if (qr != null) R.string.move_scan else R.string.move_too_big),
                color = c.muted, fontSize = 15.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 16.dp),
            )
            Row(Modifier.fillMaxWidth().padding(top = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { host.share(link) }, modifier = Modifier.weight(1f).height(48.dp)) {
                    Text(stringResource(R.string.move_share))
                }
                OutlinedButton(
                    onClick = { host.copy(link); notify.show(ctx.getString(R.string.copied), null) },
                    modifier = Modifier.weight(1f).height(48.dp),
                ) { Text(stringResource(R.string.copy_link)) }
            }
            Text(stringResource(R.string.move_how), color = c.muted, fontSize = 13.sp, modifier = Modifier.padding(top = 16.dp))
            if (sync == SyncStatus.Off) {   // people moving tasks often actually want sync
                Row(
                    Modifier.fillMaxWidth().padding(top = 16.dp).heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onSync),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(R.string.move_to_sync), fontSize = 15.sp, modifier = Modifier.weight(1f))
                    Icon(MonoIcons.Chevron, null, tint = c.muted)
                }
            }
        }
    }
}
