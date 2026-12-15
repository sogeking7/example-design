package io.baseui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * The icons of the library: Material Symbols in the rounded style, with the line of Telegram's icons, about 1.7 dp at a
 * size of 24 (weight 340). The back and forward arrows, plus and minus have 2 dp (weight 400).
 *
 * It holds the icons that the components, the catalog and the guides use. `MaterialSymbols.Rounded` has every icon, at
 * weight 400. Each icon needs its own import, for example `io.baseui.icons.rounded.Search`.
 */
public object BaseIcons {
    /** Outlined icons, for an item that is not selected. */
    public object Rounded

    /** Filled icons, for a selected item and inside badges. */
    public object RoundedFilled
}

/** An icon from [path], SVG path data in the 960 box of Material Symbols. */
internal fun symbol(name: String, path: String): ImageVector =
    ImageVector.Builder(name, defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 960f, viewportHeight = 960f)
        .addPath(addPathNodes(path), fill = SolidColor(Color.Black))
        .build()
