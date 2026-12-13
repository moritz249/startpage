package app.mono.android.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import app.mono.android.R

/** How a button looks, after the web app's rule “only the next step is coloured” (docs/design.md). */
enum class Kind {
    /** The next step: filled in the step colour. */
    STEP,
    /** Done when it isn't the next step yet: a light tint of the step colour. */
    SOFT,
    /** Everything else: neutral, in the theme's button colour. */
    NEUTRAL,
}

/** Keycap shadow of anksbanks: a hard 3 dp edge under the button. */
fun Modifier.keyShadow(c: MonoTokens, radius: Int): Modifier = c.keyShadow?.let { ks ->
    drawBehind {
        val r = radius.dp.toPx()
        drawRoundRect(ks, topLeft = Offset(0f, 3.dp.toPx()), size = size, cornerRadius = CornerRadius(r, r))
    }
} ?: this

/** Button in the theme's shape, colours and label font (Taktik: Space Mono in capitals). */
@Composable
fun MonoButton(
    text: String, onClick: () -> Unit, kind: Kind, modifier: Modifier = Modifier,
    icon: ImageVector? = null, emoji: String? = null, big: Boolean = false, enabled: Boolean = true,
) {
    val c = LocalMono.current
    val (bg, fg) = when (kind) {
        Kind.STEP -> c.step to c.stepFg
        Kind.SOFT -> c.stepSoft to c.stepSoftFg
        Kind.NEUTRAL -> c.button to c.fg
    }
    val border: BorderStroke? = when {
        c.style == "stijl" -> BorderStroke(3.dp, if (kind == Kind.STEP) c.step else c.fg)
        kind == Kind.NEUTRAL -> c.buttonStroke
        else -> null
    }
    val shape = c.buttonShape
    Row(
        modifier
            .heightIn(min = if (big) 52.dp else 48.dp)
            .keyShadow(c, c.rButton)
            .clip(shape)
            .background(bg, shape)
            .then(if (border != null) Modifier.border(border, shape) else Modifier)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = if (big) 28.dp else 18.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically,
    ) {
        // Kiosk shows emojis instead of line icons
        val kiosk = c.style == "kiosk" && emoji != null
        if (kiosk) Text(emoji!!, fontSize = 15.sp, modifier = Modifier.padding(end = 8.dp))
        else if (icon != null) Icon(icon, null, tint = fg, modifier = Modifier.padding(end = 8.dp).size(if (big) 18.dp else 16.dp))
        ButtonLabel(if (kiosk) text.removePrefix("+ ") else text, fg, big, kind == Kind.STEP)
    }
}

@Composable
fun ButtonLabel(text: String, color: Color, big: Boolean = false, strong: Boolean = false) {
    val c = LocalMono.current
    val upper = c.label != null
    Text(
        if (upper) text.uppercase() else text, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis,
        fontFamily = c.labelFont, letterSpacing = if (upper) .08.em else TextUnit.Unspecified,
        fontSize = if (upper) 13.sp else if (big) 16.sp else 15.sp,
        fontWeight = if (strong) FontWeight.SemiBold else FontWeight.Medium,
    )
}

/** A square icon button in the step colour (the board's +, the timer's play). */
@Composable
fun StepIconButton(icon: ImageVector, label: String, onClick: () -> Unit, step: Boolean = true, size: Int = 44) {
    val c = LocalMono.current
    val shape = c.smallShape
    Box(
        Modifier.size(size.dp).keyShadow(c, c.rSmall).clip(shape)
            .background(if (step) c.step else c.selected, shape)
            .clickable(role = Role.Button, onClickLabel = label, onClick = onClick)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) { Icon(icon, null, tint = if (step) c.stepFg else c.fg, modifier = Modifier.size((size * .42f).dp)) }
}

/** Screen title in the theme's display font, like the web app's panel headings (Board, Settings). */
@Composable
fun BigTitle(text: String, modifier: Modifier = Modifier) {
    val c = LocalMono.current
    Text(
        if (c.taskUpper) text.uppercase() else text, fontFamily = c.displayFont, fontSize = 32.sp,
        fontWeight = if (c.display == "InstrumentSerif") FontWeight.Normal else FontWeight.Bold,
        letterSpacing = if (c.display == "SpaceGrotesk") (-.02).em else TextUnit.Unspecified,
        modifier = modifier.semantics { heading() },
    )
}

/** Header of a main screen: big title, optional action on the right. */
@Composable
fun TitleRow(title: String, action: @Composable RowScope.() -> Unit = {}) {
    Row(
        Modifier.fillMaxWidth().padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BigTitle(title, Modifier.weight(1f))
        action()
    }
}

/** A grouped card (board sections, settings): theme corners, light fill, hairline where the theme has one. */
@Composable
fun MonoCard(
    modifier: Modifier = Modifier, fill: Color? = null, border: BorderStroke? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = LocalMono.current
    val shape: Shape = c.cardShape
    val b = border ?: c.groupBorder
    Column(
        modifier.fillMaxWidth().clip(shape).background(fill ?: c.group, shape)
            .then(if (b != null) Modifier.border(b, shape) else Modifier),
        content = content,
    )
}

/** Divider inside a card, indented like the web app's rows. */
@Composable
fun CardDivider(start: Int = 16) = HorizontalDivider(color = LocalMono.current.line, modifier = Modifier.padding(start = start.dp))

/** Small capitals above a group (Settings) or in the timer (FOKUS). */
@Composable
fun SmallCaps(text: String, color: Color, size: Int = 11, modifier: Modifier = Modifier) {
    val c = LocalMono.current
    Text(
        text.uppercase(), color = color, fontSize = size.sp, fontWeight = FontWeight.SemiBold,
        letterSpacing = .12.em, fontFamily = c.labelFont, modifier = modifier,
    )
}

enum class Tab { START, BOARD, SETTINGS }

/** The three tabs at the bottom, like the web app on a phone (#tabbar). */
@Composable
fun TabBar(current: Tab?, onSelect: (Tab) -> Unit) {
    val c = LocalMono.current
    Column(Modifier.fillMaxWidth().background(c.bg).navigationBarsPadding()) {
        HorizontalDivider(color = c.line)
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        ) {
            listOf(
                Triple(Tab.START, MonoIcons.Home, R.string.tab_start),
                Triple(Tab.BOARD, MonoIcons.Columns, R.string.board),
                Triple(Tab.SETTINGS, MonoIcons.Gear, R.string.settings),
            ).forEach { (tab, icon, label) ->
                val on = tab == current
                Column(
                    Modifier.weight(1f).widthIn(max = 150.dp).heightIn(min = 50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (on) c.selected else Color.Transparent)
                        .clickable(role = Role.Tab) { onSelect(tab) }
                        .semantics { selected = on }
                        .padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
                ) {
                    Icon(icon, null, tint = if (on) c.fg else c.muted, modifier = Modifier.size(24.dp))
                    Text(
                        stringResource(label), fontSize = 11.sp, textAlign = TextAlign.Center, maxLines = 1,
                        color = if (on) c.fg else c.muted, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal,
                    )
                }
            }
        }
    }
}

/** Switches stay neutral (text colour), there is no next step in the settings. */
@Composable
fun monoSwitchColors() = LocalMono.current.let { c ->
    SwitchDefaults.colors(
        checkedThumbColor = c.bg, checkedTrackColor = c.fg, checkedBorderColor = c.fg,
        uncheckedThumbColor = c.muted, uncheckedTrackColor = c.selected, uncheckedBorderColor = c.line,
    )
}

/** Text fields: surface of the theme, hairline, darker line when focused (.panel input). */
@Composable
fun monoFieldColors() = LocalMono.current.let { c ->
    androidx.compose.material3.OutlinedTextFieldDefaults.colors(
        focusedBorderColor = c.fg, unfocusedBorderColor = c.line, cursorColor = c.fg,
        focusedContainerColor = c.tint, unfocusedContainerColor = c.tint,
        focusedPlaceholderColor = c.muted, unfocusedPlaceholderColor = c.muted,
    )
}
