package io.baseui.components

import io.baseui.theme.BaseMotionSpecs
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Close
import com.composables.icons.materialsymbols.rounded.Drag_handle
import io.baseui.foundation.baseClickable
import io.baseui.foundation.isApplePlatform
import io.baseui.theme.BaseElevation
import io.baseui.theme.BaseMotion
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme
import io.baseui.theme.baseShadow
import io.baseui.theme.linear
import kotlinx.coroutines.launch

/**
 * A list that people put in order by dragging the handles. Meant for short lists: all rows are laid out at once.
 *
 * The handle at the end of a row is a button for screen readers. They move the row with its actions [moveUpLabel] and
 * [moveDownLabel].
 *
 * @param onMove called with the old and new index when a row lands.
 * @param onRemove shows a remove button on each row.
 * @param itemText name of a row for screen readers.
 * @param leading artwork of a row, with the sizes and the space it has in a [ListItem].
 * @param content the row before the buttons. Shows [itemText] by default.
 */
@Composable
public fun <T> DraggableList(
    items: List<T>,
    onMove: (from: Int, to: Int) -> Unit,
    key: (T) -> Any,
    modifier: Modifier = Modifier,
    itemText: (T) -> String = { it.toString() },
    onRemove: ((Int) -> Unit)? = null,
    handleLabel: (String) -> String = BaseTheme.strings.reorder,
    removeLabel: (String) -> String = BaseTheme.strings.remove,
    moveUpLabel: String = BaseTheme.strings.moveUp,
    moveDownLabel: String = BaseTheme.strings.moveDown,
    leading: (@Composable (T) -> Unit)? = null,
    content: @Composable (T) -> Unit = {
        Text(itemText(it), color = BaseTheme.colors.contentPrimary, style = BaseTheme.typography.labelMedium)
    },
) {
    val c = BaseTheme.colors
    val hint = BaseTheme.strings.reorderHint
    val hold = BaseTheme.strings.reorderAction
    val reduced = BaseTheme.reducedMotion
    val still by rememberUpdatedState(reduced)
    val scope = rememberCoroutineScope()
    val heights = remember { mutableStateMapOf<Any, Int>() }
    var dragged by remember { mutableStateOf<Any?>(null) }
    var offset by remember { mutableFloatStateOf(0f) }
    var landing by remember { mutableStateOf<Landing?>(null) }
    val currentItems by rememberUpdatedState(items)
    val currentMove by rememberUpdatedState(onMove)
    val sizes = items.map { heights[key(it)] ?: 0 }
    val from = items.indexOfFirst { key(it) == dragged }
    val to = if (from < 0) -1 else landingIndex(sizes, from, offset)
    val dragging = from >= 0

    Column(modifier.fillMaxWidth()) {
        items.forEachIndexed { index, item ->
            val id = key(item)
            key(id) {
                val moving = id == dragged
                val landed = landing?.takeIf { it.id == id }
                // Top of the row in the list.
                val slot = sizes.subList(0, index).sum()
                // Rows between the old and new place make room for the dragged one.
                val shift = when {
                    !dragging || moving -> 0
                    index in (from + 1)..to -> -sizes[from]
                    index in to..<from -> sizes[from]
                    else -> 0
                }
                // Where the row shows. It stays the same when the dragged row lands and the rows take their new places, and
                // goes back to the slot when a drag is cancelled.
                val place = slot + shift
                val top = remember { Animatable(place.toFloat()) }
                val fade = remember { Animatable(1f) }
                var left by remember { mutableFloatStateOf(0f) }
                LaunchedEffect(place) {
                    val glide = landing
                    when {
                        // The row that was let go lands on its own.
                        !dragging && glide != null && glide.id == id -> top.snapTo(place.toFloat())
                        // No drag: the list changed by itself, a row came or went. The rest slide to their places as
                        // Telegram's list rows do, in 350, ease out quint.
                        !dragging && glide == null && !reduced -> top.animateTo(place.toFloat(), BaseMotionSpecs.reorderMove())
                        !dragging && glide == null -> top.snapTo(place.toFloat())
                        // Less motion: the row fades out at its old place and in at the new one.
                        reduced -> {
                            left = top.value - place
                            top.snapTo(place.toFloat())
                            fade.snapTo(0f)
                            fade.animateTo(1f, linear(BaseMotion.timing100))
                        }
                        // Telegram's rows that make room: 350, ease out quint.
                        else -> top.animateTo(place.toFloat(), BaseMotionSpecs.reorderMove())
                    }
                }
                Box(
                    modifier = Modifier
                        .zIndex(if (moving || landed != null) 1f else 0f)
                        .graphicsLayer {
                            translationY = when {
                                moving -> offset
                                landed != null -> if (reduced) 0f else landed.shift.value
                                dragging || top.isRunning -> top.value - slot
                                else -> 0f
                            }
                        }
                        .crossfade(
                            from = { landed?.from ?: left },
                            shown = { if (landed == null) fade.value else if (reduced) landed.fade.value else 1f },
                        )
                        .onSizeChanged { heights[id] = it.height }
                        .fillMaxWidth()
                        .then(if (moving) Modifier.baseShadow(BaseElevation.ShallowBelow, BaseRadius.none) else Modifier)
                        .background(c.backgroundPrimary)
                        .then(if (moving) Modifier.border(2.dp, c.borderSelected) else Modifier),
                ) {
                    CellLayout(
                        modifier = Modifier,
                        minHeight = 64.dp,
                        verticalPadding = 12.dp,
                        divider = !moving && index < items.lastIndex,
                        alignTop = false,
                        leading = leading?.let { { it(item) } },
                        // Keeps the text out of the buttons, which have a column of 64 and one more of 56.
                        trailing = { Spacer(Modifier.width(if (onRemove == null) 40.dp else 96.dp)) },
                        trailingEdge = 8.dp,
                    ) { content(item) }
                    Row(Modifier.align(Alignment.CenterEnd).padding(end = 8.dp), Arrangement.spacedBy(8.dp)) {
                        if (onRemove != null) {
                            RowButton(MaterialSymbols.Rounded.Close, removeLabel(itemText(item)), Modifier.baseClickable(null, role = Role.Button) { onRemove(index) })
                        }
                        RowButton(
                            icon = MaterialSymbols.Rounded.Drag_handle,
                            label = handleLabel(itemText(item)),
                            modifier = Modifier
                                .pointerInput(id) {
                                    // Lets go of the row. It moves from where the finger left it to its new place, or back to
                                    // its old one when [moved] is false.
                                    fun release(moved: Boolean) {
                                        val start = currentItems.indexOfFirst { key(it) == id }
                                        if (start < 0) {
                                            dragged = null
                                            offset = 0f
                                            return
                                        }
                                        val tall = currentItems.map { heights[key(it)] ?: 0 }
                                        val end = if (moved) landingIndex(tall, start, offset) else start
                                        val passed = if (end > start) tall.subList(start + 1, end + 1).sum() else -tall.subList(end, start).sum()
                                        val glide = Landing(id, offset - passed)
                                        landing = glide
                                        dragged = null
                                        offset = 0f
                                        if (end != start) currentMove(start, end)
                                        scope.launch {
                                            if (still) {
                                                glide.fade.animateTo(1f, linear(BaseMotion.timing100))
                                            } else {
                                                // As the rows around it: Telegram's 350, ease out quint.
                                                glide.shift.animateTo(0f, BaseMotionSpecs.reorderMove())
                                            }
                                            if (landing === glide) landing = null
                                        }
                                    }
                                    detectVerticalDragGestures(
                                        onDragStart = { dragged = id },
                                        onDragEnd = { release(moved = true) },
                                        onDragCancel = { release(moved = false) },
                                    ) { change, amount ->
                                        change.consume()
                                        offset += amount
                                    }
                                }
                                .semantics {
                                    role = Role.Button
                                    // VoiceOver reads it as a hint. TalkBack puts "double-tap and hold to" before it.
                                    if (isApplePlatform) onClick(hint) { false } else onLongClick(hold) { false }
                                    customActions = listOfNotNull(
                                        CustomAccessibilityAction(moveUpLabel) {
                                            currentMove(index, index - 1)
                                            true
                                        }.takeIf { index > 0 },
                                        CustomAccessibilityAction(moveDownLabel) {
                                            currentMove(index, index + 1)
                                            true
                                        }.takeIf { index < items.lastIndex },
                                    )
                                },
                        )
                    }
                }
            }
        }
    }
}

/** A row that was let go. [from] is its distance to its new place when the finger left it. */
private class Landing(val id: Any, val from: Float) {
    /** Distance that is left, for the movement. */
    val shift = Animatable(from)

    /** Share of the row at its new place, for the crossfade that replaces the movement when people asked for less motion. */
    val fade = Animatable(0f)
}

/**
 * Draws the content at its place with the share [shown], and [from] above or below it with the rest. Base replaces a
 * movement with such a crossfade of 100 ms when people asked for less motion.
 */
private fun Modifier.crossfade(from: () -> Float, shown: () -> Float): Modifier = drawWithContent {
    val part = shown()
    if (part >= 1f) {
        drawContent()
    } else {
        val dy = from()
        val canvas = drawContext.canvas
        canvas.saveLayer(Rect(0f, dy, size.width, size.height + dy), Paint().apply { alpha = 1f - part })
        translate(top = dy) { this@drawWithContent.drawContent() }
        canvas.restore()
        canvas.saveLayer(Rect(Offset.Zero, size), Paint().apply { alpha = part })
        drawContent()
        canvas.restore()
    }
}

/** An icon of 24 in a touch area of 48. */
@Composable
private fun RowButton(icon: ImageVector, label: String, modifier: Modifier) {
    Box(Modifier.size(48.dp).clip(CircleShape).then(modifier).semantics(mergeDescendants = true) {}, Alignment.Center) {
        Icon(icon, label, tint = BaseTheme.colors.contentPrimary)
    }
}

/** Index where a row lands that was dragged by [offset]: it passes a neighbor once it covers half of it. */
internal fun landingIndex(heights: List<Int>, from: Int, offset: Float): Int {
    var index = from
    var rest = offset
    if (offset > 0) {
        while (index < heights.lastIndex && rest > heights[index + 1] / 2f) rest -= heights[++index]
    } else {
        while (index > 0 && -rest > heights[index - 1] / 2f) rest += heights[--index]
    }
    return index
}
