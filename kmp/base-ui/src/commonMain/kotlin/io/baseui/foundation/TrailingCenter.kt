package io.baseui.foundation

import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.VerticalAlignmentLine
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.LayoutDirection

// The centers of the buttons in a row: the last one in left-to-right and in right-to-left layouts.
private val CenterLtr = VerticalAlignmentLine(::maxOf)
private val CenterRtl = VerticalAlignmentLine(::minOf)

/** Tells the list row around that this icon or button belongs in the middle of its trailing column. */
internal fun Modifier.trailingCenter(): Modifier = layout { measurable, constraints ->
    val placeable = measurable.measure(constraints)
    val center = placeable.width / 2
    layout(placeable.width, placeable.height, mapOf(CenterLtr to center, CenterRtl to center)) { placeable.place(0, 0) }
}

/** Distance from the center of the last button to the end edge, or null when there is none. */
internal fun Placeable.trailingCenter(direction: LayoutDirection): Int? {
    val center = this[if (direction == LayoutDirection.Ltr) CenterLtr else CenterRtl]
    return if (center == AlignmentLine.Unspecified) null else if (direction == LayoutDirection.Ltr) width - center else center
}
