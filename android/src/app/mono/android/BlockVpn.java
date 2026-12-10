package app.mono.android;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.LinkProperties;
import android.net.Network;
import android.net.VpnService;
import android.os.ParcelFileDescriptor;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Ein VPN mit zwei Arten:
 * - Sperre („Flugmodus“): nimmt allen Verkehr an und leitet nie weiter. Als festes VPN mit Sperre (Geräteinhaber)
 *   kommt kein Paket daran vorbei – weder über WLAN noch mobile Daten.
 * - Seiten sperren: nur die Namensauflösung (DNS) läuft hierüber. Ablenkende Seiten bekommen „gibt es nicht“,
 *   alles andere wird an den DNS-Server des Netzes weitergereicht. Der übrige Verkehr geht am VPN vorbei.
 */
public class BlockVpn extends VpnService implements Runnable {
    static final int NONE = 0, ALL = 1, SITES = 2;
    static final byte[] DNS_IP = {10, 111, 0, 2};
    /** Je Seite: Kürzel (wie in Mono, SITES) und die Namen, die samt aller Unterseiten gesperrt werden. Gleiche Liste wie in windows/MonoLock.cs (Groups) */
    static final String[][] GROUPS = {
        {"yt", "youtube.com", "youtu.be", "youtube-nocookie.com", "ytimg.com", "googlevideo.com", "youtubei.googleapis.com", "youtube.googleapis.com"},
        {"twitch", "twitch.tv", "ttvnw.net", "jtvnw.net"},
        {"kick", "kick.com"},
        {"netflix", "netflix.com", "nflxvideo.net", "nflximg.net", "nflxext.com", "nflxso.net"},
        {"prime", "primevideo.com", "amazonvideo.com", "aiv-cdn.net", "aiv-delivery.net"},
        {"disney", "disneyplus.com", "disney-plus.net"},
        {"insta", "instagram.com", "cdninstagram.com"},
        {"fb", "facebook.com", "fb.com"},
        {"threads", "threads.net", "threads.com"},
        {"tiktok", "tiktok.com", "tiktokv.com", "tiktokcdn.com", "tiktokcdn-eu.com", "musical.ly"},
        {"x", "x.com", "twitter.com", "twimg.com"},
        {"reddit", "reddit.com", "redd.it", "redditmedia.com", "redditstatic.com"},
        {"snap", "snapchat.com"},
        {"pin", "pinterest.com", "pinimg.com"},
        {"9gag", "9gag.com"},
    };
    /** Gerade gesperrte Namen (aus prefs „blockSites“, siehe domains) */
    static volatile String[] active = domains("");

    static volatile BlockVpn running;
    ParcelFileDescriptor tun;
    int mode = NONE;

    /** Ende von „Seiten sperren“ in ms (Unix-Zeit), 0 = aus */
    static long blockUntil(Context c) { return MainActivity.prefs(c).getLong("block", 0); }
    /** Eigene Seiten: nur reine Namen wie spiegel.de (gleiche Regel wie siteHost in Mono und Helper.Valid unter Windows) */
    static final java.util.regex.Pattern NAME = java.util.regex.Pattern.compile("^(?=.{4,253}$)([a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?\\.)+[a-z0-9-]{2,63}$");
    static boolean valid(String d) { return NAME.matcher(d).matches() && !d.matches("^[0-9.]+$"); }
    /** Kürzel und eigene Namen durch Komma getrennt → Namen. Leer = alle Seiten (so sperren ältere Mono-Versionen) */
    static String[] domains(String ids) {
        List<String> l = new ArrayList<>();
        java.util.Set<String> want = new java.util.HashSet<>(java.util.Arrays.asList(ids.split(",")));
        for (String[] g : GROUPS) if (ids.isEmpty() || want.contains(g[0])) for (int i = 1; i < g.length; i++) l.add(g[i]);
        for (String d : want) if (d.contains(".") && valid(d)) l.add(d);
        return l.toArray(new String[0]);
    }
    static String allIds() { List<String> l = new ArrayList<>(); for (String[] g : GROUPS) l.add(g[0]); return String.join(",", l); }
    /** Auswahl einer laufenden Sperre erweitern, nie verkleinern (wie das Ende). old null = es läuft nichts; "" = alle Kürzel */
    static String merge(String old, String add) {
        if (add == null || add.isEmpty()) add = allIds();
        if ("".equals(old)) old = allIds();
        java.util.TreeSet<String> s = new java.util.TreeSet<>();
        for (String id : add.split(",")) if (!id.trim().isEmpty()) s.add(id.trim());
        if (old != null) for (String id : old.split(",")) if (!id.isEmpty()) s.add(id);
        return String.join(",", s);
    }
    /** Zustand neu prüfen (Ende der Sperre, Wecker, neue Fokuszeit) – nur wenn das VPN gerade läuft */
    static void refresh(Context c) { BlockVpn v = running; if (v != null) v.apply(); }

    @Override public int onStartCommand(Intent i, int flags, int id) {
        running = this;
        apply();
        return mode == NONE ? START_NOT_STICKY : START_STICKY;
    }

    synchronized void apply() {
        long now = System.currentTimeMillis();
        int want = MainActivity.until(this) > now ? ALL : blockUntil(this) > now ? SITES : NONE;
        active = domains(MainActivity.prefs(this).getString("blockSites", ""));   // neue Auswahl gilt sofort, auch bei laufendem VPN
        if (want != ALL) MainActivity.unlockPolicies(this);   // Sperre vorbei (z. B. nach Neustart): festes VPN aufheben
        if (want == mode && tun != null) return;
        close();
        mode = want;
        if (want == NONE) { stopSelf(); return; }
        try {
            Builder b = new Builder().setSession("Mono Fokus").addAddress("10.111.0.1", 32);
            if (want == ALL) {
                tun = b.addAddress("fd00:111::1", 128).addRoute("0.0.0.0", 0).addRoute("::", 0)
                        .establish();   // wird nie gelesen: alles verschwindet
            } else {
                tun = b.addDnsServer(InetAddress.getByAddress(DNS_IP)).addRoute(InetAddress.getByAddress(DNS_IP), 32)
                        .addDisallowedApplication(getPackageName())   // Mono selbst geht direkt ins Netz
                        .establish();
                if (tun != null) new Thread(this, "mono-dns").start();
            }
        } catch (Exception ignored) {}
        if (tun == null) { mode = NONE; stopSelf(); }
    }

    @Override public void onRevoke() { close(); mode = NONE; stopSelf(); }
    @Override public void onDestroy() { close(); if (running == this) running = null; super.onDestroy(); }
    void close() { try { if (tun != null) tun.close(); } catch (Exception ignored) {} tun = null; }

    /* ---------- Seiten sperren: DNS-Pakete aus dem VPN lesen, beantworten oder weiterreichen ---------- */

    @Override public void run() {
        ParcelFileDescriptor t = tun;
        if (t == null) return;
        FileInputStream in = new FileInputStream(t.getFileDescriptor());
        FileOutputStream out = new FileOutputStream(t.getFileDescriptor());
        byte[] buf = new byte[32767];
        while (true) {
            int n;
            try { n = in.read(buf); } catch (Exception e) { return; }   // VPN geschlossen
            if (n < 0) return;
            if (blockUntil(this) <= System.currentTimeMillis()) { new Thread(this::apply).start(); return; }
            // nur IPv4 + UDP an unseren DNS-Server, Port 53
            if (n < 28 || (buf[0] >> 4) != 4 || buf[9] != 17) continue;
            int ihl = (buf[0] & 15) * 4;
            if (n < ihl + 8 + 12 || buf[16] != DNS_IP[0] || buf[17] != DNS_IP[1] || buf[18] != DNS_IP[2] || buf[19] != DNS_IP[3]) continue;
            if (u16(buf, ihl + 2) != 53) continue;
            byte[] src = {buf[12], buf[13], buf[14], buf[15]};
            int srcPort = u16(buf, ihl);
            byte[] q = new byte[n - ihl - 8];
            System.arraycopy(buf, ihl + 8, q, 0, q.length);
            new Thread(() -> answer(q, src, srcPort, out)).start();
        }
    }

    void answer(byte[] q, byte[] src, int srcPort, FileOutputStream out) {
        byte[] r;
        int end = questionEnd(q);
        if (end < 0) return;
        if (blocked(qname(q))) {
            // „gibt es nicht“ (NXDOMAIN): Kopf und Frage zurück, keine Antworten
            r = new byte[end];
            System.arraycopy(q, 0, r, 0, end);
            r[2] = (byte) (0x80 | (q[2] & 0x01));   // Antwort, RD wie in der Frage
            r[3] = (byte) 0x83;                      // RA, NXDOMAIN
            r[6] = r[7] = r[8] = r[9] = r[10] = r[11] = 0;
        } else {
            r = forward(q);
            if (r == null) return;
        }
        byte[] p = udpPacket(r, src, srcPort);
        synchronized (out) { try { out.write(p); } catch (Exception ignored) {} }
    }

    /** An den DNS-Server des eigentlichen Netzes weiterreichen (Mono selbst läuft nicht durchs VPN) */
    byte[] forward(byte[] q) {
        for (InetAddress dns : upstream()) {
            try (DatagramSocket s = new DatagramSocket()) {
                s.setSoTimeout(3000);
                s.send(new DatagramPacket(q, q.length, dns, 53));
                byte[] b = new byte[4096];
                DatagramPacket p = new DatagramPacket(b, b.length);
                s.receive(p);
                byte[] r = new byte[p.getLength()];
                System.arraycopy(b, 0, r, 0, r.length);
                return r;
            } catch (Exception ignored) {}
        }
        return null;
    }

    List<InetAddress> upstream() {
        List<InetAddress> l = new ArrayList<>();
        try {
            ConnectivityManager cm = getSystemService(ConnectivityManager.class);
            Network n = cm.getActiveNetwork();
            LinkProperties lp = n == null ? null : cm.getLinkProperties(n);
            if (lp != null) for (InetAddress a : lp.getDnsServers()) if (!java.util.Arrays.equals(a.getAddress(), DNS_IP)) l.add(a);
        } catch (Exception ignored) {}
        if (l.isEmpty()) try { l.add(InetAddress.getByName("1.1.1.1")); l.add(InetAddress.getByName("8.8.8.8")); } catch (Exception ignored) {}
        return l;
    }

    static boolean blocked(String name) {
        if (name == null) return false;
        for (String d : active) if (name.equals(d) || name.endsWith("." + d)) return true;
        return false;
    }

    static String qname(byte[] q) {
        StringBuilder sb = new StringBuilder();
        int i = 12;
        while (i < q.length) {
            int len = q[i] & 0xff;
            if (len == 0) break;
            if (len > 63 || i + 1 + len > q.length) return null;
            if (sb.length() > 0) sb.append('.');
            sb.append(new String(q, i + 1, len, java.nio.charset.StandardCharsets.US_ASCII));
            i += 1 + len;
        }
        return sb.toString().toLowerCase(Locale.ROOT);
    }

    /** Ende der ersten Frage (Name + Typ + Klasse), -1 wenn kaputt */
    static int questionEnd(byte[] q) {
        if (q.length < 12 || u16(q, 4) < 1) return -1;
        int i = 12;
        while (i < q.length) {
            int len = q[i] & 0xff;
            if (len == 0) { i += 1 + 4; return i <= q.length ? i : -1; }
            if (len > 63) return -1;
            i += 1 + len;
        }
        return -1;
    }

    /** Antwort als IPv4/UDP-Paket vom DNS-Server zurück an die Frage stellende App */
    static byte[] udpPacket(byte[] data, byte[] dst, int dstPort) {
        int len = 28 + data.length;
        byte[] p = new byte[len];
        p[0] = 0x45; p[2] = (byte) (len >> 8); p[3] = (byte) len;
        p[6] = 0x40;   // nicht fragmentieren
        p[8] = 64; p[9] = 17;
        System.arraycopy(DNS_IP, 0, p, 12, 4);
        System.arraycopy(dst, 0, p, 16, 4);
        int sum = 0;
        for (int i = 0; i < 20; i += 2) sum += u16(p, i);
        while ((sum >> 16) != 0) sum = (sum & 0xffff) + (sum >> 16);
        sum = ~sum & 0xffff;
        p[10] = (byte) (sum >> 8); p[11] = (byte) sum;
        p[20] = 0; p[21] = 53;
        p[22] = (byte) (dstPort >> 8); p[23] = (byte) dstPort;
        p[24] = (byte) ((8 + data.length) >> 8); p[25] = (byte) (8 + data.length);
        // UDP-Prüfsumme 0 = keine (bei IPv4 erlaubt)
        System.arraycopy(data, 0, p, 28, data.length);
        return p;
    }

    static int u16(byte[] b, int i) { return ((b[i] & 0xff) << 8) | (b[i + 1] & 0xff); }
}
