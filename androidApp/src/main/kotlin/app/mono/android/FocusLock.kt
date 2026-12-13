package app.mono.android

import android.app.ActivityManager
import android.app.AlarmManager
import android.app.PendingIntent
import android.app.admin.DeviceAdminReceiver
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.UserManager
import android.os.VibrationEffect
import android.os.Vibrator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Needed so Mono can become device owner (`adb shell dpm set-device-owner app.mono.android/.AdminReceiver`). */
class AdminReceiver : DeviceAdminReceiver()

/**
 * The focus lock, ported from the WebView shell (android/…/MainActivity.java). Same stored keys ("lock" preferences:
 * `until`, `block`, `blockSites`), so an update over the shell takes over a running lock.
 *
 * - Whole device: Lock Task as device owner until the end; no Home, no app switching, no notifications, no internet,
 *   Mono stays the home screen across restarts. Without device owner, Android's screen pinning is used.
 * - Distracting sites: the DNS-only VPN ([BlockVpn]) until the end of the focus time.
 * Once started, a lock can neither be shortened nor lifted early.
 */
object FocusLock {
    const val MAX_MS = 125 * 60_000L   // focus is at most 120 min

    private val _lockedUntil = MutableStateFlow(0L)
    /** End of the running device lock, 0 if none (for the UI). */
    val lockedUntil: StateFlow<Long> = _lockedUntil.asStateFlow()

    @JvmStatic fun prefs(c: Context): SharedPreferences = c.getSharedPreferences("lock", Context.MODE_PRIVATE)

    /** End of the device lock in ms, 0 = none. */
    @JvmStatic fun until(c: Context): Long = prefs(c).getLong("until", 0)

    fun locked(c: Context): Boolean = until(c) > System.currentTimeMillis()

    fun refreshState(c: Context) {
        _lockedUntil.value = until(c).takeIf { it > System.currentTimeMillis() } ?: 0L
    }

    fun isOwner(c: Context): Boolean = c.getSystemService(DevicePolicyManager::class.java)?.isDeviceOwnerApp(c.packageName) == true

    /** Starts the device lock until [end]. Returns false if the end is out of range or a lock is already running. */
    fun lock(c: Context, end: Long, now: Long = System.currentTimeMillis()): Boolean {
        if (end <= now + 1000 || end > now + MAX_MS) return false
        if (until(c) > now) return false   // already running: neither shorten nor extend
        prefs(c).edit().putLong("until", end).commit()
        refreshState(c)
        return true
    }

    /**
     * Blocks the given sites (short codes and custom domains; empty = all) until [end]. A running block can be extended and
     * get more sites, never fewer or shorter. Returns false if nothing changed.
     */
    fun blockSites(c: Context, end: Long, sites: String, now: Long = System.currentTimeMillis()): Boolean {
        if (end <= now + 1000 || end > now + MAX_MS) return false
        val p = prefs(c)
        val old = BlockVpn.blockUntil(c)
        val was = if (old > now) p.getString("blockSites", "") else null
        val list = BlockVpn.merge(was, sites)
        if (old >= end && list == was) return false
        val until = maxOf(old, end)
        p.edit().putLong("block", until).putString("blockSites", list).commit()
        if (until > old) alarm(c, until, 1, EndReceiver.BLOCK)
        BlockVpn.refresh(c)
        return true
    }

    /** Is the site block really running (VPN up), or the whole device locked? */
    fun blockRunning(c: Context): Boolean = BlockVpn.running?.mode == BlockVpn.SITES || locked(c)

    /** Device owner: close everything beyond Mono. Each step separately, so one failing step doesn't prevent the rest. */
    fun applyOwnerLock(c: Context) {
        val d = c.getSystemService(DevicePolicyManager::class.java) ?: return
        val a = ComponentName(c, AdminReceiver::class.java)
        val pkg = c.packageName
        quiet { d.setLockTaskPackages(a, arrayOf(pkg)) }
        // Only the lock screen remains (with emergency call); no Home, no app switching, no notifications, no power menu
        quiet { d.setLockTaskFeatures(a, DevicePolicyManager.LOCK_TASK_FEATURE_KEYGUARD) }
        // Restarting doesn't help: Mono is the home screen until the end, safe mode is disabled
        quiet {
            val home = IntentFilter(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                addCategory(Intent.CATEGORY_DEFAULT)
            }
            d.addPersistentPreferredActivity(a, home, ComponentName(c, MainActivity::class.java))
        }
        quiet { d.addUserRestriction(a, UserManager.DISALLOW_SAFE_BOOT) }
        // No connections: a VPN that swallows everything, always-on with lockdown
        quiet { d.setAlwaysOnVpnPackage(a, pkg, true) }
    }

    /** Lifts the lock (also from the alarm, when the app isn't open). A site block keeps running if still active. */
    fun release(c: Context) {
        unlockPolicies(c)
        BlockVpn.refresh(c)
        refreshState(c)
    }

    /** Reverts the lock's device owner policies. */
    @JvmStatic fun unlockPolicies(c: Context) {
        val d = c.getSystemService(DevicePolicyManager::class.java) ?: return
        val pkg = c.packageName
        if (!d.isDeviceOwnerApp(pkg)) return
        val a = ComponentName(c, AdminReceiver::class.java)
        quiet { d.clearPackagePersistentPreferredActivities(a, pkg) }
        quiet { d.clearUserRestriction(a, UserManager.DISALLOW_SAFE_BOOT) }
        quiet { if (pkg == d.getAlwaysOnVpnPackage(a)) d.setAlwaysOnVpnPackage(a, null, false) }
    }

    /** Removes the device owner setup, never during a lock. Afterwards the app can be uninstalled normally. */
    fun releaseOwner(c: Context): Boolean {
        if (locked(c) || !isOwner(c)) return false
        val d = c.getSystemService(DevicePolicyManager::class.java)
        release(c)
        quiet { d.setLockTaskPackages(ComponentName(c, AdminReceiver::class.java), emptyArray()) }
        @Suppress("DEPRECATION") quiet { d.clearDeviceOwnerApp(c.packageName) }   // still the only way for an app to step down
        return !isOwner(c)
    }

    fun inLockTask(c: Context): Boolean =
        c.getSystemService(ActivityManager::class.java).lockTaskModeState != ActivityManager.LOCK_TASK_MODE_NONE

    /** Exact alarm, also while idle; [code] keeps lock end (0), block end (1) and phase end (2) apart. */
    fun alarm(c: Context, at: Long, code: Int, action: String?, receiver: Class<*> = EndReceiver::class.java) {
        val am = c.getSystemService(AlarmManager::class.java)
        val pi = PendingIntent.getBroadcast(
            c, code, Intent(c, receiver).setAction(action), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        try {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
        } catch (_: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
        }
    }

    fun cancelAlarm(c: Context, code: Int, action: String?, receiver: Class<*>) {
        val pi = PendingIntent.getBroadcast(
            c, code, Intent(c, receiver).setAction(action), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_NO_CREATE,
        ) ?: return
        c.getSystemService(AlarmManager::class.java).cancel(pi)
    }

    private var tone: Ringtone? = null   // keep a reference, otherwise the sound cuts off

    /** Rings at alarm volume (audible even on silent) and vibrates. */
    fun signal(c: Context) {
        quiet {
            tone = RingtoneManager.getRingtone(c, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION))?.apply {
                audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
                play()
            }
        }
        quiet {
            c.getSystemService(Vibrator::class.java)
                ?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 400, 200, 400, 200, 400), -1))
        }
    }

    inline fun quiet(block: () -> Unit) {
        try {
            block()
        } catch (_: Exception) {
        }
    }
}
