package io.baseui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Arrow_forward
import io.baseui.foundation.focusRing
import io.baseui.theme.BaseMotion
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseSizing
import io.baseui.theme.BaseTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch

/** How far the handle of a [SlidingButton] must travel before the action runs. */
public enum class SlidingButtonThreshold(internal val fraction: Float) {
    /** 20% of the width. */
    Low(0.2f),

    /** 80% of the width. */
    High(0.8f),
}

/** Color of the handle of a [SlidingButton]. */
public enum class SlidingButtonColor {
    Primary,
    Accent,
    Negative,
    Positive,
}

/**
 * Asks for a deliberate slide instead of a tap, to prevent an important action from happening by accident.
 *
 * Screen readers and keyboards activate it like a normal button.
 *
 * The phone taps when a finger touches the handle, and again in the patterns for success and failure.
 *
 * ```
 * SlidingButton("Slide to pay", onComplete = ::pay, actionLabel = "Pay", loading = state == Paying, failed = state == Failed)
 * ```
 *
 * @param text label, such as "Slide to confirm".
 * @param actionLabel what screen readers say. Leave out the slide, since they activate it with a double tap: "Pay".
 * @param loading set it in [onComplete] while the request runs. Success is felt once it is done.
 * @param completed holds the completed look, as when people come back to a step that is done: the handle fills the
 *   button and it takes no more slides. It shows at once, without a slide or a vibration. Set it to false to move the
 *   handle back to the start.
 * @param failed moves the handle back so that people can try again. Show a message too, and reset it in [onComplete].
 * @param slideBackAfterMillis returns the handle to the start this long after completion, or null to stay completed.
 */
@Composable
public fun SlidingButton(
    text: String,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    completed: Boolean = false,
    threshold: SlidingButtonThreshold = SlidingButtonThreshold.High,
    slideBackAfterMillis: Long? = null,
    failed: Boolean = false,
    actionLabel: String = text,
    color: SlidingButtonColor = SlidingButtonColor.Primary,
) {
    val haptics = LocalHapticFeedback.current
    val loadingText = BaseTheme.strings.loading
    val c = BaseTheme.colors
    val shape = BaseRadius.medium
    val primary = color == SlidingButtonColor.Primary
    val fill = when (color) {
        SlidingButtonColor.Primary -> c.backgroundInversePrimary
        SlidingButtonColor.Accent -> c.backgroundAccent
        SlidingButtonColor.Negative -> c.backgroundNegative
        SlidingButtonColor.Positive -> c.backgroundPositive
    }
    val ink = if (!enabled) c.contentStateDisabled else if (primary) c.contentInversePrimary else c.contentOnColor
    val style = BaseTheme.typography.labelLarge
    val focus = remember { MutableInteractionSource() }
    val scope = rememberCoroutineScope()
    val currentOnComplete by rememberUpdatedState(onComplete)
    // Slid to the end, or activated by a screen reader or keyboard.
    var finished by remember { mutableStateOf(false) }
    val done = finished || completed
    val held by rememberUpdatedState(completed)
    var dragging by remember { mutableStateOf(false) }
    val offset = remember { Animatable(0f) }
    // Where the finger is. While it drags, the handle follows it directly; the animation takes over when it lifts. Moving
    // the offset from each step of the drag raced with the slide back: the last step could stop it halfway.
    var finger by remember { mutableFloatStateOf(0f) }
    val position = if (dragging) finger else offset.value
    val interactive = enabled && !loading && !done

    fun complete() {
        if (!done) {
            // The handle goes on to the end from where the finger left it.
            if (dragging) scope.launch(start = CoroutineStart.UNDISPATCHED) { offset.snapTo(finger) }
            finished = true
            // Loading removes the handle before the drag can end by itself.
            dragging = false
            currentOnComplete()
        }
    }
    LaunchedEffect(finished, loading, failed, slideBackAfterMillis) {
        if (!finished || loading) return@LaunchedEffect
        if (!failed) {
            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
            delay(slideBackAfterMillis ?: return@LaunchedEffect)
        }
        // While the app holds it completed, it stays.
        if (held) return@LaunchedEffect
        scope.launch {
            finished = false
            offset.animateTo(0f, slide())
            if (failed) haptics.performHapticFeedback(HapticFeedbackType.Reject)
        }
    }
    // The app lets go of a completed button: the handle slides back, without a vibration.
    LaunchedEffect(completed) {
        if (completed || offset.value == 0f) return@LaunchedEffect
        finished = false
        offset.animateTo(0f, slide())
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            // At least 56. A label that wraps, with large text or a long translation, makes the whole button taller.
            .heightIn(min = BaseSizing.scale1400)
            .focusRing(focus, shape)
            .clip(shape)
            .background(if (enabled) c.backgroundSecondary else c.backgroundStateDisabled)
            .onKeyEvent {
                val activate = it.type == KeyEventType.KeyUp && (it.key == Key.Enter || it.key == Key.Spacebar)
                if (activate && interactive) complete()
                activate
            }
            .focusable(enabled, focus)
            .clearAndSetSemantics {
                contentDescription = actionLabel
                role = Role.Button
                if (loading) stateDescription = loadingText
                if (interactive) {
                    onClick {
                        complete()
                        true
                    }
                } else {
                    disabled()
                }
            },
    ) {
        val density = LocalDensity.current
        val handle = BaseSizing.scale1400
        val travel = with(density) { (maxWidth - handle).toPx() }
        val width = with(density) { maxWidth.toPx() }
        val fullWidth = maxWidth
        val hint = with(density) { 16.dp.toPx() }
        val reduced = BaseTheme.reducedMotion
        val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
        LaunchedEffect(done, travel) {
            // Held completed without a slide, it is there at once.
            if (completed && !finished) offset.snapTo(travel) else if (done) offset.animateTo(travel, slide())
        }
        // Without a handle to slide, the label has the whole button to itself. It grows with the text and wraps instead of
        // being cut, and so sets the height of the button.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = handle)
                .padding(start = if (enabled) handle + 16.dp else handle, end = if (enabled) 16.dp else handle),
            contentAlignment = Alignment.Center,
        ) {
            Text(text, color = if (!enabled || dragging) c.contentStateDisabled else c.contentPrimary, style = style, textAlign = TextAlign.Center)
        }
        if (loading) {
            Box(Modifier.matchParentSize().background(fill), Alignment.Center) {
                // Blue on blue would not show.
                val arc = if (color == SlidingButtonColor.Accent) c.contentOnColor else c.backgroundAccent
                val track = if (color == SlidingButtonColor.Accent) c.contentOnColor.copy(alpha = 0.3f) else c.backgroundTertiary
                SpinnerRing(Modifier, BaseSizing.scale800, 3.dp, arc, track)
            }
            return@BoxWithConstraints
        }
        // As high as the base, whatever the label makes it.
        Box(Modifier.matchParentSize()) {
            Box(
                modifier = Modifier
                    // Held completed, it is at the end from the first frame on.
                    .width(handle + with(density) { (if (completed && !finished) travel else position).toDp() })
                    .fillMaxHeight()
                    .clip(shape)
                    .background(if (enabled) fill else c.backgroundStateDisabled),
            ) {
                if (done) {
                    Box(Modifier.fillMaxSize(), Alignment.Center) {
                        // Laid out across the whole button, so that it does not wrap anew while the handle grows.
                        Text(text, Modifier.requiredWidth(fullWidth), color = ink, style = style, textAlign = TextAlign.Center)
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(handle)
                        .pointerInput(interactive) {
                            if (interactive) {
                                awaitEachGesture {
                                    awaitFirstDown(requireUnconsumed = false)
                                    haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                    // Moves a little under the finger, to show the way.
                                    if (!reduced) scope.launch { offset.animateTo(minOf(hint, travel), tween(BaseMotion.timing200, easing = BaseMotion.easeOutCurve)) }
                                    waitForUpOrCancellation()
                                    scope.launch {
                                        withFrameMillis {}
                                        if (!dragging && !done) offset.animateTo(0f, slide())
                                    }
                                }
                            }
                        }
                        .draggable(
                            state = rememberDraggableState { delta ->
                                // Only steps of a drag that has started: before it, finger still holds the last drag.
                                if (dragging && !done) {
                                    val next = (finger + if (rtl) -delta else delta).coerceIn(0f, travel)
                                    finger = next
                                    if (next > minOf(width * threshold.fraction, travel - 1f)) complete()
                                }
                            },
                            orientation = Orientation.Horizontal,
                            enabled = interactive,
                            onDragStarted = {
                                // Before anything that waits: Compose goes on to the steps of the drag at the first wait.
                                finger = offset.value
                                dragging = true
                                offset.stop()
                            },
                            onDragStopped = {
                                val back = !done
                                if (back) offset.snapTo(finger)
                                // Also after a completion, so that the handle never stays tied to an old drag.
                                dragging = false
                                if (back) offset.animateTo(0f, slide())
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = MaterialSymbols.Rounded.Arrow_forward,
                        contentDescription = null,
                        modifier = Modifier.offset(x = if (done) (-4).dp else 0.dp),
                        size = BaseSizing.scale800,
                        tint = ink,
                    )
                }
            }
        }
    }
}

/** The handle snaps into place once it is let go. */
private fun slide() = tween<Float>(BaseMotion.timing500, easing = BaseMotion.easeDecelerate)
