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
 * Mono als App. Startet man in Mono den Fokus, ruft die Seite MonoAndroid.lock(Ende) auf.
 * Dann ist das Handy bis zum Ende gesperrt (Lock Task als Geräteinhaber): kein Home, kein App-Wechsel,
 * keine Benachrichtigungen, kein Ein/Aus-Menü. Die App allein entscheidet, wann die Sperre endet –
 * die Seite kann sie weder verkürzen noch aufheben.
 */
public class MainActivity extends Activity {
    static final String URL = "https://moritz249.github.io/startpage/";
    static final String HOST = "moritz249.github.io";
    static final long MAX_MS = 125 * 60_000L;   // Mono erlaubt höchstens 120 Min. Fokus

    static MainActivity current;
    WebView web;
    DevicePolicyManager dpm;
    ComponentName admin;

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("lock", MODE_PRIVATE); }
    /** Ende der Sperre in ms (Unix-Zeit), 0 = keine Sperre */
    static long until(Context c) { return prefs(c).getLong("until", 0); }

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        dpm = getSystemService(DevicePolicyManager.class);
        admin = new ComponentName(this, AdminReceiver.class);

        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);   // Signal am Ende der Phase
        s.setTextZoom(100);                             // Mono hat eigene Größen-Regler
        web.addJavascriptInterface(new Bridge(), "MonoAndroid");
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                if (HOST.equals(u.getHost())) return false;
                if (!locked()) try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (Exception ignored) {}
                return true;   // fremde Seiten nie in der App – und während der Sperre gar nicht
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

    // Zurück: während der Sperre nichts; sonst erst offene Fenster in Mono schließen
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

    /** Sperre an oder aus – je nachdem, ob das gespeicherte Ende noch in der Zukunft liegt. */
    void checkLock() {
        long until = until(this);
        boolean on = until > System.currentTimeMillis();
        WindowManager.LayoutParams lp = getWindow().getAttributes();
        if (on) {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            lp.screenBrightness = 0.05f;   // gedimmt
            getWindow().setAttributes(lp);
            paintBars(Color.BLACK);
            if (owner()) { applyOwnerLock(this); BlockVpn.refresh(this); }   // läuft schon „Seiten sperren“: auf ganz zu umschalten
            quiet(() -> { if (!inLockTask()) startLockTask(); });   // ohne Geräteinhaber: Android fragt nach „Bildschirm anheften“
            scheduleEnd(until);
        } else {
            if (until != 0) prefs(this).edit().remove("until").apply();
            getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
            lp.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE;
            getWindow().setAttributes(lp);
            paintBars(barColor);
            release(this);
            quiet(() -> { if (inLockTask()) stopLockTask(); });
            // „Seiten sperren“ noch aktiv, aber das VPN läuft nicht (App beendet, abgeschaltet): wieder starten
            if (BlockVpn.blockUntil(this) > System.currentTimeMillis() && BlockVpn.running == null) startBlock(false);
        }
        web.evaluateJavascript("window.monoLockChanged && monoLockChanged()", null);
    }

    interface Step { void run() throws Exception; }
    static void quiet(Step r) { try { r.run(); } catch (Exception ignored) {} }

    /** Geräteinhaber: alles zu, was über Mono hinausgeht. Jeder Schritt einzeln, damit einer allein nicht alles verhindert. */
    static void applyOwnerLock(Context c) {
        DevicePolicyManager d = c.getSystemService(DevicePolicyManager.class);
        ComponentName a = new ComponentName(c, AdminReceiver.class);
        String pkg = c.getPackageName();
        quiet(() -> d.setLockTaskPackages(a, new String[]{pkg}));
        // Nur der Sperrbildschirm bleibt (mit Notruf); kein Home, kein App-Wechsel, keine Benachrichtigungen, kein Ein/Aus-Menü
        quiet(() -> d.setLockTaskFeatures(a, DevicePolicyManager.LOCK_TASK_FEATURE_KEYGUARD));
        // Neustart hilft nicht: Mono ist bis zum Ende der Startbildschirm, abgesicherter Modus ist aus
        quiet(() -> {
            IntentFilter home = new IntentFilter(Intent.ACTION_MAIN);
            home.addCategory(Intent.CATEGORY_HOME);
            home.addCategory(Intent.CATEGORY_DEFAULT);
            d.addPersistentPreferredActivity(a, home, new ComponentName(c, MainActivity.class));
        });
        quiet(() -> d.addUserRestriction(a, UserManager.DISALLOW_SAFE_BOOT));
        // Keine Verbindungen: ein VPN, das alles verschluckt – fest eingestellt, kein Datenverkehr daran vorbei (WLAN und mobile Daten)
        quiet(() -> d.setAlwaysOnVpnPackage(a, pkg, true));
    }

    /** Sperre aufheben (auch aus dem Wecker heraus, wenn die App gerade nicht offen ist). „Seiten sperren“ läuft weiter, falls noch aktiv. */
    static void release(Context c) {
        unlockPolicies(c);
        BlockVpn.refresh(c);
    }

    /** Geräteinhaber-Regeln der Sperre zurücknehmen */
    static void unlockPolicies(Context c) {
        DevicePolicyManager d = c.getSystemService(DevicePolicyManager.class);
        String pkg = c.getPackageName();
        if (d == null || !d.isDeviceOwnerApp(pkg)) return;
        ComponentName a = new ComponentName(c, AdminReceiver.class);
        quiet(() -> d.clearPackagePersistentPreferredActivities(a, pkg));
        quiet(() -> d.clearUserRestriction(a, UserManager.DISALLOW_SAFE_BOOT));
        quiet(() -> { if (pkg.equals(d.getAlwaysOnVpnPackage(a))) d.setAlwaysOnVpnPackage(a, null, false); });
    }

    /** Seiten sperren: VPN starten – beim ersten Mal fragt Android einmal nach der Erlaubnis (nur wenn ask, sonst still) */
    void startBlock(boolean ask) {
        Intent consent;
        try { consent = VpnService.prepare(this); } catch (Exception e) { return; }
        if (consent == null) { quiet(() -> startService(new Intent(this, BlockVpn.class))); if (ask) reportBlock(); return; }
        if (ask) quiet(() -> startActivityForResult(consent, REQ_VPN));
    }

    /** Mono Bescheid geben, ob die Seiten-Sperre wirklich läuft (kurze Meldung unten) */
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
        reportBlock();   // abgelehnt: Meldung, dass nichts gesperrt ist
    }

    /** Wecker aufs Ende – klingelt und hebt die Sperre auf, auch wenn das Display aus ist. */
    void scheduleEnd(long at) { alarm(at, 0, null); }

    void alarm(long at, int code, String action) {
        AlarmManager am = getSystemService(AlarmManager.class);
        PendingIntent pi = PendingIntent.getBroadcast(this, code, new Intent(this, EndReceiver.class).setAction(action),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        try { am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi); }
        catch (SecurityException e) { am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi); }
    }

    static Ringtone tone;   // Referenz halten, sonst bricht der Ton ab
    static void signal(Context c) {
        try {
            tone = RingtoneManager.getRingtone(c, RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION));
            if (tone != null) {
                tone.setAudioAttributes(new AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)   // Lautstärke des Weckers – hörbar auch auf lautlos
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build());
                tone.play();
            }
        } catch (Exception ignored) {}
        Vibrator v = c.getSystemService(Vibrator.class);
        if (v != null) v.vibrate(VibrationEffect.createWaveform(new long[]{0, 400, 200, 400, 200, 400}, -1));
    }

    /** Farbe der Leisten oben und unten wie das Mono-Theme (während der Sperre schwarz) */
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

    /** Von der Seite aus erreichbar als window.MonoAndroid */
    class Bridge {
        @JavascriptInterface public void lock(double endsAt) {
            long end = (long) endsAt, now = System.currentTimeMillis();
            if (end <= now + 1000 || end > now + MAX_MS) return;
            if (until(MainActivity.this) > now) return;   // läuft schon: weder verkürzen noch verlängern
            prefs(MainActivity.this).edit().putLong("until", end).commit();
            runOnUiThread(MainActivity.this::checkLock);
        }
        /** 2 = blockSites nimmt auch eigene Namen wie spiegel.de an (ab 1.5) */
        @JavascriptInterface public int siteApi() { return 2; }
        /** Alle ablenkenden Seiten bis endsAt sperren (ältere Mono-Versionen) */
        @JavascriptInterface public void block(double endsAt) { blockSites(endsAt, ""); }
        /** Ausgewählte Seiten (Kürzel und eigene Namen durch Komma getrennt, leer = alle) bis endsAt sperren. Verlängern und Seiten dazunehmen geht, verkürzen nicht. */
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
        /** Ist Mono als Geräteinhaber eingerichtet (= echte Sperre möglich)? */
        @JavascriptInterface public boolean isOwner() { return owner(); }
        /** Einrichtung wieder entfernen – nie während einer Sperre. Danach lässt sich die App normal deinstallieren. */
        @JavascriptInterface public boolean releaseOwner() {
            if (locked() || !owner()) return false;
            release(MainActivity.this);
            quiet(() -> dpm.setLockTaskPackages(admin, new String[0]));
            quiet(() -> dpm.clearDeviceOwnerApp(getPackageName()));
            return !owner();
        }
    }
}
