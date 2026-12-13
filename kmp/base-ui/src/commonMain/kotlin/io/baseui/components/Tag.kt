package io.baseui.components

import io.baseui.foundation.withClickSound
import io.baseui.foundation.singleTouch
import io.baseui.theme.BaseMotionSpecs
import io.baseui.foundation.pressBounce
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.platform.ViewConfiguration
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Close
import io.baseui.foundation.baseClickable
import io.baseui.foundation.baseIndication
import io.baseui.foundation.focusRing
import io.baseui.theme.BaseHue
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme
import io.baseui.theme.tagColors
import kotlin.math.min

/** Emphasis of a [Tag]. */
public enum class TagKind {
    /** Solid fill, for promotions, status and new features. Use it sparingly. */
    Primary,

    /** Light fill, for properties and categories. */
    Secondary,
}

/** Height and type size of a [Tag]. */
public enum class TagSize(
    internal val height: Dp,
    internal val padding: Dp,
    internal val gap: Dp,
    internal val icon: Dp,
    internal val border: Dp,
    internal val shape: Shape,
) {
    /** 20 high. */
    XSmall(20.dp, 4.dp, 4.dp, 12.dp, 1.dp, BaseRadius.small),

    /** 24 high, the default. */
    Small(24.dp, 6.dp, 8.dp, 12.dp, 1.dp, BaseRadius.small),

    /** 32 high. */
    Medium(32.dp, 8.dp, 8.dp, 16.dp, 1.dp, BaseRadius.small),

    /** 40 high. */
    Large(40.dp, 10.dp, 12.dp, 20.dp, 2.dp, BaseRadius.small),
}

/**
 * A keyword that labels an element: its status, category or a key property.
 *
 * Pass [onClick] to make it a selection tag, and [onDismiss] to let people remove it.
 *
 * @param selected the tag is picked. Only for tags with [onClick].
 * @param leading artwork before the label, usually an [Icon].
 * @param trailing artwork after the label, such as a caret.
 * @param dismissLabel the action that screen readers name after the text of the tag: "Double-tap to delete".
 * @param interactionSource receives the presses and focus of a tag that can be tapped. Pass your own to follow them, or to
 *   show the pressed look without a finger.
 */
@Composable
public fun Tag(
    text: String,
    modifier: Modifier = Modifier,
    color: BaseHue = BaseHue.Gray,
    kind: TagKind = TagKind.Secondary,
    size: TagSize = TagSize.Small,
    enabled: Boolean = true,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    dismissLabel: String = BaseTheme.strings.delete,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val hue = color.tagColors()
    val primary = kind == TagKind.Primary
    val fill = when {
        !enabled -> hue.backgroundStateDisabled
        primary -> hue.backgroundPrimary
        else -> hue.backgroundSecondary
    }
    val ink = when {
        !enabled -> hue.contentStateDisabled
        primary -> hue.contentPrimary
        color == BaseHue.Gray -> BaseTheme.colors.contentPrimary
        else -> hue.contentSecondary
    }
    // Every color has a border, also on display tags. Disabled tags have none.
    val border = when {
        !enabled -> null
        selected && (onClick != null || onDismiss != null) -> BorderStroke(
            if (size == TagSize.XSmall) 1.5.dp else size.border + 1.dp,
            // Base's text gives borderSelected to a selected secondary gray tag; its pictures and the Figma file use gray600.
            if (primary) BaseTheme.colors.borderSelected else hue.borderSecondarySelected,
        )
        else -> BorderStroke(size.border, if (primary) hue.borderPrimaryUnselected else hue.borderSecondaryUnselected)
    }
    val source = interactionSource
    val style = with(BaseTheme.typography) {
        when (size) {
            TagSize.XSmall -> labelXSmall
            TagSize.Small -> labelSmall
            TagSize.Medium -> labelMedium
            TagSize.Large -> labelLarge
        }
    }
    Row(
        modifier = modifier
            // Telegram's chips shrink by 10% while pressed and spring back with a tension of 1.5.
            .pressBounce(source, enabled = enabled && (onClick != null || onDismiss != null), amount = BaseMotionSpecs.SmallPressShrink, tension = BaseMotionSpecs.SmallPressTension)
            .focusRing(source, size.shape)
            .clip(size.shape)
            .background(fill)
            .then(if (border != null) Modifier.border(border, size.shape) else Modifier)
            .then(
                when {
                    onClick != null -> Modifier
                        .baseClickable(source, enabled, Role.Button, onClick = onClick)
                        .semantics {
                            this.selected = selected
                            // One element with every action, as Base asks for tags that can be tapped: the cross is not read
                            // on its own, so VoiceOver never says the same name twice.
                            if (onDismiss != null && enabled) {
                                customActions = listOf(CustomAccessibilityAction(dismissLabel) { onDismiss(); true })
                            }
                        }
                    // Nothing else to tap: the whole tag removes itself.
                    onDismiss != null -> Modifier.baseClickable(source, enabled, Role.Button, onClickLabel = dismissLabel, onClick = onDismiss)
                    else -> Modifier
                },
            )
            .heightIn(min = size.height)
            .padding(start = size.padding, end = if (onDismiss == null) size.padding else 0.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProvideContentStyle(ink, style) {
            CompositionLocalProvider(LocalIconSize provides size.icon) {
                Row(Modifier.weight(1f, fill = false), Arrangement.spacedBy(size.gap), Alignment.CenterVertically) {
                    leading?.invoke()
                    Text(text, Modifier.weight(1f, fill = false), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    trailing?.invoke()
                }
                val room = PaddingValues(start = size.gap, end = size.padding)
                if (onDismiss != null && onClick == null) {
                    Icon(MaterialSymbols.Rounded.Close, null, Modifier.padding(room).size(size.icon).requiredSize(size.icon + 4.dp), size = size.icon + 4.dp)
                } else if (onDismiss != null) {
                    Cross(size.icon, room, enabled, onDismiss)
                }
            }
        }
    }
}

/**
 * A cross of its own in a tag that does something else. Screen readers reach it as an action of the tag. It is drawn 4 larger
 * than the [size] it takes. Its touch area ends where the label starts, so it is narrower than Base's minimum of 48.
 */
@Composable
private fun Cross(size: Dp, room: PaddingValues, enabled: Boolean, onClick: () -> Unit) {
    val touch = LocalViewConfiguration.current
    val narrow = remember(touch) {
        object : ViewConfiguration by touch {
            override val minimumTouchTargetSize = DpSize(0.dp, touch.minimumTouchTargetSize.height)
        }
    }
    val source = remember { MutableInteractionSource() }
    CompositionLocalProvider(LocalViewConfiguration provides narrow) {
        Box(Modifier.singleTouch().clickable(source, null, enabled, onClick = withClickSound(onClick)).clearAndSetSemantics {}.padding(room)) {
            Icon(MaterialSymbols.Rounded.Close, null, Modifier.size(size).requiredSize(size + 4.dp).clip(BaseRadius.small).indication(source, baseIndication()), size = size + 4.dp)
        }
    }
}
