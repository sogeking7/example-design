package io.baseui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Check
import com.composables.icons.materialsymbols.rounded.Exclamation
import com.composables.icons.materialsymbols.rounded.Info_i
import io.baseui.theme.BaseTheme

/** The status a [StatusBadge], [Banner] or [SystemBanner] communicates. */
public enum class Status {
    Information,
    Negative,
    Positive,
    Warning,
}

/**
 * Base's status artwork: a dark shape with an icon and a ring in the color of the [status], a triangle for warnings.
 *
 * @param ringColor color around the shape. Follows the status by default.
 * @param contentDescription what screen readers say. Null by default, since the text next to it says the same.
 */
@Composable
public fun StatusBadge(
    status: Status,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    ringColor: Color = statusColor(status),
    contentDescription: String? = null,
) {
    val fill = BaseTheme.colors.backgroundAlwaysDark
    val glyph = BaseTheme.colors.contentOnColor
    Box(
        modifier = modifier.size(size).drawBehind {
            val ring = this.size.minDimension * 0.07f
            if (status == Status.Warning) {
                val path = Path().apply {
                    moveTo(this@drawBehind.size.width / 2, ring)
                    lineTo(this@drawBehind.size.width - ring, this@drawBehind.size.height - ring * 1.5f)
                    lineTo(ring, this@drawBehind.size.height - ring * 1.5f)
                    close()
                }
                drawPath(path, ringColor, style = Stroke(ring * 2, join = StrokeJoin.Round))
                drawPath(path, fill)
            } else {
                drawCircle(ringColor)
                drawCircle(fill, this.size.minDimension / 2 - ring)
            }
        },
        contentAlignment = Alignment.Center,
    ) {
        val symbol = when (status) {
            Status.Positive -> MaterialSymbols.Rounded.Check
            Status.Information -> MaterialSymbols.Rounded.Info_i
            else -> MaterialSymbols.Rounded.Exclamation
        }
        // The triangle is widest at the bottom.
        val down = if (status == Status.Warning) size * 0.08f else 0.dp
        Icon(symbol, contentDescription = contentDescription, modifier = Modifier.offset(y = down), size = size * 0.53f, tint = glyph)
    }
}

@Composable
internal fun statusColor(status: Status): Color = with(BaseTheme.colors) {
    when (status) {
        Status.Information -> backgroundAccent
        Status.Negative -> backgroundNegative
        Status.Positive -> backgroundPositive
        Status.Warning -> backgroundWarning
    }
}
