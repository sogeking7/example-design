package io.baseui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.baseui.theme.BaseBreakpoints
import io.baseui.theme.BaseTheme

/**
 * Fills a screen or section that has nothing to show, says why, and offers a next step.
 *
 * @param artwork 64 high, e.g. a [StatusBadge] or illustration.
 * @param action a small, rounded [ButtonKind.Secondary] button, or a medium one on screens from 1136 wide.
 */
@Composable
public fun EmptyState(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    artwork: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
) {
    val type = BaseTheme.typography
    BoxWithConstraints(modifier.fillMaxWidth(), Alignment.TopCenter) {
        val large = maxWidth >= BaseBreakpoints.large.minWidth
        val medium = maxWidth >= BaseBreakpoints.medium.minWidth
        Column(
            modifier = (if (large) Modifier.width(536.dp) else if (medium) Modifier.width(472.dp) else Modifier.fillMaxWidth()).padding(36.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (artwork != null) {
                artwork()
                Spacer(Modifier.height(16.dp))
            }
            Heading(
                text = title,
                style = if (large) type.headingMedium else if (medium) type.headingSmall else type.headingXSmall,
                color = BaseTheme.colors.contentPrimary,
                textAlign = TextAlign.Center,
            )
            if (description != null) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = description,
                    style = if (large) type.paragraphLarge else type.paragraphMedium,
                    color = BaseTheme.colors.contentPrimary,
                    textAlign = TextAlign.Center,
                )
            }
            if (action != null) {
                // Base measures the 12 above and the 36 below from the touch area of 48, not from the button: a small
                // button of 36 gets 6 more on each side. Compose does not add the touch area to the layout, so this box does.
                Spacer(Modifier.height(12.dp))
                Box(Modifier.heightIn(min = 48.dp), contentAlignment = Alignment.Center) { action() }
            }
        }
    }
}
