package io.baseui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import io.baseui.foundation.collectIsShownPressedAsState
import io.baseui.foundation.focusRing
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme

/** Type size of a [Link]. */
public enum class LinkSize {
    Small,
    Medium,
    Large,
}

/**
 * Underlined text that takes people somewhere else. For an action on the current screen, use a [Button].
 *
 * For a link inside a paragraph, put a `LinkAnnotation` in the text and style it with [linkStyles].
 *
 * TalkBack reads the text alone, without "button". Compose cannot mark links for VoiceOver yet.
 *
 * @param visited shows that the person opened the link before.
 */
@Composable
public fun Link(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: LinkSize = LinkSize.Medium,
    enabled: Boolean = true,
    visited: Boolean = false,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val colors = BaseTheme.colors
    val hovered by interactionSource.collectIsHoveredAsState()
    val pressed by interactionSource.collectIsShownPressedAsState()
    val color = when {
        !enabled -> colors.contentStateDisabled
        hovered || pressed || visited -> colors.contentSecondary
        else -> colors.contentPrimary
    }
    val style = with(BaseTheme.typography) {
        when (size) {
            LinkSize.Small -> labelSmall
            LinkSize.Medium -> labelMedium
            LinkSize.Large -> labelLarge
        }
    }
    Text(
        text = text,
        modifier = modifier
            .focusRing(interactionSource, BaseRadius.small, 2.dp)
            .clickable(interactionSource, null, enabled, onClick = onClick),
        color = color,
        style = style.copy(textDecoration = TextDecoration.Underline, hyphens = Hyphens.Auto),
    )
}

/** Styles for links inside an `AnnotatedString`. */
@Composable
public fun linkStyles(): TextLinkStyles {
    val colors = BaseTheme.colors
    return remember(colors) {
        TextLinkStyles(
            style = SpanStyle(color = colors.contentPrimary, fontWeight = FontWeight.Medium, textDecoration = TextDecoration.Underline),
            hoveredStyle = SpanStyle(color = colors.contentSecondary),
            pressedStyle = SpanStyle(color = colors.contentSecondary),
        )
    }
}
