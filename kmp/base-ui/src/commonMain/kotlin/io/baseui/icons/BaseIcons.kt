package io.baseui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * The icons of the library: Material Symbols in the outlined style at weight 400: lines of 2 dp at a size of 24 with
 * square ends, as Uber's own icons, which are not public.
 *
 * It holds the icons that the components, the catalog and the guides use. `MaterialSymbols.Outlined` has every icon in the
 * same style and weight. Each icon needs its own import, for example `io.baseui.icons.outlined.Search`.
 */
public object BaseIcons {
    /** Outlined icons, for an item that is not selected. */
    public object Outlined

    /** Filled icons, for a selected item and inside badges. */
    public object Filled

    /** The old name of [Outlined]. */
    @Deprecated("The icons are outlined now", ReplaceWith("BaseIcons.Outlined"))
    public object Rounded

    /** The old name of [Filled]. */
    @Deprecated("The icons are outlined now", ReplaceWith("BaseIcons.Filled"))
    public object RoundedFilled
}

/** An icon from [path], SVG path data in the 960 box of Material Symbols. */
internal fun symbol(name: String, path: String): ImageVector =
    ImageVector.Builder(name, defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 960f, viewportHeight = 960f)
        .addPath(addPathNodes(path), fill = SolidColor(Color.Black))
        .build()
