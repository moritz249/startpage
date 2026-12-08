package app.mono.android;

import android.app.admin.DeviceAdminReceiver;

/** Nötig, damit Mono Geräteinhaber werden kann (adb shell dpm set-device-owner …). */
public class AdminReceiver extends DeviceAdminReceiver {}
