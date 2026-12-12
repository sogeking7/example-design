package io.baseui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEvent
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.baseui.components.Sheet
import io.baseui.components.Text
import io.baseui.theme.BaseTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

/** The back gesture with its progress: the swipe of Android 14 and later, the edge swipe of iOS. */
@OptIn(ExperimentalTestApi::class)
class BackTest {
    private val input = DirectNavigationEventInput()

    /** Sets [content] and lets the test send back events the way the system does. */
    private fun ComposeUiTest.setBackContent(content: @Composable () -> Unit) = setContent {
        val dispatcher = checkNotNull(LocalNavigationEventDispatcherOwner.current).navigationEventDispatcher
        DisposableEffect(dispatcher) {
            dispatcher.addInput(input)
            onDispose { dispatcher.removeInput(input) }
        }
        BaseTheme { content() }
    }

    private fun ComposeUiTest.swipe(vararg progress: Float) = runOnIdle {
        input.backStarted(NavigationEvent(NavigationEvent.EDGE_LEFT, 0f))
        progress.forEach { input.backProgressed(NavigationEvent(NavigationEvent.EDGE_LEFT, it)) }
    }

    private fun ComposeUiTest.titleTop() = onNodeWithText("Payment").fetchSemanticsNode().boundsInRoot.top

    @Test
    fun theSheetFollowsTheBackSwipeAndReturnsWhenItIsCancelled() = runComposeUiTest {
        var asked = 0
        setBackContent {
            Sheet(true, { asked++ }, Modifier.testTag("sheet"), title = "Payment") { Box(Modifier.fillMaxWidth().height(200.dp)) }
        }
        val top = titleTop()
        val height = onNodeWithTag("sheet").fetchSemanticsNode().size.height
        swipe(0.25f, 0.5f)
        waitForIdle()
        assertEquals(top + height / 2f, titleTop(), 1f)
        runOnIdle { input.backCancelled() }
        waitForIdle()
        assertEquals(top, titleTop(), 0.5f)
        assertEquals(0, asked)
    }

    @Test
    fun aCompletedBackSwipeClosesTheSheet() = runComposeUiTest {
        var open by mutableStateOf(true)
        setBackContent { Sheet(open, { open = false }, title = "Payment") { Text("Card") } }
        swipe(0.3f)
        runOnIdle { input.backCompleted() }
        waitForIdle()
        assertFalse(open)
        onNodeWithText("Payment").assertDoesNotExist()
    }

    @Test
    fun theSheetComesBackWhenTheAppKeepsItOpenAfterABackSwipe() = runComposeUiTest {
        var asked = 0
        setBackContent { Sheet(true, { asked++ }, title = "Payment") { Text("Card") } }
        val top = titleTop()
        swipe(0.4f)
        runOnIdle { input.backCompleted() }
        waitForIdle()
        assertEquals(1, asked)
        // It waits a moment before it comes back, which waitForIdle does not cover.
        mainClock.advanceTimeBy(1000)
        waitForIdle()
        assertEquals(top, titleTop(), 0.5f)
    }

    @Test
    fun aBackWithoutSwipeClosesTheSheetAtOnce() = runComposeUiTest {
        var asked = 0
        setBackContent { Sheet(true, { asked++ }, title = "Payment") { Text("Card") } }
        runOnIdle { input.backCompleted() }
        // No frame has passed: the request came without waiting for an animation.
        assertEquals(1, asked)
    }

    @Test
    fun aSheetThatMustStayIgnoresTheBackGesture() = runComposeUiTest {
        var asked = 0
        setBackContent { Sheet(true, { asked++ }, title = "Payment", dismissible = false) { Text("Card") } }
        val top = titleTop()
        swipe(0.5f)
        waitForIdle()
        assertEquals(top, titleTop(), 0.5f)
        runOnIdle { input.backCompleted() }
        waitForIdle()
        assertEquals(0, asked)
    }

    @Test
    fun backGoesToTheScreenBehindASheetWithoutOverlay() = runComposeUiTest {
        var asked = 0
        var behind = 0
        setBackContent {
            NavigationBackHandler(rememberNavigationEventState(NavigationEventInfo.None), onBackCompleted = { behind++ })
            Box(Modifier.fillMaxSize()) { Sheet(true, { asked++ }, title = "Payment", modal = false) { Text("Card") } }
        }
        val top = titleTop()
        swipe(0.5f)
        waitForIdle()
        assertEquals(top, titleTop(), 0.5f)
        runOnIdle { input.backCompleted() }
        waitForIdle()
        assertEquals(0, asked)
        assertEquals(1, behind)
    }
}
