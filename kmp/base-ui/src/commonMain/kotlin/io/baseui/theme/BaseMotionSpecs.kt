package io.baseui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

/**
 * The motion of the library's surfaces, named by what moves rather than by a duration and a curve.
 *
 * [BaseMotion] holds the raw durations and curves and is generated from Base's tokens: never edit it by hand. This file is
 * written by hand and only combines them. A component asks for a role here, such as [sheetEnter] or [dialogRise], and
 * never builds its own `tween` for a surface. Then the same change moves the same way everywhere, as the Motion guide asks,
 * and a retuning happens in one place.
 *
 * Kinds of spec, and when each fits:
 * - A `tween` for choreography that runs by itself: entering, leaving, fades. Opacity and color always run linear.
 * - The same `tween` today also settles a drag or a fling ([sheetSettle]). The library's own choice, kept from before:
 *   see docs/foundations/motion.md, "Specs of the library".
 * - A `spring` where a movement has to bounce back, such as [dialogShakeBack].
 *
 * Every role has a reduced-motion form, [reducedFade], which the components pick when [BaseTheme.reducedMotion] is on.
 */
internal object BaseMotionSpecs {
    /** The library's own curve for a sheet that comes up: Base names none for it. */
    private val SheetEnterEasing = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)

    // Feedback that replaces movement for people who asked for less motion.

    /** A crossfade of 100, which replaces every large movement when [BaseTheme.reducedMotion] is on. */
    fun <T> reducedFade(): FiniteAnimationSpec<T> = linear(BaseMotion.timing100)

    // Modal surfaces: sheet, full screen modal, drawer.

    /** A sheet, full screen modal or drawer that comes into view. */
    fun <T> sheetEnter(): FiniteAnimationSpec<T> = tween(BaseMotion.timing400, easing = SheetEnterEasing)

    /** A sheet, full screen modal or drawer that leaves. */
    fun <T> sheetExit(): FiniteAnimationSpec<T> = tween(BaseMotion.timing400, easing = BaseMotion.easeInOutQuinticCurve)

    /** A sheet that comes to rest after a drag, a fling, a back swipe or [io.baseui.components.SheetState.moveTo]. */
    fun <T> sheetSettle(): FiniteAnimationSpec<T> = sheetEnter()

    // Scrim.

    /** The scrim that dims the screen behind a surface. Sheets and drawers take 200, dialogs 100. */
    fun <T> scrimIn(millis: Int = BaseMotion.timing200): FiniteAnimationSpec<T> = linear(millis)

    /** The scrim that goes with its surface. */
    fun <T> scrimOut(): FiniteAnimationSpec<T> = linear(BaseMotion.timing100)

    // Dialog.

    /** The 16 that a dialog rises while it fades in. */
    val dialogRise: FiniteAnimationSpec<IntOffset> = tween(BaseMotion.timing400, easing = BaseMotion.easeDecelerate)

    /** The fade of a dialog, in and out. */
    fun <T> dialogFade(): FiniteAnimationSpec<T> = linear(BaseMotion.timing100)

    /** A dialog whose content changes its height while it shows. */
    val dialogResize: FiniteAnimationSpec<IntSize> = tween(BaseMotion.timing500, easing = BaseMotion.easeAccelerateDecelerate)

    /** The push aside of a dialog that refuses an action. */
    val dialogShakeOut: FiniteAnimationSpec<Float> = linear(50)

    /** How the refusing dialog springs back: stiffness 475, damping 6 and mass 0.4, as Compose counts them for a mass of 1. */
    val dialogShakeBack: SpringSpec<Float> = spring(dampingRatio = 0.218f, stiffness = 1187.5f, visibilityThreshold = 0.1f)
}
