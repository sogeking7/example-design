package io.baseui

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import io.baseui.components.SlidingButton
import io.baseui.theme.BaseTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The handle of a sliding button stopped halfway on a phone, sometimes. Two races caused it: the last step of a quick drag
 * stopped the slide back, and the steps of a new drag came before the drag had started and added up from the last one.
 */
@OptIn(ExperimentalTestApi::class)
class SlidingButtonTest {
    @Test
    fun aHandleLetGoQuicklyGoesBackToTheStart() = runComposeUiTest {
        var done by mutableIntStateOf(0)
        setContent { BaseTheme(darkTheme = false) { SlidingButton("Pay", { done++ }, Modifier.width(300.dp).testTag("slider")) } }
        repeat(5) { round ->
            slide(steps = 5)
            waitForIdle()
            val end = handleEnd()
            assertTrue(end in 54..58, "Round $round: the handle stopped at $end instead of 56")
        }
        assertEquals(0, done)
    }

    @Test
    fun aShortSlideAfterACompletedOneDoesNotComplete() = runComposeUiTest {
        var done by mutableIntStateOf(0)
        setContent {
            BaseTheme(darkTheme = false) {
                SlidingButton("Pay", { done++ }, Modifier.width(300.dp).testTag("slider"), slideBackAfterMillis = 300)
            }
        }
        slide(steps = 10)
        mainClock.advanceTimeBy(2_000)
        waitForIdle()
        assertEquals(1, done, "The first slide reached the end")
        repeat(3) { round ->
            slide(steps = 3)
            mainClock.advanceTimeBy(1_000)
            waitForIdle()
            assertEquals(1, done, "Round $round: a short slide counted as done")
            val end = handleEnd()
            assertTrue(end in 54..58, "Round $round: the handle stopped at $end instead of 56")
        }
    }

    /** Drags the handle to the right, [steps] tenths of the button, and lets go at once. */
    private fun ComposeUiTest.slide(steps: Int) = onNodeWithTag("slider").performTouchInput {
        down(Offset(20f, centerY))
        // Uneven like a real finger: Compose skips moves that end at the same spot of a node that follows along.
        repeat(steps) { moveBy(Offset(width / 10f + if (it % 2 == 0) 1f else -1f, 0f)) }
        up()
    }

    /** Where the black handle ends, in a row above its arrow. */
    private fun ComposeUiTest.handleEnd(): Int {
        val pixels = onNodeWithTag("slider").captureToImage().toPixelMap()
        var x = 20
        while (x < pixels.width && pixels[x, 10].red < 0.5f) x++
        return x
    }
}
