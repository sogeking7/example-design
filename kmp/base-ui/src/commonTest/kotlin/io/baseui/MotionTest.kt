package io.baseui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Search
import io.baseui.components.*
import io.baseui.theme.BaseTheme
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.launch

@OptIn(ExperimentalTestApi::class)
class MotionTest {
    @Test
    fun indeterminateBarPulsesFromTheCenter() {
        // Base's table: the opaque stop starts at the center and moves out to the sides.
        assertEquals(1f, pulseAlpha(0.5f, 0f))
        assertTrue(pulseAlpha(0.5f, 0.5f) > pulseAlpha(0.1f, 0.5f))
        assertEquals(1f, pulseAlpha(0f, 1f))
        assertTrue(pulseAlpha(0.5f, 1.5f) < pulseAlpha(0.1f, 1.5f))
        assertEquals(0f, pulseAlpha(1f, 2f))
    }

    @Test
    fun accordionStacksItemsAndCloses() = runComposeUiTest {
        var open by mutableStateOf(false)
        setContent {
            BaseTheme {
                Accordion("Title", open, { open = it }) {
                    Text("First")
                    Text("Second")
                }
            }
        }
        onNodeWithText("Title").performClick()
        waitForIdle()
        val first = onNodeWithText("First").assertIsDisplayed().getUnclippedBoundsInRoot()
        val second = onNodeWithText("Second").assertIsDisplayed().getUnclippedBoundsInRoot()
        assertEquals(first.bottom.value, second.top.value, 1f)
        onNodeWithText("Title").performClick()
        waitForIdle()
        onNodeWithText("First").assertDoesNotExist()
    }

    @Test
    fun dialogShakesAndReturns() = runComposeUiTest {
        var shakes by mutableIntStateOf(0)
        setContent { BaseTheme { Dialog(true, {}, "Code", "Confirm", { shakes++ }, shakeCount = shakes) } }
        waitForIdle()
        val rest = onNodeWithText("Code").fetchSemanticsNode().boundsInRoot.left
        mainClock.autoAdvance = false
        onNodeWithText("Confirm").performClick()
        mainClock.advanceTimeBy(60)
        assertNotEquals(rest, onNodeWithText("Code").fetchSemanticsNode().boundsInRoot.left)
        mainClock.autoAdvance = true
        waitForIdle()
        assertEquals(rest, onNodeWithText("Code").fetchSemanticsNode().boundsInRoot.left, 0.5f)
    }

    @Test
    fun snackbarStaysThreeSecondsForOneLine() = runComposeUiTest {
        val snackbars = SnackbarState()
        mainClock.autoAdvance = false
        setContent {
            BaseTheme {
                val scope = rememberCoroutineScope()
                Box(Modifier.fillMaxSize()) {
                    Button("Show", { scope.launch { snackbars.show("Saved") } })
                    SnackbarHost(snackbars)
                }
            }
        }
        onNodeWithText("Show").performClick()
        mainClock.advanceTimeBy(2800)
        onNodeWithText("Saved").assertExists()
        mainClock.advanceTimeBy(1200)
        onNodeWithText("Saved").assertDoesNotExist()
    }

    @Test
    fun toastFadesOutAndIsRemoved() = runComposeUiTest {
        val toasts = ToastState()
        setContent { BaseTheme { ToastHost(toasts) } }
        runOnIdle { toasts.show(ToastMessage("Hello", durationMillis = null)) }
        onNodeWithText("Hello").assertExists()
        runOnIdle { toasts.dismissAll() }
        waitForIdle()
        onNodeWithText("Hello").assertDoesNotExist()
    }

    @Test
    fun systemBannerTakesNoSpaceWhenHidden() = runComposeUiTest {
        var visible by mutableStateOf(true)
        setContent { BaseTheme { Box(Modifier.testTag("slot")) { SystemBanner("Offline", visible = visible) } } }
        onNodeWithText("Offline").assertIsDisplayed()
        runOnIdle { visible = false }
        waitForIdle()
        onNodeWithTag("slot").assertHeightIsEqualTo(0.dp)
    }

    @Test
    fun slidingButtonTapsOnTouchSuccessAndFailure() = runComposeUiTest {
        val felt = mutableListOf<HapticFeedbackType>()
        val recorder = object : HapticFeedback {
            override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
                felt += hapticFeedbackType
            }
        }
        var loading by mutableStateOf(false)
        var failed by mutableStateOf(false)
        setContent {
            CompositionLocalProvider(LocalHapticFeedback provides recorder) {
                BaseTheme {
                    SlidingButton(
                        text = "Pay",
                        onComplete = {
                            failed = false
                            loading = true
                        },
                        modifier = Modifier.width(300.dp).testTag("slider"),
                        loading = loading,
                        failed = failed,
                    )
                }
            }
        }
        fun slide() = onNodeWithTag("slider").performTouchInput {
            down(Offset(20f, centerY))
            // Uneven like a real finger: Compose skips moves that end at the same spot of a node that follows along.
            repeat(10) { moveBy(Offset(width / 10f + if (it % 2 == 0) 1f else -1f, 0f)) }
            up()
        }
        slide()
        waitForIdle()
        assertTrue(loading, "slid to the end")
        assertEquals(listOf(HapticFeedbackType.VirtualKey), felt)
        runOnIdle {
            failed = true
            loading = false
        }
        waitForIdle()
        assertEquals(listOf(HapticFeedbackType.VirtualKey, HapticFeedbackType.Reject), felt)
        felt.clear()
        slide()
        waitForIdle()
        runOnIdle { loading = false }
        waitForIdle()
        assertEquals(listOf(HapticFeedbackType.VirtualKey, HapticFeedbackType.Confirm), felt)
    }

    @Test
    fun sheetFadesInPlaceWithReducedMotion() = runComposeUiTest {
        mainClock.autoAdvance = false
        var open by mutableStateOf(false)
        setContent {
            BaseTheme(reducedMotion = true) {
                Sheet(open, {}, title = "Payment") { Box(Modifier.fillMaxWidth().height(200.dp).testTag("body")) }
            }
        }
        open = true
        mainClock.advanceTimeBy(64)
        val early = onNodeWithTag("body").fetchSemanticsNode().positionInRoot
        mainClock.advanceTimeBy(500)
        assertEquals(early, onNodeWithTag("body").fetchSemanticsNode().positionInRoot)
    }

    @Test
    fun aPressedTimedButtonIsEvenAtOnceAndStaysDarkAfterTheTap() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent {
            BaseTheme(darkTheme = false) {
                Box(Modifier.width(300.dp).testTag("timed")) { TimedButton("Go", 10_000, {}, Modifier.fillMaxWidth()) }
            }
        }
        mainClock.advanceTimeBy(5_000)
        // Red of the pixel in the middle of the height, at a part of the width: 0 is black, 0.2 black with 20% white.
        fun shade(part: Float) = onNodeWithTag("timed").captureToImage().toPixelMap().let { it[(it.width * part).toInt(), it.height / 2].red }
        assertEquals(0f, shade(0.05f), 0.02f)
        assertEquals(0.2f, shade(0.95f), 0.02f)
        onNodeWithTag("timed").performTouchInput { down(Offset(width * 0.95f, height / 2f)) }
        mainClock.advanceTimeByFrame()
        // Far from the finger too, in the first frame.
        assertEquals(0.2f, shade(0.05f), 0.02f)
        assertEquals(0.2f, shade(0.95f), 0.02f)
        onNodeWithTag("timed").performTouchInput { up() }
        mainClock.advanceTimeBy(100)
        assertEquals(0.2f, shade(0.05f), 0.02f)
        mainClock.advanceTimeBy(400)
        // Dark, not the light gray of a disabled button.
        assertEquals(0f, shade(0.05f), 0.02f)
        assertEquals(0f, shade(0.95f), 0.02f)
    }

    @Test
    fun thePressLayerCoversTheWholeElementAtOnce() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent {
            BaseTheme(darkTheme = false) {
                Box(Modifier.width(300.dp).testTag("button")) { Button("Go", {}, Modifier.fillMaxWidth(), kind = ButtonKind.Primary) }
            }
        }
        mainClock.advanceTimeByFrame()
        // Red of the pixel in the middle of the height, at a part of the width: 0 is black, 0.2 black with 20% white.
        fun shade(part: Float) = onNodeWithTag("button").captureToImage().toPixelMap().let { it[(it.width * part).toInt(), it.height / 2].red }
        assertEquals(0f, shade(0.05f), 0.02f)
        onNodeWithTag("button").performTouchInput { down(Offset(width * 0.95f, height / 2f)) }
        mainClock.advanceTimeByFrame()
        // Not a circle that grows from the finger: these tests draw as iOS does, with the highlight of UIKit.
        assertEquals(0.2f, shade(0.05f), 0.02f)
        assertEquals(0.2f, shade(0.95f), 0.02f)
        onNodeWithTag("button").performTouchInput { up() }
        mainClock.advanceTimeBy(300)
        assertEquals(0f, shade(0.05f), 0.02f)
    }

    @Test
    fun aPressedHeaderIconGetsLighterInTheDarkThemeAndDarkerInTheLightOne() {
        for (dark in listOf(false, true)) runComposeUiTest {
            mainClock.autoAdvance = false
            setContent {
                BaseTheme(darkTheme = dark) {
                    Box(Modifier.background(BaseTheme.colors.backgroundPrimary)) {
                        HeaderIcon(MaterialSymbols.Rounded.Search, "Search", {}, Modifier.testTag("icon"))
                    }
                }
            }
            mainClock.advanceTimeByFrame()
            // Inside the round highlight, away from the icon of 20 in the middle.
            fun red() = onNodeWithTag("icon").captureToImage().toPixelMap().let { it[it.width / 2, it.height / 2 - (15 * density.density).toInt()].red }
            val before = red()
            onNodeWithTag("icon").performTouchInput { down(center) }
            mainClock.advanceTimeByFrame()
            if (dark) assertTrue(red() > before + 0.1f, "White 20% on the dark header, not black") else assertTrue(red() < before - 0.05f)
        }
    }

    @Test
    fun aQuickTapOnALinkShowsThePressedColor() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent {
            BaseTheme(darkTheme = false) {
                Box(Modifier.background(Color.White).padding(4.dp).testTag("link")) { Link("Terms and conditions", {}) }
            }
        }
        mainClock.advanceTimeByFrame()
        // The darkest gray pixel is the color of the text: black, or contentSecondary while pressed.
        // Gray only: a press on a desktop also focuses the link, and its focus ring is blue.
        fun ink() = onNodeWithTag("link").captureToImage().toPixelMap().let { m ->
            (0 until m.width).minOf { x -> (0 until m.height).minOf { y -> m[x, y].let { if (abs(it.red - it.blue) < 0.03f) it.red else 1f } } }
        }
        assertEquals(0f, ink(), 0.02f)
        onNodeWithTag("link").performTouchInput { down(center) }
        mainClock.advanceTimeBy(50)
        onNodeWithTag("link").performTouchInput { up() }
        mainClock.advanceTimeByFrame()
        assertTrue(ink() > 0.2f, "A tap of 50 ms must show contentSecondary too")
        mainClock.advanceTimeBy(300)
        assertEquals(0f, ink(), 0.02f)
    }

    @Test
    fun aCheckboxAndARadioChangeAtOnce() = runComposeUiTest {
        mainClock.autoAdvance = false
        var on by mutableStateOf(false)
        setContent {
            BaseTheme(darkTheme = false) {
                Column(Modifier.background(Color.White)) {
                    Checkbox(on, { on = it }, Modifier.testTag("box"))
                    Radio(on, { on = true }, Modifier.testTag("radio"))
                }
            }
        }
        mainClock.advanceTimeByFrame()
        // Red of a pixel at an offset in dp from the center of the control: 0 is black, 1 white.
        fun red(tag: String, dx: Float, dy: Float) = onNodeWithTag(tag).captureToImage().toPixelMap().let {
            it[(it.width / 2f + dx * density.density).toInt(), (it.height / 2f + dy * density.density).toInt()].red
        }
        // Inside the box near a corner, away from the mark; between the dot and the ring of the radio.
        assertEquals(1f, red("box", -6f, -6f), 0.05f)
        assertEquals(1f, red("radio", 5f, 0f), 0.05f)
        on = true
        mainClock.advanceTimeByFrame()
        // Filled in the first frame: never an empty moment between the outline and the fill.
        assertEquals(0f, red("box", -6f, -6f), 0.05f)
        assertEquals(0f, red("radio", 5f, 0f), 0.05f)
        on = false
        mainClock.advanceTimeByFrame()
        // Empty in the first frame: never a black square without its mark.
        assertEquals(1f, red("box", -6f, -6f), 0.05f)
        assertEquals(1f, red("radio", 5f, 0f), 0.05f)
    }

    @Test
    fun anOnBrandButtonShowsItsPressInTheDarkTheme() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent {
            BaseTheme(darkTheme = true) {
                Box(Modifier.width(200.dp).testTag("brand")) { Button("Join", {}, Modifier.fillMaxWidth(), kind = ButtonKind.OnBrand) }
            }
        }
        mainClock.advanceTimeByFrame()
        // Red of a pixel near the start of the button, away from the label.
        fun red() = onNodeWithTag("brand").captureToImage().toPixelMap().let { it[it.width / 10, it.height / 2].red }
        assertEquals(1f, red(), 0.02f)
        onNodeWithTag("brand").performTouchInput { down(center) }
        mainClock.advanceTimeBy(300)
        // The fill stays white in the dark theme, so the press must darken it.
        assertEquals(0.92f, red(), 0.02f)
    }

    @Test
    fun theSnackbarButtonOfTheDarkThemeDarkensLikeOtherLightControls() = runComposeUiTest {
        mainClock.autoAdvance = false
        setContent { BaseTheme(darkTheme = true) { Snackbar("Trip saved", actionText = "Undo") } }
        mainClock.advanceTimeByFrame()
        // Red of a pixel near the start of the button, away from its label.
        fun red() = onNodeWithText("Undo").captureToImage().toPixelMap().let { it[it.width / 10, it.height / 2].red }
        val before = red()
        onNodeWithText("Undo").performTouchInput { down(center) }
        mainClock.advanceTimeBy(300)
        // The container is light in the dark theme: black 8%, not the 20% of the dark container of the light theme.
        assertEquals(0.92f, red() / before, 0.015f)
    }
}
