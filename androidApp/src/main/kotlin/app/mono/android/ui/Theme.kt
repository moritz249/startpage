package app.mono.android.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import app.mono.android.R
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.DeviceFontFamilyName
import androidx.core.view.WindowCompat
import app.mono.android.Prefs
import mono.model.TaskColor

/**
 * One concrete theme of the web app (light or dark), generated into [THEMES] from deploy/index.html by
 * tests/design-tokens.mjs. What each value is for: docs/design-tokens.md.
 */
@Immutable
data class MonoTokens(
    val id: String, val tile: String, val variant: String?, val dark: Boolean, val style: String,
    val display: String?, val label: String?, val timerMono: Boolean,
    val taskWeight: Int, val taskSpacing: Float, val taskUpper: Boolean,
    val bg: Color, val fg: Color, val muted: Color, val line: Color, val panel: Color, val tint: Color, val tint2: Color,
    val accent: Color, val accentFg: Color, val accent2: Color, val accent2Fg: Color, val danger: Color,
    val step: Color, val stepFg: Color, val button: Color, val buttonBorder: Color?,
    val timer: Color, val timerBorder: Color?, val tag: Color, val tagFg: Color,
    val outline: Color?, val hard: Color?, val keyShadow: Color?,
    val rButton: Int, val rSmall: Int, val rTimer: Int, val rCard: Int,
    val cardBorder: Boolean, val panelBorder: Float, val panelShadow: Int,
    /** From here on not generated, but what was chosen for the theme (see Looks.kt). */
    val easyFont: Boolean = false, val wallpaper: Wallpaper? = null, val icons: IconMode = IconMode.LINE, val shapes: Boolean = false,
) {
    // ---- Rules of the web app's CSS, as formulas over the colours above ----
    /** Done, Clear and the Done list when they are not the next step: a light tint of the step colour. */
    val stepSoft: Color get() = step.copy(alpha = .18f)
    val stepSoftFg: Color get() = if (style == "anks" || id == "latte") fg else lerp(fg, step, .35f)
    /** The “Now” section of the board. */
    val nowGroup: Color get() = step.copy(alpha = .13f)
    val nowBorder: Color get() = step.copy(alpha = .5f)
    /** Next and Someday. */
    val group: Color get() = fg.copy(alpha = .06f)
    val groupBorder: BorderStroke? get() = if (cardBorder) BorderStroke(1.dp, line) else null
    /** Selected tab, segmented buttons. */
    val selected: Color get() = fg.copy(alpha = .09f)
    val faint: Color get() = fg.copy(alpha = .05f)

    val buttonShape get() = RoundedCornerShape(rButton.dp)
    val smallShape get() = RoundedCornerShape(rSmall.dp)
    val timerShape get() = RoundedCornerShape(rTimer.dp)
    val cardShape get() = RoundedCornerShape(rCard.dp)
    val buttonStroke: BorderStroke? get() = buttonBorder?.let { BorderStroke(1.dp, it) }

    /** Font for the task and titles; label font for small capitals, buttons and the timer mode (Taktik). */
    val displayFont: FontFamily get() = fontFamily(display) ?: FontFamily.Default
    val labelFont: FontFamily get() = fontFamily(label) ?: textFont
    val timeFont: FontFamily get() = if (timerMono) FontFamily.Monospace else labelFont
    /** All other text: the easy-to-read fonts are used there, too. */
    val textFont: FontFamily get() = if (easyFont) displayFont else FontFamily.Default
    val displayWeight: FontWeight get() = FontWeight(taskWeight)
}

private fun variable(res: Int, w: Int) = Font(res, FontWeight(w), variationSettings = FontVariation.Settings(FontVariation.weight(w)))

/** The web app's theme fonts (deploy/fonts, OFL), as TTF in res/font. */
object MonoFonts {
    val SpaceGrotesk = FontFamily((4..7).map { variable(R.font.space_grotesk, it * 100) })
    val Syne = FontFamily((4..8).map { variable(R.font.syne, it * 100) })
    val Fraunces = FontFamily((4..7).map { variable(R.font.fraunces, it * 100) })
    val InstrumentSerif = FontFamily(Font(R.font.instrument_serif, FontWeight.Normal))
    val SpaceMono = FontFamily(Font(R.font.space_mono, FontWeight.Normal))
    val InterTight = FontFamily((4..7).map { variable(R.font.inter_tight, it * 100) })
    val Nunito = FontFamily((4..8).map { variable(R.font.nunito, it * 100) })
    val Oswald = FontFamily((4..7).map { variable(R.font.oswald, it * 100) })
    val Bitter = FontFamily((4..7).map { variable(R.font.bitter, it * 100) })
    val Caveat = FontFamily((4..7).map { variable(R.font.caveat, it * 100) })
    val Atkinson = FontFamily((4..7).map { variable(R.font.atkinson_next, it * 100) })
    val Lexend = FontFamily((4..7).map { variable(R.font.lexend, it * 100) })
    /** The files as their makers publish them (see deploy/fonts/LICENSE.md). */
    val Basteleur = FontFamily(Font(R.font.basteleur_bold, FontWeight.Bold))
    val OpenDyslexic = FontFamily(Font(R.font.opendyslexic, FontWeight.Normal), Font(R.font.opendyslexic_bold, FontWeight.Bold))
    val Narrow = FontFamily((4..7).map { Font(DeviceFontFamilyName("sans-serif-condensed"), FontWeight(it * 100)) })
}

private fun fontFamily(name: String?): FontFamily? = when (name) {
    "SpaceGrotesk" -> MonoFonts.SpaceGrotesk
    "Syne" -> MonoFonts.Syne
    "Fraunces" -> MonoFonts.Fraunces
    "InstrumentSerif" -> MonoFonts.InstrumentSerif
    "SpaceMono" -> MonoFonts.SpaceMono
    "InterTight" -> MonoFonts.InterTight
    "Nunito" -> MonoFonts.Nunito
    "Oswald" -> MonoFonts.Oswald
    "Bitter" -> MonoFonts.Bitter
    "Caveat" -> MonoFonts.Caveat
    "Atkinson" -> MonoFonts.Atkinson
    "Lexend" -> MonoFonts.Lexend
    "Basteleur" -> MonoFonts.Basteleur
    "OpenDyslexic" -> MonoFonts.OpenDyslexic
    "Narrow" -> MonoFonts.Narrow
    "Serif", "Elegant" -> FontFamily.Serif
    "Mono" -> FontFamily.Monospace
    else -> null
}

const val DEFAULT_TILE = "papier"

/** Tile (+ Bauhaus style) and light/dark → concrete theme, like themeId() in the web app. */
fun resolveTheme(tile: String, variant: String?, dark: Boolean): MonoTokens {
    val styles = TILES[tile] ?: TILES.getValue(DEFAULT_TILE)
    val pair = styles[variant ?: ""] ?: styles.values.first()
    return THEMES.getValue(if (dark) pair.second else pair.first)
}

val PapierLight: MonoTokens get() = THEMES.getValue("papier")

val LocalMono = staticCompositionLocalOf { PapierLight }

/** Task colours as in the web app (TASK_COLORS). */
fun TaskColor.color(): Color = when (this) {
    TaskColor.RED -> Color(0xFFE5484D)
    TaskColor.ORANGE -> Color(0xFFF76B15)
    TaskColor.YELLOW -> Color(0xFFE8B800)
    TaskColor.GREEN -> Color(0xFF30A46C)
    TaskColor.BLUE -> Color(0xFF3E8ED0)
    TaskColor.PURPLE -> Color(0xFF8E4EC6)
}

/** The settings of this phone, for sizes that many parts need. */
val LocalPrefs = compositionLocalOf { Prefs() }

@Composable
fun MonoTheme(look: Look, prefs: Prefs, forceDark: Boolean = false, content: @Composable () -> Unit) {
    val c = look.tokens(forceDark || look.isDark())
    val view = LocalView.current
    val window = LocalActivity.current?.window
    // The clock and the symbols of Android's bars follow the theme, not the phone
    if (window != null) LaunchedEffect(window, c.dark) {
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !c.dark
            isAppearanceLightNavigationBars = !c.dark
        }
    }
    val surface = c.panel
    val scheme = (if (c.dark) darkColorScheme() else lightColorScheme()).copy(
        primary = c.step, onPrimary = c.stepFg, secondary = c.fg, onSecondary = c.bg,
        primaryContainer = c.tint2, onPrimaryContainer = c.fg, secondaryContainer = c.selected, onSecondaryContainer = c.fg,
        tertiary = c.fg, onTertiary = c.bg, tertiaryContainer = c.tint2, onTertiaryContainer = c.fg,
        background = c.bg, onBackground = c.fg, surface = c.bg, onSurface = c.fg,
        surfaceVariant = c.tint2, onSurfaceVariant = c.muted, surfaceContainer = surface,
        surfaceContainerLow = surface, surfaceContainerHigh = surface, surfaceContainerHighest = c.tint2,
        surfaceContainerLowest = surface, outline = c.line, outlineVariant = c.line, error = c.danger,
        inverseSurface = c.fg, inverseOnSurface = c.bg, inversePrimary = c.bg,
    )
    val shapes = Shapes(
        extraSmall = RoundedCornerShape(minOf(4, c.rSmall).dp), small = c.smallShape, medium = c.buttonShape,
        large = c.cardShape, extraLarge = RoundedCornerShape(if (c.panelBorder > 0) 4.dp else maxOf(c.rCard, 16).dp),
    )
    CompositionLocalProvider(LocalMono provides c, LocalPrefs provides prefs) {
        MaterialTheme(colorScheme = scheme, shapes = shapes, typography = typography(c), content = content)
    }
}

/** Material's own sizes; with an easy-to-read font in that one. */
private fun typography(c: MonoTokens): Typography {
    val t = Typography()
    if (!c.easyFont) return t
    fun TextStyle.own() = copy(fontFamily = c.textFont)
    return t.copy(
        displayLarge = t.displayLarge.own(), displayMedium = t.displayMedium.own(), displaySmall = t.displaySmall.own(),
        headlineLarge = t.headlineLarge.own(), headlineMedium = t.headlineMedium.own(), headlineSmall = t.headlineSmall.own(),
        titleLarge = t.titleLarge.own(), titleMedium = t.titleMedium.own(), titleSmall = t.titleSmall.own(),
        bodyLarge = t.bodyLarge.own(), bodyMedium = t.bodyMedium.own(), bodySmall = t.bodySmall.own(),
        labelLarge = t.labelLarge.own(), labelMedium = t.labelMedium.own(), labelSmall = t.labelSmall.own(),
    )
}
