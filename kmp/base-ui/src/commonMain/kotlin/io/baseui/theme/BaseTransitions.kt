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
import androidx.compose.animation.unveilIn
import androidx.compose.animation.veilOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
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
public class BaseTransitions internal constructor(private val reducedMotion: Boolean, private val ltr: Boolean) {
    /** Between unrelated screens, such as the areas of a bottom navigation. One fades out fully before the other fades in. */
    public fun contextChange(): ContentTransform = transform {
        fadeIn(tween(BaseMotion.timing200, BaseMotion.timing200, LinearEasing)) togetherWith fadeOut(linear(BaseMotion.timing100))
    }

    /** From a parent to its child, such as from a list to one of its items. */
    public fun drillForward(): ContentTransform = transform {
        val move = inView(BaseMotion.timing500)
        ContentTransform(
            targetContentEnter = slideInHorizontally(move) { end(it) },
            initialContentExit = slideOutHorizontally(move) { -end(it) / 2 } + veilOut(linear(BaseMotion.timing250), Veil),
            targetContentZIndex = 1f,
        )
    }

    /** From a child back to its parent. */
    public fun drillBack(): ContentTransform = transform {
        val move = inView(BaseMotion.timing400)
        ContentTransform(
            targetContentEnter = slideInHorizontally(move) { -end(it) / 2 } + unveilIn(linear(BaseMotion.timing250), Veil),
            initialContentExit = slideOutHorizontally(move) { end(it) },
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
    public val dragRelease: AnimationSpec<Float> = tween(BaseMotion.timing400, easing = BaseMotion.easeDecelerate)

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
        val move = inView(BaseMotion.timing500)
        val fade = tween<Float>(BaseMotion.timing150, BaseMotion.timing150, LinearEasing)
        return slideInHorizontally(move) { direction * end(it) } + fadeIn(fade) togetherWith
            slideOutHorizontally(move) { -direction * end(it) } + fadeOut(fade)
    }

    private fun end(width: Int) = if (ltr) width else -width

    private fun inView(millis: Int) = tween<IntOffset>(millis, easing = BaseMotion.easeAccelerateDecelerate)

    private inline fun transform(full: () -> ContentTransform): ContentTransform =
        if (reducedMotion) fadeIn(linear(BaseMotion.timing100)) togetherWith fadeOut(linear(BaseMotion.timing100)) else full()

    private companion object {
        val Veil = Color.Black.copy(alpha = 0.12f)
    }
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
