package io.baseui.components

import io.baseui.foundation.withClickSound
import io.baseui.foundation.singleTouch
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Arrow_forward
import com.composables.icons.materialsymbols.rounded.Close
import io.baseui.foundation.BaseIndication
import io.baseui.foundation.focusRing
import io.baseui.foundation.isApplePlatform
import io.baseui.foundation.roomyLines
import io.baseui.theme.BaseDarkColors
import io.baseui.theme.BaseLightColors
import io.baseui.theme.BaseLightPrimitives
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme
import io.baseui.theme.LocalBaseColors

/** Where the artwork of a [MessageCard] goes. */
public enum class MessageCardArtwork {
    /** Fills the end of the card, 112 wide. */
    Trailing,

    /** Spans the top of the card, 132 high. */
    Top,
}

/**
 * Promotes a feature or offer inside a feed, with artwork and one action.
 *
 * Text and button colors follow [color], so that they stay readable on light and dark fills. Choose a primitive or
 * brand color, or white, and keep the card the same in the light and dark theme.
 *
 * @param onClick runs on a tap anywhere on the card, or null for a card that only informs.
 * @param buttonText label of the action. It is part of the card, which is one button for screen readers.
 * @param tertiaryButton shows the action as plain text with an arrow instead of a pill.
 * @param artwork an image or illustration that fills its area. Use `ContentScale.Crop`.
 * @param artworkSize width of the trailing artwork or height of the one on top: 112 and 132 by default.
 * @param loading shows placeholders in place of the content.
 * @param onDismiss shows a close button on the artwork. VoiceOver offers it as an action of the card.
 */
@Composable
public fun MessageCard(
    title: String,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    description: String? = null,
    buttonText: String? = null,
    tertiaryButton: Boolean = false,
    color: Color = BaseTheme.colors.backgroundAlwaysLight,
    artworkPlacement: MessageCardArtwork = MessageCardArtwork.Trailing,
    artworkSize: Dp = if (artworkPlacement == MessageCardArtwork.Top) 132.dp else 112.dp,
    loading: Boolean = false,
    onDismiss: (() -> Unit)? = null,
    dismissLabel: String = BaseTheme.strings.dismiss,
    artwork: (@Composable () -> Unit)? = null,
) {
    val c = BaseTheme.colors
    val dark = color.luminance() < 0.3f
    val white = color == c.backgroundAlwaysLight
    val ink = if (dark) c.contentOnColor else c.contentOnColorInverse
    val shape = BaseRadius.large
    val source = remember { MutableInteractionSource() }
    val loadingText = BaseTheme.strings.loading
    // These follow the fill, which does not change with the theme.
    val blocks = if (dark) BaseDarkColors else BaseLightColors
    val overlay = if (dark) Color.White else Color.Black
    val indication = BaseIndication(overlay.copy(alpha = if (dark) 0.1f else 0.04f), overlay.copy(alpha = if (dark) 0.2f else 0.08f))
    val trailingArtwork = artwork != null && artworkPlacement == MessageCardArtwork.Trailing
    val textEnd = if (trailingArtwork) 8.dp else 16.dp
    val text = @Composable { textModifier: Modifier ->
        Column(textModifier.padding(start = 16.dp, top = 16.dp, end = textEnd, bottom = 16.dp)) {
            if (loading) {
                CompositionLocalProvider(LocalBaseColors provides blocks) {
                    // As high as the card with its content, so that nothing jumps.
                    Placeholder(Modifier.fillMaxWidth().height(28.dp), BaseRadius.small)
                    if (description != null) Placeholder(Modifier.padding(top = 4.dp).fillMaxWidth().height(40.dp), BaseRadius.small)
                    if (buttonText != null) {
                        // The picture of the loading card draws the block of the pill button square.
                        Placeholder(
                            if (tertiaryButton) Modifier.padding(top = 14.dp, bottom = 10.dp).size(53.dp, 16.dp) else Modifier.padding(top = 12.dp).size(60.dp, 36.dp),
                            if (tertiaryButton) BaseRadius.small else BaseRadius.none,
                        )
                    }
                }
                return@Column
            }
            // Without artwork below it, the close button would cover the title.
            Text(title, Modifier.padding(end = if (onDismiss != null && artwork == null) 32.dp else 0.dp), ink, BaseTheme.typography.headingXSmall)
            if (description != null) Text(description, Modifier.padding(top = 4.dp), ink, BaseTheme.typography.paragraphSmall)
            if (buttonText != null) {
                // `Gray200` on a white card, as the page writes. Its picture shows a lighter gray, #E8E8E8.
                val fill = if (tertiaryButton) Color.Transparent else if (white) BaseLightPrimitives.gray.c200 else c.backgroundAlwaysLight
                val buttonInk = if (tertiaryButton) ink else c.contentOnColorInverse
                Row(
                    modifier = Modifier
                        .padding(top = if (tertiaryButton) 4.dp else 12.dp)
                        .background(fill, BaseRadius.pill)
                        .sizeIn(minWidth = if (tertiaryButton) 0.dp else ButtonSize.Small.minWidth, minHeight = ButtonSize.Small.height)
                        .padding(horizontal = if (tertiaryButton) 0.dp else ButtonSize.Small.horizontalPadding),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, if (tertiaryButton) Alignment.Start else Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = buttonText,
                        modifier = Modifier.weight(1f, fill = false),
                        color = buttonInk,
                        style = ButtonSize.Small.textStyle,
                        maxLines = roomyLines(),
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (tertiaryButton) Icon(MaterialSymbols.Rounded.Arrow_forward, null, size = ButtonSize.Small.artwork, tint = buttonInk)
                }
            }
        }
    }
    val art = @Composable { artModifier: Modifier ->
        if (loading) {
            CompositionLocalProvider(LocalBaseColors provides blocks) { Placeholder(artModifier, BaseRadius.none) }
        } else if (artwork != null) {
            Box(artModifier.drawWithContent { drawContent(); drawRect(c.backgroundOverlayArt) }, propagateMinConstraints = true) { artwork() }
        }
    }
    Box(modifier.fillMaxWidth()) {
        Box(
            Modifier
                .fillMaxWidth()
                .focusRing(source, shape)
                .clip(shape)
                .background(color)
                .background(c.backgroundOverlayArt)
                .then(if (dark) Modifier else Modifier.border(2.dp, c.borderOpaque, shape))
                .then(
                    if (onClick != null && !loading) {
                        Modifier.singleTouch().clickable(source, indication, role = Role.Button, onClick = withClickSound(onClick))
                    } else {
                        Modifier.semantics(mergeDescendants = true) {}
                    },
                )
                .semantics {
                    if (loading) contentDescription = loadingText
                    if (onDismiss != null && isApplePlatform) {
                        customActions = listOf(
                            CustomAccessibilityAction(dismissLabel) {
                                onDismiss()
                                true
                            },
                        )
                    }
                },
        ) {
            if (artworkPlacement == MessageCardArtwork.Top) {
                Column {
                    if (artwork != null) art(Modifier.fillMaxWidth().height(artworkSize))
                    text(Modifier)
                }
            } else {
                Row(Modifier.height(IntrinsicSize.Min)) {
                    text(Modifier.weight(1f))
                    if (artwork != null) art(Modifier.width(artworkSize).fillMaxHeight())
                }
            }
        }
        if (onDismiss != null && !loading) {
            val scrim = if (dark) c.backgroundAlwaysDark.copy(alpha = 0.4f) else c.backgroundAlwaysLight.copy(alpha = 0.6f)
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .then(if (isApplePlatform) Modifier.clearAndSetSemantics {} else Modifier)
                    .singleTouch().clickable(null, null, role = Role.Button, onClick = withClickSound(onDismiss))
                    .padding(6.dp)
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(scrim),
                contentAlignment = Alignment.Center,
            ) { Icon(MaterialSymbols.Rounded.Close, dismissLabel, size = 16.dp, tint = ink) }
        }
    }
}
