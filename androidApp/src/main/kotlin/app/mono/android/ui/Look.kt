package app.mono.android.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import app.mono.android.Hex
import app.mono.android.Prefs
import app.mono.android.ThemeChoice
import app.mono.android.iconChoice
import app.mono.android.pair
import app.mono.android.themeChoice
import mono.look.CustomTheme
import mono.look.IconChoice

/** Always there, in this order, as in the web app; all others wait in the theme store until they are added ([Prefs.added]). */
val BASE_TILES = listOf("papier", "kiosk", "bauhaus", "ultra", "anksbanks", "tokyonight", "desert")
val STORE_TILES = listOf("flieder", "signal", "revue", "taktik", "catppuccin", "dracula", "nord", "coolnight", "duckbones", "standard")

/** How icons appear in a theme. */
enum class IconMode { OFF, LINE, EMOJI }

/** A theme with everything that was chosen for it, in light and dark. [name] only for a theme of one's own. */
@Immutable
class Look(val id: String, val name: String?, val light: MonoTokens, val dark: MonoTokens, val mode: ThemeChoice) {
    fun tokens(isDark: Boolean) = if (isDark) dark else light

    @Composable
    fun isDark(): Boolean = when (mode) {
        ThemeChoice.SYSTEM -> isSystemInDarkTheme()
        ThemeChoice.LIGHT -> false
        ThemeChoice.DARK -> true
    }

    companion object {
        /** The theme with this id: one of Mono's or one of [own]. Papier if it is gone. */
        fun of(prefs: Prefs, own: List<CustomTheme>, id: String = prefs.tile): Look {
            own.firstOrNull { it.id == id && it.base in TILES }?.let { t ->
                val pair = base(t)
                val icons = t.icons ?: prefs.iconChoice(t.base)
                fun tokens(concrete: String) = THEMES.getValue(concrete).lettered(t.font).changed(Hex.of(t.accents[concrete]), Hex.of(t.backgrounds[concrete]))
                    .showing(t.wallpaper, icons, prefs.wallpaperStrength)
                return Look(t.id, t.name, tokens(pair.first), tokens(pair.second), themeChoice(t.mode) ?: prefs.theme)
            }
            val tile = if (id in TILES) id else DEFAULT_TILE
            val pair = prefs.pair(tile)
            val choice = prefs.looks[tile]
            fun tokens(concrete: String) = THEMES.getValue(concrete).lettered(choice?.font ?: "Theme").changed(Hex.of(prefs.accents[concrete]), null)
                .showing(choice?.wallpaper, prefs.iconChoice(tile), prefs.wallpaperStrength)
            return Look(tile, null, tokens(pair.first), tokens(pair.second), choice?.mode ?: prefs.theme)
        }

        /** Light and dark id of the theme this one was made from. */
        fun base(t: CustomTheme): Pair<String, String> = TILES.getValue(t.base).let { it[t.variant ?: ""] ?: it.values.first() }
    }
}

fun Color.hex(): Hex = Hex.of(toArgb())
fun Hex.color(): Color = Color(argb)

/**
 * With an own colour for the next step and an own background. Text, lines and surfaces are mixed from the background, so
 * everything stays readable (`themeVars` in the web app).
 */
fun MonoTokens.changed(accent: Hex?, background: Hex?): MonoTokens {
    var t = this
    val onePattern = step == accent2
    if (background != null) {
        val text = background.readable
        val fg = text.color()
        val bg = background.color()
        fun mix(part: Double) = background.mixed(text, part).color()
        // Themes without a colour of their own: the next step is as dark as the text
        fun own(c: Color) = if (c == this.fg) fg else c
        fun on(c: Color, ground: Color) = if (ground == this.fg) bg else c
        t = t.copy(
            dark = text == Hex.WHITE, bg = bg, fg = fg, muted = background.muted.color(), line = mix(.14),
            panel = background.mixed(Hex(255, 255, 255), if (text == Hex.BLACK) .5 else .06).color(), tint = mix(.04), tint2 = mix(.09),
            accent = own(this.accent), accentFg = on(accentFg, this.accent), accent2 = own(accent2), accent2Fg = on(accent2Fg, accent2),
            step = own(step), stepFg = on(stepFg, step), tag = own(tag), tagFg = on(tagFg, tag),
            button = mix(.09), buttonBorder = buttonBorder?.let { fg.copy(alpha = it.alpha) },
            timer = if (timer.alpha == 0f) timer else mix(.04), timerBorder = timerBorder?.let { mix(.14) }, outline = outline?.let { if (it == this.fg) fg else mix(.3) },
        )
    }
    if (accent != null) {
        val step = accent.color()
        val on = accent.readable.color()
        t = t.copy(
            step = step, stepFg = on, tag = if (t.tag == t.step) step else t.tag, tagFg = if (t.tag == t.step) on else t.tagFg,
            accent2 = if (onePattern) step else t.accent2, accent2Fg = if (onePattern) on else t.accent2Fg,
        )
    }
    return t
}

/** The colour of wallpapers. */
val MonoTokens.pattern: Color get() = accent2

/** The fonts to choose from: the web app's name → font of the app and weight. */
private val FONTS: Map<String, Pair<String?, Int>> = mapOf(
    "Standard" to (null to 600), "Schmal" to ("Narrow" to 600), "Serif" to ("Serif" to 700), "Elegant" to ("Elegant" to 400), "Mono" to ("Mono" to 600),
    "Grotesk" to ("SpaceGrotesk" to 600), "Fraunces" to ("Fraunces" to 600), "Instrument" to ("InstrumentSerif" to 400), "Syne" to ("Syne" to 700),
    "Inter" to ("InterTight" to 600), "Nunito" to ("Nunito" to 800), "Oswald" to ("Oswald" to 600), "Bitter" to ("Bitter" to 700), "Caveat" to ("Caveat" to 700),
    "Basteleur" to ("Basteleur" to 700), "Atkinson" to ("Atkinson" to 600), "Lexend" to ("Lexend" to 600), "OpenDyslexic" to ("OpenDyslexic" to 700),
)

/** In the web app's order; the easy-to-read ones separately. */
val FONT_CHOICES = listOf("Theme", "Standard", "Schmal", "Serif", "Elegant", "Mono", "Grotesk", "Fraunces", "Instrument", "Syne", "Basteleur", "Inter", "Nunito", "Oswald", "Bitter", "Caveat")
val EASY_FONTS = listOf("Atkinson", "Lexend", "OpenDyslexic")

/** With another lettering. A name this app doesn't know leaves the theme's own. */
fun MonoTokens.lettered(name: String): MonoTokens {
    val (font, weight) = FONTS[name] ?: return this
    return copy(display = font, taskWeight = weight, easyFont = name in EASY_FONTS)
}

private fun MonoTokens.showing(wallpaper: String?, icons: IconChoice, strength: Int): MonoTokens {
    val w = Wallpaper.of(wallpaper)
    return copy(
        wallpaper = w, shapes = icons.shapes,
        icons = if (icons.isOff) IconMode.OFF else if (icons.emoji || tile == "kiosk") IconMode.EMOJI else IconMode.LINE,
        // Quiet text stays readable on a strong pattern
        muted = if (strength > 100 && w != null) bg.hex().mixed(fg.hex(), .85).color() else muted,
    )
}

/** Suggested accent colours, the same as in the web app. */
val MonoTokens.accentChoices: List<Hex> get() = when {
    tile == "papier" -> if (dark) listOf("#c4b0f0", "#e0707f", "#f5e36b", "#9cc49a", "#86a8f0") else listOf("#9b7fd4", "#8f1d2c", "#e6c229", "#4f7a52", "#2f5fd0")
    tile == "kiosk" -> listOf("#f05a28", "#8b5cf6", "#ff4fa3", "#2a63f2")
    dark -> listOf("#ff6b57", "#ffa04d", "#f5d547", "#5fd37a", "#6d93ff", "#b392ff", "#ff7ab8")
    else -> listOf("#c93a26", "#ea7a1a", "#d9a400", "#2f8f46", "#2457e6", "#7c4ddb", "#d63a83")
}.mapNotNull(Hex::of)
