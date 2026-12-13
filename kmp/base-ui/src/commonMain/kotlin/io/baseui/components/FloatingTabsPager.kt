package io.baseui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay

/**
 * The state of a [FloatingTabsPager]. Pages switch at once and are never dragged, so [position] is always NaN; it stays
 * so that [FloatingNavigation]'s `pagePosition` keeps working.
 */
@Stable
public class FloatingTabsPagerState internal constructor() {
    /** Always NaN: no finger drags the pages. */
    public fun position(): Float = Float.NaN
}

/** Creates a [FloatingTabsPagerState]. */
@Composable
public fun rememberFloatingTabsPagerState(): FloatingTabsPagerState = remember { FloatingTabsPagerState() }

/**
 * The pages behind a [FloatingNavigation]. The selected page shows at once, with no slide and no swipe (the owner's
 * decision of 2026-12-14).
 *
 * Pages are kept built, as UIKit's tab bar controller keeps each tab once made, so a switch never builds a page on the
 * frame it shows:
 * - A page stays composed once built, for as long as the pager is. Off screen it is measured but not placed: it draws
 *   nothing and takes no touches.
 * - A hidden page is paused: its [LocalLifecycleOwner] stops at CREATED, so `LifecycleResumeEffect`,
 *   `collectAsStateWithLifecycle` and polling in it stop until it shows again. On screen it follows the pager's lifecycle.
 * - With [prebuild], once the pager has rested 1.5 s, the pages not built yet are built one at a time, two frames apart,
 *   so even a first visit costs nothing.
 * - A page tapped before it is built is built first, while the page before it still shows, and shows two frames later.
 *
 * [onSelect] is kept for the call sites; the pager itself never changes the page.
 */
@Composable
public fun FloatingTabsPager(
    selected: Int,
    @Suppress("UNUSED_PARAMETER") onSelect: (Int) -> Unit,
    pageCount: Int,
    modifier: Modifier = Modifier,
    @Suppress("UNUSED_PARAMETER") state: FloatingTabsPagerState = rememberFloatingTabsPagerState(),
    prebuild: Boolean = true,
    content: @Composable (page: Int) -> Unit,
) {
    val saver = rememberSaveableStateHolder()
    val first = selected.coerceIn(0, (pageCount - 1).coerceAtLeast(0))
    var shown by remember { mutableIntStateOf(first) }
    val built = remember { mutableStateListOf(first) }
    // Pages past a smaller count leave the composition.
    val current = if (shown < pageCount) shown else first

    LaunchedEffect(selected, pageCount) {
        if (selected !in 0 until pageCount) return@LaunchedEffect
        if (selected !in built) {
            // Built while the page before it still shows, so its build never shares a frame with its first look.
            built += selected
            withFrameNanos { }
            withFrameNanos { }
        }
        shown = selected
    }

    if (prebuild) {
        LaunchedEffect(pageCount) {
            delay(PrebuildDelayMillis)
            for (page in 0 until pageCount) {
                if (page in built) continue
                built += page
                withFrameNanos { }
                withFrameNanos { }
            }
        }
    }

    Box(modifier) {
        built.forEach { page ->
            if (page >= pageCount) return@forEach
            key(page) {
                val onScreen = page == current
                PausedWhenHidden(active = onScreen) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .layout { measurable, constraints ->
                                val placeable = measurable.measure(constraints)
                                layout(placeable.width, placeable.height) { if (onScreen) placeable.place(0, 0) }
                            },
                    ) {
                        saver.SaveableStateProvider(page) { content(page) }
                    }
                }
            }
        }
    }
}

private const val PrebuildDelayMillis = 1_500L

/** Gives [content] a lifecycle of its own: the parent's while [active], at most CREATED while not, DESTROYED when it leaves. */
@Composable
private fun PausedWhenHidden(active: Boolean, content: @Composable () -> Unit) {
    val parent = LocalLifecycleOwner.current
    val owner = remember { PageLifecycleOwner() }
    val parentState by parent.lifecycle.currentStateFlow.collectAsState()
    val target = if (active || parentState < Lifecycle.State.CREATED) parentState else minOf(parentState, Lifecycle.State.CREATED)
    SideEffect { owner.moveTo(target) }
    DisposableEffect(owner) { onDispose { owner.moveTo(Lifecycle.State.DESTROYED) } }
    CompositionLocalProvider(LocalLifecycleOwner provides owner) { content() }
}

private class PageLifecycleOwner : LifecycleOwner {
    // Only the composition touches it, on its own thread; the checked registry insists on the platform's main thread,
    // which a desktop or test composition is not.
    private val registry = LifecycleRegistry.createUnsafe(this)
    override val lifecycle: Lifecycle get() = registry

    fun moveTo(state: Lifecycle.State) {
        val now = registry.currentState
        if (now == Lifecycle.State.DESTROYED || state == now) return
        // A lifecycle that never started has no way down to DESTROYED.
        if (state == Lifecycle.State.DESTROYED && now == Lifecycle.State.INITIALIZED) return
        registry.currentState = state
    }
}
