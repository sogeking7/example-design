package io.baseui.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape

/**
 * Corner radius tokens (Corner radius 1.0).
 *
 * Use a smaller step for a component nested inside another: a card is 12, a button inside it 8.
 */
public object BaseRadius {
    /** No rounding. */
    public val none: Shape = RectangleShape

    /** 4: small components such as rectangular tags. */
    public val small: Shape = RoundedCornerShape(BaseSizing.scale100)

    /** 8: buttons, inputs and other components that live inside another one. */
    public val medium: Shape = RoundedCornerShape(BaseSizing.scale300)

    /** 12, the default: cards, banners, snackbars. */
    public val large: Shape = RoundedCornerShape(BaseSizing.scale500)

    /** 16: large containers such as sheets and dialogs. */
    public val xLarge: Shape = RoundedCornerShape(BaseSizing.scale600)

    /** Fully rounded. */
    public val pill: Shape = CircleShape
}
