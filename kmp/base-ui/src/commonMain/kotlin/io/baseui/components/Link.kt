package io.baseui.components

import io.baseui.foundation.withClickSound
import io.baseui.foundation.singleTouch
import io.baseui.theme.telegramPalette
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.delay
import io.baseui.theme.BaseMotionSpecs
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.draw.drawBehind
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.animation.core.Animatable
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
        hovered || visited -> colors.contentSecondary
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
            .linkPress(interactionSource, telegramPalette.linkSelection)
            .singleTouch().clickable(interactionSource, null, enabled, onClick = withClickSound(onClick)),
        color = color,
        style = style.copy(textDecoration = TextDecoration.Underline, hyphens = Hyphens.Auto),
    )
}

/**
 * Telegram's link press: a rounded box of its link selection color (`windowBackgroundWhiteLinkSelection`) grows from the touch over the text in 180, and when the
 * finger lifts it stays 75 more, then fades in 100. Drawn: the text does not change.
 */
@Composable
private fun Modifier.linkPress(source: MutableInteractionSource, selection: Color): Modifier {
    val reduced = BaseTheme.reducedMotion
    val grow = remember { Animatable(0f) }
    val shown = remember { Animatable(0f) }
    var touch by remember { mutableStateOf(Offset.Unspecified) }
    LaunchedEffect(source) {
        source.interactions.collectLatest {
            when (it) {
                is PressInteraction.Press -> {
                    touch = it.pressPosition
                    shown.snapTo(1f)
                    grow.snapTo(0f)
                    if (reduced) grow.snapTo(1f) else grow.animateTo(1f, BaseMotionSpecs.linkPress())
                }
                is PressInteraction.Release, is PressInteraction.Cancel -> {
                    if (!reduced) grow.animateTo(1f, BaseMotionSpecs.linkPress())
                    delay(BaseMotionSpecs.LinkReleaseDelayMillis)
                    if (reduced) shown.snapTo(0f) else shown.animateTo(0f, BaseMotionSpecs.linkRelease())
                }
            }
        }
    }
    return drawBehind {
        val a = shown.value
        if (a <= 0f) return@drawBehind
        // Telegram's LinkPath: the lines of the text, 2.5 wider on each side (half its radius of 5), corners of 4.
        val pad = 2.5.dp.toPx()
        val corner = CornerRadius(4.dp.toPx())
        val box = Rect(-pad, 0f, size.width + pad, size.height)
        // Telegram's two layers of its link selection color: the whole box at 0.2, in within the first fifth of the press,
        // and the ripple at 0.8, a circle from the touch that covers the box at the end of the press.
        val g = grow.value
        val whole = selection.copy(alpha = selection.alpha * 0.2f * minOf(1f, g * 5f) * a)
        val ripple = selection.copy(alpha = selection.alpha * 0.8f * a)
        drawRoundRect(whole, box.topLeft, box.size, corner)
        if (g >= 1f) {
            drawRoundRect(ripple, box.topLeft, box.size, corner)
        } else {
            val c = if (touch.isSpecified) touch else box.center
            val far = maxOf((box.topLeft - c).getDistance(), (box.topRight - c).getDistance(), (box.bottomLeft - c).getDistance(), (box.bottomRight - c).getDistance())
            val circle = Path().apply { addOval(Rect(c, far * g)) }
            clipPath(circle) { drawRoundRect(ripple, box.topLeft, box.size, corner) }
        }
    }
}

/** Styles for links inside an `AnnotatedString`. */
@Composable
public fun linkStyles(): TextLinkStyles {
    val colors = BaseTheme.colors
    val selection = telegramPalette.linkSelection
    return remember(colors, selection) {
        TextLinkStyles(
            style = SpanStyle(color = colors.contentPrimary, fontWeight = FontWeight.Medium, textDecoration = TextDecoration.Underline),
            hoveredStyle = SpanStyle(color = colors.contentSecondary),
            // Telegram keeps the link's color while pressed and draws its link selection color behind.
            pressedStyle = SpanStyle(background = selection),
        )
    }
}
