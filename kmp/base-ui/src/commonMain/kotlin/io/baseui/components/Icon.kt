package io.baseui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import io.baseui.foundation.says
import io.baseui.theme.BaseSizing
import io.baseui.theme.LocalContentColor

/** Size that [Icon] uses unless told otherwise. Components set it for the icons in their slots. */
public val LocalIconSize: ProvidableCompositionLocal<Dp> = compositionLocalOf { BaseSizing.scale800 }

/**
 * A single-color icon, usually a Material Symbol. Arrows and chevrons flip in right-to-left layouts.
 *
 * @param contentDescription what screen readers say, or null when the icon is decorative or repeats a label.
 * @param tint icon color, or [Color.Unspecified] to keep the artwork's own colors.
 */
@Composable
public fun Icon(
    imageVector: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = LocalIconSize.current,
    tint: Color = LocalContentColor.current,
) {
    val directional = !imageVector.autoMirror && imageVector.name in Directional
    val artwork = if (directional) modifier.mirrorInRtl() else modifier
    Icon(rememberVectorPainter(imageVector), contentDescription, artwork, size, tint)
}

/** Material Symbols that point along the reading direction. They do not flip on their own. */
private val Directional = setOf(
    "arrow_back", "arrow_back_ios", "arrow_back_ios_new", "arrow_forward", "arrow_forward_ios", "arrow_left", "arrow_left_alt",
    "arrow_right", "arrow_right_alt", "chevron_left", "chevron_right", "keyboard_arrow_left", "keyboard_arrow_right",
)

/** An icon drawn by a [painter]. */
@Composable
public fun Icon(
    painter: Painter,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = LocalIconSize.current,
    tint: Color = LocalContentColor.current,
) {
    Image(
        painter = painter,
        contentDescription = null,
        modifier = modifier
            .then(
                if (contentDescription == null) {
                    Modifier
                } else {
                    Modifier.semantics {
                        says(contentDescription)
                        role = Role.Image
                    }
                },
            )
            .size(size),
        colorFilter = if (tint == Color.Unspecified) null else ColorFilter.tint(tint),
    )
}
