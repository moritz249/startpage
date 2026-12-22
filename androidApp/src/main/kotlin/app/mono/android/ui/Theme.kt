package app.mono.android.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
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
import app.mono.android.ThemeChoice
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
    val labelFont: FontFamily get() = fontFamily(label) ?: FontFamily.Default
    val timeFont: FontFamily get() = if (timerMono) FontFamily.Monospace else fontFamily(label) ?: FontFamily.Default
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
}

private fun fontFamily(name: String?): FontFamily? = when (name) {
    "SpaceGrotesk" -> MonoFonts.SpaceGrotesk
    "Syne" -> MonoFonts.Syne
    "Fraunces" -> MonoFonts.Fraunces
    "InstrumentSerif" -> MonoFonts.InstrumentSerif
    "SpaceMono" -> MonoFonts.SpaceMono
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

@Composable
fun MonoTheme(
    choice: ThemeChoice, tile: String = DEFAULT_TILE, variant: String? = null, forceDark: Boolean = false,
    content: @Composable () -> Unit,
) {
    val dark = forceDark || when (choice) {
        ThemeChoice.SYSTEM -> isSystemInDarkTheme()
        ThemeChoice.LIGHT -> false
        ThemeChoice.DARK -> true
    }
    val c = resolveTheme(tile, variant, dark)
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
    CompositionLocalProvider(LocalMono provides c) {
        MaterialTheme(colorScheme = scheme, shapes = shapes, typography = Typography(), content = content)
    }
}
