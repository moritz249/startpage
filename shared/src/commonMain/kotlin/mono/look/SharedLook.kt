package mono.look

import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import mono.fields
import mono.model.MonoState
import mono.number
import mono.text
import mono.with

/**
 * The look all devices share (payload field `look`, docs/sync-format.md): the selected [theme] with its choices. The newest
 * one wins as a whole. For a custom theme only [theme] counts, the rest is in the theme itself. [at] is the time of the
 * choice; 1 = chosen before looks were synced.
 */
data class SharedLook(
    val at: Long,
    val theme: String,
    val variant: String? = null,
    val mode: String = "auto",
    val wallpaper: String? = null,
    val font: String = "Theme",
    val accents: Map<String, String> = emptyMap(),
)

object SharedLooks {
    private const val FIELD = "look"

    fun read(s: MonoState): SharedLook? {
        val o = s.extras[FIELD].fields()
        return SharedLook(
            at = o["at"].number() ?: 0,
            theme = o["theme"].text()?.takeIf { it.isNotEmpty() } ?: return null,
            variant = o["variant"].text(),
            mode = o["mode"].text()?.takeIf { it in CustomThemes.MODES } ?: "auto",
            wallpaper = o["wallpaper"].text(),
            font = o["font"].text() ?: "Theme",
            accents = CustomThemes.colors(o["accents"].fields().mapNotNull { (k, v) -> v.text()?.let { k to it } }.toMap()),
        )
    }

    /** A new choice made on this device. It is always newer than the known one, also if this device's clock is behind. */
    fun choose(s: MonoState, look: SharedLook, now: Long): MonoState {
        val old = read(s)
        return if (old != null && look.copy(at = old.at) == old) s else write(s, look.copy(at = maxOf(now, (old?.at ?: 0) + 1)))
    }

    /** Sync was just turned on: a look that is already on the server wins against the one from here. */
    fun yield(s: MonoState): MonoState = read(s)?.let { write(s, it.copy(at = 1)) } ?: s

    private fun write(s: MonoState, look: SharedLook): MonoState {
        var o = JsonObject(mapOf("at" to JsonPrimitive(look.at), "theme" to JsonPrimitive(look.theme)))
        if (CustomThemes.list(s).none { it.id == look.theme }) {
            o = o.with("variant", look.variant?.let(::JsonPrimitive))
                .with("mode", JsonPrimitive(look.mode))
                .with("wallpaper", look.wallpaper?.let(::JsonPrimitive) ?: JsonNull)
                .with("font", JsonPrimitive(look.font))
                .with("accents", JsonObject(CustomThemes.colors(look.accents).mapValues { JsonPrimitive(it.value) }))
        }
        return s.copy(extras = s.extras.with(FIELD, o))
    }
}
