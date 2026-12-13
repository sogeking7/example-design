package io.baseui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.DurationBasedAnimationSpec
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

/**
 * The motion of the library, named by what moves rather than by a duration and a curve.
 *
 * [BaseMotion] holds the raw durations and curves and is generated from Base's tokens: never edit it by hand. This file is
 * written by hand and only combines them. A component asks for a role here, such as [sheetEnter] or [selectionMove], and
 * never builds its own `tween` or `spring`. Then the same change moves the same way everywhere, as the Motion guide asks,
 * and a retuning happens in one place.
 *
 * The roles fall into the categories of docs/foundations/motion.md, "Specs of the library": feedback, selection, content
 * reveal, navigation (in [BaseTransitions]), modal, gesture settle and loading. Each one names its enter, exit and settle
 * where they differ, and what happens to it with reduced motion.
 *
 * - A `tween` runs choreography that starts by itself: entering, leaving, fades. Opacity and color always run linear.
 * - A `spring` settles what the finger let go of ([sheetSettle]): it starts at the speed of the finger, so the release
 *   never jumps in speed, and a new touch can take over at any moment.
 */
internal object BaseMotionSpecs {
    /** The library's own curve for a sheet that comes up: Base names none for it. */
    private val SheetEnterEasing = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)

    /** The `ease` of CSS, which Base Web gives the switch. */
    private val CssEase = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)

    // Reduced motion.

    /** A crossfade of 100, which replaces every large movement when [BaseTheme.reducedMotion] is on. */
    fun <T> reducedFade(): FiniteAnimationSpec<T> = linear(BaseMotion.timing100)

    /** [spec], or a jump to the end for people who asked for less motion. For small moves that need no fade. */
    fun <T> orSnap(reduced: Boolean, spec: FiniteAnimationSpec<T>): FiniteAnimationSpec<T> = if (reduced) snap() else spec

    // Feedback: an answer to a touch.

    /** A pressed or hovered layer that fades out after the finger lifts. It shows at once when pressed. */
    fun <T> pressRelease(): FiniteAnimationSpec<T> = linear(BaseMotion.timing100)

    /** A color that changes with a state, such as the track of a switch or the dot of a page control. */
    fun <T> colorChange(): FiniteAnimationSpec<T> = linear(BaseMotion.timing200)

    // Selection: a mark that moves to what is chosen. Reduced motion: it jumps.

    /** The knob of a switch. */
    fun <T> switchToggle(): FiniteAnimationSpec<T> = tween(BaseMotion.timing200, easing = CssEase)

    /** The tile of a segmented control. */
    fun <T> segmentMove(): FiniteAnimationSpec<T> = tween(BaseMotion.timing200, easing = BaseMotion.easeOutQuinticCurve)

    /** The highlight of tabs, and other changes of position and size in view: Base's default. */
    fun <T> selectionMove(): FiniteAnimationSpec<T> = tween(BaseMotion.timing500, easing = BaseMotion.easeAccelerateDecelerate)

    /** The scroll that brings the chosen tab into view. */
    fun <T> selectionScroll(): FiniteAnimationSpec<T> = tween(BaseMotion.timing200)

    // Content reveal: parts that open and close in place. Reduced motion: a fade, or a jump for an icon.

    /** An accordion or a step that opens or closes, and the chevron that turns with it. */
    fun <T> revealResize(): FiniteAnimationSpec<T> = tween(BaseMotion.timing500, easing = BaseMotion.easeAccelerateDecelerate)

    /** The chevron of a tree view. */
    fun <T> chevronTurn(): FiniteAnimationSpec<T> = tween(BaseMotion.timing200)

    // Modal surfaces: sheet, full screen modal, drawer. Reduced motion: [reducedFade].

    /** A sheet, full screen modal or drawer that comes into view. */
    fun <T> sheetEnter(): FiniteAnimationSpec<T> = tween(BaseMotion.timing400, easing = SheetEnterEasing)

    /** A sheet, full screen modal or drawer that leaves. */
    fun <T> sheetExit(): FiniteAnimationSpec<T> = tween(BaseMotion.timing400, easing = BaseMotion.easeInOutQuinticCurve)

    /**
     * A sheet or drawer that comes to rest after a drag, a fling, a back swipe or [io.baseui.components.SheetState.moveTo].
     *
     * The library's own: Base gives no motion for a release. A spring without bounce that takes the speed of the finger
     * along. Across a typical distance it comes to rest in a little under half a second, close to the 400 of [sheetEnter].
     */
    fun <T> sheetSettle(): FiniteAnimationSpec<T> = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = SettleStiffness)

    /** Stiffness of [sheetSettle]. Critically damped, so it never overshoots the detent. */
    const val SettleStiffness: Float = 300f

    // Navigation: the drill between a parent and its child, see [BaseTransitions]. Reduced motion: [reducedFade].

    /** The child screen comes in from the end. */
    fun <T> navigationPush(): FiniteAnimationSpec<T> = tween(BaseMotion.timing500, easing = BaseMotion.easeAccelerateDecelerate)

    /** The child screen goes back to the end. */
    fun <T> navigationPop(): FiniteAnimationSpec<T> = tween(BaseMotion.timing400, easing = BaseMotion.easeAccelerateDecelerate)

    /** A move that a back swipe let go of, or one that turns back halfway: the library's own, as [sheetSettle]. */
    fun <T> navigationSettle(): FiniteAnimationSpec<T> = sheetSettle()

    // Scrim.

    /** The scrim that dims the screen behind a surface. Sheets and drawers take 200, dialogs 100. */
    fun <T> scrimIn(millis: Int = BaseMotion.timing200): FiniteAnimationSpec<T> = linear(millis)

    /** The scrim that goes with its surface. */
    fun <T> scrimOut(): FiniteAnimationSpec<T> = linear(BaseMotion.timing100)

    // Dialog. Reduced motion: only the fade.

    /** The 16 that a dialog rises while it fades in. */
    val dialogRise: FiniteAnimationSpec<IntOffset> = tween(BaseMotion.timing400, easing = BaseMotion.easeDecelerate)

    /** The fade of a dialog, in and out. */
    fun <T> dialogFade(): FiniteAnimationSpec<T> = linear(BaseMotion.timing100)

    /** A dialog whose content changes its height while it shows. Reduced motion: the new height at once. */
    val dialogResize: FiniteAnimationSpec<IntSize> = tween(BaseMotion.timing500, easing = BaseMotion.easeAccelerateDecelerate)

    /** The push aside of a dialog that refuses an action. Reduced motion: no shake. */
    val dialogShakeOut: FiniteAnimationSpec<Float> = linear(50)

    /** How the refusing dialog springs back: stiffness 475, damping 6 and mass 0.4, as Compose counts them for a mass of 1. */
    val dialogShakeBack: SpringSpec<Float> = spring(dampingRatio = 0.218f, stiffness = 1187.5f, visibilityThreshold = 0.1f)

    // Loading. Spinners and bars keep moving with reduced motion: they carry information.

    /** A progress bar or circle that moves to a new value. */
    fun <T> progressChange(): FiniteAnimationSpec<T> = tween(BaseMotion.timing500, easing = BaseMotion.easeDecelerate)

    /** One turn of a spinner, at a constant speed. */
    fun <T> spinnerTurn(durationMillis: Int): DurationBasedAnimationSpec<T> = tween(durationMillis, easing = LinearEasing)
}
