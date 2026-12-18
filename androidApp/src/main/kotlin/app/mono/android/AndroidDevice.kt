package app.mono.android

import android.content.Context
import android.os.Build
import android.provider.Settings
import mono.ThisDevice
import mono.sync.DeviceSelf

/**
 * This phone in the sync device list: a random id and an optional own name, kept in the preferences file `device`
 * (like `mono-device` in the web app). Without an own name it uses the phone's name from the system settings
 * (“Galaxy S10e”), otherwise the model.
 */
class AndroidDevice(private val context: Context) : ThisDevice {
    private val sp = context.getSharedPreferences("device", Context.MODE_PRIVATE)

    val autoName: String
        get() = runCatching { Settings.Global.getString(context.contentResolver, "device_name") }.getOrNull()
            ?.takeIf { it.isNotBlank() } ?: Build.MODEL.orEmpty().ifBlank { "Android" }

    /** Own name, null = [autoName]. */
    var name: String?
        get() = sp.getString("name", null)
        set(v) = sp.edit().apply { if (v.isNullOrBlank() || v == autoName) remove("name") else putString("name", v.trim().take(40)) }.apply()

    private val id: String
        get() = sp.getString("id", null) ?: DeviceSelf.newId().also { sp.edit().putString("id", it).apply() }

    override val self: DeviceSelf
        get() = DeviceSelf(
            id, name ?: autoName,
            if (context.resources.configuration.smallestScreenWidthDp >= 600) "tablet" else "phone", "android",
        )

    override fun renew() {
        sp.edit().remove("id").apply()
    }
}
