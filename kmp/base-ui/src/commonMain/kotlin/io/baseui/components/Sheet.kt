package io.baseui.components

import kotlin.math.abs
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.foundation.gestures.snapping.snapFlingBehavior
import androidx.compose.foundation.gestures.snapping.SnapLayoutInfoProvider
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.AnchoredDraggableState
import androidx.compose.foundation.gestures.DraggableAnchors
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.anchoredDraggable
import androidx.compose.foundation.gestures.animateTo
import androidx.compose.foundation.gestures.snapTo
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.dismiss
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.navigationevent.NavigationEventInfo
import androidx.navigationevent.NavigationEventTransitionState
import androidx.navigationevent.compose.LocalNavigationEventDispatcherOwner
import androidx.navigationevent.compose.NavigationBackHandler
import androidx.navigationevent.compose.rememberNavigationEventState
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Close
import io.baseui.foundation.ModalHost
import io.baseui.foundation.isApplePlatform
import io.baseui.foundation.roomyLines
import io.baseui.theme.BaseElevation
import io.baseui.theme.BaseMotion
import io.baseui.theme.BaseTheme
import io.baseui.theme.baseShadow
import io.baseui.theme.BaseMotionSpecs
import io.baseui.theme.orFade
import kotlin.math.max
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

/** A height a [Sheet] can rest at: one of the positions of Base, or a [fraction] of the screen. */
@Immutable
public class SheetDetent private constructor(private val name: String, private val fraction: Float?, internal val gap: Dp?) {
    /** Height for a [screen] with a usable height of [free], or null for the height of the content. */
    internal fun height(screen: Float, free: Float, density: Density): Float? = when {
        gap != null -> free - with(density) { gap.toPx() }
        fraction != null -> (screen * fraction).coerceAtMost(free)
        else -> null
    }

    override fun equals(other: Any?): Boolean = other is SheetDetent && other.name == name
    override fun hashCode(): Int = name.hashCode()
    override fun toString(): String = name

    public companion object {
        /** As high as its content, at most [Top]. */
        public val Content: SheetDetent = SheetDetent("Content", null, null)

        /** 20% of the screen, for a map or page that stays usable behind. */
        public val Collapsed: SheetDetent = fraction(0.2f)

        /** 40% of the screen. */
        public val Middle: SheetDetent = fraction(0.4f)

        /** Up to 60 below the status bar, so that the navigation header behind stays in sight. */
        public val Top: SheetDetent = SheetDetent("Top", null, 60.dp)

        /** Right below the status bar. */
        public val NearFull: SheetDetent = SheetDetent("NearFull", null, 0.dp)

        /** The edge of the screen behind a stacked [FullScreenModal] stays in sight. */
        internal val Stacked: SheetDetent = SheetDetent("Stacked", null, 10.dp)

        /** A part of the screen height. Base allows 10 to 30% for a collapsed sheet and 40 to 80% for the middle. */
        public fun fraction(value: Float): SheetDetent {
            require(value > 0f && value <= 1f) { "fraction must be above 0 and at most 1" }
            return SheetDetent("$value", value, null)
        }
    }
}

/** Remembers the height of a [Sheet] and changes it. */
@Stable
public class SheetState internal constructor(initial: SheetDetent) {
    internal val drag = AnchoredDraggableState<SheetValue>(SheetValue.Hidden)

    /** The height the sheet rests at or moves to. */
    public var detent: SheetDetent by mutableStateOf(initial)
        internal set

    /** Moves the sheet to another of its detents. */
    public suspend fun moveTo(detent: SheetDetent) {
        this.detent = detent
        drag.animateTo(SheetValue.At(detent), BaseMotionSpecs.sheetEnter())
    }
}

internal sealed interface SheetValue {
    data object Hidden : SheetValue

    data class At(val detent: SheetDetent) : SheetValue
}

/** Creates a [SheetState] that opens at [initial]. */
@Composable
public fun rememberSheetState(initial: SheetDetent = SheetDetent.Content): SheetState = remember { SheetState(initial) }

/**
 * A surface that slides up from the bottom over the screen, for a short task or details.
 *
 * ```
 * Sheet(visible = open, onDismissRequest = { open = false }, title = "Payment") {
 *     ListItem("Visa ••••4242", onClick = ::choose)
 * }
 * ```
 *
 * People close it with a swipe down, a tap on the scrim, the back gesture or the action in the header. It moves above the
 * keyboard by itself.
 *
 * Over a map, keep the sheet open and the map usable: pass `modal = false` and place the sheet last in a `Box` that fills
 * the screen.
 *
 * ```
 * Box(Modifier.fillMaxSize()) {
 *     Map()
 *     Sheet(visible = true, onDismissRequest = {}, modal = false, dismissible = false,
 *         state = rememberSheetState(SheetDetent.Middle),
 *         detents = setOf(SheetDetent.Collapsed, SheetDetent.Middle, SheetDetent.Top)) { Rides() }
 * }
 * ```
 *
 * @param detents heights that people can drag the sheet to.
 * @param title shows a header with a divider below it.
 * @param description second line of the header, or the only one.
 * @param leadingAction a tertiary action in the header, such as "Cancel". See [SheetAction].
 * @param grabber the handle at the top, for sheets with several [detents]. A tap on it changes the height.
 * @param progress replaces the divider of the header with a progress bar, for a flow with steps.
 * @param loading replaces the divider with a bar that pulses.
 * @param headerAlignment center or start, for the texts of the header.
 * @param headerMaxLines lines of the title and of the description before they are cut. Base allows 3 at most.
 * @param dismissible whether a swipe, a tap outside or the back gesture closes the sheet.
 * @param modal false shows it without an overlay and keeps the screen behind usable.
 * @param dock buttons that stay at the bottom, usually a [ButtonDock].
 */
@Composable
public fun Sheet(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    state: SheetState = rememberSheetState(),
    detents: Set<SheetDetent> = setOf(state.detent),
    title: String? = null,
    description: String? = null,
    leadingAction: (@Composable () -> Unit)? = null,
    trailingAction: (@Composable () -> Unit)? = null,
    grabber: Boolean = detents.size > 1,
    progress: Float? = null,
    loading: Boolean = false,
    headerAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
    headerMaxLines: Int = 2,
    dismissible: Boolean = true,
    scrollable: Boolean = true,
    modal: Boolean = true,
    dock: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val actions = leadingAction != null || trailingAction != null
    val hasHeader = title != null || description != null || actions || progress != null || loading
    SheetSurface(
        visible = visible,
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        state = state,
        detents = detents,
        paneTitle = title,
        grabber = grabber,
        dismissible = dismissible,
        scrollable = scrollable,
        modal = modal,
        header = if (hasHeader) {
            { SheetHeader(title, description, leadingAction, trailingAction, progress, loading, headerAlignment, headerMaxLines) }
        } else {
            null
        },
        dock = dock,
        content = content,
    )
}

@Composable
private fun SheetSurface(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier,
    state: SheetState,
    detents: Set<SheetDetent>,
    paneTitle: String?,
    grabber: Boolean,
    dismissible: Boolean,
    scrollable: Boolean,
    modal: Boolean,
    header: (@Composable () -> Unit)?,
    dock: (@Composable () -> Unit)?,
    corner: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val currentDismiss by rememberUpdatedState(onDismissRequest)
    val currentVisible by rememberUpdatedState(visible)
    ModalHost(visible, onDismissRequest, dismissOnClickOutside = dismissible, dismissOnBack = dismissible, modal = modal) { transition ->
        val c = BaseTheme.colors
        val density = LocalDensity.current
        val scope = rememberCoroutineScope()
        val shape = RoundedCornerShape(topStart = corner, topEnd = corner)
        val reduced = BaseTheme.reducedMotion
        val entrance by transition.animateFloat({
            if (reduced) BaseMotionSpecs.reducedFade() else if (targetState) BaseMotionSpecs.sheetEnter() else BaseMotionSpecs.sheetExit()
        }) { if (it) 0f else 1f }

        BoxWithConstraints(Modifier.fillMaxSize().imePadding(), Alignment.BottomCenter) {
            val free = constraints.maxHeight.toFloat() - WindowInsets.statusBars.getTop(density)
            // Parts of the screen mean the whole screen, also while the keyboard covers some of it.
            val screen = constraints.maxHeight.toFloat() + WindowInsets.ime.getBottom(density)
            val top = SheetDetent.Top.height(screen, free, density) ?: free
            val limit = detents.maxOf { it.height(screen, free, density) ?: top }.coerceAtLeast(0f)
            var height by remember { mutableIntStateOf(0) }
            fun resting(detent: SheetDetent) = (detent.height(screen, free, density) ?: height.toFloat()).coerceIn(0f, height.toFloat())

            val fill = detents.any { it != SheetDetent.Content }
            // The state outlives the sheet: after a swipe closed it, it still rests at Hidden, and anchors equal to those
            // of the last time do not move it. Then only the scrim would show. So each showing starts at its detent.
            var placed by remember { mutableStateOf(false) }
            LaunchedEffect(height, detents, screen, free, dismissible) {
                if (height == 0) return@LaunchedEffect
                val anchors = DraggableAnchors<SheetValue> {
                    detents.forEach { SheetValue.At(it) at height - resting(it) }
                    if (dismissible) SheetValue.Hidden at height.toFloat()
                }
                state.drag.updateAnchors(anchors, SheetValue.At(state.detent))
                if (!placed) {
                    state.drag.snapTo(SheetValue.At(state.detent))
                    placed = true
                }
            }
            LaunchedEffect(state) {
                snapshotFlow { state.drag.settledValue }.drop(1).collect { value ->
                    when (value) {
                        SheetValue.Hidden -> {
                            currentDismiss()
                            scope.launch {
                                // The app may keep it open, to ask first for example. Then it has to come back.
                                delay(BaseMotion.timing200.toLong())
                                if (currentVisible) state.drag.animateTo(SheetValue.At(state.detent), BaseMotionSpecs.sheetSettle(density))
                            }
                        }
                        is SheetValue.At -> state.detent = value.detent
                    }
                }
            }
            // Without overlay the back gesture belongs to the screen behind.
            if (modal) SheetBack(state, enabled = visible && dismissible, onDismiss = currentDismiss)
            Box(
                modifier = modifier
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .then(with(density) { if (fill) Modifier.height(limit.toDp()) else Modifier.heightIn(max = limit.toDp()) })
                    .onSizeChanged { height = it.height }
                    .offset {
                        val rest = state.drag.offset.let { if (it.isNaN()) 0f else it }
                        IntOffset(0, (if (reduced) rest else rest + (height - rest) * entrance).roundToInt())
                    }
                    .graphicsLayer { alpha = if (reduced) 1 - entrance else 1f }
                    .nestedScroll(remember(state, density) { sheetScroll(state, density) })
                    .anchoredDraggable(
                        state = state.drag,
                        orientation = Orientation.Vertical,
                        flingBehavior = remember(state, density) {
                            snapFlingBehavior(
                                snapLayoutInfoProvider = SheetRelease(state, density),
                                decayAnimationSpec = exponentialDecay(),
                                snapAnimationSpec = BaseMotionSpecs.sheetSettle(density),
                            )
                        },
                    )
                    .baseShadow(BaseElevation.ShallowAbove, shape)
                    .clip(shape)
                    .background(c.backgroundPrimary)
                    .pointerInput(Unit) { detectTapGestures {} }
                    .semantics {
                        isTraversalGroup = true
                        if (paneTitle != null) this.paneTitle = paneTitle
                        if (dismissible) {
                            dismiss {
                                currentDismiss()
                                true
                            }
                        }
                    }
                    .then(if (fill && dock != null) Modifier.keepBottomVisible { state.drag.offset } else Modifier),
            ) {
                if (grabber) {
                    val heights = detents.sortedBy { resting(it) }
                    Grabber(heights, state.detent, (resting(state.detent) / screen * 100).roundToInt()) { scope.launch { state.moveTo(it) } }
                }
                // Lies over the grabber, whose touch area reaches into the header.
                Column(Modifier.fillMaxWidth()) {
                    if (grabber) Spacer(Modifier.height(12.dp))
                    header?.invoke()
                    Column(
                        modifier = Modifier
                            .weight(1f, fill = fill)
                            .fillMaxWidth()
                            .then(if (scrollable) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                            .then(if (dock == null) Modifier.windowInsetsPadding(WindowInsets.navigationBars) else Modifier),
                        content = content,
                    )
                    dock?.invoke()
                }
            }
        }
    }
}

private object SheetBackInfo : NavigationEventInfo()

/**
 * Lets the back swipe of Android and the edge swipe of iOS move the sheet down like a drag: at the end of the swipe it would
 * be out of sight. Completing the swipe closes the sheet as a swipe down does, cancelling it brings the sheet back. A back
 * without a swipe, such as the back button, calls [onDismiss] at once.
 */
@Composable
private fun SheetBack(state: SheetState, enabled: Boolean, onDismiss: () -> Unit) {
    // Hosts without a dispatcher, such as some previews, keep the back handling of the window.
    if (LocalNavigationEventDispatcherOwner.current == null) return
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val back = rememberNavigationEventState(SheetBackInfo)
    // Where the sheet rested when the swipe began. NaN while nobody swipes.
    var from by remember { mutableFloatStateOf(Float.NaN) }
    fun settle(to: SheetValue) {
        from = Float.NaN
        scope.launch { state.drag.animateTo(to, BaseMotionSpecs.sheetSettle(density)) }
    }
    NavigationBackHandler(
        state = back,
        isBackEnabled = enabled,
        onBackCancelled = { if (!from.isNaN()) settle(SheetValue.At(state.detent)) },
        // Settling at Hidden calls the dismiss request, and brings the sheet back when the app keeps it open.
        onBackCompleted = { if (from.isNaN()) onDismiss() else settle(SheetValue.Hidden) },
    )
    LaunchedEffect(back) {
        snapshotFlow { back.transitionState }.collect { transition ->
            if (transition !is NavigationEventTransitionState.InProgress) return@collect
            val hidden = state.drag.anchors.positionOf(SheetValue.Hidden)
            val now = state.drag.offset
            if (hidden.isNaN() || now.isNaN()) return@collect
            if (from.isNaN()) from = now
            state.drag.dispatchRawDelta(from + (hidden - from) * transition.latestEvent.progress - now)
        }
    }
    // The sheet may stop being dismissible in the middle of a swipe. Then it goes back.
    LaunchedEffect(enabled) { if (!enabled && !from.isNaN()) settle(SheetValue.At(state.detent)) }
}

/** Ends the content where the screen ends, so that the dock stays visible while the sheet is not fully open. */
private fun Modifier.keepBottomVisible(hidden: () -> Float): Modifier = layout { measurable, constraints ->
    val below = hidden().let { if (it.isNaN()) 0 else it.roundToInt() }
    val height = (constraints.maxHeight - below).coerceIn(0, constraints.maxHeight)
    val placeable = measurable.measure(constraints.copy(minHeight = height, maxHeight = height))
    layout(placeable.width, constraints.maxHeight) { placeable.place(0, 0) }
}

/**
 * Where a sheet goes when the finger lets go of it, by Telegram's rule for its sheets: a fling of 3500 px/s or more goes
 * on to the next height in its direction, or closes the sheet; a slower release goes on once the sheet moved 0.8 cm (50)
 * from the height it rested at, and comes back otherwise. Compose's own rule, 125 dp/s and half the way, closed sheets
 * on the slightest flick.
 */
internal fun releaseTarget(state: SheetState, density: Density, velocity: Float): SheetValue {
    val drag = state.drag
    val anchors = drag.anchors
    val offset = drag.offset
    val settled = drag.settledValue
    if (offset.isNaN()) return settled
    val far = with(density) { BaseMotionSpecs.SheetDismissDistance.toPx() }
    val rest = anchors.positionOf(settled)
    return when {
        // Down is toward larger offsets: lower heights and then closed.
        velocity >= BaseMotionSpecs.FlingVelocity -> anchors.closestAnchor(offset, searchUpwards = true) ?: anchors.closestAnchor(offset)
        velocity <= -BaseMotionSpecs.FlingVelocity -> anchors.closestAnchor(offset, searchUpwards = false) ?: anchors.closestAnchor(offset)
        rest.isNaN() || abs(offset - rest) <= far -> settled
        else -> {
            val nearest = anchors.closestAnchor(offset)
            if (nearest != null && nearest != settled) nearest else anchors.closestAnchor(rest + if (offset > rest) 1f else -1f, searchUpwards = offset > rest)
        }
    } ?: settled
}

/** Tells the fling of [Modifier.anchoredDraggable] where [releaseTarget] sends the sheet. */
private class SheetRelease(private val state: SheetState, private val density: Density) : SnapLayoutInfoProvider {
    override fun calculateApproachOffset(velocity: Float, decayOffset: Float): Float = 0f

    override fun calculateSnapOffset(velocity: Float): Float {
        val drag = state.drag
        val offset = drag.offset
        if (offset.isNaN()) return 0f
        return drag.anchors.positionOf(releaseTarget(state, density, velocity)) - offset
    }
}

/** Lets a drag on the content first expand the sheet, and shrink it once the content is at its top. */
private fun sheetScroll(state: SheetState, density: Density) = object : NestedScrollConnection {
    override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset =
        if (available.y < 0 && source == NestedScrollSource.UserInput) consume(available.y) else Offset.Zero

    override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset =
        if (source == NestedScrollSource.UserInput) consume(available.y) else Offset.Zero

    override suspend fun onPreFling(available: Velocity): Velocity {
        val rest = state.drag.offset
        val moved = !rest.isNaN() && rest > state.drag.anchors.minPosition()
        if (!moved) return Velocity.Zero
        state.drag.animateTo(releaseTarget(state, density, available.y), BaseMotionSpecs.sheetSettle(density))
        return available
    }

    private fun consume(y: Float): Offset = Offset(0f, if (state.drag.offset.isNaN()) 0f else state.drag.dispatchRawDelta(y))
}

/** The handle. A tap goes to the next height. Screen readers hear the height and can expand or collapse the sheet. */
@Composable
private fun Grabber(heights: List<SheetDetent>, current: SheetDetent, percent: Int, onSelect: (SheetDetent) -> Unit) {
    val strings = BaseTheme.strings
    val index = heights.indexOf(current)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(remember { MutableInteractionSource() }, null, role = Role.Button) { onSelect(heights[(index + 1) % heights.size]) }
            .semantics {
                contentDescription = strings.sheetHeight
                stateDescription = if (percent <= 30) strings.minimized else if (percent < 80) strings.halfScreen else strings.fullScreen
                liveRegion = LiveRegionMode.Polite
                customActions = listOfNotNull(
                    heights.getOrNull(index + 1)?.let { higher ->
                        CustomAccessibilityAction(strings.expand) {
                            onSelect(higher)
                            true
                        }
                    },
                    heights.getOrNull(index - 1)?.let { lower ->
                        CustomAccessibilityAction(strings.collapse) {
                            onSelect(lower)
                            true
                        }
                    },
                )
            }
            .height(48.dp),
        contentAlignment = Alignment.TopCenter,
    ) { Spacer(Modifier.padding(top = 8.dp).size(48.dp, 4.dp).background(BaseTheme.colors.backgroundTertiary, CircleShape)) }
}

@Composable
private fun SheetHeader(
    title: String?,
    description: String?,
    leading: (@Composable () -> Unit)?,
    trailing: (@Composable () -> Unit)?,
    progress: Float?,
    loading: Boolean,
    alignment: Alignment.Horizontal,
    maxLines: Int,
) {
    val c = BaseTheme.colors
    val centered = alignment == Alignment.CenterHorizontally
    val textAlign = if (centered) TextAlign.Center else TextAlign.Start
    val least = if (title == null) 48.dp else if (description == null) 64.dp else 72.dp
    // The line lies on the header, whose height includes it.
    Box {
        Layout(
            content = {
                Column(Modifier.semantics(mergeDescendants = true) { heading() }, horizontalAlignment = alignment) {
                    if (title != null) {
                        Text(title, Modifier, c.contentPrimary, BaseTheme.typography.headingXSmall, textAlign, TextOverflow.Ellipsis, maxLines = maxLines)
                    }
                    if (description != null) {
                        Text(description, Modifier, c.contentSecondary, BaseTheme.typography.paragraphMedium, textAlign, TextOverflow.Ellipsis, maxLines = maxLines)
                    }
                }
                Box { leading?.invoke() }
                Box { trailing?.invoke() }
            },
            modifier = Modifier.fillMaxWidth(),
        ) { measurables, constraints ->
            val edge = 8.dp.roundToPx()
            val third = Constraints(maxWidth = constraints.maxWidth * 2 / 5)
            val start = measurables[1].measure(third)
            val end = measurables[2].measure(third)
            fun side(width: Int) = if (width == 0) 2 * edge else width + 2 * edge
            val both = maxOf(side(start.width), side(end.width))
            val left = if (centered) both else side(start.width)
            val right = if (centered) both else side(end.width)
            val texts = measurables[0].measure(Constraints(maxWidth = (constraints.maxWidth - left - right).coerceAtLeast(0)))
            val height = maxOf(texts.height + 2 * edge, start.height, end.height, least.roundToPx())
            layout(constraints.maxWidth, height) {
                start.placeRelative(edge, (height - start.height) / 2)
                texts.placeRelative(if (centered) (constraints.maxWidth - texts.width) / 2 else left, (height - texts.height) / 2)
                end.placeRelative(constraints.maxWidth - edge - end.width, (height - end.height) / 2)
            }
        }
        if (progress == null && !loading) {
            Spacer(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(2.dp).background(c.borderOpaque))
        } else {
            val strings = BaseTheme.strings
            ProgressBar(
                progress = if (loading) null else progress,
                modifier = Modifier.align(Alignment.BottomCenter).semantics {
                    contentDescription = strings.loading
                    if (!loading && progress != null) stateDescription = strings.percentComplete((progress * 100).roundToInt())
                },
                size = ProgressBarSize.Small,
                color = c.borderAccent,
            )
        }
    }
}

/** A text action for the header of a [Sheet]. */
@Composable
public fun SheetAction(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(text, onClick, modifier, ButtonKind.Tertiary, enabled = enabled)
}

/**
 * A task that takes over the whole screen, such as filling in a form. It slides up from the bottom.
 *
 * @param stacked shows the edge of the previous screen at the top and closes with a swipe down, as iOS does. Android has
 *   no such form, so it is on by default only on iOS.
 * @param dismissible whether the swipe and the back gesture close the modal. Turn it off while entered data would be lost.
 * @param navigation replaces the close button, for example with a back arrow from the second step on.
 * @param actions a second action at the end of the header.
 * @param dock buttons that stay at the bottom, above the keyboard.
 */
@Composable
public fun FullScreenModal(
    visible: Boolean,
    onDismissRequest: () -> Unit,
    title: String,
    modifier: Modifier = Modifier,
    closeLabel: String = BaseTheme.strings.cancel,
    stacked: Boolean = isApplePlatform,
    dismissible: Boolean = true,
    navigation: (@Composable () -> Unit)? = null,
    actions: (@Composable () -> Unit)? = null,
    dock: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val header = @Composable { insets: Modifier ->
        ModalHeader(title, insets, navigation ?: { HeaderIcon(MaterialSymbols.Rounded.Close, closeLabel, onDismissRequest) }, actions)
    }
    if (stacked) {
        SheetSurface(
            visible = visible,
            onDismissRequest = onDismissRequest,
            modifier = modifier,
            state = rememberSheetState(SheetDetent.Stacked),
            detents = setOf(SheetDetent.Stacked),
            paneTitle = title,
            grabber = false,
            dismissible = dismissible,
            scrollable = true,
            modal = true,
            header = { header(Modifier.padding(top = 4.dp)) },
            dock = dock,
            corner = 8.dp,
            content = content,
        )
        return
    }
    ModalHost(visible, onDismissRequest, scrim = false, elevated = false, dismissOnBack = dismissible) { transition ->
        transition.AnimatedVisibility(
            visible = { it },
            enter = slideInVertically(BaseMotionSpecs.sheetEnter()) { it }.orFade(),
            exit = slideOutVertically(BaseMotionSpecs.sheetExit()) { it }.orFade(),
        ) {
            Column(modifier.fillMaxSize().background(BaseTheme.colors.backgroundPrimary).imePadding().semantics { paneTitle = title }) {
                header(Modifier.windowInsetsPadding(WindowInsets.statusBars))
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .then(if (dock == null) Modifier.windowInsetsPadding(WindowInsets.navigationBars) else Modifier),
                    content = content,
                )
                dock?.invoke()
            }
        }
    }
}

@Composable
private fun ModalHeader(title: String, modifier: Modifier, navigation: @Composable () -> Unit, actions: (@Composable () -> Unit)?) {
    // At least 48 high: it grows with large text, and the title gets a second line before it is cut.
    Box(modifier.fillMaxWidth().heightIn(min = 48.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.align(Alignment.CenterStart).padding(start = 8.dp)) { navigation() }
        Heading(
            text = title,
            modifier = Modifier.padding(horizontal = 64.dp),
            color = BaseTheme.colors.contentPrimary,
            style = BaseTheme.typography.labelLarge,
            maxLines = roomyLines(),
            overflow = TextOverflow.Ellipsis,
        )
        Box(Modifier.align(Alignment.CenterEnd).padding(end = 8.dp)) { actions?.invoke() }
    }
}
