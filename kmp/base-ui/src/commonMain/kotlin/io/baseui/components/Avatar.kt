package io.baseui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import io.baseui.foundation.LocalEnabled
import io.baseui.foundation.baseClickable
import io.baseui.foundation.focusRing
import io.baseui.foundation.says
import io.baseui.theme.BaseHue
import io.baseui.theme.BaseTheme
import io.baseui.theme.tagColors
import kotlin.math.hypot
import kotlin.math.roundToInt

/** Diameter of an [Avatar]. [icon] is the size of the icon fallback; Base has none at 80 and 112. */
public enum class AvatarSize(internal val diameter: Dp, internal val icon: Dp?) {
    /** 24 */
    XSmall(24.dp, 12.dp),

    /** 36 */
    Small(36.dp, 16.dp),

    /** 48, the default. */
    Medium(48.dp, 20.dp),

    /** 64 */
    Large(64.dp, 26.dp),

    /** 80 */
    XLarge(80.dp, null),

    /** 112 */
    XXLarge(112.dp, null),
}

/**
 * Represents a person or business with their initials, or with a photo once it is available.
 *
 * Load remote photos with the image library of your app and pass the resulting [Painter]. While [image] is null the
 * initials show, or the [icon].
 *
 * @param name full name. The initials come from it.
 * @param color fill behind the initials.
 * @param initials at most two letters, or one in the smallest size.
 * @param icon shows in place of the initials, for a business or a group. Only up to [AvatarSize.Large]: the larger sizes show
 * the initials, as Base has no icons there.
 * @param contentDescription what screen readers say. Pass null when the name stands next to the avatar.
 * @param enabled grays it out. Follows the row or tile around by default.
 * @param onClick makes the avatar a button.
 * @param badge something on the edge, such as a [HintBadge].
 * @param badgeAlignment where [badge] goes: the top for news, the bottom for a status.
 */
@Composable
public fun Avatar(
    name: String,
    modifier: Modifier = Modifier,
    image: Painter? = null,
    size: AvatarSize = AvatarSize.Medium,
    color: BaseHue = BaseHue.Blue,
    initials: String = initialsOf(name, if (size == AvatarSize.XSmall) 1 else 2),
    icon: ImageVector? = null,
    contentDescription: String? = name,
    enabled: Boolean = LocalEnabled.current,
    onClick: (() -> Unit)? = null,
    badgeAlignment: Alignment = Alignment.BottomEnd,
    badge: (@Composable () -> Unit)? = null,
) {
    val hue = color.tagColors()
    val colors = BaseTheme.colors
    val source = remember { MutableInteractionSource() }
    Box(modifier.size(size.diameter)) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .focusRing(source, CircleShape)
                .clip(CircleShape)
                .background(if (enabled) hue.backgroundPrimary else colors.backgroundStateDisabled)
                .then(if (onClick != null) Modifier.baseClickable(source, enabled, Role.Button, onClick = onClick) else Modifier)
                .semantics {
                    if (contentDescription != null) {
                        if (onClick != null) {
                            this.contentDescription = contentDescription
                        } else {
                            says(contentDescription)
                            role = Role.Image
                        }
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            val ink = if (enabled) hue.contentPrimary else colors.contentStateDisabled
            if (image != null) {
                Image(image, null, Modifier.matchParentSize(), contentScale = ContentScale.Crop, alpha = if (enabled) 1f else 0.4f)
            } else if (icon != null && size.icon != null) {
                Icon(icon, contentDescription = null, size = size.icon, tint = ink)
            } else {
                val style = with(BaseTheme.typography) {
                    when (size) {
                        AvatarSize.XSmall -> labelXSmall
                        AvatarSize.Small -> labelMedium
                        AvatarSize.Medium -> headingXSmall
                        AvatarSize.Large -> headingMedium
                        AvatarSize.XLarge -> headingXLarge
                        AvatarSize.XXLarge -> displayMedium
                    }
                }
                val letters = initials.take(if (size == AvatarSize.XSmall) 1 else 2)
                // The circle does not grow with the font size, so its letters do not either.
                val scale = LocalDensity.current.fontScale
                val fixed = style.copy(fontSize = style.fontSize / scale, lineHeight = style.lineHeight / scale)
                Text(letters, Modifier.clearAndSetSemantics {}, ink, fixed, maxLines = 1, softWrap = false)
            }
        }
        if (badge != null) Layout(badge, Modifier.matchParentSize()) { measurables, constraints ->
            val parts = measurables.map { it.measure(Constraints()) }
            val middle = constraints.maxWidth / 2f
            layout(constraints.maxWidth, constraints.maxHeight) {
                // The center of the badge lies on the edge of the circle, not in the corner of the square around it.
                val spot = badgeAlignment.align(IntSize.Zero, IntSize(200, 200), layoutDirection)
                val x = (spot.x - 100) / 100f
                val y = (spot.y - 100) / 100f
                val reach = middle / hypot(x, y).coerceAtLeast(1f)
                parts.forEach { it.place((middle + x * reach - it.width / 2f).roundToInt(), (middle + y * reach - it.height / 2f).roundToInt()) }
            }
        }
    }
}

/** First letters of the first and last word of [name], at most [count]. */
internal fun initialsOf(name: String, count: Int): String {
    val words = name.split(' ').filter { it.isNotBlank() }
    val picked = if (words.size > 1 && count > 1) listOf(words.first(), words.last()) else words.take(1)
    return picked.joinToString("") { it.first().uppercase() }
}
