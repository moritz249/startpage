package app.mono.android;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.media.AudioAttributes;
import android.media.Ringtone;
import android.media.RingtoneManager;
import android.net.Uri;
import android.net.VpnService;
import android.os.Bundle;
import android.os.UserManager;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.View;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/**
 * Mono as an app. When focus starts in Mono, the page calls MonoAndroid.lock(end).
 * The phone is then locked until the end (Lock Task as device owner): no Home, no app switching,
 * no notifications, no power menu. Only the app decides when the lock ends –
 * the page can neither shorten nor lift it.
 */
public class MainActivity extends Activity {
    static final String URL = "https://moritz249.github.io/startpage/";
    static final String HOST = "moritz249.github.io";
    static final long MAX_MS = 245 * 60_000L;   // Mono allows at most 240 min of focus

    static MainActivity current;
    WebView web;
    DevicePolicyManager dpm;
    ComponentName admin;

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("lock", MODE_PRIVATE); }
    /** End of the lock in ms (Unix time), 0 = no lock */
    static long until(Context c) { return prefs(c).getLong("until", 0); }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        dpm = getSystemService(DevicePolicyManager.class);
        admin = new ComponentName(this, AdminReceiver.class);

        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);   // signal at the end of the phase
        s.setTextZoom(100);                             // Mono has its own size controls
        web.addJavascriptInterface(new Bridge(), "MonoAndroid");
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                // only Mono itself: other pages under the same github.io host must not reach the bridge
                if ("https".equals(u.getScheme()) && HOST.equals(u.getHost()) && u.getPath() != null && u.getPath().startsWith("/startpage/")) return false;
                if (!locked()) try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (Exception ignored) {}
                return true;   // never other sites in the app – and none at all during the lock
            }
            @Override public boolean onRenderProcessGone(WebView v, RenderProcessGoneDetail d) { recreate(); return true; }
        });
        setContentView(web);
        if (saved != null) web.restoreState(saved);
        if (web.getUrl() == null) web.loadUrl(URL);
    }

    @Override protected void onSaveInstanceState(Bundle out) { super.onSaveInstanceState(out); web.saveState(out); }
    @Override protected void onResume() { super.onResume(); current = this; checkLock(); }
    @Override protected void onDestroy() { if (current == this) current = null; web.destroy(); super.onDestroy(); }

    // Back: nothing during the lock; otherwise close open dialogs in Mono first
    @Override public void onBackPressed() {
        if (locked()) return;
        web.evaluateJavascript("!!document.querySelector('.overlay.open')", open -> {
            if ("true".equals(open)) web.evaluateJavascript("dispatchEvent(new KeyboardEvent('keydown',{key:'Escape'}))", null);
            else MainActivity.super.onBackPressed();
        });
    }

    boolean locked() { return until(this) > System.currentTimeMillis(); }
    boolean owner() { return dpm != null && dpm.isDeviceOwnerApp(getPackageName()); }
    boolean inLockTask() { return getSystemService(ActivityManager.class).getLockTaskModeState() != ActivityManager.LOCK_TASK_MODE_NONE; }

    /** Lock on or off – depending on whether the stored end time is still in the future. */
    void checkLock() {
        long until = until(this);
        boolean on = until > System.currentTimeMillis();
        WindowManager.LayoutParams lp = getWindow().getAttributes();
        if (on) {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            lp.screenBrightness = 0.05f;   // dimmed
            getWindow().setAttributes(lp);
            paintBars(Color.BLACK);
            if (owner()) { applyOwnerLock(this); BlockVpn.refresh(this); }   // “block sites” already running: switch to fully closed
            quiet(() -> { if (!inLockTask()) startLockTask(); });   // without device owner: Android asks about “screen pinning”
            scheduleEnd(until);
        } else {
            if (until != 0) prefs(this).edit().remove("until").apply();
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            lp.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
            getWindow().setAttributes(lp);
            paintBars(barColor);
            release(this);
            quiet(() -> { if (inLockTask()) stopLockTask(); });
            // “block sites” still active but the VPN isn't running (app killed, switched off): start it again
            if (BlockVpn.blockUntil(this) > System.currentTimeMillis() && BlockVpn.running == null) startBlock(false);
        }
        web.evaluateJavascript("window.monoLockChanged && monoLockChanged()", null);
    }

    interface Step { void run() throws Exception; }
    static void quiet(Step r) { try { r.run(); } catch (Exception ignored) {} }

    /** Device owner: close everything beyond Mono. Each step separately, so one failing step doesn't prevent the rest. */
    static void applyOwnerLock(Context c) {
        DevicePolicyManager d = c.getSystemService(DevicePolicyManager.class);
        ComponentName a = new ComponentName(c, AdminReceiver.class);
        String pkg = c.getPackageName();
        quiet(() -> d.setLockTaskPackages(a, new String[]{pkg}));
        // Only the lock screen remains (with emergency call); no Home, no app switching, no notifications, no power menu
        quiet(() -> d.setLockTaskFeatures(a, DevicePolicyManager.LOCK_TASK_FEATURE_KEYGUARD));
        // Restarting doesn't help: Mono is the home screen until the end, safe mode is disabled
        quiet(() -> {
            IntentFilter home = new IntentFilter(Intent.ACTION_MAIN);
            home.addCategory(Intent.CATEGORY_HOME);
            home.addCategory(Intent.CATEGORY_DEFAULT);
            d.addPersistentPreferredActivity(a, home, new ComponentName(c, MainActivity.class));
        });
        quiet(() -> d.addUserRestriction(a, UserManager.DISALLOW_SAFE_BOOT));
        // No connections: a VPN that swallows everything – always-on, no traffic gets past it (Wi-Fi and mobile data)
        quiet(() -> d.setAlwaysOnVpnPackage(a, pkg, true));
    }

    /** Lift the lock (also from the alarm, when the app isn't open). “Block sites” keeps running if still active. */
    static void release(Context c) {
        unlockPolicies(c);
        BlockVpn.refresh(c);
    }

    /** Revert the lock's device owner policies */
    static void unlockPolicies(Context c) {
        DevicePolicyManager d = c.getSystemService(DevicePolicyManager.class);
        String pkg = c.getPackageName();
        if (d == null || !d.isDeviceOwnerApp(pkg)) return;
        ComponentName a = new ComponentName(c, AdminReceiver.class);
        quiet(() -> d.clearPackagePersistentPreferredActivities(a, pkg));
        quiet(() -> d.clearUserRestriction(a, UserManager.DISALLOW_SAFE_BOOT));
        quiet(() -> { if (pkg.equals(d.getAlwaysOnVpnPackage(a))) d.setAlwaysOnVpnPackage(a, null, false); });
    }

    /** Block sites: start the VPN – the first time, Android asks for permission once (only if ask, otherwise silently) */
    void startBlock(boolean ask) {
        Intent consent;
        try { consent = VpnService.prepare(this); } catch (Exception e) { return; }
        if (consent == null) { quiet(() -> startService(new Intent(this, BlockVpn.class))); if (ask) reportBlock(); return; }
        if (ask) quiet(() -> startActivityForResult(consent, REQ_VPN));
    }

    /** Tell Mono whether the site block is really running (short message at the bottom) */
    void reportBlock() {
        web.postDelayed(() -> {
            BlockVpn v = BlockVpn.running;
            long end = BlockVpn.blockUntil(this);
            boolean ok = v != null && v.mode == BlockVpn.SITES || locked();
            web.evaluateJavascript(ok ? "window.monoBlockOk && monoBlockOk(" + end + ")" : "window.monoBlockFailed && monoBlockFailed()", null);
        }, 1500);
    }
    static final int REQ_VPN = 7;
    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req != REQ_VPN) return;
        if (res == RESULT_OK) quiet(() -> startService(new Intent(this, BlockVpn.class)));
        reportBlock();   // declined: message that nothing is blocked
    }

    /** Alarm at the end – rings and lifts the lock, even with the screen off. */
    void scheduleEnd(long at) { alarm(at, 0, null); }

    void alarm(long at, int code, String action) {
        AlarmManager am = getSystemService(AlarmManager.class);
        PendingIntent pi = PendingIntent.getBroadcast(this, code, new Intent(this, EndReceiver.class).setAction(action),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        try { am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi); }
        catch (SecurityException e) { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi); }
    }

    static Ringtone tone;   // keep a reference, otherwise the sound cuts off
    static void signal(Context c) {
        try {
            tone = RingtoneManager.getRingtone(c, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION));
            if (tone != null) {
                tone.setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)   // alarm volume – audible even on silent
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
                tone.play();
            }
        } catch (Exception ignored) {}
        Vibrator v = c.getSystemService(Vibrator.class);
        if (v != null) v.vibrate(VibrationEffect.createWaveform(new long[]{0, 400, 200, 400, 200, 400}, -1));
    }

    /** Colour of the top and bottom bars like the Mono theme (black during the lock) */
    int barColor = Color.parseColor("#fafaf9");
    void setBar(String css) {
        try { barColor = Color.parseColor(css.trim()); } catch (Exception e) { return; }
        if (!locked()) paintBars(barColor);
    }
    void paintBars(int c) {
        getWindow().setStatusBarColor(c);
        getWindow().setNavigationBarColor(c);
        double lum = (0.299 * Color.red(c) + 0.587 * Color.green(c) + 0.114 * Color.blue(c)) / 255;
        int flags = lum > 0.6 ? View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR : 0;
        getWindow().getDecorView().setSystemUiVisibility(flags);
        web.setBackgroundColor(c);
    }

    /** Reachable from the page as window.MonoAndroid */
    class Bridge {
        @JavascriptInterface public void lock(double endsAt) {
            long end = (long) endsAt, now = System.currentTimeMillis();
            if (end <= now + 1000 || end > now + MAX_MS) return;
            if (until(MainActivity.this) > now) return;   // already running: neither shorten nor extend
            prefs(MainActivity.this).edit().putLong("until", end).commit();
            runOnUiThread(MainActivity.this::checkLock);
        }
        /** 2 = blockSites also accepts custom domains like spiegel.de (since 1.5) */
        @JavascriptInterface public int siteApi() { return 2; }
        /** Block all distracting sites until endsAt (older Mono versions) */
        @JavascriptInterface public void block(double endsAt) { blockSites(endsAt, ""); }
        /** Block the selected sites (comma-separated short codes and custom domains, empty = all) until endsAt. Extending and adding sites works, shortening doesn't. */
        @JavascriptInterface public void blockSites(double endsAt, String sites) {
            long end = (long) endsAt, now = System.currentTimeMillis();
            if (end <= now + 1000 || end > now + MAX_MS) return;
            SharedPreferences p = prefs(MainActivity.this);
            long old = BlockVpn.blockUntil(MainActivity.this);
            String was = old > now ? p.getString("blockSites", "") : null;
            String list = BlockVpn.merge(was, sites);
            if (old >= end && list.equals(was)) return;
            long until = Math.max(old, end);
            p.edit().putLong("block", until).putString("blockSites", list).commit();
            runOnUiThread(() -> { if (until > old) alarm(until, 1, EndReceiver.BLOCK); BlockVpn.refresh(MainActivity.this); startBlock(true); });
        }
        @JavascriptInterface public double lockedUntil() {
            long u = until(MainActivity.this);
            return u > System.currentTimeMillis() ? u : 0;
        }
        @JavascriptInterface public void bar(String color) { runOnUiThread(() -> setBar(color)); }
        /** Is Mono set up as device owner (= real lock possible)? */
        @JavascriptInterface public boolean isOwner() { return owner(); }
        /** Remove the setup again – never during a lock. Afterwards the app can be uninstalled normally. */
        @JavascriptInterface public boolean releaseOwner() {
            if (locked() || !owner()) return false;
            release(MainActivity.this);
            quiet(() -> dpm.setLockTaskPackages(admin, new String[0]));
            quiet(() -> dpm.clearDeviceOwnerApp(getPackageName()));
            return !owner();
        }
    }
}
