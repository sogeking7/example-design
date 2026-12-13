package io.baseui.components

import io.baseui.foundation.withClickSound
import io.baseui.foundation.singleTouch
import io.baseui.foundation.pressBounce
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.baseui.foundation.baseIndication
import io.baseui.foundation.focusRing
import io.baseui.foundation.says
import io.baseui.theme.BaseBreakpoints
import io.baseui.theme.BaseMotionSpecs
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme
import kotlin.math.min

/**
 * One tab of [Tabs].
 *
 * @param badge a [NotificationBadge] or [HintBadge] after the label.
 * @param badgeDescription what the badge means, for screen readers: "new items".
 */
@Immutable
public class Tab(
    public val label: String,
    public val icon: ImageVector? = null,
    public val enabled: Boolean = true,
    public val badge: (@Composable () -> Unit)? = null,
    public val badgeDescription: String? = null,
)

/**
 * Switches between related views on the same screen.
 *
 * Up to four tabs share the width of a phone equally when their labels fit. More tabs, longer labels and wide screens get
 * tabs as wide as their label, which scroll sideways when they do not fit.
 *
 * @param pageOffset how far the pages below have been dragged from [selected], from -1 to 1, read each frame (a pager's
 *   `currentPageOffsetFraction`). With it the line under the tabs follows the finger between two tabs, as Telegram's
 *   tabs over its pages do, instead of moving once the page has changed.
 * @param contentPadding space before the first of the scrolling tabs. With the margin of the screen minus 16, the first
 *   label lines up with the content below. The last tab ends at the edge of the screen.
 */
@Composable
public fun Tabs(
    tabs: List<Tab>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: Dp = 0.dp,
    pageOffset: (() -> Float)? = null,
) {
    if (tabs.isEmpty()) return
    val c = BaseTheme.colors
    val reduced = BaseTheme.reducedMotion
    val density = LocalDensity.current
    val scroll = rememberScrollState()
    val widths = remember(tabs.size) { mutableStateListOf<Int>().apply { repeat(tabs.size) { add(0) } } }
    val position by animateFloatAsState(
        selected.coerceIn(tabs.indices).toFloat(),
        // Base's motion page: a change of position and size takes 500 ms, accelerate/decelerate.
        BaseMotionSpecs.orSnap(reduced, BaseMotionSpecs.selectionMove()),
        label = "tab",
    )
    BoxWithConstraints(modifier.fillMaxWidth().background(c.backgroundPrimary)) {
        val room = with(density) { maxWidth.roundToPx() }
        val line = with(density) { 4.dp.toPx() }
        val margin = with(density) { contentPadding.roundToPx() }
        val mayShare = tabs.size <= 4 && maxWidth < BaseBreakpoints.medium.minWidth
        var lead by remember { mutableIntStateOf(0) }
        LaunchedEffect(selected, room, widths.sum()) {
            val start = lead + widths.take(selected).sum()
            val center = start + widths.getOrElse(selected) { 0 } / 2 - room / 2
            val target = center.coerceIn(0, scroll.maxValue.coerceAtLeast(0))
            if (reduced) scroll.scrollTo(target) else scroll.animateScrollTo(target, BaseMotionSpecs.selectionScroll())
        }
        Layout(
            content = {
                tabs.forEachIndexed { index, tab -> TabLabel(tab, index == selected) { onSelect(index) } }
            },
            modifier = Modifier
                .horizontalScroll(scroll)
                .selectableGroup()
                .drawWithContent {
                    drawContent()
                    drawRect(c.borderOpaque, Offset(0f, size.height - line), Size(size.width, line))
                    val at = pageOffset?.let { (selected + it()).coerceIn(0f, widths.lastIndex.toFloat()) } ?: position
                    val from = at.toInt().coerceIn(widths.indices)
                    val to = (from + 1).coerceAtMost(widths.lastIndex)
                    val part = at - from
                    val start = lead + widths.take(from).sum() + widths[from] * part
                    val width = widths[from] + (widths[to] - widths[from]) * part
                    val left = if (layoutDirection == LayoutDirection.Ltr) start else size.width - start - width
                    drawRect(c.borderSelected, Offset(left, size.height - line), Size(width, line))
                },
        ) { measurables, constraints ->
            val natural = measurables.map { it.maxIntrinsicWidth(constraints.maxHeight) }
            val equal = room / measurables.size.coerceAtLeast(1)
            val fits = mayShare && natural.all { it <= equal }
            val before = if (fits) 0 else margin
            if (lead != before) lead = before
            val placeables = measurables.mapIndexed { index, measurable ->
                // The last tab takes the pixels that rounding leaves over.
                val extra = if (fits && index == measurables.lastIndex) room - equal * measurables.size else 0
                measurable.measure(Constraints.fixedWidth(if (fits) equal + extra else natural[index]))
            }
            placeables.forEachIndexed { index, placeable -> if (widths[index] != placeable.width) widths[index] = placeable.width }
            // Base: a margin before the first tab only. At the end of the scroll the last tab meets the edge of the
            // screen.
            layout(maxOf(room, placeables.sumOf { it.width } + before), placeables.maxOfOrNull { it.height } ?: 0) {
                var x = before
                placeables.forEach {
                    it.placeRelative(x, 0)
                    x += it.width
                }
            }
        }
    }
}

/** A dot sits 3 from the end of the label, raised by 4. Larger badges stay in the row. */
private fun Modifier.besideLabel(): Modifier = layout { measurable, constraints ->
    val badge = measurable.measure(constraints)
    val dot = badge.height <= 14.dp.roundToPx()
    val closer = if (dot) 5.dp.roundToPx() else 0
    layout((badge.width - closer).coerceAtLeast(0), badge.height) { badge.placeRelative(-closer, if (dot) -4.dp.roundToPx() else 0) }
}

@Composable
private fun TabLabel(tab: Tab, selected: Boolean, onClick: () -> Unit) {
    val c = BaseTheme.colors
    val source = remember { MutableInteractionSource() }
    val ink = if (tab.enabled) c.contentPrimary else c.contentStateDisabled
    Row(
        modifier = Modifier
            .heightIn(min = 57.dp)
            .pressBounce(source, amount = BaseMotionSpecs.TabPressShrink)
            .focusRing(source, BaseRadius.none)
            .singleTouch().selectable(selected, source, baseIndication(), tab.enabled, Role.Tab, onClick = withClickSound(onClick))
            .padding(start = 16.dp, end = 16.dp, bottom = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (tab.icon != null) Icon(tab.icon, contentDescription = null, size = 20.dp, tint = ink)
        Text(tab.label, color = ink, style = BaseTheme.typography.labelSmall, maxLines = 1, softWrap = false)
        val words = tab.badgeDescription
        if (tab.badge != null) {
            Box(Modifier.besideLabel().then(if (words == null) Modifier else Modifier.clearAndSetSemantics { says(words) })) { tab.badge.invoke() }
        }
    }
}
