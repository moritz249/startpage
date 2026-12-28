package app.mono.android.ui

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import mono.model.Column as BoardColumn

/** Where a dragged task would land: [index] in [column] without the task itself, as Board.move expects it. */
data class DropTarget(val column: BoardColumn, val index: Int)

/** The task being dragged, the finger position and where it would land (all in the board's coordinates). */
data class Dragging(val text: String, val from: BoardColumn, val pointer: Offset, val grab: Offset, val row: Rect, val target: DropTarget?)

/**
 * Drag and drop on the board, as in the web app on a phone: press and hold a task, drag it within its section or into
 * another one, let go. Rows and sections report where they are; the gesture runs on the whole board, so it survives
 * rows scrolling out of view while the list scrolls along at the edges.
 */
@Stable
class BoardDrag {
    var dragging by mutableStateOf<Dragging?>(null)
        private set

    /** Visible rows by task text, and the area (header to last row) of each visible section, in board coordinates. */
    private val rows = HashMap<String, Pair<BoardColumn, Rect>>()
    private val areas = HashMap<BoardColumn, Rect>()
    private var board: LayoutCoordinates? = null
    /** Off while the list is filtered. */
    var enabled = true

    /** Order of the tasks per section, to place a task between rows that are scrolled out of view. */
    var order: Map<BoardColumn, List<String>> = emptyMap()

    fun boardPlaced(c: LayoutCoordinates) { board = c }

    fun rowPlaced(text: String, col: BoardColumn, c: LayoutCoordinates) {
        val b = board ?: return
        if (!c.isAttached || !b.isAttached) return
        rows[text] = col to b.localBoundingBoxOf(c, clipBounds = false)
    }

    fun rowGone(text: String) { rows.remove(text) }

    fun areaPlaced(col: BoardColumn, part: Int, c: LayoutCoordinates) {
        val b = board ?: return
        if (!c.isAttached || !b.isAttached) return
        val r = b.localBoundingBoxOf(c, clipBounds = false)
        parts[col to part] = r
        areas[col] = listOfNotNull(parts[col to 0], parts[col to 1]).reduce { a, x -> Rect(minOf(a.left, x.left), minOf(a.top, x.top), maxOf(a.right, x.right), maxOf(a.bottom, x.bottom)) }
    }

    fun areaGone(col: BoardColumn, part: Int) {
        parts.remove(col to part)
        val left = listOfNotNull(parts[col to 0], parts[col to 1])
        if (left.isEmpty()) areas.remove(col) else areas[col] = left.reduce { a, x -> Rect(minOf(a.left, x.left), minOf(a.top, x.top), maxOf(a.right, x.right), maxOf(a.bottom, x.bottom)) }
    }

    private val parts = HashMap<Pair<BoardColumn, Int>, Rect>()

    private fun rowAt(p: Offset): Pair<String, Pair<BoardColumn, Rect>>? =
        rows.entries.firstOrNull { it.value.second.contains(p) }?.toPair()

    /** The section under the finger (or the nearest one), and the place between its rows. */
    fun targetAt(p: Offset, text: String): DropTarget? {
        val col = areas.entries.minByOrNull { (_, r) ->
            when {
                p.y < r.top -> r.top - p.y
                p.y > r.bottom -> p.y - r.bottom
                else -> 0f
            }
        }?.key ?: return dragging?.target
        val list = order[col].orEmpty().filter { it != text }
        val visible = list.mapNotNull { t -> rows[t]?.takeIf { it.first == col }?.let { t to it.second } }
        if (visible.isEmpty()) return DropTarget(col, if (list.isEmpty()) 0 else if (p.y < (areas[col]?.center?.y ?: 0f)) 0 else list.size)
        val below = visible.firstOrNull { (_, r) -> p.y < r.center.y }
        val index = if (below != null) list.indexOf(below.first) else list.indexOf(visible.last().first) + 1
        return DropTarget(col, index)
    }

    private fun move(p: Offset) {
        val d = dragging ?: return
        dragging = d.copy(pointer = p, target = targetAt(p, d.text))
    }

    /** After the list scrolled under a still finger, rows moved: work out the target again. */
    fun refresh() { dragging?.let { move(it.pointer) } }

    /**
     * The gesture for the whole board. A short tap or a scroll stays with the rows and the list; only after a long
     * press does the board take over the finger (in the initial pass, before the list could scroll).
     */
    fun Modifier.boardGesture(onStart: () -> Unit, onDrop: (Dragging) -> Unit): Modifier = pointerInput(Unit) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val hit = rowAt(down.position)?.takeIf { enabled } ?: return@awaitEachGesture
            val early = withTimeoutOrNull(viewConfiguration.longPressTimeoutMillis) { endsEarly(down) }
            if (early != null) return@awaitEachGesture   // lifted, moved or taken by the list before the long press
            val (text, place) = hit
            dragging = Dragging(text, place.first, down.position, down.position - place.second.topLeft, place.second, null)
            move(down.position)
            onStart()
            var dropped = false
            while (true) {
                val ev = awaitPointerEvent(PointerEventPass.Initial)
                val ch = ev.changes.firstOrNull { it.id == down.id } ?: break
                ch.consume()
                if (!ch.pressed) { dropped = true; break }
                move(ch.position)
            }
            val d = dragging
            dragging = null
            if (dropped && d != null) onDrop(d)
        }
    }

    /** Waits until the finger lifts or moves away; true then (never returns otherwise, so a timeout means a long press). */
    private suspend fun AwaitPointerEventScope.endsEarly(down: PointerInputChange): Boolean {
        while (true) {
            val ev = awaitPointerEvent(PointerEventPass.Initial)
            val ch = ev.changes.firstOrNull { it.id == down.id } ?: return true
            if (!ch.pressed) return true
            if ((ch.position - down.position).getDistance() > viewConfiguration.touchSlop) return true
        }
    }

    /** Scroll speed at the top and bottom edge of the board while dragging (pixels per frame, 0 elsewhere). */
    fun edgeSpeed(height: Float, edge: Float): Float {
        val y = dragging?.pointer?.y ?: return 0f
        return when {
            y < edge -> -(edge - y) / edge * 24f
            y > height - edge -> (y - (height - edge)) / edge * 24f
            else -> 0f
        }
    }

}
