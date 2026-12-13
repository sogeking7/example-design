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
import androidx.compose.ui.unit.Dp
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

    /** The spring back after a press: Telegram's 350, with an overshoot of [tension], 1.2 for its large buttons. */
    fun pressOut(tension: Float = ButtonPressTension): FiniteAnimationSpec<Float> = tween(350, easing = Overshoot(tension))

    /** The overshoot of a large button that springs back: Telegram's 1.2. */
    const val ButtonPressTension: Float = 1.2f

    /** How much a small control shrinks while pressed, as Telegram's icon buttons, chips and close buttons: 0.1. */
    const val SmallPressShrink: Float = 0.1f

    /** The overshoot of a small control that springs back: Telegram's 1.5. */
    const val SmallPressTension: Float = 1.5f

    /** How much a tab or a segment shrinks while pressed: Telegram's tab strip, 0.025, tension 1.2. */
    const val TabPressShrink: Float = 0.025f

    /** The overshoot of the button of a snackbar: Telegram's bulletin, 0.02 with a tension of 1.5. */
    const val SnackbarPressTension: Float = 1.5f


    /** A pressed or hovered layer that fades out after the finger lifts. It shows at once when pressed. */
    fun <T> pressRelease(): FiniteAnimationSpec<T> = linear(BaseMotion.timing100)

    /** A color that changes with a state, such as the track of a switch or the dot of a page control. */
    fun <T> colorChange(): FiniteAnimationSpec<T> = linear(BaseMotion.timing200)

    // Selection: a mark that moves to what is chosen. Reduced motion: it jumps. Telegram's values.

    /** The knob of a switch and the colors of its track and knob, together: Telegram's 200, Android's default curve. */
    fun <T> switchToggle(): FiniteAnimationSpec<T> = tween(BaseMotion.timing200, easing = AccelerateDecelerate)

    /** How much a slider's knob grows while held: Telegram's dot goes from 6 to 8. */
    const val KnobHeldScale: Float = 8f / 6f

    /** A slider's knob growing or shrinking: Telegram's 1 dp each 60 ms over 2 dp, so 120, at an even pace. */
    fun knobGrow(): FiniteAnimationSpec<Float> = tween(120, easing = LinearEasing)

    /** A slider's knob jumping to the next step: Telegram's 60, ease out. */
    fun knobStep(): FiniteAnimationSpec<Float> = tween(60, easing = EaseOut)

    /**
     * A field that takes or loses the focus, or turns to an error: Telegram's outlined field moves its outline and colors
     * on a spring of stiffness 500 that does not bounce.
     */
    fun <T> fieldChange(): SpringSpec<T> = spring(dampingRatio = 1f, stiffness = 500f)

    /** The pill behind the picked tab of a bottom bar: Telegram's glass tabs, from 60% of its size and 9% of the ink. */
    const val TabPillStartScale: Float = 0.6f

    /** How strong the pill behind the picked tab is, as a part of the picked ink: Telegram's 0.09. */
    const val TabPillAlpha: Float = 0.09f

    /** The press of a link: Telegram's link ripple grows from the touch in 180, its default curve. */
    fun linkPress(): FiniteAnimationSpec<Float> = tween(180, easing = Ease)

    /** A pressed link lets go: Telegram waits 75 after the ripple is full, then fades in 100. */
    const val LinkReleaseDelayMillis: Long = 75

    /** The fade of a pressed link that lets go: Telegram's 100. */
    fun linkRelease(): FiniteAnimationSpec<Float> = tween(100, easing = LinearEasing)

    /** A title that changes in a bar: Telegram's action bar, 350, ease out quint, the new one from 20 below. */
    fun titleChange(): FiniteAnimationSpec<Float> = tween(350, easing = EaseOutQuint)

    /** How far a changing title moves: Telegram's 20. */
    val TitleTravel: Dp = 20.dp

    /** A row that is turned on or off: its text and controls fade to half and back, Android's 300 that Telegram keeps. */
    fun rowEnable(): FiniteAnimationSpec<Float> = tween(300, easing = AccelerateDecelerate)

    /** The ground of a main switch row that changes: Telegram's circle from the touch, 240, ease out. */
    fun mainSwitchReveal(): FiniteAnimationSpec<Float> = tween(240, easing = EaseOut)

    /** The round check of a row in selection: Telegram's 200, ease out. Fills in the first half, draws the mark in the second. */
    fun rowCheck(): FiniteAnimationSpec<Float> = tween(200, easing = EaseOut)

    /** How long a row that the screen points at shows its press: Telegram's highlightRow, 700. */
    const val RowHighlightMillis: Long = 700

    /** How long a tapped row of a list shows its press before its action runs: Android's pressed time, which Telegram's lists wait. */
    const val RowClickDelayMillis: Long = 64

    /** How far a row of a list must be swiped to arm its action: Telegram's chats, 45% of the width. */
    const val SwipeActionFraction: Float = 0.45f

    /**
     * The circle of an armed swipe action that spreads or draws back: Telegram's 300 for the whole way, at an even pace
     * (the radius itself grows with the square of it), from wherever it is.
     */
    fun swipeReveal(from: Float, on: Boolean): FiniteAnimationSpec<Float> =
        tween((300 * (if (on) 1f - from else from)).toInt().coerceAtLeast(1), easing = LinearEasing)

    /** The bounce of the icon of an armed swipe action: Telegram's 170. */
    fun swipeIconBounce(): FiniteAnimationSpec<Float> = tween(170, easing = LinearEasing)

    /** A swiped row that leaves to do its action: Android's 250 for a swipe, its default curve. */
    fun swipeOut(): FiniteAnimationSpec<Float> = tween(250, easing = AccelerateDecelerate)

    /** A swiped row let go before its action armed, back in place: Telegram's 200. */
    fun swipeCancel(): FiniteAnimationSpec<Float> = tween(BaseMotion.timing200, easing = AccelerateDecelerate)

    /** A value at the end of a row that changes: Telegram's settings rows, 320, ease out quint. */
    fun valueChange(): FiniteAnimationSpec<Float> = tween(320, easing = EaseOutQuint)

    /** How far the characters of a changing value move, as a part of the size of the text: Telegram's 0.55. */
    const val ValueTravel: Float = 0.55f

    /** A loading bar at the end of a row: fades in and out in 150. */
    fun valueLoadingFade(): FiniteAnimationSpec<Float> = tween(BaseMotion.timing150, easing = LinearEasing)

    /** One way of the breath of a row's loading bar, between 60% and full: Telegram's 1000. */
    const val ValueLoadingBreathMillis: Int = 1000

    /** How small a hint starts and ends: Telegram's hints grow from half their size. */
    const val HintStartScale: Float = 0.5f

    /** A hint, tooltip or popover that comes in: Telegram's 350, curve 0.23, 1, 0.32, 1, growing out of its pointer. */
    fun hintShow(): FiniteAnimationSpec<Float> = tween(350, easing = EaseOutQuint)

    /** A hint that leaves: Telegram's 150, the ease of CSS, shrinking back into its pointer. */
    fun hintHide(): FiniteAnimationSpec<Float> = tween(BaseMotion.timing150, easing = Ease)

    /** A number that rolls to its next value: Telegram's counter, 430 with the ease of CSS. Its parts finish halfway. */
    fun countChange(): FiniteAnimationSpec<Float> = tween(430, easing = Ease)

    /** How far the characters of a rolling number move: Telegram's 13. */
    val CountTravel = 13.dp

    /** A counter that grows by one or more swells to this size halfway and comes back, as Telegram's. */
    const val CountSwell: Float = 1.1f

    /** A counter badge that appears: Telegram's 220, growing from nothing with an overshoot of Android's default 2. */
    fun badgeIn(): FiniteAnimationSpec<Float> = tween(220, easing = Overshoot(2f))

    /** A counter badge that goes: Telegram's 150, the ease of CSS, shrinking to nothing. */
    fun badgeOut(): FiniteAnimationSpec<Float> = tween(BaseMotion.timing150, easing = Ease)

    /**
     * Rows of a reorderable list that make room for a dragged row, and the row that lands after the finger lets go:
     * Telegram's 350, curve 0.23, 1, 0.32, 1. Telegram gives the landing Android's own time; the library uses the same.
     */
    fun reorderMove(): FiniteAnimationSpec<Float> = tween(350, easing = EaseOutQuint)

    /**
     * A checkbox that is checked or cleared: Telegram's square checkbox, 300 with Android's default curve. In the first
     * half the color moves to the fill while the inside closes to the center, in the second half the mark draws out of
     * its corner. The fill draws in by up to 1 halfway and back.
     */
    fun checkToggle(): FiniteAnimationSpec<Float> = tween(BaseMotion.timing300, easing = AccelerateDecelerate)

    /** How far the fill of a checkbox draws in, halfway through: Telegram's 1. */
    val CheckBounce = 1.dp

    /** A wheel that comes to rest on a row: Telegram's picker, 800 with a deceleration of 2.5. */
    fun wheelSettle(): FiniteAnimationSpec<Float> = tween(800, easing = Decelerate25)

    /** A wheel that moves to a tapped row: Telegram's 300. */
    fun wheelStep(): FiniteAnimationSpec<Float> = tween(BaseMotion.timing300, easing = Decelerate)

    /** Telegram's picker throws at most an eighth of the fastest fling of the system. */
    const val WheelFlingShare: Float = 1f / 8f

    /** The clear button of a field: Telegram's 180, decelerating. It widens from nothing while it turns from 45°. */
    fun clearButton(): FiniteAnimationSpec<Float> = tween(180, easing = Decelerate1)

    /** A text cursor: Telegram's, shown 500 and hidden 500, without a fade. */
    const val CursorBlinkMillis: Int = 500

    /** A radio button that is selected or cleared: Telegram's 200, Android's default curve. */
    fun radioToggle(): FiniteAnimationSpec<Float> = tween(BaseMotion.timing200, easing = AccelerateDecelerate)

    /** The tile of a segmented control: as the highlight of tabs. */
    fun <T> segmentMove(): FiniteAnimationSpec<T> = selectionMove()

    /** The highlight of tabs after a tap: Telegram's 250, `DEFAULT`. */
    fun <T> selectionMove(): FiniteAnimationSpec<T> = tween(BaseMotion.timing250, easing = Ease)

    /** The scroll that brings the chosen tab into view. */
    fun <T> selectionScroll(): FiniteAnimationSpec<T> = tween(BaseMotion.timing250, easing = Ease)

    // Content reveal: parts that open and close in place. Reduced motion: a fade, or a jump for an icon. Telegram's values.

    /** How long rows that open in place take: Telegram's list rows come and go in 350. */
    const val RevealMillis: Int = 350

    /** An accordion or a step that opens or closes: Telegram's rows, 350, curve 0.23, 1, 0.32, 1. */
    fun <T> revealResize(): FiniteAnimationSpec<T> = tween(RevealMillis, easing = EaseOutQuint)

    /** The chevron of an accordion or a tree view: Telegram's collapse arrow, 340, curve 0.23, 1, 0.32, 1. */
    fun <T> chevronTurn(): FiniteAnimationSpec<T> = tween(340, easing = EaseOutQuint)

    /** The ease of rows that come in: curve 0.23, 1, 0.32, 1. */
    val RevealEasing: Easing get() = EaseOutQuint

    /** A tab of a bottom bar that is picked or left: Telegram's main tabs change color in 320, decelerating. */
    fun <T> tabSelect(): FiniteAnimationSpec<T> = tween(320, easing = Decelerate1)

    /** A count on a floating tab that comes or goes, or turns to an error: Telegram's main tabs, 380, ease out quint. */
    fun <T> tabCounter(): FiniteAnimationSpec<T> = tween(380, easing = EaseOutQuint)

    /** The floating tab bar that grows a little under a long press, and back: Telegram's 380, ease out quint. */
    fun <T> tabBarLift(): FiniteAnimationSpec<T> = tween(380, easing = EaseOutQuint)

    /** How much the floating tab bar grows under a long press: Telegram's 1.9%. */
    const val TabBarLiftScale: Float = 1.019f

    /** The pill that follows the finger over the floating tabs: Android's medium stiffness, low bounce (1500, 0.75). */
    fun tabSlide(): SpringSpec<Float> = spring(dampingRatio = 0.75f, stiffness = 1500f)

    /** A long press on the floating tabs starts the slide after Telegram's three quarters of the system's long press. */
    const val TabSlidePressFraction: Float = 0.75f

    /** After a slide, the pills of the tabs come back Telegram's 450 later. */
    const val TabSlideRestoreMillis: Long = 450L

    /** A floating tab that comes or goes scales from Telegram's 70% while it fades. */
    const val TabAppearScale: Float = 0.7f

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

    /** The pages behind floating tabs after a tap on a tab: Telegram's main tabs, 320, quintic ease out. */
    fun <T> tabPageSlide(): FiniteAnimationSpec<T> = tween(320, easing = QuinticOut)

    /** How far a finger goes sideways before it moves the pages of floating tabs: Telegram's 0.3 cm. */
    val TabPageSlop = 19.dp

    /**
     * The pages of floating tabs let go: Telegram's ViewPagerFixed. With speed, 4 times the time the eased way takes
     * (half the width, plus half of it times sin((part of the width - 0.5) * 0.4712)); without, 100 plus 100 for each
     * width left; between 150 and 600, quintic ease out.
     */
    fun tabPageSettle(remaining: Float, width: Float, speed: Float): FiniteAnimationSpec<Float> {
        val half = width / 2f
        val ratio = (remaining / width.coerceAtLeast(1f)).coerceAtMost(1f)
        val distance = half + half * kotlin.math.sin((ratio - 0.5f) * 0.47123886f)
        val millis = if (speed > 0f) 4 * (1000f * abs(distance / speed)).roundToInt() else ((remaining / width.coerceAtLeast(1f) + 1f) * 100f).toInt()
        return tween(millis.coerceIn(150, 600), easing = QuinticOut)
    }

    // Modal surfaces: sheet, full screen modal, drawer. Reduced motion: [reducedFade].

    /** A sheet, full screen modal or drawer that comes into view: Telegram's 400, ease out quint. */
    fun <T> sheetEnter(): FiniteAnimationSpec<T> = tween(BaseMotion.timing400, easing = EaseOutQuint)

    /** A sheet that opens: Telegram's `BottomSheet`, 400, ease out quint, after its 20 of delay, with its dim. */
    fun <T> sheetOpen(): FiniteAnimationSpec<T> = tween(BaseMotion.timing400, SheetOpenDelayMillis, EaseOutQuint)

    /**
     * A sheet that moves to another of its heights: the spring Telegram's attach sheet changes its height with, no bounce
     * (damping 1), stiffness 1000. It carries on at the speed the finger let go with.
     */
    fun <T> sheetHeight(): FiniteAnimationSpec<T> = spring(dampingRatio = 1f, stiffness = 1000f)

    /**
     * A sheet with several heights that stopped just below its top runs up the rest, as Telegram's attach sheets do with
     * RecyclerView's smooth scroll: 300 plus 300 for each height of the container covered, at most 2000, quintic ease out,
     * (t - 1)^5 + 1, the curve of [QuinticOut].
     */
    fun sheetToTop(distance: Float, container: Float): FiniteAnimationSpec<Float> =
        tween((((distance / container.coerceAtLeast(1f)) + 1f) * 300f).toInt().coerceAtMost(2000), easing = QuinticOut)

    /** Telegram's sheet waits 20 before it opens, when no keyboard is coming. */
    const val SheetOpenDelayMillis: Int = 20

    /** How far past its own height a closing sheet goes: Telegram's 10, plus the navigation bar. */
    val SheetExitOvershoot = 10.dp

    /** A sheet, full screen modal or drawer that leaves: Telegram's 250, ease out. */
    fun <T> sheetExit(): FiniteAnimationSpec<T> = tween(BaseMotion.timing250, easing = EaseOut)

    /** A sheet closed by a tap on one of its items: Telegram's `dismissWithButtonClick`, 180, ease out, the dim with it. */
    fun <T> sheetTapExit(): FiniteAnimationSpec<T> = tween(SheetTapExitMillis, easing = EaseOut)

    /** Telegram's 180 of a sheet closed by a tap on one of its items. */
    const val SheetTapExitMillis: Int = 180

    /** How soon after a tap inside a sheet its closing counts as closed by that tap. */
    const val SheetTapWindowMillis: Long = 300L

    /**
     * A sheet that goes back to a detent after the finger let go: Telegram's 250 for each 0.8 cm of the way, with no floor
     * and no ceiling, its default curve.
     */
    fun sheetSettle(density: Density): FiniteAnimationSpec<Float> =
        DistanceTween(250f / with(density) { SheetDismissDistance.toPx() }, 1, Int.MAX_VALUE, Ease)

    /** How far a sheet must be dragged down to close when the finger lifts slowly: Telegram's 0.8 cm. */
    val SheetDismissDistance = 50.dp

    /** A drawer that goes back after a drag or a cancelled back swipe: as [navigationCancel], over its [width] in pixels. */
    fun drawerCancel(width: Float): FiniteAnimationSpec<Float> =
        DistanceTween(320f / width.coerceAtLeast(1f), 120, 320, AccelerateDecelerate)

    // Scrim.

    /** The scrim that dims the screen behind a surface: with its surface, 400 for a sheet, 100 for a dialog. */
    fun <T> scrimIn(millis: Int = BaseMotion.timing400): FiniteAnimationSpec<T> =
        if (millis == BaseMotion.timing400) tween(millis, SheetOpenDelayMillis, EaseOutQuint) else linear(millis)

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

    /**
     * The shake of something that refuses an input, a dialog or a code: Telegram's `shakeViewSpring`, a kick of 100
     * times its shift each second into a spring of stiffness 600 and Android's default damping, 0.5. In dp.
     */
    fun errorShake(): SpringSpec<Float> = spring(dampingRatio = 0.5f, stiffness = 600f, visibilityThreshold = 0.05f)

    /** How far a text field shakes when it turns to an error: Telegram's 3.5 for its login fields. In dp. */
    const val FieldShakeShift = 3.5f

    /** How far Telegram shakes a dialog: 10 dp. The kick is 100 times this each second. */
    const val DialogShakeShift: Float = 10f

    /** How far Telegram shakes a passcode: 12 dp, the other way at each error. */
    const val CodeShakeShift: Float = 12f

    /** A character of a code that comes in, growing from nothing and rising 20, or goes, shrinking and fading: 150. */
    fun codeCharacter(): FiniteAnimationSpec<Float> = tween(BaseMotion.timing150, easing = AccelerateDecelerate)

    /** How far a character of a code rises while it comes in: Telegram's 20. */
    val CodeCharacterRise = 20.dp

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
