package io.baseui.foundation

import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.material.ripple.createRippleModifierNode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorProducer
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.unit.Dp

/**
 * The ripple of Android itself: `material-ripple` hands the press to the system's `RippleDrawable`, in Base's overlay
 * color. Only that small library is used, no Material component.
 */
internal actual fun pressFeedbackNode(
    source: InteractionSource,
    hoverColor: Color,
    pressedColor: Color,
    underContent: Boolean,
): DelegatableNode {
    // Both layers are the same ink at different strengths. A transparent pressed layer leaves only the hover.
    val ink = (if (pressedColor.alpha > 0f) pressedColor else hoverColor).copy(alpha = 1f)
    val alpha = RippleAlpha(draggedAlpha = 0f, focusedAlpha = 0f, hoveredAlpha = hoverColor.alpha, pressedAlpha = pressedColor.alpha)
    val ripple = createRippleModifierNode(source, bounded = true, radius = Dp.Unspecified, color = ColorProducer { ink }, rippleAlpha = { alpha })
    // The ripple of the system draws over the content, as on every Android button: [underContent] has no effect here.
    return ripple
}
