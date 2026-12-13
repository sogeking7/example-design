package io.baseui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Close
import io.baseui.foundation.AnchoredPopup
import io.baseui.foundation.Announcement
import io.baseui.foundation.PopupSide
import io.baseui.foundation.baseClickable
import io.baseui.theme.BaseElevation
import io.baseui.theme.BaseMotion
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme
import kotlin.math.max
import kotlinx.coroutines.delay

/**
 * A brief, optional hint that points at [anchor]. Never put critical information in it, and show one at a time.
 *
 * ```
 * Tooltip("Schedule a ride", visible = showHint, onDismissRequest = { showHint = false }) {
 *     IconButton(MaterialSymbols.Rounded.Calendar_today, "Schedule", ::schedule)
 * }
 * ```
 *
 * A tap on the tooltip closes it, or the close button when there is one. The screen behind stays usable.
 *
 * @param durationMillis closes the tooltip after this time, also when it has a close button. Null keeps it until the person
 *   dismisses it, as a prompted tooltip needs.
 * @param closeLabel shows a close button with this name for screen readers, or null for none.
 * @param actionIcon a button that opens a related place, in place of the close button. [actionLabel] is its name.
 * @param color background from a token. [contentColor] must be readable on it. The default, `backgroundInverseSecondary`,
 *   is the token of Base's Figma file and the color its spec picture draws. The picture's label names another one.
 * @param spoken set to false when [text] repeats the name of the [anchor], so that screen readers say it once.
 */
@Composable
public fun Tooltip(
    text: String,
    visible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    side: PopupSide = PopupSide.Top,
    durationMillis: Long? = BaseMotion.timing5000.toLong(),
    closeLabel: String? = null,
    actionIcon: ImageVector? = null,
    actionLabel: String? = null,
    onAction: () -> Unit = {},
    color: Color = BaseTheme.colors.backgroundInverseSecondary,
    contentColor: Color = BaseTheme.colors.contentInversePrimary,
    spoken: Boolean = true,
    anchor: @Composable () -> Unit,
) {
    val dismiss by rememberUpdatedState(onDismissRequest)
    val hasButton = closeLabel != null || actionIcon != null
    val accessibility = LocalAccessibilityManager.current
    if (spoken) Announcement(text.takeIf { visible })
    LaunchedEffect(visible, durationMillis) {
        // Base: an unprompted tooltip times out after 5 to 7 seconds, with or without its close button.
        if (visible && durationMillis != null) {
            delay(accessibility?.calculateRecommendedTimeoutMillis(durationMillis, containsText = true, containsControls = hasButton) ?: durationMillis)
            dismiss()
        }
    }
    val dismissLabel = BaseTheme.strings.dismiss
    Box(modifier) {
        anchor()
        val window = LocalWindowInfo.current.containerSize.width
        val maxWidth = with(LocalDensity.current) { (window / 2).toDp() - 16.dp }.coerceAtLeast(160.dp)
        AnchoredPopup(
            visible = visible,
            onDismissRequest = onDismissRequest,
            side = side,
            gap = 4.dp,
            fill = color,
            shape = BaseRadius.medium,
            elevation = BaseElevation.DeepBelow,
            pointer = true,
            grows = true,
            focusable = false,
            dismissOnClickOutside = false,
        ) {
            Row(
                modifier = Modifier
                    .widthIn(max = maxWidth)
                    .then(
                        if (hasButton) {
                            Modifier
                        } else {
                            Modifier.baseClickable(null, role = Role.Button, onClickLabel = dismissLabel, inverse = true, onClick = onDismissRequest)
                        },
                    )
                    .then(if (spoken) Modifier.semantics { liveRegion = LiveRegionMode.Polite } else Modifier.clearAndSetSemantics {}),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = text,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .padding(start = 16.dp, top = 16.dp, end = if (hasButton) 0.dp else 16.dp, bottom = 16.dp),
                    color = contentColor,
                    style = BaseTheme.typography.labelSmall,
                )
                if (closeLabel != null || actionIcon != null) {
                    IconTarget(
                        icon = actionIcon ?: MaterialSymbols.Rounded.Close,
                        contentDescription = if (actionIcon != null) actionLabel else closeLabel,
                        onClick = if (actionIcon != null) onAction else onDismissRequest,
                        tint = contentColor,
                    )
                }
            }
        }
    }
}
