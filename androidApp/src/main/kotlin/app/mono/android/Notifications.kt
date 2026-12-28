package app.mono.android

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat

/** Kinds of notifications that can be switched off, named as in the web app. */
object Note {
    const val FOCUS = "focus"
    const val BREAK = "break"
    const val STEP = "step"
    const val ROUTINE = "rout"
    const val DUE = "due"
}

/** All notifications of the app. Each kind has its own channel, so Android's settings can treat them separately, too. */
object Notifications {
    const val TIMER = "timer"
    private const val STEP = "step"
    private const val DUE = "due"
    private const val RUNNING = "running"
    private const val ROUTINE = "routine"
    const val PHASE_ID = 1
    const val STEP_ID = 2
    private const val RUNNING_ID = 5

    /** Extra of the activity's intent: which tab to open. */
    const val GO = "go"

    private fun manager(c: Context) = c.getSystemService(NotificationManager::class.java)

    fun createChannels(c: Context) {
        fun channel(id: String, name: Int, ownSound: Boolean) = NotificationChannel(id, c.getString(name), NotificationManager.IMPORTANCE_HIGH).apply {
            if (ownSound) {   // the app rings itself, at alarm volume
                setSound(null, null)
                enableVibration(false)
            }
        }
        manager(c).createNotificationChannels(listOf(
            channel(TIMER, R.string.channel_timer, true), channel(STEP, R.string.channel_step, true),
            channel(DUE, R.string.channel_due, false), channel(ROUTINE, R.string.channel_routine, false),
            NotificationChannel(RUNNING, c.getString(R.string.channel_running), NotificationManager.IMPORTANCE_LOW).apply { setShowBadge(false) },
        ))
    }

    fun allowed(c: Context) = ContextCompat.checkSelfPermission(c, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED ||
        android.os.Build.VERSION.SDK_INT < 33

    fun open(c: Context, tab: String): PendingIntent = PendingIntent.getActivity(
        c, tab.hashCode(), Intent(c, MainActivity::class.java).setAction("app.mono.android.GO_$tab").putExtra(GO, tab).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
    )

    private fun show(c: Context, id: Int, tag: String?, channel: String, title: String, text: String, tab: String, silent: Boolean = false) {
        if (!allowed(c)) return
        val n: Notification = NotificationCompat.Builder(c, channel)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(open(c, tab))
            .setAutoCancel(true)
            .setSilent(silent)
            .setCategory(if (channel == TIMER || channel == STEP) NotificationCompat.CATEGORY_ALARM else NotificationCompat.CATEGORY_REMINDER)
            .build()
        manager(c).notify(tag, id, n)
    }

    fun focusOver(c: Context, breakMin: Int) =
        show(c, PHASE_ID, null, TIMER, c.getString(R.string.notif_focus_title), c.getString(R.string.notif_focus_body, breakMin), "start")

    fun breakOver(c: Context, focus: String?) =
        show(c, PHASE_ID, null, TIMER, c.getString(R.string.notif_break_title), focus?.let { c.getString(R.string.notif_break_body, it) }.orEmpty(), "start")

    fun stepOver(c: Context, step: String) =
        show(c, STEP_ID, null, STEP, c.getString(R.string.notif_step_title), c.getString(R.string.notif_step_body, step), "start")

    fun reminder(app: MonoApp, r: ReminderPlan.Item) {
        val silent = !app.settings.prefs.value.sound
        if (r.routineId != null) {
            show(app, 3, r.routineId, ROUTINE, app.getString(R.string.notif_routine_title, r.titles[0].ifEmpty { app.getString(R.string.routine) }), app.getString(R.string.notif_routine_body), "routines", silent)
        } else {
            val one = r.titles.singleOrNull()
            show(
                app, 4, r.at.toString(), DUE, one ?: app.getString(R.string.notif_due_many, r.titles.size),
                if (one != null) app.getString(R.string.notif_due_body) else r.titles.joinToString(", "), "board", silent,
            )
        }
    }

    private var shownTimer: Any? = null

    /**
     * The running or paused timer, with a button to pause or resume; Android counts down by itself. From Android 16 on it is also at the top
     * of the screen. Null ends it. Whoever swiped it away gets it back only with the next change of the timer.
     */
    fun timer(c: Context, g: Glance?, taskWhenLocked: Boolean) {
        val phase = g?.phase
        val now = Triple(phase, g?.task, taskWhenLocked)
        if (now == shownTimer) return
        val rest = (phase?.endsAt ?: 0) - System.currentTimeMillis()
        if (g == null || phase == null || phase.left == null && rest <= 0) {
            shownTimer = now
            return clear(c, RUNNING_ID)
        }
        if (!allowed(c)) return   // tried again when that was granted
        shownTimer = now
        val name = phaseName(c, phase) + phase.left?.let { " · " + Day.countdown((it + 999) / 1000) }.orEmpty()
        fun build(task: String?): NotificationCompat.Builder = NotificationCompat.Builder(c, RUNNING)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(task ?: name)
            .setContentText(if (task != null) name else null)
            .setContentIntent(open(c, "start"))
            .setOngoing(true).setOnlyAlertOnce(true).setSilent(true)
            .setCategory(NotificationCompat.CATEGORY_STOPWATCH)
            .setRequestPromotedOngoing(true)
            .addAction(
                if (phase.left == null) R.drawable.ic_pause else R.drawable.ic_play,
                c.getString(if (phase.left == null) R.string.hold else R.string.resume), ActionReceiver.toggle(c),
            )
            .apply {
                // If Mono is stopped meanwhile, no old time stays
                if (phase.left == null) setShowWhen(true).setWhen(phase.endsAt).setUsesChronometer(true).setChronometerCountDown(true).setTimeoutAfter(rest + 2000)
                else setShowWhen(false)
            }
        val task = g.task.takeIf { !phase.isBreak }
        manager(c).notify(
            RUNNING_ID,
            build(task).setVisibility(if (taskWhenLocked || task == null) NotificationCompat.VISIBILITY_PUBLIC else NotificationCompat.VISIBILITY_PRIVATE)
                .setPublicVersion(build(null).build()).build(),
        )
    }

    fun clear(c: Context, id: Int) = manager(c).cancel(id)
}
