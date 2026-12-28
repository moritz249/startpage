package app.mono.android

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** End of the device lock or of the site block. */
class EndReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        if (i.action == BLOCK) {   // end of "block sites": silent, the phase alarm rings
            BlockVpn.refresh(c)
            return
        }
        val until = FocusLock.until(c)
        if (until == 0L) return
        if (until > System.currentTimeMillis() + 1500) return   // stale alarm: the right one is still to come
        FocusLock.signal(c.applicationContext)
        val a = MainActivity.current
        if (a != null) {
            a.runOnUiThread { a.checkLock() }
        } else {
            FocusLock.prefs(c).edit().remove("until").apply()
            FocusLock.release(c)
        }
    }

    companion object {
        const val BLOCK = "app.mono.android.BLOCK_END"
    }
}

/** End of a timer phase: notification, sound and vibration, even when the app is closed. */
class PhaseReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        val (mode, endsAt) = PhaseAlarm.read(i)
        (c.applicationContext as MonoApp).onPhaseAlarm(mode, endsAt)
    }
}

/** End of a routine step: the same, but the step goes on into overtime. */
class StepReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) = (c.applicationContext as MonoApp).onStepAlarm(i.getLongExtra("endsAt", 0))
}

/** A reminder is due, or the alarms have to be set again: after a restart, an update, or a change of the clock. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(c: Context, i: Intent) {
        val app = c.applicationContext as MonoApp
        if (app.needsImport) return   // the old app's data comes first, with the first start of this one
        app.controller   // sets the alarms of the timer again
        Reminders.check(app)
    }
}
