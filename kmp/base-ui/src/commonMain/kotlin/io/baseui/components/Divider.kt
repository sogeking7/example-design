package io.baseui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.baseui.theme.BaseTheme

/** Thickness of a divider. */
public enum class DividerSize(internal val thickness: Dp) {
    /** 1 thick: between the items of a list. Align its start with the text of the items. */
    Cell(1.dp),

    /** 4 thick, edge to edge: between groups of related sections. */
    Module(4.dp),
}

/**
 * Separates pieces of content. Put dividers between items only, never after the last one.
 *
 * The line is decorative and hidden from screen readers.
 */
@Composable
public fun Divider(
    modifier: Modifier = Modifier,
    size: DividerSize = DividerSize.Cell,
    color: Color = BaseTheme.colors.borderOpaque,
) {
    Spacer(modifier.fillMaxWidth().height(size.thickness).background(color))
}

/** A vertical [Divider], between panels that sit side by side. */
@Composable
public fun VerticalDivider(
    modifier: Modifier = Modifier,
    size: DividerSize = DividerSize.Cell,
    color: Color = BaseTheme.colors.borderOpaque,
) {
    Spacer(modifier.fillMaxHeight().width(size.thickness).background(color))
}
