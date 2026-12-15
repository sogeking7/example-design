package io.baseui.components

import io.baseui.theme.BaseLightPrimitives
import io.baseui.theme.BaseMotionSpecs
import io.baseui.foundation.rememberBaseHaptics
import io.baseui.foundation.BaseHaptic
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.baseui.foundation.adjustable
import io.baseui.foundation.focusRing
import io.baseui.theme.BaseColors
import io.baseui.theme.BaseTheme
import io.baseui.theme.cachedDropShadow
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Picks a value from a range by dragging a knob or tapping the track.
 *
 * @param steps splits the track into this many equal segments that the knob snaps to. 0 means continuous.
 * @param label formats the value for the bubble that shows while dragging, or null to hide the bubble.
 * @param leading icon that illustrates the lowest value.
 * @param trailing icon that illustrates the highest value.
 * @param description what the slider controls, for screen readers.
 * @param interactionSource gets the presses, drags and focus of the knob. A press or drag that it holds shows the knob in
 *   use: dark, with the bubble if there is a [label].
 */
@Composable
public fun Slider(
    value: Float,
    onValueChange: (Float) -> Unit,
    description: String,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    enabled: Boolean = true,
    label: ((Float) -> String)? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    onValueChangeFinished: (() -> Unit)? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    SliderTrack(
        values = listOf(value.coerceIn(valueRange)),
        onValueChange = { _, next -> onValueChange(next) },
        descriptions = listOf(description),
        modifier = modifier,
        valueRange = valueRange,
        steps = steps,
        enabled = enabled,
        label = label,
        leading = leading,
        trailing = trailing,
        onFinished = onValueChangeFinished,
        sources = listOf(interactionSource),
    )
}

/**
 * A slider with two knobs that pick a lower and an upper value. The knobs cannot pass each other.
 *
 * @param startInteractionSource the [Slider]'s `interactionSource`, for the knob of the lower value.
 * @param endInteractionSource the same for the knob of the upper value.
 */
@Composable
public fun RangeSlider(
    value: ClosedFloatingPointRange<Float>,
    onValueChange: (ClosedFloatingPointRange<Float>) -> Unit,
    startDescription: String,
    endDescription: String,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    enabled: Boolean = true,
    label: ((Float) -> String)? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    onValueChangeFinished: (() -> Unit)? = null,
    startInteractionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    endInteractionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val low = value.start.coerceIn(valueRange)
    val high = value.endInclusive.coerceIn(low, valueRange.endInclusive)
    SliderTrack(
        values = listOf(low, high),
        onValueChange = { index, next ->
            onValueChange(if (index == 0) next.coerceAtMost(high)..high else low..next.coerceAtLeast(low))
        },
        descriptions = listOf(startDescription, endDescription),
        modifier = modifier,
        valueRange = valueRange,
        steps = steps,
        enabled = enabled,
        label = label,
        leading = leading,
        trailing = trailing,
        onFinished = onValueChangeFinished,
        sources = listOf(startInteractionSource, endInteractionSource),
    )
}

private val Knob = 28.dp

@Composable
private fun SliderTrack(
    values: List<Float>,
    onValueChange: (Int, Float) -> Unit,
    descriptions: List<String>,
    modifier: Modifier,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    enabled: Boolean,
    label: ((Float) -> String)?,
    leading: (@Composable () -> Unit)?,
    trailing: (@Composable () -> Unit)?,
    onFinished: (() -> Unit)?,
    sources: List<MutableInteractionSource>,
) {
    require(steps >= 0) { "steps must not be negative" }
    val c = BaseTheme.colors
    val span = valueRange.endInclusive - valueRange.start
    fun fraction(v: Float) = if (span == 0f) 0f else (v - valueRange.start) / span
    fun snap(v: Float): Float {
        val bounded = v.coerceIn(valueRange)
        if (steps == 0 || span == 0f) return bounded
        return valueRange.start + (fraction(bounded) * steps).roundToInt() * span / steps
    }

    var width by remember { mutableIntStateOf(0) }
    var active by remember { mutableIntStateOf(-1) }
    var dragging by remember { mutableStateOf(false) }
    val density = LocalDensity.current
    val knob = with(density) { Knob.toPx() }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val currentValues by rememberUpdatedState(values)
    val currentChange by rememberUpdatedState(onValueChange)
    val currentFinished by rememberUpdatedState(onFinished)
    val currentSources by rememberUpdatedState(sources)
    // Telegram's slider ticks once for every step the knob passes while it is dragged.
    val haptics = rememberBaseHaptics()
    fun valueAt(x: Float): Float {
        val along = ((x - knob / 2) / (width - knob).coerceAtLeast(1f)).coerceIn(0f, 1f)
        return snap(valueRange.start + (if (rtl) 1 - along else along) * span)
    }

    Row(
        modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProvideContentStyle(if (enabled) c.contentPrimary else c.contentStateDisabled) { leading?.invoke() }
        Box(
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .onSizeChanged { width = it.width }
                .pointerInput(enabled, rtl, valueRange, steps) {
                    if (!enabled) return@pointerInput
                    detectTapGestures(
                        onPress = {
                            val knob = closest(currentValues, valueAt(it.x))
                            active = knob
                            // The knob's source hears of the touch too, as a press on it.
                            val press = PressInteraction.Press(it)
                            currentSources[knob].tryEmit(press)
                            val released = tryAwaitRelease()
                            currentSources[knob].tryEmit(if (released) PressInteraction.Release(press) else PressInteraction.Cancel(press))
                            if (!dragging) active = -1
                        },
                    ) { position ->
                        val next = valueAt(position.x)
                        currentChange(closest(currentValues, next), next)
                        currentFinished?.invoke()
                    }
                }
                .pointerInput(enabled, rtl, valueRange, steps) {
                    if (!enabled) return@pointerInput
                    var x = 0f
                    var drag: Pair<Int, DragInteraction.Start>? = null
                    fun end(stopped: Boolean) {
                        drag?.let { (knob, start) -> currentSources[knob].tryEmit(if (stopped) DragInteraction.Stop(start) else DragInteraction.Cancel(start)) }
                        drag = null
                        dragging = false
                        active = -1
                        currentFinished?.invoke()
                    }
                    detectHorizontalDragGestures(
                        onDragStart = {
                            x = it.x
                            dragging = true
                            val knob = closest(currentValues, valueAt(x))
                            active = knob
                            val start = DragInteraction.Start()
                            currentSources[knob].tryEmit(start)
                            drag = knob to start
                        },
                        onDragEnd = { end(stopped = true) },
                        onDragCancel = { end(stopped = false) },
                    ) { change, amount ->
                        change.consume()
                        x += amount
                        val next = valueAt(x)
                        if (steps > 0 && next != currentValues.getOrNull(active)) haptics.perform(BaseHaptic.Selection)
                        currentChange(active, next)
                    }
                }
                .drawBehind { drawTrack(values.map(::fraction), steps, knob, enabled, c) },
        ) {
            values.forEachIndexed { index, value ->
                val source = sources[index]
                val pressed by source.collectIsPressedAsState()
                val held by source.collectIsDraggedAsState()
                // In use from the touch on, or while the source holds a press or a drag, as the catalog does.
                val inUse = enabled && (active == index || pressed || held)
                val jump = if (steps > 0) span / steps else span / 100
                fun set(to: Float) {
                    currentChange(index, snap(to))
                    currentFinished?.invoke()
                }
                fun move(by: Float) = set(currentValues[index] + by)
                // Telegram's knob: it grows while held, and with steps it slides to the next one in 60 instead of jumping.
                val reduced = BaseTheme.reducedMotion
                val grown by animateFloatAsState(
                    if (inUse) BaseMotionSpecs.KnobHeldScale else 1f,
                    BaseMotionSpecs.orSnap(reduced, BaseMotionSpecs.knobGrow()),
                    label = "knob",
                )
                val at by animateFloatAsState(
                    fraction(value),
                    if (steps > 0 && !reduced) BaseMotionSpecs.knobStep() else androidx.compose.animation.core.snap(),
                    label = "position",
                )
                Box(
                    Modifier
                        .align(Alignment.CenterStart)
                        .offset { IntOffset(((width - knob) * at).roundToInt().coerceAtLeast(0), 0) }
                        .graphicsLayer {
                            scaleX = grown
                            scaleY = grown
                        }
                        .size(Knob)
                        .focusRing(source, CircleShape)
                        .then(if (enabled) Modifier.knobShadow() else Modifier)
                        .background(
                            if (inUse) c.contentPrimary else if (enabled) c.contentOnColor else c.contentStateDisabled,
                            CircleShape,
                        )
                        .onKeyEvent {
                            if (it.type != KeyEventType.KeyDown) return@onKeyEvent false
                            when (it.key) {
                                Key.DirectionRight -> move(if (rtl) -jump else jump)
                                Key.DirectionLeft -> move(if (rtl) jump else -jump)
                                Key.DirectionUp -> move(jump)
                                Key.DirectionDown -> move(-jump)
                                Key.PageUp -> move(10 * jump)
                                Key.PageDown -> move(-10 * jump)
                                else -> return@onKeyEvent false
                            }
                            true
                        }
                        .focusable(enabled, source)
                        .semantics {
                            contentDescription = descriptions[index]
                            // One swipe moves to the next step, or by a tenth of a slider without steps.
                            adjustable(value, valueRange, if (steps > 0) jump else span / 10, (steps - 1).coerceAtLeast(0), enabled, ::set)
                            if (label != null) stateDescription = label(value)
                            if (!enabled) disabled()
                        },
                )
                if (label != null && inUse) {
                    Bubble(label(value), Modifier.offset { IntOffset(((width - knob) * fraction(value)).roundToInt(), 0) })
                }
            }
        }
        ProvideContentStyle(if (enabled) c.contentPrimary else c.contentStateDisabled) { trailing?.invoke() }
    }
}

/** The value above the knob while dragging, connected with a short stem. Takes no space in the layout. */
@Composable
private fun Bubble(text: String, modifier: Modifier) {
    val c = BaseTheme.colors
    Box(
        modifier.layout { measurable, _ ->
            val placeable = measurable.measure(Constraints())
            layout(0, 0) { placeable.place((Knob.roundToPx() - placeable.width) / 2, 12.dp.roundToPx() - placeable.height) }
        },
        Alignment.TopCenter,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier
                    .background(c.backgroundInversePrimary, CircleShape)
                    .heightIn(min = 48.dp)
                    .widthIn(min = 48.dp)
                    .padding(horizontal = 16.dp),
                Alignment.Center,
            ) { Text(text, color = c.contentInversePrimary, style = BaseTheme.typography.labelMedium, maxLines = 1) }
            Spacer(Modifier.size(4.dp, 22.dp).background(c.backgroundInversePrimary))
        }
    }
}

private fun closest(values: List<Float>, target: Float): Int {
    if (values.size == 1) return 0
    val toStart = abs(values[0] - target)
    val toEnd = abs(values[1] - target)
    return if (toStart < toEnd || (toStart == toEnd && target < values[0])) 0 else 1
}

private fun DrawScope.drawTrack(fractions: List<Float>, steps: Int, knob: Float, enabled: Boolean, c: BaseColors) {
    val line = 2.dp.toPx()
    val ltr = layoutDirection == LayoutDirection.Ltr
    val travel = size.width - knob
    fun x(fraction: Float) = (knob / 2 + travel * fraction).let { if (ltr) it else size.width - it }
    val y = size.height / 2
    val edgeStart = if (ltr) 0f else size.width
    val edgeEnd = size.width - edgeStart
    // With steps, the track breaks at every inner stop.
    val stops = if (steps > 1) (1 until steps).map { x(it.toFloat() / steps) } else emptyList()
    val gap = 2.dp.toPx() * if (ltr) 1 else -1
    val starts = listOf(edgeStart) + stops.map { it + gap }
    val ends = stops.map { it - gap } + edgeEnd
    fun pieces(color: Color, from: Float, to: Float) {
        starts.zip(ends).forEach { (a, b) ->
            val left = maxOf(minOf(a, b), minOf(from, to))
            val right = minOf(maxOf(a, b), maxOf(from, to))
            if (right > left) drawLine(color, Offset(left, y), Offset(right, y), line)
        }
    }
    pieces(c.borderOpaque, edgeStart, edgeEnd)
    // Rounds the two outer ends.
    val on = enabled && fractions.size == 1
    drawCircle(if (on && fractions[0] > 0) c.borderSelected else c.borderOpaque, line / 2, Offset(edgeStart, y))
    drawCircle(if (on && fractions[0] == 1f) c.borderSelected else c.borderOpaque, line / 2, Offset(edgeEnd, y))
    if (enabled) pieces(c.borderSelected, if (fractions.size == 1) edgeStart else x(fractions[0]), x(fractions.last()))
}

internal fun Modifier.knobShadow(): Modifier = this
    .cachedDropShadow(CircleShape, Shadow(8.dp, BaseLightPrimitives.black, offset = DpOffset(0.dp, 3.dp), alpha = 0.15f))
    .cachedDropShadow(CircleShape, Shadow(1.dp, BaseLightPrimitives.black, offset = DpOffset(0.dp, 1.dp), alpha = 0.16f))
    .cachedDropShadow(CircleShape, Shadow(1.dp, BaseLightPrimitives.black, offset = DpOffset(0.dp, 3.dp), alpha = 0.1f))
