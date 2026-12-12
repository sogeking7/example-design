package io.baseui.foundation

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.setProgress
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Makes an element adjustable by screen readers: one swipe up or down changes the value by one [step].
 *
 * Compose turns a swipe into a request for a new value, and guesses the size of the step. The guess is 5% of the range on
 * Android, and the range divided by the number of stops on iOS, which is endless for a value without stops. So a swipe is
 * recognized by the size of its guess, and then moves by the real step. Any other request sets the value it asks for.
 */
internal fun SemanticsPropertyReceiver.adjustable(
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    step: Float,
    stops: Int = 0,
    enabled: Boolean = true,
    onChange: (Float) -> Unit,
) {
    progressBarRangeInfo = ProgressBarRangeInfo(value.coerceIn(range), range, stops)
    if (!enabled) return
    setProgress { requested ->
        onChange(adjusted(value, requested, range, step, stops))
        true
    }
}

internal fun adjusted(value: Float, requested: Float, range: ClosedFloatingPointRange<Float>, step: Float, stops: Int): Float {
    val span = range.endInclusive - range.start
    if (requested.isNaN() || span <= 0f) return value
    val change = requested - value
    val guesses = if (stops == 0) listOf(span / 20) else listOf(span / stops, span / (stops + 1))
    val swiped = requested.isInfinite() || guesses.any { abs(abs(change) - it) < span / 10_000 }
    return when {
        !swiped -> requested
        change > 0 -> value + step
        else -> value - step
    }.coerceIn(range)
}

/** Number of stops between the ends of a range, the way [ProgressBarRangeInfo] counts them. */
internal fun innerStops(span: Float, step: Float): Int = if (step <= 0f) 0 else ((span / step).roundToInt() - 1).coerceAtLeast(0)
