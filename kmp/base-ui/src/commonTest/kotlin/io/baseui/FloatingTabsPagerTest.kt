package io.baseui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.*
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import io.baseui.components.FloatingTabsPager
import io.baseui.components.Text
import io.baseui.theme.BaseTheme
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The pages behind floating tabs stay built: a switch must not build a page again, and a hidden page must be paused and
 * not drawn.
 */
@OptIn(ExperimentalTestApi::class)
class FloatingTabsPagerTest {
    @Test
    fun aPageKeepsItsStateAndIsNotBuiltAgainAfterSwitchingAwayAndBack() = runComposeUiTest {
        val builds = IntArray(3)
        var tab by mutableIntStateOf(0)
        setContent {
            BaseTheme {
                FloatingTabsPager(tab, { tab = it }, 3, Modifier.fillMaxSize(), prebuild = false) { page ->
                    remember { builds[page]++ }
                    Text("Page $page")
                }
            }
        }
        waitForIdle()
        tab = 1
        waitForIdle()
        tab = 0
        waitForIdle()
        tab = 1
        waitForIdle()
        assertEquals(listOf(1, 1, 0), builds.toList())
        onNodeWithText("Page 1").assertIsDisplayed()
        onNodeWithText("Page 0").assertIsNotDisplayed()
    }

    @Test
    fun aSwitchShowsThePageAtOnce() = runComposeUiTest {
        var tab by mutableIntStateOf(0)
        setContent {
            BaseTheme { FloatingTabsPager(tab, { tab = it }, 2, Modifier.fillMaxSize(), prebuild = false) { Text("Page $it") } }
        }
        waitForIdle()
        mainClock.autoAdvance = false
        tab = 1
        mainClock.advanceTimeByFrame()
        mainClock.advanceTimeByFrame()
        onNodeWithText("Page 1").assertIsDisplayed().assertLeftPositionInRootIsEqualTo(0.dp)
        onNodeWithText("Page 0").assertIsNotDisplayed()
    }

    @Test
    fun aHiddenPageIsPausedAtCreated() = runComposeUiTest {
        val states = arrayOfNulls<Lifecycle.State>(2)
        var tab by mutableIntStateOf(0)
        setContent {
            BaseTheme {
                FloatingTabsPager(tab, { tab = it }, 2, Modifier.fillMaxSize(), prebuild = false) { page ->
                    val lifecycle = LocalLifecycleOwner.current.lifecycle
                    DisposableEffect(lifecycle) {
                        val observer = androidx.lifecycle.LifecycleEventObserver { _, _ -> states[page] = lifecycle.currentState }
                        lifecycle.addObserver(observer)
                        onDispose { lifecycle.removeObserver(observer) }
                    }
                    Text("Page $page")
                }
            }
        }
        waitForIdle()
        tab = 1
        waitForIdle()
        assertEquals(Lifecycle.State.CREATED, states[0])
    }
}
