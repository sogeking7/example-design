package io.baseui.components

import kotlinx.coroutines.flow.first
import androidx.compose.runtime.snapshotFlow
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import io.baseui.theme.BaseMotionSpecs
import io.baseui.theme.BaseTheme
import kotlin.math.abs
import kotlinx.coroutines.launch

/**
 * Where the pages of a [FloatingTabsPager] are. Pass [position] to [FloatingNavigation]'s `pagePosition`, so that the
 * tabs follow a finger that drags the pages, as Telegram's do.
 */
@Stable
public class FloatingTabsPagerState internal constructor() {
    internal var dragging by mutableStateOf(false)
    internal var page by mutableIntStateOf(0)
    internal var other by mutableIntStateOf(-1)
    internal var offset by mutableFloatStateOf(0f)
    internal var width by mutableFloatStateOf(1f)
    internal var moving by mutableStateOf(false)

    /** Ends a move that a tap cut short where it was going: the page it went to is the page. */
    internal fun finishMove() {
        if (other != -1 && !dragging) {
            page = other
            other = -1
            offset = 0f
        }
    }

    /** The page in view, between two pages while a finger drags them; NaN while no finger drags them. */
    public fun position(): Float {
        if (!dragging) return Float.NaN
        return page - offset / width.coerceAtLeast(1f)
    }
}

/** Creates a [FloatingTabsPagerState]. */
@Composable
public fun rememberFloatingTabsPagerState(): FloatingTabsPagerState = remember { FloatingTabsPagerState() }

/**
 * The pages behind a [FloatingNavigation], as Telegram's main tabs: a pager that shows at most two pages.
 *
 * - A tap on a tab slides straight to its page, 320, quintic ease out; the pages between are never shown.
 * - A finger moves the pages once it went 0.3 cm sideways and further sideways than down, never past the first or last
 *   page. Let go, they go back when moved less than a third of the width and not flung at 3500 px/s or more (or flung
 *   more down than sideways); the time follows Telegram's: 4 times what the way left takes at the finger's speed, eased
 *   by the distance, or 100 plus 100 for each page width without speed, between 150 and 600, quintic ease out.
 * - The page that comes into view is reported with [onSelect] once the pages rest.
 *
 * Each page keeps its state, its scroll for example, while another one is shown.
 */
@Composable
public fun FloatingTabsPager(
    selected: Int,
    onSelect: (Int) -> Unit,
    pageCount: Int,
    modifier: Modifier = Modifier,
    state: FloatingTabsPagerState = rememberFloatingTabsPagerState(),
    content: @Composable (page: Int) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val reduced = BaseTheme.reducedMotion
    val currentSelect by rememberUpdatedState(onSelect)
    val progress = remember { Animatable(0f) }
    val saver = rememberSaveableStateHolder()
    // The first composition shows the selected page without a slide.
    val placed = remember { mutableStateOf(false) }
    if (!placed.value) {
        state.page = selected.coerceIn(0, (pageCount - 1).coerceAtLeast(0))
        placed.value = true
    }

    // A tap on a tab: Telegram's manual scroll, straight to the page.
    // A tap while the pages still move ends that move where it was going first, as Telegram's cancel does; a finger's
    // move ends the same way, and then the tap slides on from there.
    LaunchedEffect(selected) {
        if (selected !in 0 until pageCount) return@LaunchedEffect
        // Pages a finger let go of settle first.
        snapshotFlow { state.dragging }.first { !it }
        state.finishMove()
        if (selected == state.page) return@LaunchedEffect
        val forward = selected > state.page
        state.other = selected
        state.moving = true
        try {
            progress.snapTo(0f)
            if (!reduced) {
                progress.animateTo(1f, BaseMotionSpecs.tabPageSlide()) {
                    state.offset = (if (forward) -1f else 1f) * state.width * value
                }
            }
        } finally {
            state.page = selected
            state.other = -1
            state.offset = 0f
            state.moving = false
        }
    }

    BoxWithConstraints(
        modifier
            .clipToBounds()
            .pointerInput(pageCount) {
                val slop = with(density) { BaseMotionSpecs.TabPageSlop.toPx() }
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    // Pages that still move, after a tap or a release, take no new finger until they rest.
                    if (state.moving || state.dragging) return@awaitEachGesture
                    val tracker = VelocityTracker()
                    tracker.addPosition(down.uptimeMillis, down.position)
                    var tracking = false
                    var start = 0f
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        tracker.addPosition(change.uptimeMillis, change.position)
                        val dx = change.position.x - down.position.x
                        val dy = abs(change.position.y - down.position.y)
                        if (!change.pressed) {
                            if (tracking) {
                                val v = tracker.calculateVelocity()
                                scope.launch { settle(state, progress, v.x, v.y, reduced) { currentSelect(it) } }
                                tracking = false
                            }
                            break
                        }
                        if (!tracking) {
                            if (change.isConsumed) break
                            if (abs(dx) >= slop && abs(dx) > dy) {
                                val next = if (dx < 0) state.page + 1 else state.page - 1
                                if (next !in 0 until pageCount) break
                                tracking = true
                                start = change.position.x - down.position.x
                                state.dragging = true
                                state.other = next
                                change.consume()
                            }
                        } else {
                            // The pages follow the finger from where the move started; turned the other way past the
                            // page it left, the move goes toward the page on that side, if there is one.
                            val moved = dx - start
                            val toward = if (moved < 0) state.page + 1 else state.page - 1
                            if (moved != 0f && toward != state.other && toward in 0 until pageCount) state.other = toward
                            state.offset = if (state.other > state.page) moved.coerceIn(-state.width, 0f) else moved.coerceIn(0f, state.width)
                            change.consume()
                        }
                    }
                    // A gesture taken away (cancelled) leaves the pages where they rest, not half way.
                    if (tracking) scope.launch { settle(state, progress, 0f, 0f, reduced) { currentSelect(it) } }
                }
            },
    ) {
        state.width = constraints.maxWidth.toFloat()
        val forward = state.other > state.page
        listOf(state.page, state.other).forEach { page ->
            if (page !in 0 until pageCount) return@forEach
            key(page) {
                val shift = if (page == state.page) 0f else if (forward) state.width else -state.width
                Box(Modifier.fillMaxSize().graphicsLayer { translationX = state.offset + shift }) {
                    saver.SaveableStateProvider(page) { content(page) }
                }
            }
        }
    }
}

/** Telegram's release of its pager: back or on, in a time that follows the finger. */
private suspend fun settle(
    state: FloatingTabsPagerState,
    progress: Animatable<Float, *>,
    velX: Float,
    velY: Float,
    reduced: Boolean,
    onSelect: (Int) -> Unit,
) {
    val width = state.width.coerceAtLeast(1f)
    val x = state.offset
    val back = state.other == -1 || abs(x) < width / 3f && (abs(velX) < BaseMotionSpecs.FlingVelocity || abs(velX) < abs(velY))
    val target = if (back) 0f else if (state.other > state.page) -width else width
    val remaining = abs(target - x)
    try {
        if (!reduced) {
            progress.snapTo(x)
            progress.animateTo(target, BaseMotionSpecs.tabPageSettle(remaining, width, abs(velX))) { state.offset = value }
        }
    } finally {
        // Also when cut short: the pages always come to rest on a page.
        if (!back) {
            state.page = state.other
            onSelect(state.page)
        }
        state.other = -1
        state.offset = 0f
        state.dragging = false
    }
}
