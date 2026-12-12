package io.baseui

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Search
import io.baseui.components.*
import io.baseui.theme.BaseLightColors
import io.baseui.theme.BaseTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The variants of the Figma frames "Navigation" (21154:261467), "Tabs" (21154:260809) and "Page control" (20615:424499). */
@OptIn(ExperimentalTestApi::class)
class NavigationVariantsTest {
    /** Shows [content] in the light theme, where 1 dp is 1 pixel, in a box called "it". */
    private fun ComposeUiTest.show(width: Dp? = null, content: @Composable () -> Unit) = setContent {
        CompositionLocalProvider(LocalDensity provides Density(1f)) {
            BaseTheme(darkTheme = false) {
                Column { Box((if (width == null) Modifier else Modifier.width(width)).testTag("it")) { content() } }
            }
        }
    }

    private fun ComposeUiTest.bounds(text: String) = onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    private fun ComposeUiTest.picture(): PixelMap = onNodeWithTag("it").captureToImage().toPixelMap()

    /** How many pixels between [from] and [to], in the middle 20 of the 48 high entry [row], are darker than mid gray. */
    private fun PixelMap.inkIn(row: Int, from: Int, to: Int): Int =
        (from until to).sumOf { x -> (row * 48 + 14 until row * 48 + 34).count { y -> this[x, y].let { it.alpha > 0.5f && it.red < 0.5f } } }

    /** The entry whose icon says [title]: as text on Apple platforms, else as a content description. */
    private fun ComposeUiTest.entry(title: String) = onNode(hasText(title) or hasContentDescription(title))

    private val icon = MaterialSymbols.Rounded.Search

    @Test
    fun aFirstLevelIconPutsTheTitleAt56() = runComposeUiTest {
        show(224.dp) {
            SideNavigation(
                listOf(
                    SideNavigationItem("trips", "Trips", icon = icon),
                    SideNavigationItem("plain", "Plain"),
                    SideNavigationItem("group", "Group", children = listOf(SideNavigationItem("child", "Child", icon = icon))),
                ),
                "trips",
                {},
            )
        }
        // Figma: icon 20 from the edge, 20 wide, then 16 to the text.
        assertEquals(56f, bounds("Trips").left)
        assertEquals(20f, bounds("Plain").left)
        assertEquals(56f, bounds("Child").left)
        val map = picture()
        assertTrue(map.inkIn(0, 20, 40) > 0, "The icon of a first-level entry is drawn")
        assertEquals(0, map.inkIn(0, 4, 20))
        // Base has no icon on deeper levels: the second level leaves it out.
        assertEquals(0, map.inkIn(3, 4, 52))
    }

    @Test
    fun aTrailingTextOrIconEnds16FromTheEdge() = runComposeUiTest {
        show(224.dp) {
            SideNavigation(
                listOf(
                    SideNavigationItem("inbox", "Inbox", trailingText = "2"),
                    SideNavigationItem("help", "Help", trailingIcon = icon),
                ),
                "inbox",
                {},
            )
        }
        assertEquals(208f, bounds("2").right)
        assertEquals(bounds("2").left - 16, bounds("Inbox").right)
        // 16 at the end, the 24 icon, 16 before it.
        assertEquals(168f, bounds("Help").right)
        val map = picture()
        assertTrue(map.inkIn(1, 184, 208) > 0, "The trailing icon is drawn")
        assertEquals(0, map.inkIn(1, 208, 224))
    }

    @Test
    fun aCollapsedNavigationShowsTheFirstLevelAsIcons() = runComposeUiTest {
        show {
            SideNavigation(
                listOf(
                    SideNavigationItem("home", "Home", icon = icon),
                    SideNavigationItem("trips", "Trips", icon = icon, children = listOf(SideNavigationItem("past", "Past trips"))),
                    SideNavigationItem("wallet", "Wallet", enabled = false, icon = icon),
                ),
                "past",
                {},
                collapsed = true,
            )
        }
        val size = onNodeWithTag("it").fetchSemanticsNode().size
        assertEquals(52 to 144, size.width to size.height)
        onNodeWithText("Past trips").assertDoesNotExist()
        // The entry that holds the selected one is marked, and the icon says the title.
        entry("Trips").assertIsSelected()
        entry("Home").assertIsNotSelected()
        val map = picture()
        assertEquals(BaseLightColors.borderSelected, map[1, 72])
        assertEquals(BaseLightColors.backgroundTertiary, map[48, 72])
        // The icon 18 from the start edge, 20 wide.
        assertEquals(0, map.inkIn(1, 4, 18))
        assertTrue(map.inkIn(1, 18, 38) > 0)
        assertEquals(0, map.inkIn(1, 38, 52))
    }

    @Test
    fun fourTabsWithIconsShareTheWidthWhenTheirLabelsFit() = runComposeUiTest {
        show(360.dp) { Tabs(listOf("A", "B", "C", "D").map { Tab(it, icon) }, 0, {}) }
        listOf("A", "B", "C", "D").forEachIndexed { index, label ->
            val tab = onNodeWithText(label).fetchSemanticsNode().boundsInRoot
            assertEquals(90f * index, tab.left)
            assertEquals(90f, tab.width)
        }
    }

    @Test
    fun aLabelThatDoesNotFitMakesEveryTabIntrinsic() = runComposeUiTest {
        // Base: "If the text of a single tab doesn't fit, the intrinsic-width tabs will be used instead."
        val labels = listOf("Breakfast", "Popular", "Desserts", "Drinks")
        show(375.dp) { Tabs(labels.map { Tab(it, icon) }, 0, {}) }
        val widths = labels.map { onNodeWithText(it).fetchSemanticsNode().size.width }
        assertTrue(widths.all { it > 375f / 4 }, "Each tab is as wide as its label: $widths")
        assertTrue(widths.distinct().size > 1, "Not equal shares: $widths")
    }

    @Test
    fun aHeldPressShowsAPillAroundTheDotsWithoutMovingThem() = runComposeUiTest {
        val source = MutableInteractionSource()
        show {
            Box(Modifier.background(Color.White).padding(horizontal = 12.dp, vertical = 4.dp)) {
                PageControl(5, 0, onPageChange = {}, label = "Photos", interactionSource = source)
            }
        }
        waitForIdle()
        // In the round end of the pill, left of the first dot.
        assertEquals(Color.White, picture()[4, 8])
        runOnIdle { source.tryEmit(PressInteraction.Press(Offset.Zero)) }
        waitForIdle()
        // Base: black 8% over the background, and over the dots, which would vanish under it otherwise.
        assertEquals(0.92f, picture()[4, 8].red, 0.01f)
        assertEquals(BaseLightColors.backgroundTertiary.red * 0.92f, picture()[32, 8].red, 0.01f)
        assertEquals(Color.White, picture()[1, 1])
        val dots = onNodeWithContentDescription("Photos").fetchSemanticsNode().size
        assertEquals(72 to 8, dots.width to dots.height)
    }
}
