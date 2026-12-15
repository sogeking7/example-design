package io.baseui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * Corner radius tokens (Corner radius 2.0): one ramp, and the bigger the surface, the bigger the step.
 *
 * Inside another rounded surface, the inner radius is the outer one minus the padding between them: 32 with a padding of
 * 16 holds 16. Where that is no step of the ramp, change the padding.
 */
public object BaseRadius {
    /** No rounding: surfaces that touch the edge of the screen. */
    public val none: Shape = RectangleShape

    /** 6: tags only. */
    public val radius6: Shape = RoundedCornerShape(6.dp)

    /** 8: the smallest nested surfaces, such as a picture in a list item. */
    public val radius8: Shape = RoundedCornerShape(8.dp)

    /** 12: inputs, rectangular buttons and nested containers of medium size. */
    public val radius12: Shape = RoundedCornerShape(12.dp)

    /** 16, the default: list items, cards, tiles, banners, menus. */
    public val radius16: Shape = RoundedCornerShape(16.dp)

    /** 24: hero cards and expanded containers. Not for default cards. */
    public val radius24: Shape = RoundedCornerShape(24.dp)

    /** 32: the top of sheets and large dialogs only. */
    public val radius32: Shape = RoundedCornerShape(32.dp)

    /** Fully rounded. Pills do not follow the nesting rule. */
    public val pill: Shape = CircleShape

    /** The step for tags. It was 4 in Corner radius 1.0. */
    @Deprecated("Corner radius 2.0 names its steps by value", ReplaceWith("BaseRadius.radius6", "io.baseui.theme.BaseRadius"))
    public val small: Shape get() = radius6

    /** The step for inputs and nested containers. It was 8 in Corner radius 1.0. Pictures in a list item take [radius8]. */
    @Deprecated("Corner radius 2.0 names its steps by value", ReplaceWith("BaseRadius.radius12", "io.baseui.theme.BaseRadius"))
    public val medium: Shape get() = radius12

    /** The step for cards. It was 12 in Corner radius 1.0. */
    @Deprecated("Corner radius 2.0 names its steps by value", ReplaceWith("BaseRadius.radius16", "io.baseui.theme.BaseRadius"))
    public val large: Shape get() = radius16

    /** The step for sheets and dialogs. It was 16 in Corner radius 1.0. */
    @Deprecated("Corner radius 2.0 names its steps by value", ReplaceWith("BaseRadius.radius32", "io.baseui.theme.BaseRadius"))
    public val xLarge: Shape get() = radius32
}
