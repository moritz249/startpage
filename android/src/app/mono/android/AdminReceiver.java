package app.mono.android;

import android.app.admin.DeviceAdminReceiver;

/** Needed so Mono can become device owner (adb shell dpm set-device-owner …). */
public class AdminReceiver extends DeviceAdminReceiver {}
