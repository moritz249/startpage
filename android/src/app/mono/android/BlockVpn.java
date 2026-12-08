package app.mono.android;

import android.content.Intent;
import android.net.VpnService;
import android.os.ParcelFileDescriptor;

/**
 * „Flugmodus“ während des Fokus: ein VPN, das allen Verkehr annimmt und nie weiterleitet.
 * Als festes VPN mit Sperre (Geräteinhaber) kommt kein Paket daran vorbei – weder über WLAN noch mobile Daten.
 */
public class BlockVpn extends VpnService {
    ParcelFileDescriptor tun;

    @Override public int onStartCommand(Intent i, int flags, int id) {
        if (MainActivity.until(this) <= System.currentTimeMillis()) {   // Sperre schon vorbei (z. B. nach Neustart)
            MainActivity.release(this);
            stopSelf();
            return START_NOT_STICKY;
        }
        if (tun == null) try {
            tun = new Builder().setSession("Mono Fokus")
                    .addAddress("10.111.0.1", 32).addAddress("fd00:111::1", 128)
                    .addRoute("0.0.0.0", 0).addRoute("::", 0)
                    .establish();   // wird nie gelesen: alles verschwindet
        } catch (Exception ignored) {}
        return START_STICKY;
    }

    @Override public void onRevoke() { close(); stopSelf(); }
    @Override public void onDestroy() { close(); super.onDestroy(); }
    void close() { try { if (tun != null) tun.close(); } catch (Exception ignored) {} tun = null; }
}
