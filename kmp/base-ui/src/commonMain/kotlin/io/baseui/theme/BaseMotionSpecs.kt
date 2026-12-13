package io.baseui.theme

import androidx.compose.animation.core.AnimationVector
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.DurationBasedAnimationSpec
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.TwoWayConverter
import androidx.compose.animation.core.VectorizedFiniteAnimationSpec
import androidx.compose.animation.core.VectorizedTweenSpec
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * The motion of the library, named by what moves rather than by a duration and a curve.
 *
 * The owner's decision of 2026-12-13: the library moves with the feel of Telegram for Android, not with the timings of
 * Base's motion page. Screens open in 150, sheets close in 250, dialogs grow from 0.9, menus unfold, bulletins spring
 * in, and what the finger lets go of finishes in a time that shrinks with the distance left. The values were read from
 * Telegram's source (`ActionBarLayout`, `BottomSheet`, `AlertDialog`, `ActionBarPopupWindow`, `Bulletin`, `Switch`,
 * `ViewPagerFixed`, `RadialProgressView`, `LineProgressView`); no code of Telegram is copied (it is GPL). Where Telegram
 * has no counterpart (accordion, tree view), Base's values stay. See docs/foundations/motion.md, "Specs of the library".
 *
 * [BaseMotion] holds Base's raw durations and curves and is generated from Base's tokens: never edit it by hand. A
 * component asks for a role here, such as [sheetEnter] or [navigationPush], and never builds its own `tween` or `spring`.
 */
internal object BaseMotionSpecs {
    // Curves.

    /** Telegram's open curve for sheets, its `EASE_OUT_QUINT`. */
    private val EaseOutQuint = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)

    /** Telegram's close curve for sheets, its `EASE_OUT`. */
    private val EaseOut = CubicBezierEasing(0f, 0f, 0.58f, 1f)

    /** Telegram's return curve after a short drag of a sheet, its `DEFAULT`; also the `ease` of CSS. */
    private val Ease = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)

    /** Android's decelerate curve of factor 1.5, which Telegram's screens open and close with. */
    private val Decelerate: Easing = Easing { 1f - (1f - it).pow(3) }

    /** Android's decelerate curve of factor 1. */
    private val Decelerate1: Easing = Easing { 1f - (1f - it) * (1f - it) }

    /** Android's decelerate curve of factor 2.5, which Telegram's dialogs scale with. */
    private val Decelerate25: Easing = Easing { 1f - (1f - it).pow(5) }

    /** Telegram's `EASE_BOTH`. */
    private val EaseBoth = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)

    /** The `easeInQuad` that Telegram's bulletins leave with. */
    private val EaseInQuad: Easing = Easing { it * it }

    /** Android's accelerate curve of factor 1. */
    private val Accelerate: Easing = Easing { it * it }

    /** The quintic ease out that Telegram's pagers settle with. */
    private val QuinticOut: Easing = Easing { 1f - (1f - it).pow(5) }

    /** Android's overshoot curve: it goes a little past the end and settles back. */
    @Suppress("FunctionName")
    private fun Overshoot(tension: Float): Easing = Easing {
        val t = it - 1f
        t * t * ((tension + 1f) * t + tension) + 1f
    }

    /** Android's default for property animations: a cosine from slow to slow. Telegram's swipe back ends with it. */
    private val AccelerateDecelerate: Easing = Easing { (cos((it + 1f) * PI) / 2f + 0.5f).toFloat() }

    // Reduced motion.

    /** A crossfade of 100, which replaces every large movement when [BaseTheme.reducedMotion] is on. */
    fun <T> reducedFade(): FiniteAnimationSpec<T> = linear(BaseMotion.timing100)

    /** [spec], or a jump to the end for people who asked for less motion. For small moves that need no fade. */
    fun <T> orSnap(reduced: Boolean, spec: FiniteAnimationSpec<T>): FiniteAnimationSpec<T> = if (reduced) snap() else spec

    // Feedback: an answer to a touch.

    /** How much a button shrinks while pressed: Telegram's 0.02 for its large buttons. */
    const val ButtonPressShrink: Float = 0.02f

    /** The shrink of a press: Telegram's 80. */
    fun pressIn(): FiniteAnimationSpec<Float> = tween(80, easing = AccelerateDecelerate)

    /** The spring back after a press: Telegram's 350, overshoot of tension 1.2. */
    fun pressOut(): FiniteAnimationSpec<Float> = tween(350, easing = Overshoot(1.2f))


    /** A pressed or hovered layer that fades out after the finger lifts. It shows at once when pressed. */
    fun <T> pressRelease(): FiniteAnimationSpec<T> = linear(BaseMotion.timing100)

    /** A color that changes with a state, such as the track of a switch or the dot of a page control. */
    fun <T> colorChange(): FiniteAnimationSpec<T> = linear(BaseMotion.timing200)

    // Selection: a mark that moves to what is chosen. Reduced motion: it jumps. Telegram's values.

    /** The knob of a switch and the colors of its track and knob, together: Telegram's 200, Android's default curve. */
    fun <T> switchToggle(): FiniteAnimationSpec<T> = tween(BaseMotion.timing200, easing = AccelerateDecelerate)

    /** The tile of a segmented control: as the highlight of tabs. */
    fun <T> segmentMove(): FiniteAnimationSpec<T> = selectionMove()

    /** The highlight of tabs after a tap: Telegram's 250, `DEFAULT`. */
    fun <T> selectionMove(): FiniteAnimationSpec<T> = tween(BaseMotion.timing250, easing = Ease)

    /** The scroll that brings the chosen tab into view. */
    fun <T> selectionScroll(): FiniteAnimationSpec<T> = tween(BaseMotion.timing250, easing = Ease)

    // Content reveal: parts that open and close in place. Reduced motion: a fade, or a jump for an icon. Base's values.

    /** An accordion or a step that opens or closes, and the chevron that turns with it. */
    fun <T> revealResize(): FiniteAnimationSpec<T> = tween(BaseMotion.timing500, easing = BaseMotion.easeAccelerateDecelerate)

    /** The chevron of a tree view. */
    fun <T> chevronTurn(): FiniteAnimationSpec<T> = tween(BaseMotion.timing200)

    // Navigation, as Telegram's screens. Reduced motion: [reducedFade].

    /** How far a screen that opens or closes by itself moves, while it fades. Telegram: 48. */
    val NavigationShift = 48.dp

    /** A screen that opens: from [NavigationShift] toward the start and transparent, to its place, in 150. */
    fun <T> navigationPush(): FiniteAnimationSpec<T> = tween(150, easing = Decelerate)

    /** A screen that closes by itself, the way back of [navigationPush]. */
    fun <T> navigationPop(): FiniteAnimationSpec<T> = tween(150, easing = Decelerate)

    /**
     * A swipe back that completes after the finger lifts: 200 for the whole width, less for what is left, at least 50.
     * In units of progress, 0 to 1.
     */
    fun navigationFinish(): FiniteAnimationSpec<Float> = DistanceTween(200f, 50, 200, AccelerateDecelerate)

    /** A swipe back that is cancelled: 320 for the whole width, less for less, at least 120. In units of progress. */
    fun navigationCancel(): FiniteAnimationSpec<Float> = DistanceTween(320f, 120, 320, AccelerateDecelerate)

    /** The dim over the screen below a swipe back, at most: Telegram's 120 of 255 times 0.8. */
    const val SwipeDimAlpha: Float = 120f / 255f

    /** The part of the width that a swipe back must pass to complete when the finger lifts slowly. Telegram: a third. */
    const val SwipeCompleteFraction: Float = 1f / 3f

    /** The speed, in pixels per second, of a fling that completes a swipe back or closes a surface. Telegram: 3500. */
    const val FlingVelocity: Float = 3500f

    /** How far a finger moves sideways before a swipe back starts: Telegram's 0.4 cm. */
    val SwipeSlop = 25.dp

    /** The shadow at the edge of a screen that the finger moves away. */
    val SwipeShadowWidth = 8.dp

    /** A page that slides to the next one after a tap, a step of a flow or a tab: Telegram's 250, `DEFAULT`. */
    fun <T> pageSlide(): FiniteAnimationSpec<T> = tween(BaseMotion.timing250, easing = Ease)

    /**
     * A page that a finger let go of comes to rest, as Telegram's pagers: quintic ease out, 4 times the time the finger
     * would take at its speed for the way left, between 150 and 600. Without speed 200.
     */
    fun pageSettle(): FiniteAnimationSpec<Float> = VelocityTween(QuinticOut)

    // Modal surfaces: sheet, full screen modal, drawer. Reduced motion: [reducedFade].

    /** A sheet, full screen modal or drawer that comes into view: Telegram's 400, ease out quint. */
    fun <T> sheetEnter(): FiniteAnimationSpec<T> = tween(BaseMotion.timing400, easing = EaseOutQuint)

    /** A sheet, full screen modal or drawer that leaves: Telegram's 250, ease out. */
    fun <T> sheetExit(): FiniteAnimationSpec<T> = tween(BaseMotion.timing250, easing = EaseOut)

    /**
     * A sheet that goes back to a detent after the finger let go: Telegram's 250 for each 0.8 cm, less for a shorter way,
     * at most 250.
     */
    fun sheetSettle(density: Density): FiniteAnimationSpec<Float> =
        DistanceTween(250f / with(density) { SheetDismissDistance.toPx() }, 80, 250, Ease)

    /** How far a sheet must be dragged down to close when the finger lifts slowly: Telegram's 0.8 cm. */
    val SheetDismissDistance = 50.dp

    /** A drawer that goes back after a drag or a cancelled back swipe: as [navigationCancel], over its [width] in pixels. */
    fun drawerCancel(width: Float): FiniteAnimationSpec<Float> =
        DistanceTween(320f / width.coerceAtLeast(1f), 120, 320, AccelerateDecelerate)

    // Scrim.

    /** The scrim that dims the screen behind a surface: with its surface, 400 for a sheet, 100 for a dialog. */
    fun <T> scrimIn(millis: Int = BaseMotion.timing400): FiniteAnimationSpec<T> =
        if (millis == BaseMotion.timing400) tween(millis, easing = EaseOutQuint) else linear(millis)

    /** The scrim that goes with its sheet: 250, ease out. A dialog's goes in 100. */
    fun <T> scrimOut(millis: Int = BaseMotion.timing250): FiniteAnimationSpec<T> =
        if (millis == BaseMotion.timing250) tween(millis, easing = EaseOut) else linear(millis)

    // Dialog, as Telegram's alerts: it grows from 0.9 and fades. Its height changes at once. Reduced motion: only the fade.

    /** How small a dialog is when it starts to come and when it is gone: Telegram's 0.9. */
    const val DialogScale: Float = 0.9f

    /** The scale of a dialog, in and out: Telegram's 220, decelerate 2.5. */
    fun <T> dialogScale(): FiniteAnimationSpec<T> = tween(220, easing = Decelerate25)

    /** The fade of a dialog, in and out: Telegram's 150, decelerate 1.5. */
    fun <T> dialogFade(): FiniteAnimationSpec<T> = tween(BaseMotion.timing150, easing = Decelerate)

    /** The dim behind a dialog, in and out with it: Telegram's 220, ease both. */
    fun <T> dialogDim(): FiniteAnimationSpec<T> = tween(220, easing = EaseBoth)

    /** How dark the dim behind a dialog is: Telegram's 0.5 of black. */
    const val DialogDimAlpha: Float = 0.5f

    /** How dark the dim behind a sheet is: Telegram's 51 of 255. */
    const val SheetDimAlpha: Float = 51f / 255f

    /** The push aside of a dialog that refuses an action. Reduced motion: no shake. */
    val dialogShakeOut: FiniteAnimationSpec<Float> = linear(50)

    /** How the refusing dialog springs back: stiffness 475, damping 6 and mass 0.4, as Compose counts them for a mass of 1. */
    val dialogShakeBack: SpringSpec<Float> = spring(dampingRatio = 0.218f, stiffness = 1187.5f, visibilityThreshold = 0.1f)

    // Loading. Spinners and bars keep moving with reduced motion: they carry information.

    /** A progress bar or circle that moves to a new value: Telegram's 300, decelerate. */
    fun <T> progressChange(): FiniteAnimationSpec<T> = tween(BaseMotion.timing300, easing = Decelerate1)

    /** One turn of Telegram's spinner. */
    const val SpinnerTurnMillis: Int = 2000

    // Menus, as Telegram's popups: the box unfolds from the anchor's side while it fades in, and the options come down 6
    // and fade in one after another. It leaves moving 5 back toward the anchor and fading out.

    /** The unfolding of a menu of [options]: Telegram's 150 and 16 more for each option, Android's default curve. */
    fun <T> menuOpen(options: Int): FiniteAnimationSpec<T> = tween(150 + 16 * options.coerceIn(1, 12), easing = AccelerateDecelerate)

    /** A menu that closes: Telegram's 150. */
    fun <T> menuClose(): FiniteAnimationSpec<T> = tween(BaseMotion.timing150, easing = AccelerateDecelerate)

    /** How far an option comes down while it fades in. */
    val MenuOptionRise = 6.dp

    /** How far a menu moves back toward its anchor while it closes. */
    val MenuCloseShift = 5.dp

    /**
     * How far option [index] of [count] is in when the menu is [progress] open: Telegram's cascade, where each option takes
     * 4 parts of [count] of the time, the first starting at once and the last ending with the menu.
     */
    fun cascade(progress: Float, index: Float, count: Float): Float {
        val wave = (4f / count.coerceAtLeast(1f)).coerceAtMost(1f)
        val offset = index / count.coerceAtLeast(1f) * (1f - wave)
        return ((progress - offset) / wave).coerceIn(0f, 1f)
    }

    // Snackbars and toasts, as Telegram's bulletins.

    /** A bulletin that comes in: Telegram's spring, damping 0.8, stiffness 400. */
    fun <T> bulletinEnter(): FiniteAnimationSpec<T> = spring(dampingRatio = 0.8f, stiffness = 400f)

    /** A bulletin that leaves: Telegram's 175, ease in quad. */
    fun <T> bulletinExit(): FiniteAnimationSpec<T> = tween(175, easing = EaseInQuad)

    /** A bulletin swiped sideways past a third that goes on out: 200, accelerate. */
    fun bulletinSwipeAway(): FiniteAnimationSpec<Float> = tween(BaseMotion.timing200, easing = Accelerate)

    /** A bulletin flung sideways: a soft spring without bounce, stiffness 100, to twice its width. */
    fun bulletinFling(): FiniteAnimationSpec<Float> = spring(dampingRatio = 1f, stiffness = 100f)

    /** A bulletin swiped a little that comes back: 200, Android's default curve. */
    fun bulletinSwipeBack(): FiniteAnimationSpec<Float> = tween(BaseMotion.timing200, easing = AccelerateDecelerate)

    /** The speed in pixels per second of a sideways fling that throws a bulletin away: Telegram's 2000. */
    const val BulletinFlingVelocity: Float = 2000f

    /** How long a short bulletin stays: one line, no button. Telegram's `DURATION_SHORT`. */
    const val BulletinShortMillis: Long = 1500

    /** How long a bulletin with a button or more lines stays: Telegram's `DURATION_LONG`. */
    const val BulletinLongMillis: Long = 2750

    /** One turn of a spinner, at a constant speed. */
    fun <T> spinnerTurn(durationMillis: Int): DurationBasedAnimationSpec<T> = tween(durationMillis, easing = LinearEasing)
}

/**
 * A tween whose time follows the speed the finger left with, as Telegram's pagers settle: 4 times the time the way left
 * would take at that speed, between 150 and 600, or 200 without speed. Only for single floats.
 */
internal class VelocityTween(private val easing: Easing) : FiniteAnimationSpec<Float> {
    override fun <V : AnimationVector> vectorize(converter: TwoWayConverter<Float, V>): VectorizedFiniteAnimationSpec<V> =
        object : VectorizedFiniteAnimationSpec<V> {
            private fun tweenFor(initial: V, target: V, velocity: V): VectorizedTweenSpec<V> {
                val distance = abs((target as AnimationVector1D).value - (initial as AnimationVector1D).value)
                val speed = abs((velocity as AnimationVector1D).value)
                val millis = if (speed > 1f) (4000f * distance / speed).roundToInt().coerceIn(150, 600) else 200
                return VectorizedTweenSpec(millis, 0, easing)
            }

            override fun getValueFromNanos(playTimeNanos: Long, initialValue: V, targetValue: V, initialVelocity: V): V =
                tweenFor(initialValue, targetValue, initialVelocity).getValueFromNanos(playTimeNanos, initialValue, targetValue, initialVelocity)

            override fun getVelocityFromNanos(playTimeNanos: Long, initialValue: V, targetValue: V, initialVelocity: V): V =
                tweenFor(initialValue, targetValue, initialVelocity).getVelocityFromNanos(playTimeNanos, initialValue, targetValue, initialVelocity)

            override fun getDurationNanos(initialValue: V, targetValue: V, initialVelocity: V): Long =
                tweenFor(initialValue, targetValue, initialVelocity).getDurationNanos(initialValue, targetValue, initialVelocity)
        }
}

/**
 * A tween whose time grows with the way left, as Telegram times what the finger let go of: [millisPerUnit] for each
 * unit of distance, between [minMillis] and [maxMillis]. Only for single floats: offsets in pixels or progress.
 */
internal class DistanceTween(
    private val millisPerUnit: Float,
    private val minMillis: Int,
    private val maxMillis: Int,
    private val easing: Easing,
) : FiniteAnimationSpec<Float> {
    override fun <V : AnimationVector> vectorize(converter: TwoWayConverter<Float, V>): VectorizedFiniteAnimationSpec<V> =
        object : VectorizedFiniteAnimationSpec<V> {
            private var cachedMillis = -1
            private var cached: VectorizedTweenSpec<V>? = null

            // The time is fixed by where the animation starts and ends, so every frame of one run uses the same tween.
            private fun tweenFor(initial: V, target: V): VectorizedTweenSpec<V> {
                val distance = abs((target as AnimationVector1D).value - (initial as AnimationVector1D).value)
                val millis = (distance * millisPerUnit).roundToInt().coerceIn(minMillis, maxMillis)
                cached?.let { if (cachedMillis == millis) return it }
                return VectorizedTweenSpec<V>(millis, 0, easing).also {
                    cached = it
                    cachedMillis = millis
                }
            }

            override fun getValueFromNanos(playTimeNanos: Long, initialValue: V, targetValue: V, initialVelocity: V): V =
                tweenFor(initialValue, targetValue).getValueFromNanos(playTimeNanos, initialValue, targetValue, initialVelocity)

            override fun getVelocityFromNanos(playTimeNanos: Long, initialValue: V, targetValue: V, initialVelocity: V): V =
                tweenFor(initialValue, targetValue).getVelocityFromNanos(playTimeNanos, initialValue, targetValue, initialVelocity)

            override fun getDurationNanos(initialValue: V, targetValue: V, initialVelocity: V): Long =
                tweenFor(initialValue, targetValue).getDurationNanos(initialValue, targetValue, initialVelocity)
        }
}
