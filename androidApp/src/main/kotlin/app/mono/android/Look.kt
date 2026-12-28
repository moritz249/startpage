package app.mono.android

import mono.Action
import mono.look.CustomTheme
import mono.look.CustomThemes
import mono.look.IconChoice
import mono.look.SharedLook
import mono.look.SharedLooks
import app.mono.android.ui.DEFAULT_TILE
import app.mono.android.ui.TILES

/** What was chosen for one theme. Null = nothing chosen yet. */
data class LookChoice(val mode: ThemeChoice? = null, val wallpaper: String? = null, val font: String? = null)

/** How light and dark are named in the synced data. */
val ThemeChoice.key: String get() = when (this) { ThemeChoice.SYSTEM -> "auto"; ThemeChoice.LIGHT -> "light"; ThemeChoice.DARK -> "dark" }
fun themeChoice(key: String?): ThemeChoice? = ThemeChoice.entries.firstOrNull { it.key == key }

/** What this phone uses in themes that have no choice of their own. */
fun Prefs.iconChoice(theme: String) = IconChoice(isOff = iconsOff, emoji = if (theme == "anksbanks") emojiAnks else emoji, shapes = shapes)

/** Light and dark id of a theme in the style that was chosen for it. */
fun Prefs.pair(theme: String): Pair<String, String> = TILES.getValue(theme).let { it[variants[theme] ?: ""] ?: it.values.first() }

/**
 * The look as it is on this phone: the chosen theme with its choices, one of Mono's or one of your own. A theme of your own
 * keeps its choices in itself (synced with it), all others in the settings of this phone. As Look.swift in the iPhone app.
 */
class Looks(private val model: MonoModel) {
    private val prefs get() = model.prefs.value
    private val id get() = prefs.tile

    val themes: List<CustomTheme> get() = CustomThemes.list(model.state.value).filter { it.base in TILES }
    fun own(id: String = this.id): CustomTheme? = themes.firstOrNull { it.id == id }

    fun mode(): ThemeChoice = own().let { o -> if (o != null) themeChoice(o.mode) else prefs.looks[id]?.mode } ?: prefs.theme
    fun font(): String = own().let { o -> if (o != null) o.font else prefs.looks[id]?.font } ?: "Theme"
    fun wallpaper(): String? = own().let { o -> if (o != null) o.wallpaper else prefs.looks[id]?.wallpaper }
    /** The colour chosen for the light or dark form [concrete], null = the theme's own. */
    fun accent(concrete: String): Hex? = Hex.of(own().let { o -> if (o != null) o.accents[concrete] else prefs.accents[concrete] })
    fun icons(): IconChoice = own()?.icons ?: prefs.iconChoice(own()?.base ?: id)

    // ---- Changing it ----

    private fun choose(f: (LookChoice) -> LookChoice) = model.settings.update { it.copy(looks = it.looks + (it.tile to f(it.looks[it.tile] ?: LookChoice()))) }

    fun setMode(m: ThemeChoice) { own()?.let { save(it.copy(mode = m.key)) } ?: choose { it.copy(mode = m) } }
    fun setFont(name: String) { own()?.let { save(it.copy(font = name)) } ?: choose { it.copy(font = name) } }
    fun setWallpaper(name: String?) { own()?.let { save(it.copy(wallpaper = name)) } ?: choose { it.copy(wallpaper = name) } }
    fun setAccent(concrete: String, color: Hex?) {
        fun Map<String, String>.with(c: Hex?) = if (c == null) this - concrete else this + (concrete to c.text)
        own()?.let { save(it.copy(accents = it.accents.with(color))) } ?: model.settings.update { it.copy(accents = it.accents.with(color)) }
    }

    fun setIcons(off: Boolean? = null, emoji: Boolean? = null, shapes: Boolean? = null) {
        val own = own()
        if (own != null) {
            val now = icons()
            save(own.copy(icons = IconChoice(off ?: now.isOff, emoji ?: now.emoji, shapes ?: now.shapes)))
        } else model.settings.update { p ->
            val anks = p.tile == "anksbanks"
            p.copy(
                iconsOff = off ?: p.iconsOff, shapes = shapes ?: p.shapes,
                emoji = if (anks) p.emoji else emoji ?: p.emoji, emojiAnks = if (anks) emoji ?: p.emojiAnks else p.emojiAnks,
            )
        }
    }

    // ---- Themes of one's own ----

    fun save(theme: CustomTheme) { model.dispatch(Action.SaveTheme(theme)) }

    /** A new theme that starts as a copy of the current look, and is chosen right away. */
    fun copy(name: String): String {
        val own = own()
        val pair = if (own == null) prefs.pair(id) else null
        val new = CustomTheme(
            id = CustomTheme.newId(model.clock.now()), name = name, base = own?.base ?: id,
            variant = if (own != null) own.variant else TILES.getValue(id).takeIf { it.size > 1 }?.let { s -> prefs.variants[id]?.takeIf { it in s } ?: s.keys.first() },
            mode = mode().key, font = font(), accents = own?.accents ?: prefs.accents.filterKeys { it == pair?.first || it == pair?.second },
            backgrounds = own?.backgrounds.orEmpty(), wallpaper = wallpaper(), icons = icons(),
        )
        save(new)
        model.settings.update { it.copy(tile = new.id) }
        return new.id
    }

    /** Returns what undoes it: the theme comes back under a new id, the old one may already count as deleted on the other devices. */
    fun delete(theme: CustomTheme): () -> Unit {
        val wasChosen = id == theme.id
        if (wasChosen) model.settings.update { it.copy(tile = theme.base) }
        model.dispatch(Action.DeleteTheme(theme.id))
        return {
            val back = theme.copy(id = CustomTheme.newId(model.clock.now()))
            save(back)
            if (wasChosen) model.settings.update { it.copy(tile = back.id) }
        }
    }

    // ---- The same on all devices ----

    /** Sends the look of this phone to the other devices. The core ignores it if nothing changed. */
    fun share() {
        val p = prefs
        if (!p.sameLook) return
        val look = when {
            own() != null -> SharedLook(at = 0, theme = id)
            id !in TILES -> return   // a theme of one's own that is gone or not there yet
            else -> {
                val pair = p.pair(id)
                SharedLook(
                    at = 0, theme = id, variant = TILES.getValue(id).takeIf { it.size > 1 }?.let { s -> p.variants[id]?.takeIf { it in s } ?: s.keys.first() },
                    mode = mode().key, wallpaper = wallpaper(), font = font(), accents = p.accents.filterKeys { it == pair.first || it == pair.second },
                )
            }
        }
        model.dispatch(Action.SetLook(look))
    }

    /** Takes over the look chosen last on any device. A theme this version doesn't know is left alone (and still passed on). */
    fun take() {
        val new = SharedLooks.read(model.state.value) ?: return
        if (!prefs.sameLook) return
        if (own(new.theme) != null) return model.settings.update { it.copy(tile = new.theme) }
        if (new.theme !in TILES) return
        model.settings.update { p ->
            val q = p.copy(tile = new.theme, variants = new.variant?.let { p.variants + (new.theme to it) } ?: p.variants)
            val pair = q.pair(new.theme)
            q.copy(
                looks = q.looks + (new.theme to LookChoice(themeChoice(new.mode), new.wallpaper, new.font)),
                accents = q.accents - pair.first - pair.second + new.accents,
            )
        }
    }

    companion object {
        /** The web app's look for new people: Papier with waves, Space Grotesk and a blue accent. */
        val NEW = mapOf(DEFAULT_TILE to LookChoice(wallpaper = "wellen", font = "Grotesk"))
        val NEW_ACCENTS = mapOf("papier" to "#2f5fd0", "papierDunkel" to "#86a8f0")
    }
}
