package io.baseui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.baseui.components.FieldGroup
import io.baseui.components.FieldSize
import io.baseui.components.FieldStatus
import io.baseui.components.Select
import io.baseui.components.StepperField
import io.baseui.components.TextField
import io.baseui.theme.BaseLightColors
import io.baseui.theme.BaseTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The stepper field and the field group of Uber's Figma file ("Input - Stepper" 21154:265591, "Input - Field group" 21154:265593). */
@OptIn(ExperimentalTestApi::class)
class FieldVariantsTest {
    /** Shows [content] in the light theme, where 1 dp is 1 pixel, [width] wide. */
    private fun ComposeUiTest.show(width: Dp = 343.dp, direction: LayoutDirection = LayoutDirection.Ltr, content: @Composable () -> Unit) =
        setContent {
            CompositionLocalProvider(LocalDensity provides Density(1f), LocalLayoutDirection provides direction) {
                BaseTheme(darkTheme = false) { Column(Modifier.width(width)) { content() } }
            }
        }

    private fun ComposeUiTest.height(tag: String) = onNodeWithTag(tag).fetchSemanticsNode().size.height

    private fun ComposeUiTest.bounds(description: String): Rect = onNodeWithContentDescription(description).fetchSemanticsNode().boundsInRoot

    @Test
    fun aStepperFieldHasTheHeightsOfAField() = runComposeUiTest {
        show {
            FieldSize.entries.forEach { StepperField("4", {}, Modifier.testTag("bare ${it.name}"), size = it) }
            FieldSize.entries.forEach { StepperField("4", {}, Modifier.testTag("full ${it.name}"), label = "Guests", hint = "Up to 8", size = it) }
        }
        assertEquals(listOf(36, 48, 56), FieldSize.entries.map { height("bare ${it.name}") })
        // Figma 21154:265603, 21154:265615, 21154:265628: label, 8, field, 8, hint.
        assertEquals(listOf(88, 104, 116), FieldSize.entries.map { height("full ${it.name}") })
    }

    @Test
    fun theButtonsOfAStepperFieldSitInAGrayBlockAtItsEnd() = runComposeUiTest {
        // Read only: the field turns white, so that the gray block shows.
        show { StepperField("4", {}, Modifier.testTag("it"), readOnly = true) }
        // Figma 21154:265615: a block of 36 x 40, 8 from the end and 4 from the top. Each button takes 48 x 24 for touch.
        val up = bounds("Increase")
        val down = bounds("Decrease")
        assertEquals(Rect(293f, 0f, 341f, 24f), up)
        assertEquals(Rect(293f, 24f, 341f, 48f), down)
        val map = onNodeWithTag("it").captureToImage().toPixelMap()
        assertEquals(BaseLightColors.backgroundTertiary, map[301, 24])
        assertEquals(BaseLightColors.backgroundTertiary, map[333, 24])
        assertEquals(BaseLightColors.backgroundTertiary, map[317, 6])
        assertEquals(BaseLightColors.backgroundPrimary, map[297, 24])
        assertEquals(BaseLightColors.backgroundPrimary, map[337, 24])
        // Above and below the block, inside the outline of 3.
        assertEquals(BaseLightColors.backgroundPrimary, map[317, 3])
        assertEquals(BaseLightColors.backgroundPrimary, map[317, 44])
    }

    @Test
    fun theBlockFollowsTheSizeOfTheField() = runComposeUiTest {
        show {
            StepperField("4", {}, Modifier.testTag("Small"), size = FieldSize.Small, increaseLabel = "Small up")
            StepperField("4", {}, Modifier.testTag("Large"), size = FieldSize.Large, increaseLabel = "Large up")
        }
        // The library's own: a block of the icon and 8 on each side, two icons high. Small 32 x 32, Large 40 x 48.
        val small = bounds("Small up")
        assertEquals(Rect(295f, 0f, 343f, 18f), small)
        val large = bounds("Large up")
        assertEquals(Rect(291f, 36f, 339f, 64f), large)
    }

    @Test
    fun theButtonsOfAStepperFieldMoveToTheLeftInRightToLeftLayouts() = runComposeUiTest {
        show(direction = LayoutDirection.Rtl) { StepperField("4", {}) }
        assertEquals(2f, bounds("Increase").left)
        assertEquals(50f, bounds("Decrease").right)
    }

    @Test
    fun theButtonsStepInsideTheRangeAndTurnOffAtItsEnds() = runComposeUiTest {
        var value by mutableStateOf("3")
        show { StepperField(value, { value = it }, label = "Guests", range = 1..4) }
        val up = onNodeWithContentDescription("Increase")
        val down = onNodeWithContentDescription("Decrease")
        assertEquals(Role.Button, up.fetchSemanticsNode().config[SemanticsProperties.Role])
        up.performClick()
        assertEquals("4", value)
        up.assertIsNotEnabled()
        down.assertIsEnabled().performClick()
        assertEquals("3", value)
        value = ""
        waitForIdle()
        // An empty field counts as 0, then the value goes into the range.
        up.performClick()
        assertEquals("1", value)
        down.assertIsNotEnabled()
    }

    @Test
    fun aStepperFieldKeepsDigitsUpToTheLengthOfItsRange() = runComposeUiTest {
        var value by mutableStateOf("")
        var range by mutableStateOf(0..99)
        show { StepperField(value, { value = it }, label = "Guests", range = range) }
        val field = onNode(hasSetTextAction())
        field.performTextInput("-1a2")
        assertEquals("12", value)
        field.performTextInput("3")
        assertEquals("12", value)
        value = ""
        range = -10..10
        waitForIdle()
        field.performTextInput("-7")
        assertEquals("-7", value)
    }

    @Test
    fun arrowKeysStepAFocusedStepperField() = runComposeUiTest {
        var value by mutableStateOf("5")
        show { StepperField(value, { value = it }, label = "Guests", step = 2) }
        val field = onNode(hasSetTextAction())
        field.performClick()
        field.performKeyInput { pressKey(Key.DirectionUp) }
        assertEquals("7", value)
        field.performKeyInput { pressKey(Key.DirectionDown) }
        field.performKeyInput { pressKey(Key.DirectionDown) }
        assertEquals("3", value)
    }

    @Test
    fun aReadOnlyOrDisabledStepperFieldTurnsItsButtonsOff() = runComposeUiTest {
        show {
            StepperField("4", {}, readOnly = true, increaseLabel = "Up 1", decreaseLabel = "Down 1")
            StepperField("4", {}, enabled = false, increaseLabel = "Up 2", decreaseLabel = "Down 2")
        }
        listOf("Up 1", "Down 1", "Up 2", "Down 2").forEach { onNodeWithContentDescription(it).assertIsNotEnabled() }
    }

    @Test
    fun aStepperFieldSaysItsNameHintAndError() = runComposeUiTest {
        show { StepperField("0", {}, label = "Guests", hint = "Add at least 1 guest", status = FieldStatus.Error) }
        val field = onNode(hasSetTextAction()).fetchSemanticsNode().config
        assertEquals("0", field[SemanticsProperties.EditableText].text)
        assertTrue("Guests" in field[SemanticsProperties.ContentDescription].joinToString())
        assertEquals("Add at least 1 guest", field[SemanticsProperties.Error])
    }

    @Test
    fun aFieldGroupHasTheHeightsOfAFieldWithLabelAndHint() = runComposeUiTest {
        show {
            FieldSize.entries.forEach { size ->
                FieldGroup("Name", Modifier.testTag(size.name), hint = "As on your ID", size = size) {
                    TextField("Ada", {}, Modifier.weight(1f), size = size, contentDescription = "First name")
                    TextField("Lovelace", {}, Modifier.weight(1f), size = size, contentDescription = "Last name")
                }
            }
        }
        // Figma 21154:265600, 21154:265601, 21154:265602.
        assertEquals(listOf(88, 104, 116), FieldSize.entries.map { height(it.name) })
    }

    @Test
    fun theFieldsOfAGroupStand8Apart() = runComposeUiTest {
        show {
            FieldGroup("Name", hint = "As on your ID") {
                Select(listOf("Mr.", "Ms."), "Mr.", {}, Modifier.weight(1f).testTag("title"))
                TextField("Ada", {}, Modifier.weight(2f).testTag("name"), contentDescription = "Full name")
            }
        }
        val title = onNodeWithTag("title", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        val name = onNodeWithTag("name", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        // Figma 21154:265601: label 20, 8, fields 48 side by side 8 apart, 8, hint.
        assertEquals(28f, title.top)
        assertEquals(28f, name.top)
        assertEquals(8f, name.left - title.right)
        assertEquals(343f, name.right)
        assertEquals(48f, title.height)
        assertEquals(48f, name.height)
    }

    @Test
    fun aFieldGroupSaysItsLabelAndGivesItsHintToTheFields() = runComposeUiTest {
        show {
            FieldGroup("Name", hint = "Fill in both", status = FieldStatus.Error) {
                TextField("", {}, Modifier.weight(1f), status = FieldStatus.Error, contentDescription = "First name")
            }
        }
        onNodeWithText("Name").assertExists()
        val field = onNode(hasSetTextAction()).fetchSemanticsNode().config
        assertTrue("First name" in field[SemanticsProperties.ContentDescription].joinToString())
        assertEquals("Fill in both", field[SemanticsProperties.Error])
    }
}
