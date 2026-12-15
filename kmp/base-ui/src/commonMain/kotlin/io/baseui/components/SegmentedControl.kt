package io.baseui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.baseui.foundation.baseIndication
import io.baseui.foundation.focusRing
import io.baseui.foundation.rememberClickSound
import io.baseui.foundation.roomyLines
import io.baseui.foundation.singleTouch
import io.baseui.foundation.withClickSound
import io.baseui.theme.BaseMotionSpecs
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlinx.coroutines.flow.collectLatest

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
 * Switches between two to five views or modes, all of which stay visible. The look is Base's, the motion and the touch are
 * those of Telegram for Android's `FilledTabsView`:
 *
 * - A segment is picked the moment the finger lands on it, and a finger that slides on picks each segment it reaches.
 * - The tile glides in 540, ease out quint: it starts at once and lands softly. A pick during it goes on from wherever it is.
 * - Labels and icons change color exactly where the tile covers them, not all at once.
 *
 * @param fillWidth gives all segments the same share of the width. Otherwise they are as wide as their labels, for short ones
 *   such as AM and PM.
 * @param pagePosition where the pages under the control are, such as 0.5 halfway between the first and the second, so that
 *   the tile follows a finger that drags them. It is read while drawing. [Float.NaN] leaves the tile to [selected].
 */
@Composable
public fun SegmentedControl(
    segments: List<Segment>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    fillWidth: Boolean = true,
    pagePosition: (() -> Float)? = null,
) {
    val c = BaseTheme.colors
    val shape = BaseRadius.radius8
    val position = remember { Animatable(selected.toFloat()) }
    val page by rememberUpdatedState(pagePosition)
    val tile = remember(segments.size) { SegmentTile(segments.size) { page?.invoke()?.takeUnless { it.isNaN() } ?: position.value } }
    MoveTile(position, selected, pagePosition)

    val usable by rememberUpdatedState { index: Int -> enabled && segments.getOrNull(index)?.enabled == true }
    val pick by rememberUpdatedState(onSelect)
    val sound by rememberUpdatedState(rememberClickSound())
    Row(
        modifier = modifier
            .then(if (fillWidth) Modifier.fillMaxWidth() else Modifier)
            .background(c.backgroundTertiary, BaseRadius.radius12)
            .singleTouch()
            .pointerInput(tile) {
                pickUnderFinger(tile, TrackInset.toPx()) { index ->
                    if (usable(index)) {
                        sound()
                        pick(index)
                    }
                }
            }
            .padding(TrackInset)
            .height(IntrinsicSize.Min)
            .heightIn(min = 40.dp)
            .selectableGroup()
            .onPlaced { tile.track = it }
            .drawBehind {
                val place = tile.bounds()
                val line = 2.dp.toPx()
                drawRoundRect(c.backgroundPrimary, place.topLeft, place.size, CornerRadius(8.dp.toPx()))
                if (!enabled) return@drawBehind
                val outline = place.deflate(line / 2)
                drawRoundRect(c.borderSelected, outline.topLeft, outline.size, CornerRadius(7.dp.toPx()), Stroke(line))
            },
    ) {
        segments.forEachIndexed { index, segment ->
            val source = remember { MutableInteractionSource() }
            val on = enabled && segment.enabled
            Column(
                modifier = Modifier
                    .then(if (fillWidth) Modifier.weight(1f) else Modifier)
                    .fillMaxHeight()
                    .onPlaced { tile.places[index] = it.boundsInParent() }
                    .focusRing(source, shape)
                    .clip(shape)
                    // For the keyboard and screen readers. A finger never gets here: the track takes it, see pickUnderFinger.
                    .selectable(index == selected, source, baseIndication(), on, Role.RadioButton, onClick = withClickSound { onSelect(index) })
                    .then(if (segment.iconPosition == SegmentIconPosition.Only) Modifier.semantics { contentDescription = segment.label } else Modifier)
                    // With the icon on top Base's picture is 58 high: 9 + icon 16 + label 16 + 9 in a segment of 50.
                    .padding(horizontal = 12.dp, vertical = if (segment.iconPosition == SegmentIconPosition.Top) 9.dp else 8.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SegmentContent(
                    segment,
                    ink = if (on) c.contentTertiary else c.contentStateDisabled,
                    covered = if (on) c.contentPrimary else c.contentStateDisabled,
                    tile = tile,
                )
            }
        }
    }
}

/** Space between the track and its segments. */
private val TrackInset = 4.dp

/** Where the segments are and where the tile is between them. Read while drawing only, so a moving tile recomposes nothing. */
private class SegmentTile(count: Int, private val position: () -> Float) {
    val places = mutableStateListOf(*Array(count) { Rect.Zero })

    /** The space that [places] are measured in. */
    var track: LayoutCoordinates? = null

    /** The tile within the track. */
    fun bounds(): Rect {
        if (places.isEmpty()) return Rect.Zero
        val at = position().coerceIn(0f, places.lastIndex.toFloat())
        val from = floor(at).toInt()
        return lerp(places[from], places[ceil(at).toInt()], at - from)
    }

    /** The tile as [element], a part of a segment, sees it. */
    fun boundsIn(element: LayoutCoordinates?): Rect {
        val track = track
        if (track == null || element == null || !track.isAttached || !element.isAttached) return Rect.Zero
        return bounds().translate(-track.localPositionOf(element, Offset.Zero))
    }

    /** The segment under [x] within the track. Past either end it is the one at that end. */
    fun segmentAt(x: Float): Int {
        if (places.isEmpty()) return -1
        val inside = x.coerceIn(places.minOf { it.left }, places.maxOf { it.right })
        return places.indexOfFirst { inside >= it.left && inside <= it.right }
    }
}

/** Moves [position] to the [selected] segment, or keeps it at the pages while they say where they are. */
@Composable
private fun MoveTile(position: Animatable<Float, AnimationVector1D>, selected: Int, pagePosition: (() -> Float)?) {
    val spec = BaseMotionSpecs.orSnap<Float>(BaseTheme.reducedMotion, BaseMotionSpecs.segmentMove())
    val target = selected.toFloat()
    val page by rememberUpdatedState(pagePosition)
    LaunchedEffect(target, pagePosition != null) {
        snapshotFlow { page?.invoke() ?: Float.NaN }.collectLatest { at ->
            if (!at.isNaN()) position.snapTo(at) else if (position.value != target) position.animateTo(target, spec)
        }
    }
}

/**
 * Telegram's touch: picks the segment under the finger as it lands, then each one it slides onto. A finger that sets off up or
 * down is left to the page, which scrolls. One that sets off sideways belongs to the control until it lifts.
 */
private suspend fun PointerInputScope.pickUnderFinger(tile: SegmentTile, inset: Float, onPick: (Int) -> Unit) = awaitEachGesture {
    // Before the segments see it, so that they do not answer the same touch a second time.
    val down = awaitFirstDown(pass = PointerEventPass.Initial)
    var last = tile.segmentAt(down.position.x - inset)
    down.consume()
    if (last >= 0) onPick(last)
    var sliding = false
    while (true) {
        val change = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id } ?: break
        if (!change.pressed) {
            change.consume()
            break
        }
        if (!sliding) {
            val way = change.position - down.position
            if (way.getDistance() <= viewConfiguration.touchSlop) continue
            if (abs(way.x) <= abs(way.y)) break
            sliding = true
        }
        change.consume()
        if (change.position.y < 0f || change.position.y > size.height) continue
        val at = tile.segmentAt(change.position.x - inset)
        if (at >= 0 && at != last) {
            last = at
            onPick(at)
        }
    }
}

@Composable
private fun SegmentContent(segment: Segment, ink: Color, covered: Color, tile: SegmentTile) {
    val above = segment.iconPosition == SegmentIconPosition.Top
    // 16 above a label and alone, as in Base's pictures.
    if (segment.icon != null && segment.iconPosition != SegmentIconPosition.Start) SegmentIcon(segment.icon, ink, covered, tile)
    if (segment.iconPosition == SegmentIconPosition.Only) return
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        if (segment.icon != null && !above) SegmentIcon(segment.icon, ink, covered, tile)
        Row(Modifier.weight(1f, fill = false), Arrangement.spacedBy(2.dp)) {
            SegmentText(
                text = segment.label,
                style = if (above) BaseTheme.typography.labelXSmall else BaseTheme.typography.labelSmall,
                ink = ink,
                covered = covered,
                tile = tile,
                modifier = Modifier.weight(1f, fill = false),
            )
            if (segment.dot) HintBadge()
        }
        segment.badge?.invoke()
    }
    if (segment.description != null) SegmentText(segment.description, BaseTheme.typography.paragraphXSmall, ink, covered, tile)
}

/** Text in [ink], and in [covered] where the tile is. Laid out once and drawn twice only while the edge of the tile crosses it. */
@Composable
private fun SegmentText(text: String, style: TextStyle, ink: Color, covered: Color, tile: SegmentTile, modifier: Modifier = Modifier) {
    val drawn = remember { SegmentTextParts() }
    Text(
        text = text,
        modifier = modifier
            .onPlaced { drawn.place = it }
            .drawWithContent {
                val under = tile.boundsIn(drawn.place)
                outside(under) { this@drawWithContent.drawContent() }
                inside(under) { drawn.layout?.let { drawText(it, covered) } }
            },
        color = ink,
        style = style,
        maxLines = roomyLines(),
        overflow = TextOverflow.Ellipsis,
        onTextLayout = { drawn.layout = it },
    )
}

private class SegmentTextParts {
    var place: LayoutCoordinates? = null
    var layout: TextLayoutResult? = null
}

/** An icon of 16 in [ink], and in [covered] where the tile is. */
@Composable
private fun SegmentIcon(icon: ImageVector, ink: Color, covered: Color, tile: SegmentTile) {
    val place = remember { arrayOfNulls<LayoutCoordinates>(1) }
    Box(Modifier.onPlaced { place[0] = it }) {
        Icon(icon, null, Modifier.drawWithContent { outside(tile.boundsIn(place[0])) { this@drawWithContent.drawContent() } }, 16.dp, ink)
        Icon(icon, null, Modifier.drawWithContent { inside(tile.boundsIn(place[0])) { this@drawWithContent.drawContent() } }, 16.dp, covered)
    }
}

/** Draws [block] where [tile] is. Its round corners never reach the content, which keeps 8 from the edge. */
private inline fun DrawScope.inside(tile: Rect, block: DrawScope.() -> Unit) {
    if (tile.left >= size.width || tile.right <= 0f) return
    if (tile.left <= 0f && tile.right >= size.width) block() else clipRect(left = tile.left, right = tile.right, block = block)
}

/** Draws [block] where [tile] is not. */
private inline fun DrawScope.outside(tile: Rect, block: DrawScope.() -> Unit) {
    when {
        tile.left >= size.width || tile.right <= 0f -> block()
        tile.left <= 0f && tile.right >= size.width -> Unit
        else -> clipRect(left = tile.left, right = tile.right, clipOp = ClipOp.Difference, block = block)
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
    pagePosition: (() -> Float)? = null,
    segment: (String) -> Segment = { Segment(it) },
) {
    SegmentedControl(labels.map(segment), selected, onSelect, modifier, enabled, fillWidth, pagePosition)
}
