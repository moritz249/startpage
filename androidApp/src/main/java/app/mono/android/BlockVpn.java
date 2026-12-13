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
 * Taken over from the WebView shell (android/) with only the references to FocusLock changed.
 * A VPN with two modes:
 * - Lock (“airplane mode”): accepts all traffic and never forwards it. As an always-on VPN with lockdown (device owner),
 *   no packet gets past it – neither over Wi-Fi nor mobile data.
 * - Block sites: only name resolution (DNS) goes through here. Distracting sites get “does not exist”,
 *   everything else is passed on to the network's DNS server. All other traffic bypasses the VPN.
 */
public class BlockVpn extends VpnService implements Runnable {
    static final int NONE = 0, ALL = 1, SITES = 2;
    static final byte[] DNS_IP = {10, 111, 0, 2};
    /** Per site: short code (as in Mono, SITES) and the domains that are blocked including all subdomains. Same list as in windows/MonoLock.cs (Groups) */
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
    /** Currently blocked domains (from prefs “blockSites”, see domains) */
    static volatile String[] active = domains("");

    static volatile BlockVpn running;
    ParcelFileDescriptor tun;
    int mode = NONE;

    /** End of “block sites” in ms (Unix time), 0 = off */
    static long blockUntil(Context c) { return FocusLock.prefs(c).getLong("block", 0); }
    /** Custom sites: plain domains only, like spiegel.de (same rule as siteHost in Mono and Helper.Valid on Windows) */
    static final java.util.regex.Pattern NAME = java.util.regex.Pattern.compile("^(?=.{4,253}$)([a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?\\.)+[a-z0-9-]{2,63}$");
    static boolean valid(String d) { return NAME.matcher(d).matches() && !d.matches("^[0-9.]+$"); }
    /** Comma-separated short codes and custom domains → domains. Empty = all sites (that is how older Mono versions block) */
    static String[] domains(String ids) {
        List<String> l = new ArrayList<>();
        java.util.Set<String> want = new java.util.HashSet<>(java.util.Arrays.asList(ids.split(",")));
        for (String[] g : GROUPS) if (ids.isEmpty() || want.contains(g[0])) for (int i = 1; i < g.length; i++) l.add(g[i]);
        for (String d : want) if (d.contains(".") && valid(d)) l.add(d);
        return l.toArray(new String[0]);
    }
    static String allIds() { List<String> l = new ArrayList<>(); for (String[] g : GROUPS) l.add(g[0]); return String.join(",", l); }
    /** Extend the selection of a running block, never shrink it (like the end time). old null = nothing running; "" = all short codes */
    static String merge(String old, String add) {
        if (add == null || add.isEmpty()) add = allIds();
        if ("".equals(old)) old = allIds();
        java.util.TreeSet<String> s = new java.util.TreeSet<>();
        for (String id : add.split(",")) if (!id.trim().isEmpty()) s.add(id.trim());
        if (old != null) for (String id : old.split(",")) if (!id.isEmpty()) s.add(id);
        return String.join(",", s);
    }
    /** Re-check the state (end of the block, alarm, new focus time) – only if the VPN is currently running */
    static void refresh(Context c) { BlockVpn v = running; if (v != null) v.apply(); }

    @Override public int onStartCommand(Intent i, int flags, int id) {
        running = this;
        apply();
        return mode == NONE ? START_NOT_STICKY : START_STICKY;
    }

    synchronized void apply() {
        long now = System.currentTimeMillis();
        int want = FocusLock.until(this) > now ? ALL : blockUntil(this) > now ? SITES : NONE;
        active = domains(FocusLock.prefs(this).getString("blockSites", ""));   // a new selection applies immediately, even with the VPN running
        if (want != ALL) FocusLock.unlockPolicies(this);   // lock is over (e.g. after a restart): remove the always-on VPN
        if (want == mode && tun != null) return;
        close();
        mode = want;
        if (want == NONE) { stopSelf(); return; }
        try {
            Builder b = new Builder().setSession("Mono Fokus").addAddress("10.111.0.1", 32);
            if (want == ALL) {
                tun = b.addAddress("fd00:111::1", 128).addRoute("0.0.0.0", 0).addRoute("::", 0)
                        .establish();   // never read: everything disappears
            } else {
                tun = b.addDnsServer(InetAddress.getByAddress(DNS_IP)).addRoute(InetAddress.getByAddress(DNS_IP), 32)
                        .addDisallowedApplication(getPackageName())   // Mono itself goes straight to the network
                        .establish();
                if (tun != null) new Thread(this, "mono-dns").start();
            }
        } catch (Exception ignored) {}
        if (tun == null) { mode = NONE; stopSelf(); }
    }

    @Override public void onRevoke() { close(); mode = NONE; stopSelf(); }
    @Override public void onDestroy() { close(); if (running == this) running = null; super.onDestroy(); }
    void close() { try { if (tun != null) tun.close(); } catch (Exception ignored) {} tun = null; }

    /* ---------- Block sites: read DNS packets from the VPN, answer them or pass them on ---------- */

    @Override public void run() {
        ParcelFileDescriptor t = tun;
        if (t == null) return;
        FileInputStream in = new FileInputStream(t.getFileDescriptor());
        FileOutputStream out = new FileOutputStream(t.getFileDescriptor());
        byte[] buf = new byte[32767];
        while (true) {
            int n;
            try { n = in.read(buf); } catch (Exception e) { return; }   // VPN closed
            if (n < 0) return;
            if (blockUntil(this) <= System.currentTimeMillis()) { new Thread(this::apply).start(); return; }
            // only IPv4 + UDP to our DNS server, port 53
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
            // “does not exist” (NXDOMAIN): return header and question, no answers
            r = new byte[end];
            System.arraycopy(q, 0, r, 0, end);
            r[2] = (byte) (0x80 | (q[2] & 0x01));   // response, RD as in the question
            r[3] = (byte) 0x83;                      // RA, NXDOMAIN
            r[6] = r[7] = r[8] = r[9] = r[10] = r[11] = 0;
        } else {
            r = forward(q);
            if (r == null) return;
        }
        byte[] p = udpPacket(r, src, srcPort);
        synchronized (out) { try { out.write(p); } catch (Exception ignored) {} }
    }

    /** Pass on to the DNS server of the actual network (Mono itself doesn't go through the VPN) */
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

    /** End of the first question (name + type + class), -1 if malformed */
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

    /** Response as an IPv4/UDP packet from the DNS server back to the app that asked */
    static byte[] udpPacket(byte[] data, byte[] dst, int dstPort) {
        int len = 28 + data.length;
        byte[] p = new byte[len];
        p[0] = 0x45; p[2] = (byte) (len >> 8); p[3] = (byte) len;
        p[6] = 0x40;   // don't fragment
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
        // UDP checksum 0 = none (allowed for IPv4)
        System.arraycopy(data, 0, p, 28, data.length);
        return p;
    }

    static int u16(byte[] b, int i) { return ((b[i] & 0xff) << 8) | (b[i + 1] & 0xff); }
}
