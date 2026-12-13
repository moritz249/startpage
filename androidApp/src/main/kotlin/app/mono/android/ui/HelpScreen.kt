package app.mono.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.mono.android.R
import mono.model.MonoState

/** “How it works” (#helpOv), the touch version of the web app's helpHtml. */
@Composable
fun HelpScreen(state: MonoState, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(stringResource(R.string.help), onBack)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            HelpRow(MonoIcons.Check, R.string.help_done_t, stringResource(R.string.help_done))
            HelpRow(MonoIcons.Plus, R.string.help_add_t, stringResource(R.string.help_add))
            HelpRow(MonoIcons.Play, R.string.help_timer_t, stringResource(R.string.help_timer, state.focusMin, state.breakMin))
            HelpRow(null, R.string.help_step_t, stringResource(R.string.help_step))
            HelpRow(MonoIcons.Columns, R.string.help_board_t, stringResource(R.string.help_board))
            HelpRow(MonoIcons.Zen, R.string.help_zen_t, stringResource(R.string.help_zen))
            HelpRow(null, R.string.help_size_t, stringResource(R.string.help_size), aa = true)
            HelpRow(MonoIcons.More, R.string.help_edit_t, stringResource(R.string.help_edit))
        }
    }
}

/** Icon on the left (the step colour dot for “Coloured button”, Aa for size), title, one line of text. */
@Composable
private fun HelpRow(icon: ImageVector?, title: Int, text: String, aa: Boolean = false) {
    val c = LocalMono.current
    Row(verticalAlignment = Alignment.Top) {
        Box(Modifier.size(36.dp).background(if (icon == null && !aa) c.step else c.faint, CircleShape), contentAlignment = Alignment.Center) {
            when {
                icon != null -> Icon(icon, null, tint = c.fg, modifier = Modifier.size(18.dp))
                aa -> Text("Aa", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = c.fg)
            }
        }
        Column(Modifier.weight(1f).padding(start = 14.dp)) {
            Text(stringResource(title), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(text, fontSize = 15.sp, color = c.muted, modifier = Modifier.fillMaxWidth().padding(top = 2.dp))
        }
    }
}
