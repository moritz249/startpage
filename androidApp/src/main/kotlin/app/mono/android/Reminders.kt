package app.mono.android

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import mono.board.TaskDetails
import mono.model.MonoState
import mono.routine.Routine
import mono.routine.Routines

/** Which reminders are due when: tasks with a reminder time and routines with days and a time. */
object ReminderPlan {
    /** [titles] are the tasks due at that moment (they share one notification) or the name of the routine [routineId]. */
    data class Item(val at: Long, val titles: List<String>, val routineId: String? = null)

    const val DAYS = 14

    /** Everything from [from] on, for the next two weeks, the nearest first. */
    fun items(s: MonoState, prefs: Prefs, from: Long): List<Item> {
        val first = Day.date(from)
        val tasks = if (Note.DUE in prefs.notesOff) emptyList() else (s.now + s.backlog + s.later).mapNotNull { text ->
            val due = TaskDetails.due(s, text) ?: return@mapNotNull null
            val at = due.time?.let { t -> Day.parse(due.day)?.let { Day.at(it, t) } } ?: return@mapNotNull null
            at to text
        }.filter { it.first >= from }.groupBy({ it.first }, { it.second }).map { (at, texts) -> Item(at, texts) }
        val routines = if (!prefs.routinesOn || Note.ROUTINE in prefs.notesOff) emptyList() else Routines.list(s).flatMap { r -> of(r, first, from) }
        return (tasks + routines).sortedBy { it.at }
    }

    private fun of(r: Routine, first: java.time.LocalDate, from: Long): List<Item> {
        val time = r.time ?: return emptyList()
        if (r.steps.isEmpty()) return emptyList()
        val done = if (r.last > 0) Day.date(r.last) else null   // done today: no more reminder for this day
        return (0L until DAYS).map(first::plusDays).filter { Day.weekday(it) in r.days && it != done }
            .mapNotNull { Day.at(it, time) }.filter { it >= from }.map { Item(it, listOf(r.name), r.id) }
    }
}

/**
 * Always one alarm, for the next reminder. [check] shows what has become due since (also after a restart of the phone) and sets the
 * next alarm; it runs whenever something changes, when the alarm goes off and after a restart.
 */
object Reminders {
    private const val CODE = 5
    private const val NEXT = "nextReminder"

    fun check(app: MonoApp, now: Long = System.currentTimeMillis()) {
        val sp = app.getSharedPreferences("reminders", Context.MODE_PRIVATE)
        val s = app.controller.state.value
        val prefs = app.settings.prefs.value
        val planned = sp.getLong(NEXT, 0)
        if (planned in 1..now) {
            ReminderPlan.items(s, prefs, maxOf(planned, now - 86_400_000)).takeWhile { it.at <= now }.forEach { Notifications.reminder(app, it) }
        }
        val next = ReminderPlan.items(s, prefs, now + 1).firstOrNull()?.at ?: 0
        sp.edit().putLong(NEXT, next).apply()
        val am = app.getSystemService(AlarmManager::class.java)
        val pi = PendingIntent.getBroadcast(app, CODE, Intent(app, ReminderReceiver::class.java), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        if (next == 0L) am.cancel(pi) else exact(am, next, pi)
    }
}

/** An exact alarm that also comes while the phone dozes; without the permission, a little later. */
fun exact(am: AlarmManager, at: Long, pi: PendingIntent) = try {
    am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
} catch (_: SecurityException) {
    am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
}
