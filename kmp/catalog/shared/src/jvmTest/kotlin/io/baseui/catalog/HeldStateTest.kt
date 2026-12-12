package io.baseui.catalog

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.dp
import io.baseui.components.TextField
import io.baseui.theme.BaseLightColors
import io.baseui.theme.BaseTheme
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The catalog shows the Pressed, Active and Focus variants of the Figma file with [rememberHeld]. A source that emitted
 * its interaction only once lost it: the text field starts listening later, and its "Active" field looked like "Enabled".
 */
@OptIn(ExperimentalTestApi::class)
class HeldStateTest {
    @Test
    fun aHeldFocusGivesATextFieldItsActiveOutline() = runComposeUiTest {
        setContent {
            BaseTheme(darkTheme = false) {
                Box(Modifier.width(320.dp).padding(16.dp)) {
                    TextField("", {}, placeholder = "Where to?", contentDescription = "Destination", interactionSource = rememberHeld(Held.Focused))
                }
            }
        }
        waitForIdle()
        val field = onNode(hasSetTextAction()).captureToImage().toPixelMap()
        // The outline is 3 wide: the middle of the left edge is in it.
        assertEquals(BaseLightColors.borderSelected, field[2, field.height / 2].let { Color(it.red, it.green, it.blue) })
    }
}
