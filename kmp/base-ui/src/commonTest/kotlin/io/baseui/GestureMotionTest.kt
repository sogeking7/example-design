package io.baseui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.navigationevent.DirectNavigationEventInput
import androidx.navigationevent.NavigationEvent
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import io.baseui.components.*
import io.baseui.foundation.gesture.closesOnRelease
import io.baseui.navigation.MotionNavHost
import io.baseui.navigation.MotionNavigationState
import io.baseui.navigation.rememberMotionNavigationState
import io.baseui.theme.BaseTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Release decisions, the drawer's gestures and the navigation host: interruption, reversal and the back swipe. */
@OptIn(ExperimentalTestApi::class)
class GestureMotionTest {
    private val input = DirectNavigationEventInput()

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

    @Test
    fun aReleaseCompletesPastAThirdOrByAFastFling() {
        // Telegram's rule: past a third of the way, or a fling of 3500 px/s that goes mostly toward the edge.
        assertTrue(closesOnRelease(moved = 10f, size = 400f, velocity = 3600f))
        assertFalse(closesOnRelease(moved = 10f, size = 400f, velocity = 3000f))
        assertFalse(closesOnRelease(moved = 10f, size = 400f, velocity = 3600f, crossVelocity = 5000f))
        assertTrue(closesOnRelease(moved = 134f, size = 400f, velocity = -2000f))
        assertFalse(closesOnRelease(moved = 132f, size = 400f, velocity = 0f))
        assertFalse(closesOnRelease(moved = 0f, size = 0f, velocity = 10_000f))
    }

    @Test
    fun aDrawerFlungTowardItsEdgeAsksToClose() = runComposeUiTest {
        var open by mutableStateOf(true)
        setBackContent { Drawer(open, { open = false }, closeLabel = null) { Text("Filters") } }
        onNodeWithText("Filters").performTouchInput { swipeRight(startX = centerX, endX = right + 400f, durationMillis = 80) }
        waitForIdle()
        assertFalse(open)
    }

    @Test
    fun aDrawerDraggedALittleComesBack() = runComposeUiTest {
        var asked = 0
        setBackContent { Drawer(true, { asked++ }, closeLabel = null) { Text("Filters") } }
        val left = onNodeWithText("Filters").fetchSemanticsNode().boundsInRoot.left
        onNodeWithText("Filters").performTouchInput {
            down(center)
            moveBy(androidx.compose.ui.geometry.Offset(30f, 0f), 400)
            up()
        }
        waitForIdle()
        assertEquals(0, asked)
        assertEquals(left, onNodeWithText("Filters").fetchSemanticsNode().boundsInRoot.left, 0.5f)
    }

    @Test
    fun aCancelledBackSwipeBringsTheDrawerBack() = runComposeUiTest {
        var asked = 0
        setBackContent { Drawer(true, { asked++ }, closeLabel = null) { Text("Filters") } }
        val left = onNodeWithText("Filters").fetchSemanticsNode().boundsInRoot.left
        swipe(0.3f, 0.6f)
        waitForIdle()
        assertTrue(onNodeWithText("Filters").fetchSemanticsNode().boundsInRoot.left > left + 1f)
        runOnIdle { input.backCancelled() }
        waitForIdle()
        assertEquals(left, onNodeWithText("Filters").fetchSemanticsNode().boundsInRoot.left, 0.5f)
        assertEquals(0, asked)
    }

    @Composable
    private fun Host(nav: MotionNavigationState<String>) {
        MotionNavHost(nav, Modifier.fillMaxSize()) { screen -> Box(Modifier.size(100.dp)) { Text(screen) } }
    }

    @Test
    fun pushAndPopEndAtRest() = runComposeUiTest {
        lateinit var nav: MotionNavigationState<String>
        setBackContent {
            nav = rememberMotionNavigationState("List")
            Host(nav)
        }
        runOnIdle { nav.push("Detail") }
        waitForIdle()
        assertNull(nav.transition)
        onNodeWithText("Detail").assertIsDisplayed()
        onNodeWithText("List").assertDoesNotExist()
        runOnIdle { assertTrue(nav.pop()) }
        waitForIdle()
        assertNull(nav.transition)
        onNodeWithText("List").assertIsDisplayed()
        runOnIdle { assertFalse(nav.pop()) }
    }

    @Test
    fun aPushOrPopWhileScreensMoveIsIgnored() = runComposeUiTest {
        // Telegram: a second tap during a transition opens nothing, and back waits for the move to end.
        lateinit var nav: MotionNavigationState<String>
        setBackContent {
            nav = rememberMotionNavigationState("List")
            Host(nav)
        }
        mainClock.autoAdvance = false
        runOnIdle { assertTrue(nav.push("Detail")) }
        mainClock.advanceTimeBy(48)
        runOnIdle {
            assertFalse(nav.push("Other"))
            assertFalse(nav.pop())
        }
        mainClock.autoAdvance = true
        waitForIdle()
        assertNull(nav.transition)
        assertEquals(listOf("List", "Detail"), nav.backStack)
        onNodeWithText("Detail").assertIsDisplayed()
    }

    @Test
    fun aBackSwipeFollowsTheFingerAndCanBeCancelled() = runComposeUiTest {
        lateinit var nav: MotionNavigationState<String>
        setBackContent {
            nav = rememberMotionNavigationState("List")
            Host(nav)
        }
        runOnIdle { nav.push("Detail") }
        waitForIdle()
        swipe(0.4f)
        waitForIdle()
        assertEquals(0.4f, nav.transitionProgress, 0.01f)
        assertEquals(listOf("List", "Detail"), nav.backStack)
        // Both screens show while the finger holds the move.
        onNodeWithText("List").assertExists()
        runOnIdle { input.backCancelled() }
        waitForIdle()
        assertNull(nav.transition)
        assertEquals("Detail", nav.current)
    }

    @Test
    fun aCompletedBackSwipePops() = runComposeUiTest {
        lateinit var nav: MotionNavigationState<String>
        setBackContent {
            nav = rememberMotionNavigationState("List")
            Host(nav)
        }
        runOnIdle { nav.push("Detail") }
        waitForIdle()
        swipe(0.5f)
        runOnIdle { input.backCompleted() }
        waitForIdle()
        assertNull(nav.transition)
        assertEquals(listOf("List"), nav.backStack)
        onNodeWithText("Detail").assertDoesNotExist()
    }
}
