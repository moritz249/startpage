package app.mono.android.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** Line icons (24×24, stroke 2), drawn like the web app's SVGs. No icon library needed. */
object MonoIcons {
    private fun stroke(vararg paths: String, width: Float = 2f) = ImageVector.Builder(
        defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f,
    ).apply {
        paths.forEach {
            addPath(
                addPathNodes(it), stroke = SolidColor(Color.Black), strokeLineWidth = width,
                strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round,
            )
        }
    }.build()

    private fun fill(vararg paths: String) = ImageVector.Builder(
        defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f,
    ).apply { paths.forEach { addPath(addPathNodes(it), fill = SolidColor(Color.Black)) } }.build()

    val Play = fill("M8 5.5v13a1 1 0 0 0 1.5.86l10.4-6.5a1 1 0 0 0 0-1.72L9.5 4.64A1 1 0 0 0 8 5.5z")
    val Pause = fill("M7.2 5h1.6a1.2 1.2 0 0 1 1.2 1.2v11.6a1.2 1.2 0 0 1-1.2 1.2H7.2A1.2 1.2 0 0 1 6 17.8V6.2A1.2 1.2 0 0 1 7.2 5z", "M15.2 5h1.6a1.2 1.2 0 0 1 1.2 1.2v11.6a1.2 1.2 0 0 1-1.2 1.2h-1.6a1.2 1.2 0 0 1-1.2-1.2V6.2A1.2 1.2 0 0 1 15.2 5z")
    val Skip = stroke("M5 5l10 7-10 7V5z", "M19 5v14")
    val Reset = stroke("M4 12a8 8 0 1 0 2.4-5.7", "M4 4v4h4")
    val Board = stroke("M8 6h13", "M8 12h13", "M8 18h13", "M3.5 6h.01", "M3.5 12h.01", "M3.5 18h.01", width = 2.2f)
    val History = stroke("M21 12a9 9 0 1 1-18 0 9 9 0 0 1 18 0z", "M12 7v5l3 2")
    val Settings = stroke("M4 21v-7", "M4 10V3", "M12 21v-9", "M12 8V3", "M20 21v-5", "M20 12V3", "M1 14h6", "M9 8h6", "M17 16h6")
    val Plus = stroke("M12 5v14", "M5 12h14")
    val Check = stroke("M20 6 9 17l-5-5")
    val More = stroke("M5 12h.01", "M12 12h.01", "M19 12h.01", width = 3f)
    val Close = stroke("M18 6 6 18", "M6 6l12 12")
    val Back = stroke("M15 18l-6-6 6-6")
    val Note = stroke("M4 6h16", "M4 12h16", "M4 18h10")
    val Sync = stroke("M21 12a9 9 0 0 1-15.5 6.2L3 16", "M3 21v-5h5", "M3 12a9 9 0 0 1 15.5-6.2L21 8", "M21 3v5h-5")
    val Chevron = stroke("M9 18l6-6-6-6")
    val Circle = stroke("M21 12a9 9 0 1 1-18 0 9 9 0 0 1 18 0z", width = 1.8f)
}
