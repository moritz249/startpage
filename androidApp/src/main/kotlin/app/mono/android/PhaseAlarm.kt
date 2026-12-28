package app.mono.android

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import mono.model.TimerMode

/** Exact alarm at the end of the running timer phase (see [PhaseReceiver]). */
object PhaseAlarm {
    private const val CODE = 2
    private const val ACTION = "app.mono.android.PHASE_END"

    private fun intent(c: Context, endsAt: Long = 0, mode: TimerMode = TimerMode.FOCUS) =
        Intent(c, PhaseReceiver::class.java).setAction(ACTION).putExtra("endsAt", endsAt).putExtra("mode", mode.key)

    fun schedule(c: Context, endsAt: Long, mode: TimerMode, @Suppress("UNUSED_PARAMETER") task: String?) {
        val pi = PendingIntent.getBroadcast(c, CODE, intent(c, endsAt, mode), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val am = c.getSystemService(AlarmManager::class.java)
        exact(am, endsAt, pi)
    }

    fun cancel(c: Context) {
        val pi = PendingIntent.getBroadcast(c, CODE, intent(c), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_NO_CREATE) ?: return
        c.getSystemService(AlarmManager::class.java).cancel(pi)
    }

    fun read(i: Intent): Pair<TimerMode, Long> =
        (TimerMode.fromKey(i.getStringExtra("mode") ?: "") ?: TimerMode.FOCUS) to i.getLongExtra("endsAt", 0)
}

/** Exact alarm at the end of the running routine step (see [StepReceiver]). */
object StepAlarm {
    private const val CODE = 4

    fun update(c: Context, endsAt: Long) {
        val pi = PendingIntent.getBroadcast(
            c, CODE, Intent(c, StepReceiver::class.java).putExtra("endsAt", endsAt), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val am = c.getSystemService(AlarmManager::class.java)
        if (endsAt > System.currentTimeMillis()) exact(am, endsAt, pi) else am.cancel(pi)
    }
}
