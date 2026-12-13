package io.baseui.foundation.gesture

import io.baseui.theme.BaseMotionSpecs

/**
 * Whether a surface or screen that the finger moved toward its closing edge goes all the way when the finger lifts.
 *
 * Telegram's rule for its swipe back, which the owner chose for the whole library on 2026-12-13: it completes once it
 * moved past a third of its [size], or when the finger flings it toward the edge faster than 3500 pixels per second. A
 * fling away from the edge does not stop one that is past the third.
 *
 * @param moved how far it moved toward its edge, from 0 (at rest) to [size].
 * @param velocity the speed of the finger at the release toward the edge, in pixels per second. Negative is away from it.
 * @param crossVelocity the speed across, in pixels per second: a fling counts only when it is mostly toward the edge.
 */
internal fun closesOnRelease(moved: Float, size: Float, velocity: Float, crossVelocity: Float = 0f): Boolean = when {
    size <= 0f -> false
    moved >= size * BaseMotionSpecs.SwipeCompleteFraction -> true
    else -> velocity >= BaseMotionSpecs.FlingVelocity && velocity > kotlin.math.abs(crossVelocity)
}
