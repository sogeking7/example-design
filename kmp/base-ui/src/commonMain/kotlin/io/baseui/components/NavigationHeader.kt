package io.baseui.components

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import io.baseui.foundation.withClickSound
import io.baseui.foundation.singleTouch
import io.baseui.theme.BaseMotionSpecs
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.offset
import io.baseui.foundation.baseClickable
import io.baseui.foundation.baseIndication
import io.baseui.foundation.focusRing
import io.baseui.foundation.inverseLayerFor
import io.baseui.foundation.isApplePlatform
import io.baseui.foundation.roomyLines
import io.baseui.theme.BaseElevation
import io.baseui.theme.BaseMotion
import io.baseui.theme.BaseSizing
import io.baseui.theme.BaseTheme
import io.baseui.theme.LocalContentColor
import io.baseui.theme.baseShadow
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * How far a [NavigationHeader] is collapsed. Connect it to the scrolling content with
 * `Modifier.nestedScroll(state.connection)`.
 */
@Stable
public class NavigationHeaderState internal constructor() {
    internal var height by mutableFloatStateOf(0f)
    internal var offset by mutableFloatStateOf(0f)

    // Where the title of the bar sits, from the start and top of the header, in pixels. The bar writes them while it
    // measures, and the header reads them right after in the same pass, so they need no state.
    internal var barTitleStart = 0
    internal var barTitleTop = 0
    internal var barTitleHeight = 0

    // The large title has reached the bar, and the bar's own title shows in its place.
    internal val landed: Boolean get() = height > 0f && offset <= -height

    /** 0 when fully expanded, 1 when fully collapsed. */
    public val collapsedFraction: Float
        get() = if (height == 0f) 0f else (-offset / height).coerceIn(0f, 1f)

    // Called while measuring. A collapsed header stays collapsed when its large title gets another height, as after a
    // rotation or with larger text.
    internal fun measured(newHeight: Float) {
        if (newHeight == height) return
        offset = -collapsedFraction * newHeight
        height = newHeight
    }

    /**
     * Collapses the header before the content scrolls up, and expands it once the content is back at its top. When a
     * drag or fling ends with the header part way, it settles open or shut.
     *
     * Content that fits the screen does not move, and neither does the header: an open header first lets the content
     * scroll one pixel, and collapses only if it did. A list that cannot scroll still reports every drag.
     */
    public val connection: NestedScrollConnection = object : NestedScrollConnection {
        // What an open header took from a drag before it knows whether the content can scroll.
        private var held = 0f

        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            held = 0f
            if (available.y >= 0) return Offset.Zero
            if (offset < 0f || height == 0f) return consume(available.y)
            held = (available.y + 1f).coerceAtMost(0f)
            return Offset(0f, held)
        }

        override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
            if (held < 0f && consumed.y < 0f) consume(held)
            held = 0f
            return if (available.y > 0) consume(available.y) else Offset.Zero
        }

        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
            settle(available.y)
            return Velocity.Zero
        }

        private fun consume(delta: Float): Offset {
            val before = offset
            offset = (offset + delta).coerceIn(-height, 0f)
            return Offset(0f, offset - before)
        }
    }

    // A fast fling decides the way; a slow release goes to the nearer end. The new touch of a drag cancels it.
    private suspend fun settle(velocity: Float) {
        val fraction = collapsedFraction
        if (fraction <= 0f || fraction >= 1f) return
        val open = when {
            velocity > SETTLE_VELOCITY -> true
            velocity < -SETTLE_VELOCITY -> false
            else -> fraction < 0.5f
        }
        animate(offset, if (open) 0f else -height, animationSpec = tween(BaseMotion.timing250, easing = BaseMotion.easeOutCurve)) { value, _ ->
            offset = value
        }
    }

    internal companion object {
        private const val SETTLE_VELOCITY = 600f

        // A header left part way comes back at the nearer end.
        val Saver: Saver<NavigationHeaderState, Any> = listSaver(
            save = { listOf(it.height, if (it.collapsedFraction < 0.5f) 0f else -it.height) },
            restore = { (height, offset) -> NavigationHeaderState().also { it.height = height; it.offset = offset } },
        )
    }
}

/**
 * Creates the state of a [NavigationHeader] that collapses on scroll.
 *
 * It is saved like the position of a list: a screen that people come back to has both as they left them.
 */
@Composable
public fun rememberNavigationHeaderState(): NavigationHeaderState =
    rememberSaveable(saver = NavigationHeaderState.Saver) { NavigationHeaderState() }

/**
 * The bar at the top of a screen with its title, the way back and up to two actions.
 *
 * With a [state], the large title shrinks and moves into the bar as the content scrolls, a line shows under the bar once
 * it is collapsed, and a header left part way settles open or shut. Without a state, the title sits in the bar.
 * The bar is 44 high with a centered title on iOS, and 48 high with the title at the start on Android. It grows with large
 * text.
 *
 * @param navigation a [HeaderIcon] that goes back or closes.
 * @param actions up to two [HeaderIcon]s or one [HeaderTextAction].
 * @param windowInsets space for the status bar.
 * @param containerColor fill from a token, or transparent above a picture. [contentColor] must be readable on it. The
 *   icons and text actions follow it.
 */
@Composable
public fun NavigationHeader(
    title: String,
    modifier: Modifier = Modifier,
    state: NavigationHeaderState? = null,
    windowInsets: WindowInsets = WindowInsets.statusBars,
    containerColor: Color = BaseTheme.colors.backgroundPrimary,
    contentColor: Color = BaseTheme.colors.contentPrimary,
    navigation: (@Composable () -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
) {
    val barHeight = if (isApplePlatform) 44.dp else 48.dp
    // One of the two titles is a heading at any time: the one that people see.
    val inBar by remember(state) { derivedStateOf { state == null || state.collapsedFraction > 0.6f } }
    val bar = @Composable {
        Layout(
            content = {
                CompositionLocalProvider(LocalContentColor provides contentColor) { Box { navigation?.invoke() } }
                // Grows with the text size, and the bar with it. Base cuts the title after one line; large text wraps
                // first. With a state it shows only once the large title has landed in its place, and takes over from it
                // in one step, in the bar's own font, so two never show at once. Before that it gives the place and the
                // heading.
                // Telegram's action bar: a new title comes up from 20 below while the old one leaves 20 up, both fading,
                // in 350, ease out quint.
                TitleSwap(title) { shown, titleModifier, current ->
                    val text = @Composable { m: Modifier ->
                        Heading(
                            text = shown,
                            modifier = m,
                            color = contentColor,
                            style = BaseTheme.typography.labelLarge,
                            maxLines = roomyLines(),
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    text(
                        titleModifier
                            .graphicsLayer { alpha = if (state == null || state.landed) 1f else 0f }
                            .then(if (inBar && current) Modifier else Modifier.clearAndSetSemantics {}),
                    )
                }
                CompositionLocalProvider(LocalContentColor provides contentColor) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        actions?.invoke(this)
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().heightIn(min = barHeight).padding(horizontal = 8.dp),
        ) { (start, label, end), constraints ->
            val loose = constraints.copy(minWidth = 0, minHeight = 0)
            val startItem = start.measure(loose)
            val endItem = end.measure(loose)
            val gap = 8.dp.roundToPx()
            val width = constraints.maxWidth
            // A centered title keeps the same distance on both sides.
            val side = maxOf(startItem.width, endItem.width) + gap
            val room = if (isApplePlatform) width - 2 * side else width - startItem.width - endItem.width - 2 * gap
            val text = label.measure(loose.copy(maxWidth = room.coerceAtLeast(0)))
            val height = maxOf(constraints.minHeight, startItem.height, endItem.height, text.height)
            val x = if (isApplePlatform) (width - text.width) / 2 else startItem.width + gap
            if (state != null) {
                state.barTitleStart = x + 8.dp.roundToPx()
                state.barTitleTop = (height - text.height) / 2
                state.barTitleHeight = text.height
            }
            layout(width, height) {
                startItem.placeRelative(0, (height - startItem.height) / 2)
                endItem.placeRelative(width - endItem.width, (height - endItem.height) / 2)
                text.placeRelative(x, (height - text.height) / 2)
            }
        }
    }
    if (state == null) {
        // 8 under the bar, as under a collapsed header with a state, so that a pressed button's plate does not touch the
        // header's bottom edge.
        Column(
            modifier.fillMaxWidth().background(containerColor).windowInsetsPadding(windowInsets)
                .padding(bottom = BaseSizing.scale300),
        ) { bar() }
        return
    }
    val large = BaseTheme.typography.headingLarge
    val scale = BaseTheme.typography.labelLarge.fontSize.value / large.fontSize.value
    val divider = BaseTheme.colors.borderOpaque
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    Layout(
        content = {
            bar()
            Heading(
                text = title,
                modifier = Modifier.then(if (inBar) Modifier.clearAndSetSemantics {} else Modifier),
                color = contentColor,
                style = large,
                // The large title wraps onto more lines and is never cut; the bar's small title keeps its ellipsis.
                maxLines = Int.MAX_VALUE,
            )
            Box(Modifier.fillMaxWidth().height(1.dp).graphicsLayer { alpha = handover(state.collapsedFraction) }.background(divider))
        },
        modifier = modifier.fillMaxWidth().background(containerColor).windowInsetsPadding(windowInsets),
    ) { (barItem, titleItem, line), constraints ->
        val margin = 16.dp.roundToPx()
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val barPlaced = barItem.measure(loose)
        val text = titleItem.measure(loose.copy(maxWidth = (constraints.maxWidth - 2 * margin).coerceAtLeast(0)))
        // 16 under the large title, collapsing with it.
        val gap = BaseSizing.scale600.roundToPx()
        val row = maxOf(44.dp.roundToPx(), text.height) + gap
        // 8 stay under the bar when collapsed, so a pressed button's plate does not touch the header's bottom edge.
        val rest = BaseSizing.scale300.roundToPx()
        state.measured((row - rest).toFloat())
        val fraction = state.collapsedFraction
        val visible = (row + state.offset).roundToInt().coerceIn(rest, row)
        val linePlaced = line.measure(loose)
        val height = barPlaced.height + visible
        layout(constraints.maxWidth, height) {
            barPlaced.placeRelative(0, 0)
            // From its place under the bar to the place of the bar's title, shrinking from heading to label size.
            val fromTop = barPlaced.height + (row - gap - text.height) / 2f
            val toTop = state.barTitleTop + state.barTitleHeight / 2f - scale * text.height / 2f
            val x = lerp(margin.toFloat(), state.barTitleStart.toFloat(), fraction)
            val y = lerp(fromTop, toTop, fraction)
            val size = lerp(1f, scale, fraction)
            text.placeRelativeWithLayer(x.roundToInt(), y.roundToInt()) {
                transformOrigin = TransformOrigin(if (rtl) 1f else 0f, 0f)
                scaleX = size
                scaleY = size
                alpha = if (state.landed) 0f else 1f
            }
            linePlaced.placeRelative(0, height - linePlaced.height)
        }
    }
}

// The line under the bar shows in the last steps of collapsing.
private fun handover(fraction: Float): Float = ((fraction - 0.85f) / 0.15f).coerceIn(0f, 1f)

private fun lerp(from: Float, to: Float, fraction: Float): Float = from + (to - from) * fraction

/**
 * A header without a bar, whose buttons float over a map or photo.
 *
 * Use [FloatingHeaderButton]s and [FloatingHeaderTextAction]s in it.
 */
@Composable
public fun FloatingHeader(
    modifier: Modifier = Modifier,
    windowInsets: WindowInsets = WindowInsets.statusBars,
    navigation: (@Composable () -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
) {
    Row(
        modifier = modifier.fillMaxWidth().windowInsetsPadding(windowInsets).padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box { navigation?.invoke() }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { actions?.invoke(this) }
    }
}

/** An icon of 20 in a touch target of 48, with a round highlight, for a [NavigationHeader]. */
@Composable
public fun HeaderIcon(icon: ImageVector, contentDescription: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    // The target is wider than the bar is high on iOS. The highlight stays a circle.
    val bar = if (isApplePlatform) 44.dp else 48.dp
    IconTarget(icon, contentDescription, onClick, modifier, height = bar, highlight = bar, size = 20.dp)
}

/** An icon in a touch target that is larger than its round [highlight]. */
@Composable
internal fun IconTarget(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 48.dp,
    highlight: Dp = 36.dp,
    size: Dp = 16.dp,
    tint: Color = LocalContentColor.current,
) {
    val source = remember { MutableInteractionSource() }
    Box(modifier.width(48.dp).height(height).singleTouch().clickable(source, null, role = Role.Button, onClick = withClickSound(onClick)), Alignment.Center) {
        Box(
            modifier = Modifier
                .size(highlight)
                .focusRing(source, CircleShape)
                .clip(CircleShape)
                .indication(source, baseIndication(inverseLayerFor(tint))),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, contentDescription, size = size, tint = tint) }
    }
}

/** A short word such as "Edit" or "Skip" as the action of a [NavigationHeader]. */
@Composable
public fun HeaderTextAction(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val source = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            // The highlight is as wide as the space that the text takes in the bar. That leaves 8 to the edge of the screen,
            // the same as around the round highlight of an icon.
            .heightIn(min = if (isApplePlatform) 44.dp else 48.dp)
            .focusRing(source, CircleShape)
            .clip(CircleShape)
            .baseClickable(source, enabled, Role.Button, inverse = inverseLayerFor(LocalContentColor.current), onClick = onClick)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (enabled) LocalContentColor.current else BaseTheme.colors.contentStateDisabled,
            style = BaseTheme.typography.labelMedium,
            maxLines = 1,
        )
    }
}

/** A round button with a shadow for a [FloatingHeader]. */
@Composable
public fun FloatingHeaderButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = BaseTheme.colors
    val source = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .size(48.dp)
            .focusRing(source, CircleShape)
            .baseShadow(BaseElevation.ShallowBelow, CircleShape)
            .clip(CircleShape)
            .background(c.backgroundPrimary)
            .baseClickable(source, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, contentDescription, size = 20.dp, tint = c.contentPrimary) }
}

/** A short text on a pill with a shadow for a [FloatingHeader], such as a price or "Skip". */
@Composable
public fun FloatingHeaderTextAction(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = BaseTheme.colors
    val source = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .sizeIn(minWidth = 72.dp, minHeight = 48.dp)
            .focusRing(source, CircleShape)
            .baseShadow(BaseElevation.ShallowBelow, CircleShape)
            .clip(CircleShape)
            .background(c.backgroundPrimary)
            .baseClickable(source, role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text, color = c.contentPrimary, style = BaseTheme.typography.labelMedium, maxLines = 1) }
}

/** Keeps the title that leaves while it moves out, and moves the new one in, as Telegram's `setTitleAnimated`. */
@Composable
private fun TitleSwap(title: String, piece: @Composable (text: String, modifier: Modifier, current: Boolean) -> Unit) {
    val reduced = BaseTheme.reducedMotion
    val memo = remember { TitleMemo(title, title) }
    if (memo.current != title) {
        memo.previous = memo.current
        memo.current = title
    }
    val progress = remember(title) { Animatable(if (memo.previous == title || reduced) 1f else 0f) }
    LaunchedEffect(progress) { progress.animateTo(1f, BaseMotionSpecs.titleChange()) }
    val travel = with(LocalDensity.current) { BaseMotionSpecs.TitleTravel.toPx() }
    Box {
        if (progress.value < 1f && memo.previous != title) {
            piece(memo.previous, Modifier.graphicsLayer {
                translationY = -travel * progress.value
                alpha = 1f - progress.value
            }, false)
        }
        piece(title, Modifier.graphicsLayer {
            translationY = travel * (1f - progress.value)
            alpha = progress.value
        }, true)
    }
}

private class TitleMemo(var current: String, var previous: String)
