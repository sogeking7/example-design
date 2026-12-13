package io.baseui.components

import io.baseui.theme.telegramPalette
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.horizontalDrag
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.baseui.foundation.BaseHaptic
import io.baseui.foundation.rememberBaseHaptics
import io.baseui.theme.BaseMotionSpecs
import io.baseui.theme.BaseTheme
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * What a [ListItem] does when people swipe it toward the start, as a chat in Telegram's list: mute, archive, delete.
 *
 * The row follows the finger and uncovers the [icon] and [label] on a gray ground. Past 45% of its width, or with a
 * fast throw of 3500 px/s, the action is armed: the phone ticks, a circle spreads out of the icon in 300 and the icon
 * gives a small bounce in 170. Let go armed and the action runs (see [leaves]). Let go earlier and the row slides back
 * in 200. Colors, sizes and times are Telegram's. Screen readers offer the action by its [label].
 *
 * @param destructive paints the action in Telegram's red of a swipe that deletes (`dialogSwipeRemove`). Otherwise
 *   Telegram's blue ground (`chats_archiveBackground`) with its gray circle once armed (`chats_archivePinBackground`).
 * @param leaves the row slides out over its whole width in 250 before [onSwipe], as a chat that Telegram archives, and
 *   the list takes it away. Otherwise, as Telegram's mute, read, pin and delete, [onSwipe] runs when the finger lifts and
 *   the row slides back in 200.
 */
@Immutable
public class ListItemSwipeAction(
    public val icon: ImageVector,
    public val label: String,
    public val destructive: Boolean = false,
    public val leaves: Boolean = false,
    public val onSwipe: () -> Unit,
)

/** The swipe of a row: the row moves, the action draws in the room it leaves. */
@Composable
internal fun Modifier.swipeAction(action: ListItemSwipeAction?, enabled: Boolean): Modifier {
    if (action == null || !enabled) return this
    val c = BaseTheme.colors
    val reduced = BaseTheme.reducedMotion
    val haptics = rememberBaseHaptics()
    val scope = rememberCoroutineScope()
    val current by rememberUpdatedState(action)
    val ltr = LocalLayoutDirection.current == LayoutDirection.Ltr
    val shift = remember { Animatable(0f) }
    val reveal = remember { Animatable(0f) }
    val bounce = remember { Animatable(1f) }
    var armed by remember { mutableStateOf(false) }
    val painter = rememberVectorPainter(action.icon)
    val measurer = rememberTextMeasurer()
    // Telegram's label: bold 13, at most 80 wide; bold 11 and 82 wide when it needs two lines.
    val density = androidx.compose.ui.platform.LocalDensity.current
    val label = BaseTheme.typography.labelXSmall.copy(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    val big = with(density) { label.copy(fontSize = 13.dp.toSp(), lineHeight = 16.dp.toSp()) }
    val small = with(density) { label.copy(fontSize = 11.dp.toSp(), lineHeight = 14.dp.toSp()) }
    val tg = telegramPalette
    val ground = if (action.destructive) tg.swipeRemove else tg.swipeGround
    val armedGround = if (action.destructive) tg.swipeRemove else tg.swipeArmed
    val ink = tg.swipeText

    fun arm(on: Boolean) {
        if (on == armed) return
        armed = on
        haptics.perform(BaseHaptic.Threshold)
        scope.launch { reveal.animateTo(if (on) 1f else 0f, BaseMotionSpecs.swipeReveal(reveal.value, on)) }
        if (on && !reduced) scope.launch {
            bounce.snapTo(0f)
            bounce.animateTo(1f, BaseMotionSpecs.swipeIconBounce())
        }
    }

    return this
        .semantics {
            customActions = listOf(CustomAccessibilityAction(action.label) { current.onSwipe(); true })
        }
        .pointerInput(ltr) {
            // Toward the start only: left to right reading moves the row left.
            val sign = if (ltr) -1f else 1f
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                var started = false
                val drag = awaitHorizontalTouchSlopOrCancellation(down.id) { change, over ->
                    if (over * sign > 0f) {
                        change.consume()
                        started = true
                    }
                } ?: return@awaitEachGesture
                if (!started) return@awaitEachGesture
                val tracker = VelocityTracker()
                val width = size.width.toFloat()
                scope.launch { shift.stop() }
                horizontalDrag(drag.id) { change ->
                    tracker.addPosition(change.uptimeMillis, change.position)
                    val next = (shift.value + change.positionChange().x).let { if (sign < 0) it.coerceIn(-width, 0f) else it.coerceIn(0f, width) }
                    scope.launch { shift.snapTo(next) }
                    arm(abs(next) >= width * BaseMotionSpecs.SwipeActionFraction)
                    change.consume()
                }
                val velocity = tracker.calculateVelocity().x * sign
                val go = armed || velocity >= BaseMotionSpecs.FlingVelocity
                scope.launch {
                    if (go && current.leaves) {
                        shift.animateTo(sign * width, BaseMotionSpecs.swipeOut())
                        current.onSwipe()
                        armed = false
                        reveal.snapTo(0f)
                        shift.snapTo(0f)
                    } else if (go) {
                        // Telegram's swipe-back actions run as the finger lifts; the row goes back with the circle shown.
                        current.onSwipe()
                        shift.animateTo(0f, BaseMotionSpecs.swipeCancel())
                        armed = false
                        reveal.snapTo(0f)
                    } else {
                        arm(false)
                        shift.animateTo(0f, BaseMotionSpecs.swipeCancel())
                    }
                }
            }
        }
        .drawWithContent {
            val tx = shift.value
            if (tx == 0f) {
                drawContent()
                return@drawWithContent
            }
            val w = size.width
            val h = size.height
            // The room the row leaves, a little under its edge too.
            val overlap = 8.dp.toPx()
            val from = if (tx < 0) w + tx - overlap else 0f
            val to = if (tx < 0) w else tx + overlap
            // Telegram's place: an icon box of 36 centered 43 from the edge, its top at (height - 52) / 2, the label 36
            // under that top, 4 higher when it takes two lines.
            val box = 36.dp.toPx()
            val iconSize = 24.dp.toPx()
            val cx = if (tx < 0) w - 43.dp.toPx() else 43.dp.toPx()
            val top = (h - 52.dp.toPx()) / 2f
            val cy = top + box / 2
            var labelLayout = measurer.measure(action.label, big.copy(color = ink), constraints = Constraints(maxWidth = 80.dp.roundToPx()))
            if (labelLayout.lineCount > 1) {
                labelLayout = measurer.measure(action.label, small.copy(color = ink), maxLines = 2, constraints = Constraints(maxWidth = 82.dp.roundToPx()))
            }
            val labelTop = top + 36.dp.toPx() - if (labelLayout.lineCount > 1) 4.dp.toPx() else 0f
            clipRect(from, 0f, to, h) {
                drawRect(ground)
                val r = reveal.value
                if (r > 0f) {
                    // Telegram's circle grows out of the icon to the far bottom corner of the row, faster toward its end.
                    val dx = if (tx < 0) cx else w - cx
                    val far = sqrt(dx * dx + (cy - h) * (cy - h))
                    drawCircle(armedGround, far * r * r, Offset(cx, cy))
                }
                val grown = 1f + swipeIconBounce(bounce.value)
                translate(cx - iconSize / 2, cy - iconSize / 2) {
                    scale(grown, Offset(iconSize / 2, iconSize / 2)) {
                        with(painter) { draw(Size(iconSize, iconSize), colorFilter = ColorFilter.tint(ink)) }
                    }
                }
                drawText(labelLayout, topLeft = Offset(cx - labelLayout.size.width / 2f, labelTop))
            }
            translate(left = tx) { this@drawWithContent.drawContent() }
        }
}

/** Telegram's bounce of an armed icon, as a part of its size: up by 0.1, down by 0.05 below, back, in thirds. */
private fun swipeIconBounce(t: Float): Float = when {
    t <= 0f || t >= 1f -> 0f
    t < 0.33f -> 0.1f * (t / 0.33f)
    t < 0.67f -> 0.1f - 0.15f * ((t - 0.33f) / 0.34f)
    else -> -0.05f + 0.05f * ((t - 0.67f) / 0.33f)
}
