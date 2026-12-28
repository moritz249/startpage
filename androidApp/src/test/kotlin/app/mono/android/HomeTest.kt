package app.mono.android

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pinch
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
import mono.model.Column
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Home screen extras as in the web app: durations at the timer, calm view, task size, help, a new day. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w411dp-h891dp-xxhdpi")
class HomeTest {
    @get:Rule val compose = createComposeRule()

    private val ctx = ApplicationProvider.getApplicationContext<android.content.Context>()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
    private val settings = DeviceSettings(ctx).also { s -> s.update { Prefs(theme = ThemeChoice.LIGHT, timerOn = false, boardTip = true) } }
    private val clock = TestClock()
    private val model = testModel(scope, settings, clock)
    private val host = object : AppHost {
        override val messages = MutableSharedFlow<String>()
        override fun scanQr(onCode: (String) -> Unit) = Unit
        override fun copy(text: String) = Unit
        override val versionName = "2.0"
    }

    @After fun done() = scope.cancel()

    private fun str(id: Int, vararg a: Any) = ctx.getString(id, *a)
    private fun shot(name: String) = compose.onRoot().captureRoboImage("build/screenshots/$name.png")

    private fun seed(screen: Screen = Screen.FOCUS) {
        model.add("Write the proposal", Column.NOW)
        model.add("Answer Lena")
        compose.setContent { MonoRoot(model, host, screen) }
    }

    private fun menu(item: Int) {
        compose.onNodeWithContentDescription(str(R.string.options)).performClick()
        compose.onNodeWithText(str(item)).performClick()
    }

    /** The board is open if its section headers are there. */
    private fun boardOpen() = compose.onAllNodes(hasText(str(R.string.backlog))).fetchSemanticsNodes().isNotEmpty()

    @Test
    fun tappingTheTimeChangesTheDurations() {
        seed()
        settings.update { it.copy(timerOn = true) }
        compose.onNodeWithTag("timer").performTouchInput { longClick() }
        compose.onNodeWithText(str(R.string.t_edit_title)).performClick()
        compose.onNodeWithText("45").performClick()
        assertEquals(45, model.state.value.focusMin)
        compose.onNodeWithText("45:00").assertIsDisplayed()
        compose.onNodeWithContentDescription(str(R.string.break_minutes)).performTextReplacement("12")
        compose.onNodeWithContentDescription(str(R.string.break_minutes)).performImeAction()
        assertEquals(12, model.state.value.breakMin)
        compose.onNodeWithContentDescription(str(R.string.focus_minutes)).performTextReplacement("500")
        compose.onNodeWithContentDescription(str(R.string.focus_minutes)).performImeAction()
        assertEquals(240, model.state.value.focusMin, "capped like the web app")
        compose.onNodeWithText("4:00:00").assertIsDisplayed()
        shot("17-timer-durations")
    }

    @Test
    fun calmViewByHandSwallowsTheWakingTouch() {
        seed()
        menu(R.string.zen_title)
        compose.waitForIdle()
        shot("18-calm-view")
        // the first touch beside the task only brings everything back …
        compose.onNodeWithTag("tab-board").performClick()
        assertTrue(!boardOpen())
        // … the next one does what it says
        compose.onNodeWithTag("tab-board").performClick()
        assertTrue(boardOpen())
    }

    @Test
    fun aTapOnTheTaskInCalmViewDoesNotOpenRenaming() {
        seed()
        menu(R.string.zen_title)
        compose.onNodeWithText("Write the proposal").performClick()
        assertTrue(compose.onAllNodes(hasTestTag("taskName")).fetchSemanticsNodes().isEmpty(), "no task page")
        compose.onNodeWithTag("tab-board").performClick()   // wide awake again: this one works
        assertTrue(boardOpen())
    }

    @Test
    fun calmViewComesByItselfAfterHalfAMinuteOfFocus() {
        settings.update { it.copy(timerOn = true) }
        seed()
        model.start()
        compose.mainClock.autoAdvance = false
        compose.mainClock.advanceTimeBy(31_000)
        compose.onNodeWithTag("tab-board").performClick()
        compose.mainClock.advanceTimeBy(1_000)
        assertTrue(!boardOpen(), "the touch only woke the calm view")
        // turned off by a touch beside the task: not again during this focus
        compose.mainClock.advanceTimeBy(40_000)
        compose.onNodeWithTag("tab-board").performClick()
        compose.mainClock.advanceTimeBy(1_000)
        assertTrue(boardOpen())
    }

    @Test
    fun aaChangesTheTaskSize() {
        seed()
        menu(R.string.task_size)
        compose.onNodeWithContentDescription(str(R.string.larger)).performClick()
        assertEquals(110, settings.prefs.value.taskScale)
        compose.onNodeWithText("110 %").assertIsDisplayed()
        shot("19-task-size")
    }

    @Test
    fun twoFingersChangeTheTaskSize() {
        seed()
        compose.onRoot().performTouchInput {
            val c = center
            pinch(c - Offset(60f, 0f), c - Offset(300f, 0f), c + Offset(60f, 0f), c + Offset(300f, 0f), durationMillis = 400)
        }
        compose.waitForIdle()
        val v = settings.prefs.value.taskScale
        assertEquals(250, v, "spread wide: up to the largest size")
        compose.onNodeWithText(str(R.string.size_toast, v)).assertIsDisplayed()
    }

    @Test
    fun aNewDayOpensTheBoardForTidyingUp() {
        settings.update { it.copy(lastDay = "2026-01-01") }
        seed()
        compose.onNodeWithText(str(R.string.new_day)).assertIsDisplayed()
        assertTrue(boardOpen())
        assertTrue(settings.prefs.value.lastDay != "2026-01-01")
        shot("20-new-day")
    }

    @Test
    fun theFirstStartIsNoNewDay() {
        seed()
        assertTrue(!boardOpen())
        assertTrue(settings.prefs.value.lastDay != null)
    }

    @Test
    fun howItWorks() {
        seed(Screen.SETTINGS)
        compose.onNodeWithText(str(R.string.help)).performScrollTo().performClick()
        compose.onNodeWithText(str(R.string.flow_pick)).assertIsDisplayed()   // the way through Mono as a picture
        compose.onNodeWithText(str(R.string.help_timer)).performScrollTo().assertIsDisplayed()
        shot("21-help")
    }
}
