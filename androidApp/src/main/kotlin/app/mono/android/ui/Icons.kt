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
    val Plus = stroke("M12 5v14", "M5 12h14")
    val Check = stroke("M20 6 9 17l-5-5")
    /** The shapes for Done, New task and Board. */
    val ShapeDone = fill("M20 12a8 8 0 1 1-16 0 8 8 0 0 1 16 0z")
    val ShapeNew = fill("M12 4 21 20H3z")
    val ShapeBoard = fill("M5 5h14v14H5z")
    val More = stroke("M5 12h.01", "M12 12h.01", "M19 12h.01", width = 3f)
    val Close = stroke("M18 6 6 18", "M6 6l12 12")
    val Back = stroke("M15 18l-6-6 6-6")
    val Note = stroke("M4 6h16", "M4 12h16", "M4 18h10")
    val Chevron = stroke("M9 18l6-6-6-6")
    val Up = stroke("M6 15l6-6 6 6")
    val Down = stroke("M6 9l6 6 6-6")
    val Repeat = stroke("M17 2l4 4-4 4", "M3 11v-1a4 4 0 0 1 4-4h14", "M7 22l-4-4 4-4", "M21 13v1a4 4 0 0 1-4 4H3")
    val ListIcon = stroke("M3 6l1.5 1.5L7 5", "M3 12.5 4.5 14 7 11.5", "M3 19l1.5 1.5L7 18", "M11 6h10", "M11 12.5h10", "M11 19h10", width = 1.8f)
    val Calendar = stroke("M5 5h14a1 1 0 0 1 1 1v13a1 1 0 0 1-1 1H5a1 1 0 0 1-1-1V6a1 1 0 0 1 1-1z", "M4 10h16", "M8 3v4", "M16 3v4")
    val Bell = stroke("M6 9a6 6 0 0 1 12 0c0 6 2.5 7.5 2.5 7.5h-17S6 15 6 9z", "M10 20a2.2 2.2 0 0 0 4 0")
    val Filter = stroke("M4 7h16", "M7 12h10", "M10 17h4")
    val Previous = fill("M19 5.8v12.4a.8.8 0 0 1-1.25.66L8.5 12.7a.85.85 0 0 1 0-1.4l9.25-6.16A.8.8 0 0 1 19 5.8z", "M5 5h2v14H5z")
    val Next = fill("M5 5.8v12.4a.8.8 0 0 0 1.25.66l9.25-6.16a.85.85 0 0 0 0-1.4L6.25 5.14A.8.8 0 0 0 5 5.8z", "M17 5h2v14h-2z")
    val Zoom = stroke("M18 11a7 7 0 1 1-14 0 7 7 0 0 1 14 0z", "M20.5 20.5 16 16", "M11 8v6", "M8 11h6")
    val Share = stroke("M20.5 5a2.5 2.5 0 1 1-5 0 2.5 2.5 0 0 1 5 0z", "M8.5 12a2.5 2.5 0 1 1-5 0 2.5 2.5 0 0 1 5 0z", "M20.5 19a2.5 2.5 0 1 1-5 0 2.5 2.5 0 0 1 5 0z", "M8.2 10.8l7.6-4.4", "M8.2 13.2l7.6 4.4")
    val Help = stroke("M21 12a9 9 0 1 1-18 0 9 9 0 0 1 18 0z", "M9.5 9.2a2.6 2.6 0 0 1 5 .8c0 1.8-2.5 2.2-2.5 3.8", "M12 17h.01")
    val Look = stroke("M21 12a9 9 0 1 1-18 0 9 9 0 0 1 18 0z", "M12 3v18", "M12 8h8", "M12 12h9", "M12 16h8")
    val Target = stroke("M21 12a9 9 0 1 1-18 0 9 9 0 0 1 18 0z", "M15.5 12a3.5 3.5 0 1 1-7 0 3.5 3.5 0 0 1 7 0z")
    val Sync = stroke("M20 11a8 8 0 0 0-14.3-4L4 9", "M4 4v5h5", "M4 13a8 8 0 0 0 14.3 4l1.7-2", "M20 20v-5h-5")
    val Lock = stroke("M6 11h12a1 1 0 0 1 1 1v7a1 1 0 0 1-1 1H6a1 1 0 0 1-1-1v-7a1 1 0 0 1 1-1z", "M8 11V8a4 4 0 0 1 8 0v3")
    // Tab bar, as in the web app (#tabbar)
    val Home = stroke("M4 10.5 12 4l8 6.5V19a1 1 0 0 1-1 1h-4.5v-5.5h-5V20H5a1 1 0 0 1-1-1z", width = 1.8f)
    val Columns = stroke(
        "M4.7 4h2.1a1.2 1.2 0 0 1 1.2 1.2v13.6a1.2 1.2 0 0 1-1.2 1.2H4.7a1.2 1.2 0 0 1-1.2-1.2V5.2A1.2 1.2 0 0 1 4.7 4z",
        "M10.95 4h2.1a1.2 1.2 0 0 1 1.2 1.2v8.6a1.2 1.2 0 0 1-1.2 1.2h-2.1a1.2 1.2 0 0 1-1.2-1.2V5.2a1.2 1.2 0 0 1 1.2-1.2z",
        "M17.2 4h2.1a1.2 1.2 0 0 1 1.2 1.2v4.6a1.2 1.2 0 0 1-1.2 1.2h-2.1a1.2 1.2 0 0 1-1.2-1.2V5.2a1.2 1.2 0 0 1 1.2-1.2z",
        width = 1.8f,
    )
    val Gear = stroke(
        "M15 12a3 3 0 1 1-6 0 3 3 0 0 1 6 0z",
        "M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 1 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 1 1-4 0v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 1 1-2.83-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 1 1 0-4h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 1 1 2.83-2.83l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 1 1 4 0v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 1 1 2.83 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 1 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1z",
        width = 1.7f,
    )
    // Board sections (.col[data-col=…] in the web app), drawn on 24×24
    val SecNow = ImageVector.Builder(defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 16f, viewportHeight = 16f).apply {
        addPath(addPathNodes("M14.3 8a6.3 6.3 0 1 1-12.6 0 6.3 6.3 0 0 1 12.6 0z"), stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f)
        addPath(addPathNodes("M10.6 8a2.6 2.6 0 1 1-5.2 0 2.6 2.6 0 0 1 5.2 0z"), fill = SolidColor(Color.Black))
    }.build()
    val SecNext = ImageVector.Builder(defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 16f, viewportHeight = 16f).apply {
        addPath(addPathNodes("M2 8h11M9 4l4 4-4 4"), stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round)
    }.build()
    val SecLater = ImageVector.Builder(defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 16f, viewportHeight = 16f).apply {
        addPath(addPathNodes("M13.5 10.2A6 6 0 0 1 5.8 2.5a6 6 0 1 0 7.7 7.7z"), stroke = SolidColor(Color.Black), strokeLineWidth = 1.7f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round)
    }.build()
    /** Calm view: four corners (#zenBtn). */
    val Zen = stroke("M4 9V4h5", "M20 9V4h-5", "M4 15v5h5", "M20 15v5h-5", width = 1.9f)
}
