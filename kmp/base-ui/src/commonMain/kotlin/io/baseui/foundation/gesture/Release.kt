package io.baseui.foundation.gesture

import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp

/**
 * Whether a surface that the finger moved toward its closing edge closes when the finger lifts.
 *
 * A fling decides by its direction: faster than [velocityThreshold] toward the edge closes, faster away keeps it open.
 * A slow release closes once the surface moved past half of its [size]. The library's own rule, the one that Compose's
 * anchored drag uses for the sheet: Base gives none.
 *
 * @param moved how far the surface moved toward its edge, from 0 (at rest) to [size].
 * @param velocity the speed of the finger at the release toward the edge, in pixels per second. Negative is away from it.
 */
internal fun closesOnRelease(moved: Float, size: Float, velocity: Float, velocityThreshold: Float): Boolean = when {
    size <= 0f -> false
    velocity >= velocityThreshold -> true
    velocity <= -velocityThreshold -> false
    else -> moved > size / 2f
}

/** The speed above which a release counts as a fling: 125 per second, as Compose's anchored drag has it. */
internal fun Density.flingThreshold(): Float = 125.dp.toPx()
