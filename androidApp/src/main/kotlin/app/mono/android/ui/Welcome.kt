package app.mono.android.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.mono.android.MonoModel
import app.mono.android.Prefs
import app.mono.android.R
import mono.SyncStatus
import mono.model.MonoState

/** The very first screen: what Mono is about, and one button. */
@Composable
fun WelcomeScreen(model: MonoModel, host: AppHost, prefs: Prefs, onStart: () -> Unit) {
    val c = LocalMono.current
    var connecting by remember { mutableStateOf(false) }
    val sync by model.controller.syncStatus.collectAsStateWithLifecycle()
    fun done() { model.settings.update { it.copy(welcomed = true) } }
    // Also after a scanned code or an opened link
    LaunchedEffect(sync is SyncStatus.Off) { if (sync !is SyncStatus.Off) done() }
    if (connecting) {
        BackHandler { connecting = false }
        Box(Modifier.fillMaxSize().background(c.bg).safeDrawingPadding()) { SyncScreen(model, host, onBack = { connecting = false }) }
        return
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Backdrop(prefs)
        Column(Modifier.safeDrawingPadding().widthIn(max = 520.dp).fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.weight(1f))
            BasicText(
                "mono", maxLines = 1, autoSize = TextAutoSize.StepBased(40.sp, 96.sp),
                style = TextStyle(color = c.fg, fontFamily = c.displayFont, fontWeight = c.displayWeight, letterSpacing = (-.05).em, textAlign = TextAlign.Center),
                modifier = Modifier.semantics { heading() },
            )
            Text(stringResource(R.string.welcome_text), fontSize = 20.sp, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 12.dp))
            Spacer(Modifier.weight(1f))
            MonoButton(stringResource(R.string.welcome_go), { done(); onStart() }, Kind.STEP, Modifier.fillMaxWidth().testTag("welcomeGo"), big = true)
            Box(
                Modifier.padding(top = 8.dp).heightIn(min = 48.dp).clip(CircleShape).clickable(role = Role.Button) { connecting = true }.padding(horizontal = 16.dp).testTag("welcomeConnect"),
                contentAlignment = Alignment.Center,
            ) { Text(stringResource(R.string.welcome_connect), textDecoration = TextDecoration.Underline, fontSize = 15.sp) }
        }
    }
}

/** The way through Mono as a picture: collect, pick three, do one. */
@Composable
fun FlowPicture() {
    val c = LocalMono.current
    @Composable
    fun step(icon: ImageVector?, title: Int, text: Int) = Row(Modifier.fillMaxWidth().semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(52.dp).background(c.button, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
            if (icon != null) Icon(icon, null, tint = c.fg, modifier = Modifier.size(24.dp)) else Text("3", fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
        }
        Column(Modifier.padding(start = 14.dp)) {
            Text(stringResource(title), fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Text(stringResource(text), fontSize = 15.sp, color = c.muted)
        }
    }
    @Composable
    fun arrow() = Box(Modifier.width(52.dp).height(28.dp), contentAlignment = Alignment.Center) { Icon(MonoIcons.Down, null, tint = c.muted, modifier = Modifier.size(18.dp)) }
    Column {
        step(MonoIcons.Plus, R.string.flow_collect, R.string.flow_collect_text)
        arrow()
        step(null, R.string.flow_pick, R.string.flow_pick_text)
        arrow()
        step(MonoIcons.Target, R.string.flow_do, R.string.flow_do_text)
        Text(stringResource(R.string.flow_next), fontSize = 15.sp, color = c.muted, modifier = Modifier.padding(top = 14.dp))
    }
}

/** Shown once, when someone changes from the simple list to the full Mono. */
@Composable
fun FocusIntro(onDismiss: () -> Unit, onTry: () -> Unit) = FullDialog(stringResource(R.string.intro_title), onDismiss) {
    val c = LocalMono.current
    Column(
        Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(28.dp, Alignment.CenterVertically),
    ) {
        // One task stands out, the others step back behind it
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(20.dp)) {
            @Composable
            fun waiting(width: Int) = Box(Modifier.size(width.dp, 10.dp).background(c.line, CircleShape))
            waiting(140)
            Row(Modifier.height(84.dp).background(c.step, RoundedCornerShape(22.dp)).padding(horizontal = 24.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(28.dp).background(c.stepFg, CircleShape).padding(2.dp).background(c.step, CircleShape))
                Box(Modifier.padding(start = 14.dp).size(130.dp, 12.dp).background(c.stepFg, CircleShape))
            }
            waiting(180)
            waiting(120)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.one_at_a_time), fontSize = 22.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
            Text(stringResource(R.string.intro_text), color = c.muted, fontSize = 16.sp, textAlign = TextAlign.Center)
        }
        Text(stringResource(R.string.intro_timer), color = c.muted, fontSize = 15.sp, textAlign = TextAlign.Center)
    }
    MonoButton(stringResource(R.string.intro_go), onTry, Kind.STEP, Modifier.fillMaxWidth().padding(20.dp).testTag("introGo"), big = true)
}

/** The hints on Start after the first change to the full Mono: add a task, bring it to Now, find the board. */
enum class TourStep(val number: Int, val text: Int, val action: Int) {
    ADD(1, R.string.tour_add, R.string.tour_add_go), PULL(2, R.string.tour_pull, R.string.tour_pull_go), BOARD(3, R.string.tour_board, R.string.tour_board_go);

    companion object {
        /** Which hint fits is read from the tasks, so that nothing can get out of step; [Prefs.tour] only remembers what was confirmed. */
        fun of(prefs: Prefs, s: MonoState): TourStep? {
            val open = s.now + s.backlog + s.later
            return when {
                prefs.simple || prefs.tour >= Prefs.TOUR_OVER || s.doneText != null -> null
                prefs.tour == 0 && open.isEmpty() && s.history.isEmpty() -> ADD
                prefs.tour < 2 && s.focus == null && open.isNotEmpty() -> PULL
                else -> BOARD
            }
        }
    }
}

private val Tip = GenericShape { size, _ -> moveTo(0f, 0f); lineTo(size.width, 0f); lineTo(size.width / 2, size.height); close() }

/** One hint. It stands right above the large button it is about and takes its own place, so it never covers the task. */
@Composable
fun TourBubble(step: TourStep, onGo: () -> Unit, onSkip: () -> Unit) {
    val c = LocalMono.current
    Column(Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.widthIn(max = 420.dp).fillMaxWidth().background(c.fg, RoundedCornerShape(14.dp)).padding(start = 16.dp, end = 10.dp, top = 14.dp, bottom = 6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (step == TourStep.BOARD) Icon(if (c.shapes) MonoIcons.ShapeBoard else MonoIcons.Columns, null, tint = c.bg, modifier = Modifier.padding(end = 10.dp).size(18.dp))
                Text(stringResource(step.text), color = c.bg, fontSize = 15.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${step.number}/${TourStep.entries.size}", color = c.bg.copy(alpha = .8f), fontSize = 13.sp, modifier = Modifier.weight(1f))
                val skip = stringResource(R.string.tour_skip)
                Box(
                    Modifier.heightIn(min = 48.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onSkip).semantics { contentDescription = skip }.testTag("tourSkip").padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center,
                ) { Text(stringResource(R.string.skip), color = c.bg, fontSize = 15.sp) }
                Box(Modifier.heightIn(min = 48.dp).clip(CircleShape).clickable(role = Role.Button, onClick = onGo).testTag("tourGo"), contentAlignment = Alignment.Center) {
                    Text(stringResource(step.action), color = c.fg, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.background(c.bg, CircleShape).padding(horizontal = 14.dp, vertical = 8.dp))
                }
            }
        }
        // The board is a tab, not the button below
        if (step != TourStep.BOARD) Box(Modifier.size(18.dp, 9.dp).background(c.fg, Tip))
    }
}
