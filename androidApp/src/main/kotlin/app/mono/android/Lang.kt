package app.mono.android

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

/**
 * The language chosen in the settings ([Prefs.lang]), applied by wrapping the base context of the application and the
 * activity. Empty follows the phone. After a change the activity is recreated ([MainActivity.recreate]).
 */
object Lang {
    /** Reads the choice straight from the stored settings, because this runs before the application is ready. */
    fun of(base: Context): String =
        Prefs.fromJson(base.getSharedPreferences(DeviceSettings.FILE, Context.MODE_PRIVATE).getString(DeviceSettings.KEY, null)).lang

    fun wrap(base: Context): Context {
        val lang = of(base)
        if (lang.isEmpty()) return base
        val config = Configuration(base.resources.configuration)
        config.setLocale(Locale.forLanguageTag(lang))
        return base.createConfigurationContext(config)
    }
}
