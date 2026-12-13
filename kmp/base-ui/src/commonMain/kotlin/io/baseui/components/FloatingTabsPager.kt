package io.baseui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import io.baseui.theme.BaseMotionSpecs
import io.baseui.theme.BaseTheme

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
 * once. No finger swipes between pages (the owner's decision of 2026-12-14). Each page keeps its state, its scroll for
 * example, while another one is shown.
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
    content: @Composable (page: Int) -> Unit,
) {
    val saver = rememberSaveableStateHolder()
    val reduced = BaseTheme.reducedMotion
    // The page at rest, and the one sliding in over it (-1 while none moves).
    var shown by remember { mutableIntStateOf(selected) }
    var incoming by remember { mutableIntStateOf(-1) }
    val progress = remember { Animatable(0f) }

    LaunchedEffect(selected, pageCount) {
        if (selected !in 0 until pageCount || selected == shown) return@LaunchedEffect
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

    BoxWithConstraints(modifier.clipToBounds()) {
        val width = constraints.maxWidth.toFloat()
        val forward = incoming > shown
        listOf(shown, incoming).forEach { page ->
            if (page !in 0 until pageCount) return@forEach
            key(page) {
                val start = if (page == shown) 0f else if (forward) width else -width
                Box(
                    Modifier.fillMaxSize().graphicsLayer {
                        // Read here, not in composition: the slide redraws the layers and never recomposes the pages.
                        translationX = if (incoming == -1) 0f else start + (if (forward) -width else width) * progress.value
                    },
                ) { saver.SaveableStateProvider(page) { content(page) } }
            }
        }
    }
}
