package io.baseui.navigation

import io.baseui.theme.BaseLightPrimitives
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.input.pointer.util.addPointerInputChange
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.zIndex
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import io.baseui.foundation.screenCorners
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.baseui.foundation.BaseHaptic
import io.baseui.foundation.BaseHaptics
import io.baseui.foundation.gesture.closesOnRelease
import io.baseui.foundation.rememberBaseHaptics
import io.baseui.theme.BaseMotionSpecs
import io.baseui.theme.BaseTheme
import kotlin.math.abs
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/** A move between two screens of a [MotionNavHost], in progress. */
@Immutable
public class NavigationTransition<T> internal constructor(
    /** The screen that was on top when the move began. */
    public val from: T,
    /** The screen that is on top when the move ends. */
    public val to: T,
    /** true for [MotionNavigationState.push], false for a pop or a swipe back. */
    public val forward: Boolean,
    /** true while a finger drives the move: a swipe back on the screen, or the back gesture of the system. */
    public val byGesture: Boolean,
)

/**
 * The screens of a [MotionNavHost] and the move between them, with the feel of Telegram.
 *
 * One value, [transitionProgress], drives a move: both screens take their look from it. [push] and [pop] are short: the
 * screen on top moves 48 and fades, in 150. A swipe back is long: the screen on top follows the finger across the whole
 * width, the one below lightens under it, and lifting the finger completes or cancels the pop. As in Telegram, a push or
 * a pop that comes while screens move is ignored.
 *
 * ```
 * val nav = rememberMotionNavigationState<Screen>(Screen.Orders)
 * MotionNavHost(nav) { screen ->
 *     when (screen) {
 *         Screen.Orders -> OrderList(onOpen = { nav.push(Screen.Order(it)) })
 *         is Screen.Order -> OrderDetail(screen.id, onBack = { nav.pop() })
 *     }
 * }
 * ```
 */
@Stable
public class MotionNavigationState<T : Any> internal constructor(start: T) {
    internal class Entry<T>(val id: Int, val value: T)

    /** [swipe] moves across the whole width, as a finger does; otherwise the screen moves 48 and fades. */
    internal class Move<T>(val from: Entry<T>, val to: Entry<T>, val forward: Boolean, val byGesture: Boolean, val swipe: Boolean)

    private var nextId = 1
    internal val stack = mutableStateListOf(Entry(0, start))
    internal var move: Move<T>? by mutableStateOf(null)
        private set

    /** 0 at the start of the move, 1 at its end. The host reads it while it draws, never while it composes. */
    internal val progress = Animatable(0f)

    // Set by the host while it is shown. Without a host the stack changes at once.
    internal var scope: CoroutineScope? = null
    internal var reduced = false
    private var job: Job? = null

    /** The screens, from the first to the one on top. */
    public val backStack: List<T> get() = stack.map { it.value }

    /** The screen on top. During a swipe back it stays the one that may leave, until the swipe completes. */
    public val current: T get() = stack.last().value

    /** Whether [pop] has a screen to go back to. */
    public val canGoBack: Boolean get() = stack.size > 1

    /** The move in progress, or null at rest. */
    public val transition: NavigationTransition<T>?
        get() = move?.let { NavigationTransition(it.from.value, it.to.value, it.forward, it.byGesture) }

    /** How far the move in progress has come, from 0 to 1. Read it in a draw or layer lambda, as it changes each frame. */
    public val transitionProgress: Float get() = progress.value

    /**
     * Opens [screen] on top. As in Telegram, nothing happens while screens move: during a push, a pop or a swipe back, so
     * a second tap cannot open a second screen. Returns whether it opened.
     */
    public fun push(screen: T): Boolean {
        if (move != null && scope != null) return false
        val to = Entry(nextId++, screen)
        val from = stack.last()
        stack.add(to)
        start(Move(from, to, forward = true, byGesture = false, swipe = false))
        return true
    }

    /** Closes the screen on top. Returns false when it is the first one, or while screens move, as [push]. */
    public fun pop(): Boolean {
        if (!canGoBack || move != null && scope != null) return false
        val from = stack.removeAt(stack.lastIndex)
        start(Move(from, stack.last(), forward = false, byGesture = false, swipe = false))
        return true
    }

    private fun start(next: Move<T>) {
        val scope = scope
        job?.cancel()
        if (scope == null) {
            move = null
            return
        }
        move = next
        job = scope.launch {
            progress.snapTo(0f)
            progress.animateTo(1f, spec(next.forward))
            finish()
        }
    }

    private fun spec(forward: Boolean): FiniteAnimationSpec<Float> = when {
        reduced -> BaseMotionSpecs.reducedFade()
        forward -> BaseMotionSpecs.navigationPush()
        else -> BaseMotionSpecs.navigationPop()
    }

    private fun finish() {
        move = null
        job = null
    }

    // A swipe back, by a finger on the screen or by the back gesture of the system. The screen leaves the stack only when
    // the swipe completes.

    /**
     * How far the screen [id] is uncovered by a swipe back over it, 0 to 1, or 0 when no swipe moves the screen above it.
     * Telegram tells the screen below the same (`onSlideProgress`), so it can follow the swipe.
     */
    internal fun slideOf(id: Int): Float {
        val m = move ?: return 0f
        if (!m.swipe || m.forward || m.to.id != id) return 0f
        return progress.value
    }

    /** Whether a swipe back may begin now: there is a screen below and nothing else moves. */
    internal val canSwipe: Boolean get() = canGoBack && move == null

    internal suspend fun swipeTo(fraction: Float) {
        if (beginSwipe()) progress.snapTo(fraction.coerceIn(0f, 1f))
    }

    /** [swipeTo] for a pointer handler, which may not suspend on anything but the pointer. */
    internal fun dragTo(fraction: Float) {
        if (beginSwipe()) scope?.launch { progress.snapTo(fraction.coerceIn(0f, 1f)) }
    }

    private fun beginSwipe(): Boolean {
        if (move?.byGesture == true) return true
        if (!canGoBack) return false
        job?.cancel()
        move = Move(stack.last(), stack[stack.lastIndex - 1], forward = false, byGesture = true, swipe = true)
        return true
    }

    internal fun swipeCompleted() {
        val swipe = move
        if (swipe?.byGesture != true) {
            // A back without a swipe, such as the back button: a pop, unless screens already move.
            pop()
            return
        }
        stack.removeAt(stack.lastIndex)
        move = Move(swipe.from, swipe.to, forward = false, byGesture = false, swipe = true)
        settle(1f, BaseMotionSpecs.navigationFinish())
    }

    internal fun swipeCancelled() {
        if (move?.byGesture != true) return
        settle(0f, BaseMotionSpecs.navigationCancel())
    }

    /** Lets go of a swipe by a finger that moved [fraction] of the width and left at [velocity] toward the end. */
    internal fun swipeReleased(fraction: Float, velocity: Float, crossVelocity: Float, width: Float) {
        if (closesOnRelease(fraction * width, width, velocity, crossVelocity)) swipeCompleted() else swipeCancelled()
    }

    private fun settle(target: Float, spec: FiniteAnimationSpec<Float>) {
        val scope = scope
        if (scope == null) {
            finish()
            return
        }
        job = scope.launch {
            progress.animateTo(target, spec)
            finish()
        }
    }
}

/** Remembers a [MotionNavigationState] that starts at [start]. */
@Composable
public fun <T : Any> rememberMotionNavigationState(start: T): MotionNavigationState<T> = remember { MotionNavigationState(start) }

/**
 * How far a swipe back has uncovered the screen that reads it, from 0 (covered, or no swipe) to 1 (the screen above is
 * gone), as Telegram tells the screen below (`onSlideProgress`). Read [progress] in a draw or layer lambda, as it
 * changes each frame:
 *
 * ```
 * val slide = LocalNavigationSlide.current
 * Header(Modifier.graphicsLayer { alpha = 0.6f + 0.4f * slide.progress() })
 * ```
 */
@Stable
public class NavigationSlide internal constructor(public val progress: () -> Float)

/** The [NavigationSlide] of the screen of a [MotionNavHost] that reads it. Outside a host it is always 0. */
public val LocalNavigationSlide: ProvidableCompositionLocal<NavigationSlide> = staticCompositionLocalOf { NavigationSlide { 0f } }

private object NavHostBackInfo : NavigationEventInfo()

private val ShadowColors = listOf(Color.Transparent, BaseLightPrimitives.black.copy(alpha = 0.12f))

/**
 * Shows the screen on top of [state] and moves between screens with the feel of Telegram.
 *
 * - [MotionNavigationState.push] and [MotionNavigationState.pop]: the screen on top moves 48 from the end and fades, in 150;
 *   the one below stays still.
 * - A swipe back: a finger that moves toward the end anywhere on the screen, 0.4 cm and mostly sideways, takes the screen
 *   on top along. The one below lightens from a dim of 38% as the screen leaves it, and a shadow marks the edge. When the
 *   finger lifts, the swipe completes past a third of the width or with a fling of 3500 px/s, else it goes back. A part
 *   inside that scrolls sideways, such as a pager or a slider, keeps its own drag.
 * - The back gesture of the system drives the same swipe with its progress.
 * - Reduced motion: the screen on top fades over 100, also under the finger.
 *
 * Every screen gets the opaque background of the theme. Screens below keep their saved state while they wait; a screen
 * that leaves the stack loses it. Surfaces above the host (sheets, dialogs) take back first.
 */
@Composable
public fun <T : Any> MotionNavHost(
    state: MotionNavigationState<T>,
    modifier: Modifier = Modifier,
    content: @Composable (T) -> Unit,
) {
    val holder = rememberSaveableStateHolder()
    val scope = rememberCoroutineScope()
    val reduced = BaseTheme.reducedMotion
    val ltr = LocalLayoutDirection.current == LayoutDirection.Ltr
    val background = BaseTheme.colors.backgroundPrimary
    val dim = BaseTheme.colors.backgroundOverlay
    SideEffect {
        state.scope = scope
        state.reduced = reduced
    }
    DisposableEffect(state) { onDispose { state.scope = null } }
    if (LocalNavigationEventDispatcherOwner.current != null) NavHostBack(state)

    val move = state.move
    // Telegram hides the keyboard when a screen opens, closes or starts to follow the finger.
    val keyboard = LocalSoftwareKeyboardController.current
    LaunchedEffect(move?.from?.id, move?.to?.id) { if (move != null) keyboard?.hide() }
    // From Android 12 on, Telegram rounds the screen that the finger moves with the corners of the display, in place of a
    // shadow at its edge. Elsewhere it keeps the shadow.
    val corners = screenCorners()
    val rounded = remember(corners) {
        corners?.let {
            RoundedCornerShape(CornerSize(it.topLeft), CornerSize(it.topRight), CornerSize(it.bottomRight), CornerSize(it.bottomLeft))
        }
    }

    // The screen on top of the move, which moves; the other one waits below it.
    val top = move?.let { if (it.forward) it.to else it.from }
    val under = move?.let { if (it.forward) it.from else it.to }
    val shown = if (move == null) listOf(state.stack.last()) else listOf(under!!, top!!)

    Box(modifier.clipToBounds().blockTouchesWhileMoving(state).swipeBack(state, ltr, rememberBaseHaptics())) {
        shown.forEach { entry ->
            key(entry.id) {
                val onTop = entry === top
                Box(
                    Modifier
                        .fillMaxSize()
                        .zIndex(if (onTop) 1f else 0f)
                        .graphicsLayer {
                            val m = state.move ?: return@graphicsLayer
                            if (!onTop) return@graphicsLayer
                            // How far the screen on top is in: 0 away at the end, 1 in place.
                            val t = if (m.forward) state.progress.value else 1f - state.progress.value
                            val end = if (ltr) 1f else -1f
                            when {
                                state.reduced -> alpha = t
                                m.swipe -> {
                                    translationX = end * size.width * (1f - t)
                                    if (rounded != null && t < 1f) {
                                        // The shape is in screen coordinates; it does not turn around in right-to-left.
                                        shape = rounded
                                        clip = true
                                    }
                                }
                                else -> {
                                    translationX = end * BaseMotionSpecs.NavigationShift.toPx() * (1f - t)
                                    alpha = t
                                }
                            }
                        }
                        .drawWithContent {
                            drawContent()
                            val m = state.move ?: return@drawWithContent
                            if (state.reduced || !m.swipe) return@drawWithContent
                            val t = if (m.forward) state.progress.value else 1f - state.progress.value
                            if (onTop) {
                                if (rounded != null) return@drawWithContent
                                // A shadow just outside the edge that leaves. It fades only over the last 20 of the way out.
                                val shadow = BaseMotionSpecs.SwipeShadowWidth.toPx()
                                val alpha = (size.width * t / 20.dp.toPx()).coerceIn(0f, 1f)
                                val x = if (ltr) -shadow else size.width
                                val colors = if (ltr) ShadowColors else ShadowColors.reversed()
                                drawRect(Brush.horizontalGradient(colors, x, x + shadow), Offset(x, 0f), Size(shadow, size.height), alpha)
                            } else {
                                drawRect(dim, alpha = minOf(t, 0.8f))
                            }
                        }
                        .background(background),
                ) {
                    val slide = remember(entry.id) { NavigationSlide { state.slideOf(entry.id) } }
                    CompositionLocalProvider(LocalNavigationSlide provides slide) {
                        holder.SaveableStateProvider(entry.id) { content(entry.value) }
                    }
                }
            }
        }
    }

    // Forget the saved state of screens that left the stack, once nothing shows them.
    val ids = state.stack.map { it.id }.toSet()
    val known = remember { mutableSetOf<Int>() }
    LaunchedEffect(ids, move) {
        if (move != null) return@LaunchedEffect
        (known - ids).forEach { holder.removeState(it) }
        known.retainAll(ids)
        known.addAll(ids)
    }
}

/**
 * Telegram's swipe back from anywhere on the screen. It listens after the content: a part that scrolls sideways takes
 * the drag first, and then the swipe does not start. A vertical drag lets it go too.
 */
private fun <T : Any> Modifier.swipeBack(state: MotionNavigationState<T>, ltr: Boolean, haptics: BaseHaptics): Modifier =
    pointerInput(state, ltr, haptics) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            if (!state.canSwipe) return@awaitEachGesture
            val slop = BaseMotionSpecs.SwipeSlop.toPx()
            val end = if (ltr) 1f else -1f
            val width = size.width.toFloat()
            val line = width * BaseMotionSpecs.SwipeCompleteFraction
            var past = false
            val tracker = VelocityTracker()
            tracker.addPointerInputChange(down)
            var swiping = false
            var released = false
            try {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Main)
                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                    tracker.addPointerInputChange(change)
                    val dx = (change.position.x - down.position.x) * end
                    val dy = abs(change.position.y - down.position.y)
                    if (!change.pressed) {
                        if (swiping) {
                            val velocity = tracker.calculateVelocity()
                            state.swipeReleased(dx.coerceAtLeast(0f) / width, velocity.x * end, velocity.y, width)
                            released = true
                        }
                        break
                    }
                    if (!swiping) {
                        // A part inside took the drag, or the finger goes up or down: not a swipe back.
                        if (change.isConsumed || dy > slop) break
                        if (dx >= slop && dx / 3f > dy && state.canSwipe) swiping = true else continue
                    }
                    change.consume()
                    // A tick where a release starts to complete the swipe, either way across.
                    if ((dx >= line) != past) {
                        past = dx >= line
                        haptics.perform(BaseHaptic.Threshold)
                    }
                    state.dragTo(dx.coerceAtLeast(0f) / width)
                }
            } catch (e: CancellationException) {
                if (swiping && !released) state.swipeCancelled()
                throw e
            }
            if (swiping && !released) state.swipeCancelled()
        }
    }

/**
 * Telegram takes no touch while a screen opens or closes by itself: a second tap cannot open a second screen. A swipe
 * that the finger drives is not blocked, nor the back gesture of the system.
 */
private fun <T : Any> Modifier.blockTouchesWhileMoving(state: MotionNavigationState<T>): Modifier =
    pointerInput(state) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val move = state.move
                if (move != null && !move.byGesture && !move.swipe) event.changes.forEach { it.consume() }
            }
        }
    }

@Composable
private fun <T : Any> NavHostBack(state: MotionNavigationState<T>) {
    val back = rememberNavigationEventState(NavHostBackInfo)
    NavigationBackHandler(
        state = back,
        isBackEnabled = state.canGoBack,
        onBackCancelled = { state.swipeCancelled() },
        onBackCompleted = { state.swipeCompleted() },
    )
    LaunchedEffect(back) {
        snapshotFlow { back.transitionState }.collect { transition ->
            if (transition is NavigationEventTransitionState.InProgress) state.swipeTo(transition.latestEvent.progress)
        }
    }
}
