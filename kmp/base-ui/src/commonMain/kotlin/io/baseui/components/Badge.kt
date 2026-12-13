package io.baseui.components

import io.baseui.theme.BaseMotionSpecs
import io.baseui.foundation.RollingText
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.EaseIn
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.text
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.baseui.foundation.isApplePlatform
import io.baseui.theme.BaseTheme
import kotlin.math.max
import kotlin.math.min

/** What a badge communicates. */
public enum class BadgeColor {
    /** New activity without urgency. The right choice for most badges. */
    Accent,

    /** Positive or completed. */
    Positive,

    /** Needs attention before something fails or expires. */
    Warning,

    /** Something failed and needs a resolution. */
    Negative,

    /** For brand colored surfaces. */
    OnBrand,
}

/** Size of a [NotificationBadge]. */
public enum class BadgeSize(internal val height: Dp, internal val icon: Dp) {
    /** 16 high: inside navigation tabs and on icon buttons. */
    Small(16.dp, 10.dp),

    /** 20 high: in list items and next to larger elements. */
    Medium(20.dp, 12.dp),
}

/**
 * A count of things that need attention. Attach it to an element that people can tap, see [BadgedBox].
 *
 * Nothing shows when [count] is zero. Describe the count in the label of the parent element, e.g. "Inbox, 5 unread
 * messages": screen readers skip the badge itself.
 *
 * @param max larger numbers show as this number and a plus, e.g. "9+".
 */
@Composable
public fun NotificationBadge(
    count: Int,
    modifier: Modifier = Modifier,
    color: BadgeColor = BadgeColor.Accent,
    size: BadgeSize = BadgeSize.Medium,
    max: Int = 99,
) {
    // Telegram's counter: it grows in from nothing with an overshoot and shrinks away, its number rolls, and a count that
    // goes up swells to 1.1 and back.
    val reduced = BaseTheme.reducedMotion
    val last = remember { RememberedCount(count) }
    if (count > 0) last.value = count
    val shown = last.value
    val presence = remember { Animatable(if (count > 0) 1f else 0f) }
    LaunchedEffect(count > 0) {
        val target = if (count > 0) 1f else 0f
        if (reduced) presence.snapTo(target)
        else presence.animateTo(target, if (count > 0) BaseMotionSpecs.badgeIn() else BaseMotionSpecs.badgeOut())
    }
    if (count <= 0 && presence.value == 0f && !presence.isRunning) return
    val swell = remember { Animatable(0f) }
    val before = remember { RememberedCount(count) }
    LaunchedEffect(count) {
        val grew = count > before.value && before.value > 0
        before.value = count
        if (grew && !reduced) {
            swell.snapTo(0f)
            swell.animateTo(1f, BaseMotionSpecs.countChange())
        }
    }
    NotificationBadgeSurface(
        modifier.graphicsLayer {
            // Up to 1.1 halfway, easing out, then back, easing in.
            val s = swell.value
            val pulse = if (s <= 0f || s >= 1f) 0f else if (s < 0.5f) EaseOut.transform(s * 2f) else EaseIn.transform(2f - s * 2f)
            val scale = presence.value.coerceAtLeast(0f) * (1f + (BaseMotionSpecs.CountSwell - 1f) * pulse)
            scaleX = scale
            scaleY = scale
        },
        color,
        size,
    ) {
        RollingText(if (shown > max) "$max+" else shown.toString(), shown, Modifier.padding(horizontal = 4.dp)) { part, partModifier ->
            Text(text = part, modifier = partModifier, maxLines = 1, softWrap = false)
        }
    }
}

private class RememberedCount(var value: Int)

/** A notification badge with a filled icon, for alerts that have no number. */
@Composable
public fun NotificationBadge(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    color: BadgeColor = BadgeColor.Accent,
    size: BadgeSize = BadgeSize.Medium,
) {
    NotificationBadgeSurface(modifier, color, size) { Icon(icon, contentDescription = null, size = size.icon) }
}

@Composable
private fun NotificationBadgeSurface(
    modifier: Modifier,
    color: BadgeColor,
    size: BadgeSize,
    content: @Composable () -> Unit,
) {
    val c = BaseTheme.colors
    val (fill, ink) = when (color) {
        BadgeColor.Accent -> c.backgroundAccent to c.contentOnColor
        BadgeColor.Positive -> c.backgroundPositive to c.contentOnColor
        BadgeColor.Warning -> c.backgroundWarning to c.contentOnColorInverse
        BadgeColor.Negative -> c.backgroundNegative to c.contentOnColor
        BadgeColor.OnBrand -> c.backgroundAlwaysLight to c.backgroundAccent
    }
    Box(
        modifier = modifier
            .clearAndSetSemantics {}
            .heightIn(min = size.height)
            .widthIn(min = size.height)
            .background(fill, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        ProvideContentStyle(ink, BaseTheme.typography.labelXSmall, content)
    }
}

/**
 * A dot that hints at something new or changed, without a number. Attach it to an element that people can tap.
 *
 * @param outline ring of 2 around the dot that sets it off from the artwork behind it. On by default on iOS, as Base does.
 */
@Composable
public fun HintBadge(
    modifier: Modifier = Modifier,
    color: BadgeColor = BadgeColor.Accent,
    outline: Color = if (isApplePlatform && color != BadgeColor.OnBrand) BaseTheme.colors.backgroundPrimary else Color.Transparent,
) {
    val c = BaseTheme.colors
    val fill = when (color) {
        BadgeColor.Accent -> c.contentAccent
        BadgeColor.Positive -> c.contentPositive
        BadgeColor.Warning -> c.contentWarning
        BadgeColor.Negative -> c.contentNegative
        BadgeColor.OnBrand -> c.backgroundAlwaysLight
    }
    Spacer(
        modifier
            .size(8.dp)
            .drawBehind {
                // Both rings lie outside the dot of 8, 2 wide, as in Base's picture: the blue one of OnBrand too.
                val ring = if (color == BadgeColor.OnBrand) c.contentAccent else outline
                if (ring.alpha > 0f) drawCircle(ring, size.minDimension / 2 + 2.dp.toPx())
            }
            .background(fill, CircleShape),
    )
}

/**
 * Places a [badge] on the top end corner of [content], centered on the corner by default.
 *
 * ```
 * BadgedBox(badge = { NotificationBadge(3, size = BadgeSize.Small) }) { Icon(MaterialSymbols.Rounded.Menu, null) }
 * ```
 *
 * @param inset moves the badge towards the center. Use it for round content.
 */
@Composable
public fun BadgedBox(
    badge: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    inset: Dp = 0.dp,
    content: @Composable () -> Unit,
) {
    Layout(
        content = {
            Box { content() }
            Box { badge() }
        },
        modifier = modifier,
    ) { measurables, constraints ->
        val body = measurables[0].measure(constraints)
        val mark = measurables[1].measure(Constraints())
        val shift = inset.roundToPx()
        layout(body.width, body.height) {
            body.placeRelative(0, 0)
            mark.placeRelative(body.width - minOf(mark.width, mark.height) / 2 - shift, shift - mark.height / 2)
        }
    }
}
