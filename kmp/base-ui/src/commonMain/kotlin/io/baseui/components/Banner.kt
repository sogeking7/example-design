package io.baseui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Chevron_right
import com.composables.icons.materialsymbols.rounded.Close
import com.composables.icons.materialsymbols.roundedfilled.Check_circle
import com.composables.icons.materialsymbols.roundedfilled.Error
import com.composables.icons.materialsymbols.roundedfilled.Info
import com.composables.icons.materialsymbols.roundedfilled.Warning
import io.baseui.foundation.Announcement
import io.baseui.foundation.baseClickable
import io.baseui.foundation.roomyLines
import io.baseui.theme.BaseMotion
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme
import io.baseui.theme.LocalContentColor
import io.baseui.theme.orFade
import kotlin.math.min

/** Emphasis of a [Banner]. */
public enum class BannerHierarchy {
    /** Light fill, for most messages. */
    Low,

    /** Solid fill, for messages that people must not miss. */
    High,
}

/** Artwork at the start of a [Banner]. */
public enum class BannerArtwork {
    None,

    /** An icon of 24 that matches the status. */
    Icon,

    /** A [StatusBadge] of 40. */
    Badge,
}

/**
 * A message inside a page that stays until its cause is gone or the person dismisses it.
 *
 * For a link or a highlighted word, pass an `AnnotatedString`.
 *
 * @param actionText label of one small button.
 * @param actionBelow puts the button under the text. Use it for long labels.
 * @param onDismiss shows a close button instead of the text button.
 * @param nested uses smaller corners, for a banner inside a card or sheet.
 * @param artwork what shows at the start, unless [leading] replaces it.
 * @param color background from a token, when the color of the [status] does not fit. [contentColor] must be readable on it.
 * @param actionColor fill of the button, for a [color] of your own: Base fits the button to the background, so pick a
 *   token that stands out from [color]. Its label is [contentColor]. Unset, the button keeps a step of the [status] hue.
 * @param trailing a small icon button in place of the close button, such as an info icon or a chevron.
 */
@Composable
public fun Banner(
    title: String?,
    modifier: Modifier = Modifier,
    message: String? = null,
    status: Status = Status.Information,
    hierarchy: BannerHierarchy = BannerHierarchy.Low,
    artwork: BannerArtwork = BannerArtwork.Icon,
    actionText: String? = null,
    onAction: () -> Unit = {},
    actionBelow: Boolean = false,
    onDismiss: (() -> Unit)? = null,
    dismissLabel: String = BaseTheme.strings.dismiss,
    nested: Boolean = false,
    color: Color = Color.Unspecified,
    contentColor: Color = Color.Unspecified,
    actionColor: Color = Color.Unspecified,
    titleMaxLines: Int = Int.MAX_VALUE,
    messageMaxLines: Int = Int.MAX_VALUE,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Banner(
        title?.let { AnnotatedString(it) }, modifier, message?.let { AnnotatedString(it) }, status, hierarchy, artwork, actionText, onAction,
        actionBelow, onDismiss, dismissLabel, nested, color, contentColor, actionColor, titleMaxLines, messageMaxLines, leading, trailing,
    )
}

/** A [Banner] with styled text: bold or underlined words, links or inline icons. */
@Composable
public fun Banner(
    title: AnnotatedString?,
    modifier: Modifier = Modifier,
    message: AnnotatedString? = null,
    status: Status = Status.Information,
    hierarchy: BannerHierarchy = BannerHierarchy.Low,
    artwork: BannerArtwork = BannerArtwork.Icon,
    actionText: String? = null,
    onAction: () -> Unit = {},
    actionBelow: Boolean = false,
    onDismiss: (() -> Unit)? = null,
    dismissLabel: String = BaseTheme.strings.dismiss,
    nested: Boolean = false,
    color: Color = Color.Unspecified,
    contentColor: Color = Color.Unspecified,
    actionColor: Color = Color.Unspecified,
    titleMaxLines: Int = Int.MAX_VALUE,
    messageMaxLines: Int = Int.MAX_VALUE,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    val c = BaseTheme.colors
    val p = BaseTheme.primitives
    val high = hierarchy == BannerHierarchy.High
    val fill = if (color.isSpecified) {
        color
    } else if (high) {
        statusColor(status)
    } else {
        when (status) {
            Status.Information -> c.backgroundAccentLight
            Status.Negative -> c.backgroundNegativeLight
            Status.Positive -> c.backgroundPositiveLight
            Status.Warning -> c.backgroundWarningLight
        }
    }
    val highWarning = high && status == Status.Warning
    val ink = if (contentColor.isSpecified) contentColor else if (!high) c.contentPrimary else if (highWarning) c.contentOnColorInverse else c.contentOnColor
    // Base labels the button of a High warning contentPrimary, unlike its icon and text.
    val buttonInk = if (highWarning && !contentColor.isSpecified) c.contentPrimary else ink
    val hue = when (status) {
        Status.Information -> p.blue
        Status.Negative -> p.red
        Status.Positive -> p.green
        Status.Warning -> p.yellow
    }
    val buttonFill = when {
        !c.isLight -> if (high) hue.c300 else hue.c200
        !high -> hue.c100
        status == Status.Warning -> hue.c200
        else -> hue.c700
    }
    // Base fits the button to the background token: with a background of your own, pass the button's fill too.
    val colors = if (actionColor.isSpecified) {
        ButtonColors(actionColor, buttonInk, buttonInk, actionColor, inverseOverlay = actionColor.luminance() < 0.5f)
    } else {
        ButtonColors(buttonFill, buttonInk, buttonInk, buttonFill, inverseOverlay = high && status != Status.Warning)
    }
    val shape = if (nested) BaseRadius.medium else BaseRadius.large

    Announcement(listOfNotNull(title, message).joinToString().ifEmpty { null }, atOnce = false)
    ProvideContentStyle(ink, BaseTheme.typography.paragraphMedium) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .clip(shape)
                .background(fill),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val hasArtwork = leading != null || artwork != BannerArtwork.None
            var textHeight by remember { mutableIntStateOf(0) }
            if (hasArtwork) {
                // With the button below, it stands in the middle of the text only.
                val beside = Modifier.align(Alignment.Top).layout { measurable, constraints ->
                    val picture = measurable.measure(constraints)
                    layout(picture.width, picture.height) { picture.place(0, ((textHeight - picture.height) / 2).coerceAtLeast(0)) }
                }
                Box(Modifier.padding(start = 16.dp, top = 16.dp, bottom = 16.dp).then(if (actionBelow) beside else Modifier)) {
                    when {
                        leading != null -> leading()
                        artwork == BannerArtwork.Badge ->
                            StatusBadge(status, size = 40.dp, ringColor = if (high) c.backgroundAlwaysLight else statusColor(status))
                        else -> StatusGlyph(status, LocalContentColor.current)
                    }
                }
            }
            val textEnd = if (onDismiss != null || trailing != null) 0.dp else if (actionText != null && !actionBelow) 8.dp else 16.dp
            Column(Modifier.weight(1f).padding(start = 16.dp, top = 16.dp, end = textEnd, bottom = 16.dp)) {
                // Read in one go, before the buttons.
                Column(Modifier.onSizeChanged { textHeight = it.height }.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }) {
                    if (title != null) Text(title, style = BaseTheme.typography.labelMedium, maxLines = titleMaxLines, overflow = TextOverflow.Ellipsis)
                    if (message != null) {
                        Text(message, Modifier.padding(top = if (title != null) 4.dp else 0.dp), maxLines = messageMaxLines, overflow = TextOverflow.Ellipsis)
                    }
                }
                if (actionText != null && actionBelow) BannerButton(actionText, colors, onAction, Modifier.padding(top = 8.dp))
            }
            when {
                trailing != null -> Box(Modifier.size(48.dp), Alignment.Center) { trailing() }
                onDismiss != null -> IconTarget(MaterialSymbols.Rounded.Close, dismissLabel, onDismiss, tint = ink)

                actionText != null && !actionBelow -> BannerButton(actionText, colors, onAction, Modifier.padding(end = 16.dp))
            }
        }
    }
}

@Composable
private fun BannerButton(text: String, colors: ButtonColors, onClick: () -> Unit, modifier: Modifier) {
    ButtonSurface(
        onClick = onClick,
        modifier = modifier,
        kind = ButtonKind.Secondary,
        size = ButtonSize.Small,
        shape = CircleShape,
        enabled = true,
        loading = false,
        selected = false,
        backgroundSafe = false,
        interactionSource = remember { MutableInteractionSource() },
        colors = colors,
    ) { ButtonContent(ButtonSize.Small, null, null) { Text(text, maxLines = roomyLines(), overflow = TextOverflow.Ellipsis) } }
}

/** The icon of 24 for a [status]: an "i", an exclamation mark, a check, or a triangle for warnings. */
@Composable
internal fun StatusGlyph(status: Status, tint: Color) {
    when (status) {
        Status.Positive -> Icon(MaterialSymbols.RoundedFilled.Check_circle, contentDescription = null, size = 24.dp, tint = tint)
        Status.Negative -> Icon(MaterialSymbols.RoundedFilled.Error, contentDescription = null, size = 24.dp, tint = tint)
        Status.Information -> Icon(MaterialSymbols.RoundedFilled.Info, contentDescription = null, size = 24.dp, tint = tint)
        Status.Warning -> Icon(MaterialSymbols.RoundedFilled.Warning, contentDescription = null, size = 24.dp, tint = tint)
    }
}

/**
 * One line at the top of the app about the state of the whole system: offline, recording, an ongoing call.
 *
 * Place it above the navigation header. It colors the status bar too, so the header below gets `WindowInsets(0)` while
 * the banner shows.
 *
 * @param icon replaces the icon that matches the [status].
 * @param showIcon whether there is an icon at the start.
 * @param onClick opens details. Adds a chevron, unless [onDismiss] puts a close button there.
 * @param actionText an underlined word after [text] that says what a tap does, such as "Try again".
 * @param onDismiss shows a close button at the end.
 * @param windowInsets space to keep free for the system, by default the status bar.
 */
@Composable
public fun SystemBanner(
    text: String,
    modifier: Modifier = Modifier,
    status: Status = Status.Information,
    icon: ImageVector? = null,
    showIcon: Boolean = true,
    visible: Boolean = true,
    onClick: (() -> Unit)? = null,
    actionText: String? = null,
    onDismiss: (() -> Unit)? = null,
    dismissLabel: String = BaseTheme.strings.dismiss,
    windowInsets: WindowInsets = WindowInsets.statusBars,
) {
    val motion = tween<IntSize>(BaseMotion.timing300, easing = BaseMotion.easeOutQuinticCurve)
    val c = BaseTheme.colors
    val ink = if (status == Status.Warning) c.contentPrimary else c.contentOnColor
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = expandVertically(motion).orFade(),
        exit = shrinkVertically(motion).orFade(),
    ) {
        Announcement(listOfNotNull(text, actionText).joinToString())
        Row(
            modifier = Modifier.fillMaxWidth().background(statusColor(status)).windowInsetsPadding(windowInsets).heightIn(min = 48.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .then(if (onClick != null) Modifier.baseClickable(null, role = Role.Button, inverse = status != Status.Warning, onClick = onClick) else Modifier)
                    .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (showIcon) {
                    Box(Modifier.width(64.dp), Alignment.Center) {
                        if (icon != null) Icon(icon, contentDescription = null, tint = ink) else StatusGlyph(status, ink)
                    }
                } else {
                    Spacer(Modifier.width(16.dp))
                }
                Text(
                    text = buildAnnotatedString {
                        append(text)
                        if (actionText != null) {
                            append(" ")
                            withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) { append(actionText) }
                        }
                    },
                    modifier = Modifier.weight(1f).padding(vertical = 16.dp),
                    color = ink,
                    style = BaseTheme.typography.labelSmall,
                )
                if (onClick != null && onDismiss == null) {
                    Box(Modifier.width(64.dp), Alignment.Center) { Icon(MaterialSymbols.Rounded.Chevron_right, null, Modifier, 16.dp, ink) }
                } else if (onDismiss == null) {
                    Spacer(Modifier.width(16.dp))
                }
            }
            if (onDismiss != null) {
                Box(
                    Modifier.size(64.dp, 48.dp).baseClickable(null, role = Role.Button, inverse = status != Status.Warning, onClick = onDismiss),
                    Alignment.Center,
                ) { Icon(MaterialSymbols.Rounded.Close, dismissLabel, Modifier, 16.dp, ink) }
            }
        }
    }
}
