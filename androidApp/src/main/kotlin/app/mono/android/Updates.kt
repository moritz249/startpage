package app.mono.android

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import java.net.HttpURLConnection
import java.net.URL

/**
 * “New version available” for the alpha (the web app's service worker notice): asks GitHub for the newest
 * `android-preview-N` release, at most every [EVERY_MS], and offers its APK when N is above this build's alpha.
 * The same releases the info page and the README link to (tests/release-links.mjs).
 */
object Updates {
    data class Available(val alpha: Int, val apk: String, val page: String)

    private const val API = "https://api.github.com/repos/moritz249/startpage/releases?per_page=20"
    private const val EVERY_MS = 6 * 60 * 60 * 1000L
    private val TAG = Regex("^android-preview-(\\d+)$")

    private val _available = MutableStateFlow<Available?>(null)
    val available: StateFlow<Available?> = _available.asStateFlow()
    private var checkedAt = 0L

    /** This build's alpha number from its version name (“2.0-alpha5”), null for builds that aren't alphas. */
    fun alphaOf(versionName: String?): Int? = versionName?.let { Regex("-alpha(\\d+)").find(it) }?.groupValues?.get(1)?.toIntOrNull()

    fun check(scope: CoroutineScope, versionName: String?, now: Long = System.currentTimeMillis()) {
        val mine = alphaOf(versionName) ?: return
        if (now - checkedAt < EVERY_MS) return
        checkedAt = now
        scope.launch(Dispatchers.IO) {
            val text = runCatching {
                val c = URL(API).openConnection() as HttpURLConnection
                c.connectTimeout = 10_000
                c.readTimeout = 10_000
                c.setRequestProperty("Accept", "application/vnd.github+json")
                try {
                    if (c.responseCode == 200) c.inputStream.bufferedReader().readText() else null
                } finally {
                    c.disconnect()
                }
            }.getOrNull() ?: return@launch
            newest(text)?.takeIf { it.alpha > mine }?.let { _available.value = it }
        }
    }

    /** The newest alpha with an APK in the GitHub API's release list. */
    fun newest(json: String): Available? {
        val list = runCatching { Json.parseToJsonElement(json) as? JsonArray }.getOrNull() ?: return null
        return list.mapNotNull { e ->
            val r = e as? JsonObject ?: return@mapNotNull null
            if ((r["draft"] as? JsonPrimitive)?.booleanOrNull == true) return@mapNotNull null
            val n = TAG.find((r["tag_name"] as? JsonPrimitive)?.contentOrNull ?: "")?.groupValues?.get(1)?.toIntOrNull() ?: return@mapNotNull null
            val assets = (r["assets"] as? JsonArray).orEmpty().mapNotNull { it as? JsonObject }
            fun named(name: String) = assets.firstOrNull { (it["name"] as? JsonPrimitive)?.contentOrNull == name }
            val apk = (named("Mono-Preview-alpha$n.apk") ?: named("Mono-Preview.apk"))
                ?.let { (it["browser_download_url"] as? JsonPrimitive)?.contentOrNull } ?: return@mapNotNull null
            Available(n, apk, (r["html_url"] as? JsonPrimitive)?.contentOrNull ?: apk)
        }.maxByOrNull { it.alpha }
    }
}
