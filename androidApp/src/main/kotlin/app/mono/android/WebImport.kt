package app.mono.android

import android.annotation.SuppressLint
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import android.webkit.WebView
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.longOrNull
import mono.board.Board
import mono.store.Persisted
import mono.sync.PayloadCodec
import mono.sync.SyncCode
import mono.sync.SyncSession

/**
 * One-time takeover of the WebView shell's data when this app is installed over it (same package): tasks, timer and
 * sync pairing from the web app's localStorage (`startpage-v1`, `startpage-sync`), plus its lock settings.
 * The WebView reads localStorage of the web app's origin from a page loaded with that base URL, so no network is needed.
 */
object WebImport {
    const val ORIGIN = "https://moritz249.github.io/startpage/"

    data class Result(val data: Persisted?, val prefs: (Prefs) -> Prefs)

    /** Pure part: the two localStorage values → state, sync session and settings. Unknown or broken input gives nothing. */
    fun parse(stateJson: String?, syncJson: String?): Result {
        val o = stateJson?.let { runCatching { Json.parseToJsonElement(it) as JsonObject }.getOrNull() }
            ?: return Result(null) { it }
        // only the synced fields: the rest (theme, language, …) are device settings of the web app
        val state = Board.tidy(PayloadCodec.fromJson(JsonObject(o.filterKeys { it in PayloadCodec.KNOWN })))
        val sync = syncJson?.let { runCatching { Json.parseToJsonElement(it) as JsonObject }.getOrNull() }?.let { s ->
            val code = (s["code"] as? JsonPrimitive)?.contentOrNull?.let(SyncCode::parse) ?: return@let null
            SyncSession(
                code = code,
                rev = (s["rev"] as? JsonPrimitive)?.intOrNull ?: 0,
                last = (s["last"] as? JsonPrimitive)?.contentOrNull,
                at = (s["at"] as? JsonPrimitive)?.longOrNull ?: 0L,
            )
        }
        fun bool(k: String) = (o[k] as? JsonPrimitive)?.booleanOrNull
        fun strings(k: String) = (o[k] as? JsonArray)?.mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
        val scale = (o["taskScale"] as? JsonPrimitive)?.intOrNull
        val look = look(o)
        return Result(Persisted(state, sync)) { p ->
            p.copy(
                tile = look?.tile ?: p.tile,
                variants = look?.style?.let { p.variants + (look.tile to it) } ?: p.variants,
                looks = look?.let { p.looks + (it.tile to it.choice) } ?: p.looks,
                accents = p.accents + look?.accents.orEmpty(),
                timerOn = bool("timerOn") ?: p.timerOn,
                siteBlock = bool("siteBlock") ?: p.siteBlock,
                lockArm = bool("lockArm") ?: p.lockArm,
                blockOff = strings("blockOff")?.toSet() ?: p.blockOff,
                blockCustom = strings("blockCustom")?.mapNotNull(Prefs::siteHost)?.take(SITE_MAX) ?: p.blockCustom,
                taskScale = scale?.coerceIn(Prefs.SCALE_MIN, Prefs.SCALE_MAX) ?: p.taskScale,
                awake = bool("awake") ?: p.awake,
                lastDay = (o["lastDay"] as? JsonPrimitive)?.contentOrNull ?: p.lastDay,
            )
        }
    }

    data class Look(val tile: String, val style: String?, val choice: LookChoice, val accents: Map<String, String>)

    /**
     * The web app's chosen look: tile (or a custom theme's base), Bauhaus style, light/dark/auto, wallpaper, font and accent colours, as in
     * lookOf()/styleOf() in deploy/index.html. Null for a tile the app doesn't know.
     */
    fun look(o: JsonObject): Look? {
        fun JsonObject.str(k: String) = (this[k] as? JsonPrimitive)?.contentOrNull
        fun obj(e: Any?) = e as? JsonObject
        val chosen = o.str("theme") ?: return null
        val custom = (o["custom"] as? JsonArray)?.mapNotNull(::obj)?.firstOrNull { it.str("id") == chosen }
        val tile = custom?.str("base") ?: chosen
        val styles = app.mono.android.ui.TILES[tile] ?: return null
        val variant = custom?.str("variant") ?: obj(o["variants"])?.str(chosen)
        val own = obj(custom?.get("look")) ?: obj(obj(o["looks"])?.get(chosen))
        val base = obj(o["lookBase"])
        // A key that is there counts, even if it says “none”
        fun choice(k: String) = if (own != null && k in own) own.str(k) else base?.str(k)
        val accents = obj(if (custom != null) custom["accents"] else o["accents"]).orEmpty()
            .mapNotNull { (k, v) -> Hex.of((v as? JsonPrimitive)?.contentOrNull)?.let { k to it.text } }.toMap()
        return Look(tile, variant?.takeIf { it in styles }, LookChoice(themeChoice(choice("mode")), choice("wallpaper"), choice("font")), accents)
    }

    /** Reads the shell's localStorage; calls [done] on the main thread with both values (null if absent), at most once. */
    @SuppressLint("SetJavaScriptEnabled")
    fun read(context: Context, done: (String?, String?) -> Unit) {
        val main = Handler(Looper.getMainLooper())
        var finished = false
        lateinit var web: WebView
        fun finish(a: String?, b: String?) = main.post {
            if (finished) return@post
            finished = true
            FocusLock.quiet { web.destroy() }
            done(a, b)
        }
        web = try {
            WebView(context)
        } catch (_: Throwable) {   // no WebView on this device
            done(null, null)
            return
        }
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.addJavascriptInterface(object {
            @JavascriptInterface
            fun result(state: String?, sync: String?) = finish(state, sync)
        }, "MonoImport")
        val html = "<script>MonoImport.result(localStorage.getItem('startpage-v1'), localStorage.getItem('startpage-sync'))</script>"
        web.loadDataWithBaseURL(ORIGIN, html, "text/html", "utf-8", null)
        main.postDelayed({ finish(null, null) }, 4000)   // never wait longer than this
    }
}
