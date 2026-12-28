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
import app.mono.android.Prefs
import app.mono.android.R

/** “How it works”: one line for each thing that can't be seen right away. */
@Composable
fun HelpScreen(prefs: Prefs, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(stringResource(R.string.help), onBack)
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(top = 8.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            if (!prefs.simple) FlowPicture()
            HelpRow(MonoIcons.Plus, R.string.help_add_t, stringResource(if (prefs.simple) R.string.help_add_simple else R.string.help_add))
            HelpRow(MonoIcons.Calendar, R.string.help_dates_t, stringResource(R.string.help_dates))
            HelpRow(MonoIcons.Note, R.string.help_edit_t, stringResource(R.string.help_edit))
            HelpRow(MonoIcons.ListIcon, R.string.help_sort_t, stringResource(R.string.help_sort))
            if (!prefs.simple) {
                HelpRow(MonoIcons.Columns, R.string.help_board_t, stringResource(R.string.help_board))
                HelpRow(MonoIcons.Play, R.string.help_timer_t, stringResource(R.string.help_timer))
                HelpRow(MonoIcons.Zen, R.string.help_zen_t, stringResource(R.string.help_zen))
                HelpRow(MonoIcons.Zoom, R.string.help_size_t, stringResource(R.string.help_size))
            }
            HelpRow(MonoIcons.Repeat, R.string.help_routines_t, stringResource(R.string.help_routines))
        }
    }
}

/** Icon on the left, title, one line of text. */
@Composable
private fun HelpRow(icon: ImageVector, title: Int, text: String) {
    val c = LocalMono.current
    Row(verticalAlignment = Alignment.Top) {
        Box(Modifier.size(36.dp).background(c.faint, CircleShape), contentAlignment = Alignment.Center) { Icon(icon, null, tint = c.fg, modifier = Modifier.size(18.dp)) }
        Column(Modifier.weight(1f).padding(start = 14.dp)) {
            Text(stringResource(title), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(text, fontSize = 15.sp, color = c.muted, modifier = Modifier.fillMaxWidth().padding(top = 2.dp))
        }
    }
}
