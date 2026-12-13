package io.baseui.catalog

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.dp
import io.baseui.theme.BaseTheme

/** The paths of catalog/brand/ushu-mark.svg, the mark of the Ushu project (branding/ushu-mark.svg), in its 300 box. The second one, the parcel, has holes and fills even-odd. */
private val markPaths = listOf(
    "M38.6719 30H57.125C82.53 30 103.125 50.6 103.125 76V143.171C103.125 183.171 118.75 207.561 150 207.561C172.55 207.561 186.242 188.481 196.5 177C206.758 165.519 211.7 154.977 232 144.5L275 117.5V135.366C275 217.317 224.219 270 150 270C75.7812 270 25 217.317 25 135.366V43.6585C25 34.878 29.8828 30 38.6719 30Z",
    "M234.398 1.78075C236.349 0.61416 238.562 0 240.815 0C243.068 0 245.281 0.61416 247.232 1.78075L289.563 27.1102C291.514 28.2768 293.134 29.9548 294.261 31.9754C295.387 33.996 295.98 36.2881 295.98 38.6213V88.7787C295.98 91.1119 295.387 93.404 294.261 95.4246C293.134 97.4453 291.514 99.1232 289.563 100.29L247.232 125.619C245.281 126.786 243.068 127.4 240.815 127.4C238.562 127.4 236.349 126.786 234.398 125.619L192.067 100.29C190.116 99.1232 188.496 97.4453 187.369 95.4246C186.243 93.404 185.65 91.1119 185.65 88.7787V38.6213C185.65 36.2881 186.243 33.996 187.369 31.9754C188.496 29.9548 190.116 28.2768 192.067 27.1102L234.398 1.78075ZM222.609 12.1332L272.258 41.8364L259.021 49.7613L209.372 20.0581L222.609 12.1332ZM275.018 46.496L261.777 54.4209V84.1642L275.018 76.2393V46.496Z",
    "M137.60 68.94L189.68 32.24L194.55 40.40Z",
    "M113.57 106.82L189.68 55.74L194.55 63.90Z",
    "M117.00 128.27L189.68 79.24L194.55 87.40Z",
    "M145.20 134.89L200.03 96.55L204.91 104.70Z",
)

/**
 * The Ushu mark in one color, in its 300 box. The top right corner of the stem of the U has a radius of 46 where the
 * project has about 27 (the owner, 2026-12-13). The four speed lines differ from the
 * project's (the owner, 2026-12-13, after the 3D picture of the logo): narrow triangles with two equal sides, 9.5 wide at
 * the box, all parallel to the upper left and lower right edges of the box, 30.9 degrees from level (the owner,
 * 2026-12-13: they were 22.5 degrees before and did not follow the box). They leave the left side of the box at equal
 * steps, the lowest one from under its lower left edge, and reach 56, 84, 80 and 61 out of the box from top to bottom, so
 * their tails make a bow; the longest stops 10 short of the stem of the U.
 */
private fun ushuMark(color: Color): ImageVector =
    ImageVector.Builder("Ushu", 300.dp, 300.dp, 300f, 300f).apply {
        markPaths.forEachIndexed { index, path ->
            addPath(addPathNodes(path), if (index == 1) PathFillType.EvenOdd else PathFillType.NonZero, fill = SolidColor(color))
        }
    }.build()

/**
 * The logotype of the Ushu project. The app icon is the black mark on the orange #FF7F22 in both themes, as the project's
 * Icon Composer document logo.icon has it since the owner's edit of 2026-12-13 (no token has this orange): the 300 box
 * is 717 of the 1024 side (scale 2.39), moved 7 left and 53 down from the middle. On the 192 side here that is a
 * 134.4375 box, moved 1.3125 left and 9.9375 down. The glass of the iOS icon is not drawn here.
 */
internal val logoDemos = listOf(
    Demo("Logotype", "Foundations") {
        Example("App icon") {
            Box(
                // The corner is 22% of the side, close to the mask of an iOS icon.
                Modifier.size(192.dp).background(Color(0xFFFF7F22), RoundedCornerShape(22)),
                Alignment.Center,
            ) { Image(rememberVectorPainter(ushuMark(BaseTheme.primitives.black)), "Ushu", Modifier.offset((-1.3125).dp, 9.9375.dp).size(134.4375.dp)) }
        }
    },
)
