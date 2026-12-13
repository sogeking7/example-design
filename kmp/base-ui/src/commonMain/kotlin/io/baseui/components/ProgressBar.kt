package io.baseui.components

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.baseui.foundation.says
import io.baseui.theme.BaseMotion
import io.baseui.theme.BaseMotionSpecs
import io.baseui.theme.BaseTheme
import kotlin.math.min
import kotlin.math.roundToInt

/** Thickness of a [ProgressBar]. */
public enum class ProgressBarSize(internal val height: Dp) {
    /** 2 high. The library suggests it below a header or above a button dock; Base ties no place to a size. */
    Small(2.dp),

    /** 4 high, the default. */
    Medium(4.dp),

    /** 8 high. */
    Large(8.dp),
}

/**
 * A bar that fills up with [progress], or that pulses while the progress is unknown.
 *
 * @param progress from 0 to 1, or null when unknown.
 * @param segments splits the bar into steps. Not available for [ProgressBarSize.Small].
 * @param pulseActiveSegment fills the step in progress over and over while the person waits. Needs [segments].
 * @param label centered text below the bar.
 * @param color fill, when blue does not fit: green for a finished order, for example.
 * @param countdown the bar shows time that runs out, so it empties from the start.
 * @param labelAlign where the label goes.
 * @param onPhoto uses colors that stand out on a photo or video.
 */
@Composable
public fun ProgressBar(
    progress: Float?,
    modifier: Modifier = Modifier,
    size: ProgressBarSize = ProgressBarSize.Medium,
    segments: Int = 1,
    label: String? = null,
    onPhoto: Boolean = false,
    pulseActiveSegment: Boolean = false,
    color: Color = Color.Unspecified,
    countdown: Boolean = false,
    labelAlign: TextAlign = TextAlign.Center,
) {
    require(segments >= 1) { "segments must be at least 1" }
    require(segments == 1 || size != ProgressBarSize.Small) { "Base does not support segments in a small progress bar" }
    val c = BaseTheme.colors
    val strings = BaseTheme.strings
    val fill = if (color.isSpecified) color else if (onPhoto) c.contentOnColor else c.contentAccent
    val track = if (onPhoto) c.backgroundAlwaysLight.copy(alpha = 0.6f) else c.backgroundTertiary
    Column(
        modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) {
            progressBarRangeInfo =
                if (progress == null) ProgressBarRangeInfo.Indeterminate else ProgressBarRangeInfo(progress.coerceIn(0f, 1f), 0f..1f)
            if (label == null && segments == 1) says(strings.loading)
            if (progress != null) {
                stateDescription = if (segments > 1) {
                    strings.stepOf((progress * segments).toInt().plus(1).coerceIn(1, segments), segments)
                } else {
                    strings.percentComplete((progress.coerceIn(0f, 1f) * 100).roundToInt())
                }
            }
        },
        verticalArrangement = Arrangement.spacedBy(if (segments > 1) 8.dp else if (size == ProgressBarSize.Small) 12.dp else 14.dp),
    ) {
        if (progress == null) IndeterminateBar(size, fill, track) else DeterminateBar(progress, size, segments, pulseActiveSegment, countdown, fill, track)
        if (label != null) {
            val style = with(BaseTheme.typography) {
                when (size) {
                    ProgressBarSize.Small -> labelSmall
                    ProgressBarSize.Medium -> labelMedium
                    ProgressBarSize.Large -> labelLarge
                }
            }
            val ink = if (onPhoto) c.contentOnColor else c.contentPrimary
            Text(label, Modifier.fillMaxWidth(), color = ink, style = style, textAlign = labelAlign)
        }
    }
}

@Composable
private fun DeterminateBar(progress: Float, size: ProgressBarSize, segments: Int, pulse: Boolean, countdown: Boolean, fill: Color, track: Color) {
    val value by animateFloatAsState(
        progress.coerceIn(0f, 1f),
        BaseMotionSpecs.progressChange(),
    )
    // 0 to 1 fills the active step, 1 to 2 fades it.
    val phase = if (pulse && segments > 1 && progress < 1f) {
        rememberInfiniteTransition(label = "step").animateFloat(0f, 2f, infiniteRepeatable(pulseSpec(BaseMotion.easeOutQuinticCurve)))
    } else {
        null
    }
    Canvas(Modifier.fillMaxWidth().height(size.height)) {
        val gap = 8.dp.toPx()
        val width = (this.size.width - gap * (segments - 1)) / segments
        repeat(segments) { index ->
            val ltr = layoutDirection == LayoutDirection.Ltr
            val left = index * (width + gap)
            val part = (value * segments - index).coerceIn(0f, 1f)
            val x = if (ltr) left else this.size.width - left - width
            fun bar(share: Float, atStart: Boolean, alpha: Float = 1f) {
                val filled = width * share
                drawRect(fill, Offset(if (atStart == ltr) x else x + width - filled, 0f), Size(filled, this.size.height), alpha)
            }
            drawRect(track, Offset(x, 0f), Size(width, this.size.height))
            if (part > 0f) bar(part, atStart = !countdown)
            if (phase != null && index == (progress * segments).toInt()) {
                bar(phase.value.coerceAtMost(1f), atStart = true, alpha = (2 - phase.value).coerceIn(0f, 1f))
            }
        }
    }
}

/** Two phases of 500 milliseconds, each with its own [easing]. */
private fun pulseSpec(easing: Easing) = keyframes {
    durationMillis = BaseMotion.timing1000
    0f at 0 using easing
    1f at BaseMotion.timing500 using easing
    2f at BaseMotion.timing1000
}

/** Color spreads from the center to both sides, then clears from the center to both sides. */
@Composable
private fun IndeterminateBar(size: ProgressBarSize, fill: Color, track: Color) {
    // Quintic ease in and out of Base's Timing page.
    val phase by rememberInfiniteTransition(label = "progress")
        .animateFloat(0f, 2f, infiniteRepeatable(pulseSpec(BaseMotion.easeAccelerateDecelerate)), label = "phase")
    // The two ramps of [pulseAlpha], made once: a frame only moves and stretches them, so the bar allocates nothing
    // while it runs. A new gradient each frame (and a new shader under it) kept the garbage collector busy.
    val rise = remember(fill) { Brush.horizontalGradient(listOf(fill.copy(alpha = 0f), fill)) }
    val fall = remember(fill) { Brush.horizontalGradient(listOf(fill, fill.copy(alpha = 0f))) }
    Canvas(Modifier.fillMaxWidth().height(size.height)) {
        drawRect(track)
        val width = this.size.width
        if (width <= 0f) return@Canvas
        // [pulseAlpha] drawn exactly: a straight ramp at each side and a flat middle, opaque while it spreads (phase up to
        // 1) and clear while it clears.
        val spreading = phase <= 1f
        val ramp = width * if (spreading) 0.5f * (1f - phase) else 0.5f * (2f - phase)
        if (spreading) drawRect(fill, Offset(ramp, 0f), Size(width - 2 * ramp, this.size.height))
        if (ramp > 0f) {
            drawRamp(if (spreading) rise else fall, 0f, ramp)
            drawRamp(if (spreading) fall else rise, width - ramp, ramp)
        }
    }
}

/** Draws [brush], a gradient across the whole bar, squeezed into [width] from [x]: its shader is made once for the bar's size. */
private fun DrawScope.drawRamp(brush: Brush, x: Float, width: Float) {
    withTransform({
        translate(left = x)
        scale(width / size.width, 1f, pivot = Offset.Zero)
    }) { drawRect(brush) }
}

/**
 * Opacity of the pulse at [x] from 0 to 1, a gradient as Base's table gives it. [phase] runs from 0 to 1 while the opaque
 * stop moves from the center to the sides and the transparent stops stay at the sides, and from 1 to 2 while the
 * transparent stop moves from the center to the sides and the opaque stops stay at the sides.
 */
internal fun pulseAlpha(x: Float, phase: Float): Float {
    // Distance from the nearer side, and of the moving stop from that side.
    val fromSide = min(x, 1f - x)
    return if (phase <= 1f) {
        val opaque = 0.5f * (1f - phase)
        if (fromSide >= opaque) 1f else fromSide / opaque
    } else {
        val clear = 0.5f * (2f - phase)
        if (fromSide >= clear) 0f else 1f - fromSide / clear
    }
}
