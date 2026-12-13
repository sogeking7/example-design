package io.baseui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.*
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import io.baseui.components.*
import io.baseui.theme.BaseTheme
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The overlay under every sheet, dialog and drawer: its handlers live longer than one composition, so they must always
 * call what the app passed last. And it must survive being opened and closed faster than it animates.
 */
@OptIn(ExperimentalTestApi::class)
class ModalHostTest {
    /** A tap at the top of the window, on the scrim above a short sheet. */
    private fun ComposeUiTest.tapScrim() {
        onAllNodes(isRoot()).onLast().performTouchInput { click(Offset(centerX, 10f)) }
        waitForIdle()
    }

    @Test
    fun aTapOnTheScrimCallsTheLatestDismissRequest() = runComposeUiTest {
        var first = 0
        var second = 0
        var useSecond by mutableStateOf(false)
        setContent {
            BaseTheme {
                Sheet(true, if (useSecond) ({ second++ }) else ({ first++ }), title = "Payment") {
                    Box(Modifier.fillMaxWidth().height(100.dp))
                }
            }
        }
        waitForIdle()
        useSecond = true
        waitForIdle()
        tapScrim()
        assertEquals(0, first)
        assertEquals(1, second)
    }

    @Test
    fun aTapOnTheScrimSurvivesANewDismissRequestDuringThePress() = runComposeUiTest {
        // Compose restarts a pointerInput whose lambda is a new instance. An app that passes a fresh lambda on each
        // recomposition, such as `{ vm.close(id) }`, must still get the tap that was in progress.
        var asked = 0
        var round by mutableStateOf(0)
        setContent {
            BaseTheme {
                val r = round
                Sheet(true, { asked += 1 + 0 * r }, title = "Payment") { Box(Modifier.fillMaxWidth().height(100.dp)) }
            }
        }
        waitForIdle()
        val window = onAllNodes(isRoot()).onLast()
        window.performTouchInput { down(Offset(centerX, 10f)) }
        round++
        waitForIdle()
        window.performTouchInput { up() }
        waitForIdle()
        assertEquals(1, asked)
    }

    @Test
    fun theScrimFollowsALaterDismissOnClickOutside() = runComposeUiTest {
        var asked = 0
        var outside by mutableStateOf(true)
        setContent { BaseTheme { Dialog(true, { asked++ }, "Cancel ride?", "Yes", {}, dismissOnClickOutside = outside) } }
        waitForIdle()
        outside = false
        waitForIdle()
        tapScrim()
        assertEquals(0, asked)
        outside = true
        waitForIdle()
        tapScrim()
        assertEquals(1, asked)
    }

    @Test
    fun openCloseOpenEndsOpenAndIdle() = runComposeUiTest {
        var open by mutableStateOf(false)
        setContent { BaseTheme { Dialog(open, { open = false }, "Cancel ride?", "Yes", {}) } }
        mainClock.autoAdvance = false
        open = true
        mainClock.advanceTimeBy(50)
        open = false
        mainClock.advanceTimeBy(30)
        open = true
        mainClock.autoAdvance = true
        waitForIdle()
        onNodeWithText("Cancel ride?").assertIsDisplayed()
    }

    @Test
    fun theContentGoesOnceTheExitEnds() = runComposeUiTest {
        var open by mutableStateOf(true)
        setContent { BaseTheme { Dialog(open, { open = false }, "Cancel ride?", "Yes", {}) } }
        waitForIdle()
        mainClock.autoAdvance = false
        open = false
        mainClock.advanceTimeByFrame()
        // During the exit the dialog is still there, fading out.
        onNodeWithText("Cancel ride?").assertExists()
        mainClock.autoAdvance = true
        waitForIdle()
        onNodeWithText("Cancel ride?").assertDoesNotExist()
    }

    @Test
    fun aSheetReopenedDuringItsExitComesBackToItsDetent() = runComposeUiTest {
        var open by mutableStateOf(true)
        setContent {
            BaseTheme {
                Sheet(open, { open = false }, title = "Payment") { Box(Modifier.fillMaxWidth().height(100.dp)) }
            }
        }
        waitForIdle()
        val top = onNodeWithText("Payment").fetchSemanticsNode().boundsInRoot.top
        mainClock.autoAdvance = false
        open = false
        mainClock.advanceTimeBy(150)
        open = true
        mainClock.autoAdvance = true
        waitForIdle()
        assertEquals(top, onNodeWithText("Payment").fetchSemanticsNode().boundsInRoot.top, 0.5f)
    }
}
