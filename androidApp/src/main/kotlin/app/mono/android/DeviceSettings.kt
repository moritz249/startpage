package app.mono.android

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.put
import java.net.IDN

enum class ThemeChoice { SYSTEM, LIGHT, DARK }
enum class LockMode { OFF, SITES, DEVICE }

/** The distracting sites, same short codes as the web app (SITES) and BlockVpn (GROUPS). */
val SITES = listOf(
    "yt" to "YouTube", "twitch" to "Twitch", "kick" to "Kick", "netflix" to "Netflix", "prime" to "Prime Video",
    "disney" to "Disney+", "insta" to "Instagram", "fb" to "Facebook", "threads" to "Threads", "tiktok" to "TikTok",
    "x" to "X", "reddit" to "Reddit", "snap" to "Snapchat", "pin" to "Pinterest", "9gag" to "9GAG",
)
const val SITE_MAX = 30

/**
 * Settings of this device only (not synced), with the web app's names: [siteBlock] blocks sites in every focus,
 * [lockArm] locks the whole device for the next focus only (after that, [siteBlock] applies again).
 */
data class Prefs(
    val theme: ThemeChoice = ThemeChoice.SYSTEM,
    /** Theme tile as in the web app (papier, kiosk, taktik, …), [style] only for Bauhaus (raster, quadrat, stijl). */
    val tile: String = "papier",
    val style: String? = null,
    val taskScale: Int = 100,
    val timerOn: Boolean = true,
    val siteBlock: Boolean = false,
    val lockArm: Boolean = false,
    val blockOff: Set<String> = emptySet(),
    val blockCustom: List<String> = emptyList(),
    val boardTip: Boolean = false,
    /** Keep the screen on while the timer runs (state.awake in the web app). */
    val awake: Boolean = true,
    /** Last day the app was opened (yyyy-mm-dd, local); a new one opens the board for tidying up. */
    val lastDay: String? = null,
    /** Notification, sound and vibration at the end of a phase (state.notify in the web app). */
    val notify: Boolean = true,
    /** App language: "" follows the phone, otherwise "de" or "en" (state.lang in the web app). */
    val lang: String = "",
) {
    val lockMode: LockMode get() = if (lockArm) LockMode.DEVICE else if (siteBlock) LockMode.SITES else LockMode.OFF

    fun withLockMode(m: LockMode): Prefs = when (m) {
        LockMode.OFF -> copy(siteBlock = false, lockArm = false)
        LockMode.SITES -> copy(siteBlock = true, lockArm = false)
        LockMode.DEVICE -> copy(lockArm = true)   // "sites" is remembered and applies again after the locked round
    }

    /** Short codes that are on, plus custom domains, as BlockVpn expects them. */
    fun blockList(): String = (SITES.map { it.first }.filter { it !in blockOff } + blockCustom).joinToString(",")

    fun toJson(): String = buildJsonObject {
        put("theme", theme.name)
        put("tile", tile)
        style?.let { put("style", it) }
        put("taskScale", taskScale)
        put("timerOn", timerOn)
        put("siteBlock", siteBlock)
        put("lockArm", lockArm)
        put("blockOff", JsonArray(blockOff.map(::JsonPrimitive)))
        put("blockCustom", JsonArray(blockCustom.map(::JsonPrimitive)))
        put("boardTip", boardTip)
        put("awake", awake)
        lastDay?.let { put("lastDay", it) }
        put("notify", notify)
        if (lang.isNotEmpty()) put("lang", lang)
    }.toString()

    companion object {
        /** Task size in percent, as the web app (60–250, steps of 5). */
        const val SCALE_MIN = 60
        const val SCALE_MAX = 250

        /** Languages the app has texts for. */
        val LANGS = listOf("de", "en")

        fun fromJson(text: String?): Prefs {
            val o = text?.let { runCatching { Json.parseToJsonElement(it) as JsonObject }.getOrNull() } ?: return Prefs()
            fun bool(k: String, d: Boolean) = (o[k] as? JsonPrimitive)?.booleanOrNull ?: d
            fun strings(k: String) = (o[k] as? JsonArray).orEmpty().mapNotNull { (it as? JsonPrimitive)?.takeIf { p -> p.isString }?.content }
            return Prefs(
                theme = (o["theme"] as? JsonPrimitive)?.content?.let { n -> ThemeChoice.entries.firstOrNull { it.name == n } } ?: ThemeChoice.SYSTEM,
                tile = (o["tile"] as? JsonPrimitive)?.contentOrNull ?: "papier",
                style = (o["style"] as? JsonPrimitive)?.contentOrNull,
                taskScale = ((o["taskScale"] as? JsonPrimitive)?.intOrNull ?: 100).coerceIn(SCALE_MIN, SCALE_MAX),
                timerOn = bool("timerOn", true),
                siteBlock = bool("siteBlock", false),
                lockArm = bool("lockArm", false),
                blockOff = strings("blockOff").toSet(),
                blockCustom = strings("blockCustom").mapNotNull(::siteHost).distinct().take(SITE_MAX),
                boardTip = bool("boardTip", false),
                awake = bool("awake", true),
                lastDay = (o["lastDay"] as? JsonPrimitive)?.contentOrNull,
                notify = bool("notify", true),
                lang = (o["lang"] as? JsonPrimitive)?.contentOrNull?.takeIf { it in LANGS } ?: "",
            )
        }

        private val HOST = Regex("^(?=.{4,253}$)([a-z0-9]([a-z0-9-]{0,61}[a-z0-9])?\\.)+[a-z0-9-]{2,63}$")

        /** Input → plain domain (without scheme, www., path and port; umlauts as punycode); null if not a valid address. */
        fun siteHost(input: String): String? {
            var v = input.trim().lowercase()
            if (v.isEmpty()) return null
            v = v.substringAfter("://").substringBefore('/').substringBefore('?').substringBefore('#')
                .substringAfterLast('@').substringBefore(':')
            v = runCatching { IDN.toASCII(v) }.getOrNull()?.lowercase() ?: return null
            v = v.removePrefix("www.").removeSuffix(".")
            return v.takeIf { HOST.matches(it) && !it.all { c -> c.isDigit() || c == '.' } }
        }
    }
}

class DeviceSettings(context: Context) {
    private val sp = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
    private val _prefs = MutableStateFlow(Prefs.fromJson(sp.getString(KEY, null)))
    val prefs: StateFlow<Prefs> = _prefs.asStateFlow()

    fun update(f: (Prefs) -> Prefs) {
        _prefs.update(f)
        sp.edit().putString(KEY, _prefs.value.toJson()).apply()
    }

    var imported: Boolean
        get() = sp.getBoolean("imported", false)
        set(v) = sp.edit().putBoolean("imported", v).apply()

    var notifyAsked: Boolean
        get() = sp.getBoolean("notifyAsked", false)
        set(v) = sp.edit().putBoolean("notifyAsked", v).apply()

    /** Back to the defaults (“Reset everything”); the import from the shell stays done. */
    fun reset(): Prefs {
        val before = _prefs.value
        update { Prefs(lastDay = it.lastDay) }
        return before
    }

    companion object {
        const val FILE = "settings"
        const val KEY = "v"
    }
}
