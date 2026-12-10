package app.mono.android;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** End of focus: ring, vibrate and lift the lock. */
public class EndReceiver extends BroadcastReceiver {
    static final String BLOCK = "app.mono.android.BLOCK_END";

    @Override public void onReceive(Context c, Intent i) {
        if (BLOCK.equals(i.getAction())) { BlockVpn.refresh(c); return; }   // end of “block sites”: silent, Mono rings itself
        long until = MainActivity.until(c);
        if (until == 0) return;
        if (until > System.currentTimeMillis() + 1500) return;   // stale alarm – the right one is still to come
        MainActivity.signal(c.getApplicationContext());
        MainActivity a = MainActivity.current;
        if (a != null) a.runOnUiThread(a::checkLock);
        else { MainActivity.prefs(c).edit().remove("until").apply(); MainActivity.release(c); }
    }
}
