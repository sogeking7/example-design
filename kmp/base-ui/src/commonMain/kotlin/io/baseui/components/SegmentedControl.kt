package io.baseui.components

import io.baseui.foundation.withClickSound
import io.baseui.foundation.singleTouch
import io.baseui.foundation.pressBounce
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.baseui.foundation.baseIndication
import io.baseui.foundation.focusRing
import io.baseui.foundation.roomyLines
import io.baseui.theme.BaseMotionSpecs
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.min

/**
 * One option of a [SegmentedControl].
 *
 * @param label name of the segment. Screen readers always say it.
 * @param description second line. Use it on all segments or on none.
 * @param icon an icon before the label, or above it, see [SegmentIconPosition].
 * @param badge a small [NotificationBadge] after the label.
 * @param dot a [HintBadge] at the top end of the label.
 */
@Immutable
public class Segment(
    public val label: String,
    public val description: String? = null,
    public val icon: ImageVector? = null,
    public val iconPosition: SegmentIconPosition = SegmentIconPosition.Start,
    public val enabled: Boolean = true,
    public val dot: Boolean = false,
    public val badge: (@Composable () -> Unit)? = null,
)

/** Where the icon of a [Segment] goes. */
public enum class SegmentIconPosition {
    /** Before the label. */
    Start,

    /** Above the label. */
    Top,

    /** In place of the label, which only screen readers say. */
    Only,
}

/**
 * Switches between two to five views or modes, all of which stay visible.
 *
 * @param fillWidth gives all segments the same share of the width. Otherwise they are as wide as their labels, for short ones
 *   such as AM and PM.
 */
@Composable
public fun SegmentedControl(
    segments: List<Segment>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    fillWidth: Boolean = true,
) {
    val c = BaseTheme.colors
    val position by animateFloatAsState(
        selected.toFloat(),
        BaseMotionSpecs.orSnap(BaseTheme.reducedMotion, BaseMotionSpecs.segmentMove()),
    )
    val shape = BaseRadius.medium
    val places = remember(segments.size) { mutableStateListOf(*Array(segments.size) { Rect.Zero }) }
    Row(
        modifier = modifier
            .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
            .background(c.backgroundTertiary, BaseRadius.large)
            .padding(4.dp)
            .height(IntrinsicSize.Min)
            .heightIn(min = 40.dp)
            .selectableGroup()
            .drawBehind {
                val from = places.getOrNull(floor(position).toInt()) ?: return@drawBehind
                val to = places.getOrNull(ceil(position).toInt()) ?: from
                val tile = lerp(from, to, position - floor(position))
                val line = 2.dp.toPx()
                drawRoundRect(c.backgroundPrimary, tile.topLeft, tile.size, CornerRadius(8.dp.toPx()))
                if (!enabled) return@drawBehind
                val outline = tile.deflate(line / 2)
                drawRoundRect(c.borderSelected, outline.topLeft, outline.size, CornerRadius(7.dp.toPx()), Stroke(line))
            },
    ) {
        segments.forEachIndexed { index, segment ->
            val source = remember { MutableInteractionSource() }
            val active = index == selected
            val usable = enabled && segment.enabled
            val ink = if (!usable) c.contentStateDisabled else if (active) c.contentPrimary else c.contentTertiary
            Column(
                modifier = Modifier
                    .then(if (fillWidth) Modifier.weight(1f) else Modifier)
                    .fillMaxHeight()
                    .onPlaced { places[index] = it.boundsInParent() }
                    .pressBounce(source, enabled = usable, amount = BaseMotionSpecs.TabPressShrink)
                    .focusRing(source, shape)
                    .clip(shape)
                    .singleTouch().selectable(active, source, baseIndication(), usable, Role.RadioButton, onClick = withClickSound { onSelect(index) })
                    .then(if (segment.iconPosition == SegmentIconPosition.Only) Modifier.semantics { contentDescription = segment.label } else Modifier)
                    // With the icon on top Base's picture is 58 high: 9 + icon 16 + label 16 + 9 in a segment of 50.
                    .padding(horizontal = 12.dp, vertical = if (segment.iconPosition == SegmentIconPosition.Top) 9.dp else 8.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) { SegmentContent(segment, ink) }
        }
    }
}

@Composable
private fun SegmentContent(segment: Segment, ink: Color) {
    val above = segment.iconPosition == SegmentIconPosition.Top
    // 16 above a label and alone, as in Base's pictures.
    if (segment.icon != null && segment.iconPosition != SegmentIconPosition.Start) Icon(segment.icon, null, size = 16.dp, tint = ink)
    if (segment.iconPosition == SegmentIconPosition.Only) return
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        if (segment.icon != null && !above) Icon(segment.icon, null, size = 16.dp, tint = ink)
        Row(Modifier.weight(1f, fill = false), Arrangement.spacedBy(2.dp)) {
            Text(
                text = segment.label,
                modifier = Modifier.weight(1f, fill = false),
                color = ink,
                style = if (above) BaseTheme.typography.labelXSmall else BaseTheme.typography.labelSmall,
                maxLines = roomyLines(),
                overflow = TextOverflow.Ellipsis,
            )
            if (segment.dot) HintBadge()
        }
        segment.badge?.invoke()
    }
    if (segment.description != null) {
        Text(
            text = segment.description,
            color = ink,
            style = BaseTheme.typography.paragraphXSmall,
            maxLines = roomyLines(),
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** A [SegmentedControl] with plain text options. */
@Composable
public fun SegmentedControl(
    labels: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    fillWidth: Boolean = true,
    segment: (String) -> Segment = { Segment(it) },
) {
    SegmentedControl(labels.map(segment), selected, onSelect, modifier, enabled, fillWidth)
}
