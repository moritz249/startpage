package app.mono.android

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import app.mono.android.ui.AppHost
import app.mono.android.ui.MonoRoot
import app.mono.android.ui.Screen
import com.github.takahirom.roborazzi.captureRoboImage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import mono.Action
import mono.model.Column
import mono.model.TaskColor
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.assertEquals

/** Press, hold and drag on the board, with real touch events. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class BoardDragTest {
    @get:Rule val compose = createComposeRule()

    private val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private val settings = DeviceSettings(ctx).also { s -> s.update { Prefs(theme = ThemeChoice.LIGHT, timerOn = false, boardTip = true) } }
    private val model = testModel(scope, settings)
    private val host = object : AppHost {
        override val messages = MutableSharedFlow<String>()
        override fun scanQr(onCode: (String) -> Unit) = Unit
        override fun copy(text: String) = Unit
        override val versionName = "2.0"
    }

    @After fun done() = scope.cancel()

    private fun seed() {
        model.add("Write the proposal", Column.NOW)
        model.add("Answer Lena")
        model.add("Book tickets")
        model.dispatch(Action.Add("Learn Italian", Column.SOMEDAY))
        model.dispatch(Action.SetColor("Book tickets", TaskColor.BLUE))
        compose.setContent { MonoRoot(model, host, Screen.BOARD) }
    }

    private fun top(text: String) = compose.onNodeWithText(text).fetchSemanticsNode().boundsInRoot.top
    private fun bottom(text: String) = compose.onNodeWithText(text).fetchSemanticsNode().boundsInRoot.bottom

    /** Holds [text] past the long-press time, moves it in small steps to [toY] (root), optionally lets go. */
    private fun drag(text: String, toY: Float, release: Boolean = true) {
        val from = compose.onNodeWithText(text).fetchSemanticsNode().boundsInRoot
        compose.onNodeWithText(text).performTouchInput {
            down(center)
            advanceEventTime(viewConfiguration.longPressTimeoutMillis + 100)
            val dy = toY - from.center.y
            repeat(10) { moveBy(Offset(0f, dy / 10)) }
            if (release) up()
        }
        compose.waitForIdle()
    }

    @Test
    fun dragFromSomedayToTheTopOfNowMakesItTheFocus() {
        seed()
        drag("Learn Italian", top("Write the proposal") + 4)
        assertEquals(listOf("Learn Italian", "Write the proposal"), model.state.value.now)
        assertEquals(emptyList(), model.state.value.later)
    }

    @Test
    fun dragWithinNextReorders() {
        seed()
        drag("Book tickets", top("Answer Lena") + 4)
        assertEquals(listOf("Book tickets", "Answer Lena"), model.state.value.backlog)
        assertEquals(TaskColor.BLUE, model.state.value.colors["Book tickets"])
    }

    @Test
    fun aFullNowGivesUpItsLastTask() {
        seed()
        model.dispatch(Action.Move("Answer Lena", Column.NOW))
        model.dispatch(Action.Add("Call mum", Column.NOW))
        compose.waitForIdle()
        assertEquals(3, model.state.value.now.size)
        drag("Book tickets", top("Call mum") + 4)
        assertEquals(listOf("Book tickets", "Call mum", "Write the proposal"), model.state.value.now)
        assertEquals("Answer Lena", model.state.value.backlog.first())
        compose.onNodeWithText(ctx.getString(R.string.bumped, "Answer Lena")).assertIsDisplayed()
    }

    @Test
    fun aShortTapOpensTheTaskAndAShortSwipeDoesNotMove() {
        seed()
        compose.onNodeWithText("Answer Lena").performClick()
        compose.onNodeWithTag("taskName").assertIsDisplayed()
        compose.onNodeWithText(ctx.getString(R.string.cancel)).performClick()
        compose.waitForIdle()
        compose.onNodeWithContentDescription(ctx.getString(R.string.more_for, "Answer Lena")).performClick()
        compose.onNodeWithText(ctx.getString(R.string.make_focus)).performClick()
        compose.waitForIdle()
        assertEquals("Answer Lena", model.state.value.focus)
        val before = model.state.value
        // a quick swipe (no hold) scrolls the list instead of dragging a task
        compose.onNodeWithText("Learn Italian").performTouchInput { swipeUp() }
        compose.waitForIdle()
        assertEquals(before.now, model.state.value.now)
        assertEquals(before.later, model.state.value.later)
    }

    @Test
    fun droppingBelowTheLastRowOfASectionPutsItAtTheEnd() {
        seed()
        drag("Write the proposal", bottom("Book tickets") - 4)
        assertEquals(listOf("Answer Lena", "Book tickets", "Write the proposal"), model.state.value.backlog)
        assertEquals(emptyList(), model.state.value.now)
    }

    @Test
    fun whileDraggingTheTaskIsLiftedAndALineShowsWhereItLands() {
        seed()
        drag("Learn Italian", top("Answer Lena") + 6, release = false)
        compose.onRoot().captureRoboImage("build/screenshots/16-board-dragging.png")
        compose.onRoot().performTouchInput { up() }
        compose.waitForIdle()
        assertEquals(listOf("Learn Italian", "Answer Lena", "Book tickets"), model.state.value.backlog)
    }

    @Test
    fun holdingATaskAtTheBottomEdgeScrollsTheListAlong() {
        model.add("Focus task", Column.NOW)
        repeat(25) { model.dispatch(Action.Add("Someday $it", Column.SOMEDAY)) }
        compose.setContent { MonoRoot(model, host, Screen.BOARD) }
        compose.waitForIdle()
        val screen = compose.onRoot().fetchSemanticsNode().boundsInRoot
        compose.mainClock.autoAdvance = false
        compose.onNodeWithText("Focus task").performTouchInput {
            down(center)
            advanceEventTime(viewConfiguration.longPressTimeoutMillis + 100)
            repeat(10) { moveBy(Offset(0f, (screen.bottom - 30 - centerY - top) / 10)) }
        }
        compose.mainClock.advanceTimeBy(4_000)   // held at the edge: the list scrolls to the end
        compose.onRoot().performTouchInput { up() }
        compose.mainClock.autoAdvance = true
        compose.waitForIdle()
        assertEquals(Column.SOMEDAY, model.state.value.columnOf("Focus task"))
        assertEquals("Someday 24", model.state.value.later[model.state.value.later.indexOf("Focus task") - 1])
    }

    @Test
    fun clearNextEmptiesItAndUndoBringsItBack() {
        seed()
        compose.onNodeWithContentDescription(ctx.getString(R.string.options)).performClick()
        compose.onNodeWithText(ctx.getString(R.string.clear_next)).performClick()
        compose.waitForIdle()
        assertEquals(emptyList(), model.state.value.backlog)
        compose.onNodeWithText(ctx.getString(R.string.undo)).performClick()
        compose.waitForIdle()
        assertEquals(listOf("Answer Lena", "Book tickets"), model.state.value.backlog)
    }
}
