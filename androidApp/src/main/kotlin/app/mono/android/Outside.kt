package app.mono.android

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.drawable.Icon
import android.net.VpnService
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.view.View
import android.widget.RemoteViews
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import app.mono.android.ui.IconMode
import app.mono.android.ui.IconSet
import app.mono.android.ui.Look
import app.mono.android.ui.MonoTokens
import app.mono.android.ui.iconBitmap
import app.mono.android.ui.wallpaperBitmap
import mono.Action
import mono.board.TaskDetails
import mono.look.CustomThemes
import mono.model.MonoState
import mono.model.TimerMode
import mono.timer.FocusTimer
import kotlin.math.sqrt

/** What is seen of Mono outside the app: the widget and the notification of the running timer. As Glance.swift in the iPhone app. */
data class Glance(
    /** The large task; in the simple mode the first one in the list. */
    val task: String?,
    val icon: String?,
    val next: List<String>,
    /** Number of open tasks, without those for someday. */
    val open: Int,
    val simple: Boolean,
    /** The running or paused phase, null while the timer is off. */
    val phase: Phase?,
    val light: MonoTokens,
    val dark: MonoTokens,
    val strength: Int,
) {
    /** [left]: remaining ms while the timer is paused, otherwise null. */
    data class Phase(val isBreak: Boolean, val endsAt: Long, val left: Long?)

    companion object {
        fun of(s: MonoState, p: Prefs): Glance {
            // In the simple mode what its list shows; Someday only counts there if it isn't a section of its own
            val list = s.now + s.backlog + if (p.simple && !p.simpleLater) s.later else emptyList()
            val tasks = if (p.simple) list else s.now
            val isBreak = s.timer.mode == TimerMode.BREAK
            val look = Look.of(p, CustomThemes.list(s))
            return Glance(
                task = tasks.firstOrNull(), icon = tasks.firstOrNull()?.let { TaskDetails.icon(s, it) },
                next = (if (p.simple) tasks.drop(1) else s.now.drop(1) + s.backlog).take(3), open = list.size, simple = p.simple,
                phase = when {
                    p.simple || !p.timerOn || FocusTimer.isFresh(s) -> null
                    s.timer.running -> Phase(isBreak, s.timer.endsAt, null)
                    else -> Phase(isBreak, 0, FocusTimer.remaining(s, 0))
                },
                // A theme that is always light or always dark looks the same here
                light = if (look.mode == ThemeChoice.DARK) look.dark else look.light, dark = if (look.mode == ThemeChoice.LIGHT) look.light else look.dark,
                strength = p.wallpaperStrength,
            )
        }
    }
}

/** Buttons outside the app: pause or resume the timer. */
class ActionReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) = (c.applicationContext as MonoApp).toggleTimer()

    companion object {
        fun toggle(c: Context): PendingIntent =
            PendingIntent.getBroadcast(c, 5, Intent(c, ActionReceiver::class.java), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }
}

/** Only while no whole-device lock runs: that one can't be paused inside the app either. */
fun MonoApp.toggleTimer() {
    if (needsImport || FocusLock.until(this) > System.currentTimeMillis()) return
    controller.tick()
    val p = settings.prefs.value
    if (p.simple || !p.timerOn) return
    controller.dispatch(if (controller.state.value.timer.running) Action.HoldTimer else Action.StartTimer)
    val t = controller.state.value.timer
    if (t.running && t.mode == TimerMode.FOCUS && p.siteBlock) {
        FocusLock.blockSites(this, t.endsAt, p.blockList())
        FocusLock.quiet { if (VpnService.prepare(this) == null) startService(Intent(this, BlockVpn::class.java)) }
    }
}

/** The current task on the home screen, with the timer while it runs, what comes next if there is room, and + for a new task. */
class TaskWidget : AppWidgetProvider() {
    override fun onUpdate(c: Context, m: AppWidgetManager, ids: IntArray) = update(c.applicationContext as MonoApp)
    override fun onAppWidgetOptionsChanged(c: Context, m: AppWidgetManager, id: Int, options: Bundle) = update(c.applicationContext as MonoApp)

    companion object {
        private val NEXT = listOf(R.id.widget_next1, R.id.widget_next2, R.id.widget_next3)

        fun update(app: MonoApp, glance: Glance? = null) {
            val m = AppWidgetManager.getInstance(app) ?: return
            val ids = m.getAppWidgetIds(ComponentName(app, TaskWidget::class.java))
            if (ids.isEmpty() || app.needsImport) return   // before the first start the layout itself says what to do
            val g = glance ?: Glance.of(app.controller.state.value, app.settings.prefs.value)
            ids.forEach { id -> FocusLock.quiet { m.updateAppWidget(id, views(app, g, m.getAppWidgetOptions(id))) } }
        }

        fun views(c: Context, g: Glance, options: Bundle): RemoteViews {
            val night = c.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK == Configuration.UI_MODE_NIGHT_YES
            val v = RemoteViews(c.packageName, R.layout.widget_task)
            // Since Android 12 the launcher itself changes between both, before that it stays as it was at the last update
            fun color(id: Int, method: String, of: (MonoTokens) -> Color) {
                if (Build.VERSION.SDK_INT >= 31) v.setColorInt(id, method, of(g.light).toArgb(), of(g.dark).toArgb())
                else v.setInt(id, method, of(if (night) g.dark else g.light).toArgb())
            }
            fun image(id: Int, of: (MonoTokens) -> Bitmap) {
                if (Build.VERSION.SDK_INT >= 31) v.setIcon(id, "setImageIcon", Icon.createWithBitmap(of(g.light)), Icon.createWithBitmap(of(g.dark)))
                else v.setImageViewBitmap(id, of(if (night) g.dark else g.light))
            }
            fun show(id: Int, on: Boolean) = v.setViewVisibility(id, if (on) View.VISIBLE else View.GONE)

            val w = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH).takeIf { it > 0 } ?: 160
            val h = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT).takeIf { it > 0 } ?: 160
            // Sharp enough, but small: Android limits how much a widget may send
            val density = minOf(c.resources.displayMetrics.density, sqrt(400_000f / (w * h)))
            image(R.id.widget_bg) { wallpaperBitmap(it, g.strength, w, h, density) }

            val phase = g.phase
            val left = phase?.left
            val task = g.task ?: c.getString(if (g.simple) R.string.widget_empty else R.string.nothing_now)
            v.setTextViewText(R.id.widget_label, when {
                phase != null -> phaseName(c, phase)
                g.open > 0 -> c.getString(if (g.simple) R.string.tasks else R.string.now) + " · " + c.resources.getQuantityString(R.plurals.open_tasks, g.open, g.open)
                else -> c.getString(if (g.simple) R.string.tasks else R.string.now)
            })
            v.setTextViewText(R.id.widget_text, task)
            v.setInt(R.id.widget_text, "setMaxLines", if (h < 120 || phase != null) 2 else 4)
            color(R.id.widget_label, "setTextColor") { it.muted }
            listOf(R.id.widget_text, R.id.widget_time, R.id.widget_paused).forEach { id -> color(id, "setTextColor") { it.fg } }
            listOf(R.id.widget_new, R.id.widget_hold).forEach { id -> color(id, "setColorFilter") { it.fg } }

            val icon = g.icon?.takeIf { g.light.icons != IconMode.OFF && IconSet.has(it) }
            show(R.id.widget_icon, icon != null)
            if (icon != null) image(R.id.widget_icon) { iconBitmap(icon, it, (24 * c.resources.displayMetrics.density).toInt()) }

            show(R.id.widget_timer, phase != null)
            show(R.id.widget_time, phase != null && left == null)
            show(R.id.widget_paused, left != null)
            if (phase != null) {
                if (left == null) {
                    v.setChronometer(R.id.widget_time, SystemClock.elapsedRealtime() + phase.endsAt - System.currentTimeMillis(), null, true)
                    v.setChronometerCountDown(R.id.widget_time, true)
                } else v.setTextViewText(R.id.widget_paused, Day.countdown((left + 999) / 1000))
                v.setImageViewResource(R.id.widget_hold, if (left == null) R.drawable.ic_pause else R.drawable.ic_play)
                v.setContentDescription(R.id.widget_hold, c.getString(if (left == null) R.string.hold else R.string.resume))
                v.setOnClickPendingIntent(R.id.widget_hold, ActionReceiver.toggle(c))
            }

            show(R.id.widget_next, w >= 230 && g.next.isNotEmpty())
            color(R.id.widget_next_label, "setTextColor") { it.muted }
            v.setTextViewText(R.id.widget_next_label, c.getString(R.string.up_next))
            NEXT.forEachIndexed { i, id ->
                show(id, i < g.next.size)
                v.setTextViewText(id, g.next.getOrNull(i).orEmpty())
                color(id, "setTextColor") { it.fg }
            }

            v.setContentDescription(R.id.widget_new, c.getString(R.string.new_task))
            v.setOnClickPendingIntent(R.id.widget_new, Notifications.open(c, NEW))
            v.setOnClickPendingIntent(R.id.widget_root, Notifications.open(c, if (g.simple) "board" else "start"))
            return v
        }
    }
}

fun phaseName(c: Context, p: Glance.Phase): String = c.getString(if (p.left != null) R.string.paused else if (p.isBreak) R.string.break_mode else R.string.focus)

/** Opens the sheet for a new task instead of a tab, see [Notifications.GO]. */
const val NEW = "new"

/** “New task” when the app's icon is held down. */
fun offerShortcut(c: Context) = FocusLock.quiet {
    val intent = Intent(c, MainActivity::class.java).setAction("app.mono.android.GO_$NEW").putExtra(Notifications.GO, NEW)
    ShortcutManagerCompat.setDynamicShortcuts(c, listOf(
        ShortcutInfoCompat.Builder(c, NEW).setShortLabel(c.getString(R.string.new_task)).setIcon(IconCompat.createWithResource(c, R.drawable.ic_new)).setIntent(intent).build(),
    ))
}

/** “New task” among the quick settings, which can also be reached from the lock screen. */
class NewTaskTile : TileService() {
    override fun onStartListening() {
        qsTile?.apply { state = Tile.STATE_INACTIVE; updateTile() }
    }

    @Suppress("DEPRECATION", "StartActivityAndCollapseDeprecated")
    override fun onClick() = unlockAndRun {
        if (Build.VERSION.SDK_INT >= 34) startActivityAndCollapse(Notifications.open(this, NEW))
        else startActivityAndCollapse(Intent(this, MainActivity::class.java).putExtra(Notifications.GO, NEW).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }
}
