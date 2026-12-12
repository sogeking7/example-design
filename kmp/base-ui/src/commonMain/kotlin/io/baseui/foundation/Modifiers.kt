package io.baseui.foundation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.baseui.theme.BaseTheme

/** The accent ring Base shows around a control focused with a keyboard. It is 3 wide, and 2 around links. */
@Composable
internal fun Modifier.focusRing(interactionSource: InteractionSource, shape: Shape, width: Dp = 3.dp): Modifier {
    val focused by interactionSource.collectIsFocusedAsState()
    val keyboard = LocalInputModeManager.current.inputMode == InputMode.Keyboard
    return if (focused && keyboard) border(BorderStroke(width, BaseTheme.colors.borderAccent), shape) else this
}

/**
 * A clickable with Base's overlay feedback.
 *
 * Compose already widens small targets to 48 dp for touch, the minimum Base asks for, without changing the layout.
 *
 * @param inverse use the light overlay, for elements with a dark fill.
 * @param pressLayer false when the element draws its own pressed look. Hover stays.
 * @param underContent puts the layer under the text and icons of the element, as on buttons.
 */
@Composable
internal fun Modifier.baseClickable(
    interactionSource: MutableInteractionSource?,
    enabled: Boolean = true,
    role: Role? = null,
    onClickLabel: String? = null,
    inverse: Boolean = false,
    pressLayer: Boolean = true,
    underContent: Boolean = false,
    onClick: () -> Unit,
): Modifier = clickable(
    interactionSource = interactionSource,
    indication = baseIndication(inverse, pressLayer, underContent),
    enabled = enabled,
    onClickLabel = onClickLabel,
    role = role,
    onClick = onClick,
)

@Composable
internal fun baseIndication(inverse: Boolean = false, pressLayer: Boolean = true, underContent: Boolean = false): BaseIndication =
    BaseTheme.colors.let {
        val hover = if (inverse) it.hoverOverlayInverseAlpha else it.hoverOverlayAlpha
        val pressed = if (inverse) it.pressedOverlayInverseAlpha else it.pressedOverlayAlpha
        BaseIndication(hover, if (pressLayer) pressed else Color.Transparent, underContent)
    }

/**
 * Whether content of this color needs the `inverse` layer. Light content sits on a dark fill and needs the light layer,
 * which is the inverse one in the light theme but the plain one in the dark theme. Never write `luminance() > 0.5f` alone
 * for `inverse`: that darkens a dark header in the dark theme.
 */
@Composable
internal fun inverseLayerFor(content: Color): Boolean =
    (content.luminance() > 0.5f) != (BaseTheme.colors.pressedOverlayAlpha.luminance() > 0.5f)

/** Rings inside the edge of a shape, 2 wide each and the outermost first. Needs a `clip` with the same [shape] before it. */
internal fun Modifier.innerRings(shape: Shape, rings: List<Color>): Modifier = drawWithContent {
    drawContent()
    val outline = shape.createOutline(size, layoutDirection, this)
    // Half of every stroke falls outside of the shape, so the widest goes first and the next one covers its outer part.
    for (index in rings.indices.reversed()) drawOutline(outline, rings[index], style = Stroke((4 * (index + 1)).dp.toPx()))
}
