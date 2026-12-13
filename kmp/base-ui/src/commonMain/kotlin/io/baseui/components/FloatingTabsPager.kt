package io.baseui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.compose.LocalLifecycleOwner
import io.baseui.theme.BaseMotionSpecs
import io.baseui.theme.BaseTheme
import kotlinx.coroutines.delay

/**
 * The state of a [FloatingTabsPager]. No finger drags the pages, so [position] is always NaN; it stays so that
 * [FloatingNavigation]'s `pagePosition` keeps working.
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
 * The pages behind a [FloatingNavigation]. A tap on a tab slides straight to its page as Telegram's main tabs do: the old
 * page out and the new one in across the full width, 320, quintic ease out, the pages between never shown. A tap while
 * the pages still move ends that move where it was going, and slides on from there. With reduced motion the page shows at
 * once. No finger swipes between pages (the owner's decision of 2026-12-14).
 *
 * Pages are kept built, as UIKit's tab bar controller keeps each tab once it made it, so a switch never builds a page in
 * the frames of its slide:
 * - A page stays composed once built, for as long as the pager is. Off screen it is measured but not placed: it draws
 *   nothing and takes no touches.
 * - A hidden page is paused: its [LocalLifecycleOwner] stops at CREATED, so `LifecycleResumeEffect`,
 *   `collectAsStateWithLifecycle` and polling in it stop until it shows again. On screen, also while it slides, it
 *   follows the pager's lifecycle.
 * - With [prebuild], once the pager has rested 1.5 s, the pages not built yet are built one at a time, two frames apart,
 *   so even a first visit costs nothing.
 * - A page tapped before it is built is built first and gets two frames of its own; then its slide starts.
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
    val reduced = BaseTheme.reducedMotion
    val first = selected.coerceIn(0, (pageCount - 1).coerceAtLeast(0))
    // The page at rest, and the one sliding in over it (-1 while none moves).
    var shown by remember { mutableIntStateOf(first) }
    var incoming by remember { mutableIntStateOf(-1) }
    val progress = remember { Animatable(0f) }
    val built = remember { mutableStateListOf(first) }

    LaunchedEffect(selected, pageCount) {
        if (selected !in 0 until pageCount) return@LaunchedEffect
        if (selected !in built) {
            // Built before its slide, so the build never shares a frame with the animation.
            built += selected
            withFrameNanos { }
            withFrameNanos { }
        }
        if (selected == shown && incoming == -1) return@LaunchedEffect
        incoming = selected
        try {
            progress.snapTo(0f)
            if (!reduced) progress.animateTo(1f, BaseMotionSpecs.tabPageSlide())
        } finally {
            // Also when a new tap cuts it short: the move ends on the page it was going to. The new tap's move may have
            // started already (a cancelled job finishes later), so only clear the page that this move brought in.
            shown = selected
            if (incoming == selected) incoming = -1
        }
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

    BoxWithConstraints(modifier.clipToBounds()) {
        val width = constraints.maxWidth.toFloat()
        val rest = if (shown < pageCount) shown else first
        built.forEach { page ->
            if (page >= pageCount) return@forEach
            key(page) {
                val onScreen = page == rest || page == incoming
                PausedWhenHidden(active = onScreen) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .layout { measurable, constraints ->
                                val placeable = measurable.measure(constraints)
                                layout(placeable.width, placeable.height) { if (onScreen) placeable.place(0, 0) }
                            }
                            .graphicsLayer {
                                // Read here, not in composition: the slide redraws the layers and never recomposes the pages.
                                val moving = incoming
                                translationX = if (moving == -1 || moving == rest) 0f else {
                                    val forward = moving > rest
                                    val start = if (page == rest) 0f else if (forward) width else -width
                                    start + (if (forward) -width else width) * progress.value
                                }
                            },
                    ) { saver.SaveableStateProvider(page) { content(page) } }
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
