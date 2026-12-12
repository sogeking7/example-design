package io.baseui.foundation

import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.node.DelegatableNode

/**
 * Base's press and hover feedback: a translucent layer in Base's overlay colors. How the layer appears is each phone's
 * own default, not something the library draws by hand:
 *
 * - Android: the ripple of the system (`RippleDrawable`), bounded by the element.
 * - iOS: the highlight of UIKit. The whole element dims at once and fades back after the finger lifts.
 *
 * Base gives no motion for the pressed layer, so both are the library's own pick.
 *
 * [io.baseui.theme.BaseTheme] installs it as the default, so plain `Modifier.clickable` picks it up too.
 *
 * @param underContent draws the layer over the background but under the text and icons, as on buttons. iOS only: the
 * ripple of Android draws over the content.
 */
public data class BaseIndication(
    private val hoverColor: Color,
    private val pressedColor: Color,
    private val underContent: Boolean = false,
) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode =
        pressFeedbackNode(interactionSource, hoverColor, pressedColor, underContent)
}

/** The platform's own press feedback. MUST NOT be drawn by hand in common code: see `PressFeedbackRuleTest`. */
internal expect fun pressFeedbackNode(
    source: InteractionSource,
    hoverColor: Color,
    pressedColor: Color,
    underContent: Boolean,
): DelegatableNode
