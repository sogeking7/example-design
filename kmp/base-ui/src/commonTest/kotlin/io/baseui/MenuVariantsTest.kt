package io.baseui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Home
import io.baseui.components.*
import io.baseui.foundation.isApplePlatform
import io.baseui.theme.BaseLightColors
import io.baseui.theme.BaseTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

/** The sizes and controls of Figma's "Menu" frame (21969:345087) and the sizes of its "Pagination" frame (21969:345086). */
@OptIn(ExperimentalTestApi::class)
class MenuVariantsTest {
    /** Shows [content] in the light theme, where 1 dp is 1 pixel. */
    private fun ComposeUiTest.show(width: Dp = 320.dp, content: @Composable () -> Unit) = setContent {
        CompositionLocalProvider(LocalDensity provides Density(1f)) {
            BaseTheme(darkTheme = false) { Column { Box(Modifier.width(width).testTag("it")) { content() } } }
        }
    }

    /** An open menu of [size] below a tiny anchor. */
    @Composable
    private fun OpenMenu(size: FieldSize, content: @Composable MenuScope.() -> Unit) {
        Menu(true, {}, { Box(Modifier.size(1.dp)) }, size = size, content = content)
    }

    private fun ComposeUiTest.height(tag: String) = onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().size.height

    private fun ComposeUiTest.textLeft(text: String, row: String = "row"): Float =
        onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot.left -
            onNodeWithTag(row).fetchSemanticsNode().boundsInRoot.left

    private fun Color.opaque() = if (alpha == 0f) Color.White else this

    @Test
    fun theMenuSizesFollowFigma() {
        // Figma: options 36, 48 and 56 with icons of 16, 20 and 24 (Small stays 48 high to touch), headers 36, 44 and 52,
        // paragraphs with 10, 12 and 16 below a line of 20, 20 and 24, dividers 20, 24 and 32.
        val expected = mapOf(
            FieldSize.Small to listOf(48, 16, 20, 36, 30, 20),
            FieldSize.Medium to listOf(48, 20, 24, 44, 32, 24),
            FieldSize.Large to listOf(56, 24, 28, 52, 40, 32),
        )
        expected.forEach { (size, values) ->
            runComposeUiTest {
                show {
                    OpenMenu(size) {
                        Item("Home", {}, Modifier.testTag("row"), leading = { Icon(MaterialSymbols.Rounded.Home, null, Modifier.testTag("icon")) })
                        Header("Saved", Modifier.testTag("header"))
                        Paragraph("Text", Modifier.testTag("paragraph"))
                        Divider(Modifier.testTag("divider"))
                    }
                }
                val text = onNodeWithText("Home", useUnmergedTree = true).fetchSemanticsNode().size.height
                assertEquals(values, listOf(height("row"), height("icon"), text, height("header"), height("paragraph"), height("divider")), "$size")
            }
        }
    }

    @Test
    fun theCheckboxOfAnOptionIsAsLargeAsAnIcon() {
        // Figma draws the checkbox control 16, 20 and 24 wide, with 16 to the text.
        val expected = mapOf(FieldSize.Small to 48f, FieldSize.Medium to 52f, FieldSize.Large to 56f)
        expected.forEach { (size, left) ->
            runComposeUiTest {
                show { OpenMenu(size) { Item("Wi-Fi", {}, Modifier.testTag("row"), checked = true) } }
                assertEquals(left, textLeft("Wi-Fi"), "$size")
                // The filled box of 24 reaches 38; the one of 16 ends at 31.
                val map = onNodeWithTag("row").captureToImage().toPixelMap()
                val ink = map[35, map.height / 2 - 7]
                if (size == FieldSize.Large) assertEquals(BaseLightColors.contentPrimary, ink) else assertNotEquals(BaseLightColors.contentPrimary, ink)
            }
        }
    }

    @Test
    fun aHalfCheckedOptionIsFilledAndReadAsMixed() = runComposeUiTest {
        show {
            OpenMenu(FieldSize.Large) {
                Item("All extras", {}, Modifier.testTag("row"), checked = false, indeterminate = true)
                Item("Wi-Fi", {}, Modifier.testTag("off"), checked = false)
            }
        }
        val config = onNodeWithTag("row").fetchSemanticsNode().config
        assertEquals(ToggleableState.Indeterminate, config.getOrNull(SemanticsProperties.ToggleableState))
        assertEquals(Role.Checkbox, config.getOrNull(SemanticsProperties.Role))
        // The box is filled around its dash; an unchecked box is only an outline.
        val half = onNodeWithTag("row").captureToImage().toPixelMap()
        assertEquals(BaseLightColors.contentPrimary, half[26, half.height / 2 - 7])
        val off = onNodeWithTag("off").captureToImage().toPixelMap()
        assertEquals(BaseLightColors.backgroundPrimary, off[26, off.height / 2 - 7].opaque())
    }

    @Test
    fun aSwitchOptionHasItsSwitchAtTheEnd() = runComposeUiTest {
        var on by mutableStateOf(true)
        show { OpenMenu(FieldSize.Large) { Item("Traffic", { on = !on }, Modifier.testTag("row"), checked = on, switch = true) } }
        val config = onNodeWithTag("row").fetchSemanticsNode().config
        assertEquals(Role.Switch, config.getOrNull(SemanticsProperties.Role))
        assertEquals(ToggleableState.On, config.getOrNull(SemanticsProperties.ToggleableState))
        // No checkbox at the start.
        assertEquals(16f, textLeft("Traffic"))
        // Scaled to Figma's box of 56, 16 from the end: the black knob of the thin switch at its end, or the black track of
        // the wide one of iOS (also the JVM on a Mac) before its knob.
        val map = onNodeWithTag("row").captureToImage().toPixelMap()
        val x = if (isApplePlatform) map.width - 16 - 40 else map.width - 16 - 12
        assertEquals(BaseLightColors.contentPrimary, map[x, map.height / 2])
        onNodeWithTag("row").performClick()
        waitForIdle()
        assertEquals(false, on)
        assertEquals(ToggleableState.Off, onNodeWithTag("row").fetchSemanticsNode().config.getOrNull(SemanticsProperties.ToggleableState))
    }

    @Test
    fun theGrabberMovesAnOption() = runComposeUiTest {
        var order by mutableStateOf(listOf("One", "Two", "Three"))
        val moves = mutableListOf<Pair<Int, Int>>()
        show {
            OpenMenu(FieldSize.Large) {
                DraggableItems(
                    order,
                    onMove = { from, to ->
                        moves += from to to
                        order = order.toMutableList().apply { add(to, removeAt(from)) }
                    },
                    key = { it },
                ) { Item(it, {}, Modifier.testTag(it)) }
            }
        }
        // Figma's Grabber layout: the handle of 24 first, 16 from the start and 16 before the text.
        assertEquals(56f, textLeft("One", row = "One"))
        // Screen readers move an option with its actions; the first one can only go down.
        val first = onNodeWithTag("One").fetchSemanticsNode().config[SemanticsActions.CustomActions]
        assertEquals(listOf("Move down"), first.map { it.label })
        assertEquals(listOf("Move up", "Move down"), onNodeWithTag("Two").fetchSemanticsNode().config[SemanticsActions.CustomActions].map { it.label })
        first.single().action()
        waitForIdle()
        assertEquals(listOf("Two", "One", "Three"), order)
        // A finger on the grabber drags "Two" down past half of "One".
        onNodeWithTag("Two").performTouchInput {
            down(Offset(24f, centerY))
            repeat(8) { moveBy(Offset(0f, 10f)) }
            up()
        }
        waitForIdle()
        assertEquals(listOf(0 to 1, 0 to 1), moves)
        assertEquals(listOf("One", "Two", "Three"), order)
    }

    @Test
    fun thePageNumbersFollowFigmasSizes() {
        // Figma: squares of 36 in cells of 48, squares of 48, squares of 56.
        val expected = mapOf(PaginationSize.Small to 48, PaginationSize.Medium to 48, PaginationSize.Large to 56)
        expected.forEach { (size, cell) ->
            runComposeUiTest {
                show(375.dp) { Pagination(2, 3, {}, size = size) }
                val node = onNodeWithContentDescription("Page 2").fetchSemanticsNode()
                assertEquals(cell, node.size.height, "$size")
                assertEquals(cell, node.size.width, "$size")
                // The current page fills its cell from the medium size on; the small one has 6 above and below.
                val map = onNodeWithTag("it").captureToImage().toPixelMap()
                val top = map[node.boundsInRoot.center.x.toInt(), node.boundsInRoot.top.toInt() + 2]
                if (size == PaginationSize.Small) assertNotEquals(BaseLightColors.backgroundInversePrimary, top) else assertEquals(BaseLightColors.backgroundInversePrimary, top)
            }
        }
    }

    @Test
    fun theOverflowPartsFollowFigmasSizes() {
        // Figma: select 36, 48 and 56 high; steps 48 (36 drawn), 48 and 56; the list has the options of a field of the size.
        val expected = mapOf(PaginationSize.Small to listOf(36, 48, 48), PaginationSize.Medium to listOf(48, 48, 48), PaginationSize.Large to listOf(56, 56, 56))
        expected.forEach { (size, values) ->
            runComposeUiTest {
                show(375.dp) { CompactPagination(1, 10, {}, size = size) }
                val select = onNodeWithContentDescription("Page 1").fetchSemanticsNode().size.height
                val next = onNodeWithContentDescription("Next page").fetchSemanticsNode().size.height
                onNodeWithContentDescription("Page 1").performClick()
                waitForIdle()
                val option = onNodeWithText("2").fetchSemanticsNode().size.height
                assertEquals(values, listOf(select, next, option), "$size")
            }
        }
    }
}
