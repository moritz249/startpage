package mono.look

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import mono.fields
import mono.items
import mono.model.MonoState
import mono.number
import mono.text
import mono.with
import mono.routine.Routine

/**
 * A theme of one's own: a [base] theme with changes. [accents] and [backgrounds] belong to a concrete theme (light and dark
 * have their own id, e.g. `papier` and `papierDunkel`) and are colours like `#rrggbb`. [variant] only for themes with
 * several styles (Bauhaus). [mode] is `auto`, `light` or `dark`, [font] a name of the web app's list, `Theme` = the theme's own.
 * [wallpaper] null: none. [icons] null: as chosen for the device.
 */
data class CustomTheme(
    val id: String,
    val name: String,
    val base: String,
    val variant: String? = null,
    val mode: String = "auto",
    val font: String = "Theme",
    val accents: Map<String, String> = emptyMap(),
    val backgrounds: Map<String, String> = emptyMap(),
    val wallpaper: String? = null,
    val icons: IconChoice? = null,
) {
    companion object {
        fun newId(now: Long): String = "c" + Routine.newId(now)
    }
}

/** How icons are shown: not at all, as emoji, and whether the buttons on Start are shapes (● ▲ ■). */
data class IconChoice(val isOff: Boolean, val emoji: Boolean, val shapes: Boolean)

/** Custom themes in the synced state (payload fields `themes` and `themesDel`). What this client doesn't know stays. */
object CustomThemes {
    private const val LIST = "themes"
    private const val DELETED = "themesDel"
    private const val NAME_MAX = 40
    private val HEX = Regex("#[0-9a-fA-F]{6}")
    internal val MODES = setOf("auto", "light", "dark")

    fun list(s: MonoState): List<CustomTheme> = raw(s).mapNotNull(::read)

    fun save(s: MonoState, t: CustomTheme, now: Long): MonoState {
        val old = raw(s).firstOrNull { it["id"].text() == t.id }
        val clean = t.copy(name = t.name.trim().take(NAME_MAX), accents = colors(t.accents), backgrounds = colors(t.backgrounds))
        if (clean.name.isEmpty() || old != null && read(old) == clean) return s
        val look = JsonObject(old?.get("look").fields())
            .with("mode", JsonPrimitive(clean.mode))
            .with("wallpaper", JsonPrimitive(clean.wallpaper))
            .with("font", JsonPrimitive(clean.font))
            .with("icons", clean.icons?.let {
                JsonObject(old?.get("look").fields()["icons"].fields())
                    .with("off", JsonPrimitive(it.isOff)).with("emoji", JsonPrimitive(it.emoji)).with("shapes", JsonPrimitive(it.shapes))
            })
        val new = JsonObject(old.orEmpty())
            .with("id", JsonPrimitive(clean.id))
            .with("name", JsonPrimitive(clean.name))
            .with("base", JsonPrimitive(clean.base))
            .with("variant", JsonPrimitive(clean.variant))
            .with("look", look)
            .with("accents", hexes(clean.accents))
            .with("bgs", clean.backgrounds.takeIf { it.isNotEmpty() }?.let(::hexes))
            .with("at", JsonPrimitive(maxOf(now, (old?.get("at").number() ?: 0) + 1)))
        return write(s, (raw(s).filter { it !== old } + new).sortedBy { it["id"].text().orEmpty() }, s.extras[DELETED].items().mapNotNull { it.text() })
    }

    fun delete(s: MonoState, id: String): MonoState {
        if (raw(s).none { it["id"].text() == id }) return s
        return write(s, raw(s).filter { it["id"].text() != id }, s.extras[DELETED].items().mapNotNull { it.text() } - id + id)
    }

    private fun raw(s: MonoState): List<JsonObject> = s.extras[LIST].items().filterIsInstance<JsonObject>()

    private fun write(s: MonoState, list: List<JsonObject>, deleted: List<String>): MonoState =
        s.copy(extras = JsonObject(s.extras + (LIST to JsonArray(list)) + (DELETED to JsonArray(deleted.map(::JsonPrimitive)))))

    internal fun colors(m: Map<String, String>): Map<String, String> = m.filterValues { HEX.matches(it) }.mapValues { it.value.lowercase() }

    private fun hexes(m: Map<String, String>) = JsonObject(m.mapValues { JsonPrimitive(it.value) })

    private fun read(o: JsonObject): CustomTheme? {
        val look = o["look"].fields()
        fun map(key: String) = colors(o[key].fields().mapNotNull { (k, v) -> v.text()?.let { k to it } }.toMap())
        return CustomTheme(
            id = o["id"].text()?.takeIf { it.isNotEmpty() } ?: return null,
            name = o["name"].text()?.trim()?.takeIf { it.isNotEmpty() } ?: return null,
            base = o["base"].text() ?: return null,
            variant = o["variant"].text(),
            mode = look["mode"].text()?.takeIf { it in MODES } ?: "auto",
            font = look["font"].text() ?: "Theme",
            accents = map("accents"),
            backgrounds = map("bgs"),
            wallpaper = look["wallpaper"].text(),
            icons = (look["icons"] as? JsonObject)?.let { i ->
                fun on(key: String) = (i[key] as? JsonPrimitive)?.booleanOrNull == true
                IconChoice(on("off"), on("emoji"), on("shapes"))
            },
        )
    }
}
