package io.baseui

import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.baseui.components.*
import io.baseui.theme.BaseLightColors
import io.baseui.theme.BaseTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/** The variants of the Figma file that the buttons, the dialog and the progress steps gained. */
@OptIn(ExperimentalTestApi::class)
class ActionVariantsTest {
    /** Shows [content] in the light theme, where 1 dp is 1 pixel, in a box called "it". */
    private fun ComposeUiTest.show(width: Dp? = null, content: @Composable () -> Unit) = setContent {
        CompositionLocalProvider(LocalDensity provides Density(1f)) {
            BaseTheme(darkTheme = false) {
                Column { Box((if (width == null) Modifier else Modifier.width(width)).testTag("it")) { content() } }
            }
        }
    }

    private fun ComposeUiTest.pixel(x: Int, y: Int, tag: String = "it"): Color =
        onNodeWithTag(tag).captureToImage().toPixelMap()[x, y]

    private fun ComposeUiTest.height(tag: String = "it") = onNodeWithTag(tag).fetchSemanticsNode().size.height

    private fun ComposeUiTest.bounds(text: String) = onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    /** Holds a press for every listener, as the catalog's `rememberHeld` does. */
    private class HeldPress : MutableInteractionSource {
        private val live = MutableSharedFlow<Interaction>(extraBufferCapacity = 16)
        override val interactions: Flow<Interaction> = flow {
            emit(PressInteraction.Press(Offset.Zero))
            emitAll(live)
        }
        override suspend fun emit(interaction: Interaction) = live.emit(interaction)
        override fun tryEmit(interaction: Interaction): Boolean = live.tryEmit(interaction)
    }

    // Figma "Button" 21911:260996, Shape=Square, Layout=Label only: "01" in a square of 48 with corners of 8.
    @Test
    fun aTextIconButtonCanBeASquare() = runComposeUiTest {
        show {
            Column {
                Box(Modifier.testTag("square")) { IconButton("01", "Seat 1", {}, shape = ButtonShape.Rectangular) }
                Box(Modifier.testTag("circle")) { IconButton("01", "Seat 2", {}) }
            }
        }
        // Inside the corner of 8 of a square, outside a circle of 48.
        assertEquals(BaseLightColors.backgroundSecondary, pixel(3, 3, "square"))
        assertNotEquals(BaseLightColors.backgroundSecondary, pixel(3, 3, "circle"))
        assertEquals(BaseLightColors.backgroundSecondary, pixel(24, 3, "circle"))
        assertEquals(48, height("square"))
    }

    // Figma "Button" 21911:260996, Layout=Icon only, State=Loading, in squares and circles.
    @Test
    fun aTextIconButtonLoadsLikeTheIconOne() = runComposeUiTest {
        var taps = 0
        show { IconButton("01", "Seat 1", { taps++ }, shape = ButtonShape.Rectangular, loading = true) }
        // No text in the middle, only the spinner ring of 20 around it. Before the click: on a desktop the mouse adds a
        // hover layer.
        val map = onNodeWithTag("it").captureToImage().toPixelMap()
        for (x in 20..28) for (y in 20..28) assertEquals(BaseLightColors.backgroundSecondary, map[x, y], "($x, $y)")
        val button = onNodeWithContentDescription("Seat 1")
        button.assert(SemanticsMatcher.expectValue(SemanticsProperties.StateDescription, "Loading"))
        button.performClick()
        assertEquals(0, taps)
    }

    // Figma "Timed button" States=Pressed: the whole button has the 20% layer.
    @Test
    fun aTimedButtonShowsAHeldPress() = runComposeUiTest {
        mainClock.autoAdvance = false
        show(300.dp) { TimedButton("Go", 10_000, {}, Modifier.fillMaxWidth(), interactionSource = HeldPress()) }
        mainClock.advanceTimeBy(5_000)
        // Red of the start, where the time has passed: black without a press, black with 20% white while pressed.
        assertEquals(0.2f, pixel(15, 28).red, 0.02f)
        assertEquals(0.2f, pixel(285, 28).red, 0.02f)
    }

    // Figma "Sliding button" State=Complete 21149:271031: the handle color fills the button, the label is white.
    @Test
    fun aSlidingButtonRestsCompleted() = runComposeUiTest {
        mainClock.autoAdvance = false
        var completed by mutableStateOf(true)
        var calls = 0
        val felt = mutableListOf<HapticFeedbackType>()
        val recorder = object : HapticFeedback {
            override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
                felt += hapticFeedbackType
            }
        }
        show(300.dp) {
            CompositionLocalProvider(LocalHapticFeedback provides recorder) {
                SlidingButton("Paid", { calls++ }, Modifier.testTag("slider"), completed = completed)
            }
        }
        mainClock.advanceTimeByFrame()
        // Filled from the first frame on, without a slide.
        assertEquals(BaseLightColors.backgroundInversePrimary, pixel(200, 4))
        assertEquals(BaseLightColors.backgroundInversePrimary, pixel(290, 4))
        val node = onNodeWithTag("slider").fetchSemanticsNode().config
        assertTrue(SemanticsProperties.Disabled in node, "a completed button takes no more slides")
        assertTrue(SemanticsActions.OnClick !in node)
        assertEquals(0, calls)
        assertEquals(emptyList(), felt)
        // Let go: the handle slides back to the start.
        completed = false
        mainClock.advanceTimeBy(1_000)
        assertEquals(BaseLightColors.backgroundSecondary, pixel(200, 4))
        assertEquals(emptyList(), felt)
        assertEquals(0, calls)
    }

    // Figma "Group 14" 21955:276832, Dialog Layout=Artwork trailing: the artwork beside the paragraph, at the top, 16 apart.
    @Test
    fun aDialogCanHaveItsArtworkTrailing() = runComposeUiTest {
        setContent {
            BaseTheme {
                Dialog(
                    true, {}, "Keep your phone nearby", "Got it", {},
                    description = "Your driver may call when they arrive.",
                    artwork = { Box(Modifier.fillMaxSize().testTag("art")) },
                    artworkSize = 72.dp,
                    artworkPlacement = DialogArtwork.Trailing,
                )
            }
        }
        waitForIdle()
        val art = onNodeWithTag("art", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val title = bounds("Keep your phone nearby")
        val text = bounds("Your driver may call when they arrive.")
        val density = onNodeWithTag("art", useUnmergedTree = true).fetchSemanticsNode().layoutInfo.density.density
        assertEquals(72f * density, art.width, 0.5f)
        // Below the title, level with the first line of the paragraph, at the end.
        assertTrue(art.top >= title.bottom, "below the title")
        assertEquals(text.top, art.top, 0.5f)
        assertTrue(art.left >= text.right + 16f * density - 0.5f, "beside the paragraph")
    }

    // Figma "Progress - Listed" 21149:276750, Size=Compact: rows of 44, and 48 with a chevron.
    @Test
    fun compactStepsAreLower() = runComposeUiTest {
        val steps = listOf(ProgressStep("Harbor"), ProgressStep("City Hall"), ProgressStep("Park"))
        show(375.dp) {
            Column {
                Box(Modifier.testTag("compact")) { ProgressSteps(steps, 1, size = ProgressStepsSize.Compact) }
                Box(Modifier.testTag("tappable")) { ProgressSteps(steps, 1, size = ProgressStepsSize.Compact, onStepClick = {}) }
                Box(Modifier.testTag("standard")) { ProgressSteps(steps, 1) }
            }
        }
        assertEquals(3 * 44, height("compact"))
        // A row that takes taps keeps the touch target of 48.
        assertEquals(3 * 48, height("tappable"))
        assertEquals(3 * 64, height("standard"))
    }
}
