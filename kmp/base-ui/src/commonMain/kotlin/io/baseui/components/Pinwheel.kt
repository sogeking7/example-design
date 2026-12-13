package io.baseui.components

import io.baseui.foundation.singleTouch
import io.baseui.theme.BaseMotionSpecs
import io.baseui.foundation.rememberBaseHaptics
import io.baseui.foundation.BaseHaptic
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.foundation.gestures.ScrollScope
import androidx.compose.foundation.gestures.FlingBehavior
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.animation.core.tween
import androidx.compose.animation.rememberSplineBasedDecay
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.snapping.SnapLayoutInfoProvider
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.snapFlingBehavior
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.baseui.foundation.adjustable
import io.baseui.foundation.focusRing
import io.baseui.theme.BaseMotion
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

/** Type size of a [Pinwheel]. */
public enum class PinwheelSize {
    Small,
    Medium,
}

/**
 * One wheel of a [Pinwheel].
 *
 * @param label what the wheel sets, for screen readers: "Hour".
 * @param items text of the rows.
 * @param selected index of the row in the middle.
 * @param onSelect called when the wheel comes to rest on another row.
 */
@Immutable
public class PinwheelColumn internal constructor(
    public val label: String,
    public val items: List<String>,
    public val selected: Int,
    public val onSelect: (Int) -> Unit,
    internal val clock: Boolean,
) {
    public constructor(label: String, items: List<String>, selected: Int, onSelect: (Int) -> Unit) :
        this(label, items, selected, onSelect, clock = false)
}

private val RowHeight = 38.dp
private val WheelHeight = 214.dp
private val WheelPadding = 24.dp

/**
 * Scrolling wheels that line up one value each. [TimePicker] and [DateTimePicker] are built on it.
 *
 * Tap a row to move it to the middle.
 */
@Composable
public fun Pinwheel(
    columns: List<PinwheelColumn>,
    modifier: Modifier = Modifier,
    size: PinwheelSize = PinwheelSize.Medium,
    enabled: Boolean = true,
) {
    val style = with(BaseTheme.typography) { if (size == PinwheelSize.Medium) headingSmall else headingXSmall }
    BoxWithConstraints(modifier.fillMaxWidth()) {
        // Text keeps the size people set: Base asks not to shrink it. When the wheels need more than the width, the narrow
        // ones keep theirs, the wider ones share the rest, and their values wrap.
        val widths = share(columns.map { columnWidth(it.items, style) }, maxWidth)
        val rowHeight = maxOf(
            RowHeight,
            with(LocalDensity.current) { style.lineHeight.toDp() },
            columns.indices.maxOfOrNull { tallestRow(columns[it].items, style, (widths[it] - WheelPadding).coerceAtLeast(0.dp)) } ?: 0.dp,
        )
        Wheels(columns, widths, style, rowHeight, enabled)
    }
}

@Composable
private fun Wheels(columns: List<PinwheelColumn>, widths: List<Dp>, style: TextStyle, rowHeight: Dp, enabled: Boolean) {
    val c = BaseTheme.colors
    // A row taller than the wheel makes the wheel taller, so that the value in the middle is never cut.
    val height = maxOf(WheelHeight, rowHeight)
    // Hours stay left of the minutes in every language: 5:30. The other wheels follow the direction of the text.
    val clock = columns.filter { it.clock }.run { if (LocalLayoutDirection.current == LayoutDirection.Rtl) reversed() else this }.iterator()
    val placed = columns.map { if (it.clock) clock.next() else it }
    Row(
        modifier = Modifier.semantics { isTraversalGroup = true }.fillMaxWidth().height(height).drawWithContent {
            drawContent()
            // Rows fade out away from the middle: 75% covered next to it, fully at the edges.
            val row = rowHeight.toPx()
            val top = (this.size.height - row) / 2
            val near = c.backgroundPrimary.copy(alpha = 0.75f)
            drawRect(Brush.verticalGradient(listOf(c.backgroundPrimary, near), 0f, top), size = Size(this.size.width, top))
            drawRect(
                Brush.verticalGradient(listOf(near, c.backgroundPrimary), top + row, this.size.height),
                Offset(0f, top + row),
                Size(this.size.width, top),
            )
            val line = 1.dp.toPx()
            drawRect(c.borderOpaque, Offset(0f, top - line), Size(this.size.width, line))
            drawRect(c.borderOpaque, Offset(0f, top + row), Size(this.size.width, line))
        },
        horizontalArrangement = Arrangement.Center,
    ) {
        placed.forEach {
            val place = columns.indexOf(it)
            key(it.label) { Wheel(it, place, widths[place], height, style, rowHeight, enabled) }
        }
    }
}

@Composable
private fun Wheel(column: PinwheelColumn, place: Int, width: Dp, height: Dp, style: TextStyle, rowHeight: Dp, enabled: Boolean) {
    val c = BaseTheme.colors
    val strings = BaseTheme.strings
    val source = remember { MutableInteractionSource() }
    val state = rememberLazyListState(column.selected.coerceIn(column.items.indices))
    val scope = rememberCoroutineScope()
    val current by rememberUpdatedState(column)
    val centered by remember(state) {
        derivedStateOf {
            val info = state.layoutInfo
            val middle = (info.viewportStartOffset + info.viewportEndOffset) / 2
            info.visibleItemsInfo.minByOrNull { abs(it.offset + it.size / 2 - middle) }?.index ?: state.firstVisibleItemIndex
        }
    }
    LaunchedEffect(state) {
        snapshotFlow { state.isScrollInProgress to centered }.collect { (scrolling, index) ->
            if (!scrolling && index != current.selected && index in current.items.indices) current.onSelect(index)
        }
    }
    LaunchedEffect(column.selected, column.items.size) {
        if (!state.isScrollInProgress && centered != column.selected && column.selected in column.items.indices) {
            state.scrollToItem(column.selected)
        }
    }
    // Telegram's picker: a throw is held to an eighth of the system's fastest, and the wheel comes to rest on a row in
    // 800 with a deceleration of 2.5. Each row it passes ticks.
    val decay = rememberSplineBasedDecay<Float>()
    val fastest = LocalViewConfiguration.current.maximumFlingVelocity * BaseMotionSpecs.WheelFlingShare
    val fling = remember(state, decay, fastest) {
        val snap = snapFlingBehavior(SnapLayoutInfoProvider(state, SnapPosition.Center), decay, Settle)
        object : FlingBehavior {
            override suspend fun ScrollScope.performFling(initialVelocity: Float): Float =
                with(snap) { performFling(initialVelocity.coerceIn(-fastest, fastest)) }
        }
    }
    val haptics = rememberBaseHaptics()
    LaunchedEffect(state) {
        var last = centered
        snapshotFlow { centered }.collect {
            if (it != last && state.isScrollInProgress) haptics.perform(BaseHaptic.Selection)
            last = it
        }
    }
    LazyColumn(
        modifier = Modifier
            .width(width)
            .fillMaxHeight()
            // Square corners, as in Base's picture of a focused wheel.
            .focusRing(source, BaseRadius.none)
            .onKeyEvent {
                val by = if (it.key == Key.DirectionDown) 1 else if (it.key == Key.DirectionUp) -1 else return@onKeyEvent false
                if (it.type == KeyEventType.KeyDown && column.selected + by in column.items.indices) column.onSelect(column.selected + by)
                true
            }
            .clearAndSetSemantics {
                contentDescription = column.label
                traversalIndex = place.toFloat()
                val position = strings.itemOf(column.selected + 1, column.items.size)
                stateDescription = "${column.items.getOrElse(column.selected) { "" }}, $position"
                if (!enabled) disabled()
                adjustable(
                    value = column.selected.toFloat(),
                    range = 0f..column.items.lastIndex.coerceAtLeast(1).toFloat(),
                    step = 1f,
                    stops = (column.items.size - 2).coerceAtLeast(0),
                    enabled = enabled,
                ) { column.onSelect(it.roundToInt().coerceIn(column.items.indices)) }
            }
            .focusable(enabled, source),
        state = state,
        userScrollEnabled = enabled,
        contentPadding = PaddingValues(vertical = (height - rowHeight) / 2),
        flingBehavior = fling,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        itemsIndexed(column.items) { index, item ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(rowHeight)
                    .focusProperties { canFocus = false }
                    .singleTouch().clickable(null, null, enabled) {
                        scope.launch {
                            // The tapped row comes to the middle the way a thrown wheel comes to rest.
                            val info = state.layoutInfo
                            val row = info.visibleItemsInfo.firstOrNull { it.index == index }
                            if (row == null) {
                                state.animateScrollToItem(index)
                            } else {
                                val middle = (info.viewportStartOffset + info.viewportEndOffset) / 2
                                state.animateScrollBy((row.offset + row.size / 2 - middle).toFloat(), BaseMotionSpecs.wheelStep())
                            }
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    item,
                    // 12 on both sides, as in the width of the wheel.
                    Modifier.widthIn(max = (width - WheelPadding).coerceAtLeast(0.dp)),
                    color = if (enabled) c.contentPrimary else c.contentStateDisabled,
                    style = style,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

/**
 * Splits [room] between wheels that want [widths]. When they all fit, each gets its own. Otherwise the narrow ones keep theirs
 * and the wider ones get equal shares of what is left.
 */
private fun share(widths: List<Dp>, room: Dp): List<Dp> {
    if (widths.fold(0.dp) { sum, it -> sum + it } <= room) return widths
    val shares = MutableList(widths.size) { 0.dp }
    var left = room
    widths.indices.sortedBy { widths[it] }.forEachIndexed { done, it ->
        shares[it] = minOf(widths[it], left / (widths.size - done))
        left -= shares[it]
    }
    return shares
}

/** Height of the tallest of the longest rows when their text is [width] wide, since lazy lists do not know it up front. */
@Composable
private fun tallestRow(items: List<String>, style: TextStyle, width: Dp): Dp {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    return remember(items, style, density, width) {
        val most = with(density) { width.roundToPx() }.coerceAtLeast(0)
        val tallest = items.sortedByDescending { it.length }.take(8)
            .maxOfOrNull { measurer.measure(it, style, constraints = Constraints(maxWidth = most)).size.height } ?: 0
        with(density) { tallest.toDp() }
    }
}

/** Wide enough for the longest row plus 12 on both sides, since lazy lists do not know their width up front. */
@Composable
private fun columnWidth(items: List<String>, style: TextStyle): Dp {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    return remember(items, style, density) {
        val widest = items.sortedByDescending { it.length }.take(8).maxOfOrNull { measurer.measure(it, style).size.width } ?: 0
        with(density) { widest.toDp() } + WheelPadding
    }
}

/** How a wheel comes to rest on a row: Telegram's picker, 800 with a deceleration of 2.5. */
private val Settle = BaseMotionSpecs.wheelSettle()
