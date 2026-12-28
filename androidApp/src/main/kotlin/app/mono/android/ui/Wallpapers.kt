package app.mono.android.ui

import android.graphics.Bitmap
import android.provider.Settings
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import app.mono.android.Prefs
import app.mono.android.R
import kotlin.math.hypot
import kotlin.math.max

/**
 * The backgrounds of Start and of a running routine: the web app's patterns, drawn in the theme's colours. The names in lower case are
 * the web app's, they are synced. Motion only shifts, scales or fades finished layers, which costs little power.
 */
enum class Wallpaper(val title: Int) {
    VERLAUF(R.string.wall_gradient), FLECKEN(R.string.wall_blobs), WELLEN(R.string.wall_waves), PUNKTE(R.string.wall_dots), RINGE(R.string.wall_rings),
    HALBTON(R.string.wall_halftone), KREUZE(R.string.wall_crosses), BERGE(R.string.wall_mountains), STERNE(R.string.wall_stars), BLASEN(R.string.wall_bubbles),
    NORDLICHT(R.string.wall_lights);

    val key: String get() = name.lowercase()

    companion object {
        fun of(key: String?): Wallpaper? = entries.firstOrNull { it.key == key }
    }
}

@Composable
fun wallpaperName(w: Wallpaper?): String = stringResource(w?.title ?: R.string.wall_none)

/** Background colour and wallpaper of the theme, as large as its place. */
@Composable
fun Backdrop(prefs: Prefs, modifier: Modifier = Modifier) {
    val c = LocalMono.current
    Box(modifier.fillMaxSize().background(c.bg)) {
        c.wallpaper?.let { WallpaperView(it, c, prefs, moves = prefs.wallpaperMoves && !isCalm()) }
    }
}

/** Android's setting “Remove animations”. */
@Composable
fun isCalm(): Boolean {
    val resolver = LocalContext.current.contentResolver
    return remember { Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f }
}

/** Where a layer is: shifted by dp, scaled, faded. */
private class Pose(val x: Float = 0f, val y: Float = 0f, val scale: Float = 1f, val scaleY: Float = 1f, val alpha: Float = 1f)

/** A finished drawing that slowly goes from one pose to the other: there and back, or ([back] false) round and round. All sizes in dp. */
private class Layer(
    val seconds: Float, val to: (w: Float, h: Float) -> Pose = { _, _ -> Pose() }, val from: (w: Float, h: Float) -> Pose = { _, _ -> Pose() },
    val back: Boolean = true, val origin: TransformOrigin = TransformOrigin.Center, val draw: (w: Float, h: Float) -> (DrawScope.() -> Unit),
)

/** Draws one of them in the colours of [c]. */
@Composable
fun WallpaperView(wallpaper: Wallpaper, c: MonoTokens, prefs: Prefs, modifier: Modifier = Modifier, moves: Boolean = false) {
    val strength = prefs.wallpaperStrength / 100f
    val layers = remember(wallpaper, c.pattern, c.fg, strength) { Patterns(c.pattern, c.fg, strength).layers(wallpaper) }
    // The halftone fades away to the bottom right; the edge stays where it is while the dots move
    val fade = if (wallpaper != Wallpaper.HALBTON) Modifier else Modifier.graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }.drawWithContent {
        drawContent()
        drawRect(Brush.linearGradient(listOf(Color.Black, Color.Transparent), Offset.Zero, Offset(size.width * .65f, size.height * .65f)), blendMode = BlendMode.DstIn)
    }
    Box(modifier.fillMaxSize().clipToBounds().then(fade)) {
        layers.forEachIndexed { i, layer -> key(wallpaper, i) { LayerView(layer, moves, prefs.wallpaperSpeed / 100f) } }
    }
}

@Composable
private fun LayerView(layer: Layer, moves: Boolean, speed: Float) {
    val part = if (!moves || layer.seconds == 0f) remember { mutableFloatStateOf(0f) } else key(speed) {
        rememberInfiniteTransition(label = "wallpaper").animateFloat(
            0f, 1f, infiniteRepeatable(tween((layer.seconds * 1000 / speed).toInt(), easing = if (layer.back) FastOutSlowInEasing else LinearEasing), if (layer.back) RepeatMode.Reverse else RepeatMode.Restart),
            label = "wallpaper",
        )
    }
    Box(
        Modifier.fillMaxSize().graphicsLayer {
            val w = size.width / density
            val h = size.height / density
            val a = layer.from(w, h)
            val b = layer.to(w, h)
            val p = part.value
            fun mid(x: Float, y: Float) = x + (y - x) * p
            translationX = mid(a.x, b.x) * density
            translationY = mid(a.y, b.y) * density
            val scale = mid(a.scale, b.scale)
            scaleX = scale
            scaleY = scale * mid(a.scaleY, b.scaleY)
            alpha = mid(a.alpha, b.alpha)
            transformOrigin = layer.origin
            compositingStrategy = CompositingStrategy.ModulateAlpha   // the drawings are larger than their place
        }.drawWithCache {
            val px = density
            val draw = layer.draw(size.width / px, size.height / px)
            onDrawBehind { withTransform({ scale(px, px, Offset.Zero) }) { draw() } }
        },
    )
}

private class Patterns(val pattern: Color, val text: Color, val strength: Float) {
    private fun tint(alpha: Float) = pattern.copy(alpha = (alpha * strength).coerceAtMost(1f))
    private fun ink(alpha: Float) = text.copy(alpha = (alpha * strength).coerceAtMost(1f))

    fun layers(w: Wallpaper): List<Layer> = when (w) {
        Wallpaper.VERLAUF -> listOf(Layer(18f, to = { _, _ -> Pose(scaleY = 1.35f, alpha = .6f) }, origin = TOP) { x, y ->
            val brush = Brush.linearGradient(listOf(tint(.26f), tint(0f)), Offset(.4f * x, 0f), Offset(.6f * x, .7f * y));
            { drawRect(brush, size = Size(x, y)) }
        })
        Wallpaper.FLECKEN -> listOf(
            Layer(36f, to = { x, y -> Pose(.15f * x, .12f * y, 1.12f) }) { x, y -> { blob(tint(.32f), .12f * x, .18f * y, .52f * x, .49f * y) } },
            Layer(44f, to = { x, y -> Pose(-.15f * x, .15f * y) }) { x, y -> { blob(ink(.14f), .88f * x, .28f * y, .5f * x, .41f * y) } },
            Layer(40f, to = { x, y -> Pose(-.13f * x, -.13f * y, 1.1f) }) { x, y -> { blob(tint(.22f), .55f * x, .96f * y, .35f * x, .61f * y) } },
        )
        Wallpaper.NORDLICHT -> listOf(
            Layer(26f, to = { x, _ -> Pose(.1f * x, scaleY = .8f, alpha = .65f) }, origin = TOP) { x, y ->
                { ray(.22f, .11f, .62f, .17f, x, y); ray(.47f, .15f, .46f, .13f, x, y); ray(.74f, .10f, .70f, .15f, x, y) }
            },
            Layer(34f, from = { x, _ -> Pose(.06f * x, scaleY = .75f, alpha = .6f) }, to = { x, _ -> Pose(-.08f * x) }, origin = TOP) { x, y ->
                { ray(.34f, .13f, .50f, .11f, x, y); ray(.59f, .09f, .76f, .13f, x, y); ray(.84f, .13f, .48f, .11f, x, y) }
            },
            Layer(0f) { x, y ->
                val brush = Brush.verticalGradient(listOf(tint(.06f), tint(0f)), 0f, .55f * y);
                { drawRect(brush, size = Size(x, y)) }
            },
        )
        Wallpaper.WELLEN -> listOf(
            Layer(90f, from = { x, _ -> Pose(-x) }, back = false) { x, y -> wave(80f, 45f, x, y).filled(tint(.13f)) },
            Layer(90f, to = { x, _ -> Pose(-x) }, back = false) { x, y -> wave(220f, 35f, x, y).filled(tint(.15f)) },
        )
        Wallpaper.BERGE -> RIDGES.mapIndexed { i, line ->
            Layer(listOf(420f, 260f, 160f)[i], to = { x, _ -> Pose(-ridgeWidth(x)) }, back = false) { x, y -> ridge(line, ridgeWidth(x), y).filled(tint(if (i == 2) .11f else .09f)) }
        }
        Wallpaper.PUNKTE -> listOf(Layer(16f, to = { _, _ -> Pose(22f, 22f) }, back = false) { x, y -> grid(22f, 1.45f, x, y).filled(ink(.14f)) })
        Wallpaper.HALBTON -> listOf(Layer(10f, to = { _, _ -> Pose(12f, 12f) }, back = false) { x, y -> grid(12f, 2.65f, x, y).filled(tint(.26f)) })
        Wallpaper.RINGE -> listOf(Layer(24f, to = { _, _ -> Pose(scale = 1.1f) }, origin = TransformOrigin(.88f, .12f)) { x, y ->
            val path = Path()
            each(21.75f, hypot(x, y), 22.5f) { path.dot(x * .88f, y * .12f, it) }
            path.lined(tint(.26f), 1.5f)
        })
        Wallpaper.KREUZE -> listOf(
            Layer(7f, to = { _, _ -> Pose(alpha = .3f) }) { x, y -> crosses(false, x, y).lined(ink(.14f), 1.4f) },
            Layer(7f, from = { _, _ -> Pose(alpha = .3f) }) { x, y -> crosses(true, x, y).lined(ink(.14f), 1.4f) },
        )
        Wallpaper.STERNE -> listOf(
            Layer(0f) { x, y -> STARS[0].fill(x, y).filled(ink(.24f)) },
            Layer(9f, to = { _, _ -> Pose(alpha = .3f) }) { x, y -> STARS[1].fill(x, y).filled(tint(.75f)) },
            Layer(7f, from = { _, _ -> Pose(alpha = .3f) }) { x, y -> STARS[2].fill(x, y).filled(tint(.75f)) },
        )
        // One tile taller than the screen, because they rise by one
        Wallpaper.BLASEN -> BUBBLES.mapIndexed { i, tile ->
            Layer(listOf(110f, 95f, 85f)[i], to = { _, _ -> Pose(y = -tile.height) }, back = false) { x, y ->
                val path = tile.fill(x, y + tile.height, more = 1f);
                { drawPath(path, tint(.07f)); drawPath(path, tint(.3f), style = Stroke(1.2f)) }
            }
        }
    }

    /** Tall rays from the top edge: centre, width, length (as parts of a field 40 % wider than the screen), strength. */
    private fun DrawScope.ray(x: Float, rx: Float, ry: Float, strength: Float, w: Float, h: Float) = blob(tint(strength), (1.4f * x - .2f) * w, 0f, 1.4f * rx * w, ry * h)
}

private val TOP = TransformOrigin(.5f, 0f)

private fun Path.filled(color: Color): DrawScope.() -> Unit = { drawPath(this@filled, color) }
private fun Path.lined(color: Color, width: Float): DrawScope.() -> Unit = { drawPath(this@lined, color, style = Stroke(width)) }
private fun Path.dot(x: Float, y: Float, r: Float) = addOval(Rect(x - r, y - r, x + r, y + r))
private inline fun each(from: Float, until: Float, step: Float, f: (Float) -> Unit) { var x = from; while (x < until) { f(x); x += step } }

/** A soft ellipse. */
private fun DrawScope.blob(color: Color, x: Float, y: Float, rx: Float, ry: Float) = withTransform({ translate(x, y); scale(rx / 100, ry / 100, Offset.Zero) }) {
    drawCircle(Brush.radialGradient(listOf(color, color.copy(alpha = 0f)), Offset.Zero, 100f), 100f, Offset.Zero)
}

/** One step larger than the screen on every side, because it moves by one step. */
private fun grid(step: Float, radius: Float, w: Float, h: Float) = Path().apply { each(-step / 2, w + step, step) { x -> each(-step / 2, h + step, step) { y -> dot(x, y, radius) } } }

/** One half of a grid, like the squares of one colour on a chessboard. */
private fun crosses(shifted: Boolean, w: Float, h: Float) = Path().apply {
    var column = 0
    each(14f, w + 28, 28f) { x ->
        var row = 0
        each(14f, h + 28, 28f) { y ->
            if (((column + row) % 2 == 0) != shifted) {
                moveTo(x, y - 4); lineTo(x, y + 4)
                moveTo(x - 4, y); lineTo(x + 4, y)
            }
            row++
        }
        column++
    }
}

/**
 * Two tiles next to each other, so that shifting by one has no jump. Heights on a field of 420. The control points lie as for a sine,
 * so that the crests are round and not pointed.
 */
private fun wave(middle: Float, swing: Float, w: Float, h: Float) = Path().apply {
    fun y(v: Float) = h * .53333f + v * h * .46667f / 420
    moveTo(0f, y(middle))
    for (tile in 0..1) {
        cubicTo((tile + .182f) * w, y(middle - swing), (tile + .318f) * w, y(middle - swing), (tile + .5f) * w, y(middle))
        cubicTo((tile + .682f) * w, y(middle + swing), (tile + .818f) * w, y(middle + swing), (tile + 1f) * w, y(middle))
    }
    lineTo(2 * w, y(420f))
    lineTo(0f, y(420f))
    close()
}

private fun ridgeWidth(w: Float) = max(w, 900f)

private fun ridge(line: String, tile: Float, h: Float) = Path().apply {
    val one = PathParser().parsePathString(line).toPath()
    one.transform(Matrix().apply { translate(0f, h * .6f); scale(tile / 1440, h * .4f / 420) })
    addPath(one)
    addPath(one, Offset(tile, 0f))
}

/** Stars and bubbles: tiles of different sizes, so that no grid shows. [dots]: x, y and radius of each. */
private class Tile(val width: Float, val height: Float, val dots: FloatArray) {
    fun fill(w: Float, h: Float, more: Float = 0f) = Path().apply {
        each(0f, w, width) { left -> each(0f, h, height) { top ->
            for (i in dots.indices step 3) if (left + dots[i] - dots[i + 2] < w) dot(left + dots[i], top + dots[i + 1], dots[i + 2] + more)
        } }
    }
}

private val STARS = listOf(
    Tile(280f, 300f, floatArrayOf(
        31f, 44f, 1.1f, 142f, 18f, 1.1f, 88f, 121f, 1.1f, 203f, 97f, 1.1f, 176f, 208f, 1.1f,
        47f, 226f, 1.1f, 251f, 171f, 1.1f, 118f, 268f, 1.1f,
    )),
    Tile(590f, 470f, floatArrayOf(
        64f, 52f, 1.7f, 112f, 92f, 1.7f, 271f, 81f, 1.7f, 392f, 190f, 1.7f, 149f, 262f, 1.7f,
        28f, 371f, 1.7f, 476f, 34f, 1.7f, 318f, 402f, 1.7f, 530f, 318f, 1.7f,
    )),
    Tile(680f, 560f, floatArrayOf(
        158f, 24f, 2.1f, 327f, 143f, 2.1f, 52f, 165f, 2.1f, 214f, 338f, 2.1f, 441f, 294f, 2.1f,
        118f, 470f, 2.1f, 603f, 96f, 2.1f, 560f, 430f, 2.1f, 372f, 505f, 2.1f,
    )),
)

private val BUBBLES = listOf(
    Tile(700f, 420f, floatArrayOf(
        38f, 72f, 8f, 240f, 190f, 12f, 118f, 330f, 6f, 336f, 372f, 9f, 468f, 60f, 11f,
        610f, 268f, 7f,
    )),
    Tile(890f, 520f, floatArrayOf(
        148f, 46f, 17f, 330f, 150f, 23f, 76f, 290f, 19f, 276f, 440f, 21f, 560f, 330f, 25f,
        735f, 96f, 18f, 808f, 452f, 22f,
    )),
    Tile(1080f, 640f, floatArrayOf(
        190f, 240f, 39f, 40f, 560f, 29f, 480f, 470f, 35f, 760f, 130f, 41f, 940f, 540f, 32f,
    )),
)

/** On a field of 1440 × 420, from the back to the front. */
private val RIDGES = listOf(
    "M0 150L95 103Q110 95 118 98L162 116Q170 120 188 107L282 43Q300 30 313 38L377 82Q390 90 398 87L442 73Q450 70 471 83L579 152Q600 165 617 159L703 126Q720 120 731 123L789 137Q800 140 822 127L938 58Q960 45 973 53L1037 97Q1050 105 1060 102L1110 88Q1120 85 1141 98L1249 162Q1270 175 1283 167L1347 128Q1360 120 1371 124L1440 150L1440 420L0 420Z",
    "M0 235L112 188Q130 180 141 184L199 202Q210 205 231 194L339 136Q360 125 375 136L455 190Q470 200 483 196L547 178Q560 175 580 186L680 240Q700 250 722 238L838 177Q860 165 871 168L929 186Q940 190 961 183L1069 147Q1090 140 1105 150L1185 204Q1200 215 1213 212L1277 198Q1290 195 1311 201L1440 235L1440 420L0 420Z",
    "M0 320L138 277Q160 270 174 273L246 287Q260 290 284 282L406 238Q430 230 448 240L542 290Q560 300 577 297L663 283Q680 280 702 288L818 327Q840 335 864 324L986 266Q1010 255 1024 259L1096 281Q1110 285 1127 280L1213 255Q1230 250 1247 258L1333 302Q1350 310 1363 311L1440 320L1440 420L0 420Z",
)

/** The background of the widget: the theme's colour with its pattern, which stands still, in rounded corners. Sizes in dp. */
fun wallpaperBitmap(c: MonoTokens, strength: Int, width: Int, height: Int, density: Float): Bitmap {
    val image = ImageBitmap((width * density).toInt().coerceAtLeast(1), (height * density).toInt().coerceAtLeast(1))
    val canvas = Canvas(image)
    val w = width.toFloat()
    val h = height.toFloat()
    val all = Rect(0f, 0f, w, h)
    canvas.scale(density, density)
    canvas.clipPath(Path().apply { addRoundRect(RoundRect(all, CornerRadius(22f))) })
    CanvasDrawScope().draw(Density(1f), LayoutDirection.Ltr, canvas, Size(w, h)) {
        drawRect(c.bg)
        val wallpaper = c.wallpaper ?: return@draw
        canvas.saveLayer(all, Paint())
        Patterns(c.pattern, c.fg, strength / 100f).layers(wallpaper).forEach { layer ->
            val pose = layer.from(w, h)
            canvas.saveLayer(all, Paint().apply { alpha = pose.alpha })
            withTransform({
                translate(pose.x, pose.y)
                scale(pose.scale, pose.scale * pose.scaleY, Offset(layer.origin.pivotFractionX * w, layer.origin.pivotFractionY * h))
            }) { layer.draw(w, h)() }
            canvas.restore()
        }
        if (wallpaper == Wallpaper.HALBTON) drawRect(Brush.linearGradient(listOf(Color.Black, Color.Transparent), Offset.Zero, Offset(w * .65f, h * .65f)), blendMode = BlendMode.DstIn)
        canvas.restore()
    }
    return image.asAndroidBitmap()
}

/** An icon of a task as a picture, for the widget. */
fun iconBitmap(name: String, c: MonoTokens, px: Int): Bitmap {
    val bitmap = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
    val info = IconSet.find(name) ?: return bitmap
    val canvas = android.graphics.Canvas(bitmap)
    val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply { color = c.fg.toArgb() }
    if (c.icons == IconMode.EMOJI && info.emoji != null) {
        paint.textSize = px * .8f
        paint.textAlign = android.graphics.Paint.Align.CENTER
        canvas.drawText(info.emoji, px / 2f, px / 2f - (paint.ascent() + paint.descent()) / 2, paint)
        return bitmap
    }
    canvas.scale(px / 24f, px / 24f)
    fun path(text: String) = PathParser().parsePathString(text).toPath().asAndroidPath()
    info.fill?.let { canvas.drawPath(path(it), paint) }
    paint.style = android.graphics.Paint.Style.STROKE
    paint.strokeWidth = 2f
    paint.strokeCap = android.graphics.Paint.Cap.ROUND
    paint.strokeJoin = android.graphics.Paint.Join.ROUND
    canvas.drawPath(path(info.line), paint)
    return bitmap
}
