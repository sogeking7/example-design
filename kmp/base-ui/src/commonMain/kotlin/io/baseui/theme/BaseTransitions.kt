package io.baseui.theme

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.unit.IntOffset

/** Whether the person asked the system for less motion. */
@Composable
internal expect fun systemReducedMotion(): Boolean

internal val LocalReducedMotion: ProvidableCompositionLocal<Boolean> = compositionLocalOf { false }

/**
 * Transitions between screens. Get them from [BaseTheme.transitions] and pick one by how the two screens relate.
 *
 * ```
 * val transitions = BaseTheme.transitions
 * AnimatedContent(screen, transitionSpec = { if (targetState.depth > initialState.depth) transitions.drillForward() else transitions.drillBack() }) { … }
 * ```
 *
 * Navigation libraries that ask for separate transitions can take `targetContentEnter` and `initialContentExit` of the
 * result. Give each screen an opaque background. All of them become a crossfade of 100 milliseconds when the person
 * asked the system for less motion.
 */
@OptIn(ExperimentalAnimationApi::class)
@Immutable
public class BaseTransitions internal constructor(
    private val reducedMotion: Boolean,
    private val ltr: Boolean,
    /** [BaseMotionSpecs.NavigationShift] in pixels. */
    private val shift: Int,
) {
    /** Between unrelated screens, such as the areas of a bottom navigation. One fades out fully before the other fades in. */
    public fun contextChange(): ContentTransform = transform {
        fadeIn(tween(BaseMotion.timing200, BaseMotion.timing200, LinearEasing)) togetherWith fadeOut(linear(BaseMotion.timing100))
    }

    /**
     * From a parent to its child, such as from a list to one of its items: the child comes 48 from the end and fades in,
     * in 150, over the parent that stays still. Telegram's feel, the owner's decision of 2026-12-13; Base slides the
     * whole width in 500. [MotionNavHost][io.baseui.navigation.MotionNavHost] moves the same way and adds the swipe back.
     */
    public fun drillForward(): ContentTransform = transform {
        ContentTransform(
            targetContentEnter = slideInHorizontally(BaseMotionSpecs.navigationPush()) { end(shift) } +
                fadeIn(BaseMotionSpecs.navigationPush()),
            // Stays fully in view under the child until the child is in place, then goes at once.
            initialContentExit = fadeOut(tween(1, BaseMotion.timing150)),
            targetContentZIndex = 1f,
        )
    }

    /** From a child back to its parent: the way back of [drillForward], in 150. */
    public fun drillBack(): ContentTransform = transform {
        ContentTransform(
            targetContentEnter = EnterTransition.None,
            initialContentExit = slideOutHorizontally(BaseMotionSpecs.navigationPop()) { end(shift) } +
                fadeOut(BaseMotionSpecs.navigationPop()),
            targetContentZIndex = -1f,
        )
    }

    /**
     * Fades in the content of a screen that [drillForward] brings in, while its background is opaque from the start.
     *
     * Put it on the content: `Modifier.animateEnterExit(enter = transitions.drillContentEnter, exit = ExitTransition.None)`.
     */
    public val drillContentEnter: EnterTransition =
        if (reducedMotion) EnterTransition.None else fadeIn(tween(BaseMotion.timing200, BaseMotion.timing150, LinearEasing))

    /** Fades out the content of a screen that [drillBack] takes away. The counterpart of [drillContentEnter]. */
    public val drillContentExit: ExitTransition =
        if (reducedMotion) ExitTransition.None else fadeOut(tween(BaseMotion.timing100, BaseMotion.timing150, LinearEasing))

    /**
     * How a page that people drag sideways comes to rest. For a pager:
     * `PagerDefaults.flingBehavior(state, snapAnimationSpec = transitions.dragRelease)`.
     */
    public val dragRelease: AnimationSpec<Float> = BaseMotionSpecs.pageSettle()

    /** To the next screen on the same level, such as the next step of a flow. */
    public fun slideForward(): ContentTransform = transform { slide(1) }

    /** To the previous screen on the same level. */
    public fun slideBack(): ContentTransform = transform { slide(-1) }

    /**
     * From a [io.baseui.components.Placeholder] or progress bar to the loaded content or an error: what was there goes at
     * once, and the content fades in over 500 with no delay. Base gives the 500 and the 0 delay, and its clean fades ask
     * that nothing fades in on top of what fades out.
     */
    public fun loaded(): ContentTransform = transform {
        fadeIn(linear(BaseMotion.timing500)) togetherWith fadeOut(snap())
    }

    private fun slide(direction: Int): ContentTransform {
        val move = BaseMotionSpecs.pageSlide<IntOffset>()
        val fade = linear<Float>(BaseMotion.timing150)
        return slideInHorizontally(move) { direction * end(it) } + fadeIn(fade) togetherWith
            slideOutHorizontally(move) { -direction * end(it) } + fadeOut(fade)
    }

    private fun end(width: Int) = if (ltr) width else -width

    private inline fun transform(full: () -> ContentTransform): ContentTransform =
        if (reducedMotion) fadeIn(linear(BaseMotion.timing100)) togetherWith fadeOut(linear(BaseMotion.timing100)) else full()
}

/** Opacity and color always change at a constant speed in Base. */
internal fun <T> linear(millis: Int): FiniteAnimationSpec<T> = tween(millis, easing = LinearEasing)

/** This transition, or a short fade for people who asked for less motion. */
@Composable
internal fun EnterTransition.orFade(): EnterTransition =
    if (LocalReducedMotion.current) fadeIn(linear(BaseMotion.timing100)) else this

/** This transition, or a short fade for people who asked for less motion. */
@Composable
internal fun ExitTransition.orFade(): ExitTransition =
    if (LocalReducedMotion.current) fadeOut(linear(BaseMotion.timing100)) else this
