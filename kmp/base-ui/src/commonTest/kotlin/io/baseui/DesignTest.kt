package io.baseui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.baseui.components.*
import io.baseui.theme.BaseLightColors
import io.baseui.theme.BaseTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Sizes and colors from the Figma file of Base ("Base Gallery"), where the website gives none.
 * A test that fails here means that a component no longer looks like the design.
 */
@OptIn(ExperimentalTestApi::class)
class DesignTest {
    /** Shows [content] in the light theme, where 1 dp is 1 pixel, in a box called "it". */
    private fun ComposeUiTest.show(width: Dp? = null, content: @Composable () -> Unit) = setContent {
        CompositionLocalProvider(LocalDensity provides Density(1f)) {
            BaseTheme(darkTheme = false) {
                Column { Box((if (width == null) Modifier else Modifier.width(width)).testTag("it")) { content() } }
            }
        }
    }

    private fun ComposeUiTest.size(tag: String = "it") = onNodeWithTag(tag).fetchSemanticsNode().size.let { it.width to it.height }

    private fun ComposeUiTest.pixel(x: Int, y: Int): Color = onNodeWithTag("it").captureToImage().toPixelMap()[x, y]

    @Test
    fun shortButtonsKeepTheirSmallestWidth() = runComposeUiTest {
        show {
            Column {
                ButtonSize.entries.forEach { Button("1", {}, Modifier.testTag(it.name), size = it) }
                Button("A longer label", {}, Modifier.testTag("long"), size = ButtonSize.Small)
            }
        }
        assertEquals(listOf(52, 60, 72, 80), ButtonSize.entries.map { size(it.name).first })
        assertEquals(true, size("long").first > 60)
    }

    @Test
    fun theAccessoryOfADockReachesTheEdges() = runComposeUiTest {
        show(375.dp) {
            ButtonDock(topAccessory = { ListItem("Visa", Modifier.testTag("row")) }) {
                Button("Pay", {}, Modifier.testTag("button"), size = ButtonSize.Large)
            }
        }
        val row = onNodeWithTag("row").fetchSemanticsNode().boundsInRoot
        val button = onNodeWithTag("button").fetchSemanticsNode().boundsInRoot
        assertEquals(0f, row.top)
        assertEquals(0f, row.left)
        assertEquals(375f, row.right)
        assertEquals(row.bottom, button.top)
        assertEquals(16f, button.left)
        assertEquals(size().second, button.bottom.toInt() + 16)
    }

    @Test
    fun theLabelOfASlidingButtonIsCentered() = runComposeUiTest {
        show(343.dp) {
            Column {
                SlidingButton("Slide", {}, Modifier.testTag("on"))
                SlidingButton("Slide", {}, Modifier.testTag("off"), enabled = false)
            }
        }
        val map = onNodeWithTag("it").captureToImage().toPixelMap()
        fun center(top: Int, from: Int): Float {
            val base = map[from, top + 4]
            val ink = (from until 340).filter { x -> (top + 14 until top + 42).any { map[x, it] != base } }
            return (ink.first() + ink.last()) / 2f
        }
        assertEquals(199.5f, center(0, 60), 1.5f)
        assertEquals(171.5f, center(56, 60), 1.5f)
        assertEquals(BaseLightColors.backgroundSecondary, map[300, 4])
    }

    private fun ComposeUiTest.bounds(text: String) = onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    private fun ComposeUiTest.tag(tag: String) = onNodeWithTag(tag, useUnmergedTree = true).fetchSemanticsNode().boundsInRoot

    @Test
    fun fieldsHaveTheirHeights() = runComposeUiTest {
        show(343.dp) {
            Column {
                FieldSize.entries.forEach { TextField("a", {}, Modifier.testTag("field ${it.name}"), size = it) }
                FieldSize.entries.forEach { PinCode("", {}, Modifier.testTag("pin ${it.name}"), length = 4, size = it) }
                FieldSize.entries.forEach { TextArea("", {}, Modifier.testTag("area ${it.name}"), size = it) }
            }
        }
        val heights = listOf(36, 48, 56)
        assertEquals(heights, FieldSize.entries.map { size("field ${it.name}").second })
        assertEquals(heights, FieldSize.entries.map { size("pin ${it.name}").second })
        assertEquals(listOf(72, 80, 88), FieldSize.entries.map { size("area ${it.name}").second })
    }

    @Test
    fun aMenuHasNoSpaceOfItsOwn() = runComposeUiTest {
        show(320.dp) {
            Box {
                MenuPopup(true, {}, matchAnchorWidth = false) {
                    Item("One", {}, Modifier.testTag("one"))
                    Item("Two", {}, Modifier.testTag("two"), description = "More")
                }
            }
        }
        assertEquals(56, size("one").second)
        assertEquals(76, size("two").second)
    }

    @Test
    fun aRowLinesUpTheTextAtItsEnd() = runComposeUiTest {
        show(375.dp) {
            Column {
                ListItem("Label", Modifier.testTag("row"), trailing = { ListItemTrailingText("$12", description = "Today") })
                ListItem("Below", description = "Text", trailing = { ListItemTrailingText("$13", chevron = true) })
            }
        }
        assertEquals(bounds("Label").top, bounds("$12").top)
        assertEquals(4f, bounds("Today").top - bounds("$12").bottom)
        assertEquals(68, size("row").second)
        assertEquals(68f + 34f, bounds("$13").center.y)
    }

    @Test
    fun aTileCentersItsLabelToTheSwitch() = runComposeUiTest {
        show(163.dp) {
            Tile("Title", {}, leading = { Text("Label") }, trailing = { Box(Modifier.size(52.dp, 32.dp).testTag("switch")) })
        }
        assertEquals(16f, tag("switch").top)
        assertEquals(163f - 16f, tag("switch").right)
        assertEquals(tag("switch").center.y, bounds("Label").center.y)
        assertEquals(64f, bounds("Title").top)
    }

    @Test
    fun aDisabledTileHasAThinBorder() = runComposeUiTest {
        show(163.dp) { Tile("Title", {}, selected = true, enabled = false) }
        assertEquals(BaseLightColors.borderStateDisabled, pixel(80, 1))
        assertEquals(BaseLightColors.backgroundPrimary, pixel(80, 2))
    }

    @Test
    fun aButtonDoesNotMoveASectionHeading() = runComposeUiTest {
        show(375.dp) {
            Column {
                Box(Modifier.testTag("plain")) { SectionHeading("Plain") }
                Box(Modifier.testTag("button")) {
                    SectionHeading("Button", trailing = { Button("All", {}, Modifier.testTag("all"), size = ButtonSize.Small) })
                }
            }
        }
        assertEquals(64, size("plain").second)
        assertEquals(64, size("button").second)
        assertEquals(64f + 24f, bounds("Button").top)
        assertEquals(bounds("Button").center.y, tag("all").center.y)
    }

    @Test
    fun rowsToDragLookLikeListItems() = runComposeUiTest {
        show(375.dp) {
            DraggableList(listOf("One", "Two"), { _, _ -> }, { it }, leading = { Box(Modifier.size(24.dp).testTag("art $it")) })
        }
        assertEquals(128, size().second)
        assertEquals(20f, tag("art One").left)
        assertEquals(64f, bounds("One").left)
        assertEquals(BaseLightColors.borderOpaque, pixel(70, 63))
        assertEquals(BaseLightColors.backgroundPrimary, pixel(60, 63))
        assertEquals(BaseLightColors.borderOpaque, pixel(370, 63))
    }

    @Test
    fun tagsKeepTheirWidths() = runComposeUiTest {
        show {
            Column {
                TagSize.entries.forEach { Tag("Tag", Modifier.testTag(it.name), size = it) }
                TagSize.entries.forEach { Tag("Tag", Modifier.testTag("x ${it.name}"), size = it, onDismiss = {}) }
            }
        }
        // The cross adds the gap and the space of an icon.
        assertEquals(listOf(16, 20, 24, 32), TagSize.entries.map { size("x ${it.name}").first - size(it.name).first })
    }

    @Test
    fun stepsWithTwoLinesAreAsHighAsListItems() = runComposeUiTest {
        show(375.dp) {
            ProgressSteps(listOf(ProgressStep("First", description = "Text", trailing = { Box(Modifier.size(24.dp).testTag("icon")) }), ProgressStep("Last")), 1)
        }
        assertEquals(68 + 64, size().second)
        assertEquals(375f - 32f, tag("icon").center.x)
        assertEquals(64f, bounds("First").left)
    }

    @Test
    fun aLoadingMessageCardKeepsItsHeight() = runComposeUiTest {
        show(343.dp) {
            Column {
                MessageCard("Title", onClick = {}, modifier = Modifier.testTag("loading"), description = "Text", buttonText = "Go", loading = true)
            }
        }
        assertEquals(152, size("loading").second)
    }

    @Test
    fun aSelectThatIsReadOnlyStaysClosed() = runComposeUiTest {
        show(343.dp) {
            Column {
                Select(listOf("One", "Two"), "One", {}, Modifier.testTag("fixed"), readOnly = true)
                Select(listOf("One", "Two"), null, {}, Modifier.testTag("free"), size = FieldSize.Large, loading = true)
            }
        }
        assertEquals(BaseLightColors.borderOpaque, pixel(170, 1))
        onNodeWithTag("fixed").performClick()
        onNodeWithText("Two", useUnmergedTree = true).assertDoesNotExist()
        onNodeWithTag("free").performClick()
        // The list is as wide as the field, touches it, and its rows are as high as the field.
        val row = onNodeWithText("Two").fetchSemanticsNode()
        assertEquals(343 to 56, row.size.let { it.width to it.height })
    }

    @Test
    fun theCountryIsAsHighAsTheNumber() = runComposeUiTest {
        show(343.dp) {
            PhoneNumberField("701", {}, Countries.find("KZ")!!, {}, size = FieldSize.Medium, countryLeading = { Box(Modifier.size(20.dp, 60.dp)) })
        }
        assertEquals(343 to 48, size())
        // 16, flag 20, 16, "+7", 16, arrow 20, 16, then the gap of 8 and the next field.
        val code = bounds("+7")
        assertEquals(52f, code.left)
        assertEquals(24f, code.center.y)
        val end = code.right.toInt() + 52
        assertEquals(BaseLightColors.backgroundTertiary, pixel(end - 1, 24))
        assertEquals(BaseLightColors.backgroundPrimary, pixel(end + 4, 24).let { if (it.alpha == 0f) Color.White else it })
        assertEquals(BaseLightColors.backgroundTertiary, pixel(end + 9, 24))
    }

    @Test
    fun theListOfPagesHangsFromItsSelect() = runComposeUiTest {
        show(375.dp) { CompactPagination(1, 10, {}) }
        onNodeWithContentDescription("Page 1").performClick()
        waitForIdle()
        val select = onNodeWithContentDescription("Page 1").fetchSemanticsNode().boundsInWindow
        val first = onNodeWithText("1").fetchSemanticsNode().boundsInWindow
        assertEquals(select.left, first.left)
        assertEquals(select.right, first.right)
        assertEquals(select.bottom, first.top)
        assertEquals(48f, first.height)
        // Base's pagination picture: the current page is filled gray, not outlined. At the top the list's corner of 12 clips it.
        val map = onNodeWithText("1").captureToImage().toPixelMap()
        assertEquals(pickedGray, map[4, 5])
        assertEquals(pickedGray, map[30, 1])
    }

    /** EBEBEB, the fill of the picked option in Base's pagination picture: white with the black 8% of the pressed overlay. */
    private val pickedGray = Color(0xFFEBEBEB)

    @Test
    fun aSelectFillsItsPickedOptionGray() = runComposeUiTest {
        // The list of a select is not a Menu. Base's pagination picture fills the picked option gray; only the Menu page outlines it.
        show(320.dp) { Select(listOf("UberX", "Comfort", "Black"), "Comfort", {}, label = "Ride") }
        onNodeWithContentDescription("Ride", substring = true).performClick()
        waitForIdle()
        val picked = onAllNodesWithText("Comfort").onLast().captureToImage().toPixelMap()
        assertEquals(pickedGray, picked[1, 1])
        assertEquals(pickedGray, picked[picked.width / 2, picked.height - 2])
        val other = onNodeWithText("Black").captureToImage().toPixelMap()
        assertEquals(BaseLightColors.backgroundPrimary, other[1, 1].let { if (it.alpha == 0f) Color.White else it })
    }

    @Test
    fun aPickedOptionInTheMiddleHasSquareCorners() = runComposeUiTest {
        show(320.dp) {
            Box {
                MenuPopup(true, {}, matchAnchorWidth = false) {
                    Item("One", {})
                    Item("Two", {}, selected = true)
                    Item("Three", {})
                }
            }
        }
        val map = onNodeWithText("Two").captureToImage().toPixelMap()
        assertEquals(BaseLightColors.borderSelected, map[1, 1])
        assertEquals(BaseLightColors.backgroundPrimary, map[4, 5].let { if (it.alpha == 0f) Color.White else it })
    }

    @Test
    fun tagsInAMultiSelectFitTheField() = runComposeUiTest {
        // Base's pictures: Large tags in a field of 56 and XSmall ones in a field of 36, 8 above and below.
        show(343.dp) {
            Column {
                MultiSelect(listOf("Ride", "Eats"), setOf("Ride"), {}, Modifier.testTag("large"), size = FieldSize.Large)
                MultiSelect(listOf("Ride", "Eats"), setOf("Ride"), {}, Modifier.testTag("small"), size = FieldSize.Small)
            }
        }
        assertEquals(56, size("large").second)
        assertEquals(36, size("small").second)
    }

    @Test
    fun theLabelOfASwitchComesFirst() = runComposeUiTest {
        // Base's pictures put the text first and the switch at the end of the row.
        show(300.dp) { Switch(true, {}, label = "Share", style = SwitchStyle.Ios) }
        val label = onNodeWithText("Share", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        assertEquals(0f, label.left)
        assertEquals(300, size().first)
        assertTrue(label.right <= 300f - 52f - 16f)
    }
}
