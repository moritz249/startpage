package app.mono.android.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import app.mono.android.ThemeChoice
import mono.model.TaskColor

/** Colours of the web app's “Papier” theme (light and dark), see THEMES.md. */
@Immutable
data class MonoColors(
    val bg: Color, val fg: Color, val muted: Color, val line: Color, val panel: Color, val tint2: Color,
    val accent: Color, val accentFg: Color, val danger: Color, val dark: Boolean,
)

val PapierLight = MonoColors(
    bg = Color(0xFFFAFAF9), fg = Color(0xFF0A0A0A), muted = Color(0xFF6B6B6B), line = Color(0xFFE5E5E5),
    panel = Color(0xFFFFFFFF), tint2 = Color(0xFFF2F2F0), accent = Color(0xFF0A0A0A), accentFg = Color(0xFFFAFAF9),
    danger = Color(0xFFB42318), dark = false,
)
val PapierDark = MonoColors(
    bg = Color(0xFF0A0A0A), fg = Color(0xFFFAFAF9), muted = Color(0xFFA1A1A1), line = Color(0xFF262626),
    panel = Color(0xFF141414), tint2 = Color(0xFF1F1F1F), accent = Color(0xFFFAFAF9), accentFg = Color(0xFF0A0A0A),
    danger = Color(0xFFF97066), dark = true,
)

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
fun MonoTheme(choice: ThemeChoice, forceDark: Boolean = false, content: @Composable () -> Unit) {
    val dark = forceDark || when (choice) {
        ThemeChoice.SYSTEM -> isSystemInDarkTheme()
        ThemeChoice.LIGHT -> false
        ThemeChoice.DARK -> true
    }
    val c = if (dark) PapierDark else PapierLight
    val scheme = (if (dark) darkColorScheme() else lightColorScheme()).copy(
        primary = c.accent, onPrimary = c.accentFg, secondary = c.fg, onSecondary = c.bg,
        primaryContainer = c.tint2, onPrimaryContainer = c.fg, secondaryContainer = c.tint2, onSecondaryContainer = c.fg,
        tertiary = c.fg, onTertiary = c.bg, tertiaryContainer = c.tint2, onTertiaryContainer = c.fg,
        background = c.bg, onBackground = c.fg, surface = c.bg, onSurface = c.fg,
        surfaceVariant = c.tint2, onSurfaceVariant = c.muted, surfaceContainer = c.panel,
        surfaceContainerLow = c.panel, surfaceContainerHigh = c.panel, surfaceContainerHighest = c.tint2,
        surfaceContainerLowest = c.panel, outline = c.line, outlineVariant = c.line, error = c.danger,
        inverseSurface = c.fg, inverseOnSurface = c.bg, inversePrimary = c.bg,
    )
    val shapes = Shapes(
        extraSmall = RoundedCornerShape(4.dp), small = RoundedCornerShape(6.dp), medium = RoundedCornerShape(8.dp),
        large = RoundedCornerShape(10.dp), extraLarge = RoundedCornerShape(14.dp),
    )
    CompositionLocalProvider(LocalMono provides c) {
        MaterialTheme(colorScheme = scheme, shapes = shapes, content = content)
    }
}
