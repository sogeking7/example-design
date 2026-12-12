package io.baseui

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.roundedfilled.Favorite
import io.baseui.components.*
import io.baseui.theme.BaseLightColors
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/** The Figma variants of list item, section heading, tag and card that the library added later. */
@OptIn(ExperimentalTestApi::class)
class DisplayVariantsTest {
    /** Light theme, 1 dp is 1 pixel, placeholders stand still in `backgroundTertiary`. */
    private fun ComposeUiTest.show(width: Dp = 375.dp, content: @Composable () -> Unit) = setContent {
        CompositionLocalProvider(LocalDensity provides Density(1f)) {
            BaseTheme(darkTheme = false, reducedMotion = true) {
                Column { Box(Modifier.width(width).background(BaseTheme.colors.backgroundPrimary).testTag("it")) { content() } }
            }
        }
    }

    private fun ComposeUiTest.size(tag: String = "it") = onNodeWithTag(tag).fetchSemanticsNode().size.let { it.width to it.height }

    private fun ComposeUiTest.pixels() = onNodeWithTag("it").captureToImage().toPixelMap()

    private val block = BaseLightColors.backgroundTertiary
    private val white = BaseLightColors.backgroundPrimary

    // List item, State=Loading (Figma List / Core 19490:60)

    @Test
    fun aLoadingListItemHasTheHeightOfFigma() = runComposeUiTest {
        show {
            Column {
                ListItem("Home", Modifier.testTag("two"), description = "1455 Market St", loading = true)
                ListItem("Home", Modifier.testTag("one"), loading = true)
                ListItem("Home", Modifier.testTag("compact"), description = "1455 Market St", size = ListItemSize.Compact, loading = true)
            }
        }
        assertEquals(76, size("two").second)
        assertEquals(64, size("one").second)
        // Compact keeps the height of its two lines of text.
        assertEquals(56, size("compact").second)
    }

    @Test
    fun aLoadingListItemDrawsBlocksWhereFigmaDoes() = runComposeUiTest {
        show {
            ListItem(
                "Home",
                description = "1455 Market St",
                loading = true,
                leading = { Icon(MaterialSymbols.RoundedFilled.Favorite, null, size = 24.dp) },
                trailing = { ListItemTrailingText("$8.40", description = "2 items") },
            )
        }
        val map = pixels()
        // Artwork of 24 at (20, 26), label 80 x 16 at (64, 16), paragraph 100 x 16 at (64, 44).
        assertEquals(block, map[32, 38])
        assertEquals(white, map[18, 38])
        assertEquals(block, map[64 + 40, 24])
        assertEquals(white, map[64 + 84, 24])
        assertEquals(block, map[64 + 90, 52])
        // Trailing label 80 and paragraph 64, ending 16 from the edge.
        assertEquals(block, map[359 - 40, 24])
        assertEquals(white, map[359 - 84, 24])
        assertEquals(block, map[359 - 32, 52])
        assertEquals(white, map[359 - 68, 52])
        assertEquals(white, map[365, 24])
    }

    @Test
    fun aLoadingListItemHidesControlsAndSaysLoading() = runComposeUiTest {
        show {
            ListItem("Payment methods", loading = true, trailing = { ListItemChevron() }, onClick = {})
        }
        onAllNodesWithText("Payment methods").assertCountEquals(0)
        onNodeWithContentDescription("Loading").assertExists()
        assertEquals(0, onAllNodes(hasClickAction()).fetchSemanticsNodes().size)
        // The chevron sits in the column of 64 at the end: nothing is drawn there.
        assertEquals(white, pixels()[375 - 32, 32])
    }

    // Section heading, State=Loading (Figma List heading 19490:68)

    @Test
    fun aLoadingSectionHeadingDrawsFigmasBlocks() = runComposeUiTest {
        show {
            Column {
                SectionHeading("Saved places", Modifier.testTag("one"), loading = true)
                SectionHeading("This week", Modifier.testTag("two"), description = "Monday to Sunday", trailingText = "$214.50", trailingDescription = "12 trips", loading = true)
            }
        }
        assertEquals(64, size("one").second)
        val map = pixels()
        // Heading 152 x 24 at (16, 28).
        assertEquals(block, map[16 + 76, 28 + 12])
        assertEquals(white, map[16 + 156, 28 + 12])
        assertEquals(white, map[16 + 76, 26])
        // Second heading starts at 64: 16 above, heading block at 4 in its line of 32, sub heading 216 x 18 at 5 in its line of 28.
        val top = 64 + 16
        assertEquals(block, map[16 + 200, top + 32 + 5 + 9])
        assertEquals(white, map[16 + 220, top + 32 + 5 + 9])
        // Trailing label 64 x 18 ends level with the heading block, the paragraph 44 x 16 with the sub heading block.
        assertEquals(block, map[359 - 32, top + 28 - 9])
        assertEquals(white, map[359 - 32, top + 28 + 1])
        assertEquals(block, map[359 - 22, top + 32 + 23 - 8])
        assertEquals(white, map[359 - 48, top + 32 + 23 - 8])
    }

    @Test
    fun aLoadingSectionHeadingIsAHeadingWithoutItsButton() = runComposeUiTest {
        show {
            SectionHeading("Recent trips", loading = true, trailing = { Button("See all", {}, size = ButtonSize.Small, shape = ButtonShape.Rounded) })
        }
        onAllNodesWithText("See all").assertCountEquals(0)
        onAllNodesWithText("Recent trips").assertCountEquals(0)
        val node = onNodeWithContentDescription("Loading").fetchSemanticsNode()
        assertTrue(node.config.contains(SemanticsProperties.Heading))
        assertEquals(0, onAllNodes(hasClickAction()).fetchSemanticsNodes().size)
    }

    // Tag, State=Pressed (Figma Tag 21911:260997)

    @Test
    fun aTagShowsThePressOfItsInteractionSource() = runComposeUiTest {
        show {
            Column {
                Tag("Vegan", Modifier.testTag("calm"), onClick = {})
                Tag("Vegan", Modifier.testTag("pressed"), onClick = {}, interactionSource = HeldPress())
            }
        }
        waitForIdle()
        val calm = onNodeWithTag("calm").captureToImage().toPixelMap()
        val pressed = onNodeWithTag("pressed").captureToImage().toPixelMap()
        // A spot of the fill between the border and the label: 8% black lies on it.
        assertTrue(pressed[3, 12].red < calm[3, 12].red, "${calm[3, 12]} -> ${pressed[3, 12]}")
    }

    // Card / Artwork background (Figma Card 20615:358435)

    @Test
    fun artworkFillsTheWholeCardBehindItsContent() = runComposeUiTest {
        val art = Color(0xFF3F51B5)
        show(343.dp) {
            Card(
                Modifier.testTag("card"),
                bordered = false,
                shape = BaseRadius.large,
                contentColor = BaseTheme.colors.contentOnColor,
                background = { Box(Modifier.fillMaxSize().background(art)) },
            ) { CardHeader("Ride safely", description = "Share your trip") }
        }
        // The card keeps the height of its content: 16, heading 32, 12, paragraph 24, 16.
        assertEquals(100, size("card").second)
        val map = onNodeWithTag("card").captureToImage().toPixelMap()
        assertEquals(art, map[340, 50])
        assertEquals(art, map[171, 98])
        // Round corners: the corner itself is not painted.
        assertNotEquals(art, map[0, 0])
        onAllNodesWithText("Ride safely").assertCountEquals(1)
    }

    // Card element - Media item, Media=Video

    @Test
    fun aVideoHasAPlayButtonOf56InItsMiddle() = runComposeUiTest {
        show(376.dp) {
            Card(bottomPadding = false) {
                CardVideo(onPlay = {}, playLabel = "Play video") { Box(Modifier.fillMaxSize().background(Color.Gray)) }
            }
        }
        val button = onNodeWithContentDescription("Play video").fetchSemanticsNode()
        assertEquals(56, button.size.width)
        assertEquals(56, button.size.height)
        assertEquals(Offset((376 - 56) / 2f, (142 - 56) / 2f), button.boundsInRoot.topLeft)
        assertTrue(button.config.contains(SemanticsActions.OnClick))
        assertEquals(142, size().second)
    }

    @Test
    fun inATappableCardPlayIsAnActionOfTheCard() = runComposeUiTest {
        show {
            Card(onClick = {}) {
                CardVideo(onPlay = {}, playLabel = "Play video") { Box(Modifier.fillMaxSize()) }
                CardHeader("Bike lanes")
            }
        }
        onAllNodesWithContentDescription("Play video").assertCountEquals(0)
        val card = onNode(hasClickAction()).fetchSemanticsNode()
        val actions = card.config.getOrNull(SemanticsActions.CustomActions).orEmpty().map { it.label }
        assertEquals(listOf("Play video"), actions)
    }

    @Test
    fun aVideoThatTheCardPlaysOnlyShowsTheButton() = runComposeUiTest {
        show {
            Card(onClick = {}, bottomPadding = false) { CardVideo(size = CardMediaSize.Large) { Box(Modifier.fillMaxSize()) } }
        }
        assertEquals(216, size().second)
        assertEquals(1, onAllNodes(hasClickAction()).fetchSemanticsNodes().size)
        // The circle of the button is drawn in `backgroundSecondary`, the play icon on it in `contentPrimary`.
        assertEquals(BaseLightColors.backgroundSecondary, pixels()[187 - 24, 108])
    }

    // Card element - Media item, Media=Carousel

    @Test
    fun aCarouselShowsItemsOfTheWidthMinus48WithTheNextPeeking() = runComposeUiTest {
        show {
            CardCarousel(3, Modifier.testTag("carousel")) { Card(Modifier.testTag("item$it")) { Box(Modifier.height(84.dp)) } }
        }
        val first = onNodeWithTag("item0").fetchSemanticsNode().boundsInRoot
        val second = onNodeWithTag("item1").fetchSemanticsNode().boundsInRoot
        assertEquals(16f, first.left)
        assertEquals(16f, first.top)
        assertEquals(327f, first.width)
        assertEquals(first.right + 16f, second.left)
        // 16 above and below the cards, which are 84 + 16 high.
        assertEquals(100 + 32, size("carousel").second)
    }

    @Test
    fun aCarouselCardSaysItsPlace() = runComposeUiTest {
        show { CardCarousel(3) { Card(onClick = {}) { CardHeader("Trip ${it + 1}") } } }
        val places = onAllNodes(hasClickAction()).fetchSemanticsNodes().map { it.config.getOrNull(SemanticsProperties.StateDescription) }
        assertEquals("1 of 3", places.first())
    }

    @Test
    fun aCarouselWithPageControlHasNoPeek() = runComposeUiTest {
        show {
            CardCarousel(4, pageControl = true) { Card(Modifier.testTag("item$it")) { Box(Modifier.size(10.dp)) } }
        }
        assertEquals(343f, onNodeWithTag("item0").fetchSemanticsNode().boundsInRoot.width)
        // The next item starts at the edge of the screen: it does not peek in.
        onAllNodesWithTag("item1").fetchSemanticsNodes().forEach { assertTrue(it.boundsInRoot.left >= 375f, "${it.boundsInRoot}") }
        val dots = onNodeWithContentDescription("Page").fetchSemanticsNode()
        assertEquals("1 of 4", dots.config.getOrNull(SemanticsProperties.StateDescription))
    }

    /** An interaction source that stays pressed, as the catalog's `rememberHeld` does. */
    private class HeldPress : MutableInteractionSource {
        override val interactions: Flow<Interaction> = flow {
            emit(PressInteraction.Press(Offset.Zero))
            awaitCancellation()
        }

        override suspend fun emit(interaction: Interaction) {}

        override fun tryEmit(interaction: Interaction): Boolean = true
    }
}
