package app.mono.android;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Ende des Fokus: klingeln, vibrieren und die Sperre aufheben. */
public class EndReceiver extends BroadcastReceiver {
    static final String BLOCK = "app.mono.android.BLOCK_END";

    @Override public void onReceive(Context c, Intent i) {
        if (BLOCK.equals(i.getAction())) { BlockVpn.refresh(c); return; }   // Ende von „Seiten sperren“: still, Mono klingelt selbst
        long until = MainActivity.until(c);
        if (until == 0) return;
        if (until > System.currentTimeMillis() + 1500) return;   // veralteter Wecker – der richtige kommt noch
        MainActivity.signal(c.getApplicationContext());
        MainActivity a = MainActivity.current;
        if (a != null) a.runOnUiThread(a::checkLock);
        else { MainActivity.prefs(c).edit().remove("until").apply(); MainActivity.release(c); }
    }
}
