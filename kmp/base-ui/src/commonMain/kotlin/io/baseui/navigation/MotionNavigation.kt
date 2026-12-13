package io.baseui.navigation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.zIndex
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import io.baseui.theme.BaseMotionSpecs
import io.baseui.theme.BaseTheme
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
    /** true for [MotionNavigationState.push], false for a pop or the back gesture. */
    public val forward: Boolean,
    /** true while the finger of a back swipe drives the move. */
    public val byGesture: Boolean,
)

/**
 * The screens of a [MotionNavHost] and the move between them.
 *
 * One value, [transitionProgress], drives a move: both screens take their place from it, so they always move together.
 * A move can be reversed at any moment (a pop during a push, a push of the same screen during its pop): it then turns
 * back from where it is, at its current speed, without a jump. The back swipe of Android and the edge swipe of iOS drive
 * a pop with the finger; it completes or cancels when the finger lifts.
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

    internal class Move<T>(val from: Entry<T>, val to: Entry<T>, val forward: Boolean, val byGesture: Boolean)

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

    /** The screen on top. During a back swipe it stays the one that may leave, until the swipe completes. */
    public val current: T get() = stack.last().value

    /** Whether [pop] has a screen to go back to. */
    public val canGoBack: Boolean get() = stack.size > 1

    /** The move in progress, or null at rest. */
    public val transition: NavigationTransition<T>?
        get() = move?.let { NavigationTransition(it.from.value, it.to.value, it.forward, it.byGesture) }

    /** How far the move in progress has come, from 0 to 1. Read it in a draw or layer lambda, as it changes each frame. */
    public val transitionProgress: Float get() = progress.value

    /** Opens [screen] on top, from the end of the screen. */
    public fun push(screen: T) {
        val to = Entry(nextId++, screen)
        val from = stack.last()
        stack.add(to)
        start(Move(from, to, forward = true, byGesture = false))
    }

    /** Closes the screen on top. Returns false when it is the first one. */
    public fun pop(): Boolean {
        if (!canGoBack) return false
        val from = stack.removeAt(stack.lastIndex)
        start(Move(from, stack.last(), forward = false, byGesture = false))
        return true
    }

    private fun start(next: Move<T>) {
        val scope = scope
        val running = move
        job?.cancel()
        if (scope == null) {
            move = null
            return
        }
        // The same two screens, the other way: turn back from where they are now.
        val reverses = running != null && running.from.id == next.to.id && running.to.id == next.from.id
        val from = if (reverses) 1f - progress.value else 0f
        val velocity = if (reverses) -progress.velocity else 0f
        move = next
        job = scope.launch {
            progress.snapTo(from)
            progress.animateTo(1f, if (reverses) BaseMotionSpecs.navigationSettle() else spec(next.forward), velocity)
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

    // The back swipe. The screen leaves the stack only when the swipe completes.

    internal suspend fun backProgress(fraction: Float) {
        if (move?.byGesture != true) {
            if (!canGoBack) return
            job?.cancel()
            move = Move(stack.last(), stack[stack.lastIndex - 1], forward = false, byGesture = true)
        }
        progress.snapTo(fraction.coerceIn(0f, 1f))
    }

    internal fun backCompleted() {
        val swipe = move
        if (swipe?.byGesture != true) {
            pop()
            return
        }
        stack.removeAt(stack.lastIndex)
        move = Move(swipe.from, swipe.to, forward = false, byGesture = false)
        job = scope?.launch {
            progress.animateTo(1f, BaseMotionSpecs.navigationSettle())
            finish()
        } ?: run {
            finish()
            null
        }
    }

    internal fun backCancelled() {
        if (move?.byGesture != true) return
        job = scope?.launch {
            progress.animateTo(0f, BaseMotionSpecs.navigationSettle())
            finish()
        } ?: run {
            finish()
            null
        }
    }
}

/** Remembers a [MotionNavigationState] that starts at [start]. */
@Composable
public fun <T : Any> rememberMotionNavigationState(start: T): MotionNavigationState<T> = remember { MotionNavigationState(start) }

private object NavHostBackInfo : NavigationEventInfo()

/** The veil over the screen below, as in [io.baseui.theme.BaseTransitions.drillForward]. */
private val Veil = Color.Black.copy(alpha = 0.12f)

/**
 * Shows the screen on top of [state] and moves between screens as Base's drill transition does: the new one comes in
 * from the end over the old one, which moves half as far and darkens under a veil. Push takes 500 and pop 400, both
 * accelerate/decelerate. With reduced motion the screen on top fades in or out over 100 instead.
 *
 * Every screen gets the opaque background of the theme, so nothing shows through during a move. The screens below keep
 * their saved state (scroll position, text in fields) while they wait; a screen that leaves the stack loses it.
 *
 * Back belongs to the host while it can go back. Surfaces above it (sheets, dialogs) take back first.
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
    SideEffect {
        state.scope = scope
        state.reduced = reduced
    }
    DisposableEffect(state) { onDispose { state.scope = null } }
    if (LocalNavigationEventDispatcherOwner.current != null) NavHostBack(state)

    val move = state.move
    // The screen on top of the move, which slides; the other one waits below it.
    val top = move?.let { if (it.forward) it.to else it.from }
    val under = move?.let { if (it.forward) it.from else it.to }
    val shown = if (move == null) listOf(state.stack.last()) else listOf(under!!, top!!)

    Box(modifier.clipToBounds()) {
        shown.forEach { entry ->
            key(entry.id) {
                val onTop = entry === top
                Box(
                    Modifier
                        .fillMaxSize()
                        .zIndex(if (onTop) 1f else 0f)
                        .graphicsLayer {
                            val m = state.move ?: return@graphicsLayer
                            // How far the screen on top has come in: 0 out of sight at the end, 1 in place.
                            val t = if (m.forward) state.progress.value else 1f - state.progress.value
                            val end = if (ltr) size.width else -size.width
                            if (state.reduced) {
                                alpha = if (onTop) t else 1f
                            } else {
                                translationX = if (onTop) end * (1f - t) else -end / 2f * t
                            }
                        }
                        .drawWithContent {
                            drawContent()
                            val m = state.move
                            if (!onTop && m != null && !state.reduced) {
                                val t = if (m.forward) state.progress.value else 1f - state.progress.value
                                drawRect(Veil, alpha = t)
                            }
                        }
                        .background(background),
                ) { holder.SaveableStateProvider(entry.id) { content(entry.value) } }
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

@Composable
private fun <T : Any> NavHostBack(state: MotionNavigationState<T>) {
    val back = rememberNavigationEventState(NavHostBackInfo)
    NavigationBackHandler(
        state = back,
        isBackEnabled = state.canGoBack,
        onBackCancelled = { state.backCancelled() },
        onBackCompleted = { state.backCompleted() },
    )
    LaunchedEffect(back) {
        snapshotFlow { back.transitionState }.collect { transition ->
            if (transition is NavigationEventTransitionState.InProgress) state.backProgress(transition.latestEvent.progress)
        }
    }
}
