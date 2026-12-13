package io.baseui.components

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.baseui.foundation.says
import io.baseui.theme.BaseMotion
import io.baseui.theme.BaseMotionSpecs
import io.baseui.theme.BaseTheme
import kotlin.math.min
import kotlin.math.roundToInt

/** Diameter, stroke and label size of a [Spinner], [ProgressCircle] or [ProgressPill]. */
public enum class ProgressCircleSize(
    internal val diameter: Dp,
    internal val stroke: Dp,
    internal val pillHeight: Dp,
    internal val pillStroke: Dp,
    internal val pillWidth: Dp,
    internal val pillPadding: Dp,
    internal val gap: Dp,
) {
    /** 24 wide: inside buttons, inputs and rows. */
    Small(24.dp, 3.dp, 26.dp, 2.dp, 64.dp, 13.dp, 12.dp),

    /** 36 wide, the default. */
    Medium(36.dp, 4.dp, 36.dp, 4.dp, 78.dp, 18.dp, 12.dp),

    /** 48 wide. */
    Large(48.dp, 4.dp, 48.dp, 8.dp, 95.dp, 24.dp, 10.dp),

    /** 64 wide: the whole screen is loading. */
    XLarge(64.dp, 4.dp, 48.dp, 8.dp, 95.dp, 24.dp, 16.dp),
}

@Composable
private fun ProgressCircleSize.labelStyle(): TextStyle = with(BaseTheme.typography) {
    when (this@labelStyle) {
        ProgressCircleSize.Small -> labelSmall
        ProgressCircleSize.Medium -> labelMedium
        ProgressCircleSize.Large -> labelLarge
        ProgressCircleSize.XLarge -> headingXSmall
    }
}

/**
 * A ring that spins while something of unknown length is going on.
 *
 * @param label text below the ring, such as "Uploading…".
 * @param color the moving quarter.
 * @param trackColor the rest of the ring.
 */
@Composable
public fun Spinner(
    modifier: Modifier = Modifier,
    size: ProgressCircleSize = ProgressCircleSize.Medium,
    label: String? = null,
    color: Color = BaseTheme.colors.contentAccent,
    trackColor: Color = BaseTheme.colors.backgroundTertiary,
) {
    val loading = BaseTheme.strings.loading
    val spoken = modifier.semantics(mergeDescendants = true) {
        if (label == null) says(loading)
        progressBarRangeInfo = ProgressBarRangeInfo.Indeterminate
    }
    Labeled(spoken, size, label) {
        SpinnerRing(Modifier, size.diameter, size.stroke, color, trackColor)
    }
}

/**
 * A ring that fills up with [progress], clockwise from the top.
 *
 * @param progress from 0 to 1.
 */
@Composable
public fun ProgressCircle(
    progress: Float,
    modifier: Modifier = Modifier,
    size: ProgressCircleSize = ProgressCircleSize.Medium,
    label: String? = null,
    color: Color = BaseTheme.colors.contentAccent,
    trackColor: Color = BaseTheme.colors.backgroundTertiary,
) {
    val strings = BaseTheme.strings
    val value by animateFloatAsState(progress.coerceIn(0f, 1f), BaseMotionSpecs.progressChange())
    Labeled(
        modifier = modifier.semantics(mergeDescendants = true) {
            if (label == null) says(strings.loading)
            stateDescription = strings.percentComplete((progress.coerceIn(0f, 1f) * 100).roundToInt())
            progressBarRangeInfo = ProgressBarRangeInfo(progress.coerceIn(0f, 1f), 0f..1f)
        },
        size = size,
        label = label,
    ) {
        Canvas(Modifier.size(size.diameter)) {
            val width = size.stroke.toPx()
            val arc = Size(this.size.width - width, this.size.height - width)
            val topLeft = Offset(width / 2, width / 2)
            drawArc(trackColor, 0f, 360f, false, topLeft, arc, style = Stroke(width))
            drawArc(color, -90f, value * 360f, false, topLeft, arc, style = Stroke(width))
        }
    }
}

/**
 * A pill whose outline fills up with [progress], around a [label] that shows the percentage by default.
 *
 * @param leading a small picture before the label.
 */
@Composable
public fun ProgressPill(
    progress: Float,
    modifier: Modifier = Modifier,
    size: ProgressCircleSize = ProgressCircleSize.Medium,
    label: String = "${(progress.coerceIn(0f, 1f) * 100).roundToInt()}%",
    color: Color = BaseTheme.colors.contentAccent,
    trackColor: Color = BaseTheme.colors.backgroundTertiary,
    leading: (@Composable () -> Unit)? = null,
) {
    val strings = BaseTheme.strings
    val percent = (progress.coerceIn(0f, 1f) * 100).roundToInt()
    // The state says the percentage already.
    val plain = label == "$percent%"
    val value by animateFloatAsState(progress.coerceIn(0f, 1f), BaseMotionSpecs.progressChange())
    Box(
        modifier = modifier
            .semantics(mergeDescendants = true) {
                progressBarRangeInfo = ProgressBarRangeInfo(progress.coerceIn(0f, 1f), 0f..1f)
                if (plain) says(strings.loading)
                stateDescription = strings.percentComplete(percent)
            }
            .heightIn(min = size.pillHeight)
            .widthIn(min = size.pillWidth)
            .drawWithCache {
                val stroke = size.pillStroke.toPx()
                val half = stroke / 2
                val right = this.size.width - half
                val bottom = this.size.height - half
                val diameter = bottom - half
                val middle = this.size.width / 2
                // Starts at the top center, like the circle.
                val outline = Path().apply {
                    moveTo(middle, half)
                    lineTo(right - diameter / 2, half)
                    arcTo(Rect(right - diameter, half, right, bottom), -90f, 180f, false)
                    lineTo(half + diameter / 2, bottom)
                    arcTo(Rect(half, half, half + diameter, bottom), 90f, 180f, false)
                    close()
                }
                val measure = PathMeasure().apply { setPath(outline, false) }
                val filled = Path()
                onDrawBehind {
                    drawPath(outline, trackColor, style = Stroke(stroke))
                    filled.reset()
                    measure.getSegment(0f, measure.length * value, filled, true)
                    if (value > 0f) drawPath(filled, color, style = Stroke(stroke))
                }
            }
            .padding(horizontal = size.pillPadding),
        contentAlignment = Alignment.Center,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            leading?.invoke()
            Text(label, if (plain) Modifier.clearAndSetSemantics {} else Modifier, BaseTheme.colors.contentPrimary, size.labelStyle(), maxLines = 1)
        }
    }
}

@Composable
private fun Labeled(modifier: Modifier, size: ProgressCircleSize, label: String?, ring: @Composable () -> Unit) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(size.gap),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ring()
        if (label != null) Text(label, color = BaseTheme.colors.contentPrimary, style = size.labelStyle())
    }
}

@Composable
internal fun SpinnerRing(
    modifier: Modifier,
    diameter: Dp,
    stroke: Dp,
    color: Color,
    trackColor: Color,
) {
    // Telegram's spinner: the arc turns once in 2000 while it grows from 4° to 270° in 500 (accelerate) and shrinks back
    // from its tail in 500 (decelerate). Each shrink starts 270° further on, so after 4000 all comes back where it began.
    val time by rememberInfiniteTransition(label = "spinner")
        .animateFloat(0f, SpinnerLoop, infiniteRepeatable(BaseMotionSpecs.spinnerTurn(SpinnerLoop.toInt())), label = "time")
    Canvas(modifier.size(diameter)) {
        val width = stroke.toPx()
        val arc = Size(size.width - width, size.height - width)
        val topLeft = Offset(width / 2, width / 2)
        drawArc(trackColor, 0f, 360f, false, topLeft, arc, style = Stroke(width))
        val t = time
        val cycle = (t / 1000f).toInt()
        val inCycle = t - cycle * 1000f
        val growing = inCycle < 500f
        val turned = 360f * t / BaseMotionSpecs.SpinnerTurnMillis + 270f * (cycle + if (growing) 0 else 1)
        val sweep = if (growing) {
            val u = inCycle / 500f
            4f + 266f * u * u
        } else {
            val u = (inCycle - 500f) / 500f
            4f - 270f * (1f - u) * (1f - u)
        }
        // A negative sweep runs back from its start: draw it forward from its other end.
        val start = if (sweep < 0f) turned + sweep else turned
        drawArc(color, start - 90f, kotlin.math.abs(sweep), false, topLeft, arc, style = Stroke(width))
    }
}

/** The time of one loop of [SpinnerRing], after which it looks as it started: 4 cycles of growth and shrink. */
private const val SpinnerLoop = 4000f
