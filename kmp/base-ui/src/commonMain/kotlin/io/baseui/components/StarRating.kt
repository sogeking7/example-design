package io.baseui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.VectorPath
import androidx.compose.ui.graphics.vector.toPath
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Star
import com.composables.icons.materialsymbols.roundedfilled.Star
import io.baseui.foundation.adjustable
import io.baseui.foundation.baseClickable
import io.baseui.foundation.focusRing
import io.baseui.foundation.says
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme
import kotlin.math.roundToInt

/** Size of the stars in a [StarRating]. */
public enum class StarRatingSize(internal val star: Dp, internal val gap: Dp) {
    Small(16.dp, 2.dp),
    Medium(24.dp, 4.dp),

    /** The only size that people can interact with. */
    Large(48.dp, 8.dp),
}

/**
 * Shows a rating as filled stars, or asks for one.
 *
 * Screen readers see the stars that people can change as one adjustable element, named [label].
 *
 * @param value filled stars, 0 to 5. Display ratings round to whole stars.
 * @param onValueChange makes the stars tappable. Requires [StarRatingSize.Large].
 * @param label what the rating is about, for screen readers.
 */
@Composable
public fun StarRating(
    value: Int,
    modifier: Modifier = Modifier,
    size: StarRatingSize = StarRatingSize.Medium,
    onValueChange: ((Int) -> Unit)? = null,
    enabled: Boolean = true,
    label: String = BaseTheme.strings.rating,
) {
    require(onValueChange == null || size == StarRatingSize.Large) { "Only large ratings can be interactive" }
    val c = BaseTheme.colors
    val strings = BaseTheme.strings
    val source = remember { MutableInteractionSource() }
    fun set(stars: Int) {
        if (stars != value) onValueChange?.invoke(stars.coerceIn(0, MaxStars))
    }
    val behavior = if (onValueChange != null) {
        Modifier
            .focusRing(source, BaseRadius.none)
            .onKeyEvent {
                if (!enabled || it.type != KeyEventType.KeyDown) return@onKeyEvent false
                when (it.key) {
                    Key.DirectionUp -> set(value + 1)
                    Key.DirectionDown -> set(value - 1)
                    else -> return@onKeyEvent false
                }
                true
            }
            .clearAndSetSemantics {
                contentDescription = label
                stateDescription = if (value <= 0) strings.noRating else strings.stars(value)
                adjustable(value.toFloat(), 0f..MaxStars.toFloat(), 1f, MaxStars - 1, enabled) { set(it.roundToInt()) }
                if (!enabled) disabled()
            }
            .focusable(enabled, source)
    } else {
        Modifier.clearAndSetSemantics { says(strings.starsOf(value, MaxStars)) }
    }
    Row(modifier.then(behavior), Arrangement.spacedBy(size.gap)) {
        for (star in 1..MaxStars) {
            val filled = star <= value
            val color = when {
                !enabled -> c.contentStateDisabled
                filled -> c.contentPrimary
                size == StarRatingSize.Large -> c.contentTertiary
                else -> c.borderSelected
            }
            val tap = if (onValueChange != null) {
                Modifier.focusProperties { canFocus = false }.baseClickable(null, enabled) { set(star) }
            } else {
                Modifier
            }
            if (!filled && size == StarRatingSize.Large) {
                EmptyLargeStar(color, size.star, tap)
            } else {
                Icon(
                    imageVector = if (filled) MaterialSymbols.RoundedFilled.Star else MaterialSymbols.Rounded.Star,
                    contentDescription = null,
                    modifier = tap,
                    size = size.star,
                    tint = color,
                )
            }
        }
    }
}

/**
 * Base outlines the empty large star with a border of 3. The outline of the Material star is thicker at this size, so this one
 * draws the border along the edge of the filled star, inside it: empty and filled stars keep the same size.
 */
@Composable
private fun EmptyLargeStar(color: Color, size: Dp, modifier: Modifier) {
    val star = MaterialSymbols.RoundedFilled.Star
    val shape = remember(star) {
        Path().apply { star.root.forEach { node -> if (node is VectorPath) node.pathData.toPath(this) } }
    }
    Canvas(modifier.size(size)) {
        val factor = this.size.width / star.viewportWidth
        scale(factor, pivot = Offset.Zero) {
            // Twice the border, half of it cut away by the shape.
            clipPath(shape) { drawPath(shape, color, style = Stroke(2 * 3.dp.toPx() / factor)) }
        }
    }
}

private const val MaxStars = 5

/**
 * A rating as text: "4.9 ★ (120)".
 *
 * @param count number of ratings. It shows in parentheses.
 * @param trailingText any other words after the star.
 * @param description what screen readers say instead.
 */
@Composable
public fun DescriptiveRating(
    rating: String,
    modifier: Modifier = Modifier,
    count: String? = null,
    trailingText: String? = count?.let { "($it)" },
    color: Color = BaseTheme.colors.contentPrimary,
    style: TextStyle = BaseTheme.typography.labelMedium,
    description: String = listOfNotNull(BaseTheme.strings.rated(rating), count ?: trailingText).joinToString(),
) {
    val star = with(LocalDensity.current) { style.fontSize.toDp() }
    Row(
        modifier = modifier.clearAndSetSemantics { says(description) },
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(rating, color = color, style = style)
        Icon(MaterialSymbols.RoundedFilled.Star, contentDescription = null, size = star, tint = color)
        if (trailingText != null) Text(trailingText, color = color, style = style)
    }
}
