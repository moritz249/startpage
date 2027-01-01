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
import mono.routine.RoutineRun
import app.mono.android.ui.STORE_TILES
import app.mono.android.ui.TILES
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
    /** Light or dark for themes without a choice of their own in [looks]. */
    val theme: ThemeChoice = ThemeChoice.SYSTEM,
    /** Theme tile as in the web app (papier, kiosk, taktik, …) or the id of a theme of one's own. */
    val tile: String = "papier",
    /** The style of a theme that has several (Bauhaus: raster, quadrat, stijl). */
    val variants: Map<String, String> = emptyMap(),
    /** Light or dark, wallpaper and font per theme, and the accent colour per concrete theme (light and dark are two). See [Looks]. */
    val looks: Map<String, LookChoice> = emptyMap(),
    val accents: Map<String, String> = emptyMap(),
    /** Themes added from the theme store. The chosen one is always among them, see [withChosen]. */
    val added: Set<String> = emptySet(),
    val sameLook: Boolean = true,
    val wallpaperMoves: Boolean = true,
    /** In percent: how much faster than usual, and how much stronger the pattern is. */
    val wallpaperSpeed: Int = 100,
    val wallpaperStrength: Int = 100,
    val buttonScale: Int = 100,
    val timerScale: Int = 100,
    /** Start aligned to the left instead of centred. */
    val alignLeft: Boolean = false,
    /** Emoji instead of icons; anksbanks shows them unless they are switched off there. */
    val emoji: Boolean = false,
    val emojiAnks: Boolean = true,
    /** ● ▲ ■ on the buttons for Done, New task and Board. */
    val shapes: Boolean = false,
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
    /** Kinds of notifications that were switched off, see [Note]. */
    val notesOff: Set<String> = emptySet(),
    val sound: Boolean = true,
    /** App language: "" follows the phone, otherwise "de" or "en" (state.lang in the web app). */
    val lang: String = "",
    /** Only one list of tasks; no focus, no timer. The simple… settings belong to it. */
    val simple: Boolean = false,
    val simpleLater: Boolean = false,
    val simpleDone: Boolean = true,
    val simpleOnTop: Boolean = false,
    val simpleLarge: Boolean = false,
    /** In the rows of the lists. Without the circle, completing is in the menu ⋯. */
    val rowCircle: Boolean = true,
    val rowNotes: Boolean = true,
    val rowDue: Boolean = true,
    val somedayOn: Boolean = true,
    val somedayOpen: Boolean = true,
    /** The way to the completed tasks at the end of the board. */
    val boardDone: Boolean = true,
    /** Around the large task on Start. */
    val startDone: Boolean = true,
    val startNote: Boolean = true,
    val startDue: Boolean = true,
    val upNext: Boolean = true,
    val noteFolded: Boolean = false,
    /** The Routines tab; off, no routine reminds either. The run… settings are for a running one. */
    val routinesOn: Boolean = true,
    val runTimer: Boolean = true,
    val runNext: Boolean = false,
    val runScale: Int = 100,
    val readSteps: Boolean = false,
    val iconsOff: Boolean = false,
    /** The running timer as a notification that stays, and whether it may name the task on the locked phone. */
    val liveTimer: Boolean = true,
    val taskWhenLocked: Boolean = false,
    /** What was already shown: the welcome, “How focus works” and how much of the tour on Start was confirmed. */
    val welcomed: Boolean = true,
    val focusExplained: Boolean = true,
    val tour: Int = TOUR_OVER,
) {
    val lockMode: LockMode get() = if (lockArm) LockMode.DEVICE else if (siteBlock) LockMode.SITES else LockMode.OFF

    /** A theme from the store that was chosen, here or on another device, stays among one's own. */
    fun withChosen(): Prefs = if (tile in STORE_TILES && tile !in added) copy(added = added + tile) else this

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
        put("variants", texts(variants))
        put("accents", texts(accents))
        put("looks", JsonObject(looks.mapValues { (_, l) -> texts(listOfNotNull(l.mode?.let { "mode" to it.key }, l.wallpaper?.let { "wallpaper" to it }, l.font?.let { "font" to it }).toMap()) }))
        put("added", JsonArray(added.map(::JsonPrimitive)))
        put("wallpaperSpeed", wallpaperSpeed)
        put("wallpaperStrength", wallpaperStrength)
        put("buttonScale", buttonScale)
        put("timerScale", timerScale)
        put("taskScale", taskScale)
        put("timerOn", timerOn)
        put("siteBlock", siteBlock)
        put("lockArm", lockArm)
        put("blockOff", JsonArray(blockOff.map(::JsonPrimitive)))
        put("blockCustom", JsonArray(blockCustom.map(::JsonPrimitive)))
        put("boardTip", boardTip)
        put("awake", awake)
        lastDay?.let { put("lastDay", it) }
        put("notesOff", JsonArray(notesOff.map(::JsonPrimitive)))
        if (lang.isNotEmpty()) put("lang", lang)
        put("runScale", runScale)
        put("tour", tour)
        SWITCHES.forEach { (name, get) -> put(name, get(this@Prefs)) }
    }.toString()

    private fun texts(m: Map<String, String>) = JsonObject(m.mapValues { JsonPrimitive(it.value) })

    companion object {
        /** Task size in percent, as the web app (60–250, steps of 5). */
        const val SCALE_MIN = 60
        const val TOUR_OVER = 3
        const val SCALE_MAX = 250
        /** Buttons and timer. */
        const val OTHER_MAX = 160
        val WALLPAPER_SPEEDS = listOf(100, 200, 350)
        val WALLPAPER_STRENGTHS = listOf(60, 100, 140)

        /** Languages the app has texts for. */
        val LANGS = listOf("de", "en")

        /** How Mono begins for new people: as a simple list; the rest is added in the settings when wanted. */
        val NEW_USER get() = Prefs(looks = Looks.NEW, accents = Looks.NEW_ACCENTS, simple = true, routinesOn = false, upNext = false, timerOn = false, welcomed = false, focusExplained = false, tour = 0)

        /** The plain switches, all kept the same way. */
        private val SWITCHES: List<Pair<String, (Prefs) -> Boolean>> = listOf(
            "sound" to Prefs::sound, "simple" to Prefs::simple, "simpleLater" to Prefs::simpleLater, "simpleDone" to Prefs::simpleDone,
            "simpleOnTop" to Prefs::simpleOnTop, "simpleLarge" to Prefs::simpleLarge, "rowCircle" to Prefs::rowCircle, "rowNotes" to Prefs::rowNotes,
            "rowDue" to Prefs::rowDue, "somedayOn" to Prefs::somedayOn, "somedayOpen" to Prefs::somedayOpen, "boardDone" to Prefs::boardDone,
            "startDone" to Prefs::startDone, "startNote" to Prefs::startNote, "startDue" to Prefs::startDue, "upNext" to Prefs::upNext,
            "noteFolded" to Prefs::noteFolded, "routinesOn" to Prefs::routinesOn, "runTimer" to Prefs::runTimer, "runNext" to Prefs::runNext,
            "readSteps" to Prefs::readSteps, "iconsOff" to Prefs::iconsOff, "sameLook" to Prefs::sameLook, "wallpaperMoves" to Prefs::wallpaperMoves,
            "alignLeft" to Prefs::alignLeft, "emoji" to Prefs::emoji, "emojiAnks" to Prefs::emojiAnks, "shapes" to Prefs::shapes, "liveTimer" to Prefs::liveTimer,
            "taskWhenLocked" to Prefs::taskWhenLocked, "welcomed" to Prefs::welcomed, "focusExplained" to Prefs::focusExplained,
        )

        /** Whoever used the app before a setting existed keeps what they know: a missing value is the default of [Prefs]. */
        fun fromJson(text: String?): Prefs {
            val o = text?.let { runCatching { Json.parseToJsonElement(it) as JsonObject }.getOrNull() } ?: return Prefs()
            fun bool(k: String, d: Boolean) = (o[k] as? JsonPrimitive)?.booleanOrNull ?: d
            val std = Prefs()
            fun flag(k: String) = bool(k, SWITCHES.first { it.first == k }.second(std))
            fun strings(k: String) = (o[k] as? JsonArray).orEmpty().mapNotNull { (it as? JsonPrimitive)?.takeIf { p -> p.isString }?.content }
            fun number(k: String, range: IntRange) = ((o[k] as? JsonPrimitive)?.intOrNull ?: 100).coerceIn(range)
            fun texts(e: Any?) = (e as? JsonObject).orEmpty().mapNotNull { (k, v) -> (v as? JsonPrimitive)?.contentOrNull?.let { k to it } }.toMap()
            val tile = (o["tile"] as? JsonPrimitive)?.contentOrNull ?: "papier"
            val looks = (o["looks"] as? JsonObject).orEmpty().mapValues { (_, v) -> texts(v).let { LookChoice(themeChoice(it["mode"]), it["wallpaper"], it["font"]) } }
            val accents = texts(o["accents"])
            // From before the theme store: whatever was adjusted stays
            fun adjusted() = STORE_TILES.filter { t -> t in looks || TILES[t].orEmpty().values.any { it.first in accents || it.second in accents } }
            return Prefs(
                theme = (o["theme"] as? JsonPrimitive)?.content?.let { n -> ThemeChoice.entries.firstOrNull { it.name == n } } ?: ThemeChoice.SYSTEM,
                tile = tile,
                // Only the one of the chosen theme until Alpha 7
                variants = listOfNotNull((o["style"] as? JsonPrimitive)?.contentOrNull?.let { tile to it }).toMap() + texts(o["variants"]),
                looks = looks,
                accents = accents,
                added = (if ("added" in o) strings("added").filter { it in STORE_TILES } else adjusted()).toSet(),
                wallpaperSpeed = number("wallpaperSpeed", 10..500),
                wallpaperStrength = number("wallpaperStrength", 10..200),
                buttonScale = number("buttonScale", SCALE_MIN..OTHER_MAX),
                timerScale = number("timerScale", SCALE_MIN..OTHER_MAX),
                taskScale = number("taskScale", SCALE_MIN..SCALE_MAX),
                timerOn = bool("timerOn", true),
                siteBlock = bool("siteBlock", false),
                lockArm = bool("lockArm", false),
                blockOff = strings("blockOff").toSet(),
                blockCustom = strings("blockCustom").mapNotNull(::siteHost).distinct().take(SITE_MAX),
                boardTip = bool("boardTip", false),
                awake = bool("awake", true),
                lastDay = (o["lastDay"] as? JsonPrimitive)?.contentOrNull,
                // One switch for the timer's notifications until Alpha 7
                notesOff = strings("notesOff").toSet() + if (bool("notify", true)) emptySet() else setOf(Note.FOCUS, Note.BREAK),
                lang = (o["lang"] as? JsonPrimitive)?.contentOrNull?.takeIf { it in LANGS } ?: "",
                runScale = number("runScale", SCALE_MIN..SCALE_MAX),
                sound = flag("sound"),
                simple = flag("simple"),
                simpleLater = flag("simpleLater"),
                simpleDone = flag("simpleDone"),
                simpleOnTop = flag("simpleOnTop"),
                simpleLarge = flag("simpleLarge"),
                rowCircle = flag("rowCircle"),
                rowNotes = flag("rowNotes"),
                rowDue = flag("rowDue"),
                somedayOn = flag("somedayOn"),
                somedayOpen = flag("somedayOpen"),
                boardDone = flag("boardDone"),
                startDone = flag("startDone"),
                startNote = flag("startNote"),
                startDue = flag("startDue"),
                upNext = flag("upNext"),
                noteFolded = flag("noteFolded"),
                routinesOn = flag("routinesOn"),
                runTimer = flag("runTimer"),
                runNext = flag("runNext"),
                readSteps = flag("readSteps"),
                iconsOff = flag("iconsOff"),
                sameLook = flag("sameLook"),
                wallpaperMoves = flag("wallpaperMoves"),
                alignLeft = flag("alignLeft"),
                emoji = flag("emoji"),
                emojiAnks = flag("emojiAnks"),
                shapes = flag("shapes"),
                liveTimer = flag("liveTimer"),
                taskWhenLocked = flag("taskWhenLocked"),
                welcomed = flag("welcomed"),
                focusExplained = flag("focusExplained"),
                tour = ((o["tour"] as? JsonPrimitive)?.intOrNull ?: TOUR_OVER).coerceIn(0, TOUR_OVER),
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
    private val _prefs = MutableStateFlow(sp.getString(KEY, null)?.let(Prefs::fromJson)?.withChosen() ?: Prefs.NEW_USER)
    val prefs: StateFlow<Prefs> = _prefs.asStateFlow()

    private val _run = MutableStateFlow(sp.getString(RUN, null)?.let(RoutineRun::decode))
    /** The routine running on this phone. It is kept, so that it goes on after Android closed the app. */
    val run: StateFlow<RoutineRun?> = _run.asStateFlow()

    fun setRun(r: RoutineRun?) {
        _run.value = r
        sp.edit().putString(RUN, r?.encode()).apply()
    }

    fun update(f: (Prefs) -> Prefs) {
        _prefs.update { f(it).withChosen() }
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
        update { Prefs.NEW_USER.copy(lastDay = it.lastDay, lang = it.lang, welcomed = true) }
        return before
    }

    companion object {
        const val FILE = "settings"
        const val KEY = "v"
        private const val RUN = "run"
    }
}
