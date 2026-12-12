package io.baseui.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** The layout grid of one container width. */
public class BaseGrid internal constructor(
    /** Smallest container width this grid applies to. */
    public val minWidth: Dp,
    /** Number of columns. */
    public val columns: Int,
    /** Fixed space between columns. */
    public val gutter: Dp,
    /** Space between the outer columns and the container. */
    public val margin: Dp,
)

/** Breakpoints and the layout grid that belongs to each. */
public object BaseBreakpoints {
    public val default: BaseGrid = BaseGrid(0.dp, 1, 0.dp, 16.dp)
    public val small: BaseGrid = BaseGrid(320.dp, 4, 16.dp, 16.dp)
    public val medium: BaseGrid = BaseGrid(600.dp, 8, 36.dp, 36.dp)
    public val large: BaseGrid = BaseGrid(1136.dp, 12, 36.dp, 64.dp)

    /** Narrower gutters and margins than [medium], for screens with a lot of data. */
    public val compactMedium: BaseGrid = BaseGrid(600.dp, 8, 16.dp, 24.dp)

    /** Narrower gutters and margins than [large], for screens with a lot of data. */
    public val compactLarge: BaseGrid = BaseGrid(1136.dp, 12, 16.dp, 24.dp)

    /** The grid for a container of the given [width]. [compact] only matters from [medium] on. */
    public fun forWidth(width: Dp, compact: Boolean = false): BaseGrid = when {
        width >= large.minWidth -> if (compact) compactLarge else large
        width >= medium.minWidth -> if (compact) compactMedium else medium
        width >= small.minWidth -> small
        else -> default
    }
}
