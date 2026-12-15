package io.baseui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import io.baseui.components.Segment
import io.baseui.components.SegmentedControl
import io.baseui.theme.BaseTheme
import kotlin.test.Test
import kotlin.test.assertEquals

/** The touch of the segmented control, which is that of Telegram's `FilledTabsView`. */
@OptIn(ExperimentalTestApi::class)
class SegmentedControlTest {
    private val picks = mutableListOf<Int>()

    /** Three segments of 100 in a track of 308, where 1 dp is 1 pixel. */
    private fun ComposeUiTest.show(middleEnabled: Boolean = true) = setContent {
        var selected by remember { mutableStateOf(0) }
        CompositionLocalProvider(LocalDensity provides Density(1f)) {
            BaseTheme(darkTheme = false) {
                Box(Modifier.width(308.dp)) {
                    SegmentedControl(
                        listOf(Segment("A"), Segment("B", enabled = middleEnabled), Segment("C")),
                        selected, { selected = it; picks += it }, Modifier.testTag("control"),
                    )
                }
            }
        }
    }

    @Test
    fun picksAsTheFingerLands() = runComposeUiTest {
        show()
        onNodeWithTag("control").performTouchInput { down(Offset(250f, 24f)) }
        waitForIdle()
        assertEquals(listOf(2), picks)
        onNodeWithTag("control").performTouchInput { up() }
        waitForIdle()
        assertEquals(listOf(2), picks, "The lift must not pick a second time")
    }

    @Test
    fun aSlidingFingerPicksEachSegmentItReaches() = runComposeUiTest {
        show()
        onNodeWithTag("control").performTouchInput {
            down(Offset(50f, 24f))
            moveTo(Offset(150f, 24f))
            moveTo(Offset(250f, 24f))
            up()
        }
        waitForIdle()
        assertEquals(listOf(0, 1, 2), picks)
    }

    @Test
    fun aFingerThatSetsOffDownPicksNothingMore() = runComposeUiTest {
        show()
        onNodeWithTag("control").performTouchInput {
            down(Offset(50f, 10f))
            moveTo(Offset(52f, 45f))
            moveTo(Offset(250f, 45f))
            up()
        }
        waitForIdle()
        assertEquals(listOf(0), picks)
    }

    @Test
    fun aDisabledSegmentIsPassedOver() = runComposeUiTest {
        show(middleEnabled = false)
        onNodeWithTag("control").performTouchInput {
            down(Offset(50f, 24f))
            moveTo(Offset(150f, 24f))
            moveTo(Offset(250f, 24f))
            up()
        }
        waitForIdle()
        assertEquals(listOf(0, 2), picks)
    }

    @Test
    fun screenReadersPickWithAClick() = runComposeUiTest {
        show()
        onNodeWithText("B").performSemanticsAction(SemanticsActions.OnClick)
        waitForIdle()
        assertEquals(listOf(1), picks)
    }
}
