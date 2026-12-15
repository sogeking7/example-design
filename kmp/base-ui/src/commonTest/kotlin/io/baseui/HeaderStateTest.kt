package io.baseui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.v2.runComposeUiTest
import io.baseui.components.ListItem
import io.baseui.components.NavigationHeader
import io.baseui.components.NavigationHeaderState
import io.baseui.components.rememberNavigationHeaderState
import io.baseui.theme.BaseTheme
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class HeaderStateTest {
    /** The list came back scrolled and the header with its large title (the owner's recording, 2026-12-15). */
    @Test
    fun aCollapsedHeaderIsStillCollapsedAfterGoingBack() = runComposeUiTest {
        var first by mutableStateOf(true)
        lateinit var header: NavigationHeaderState
        setContent {
            BaseTheme {
                val screens = rememberSaveableStateHolder()
                screens.SaveableStateProvider(first) {
                    if (first) {
                        header = rememberNavigationHeaderState()
                        Column(Modifier.fillMaxSize().nestedScroll(header.connection)) {
                            NavigationHeader("Settings", state = header)
                            LazyColumn(Modifier.testTag("list")) { items(50) { ListItem("Row $it") } }
                        }
                    }
                }
            }
        }
        onNodeWithTag("list").performTouchInput { swipeUp() }
        waitForIdle()
        assertEquals(1f, header.collapsedFraction)
        val left = header
        first = false
        waitForIdle()
        first = true
        waitForIdle()
        assertEquals(false, left === header)
        assertEquals(1f, header.collapsedFraction)
    }

    /** A page shorter than the screen collapsed its header (the owner, 2026-12-15). */
    @Test
    fun aHeaderStaysOpenOverContentThatFits() = runComposeUiTest {
        lateinit var header: NavigationHeaderState
        setContent {
            BaseTheme {
                header = rememberNavigationHeaderState()
                Column(Modifier.fillMaxSize().nestedScroll(header.connection)) {
                    NavigationHeader("Privacy", state = header)
                    LazyColumn(Modifier.fillMaxSize().testTag("list")) { items(1) { ListItem("Delete account") } }
                }
            }
        }
        onNodeWithTag("list").performTouchInput { swipeUp() }
        waitForIdle()
        assertEquals(0f, header.collapsedFraction)
    }
}
