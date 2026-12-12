package io.baseui

import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import io.baseui.components.*
import io.baseui.theme.BaseLightColors
import io.baseui.theme.BaseTheme
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

/**
 * The Figma variants of the text inputs: Pressed, Focus, Active and Active - Typing held through an interaction source,
 * the Focus of a keyboard, and the read-only, loading and unmasked password field.
 */
@OptIn(ExperimentalTestApi::class)
class InputVariantsTest {
    /** Shows [content] in the light theme, where 1 dp is 1 pixel. Tests run in keyboard mode unless [touch]. */
    private fun ComposeUiTest.show(touch: Boolean = false, content: @Composable () -> Unit) = setContent {
        val mode = if (touch) TouchScreen else LocalInputModeManager.current
        CompositionLocalProvider(LocalDensity provides Density(1f), LocalInputModeManager provides mode) {
            BaseTheme(darkTheme = false) { Box(Modifier.width(343.dp)) { content() } }
        }
    }

    private fun ComposeUiTest.field(): PixelMap = onNode(hasSetTextAction()).captureToImage().toPixelMap()

    /** The outline at the middle of the start edge, and the fill a little inside the end edge. */
    private fun PixelMap.edge(): Color = this[1, height / 2].rgb()

    private fun PixelMap.inside(): Color = this[width - 8, 6].rgb()

    private fun Color.rgb() = Color(red, green, blue)

    @Test
    fun selectTakesAnInteractionSource() = runComposeUiTest {
        show {
            Column {
                Select(listOf("UberX"), null, {}, Modifier.testTag("pressed"), interactionSource = held(PressInteraction.Press(Offset(20f, 20f))))
                Select(listOf("UberX"), null, {}, Modifier.testTag("plain"))
                Select(listOf("UberX"), null, {}, Modifier.testTag("focused"), interactionSource = held(FocusInteraction.Focus()))
            }
        }
        waitForIdle()
        fun look(tag: String) = onNodeWithTag(tag).captureToImage().toPixelMap()
        // Pressed: black 8% over the gray fill.
        assertEquals(BaseLightColors.backgroundTertiary, look("plain").inside())
        assertNotEquals(BaseLightColors.backgroundTertiary, look("pressed").inside())
        // Focus with a keyboard: the blue ring on the gray fill.
        assertEquals(BaseLightColors.borderAccent, look("focused").edge())
        assertEquals(BaseLightColors.backgroundTertiary, look("focused").inside())
    }

    @Test
    fun searchAndPasswordFieldsTakeAnInteractionSource() = runComposeUiTest {
        show {
            Column {
                SearchField("", {}, Modifier.testTag("search"), interactionSource = held(FocusInteraction.Focus()))
                PasswordField("", {}, Modifier.testTag("password"), label = "Password", interactionSource = held(FocusInteraction.Focus()))
            }
        }
        waitForIdle()
        // A held focus is "Active": the focus says nothing about a keyboard.
        val search = onNodeWithTag("search").captureToImage().toPixelMap()
        assertEquals(BaseLightColors.borderSelected, search.edge())
        assertEquals(BaseLightColors.backgroundPrimary, search[search.width / 2, 4].rgb())
        val password = onNode(hasSetTextAction() and hasAncestorTag("password")).captureToImage().toPixelMap()
        assertEquals(BaseLightColors.borderSelected, password.edge())
    }

    @Test
    fun pinCodeTakesAnInteractionSource() = runComposeUiTest {
        show { PinCode("", {}, interactionSource = held(FocusInteraction.Focus())) }
        waitForIdle()
        val slots = field()
        assertEquals(BaseLightColors.borderSelected, slots[1, slots.height / 2].rgb())
        assertEquals(BaseLightColors.backgroundPrimary, slots[6, 6].rgb())
        assertEquals(BaseLightColors.backgroundTertiary, slots[52 + 6, 6].rgb())
    }

    @Test
    fun passwordFieldCanBeReadOnlyOrLoading() = runComposeUiTest {
        show {
            Column {
                PasswordField("secret", {}, Modifier.testTag("fixed"), label = "Fixed", readOnly = true)
                PasswordField("secret", {}, label = "Checked", loading = true)
            }
        }
        waitForIdle()
        // The container of the field carries its spoken name.
        val fixed = onNode(hasContentDescription("Fixed, Editing disabled"), useUnmergedTree = true).captureToImage().toPixelMap()
        assertEquals(BaseLightColors.borderOpaque, fixed.edge())
        assertEquals(BaseLightColors.backgroundPrimary, fixed[fixed.width / 2, 4].rgb())
        onNode(hasContentDescription("Checked, Loading"), useUnmergedTree = true).assertExists()
        // The eye stays in a read-only field: revealing changes nothing that people send.
        assertEquals(2, onAllNodesWithText("Show password").fetchSemanticsNodes().size)
    }

    @Test
    fun passwordFieldShowsItsTextInTheDefaultBehavior() = runComposeUiTest {
        var masked by mutableStateOf(false)
        show {
            Column {
                PasswordField("secret", {}, label = "Shown", masked = masked, onMaskedChange = { masked = it })
                PasswordField("secret", {}, label = "Own")
            }
        }
        // Base's "Default": the text as typed, and the button hides it.
        fun texts() = onAllNodes(hasSetTextAction()).fetchSemanticsNodes().map { it.config[SemanticsProperties.EditableText].text }
        assertEquals(listOf("secret", "●●●●●●"), texts())
        onNodeWithText("Hide password").performClick()
        waitForIdle()
        assertEquals(true, masked)
        assertEquals(listOf("●●●●●●", "●●●●●●"), texts())
        assertEquals(2, onAllNodesWithText("Show password").fetchSemanticsNodes().size)
    }

    @Test
    fun aKeyboardFocusShowsTheFocusLookUntilPeopleType() = runComposeUiTest {
        var text by mutableStateOf("")
        show { TextField(text, { text = it }, label = "Name", placeholder = "Your name") }
        onNode(hasSetTextAction()).requestFocus()
        waitForIdle()
        // Base's "Focus": blue outline on the gray of an enabled field.
        assertEquals(BaseLightColors.borderAccent, field().edge())
        assertEquals(BaseLightColors.backgroundTertiary, field().inside())
        onNode(hasSetTextAction()).performTextInput("Ada")
        waitForIdle()
        // "Active - Typing".
        assertEquals(BaseLightColors.borderSelected, field().edge())
        assertEquals(BaseLightColors.backgroundPrimary, field().inside())
    }

    @Test
    fun aTouchGivesTheActiveLookAlsoWithAKeyboard() = runComposeUiTest {
        show { TextField("", {}, label = "Name", placeholder = "Your name") }
        onNode(hasSetTextAction()).performClick()
        waitForIdle()
        assertEquals(BaseLightColors.borderSelected, field().edge())
    }

    @Test
    fun focusOnATouchScreenIsActive() = runComposeUiTest {
        show(touch = true) { TextField("", {}, label = "Name", placeholder = "Your name") }
        onNode(hasSetTextAction()).requestFocus()
        waitForIdle()
        assertEquals(BaseLightColors.borderSelected, field().edge())
        assertEquals(BaseLightColors.backgroundPrimary, field().inside())
    }

    @Test
    fun anErrorKeepsItsOutlineUnderAKeyboardFocus() = runComposeUiTest {
        show { TextField("221B", {}, label = "Street", hint = "Add the street name", status = FieldStatus.Error) }
        onNode(hasSetTextAction()).requestFocus()
        waitForIdle()
        assertEquals(BaseLightColors.borderNegative, field().edge())
    }

    @Test
    fun aKeyboardFocusRingsTheNextSlotOfAPinCode() = runComposeUiTest {
        var code by mutableStateOf("1")
        show { PinCode(code, { code = it }) }
        onNode(hasSetTextAction()).requestFocus()
        waitForIdle()
        val slots = field()
        val second = 52
        assertEquals(BaseLightColors.borderAccent, slots[second + 1, slots.height / 2].rgb())
        assertEquals(BaseLightColors.backgroundTertiary, slots[second + 6, 6].rgb())
        onNode(hasSetTextAction()).performTextInput("2")
        waitForIdle()
        val third = 104
        assertEquals(BaseLightColors.borderSelected, field()[third + 1, slots.height / 2].rgb())
    }
}

private fun hasAncestorTag(tag: String) = androidx.compose.ui.test.hasAnyAncestor(androidx.compose.ui.test.hasTestTag(tag))

/** Phones are in touch mode. Tests on a computer are in keyboard mode. */
private object TouchScreen : InputModeManager {
    override val inputMode: InputMode = InputMode.Touch
    override fun requestInputMode(inputMode: InputMode): Boolean = false
}

/** A source that gives each listener [interaction] first, as `rememberHeld` of the catalog does. */
private fun held(interaction: Interaction): MutableInteractionSource = object : MutableInteractionSource {
    private val live = MutableSharedFlow<Interaction>(extraBufferCapacity = 16, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    override val interactions: Flow<Interaction> = flow {
        emit(interaction)
        emitAll(live)
    }

    override suspend fun emit(interaction: Interaction) = live.emit(interaction)
    override fun tryEmit(interaction: Interaction): Boolean = live.tryEmit(interaction)
}
