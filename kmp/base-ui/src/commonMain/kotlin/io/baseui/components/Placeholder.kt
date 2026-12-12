package io.baseui.components

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.unit.dp
import io.baseui.foundation.Announcement
import io.baseui.theme.BaseMotion
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme

/**
 * A shimmering block that stands in for content while it loads. Give it the size of the content it replaces.
 *
 * ```
 * Placeholder(Modifier.fillMaxWidth().height(142.dp), BaseRadius.large)
 * ```
 *
 * Put the placeholders of a screen in a [PlaceholderGroup]. Fade the content in with the `loaded` transition of [BaseTheme.transitions].
 */
@Composable
public fun Placeholder(modifier: Modifier = Modifier, shape: Shape = BaseRadius.medium) {
    val colors = BaseTheme.colors
    val sweep = if (BaseTheme.reducedMotion) {
        null
    } else {
        rememberInfiniteTransition(label = "placeholder").animateFloat(
            initialValue = -0.2f,
            targetValue = 1.2f,
            animationSpec = infiniteRepeatable(tween(BaseMotion.timing1000, easing = BaseMotion.easeAccelerateDecelerate)),
            label = "sweep",
        )
    }
    Spacer(
        modifier.clip(shape).drawBehind {
            val center = sweep?.value
            if (center == null) {
                drawRect(colors.backgroundTertiary)
            } else {
                // Moves at 45 degrees from the upper left to the lower right, from just outside to just outside.
                val half = (size.width + size.height) / 2
                val from = (center - 0.2f) * half
                val to = (center + 0.2f) * half
                drawRect(
                    Brush.linearGradient(
                        listOf(colors.backgroundTertiary, colors.backgroundSecondary, colors.backgroundTertiary),
                        start = Offset(from, from),
                        end = Offset(to, to),
                    ),
                )
            }
        },
    )
}

/** Lines of text while they load. */
@Composable
public fun TextPlaceholder(modifier: Modifier = Modifier, lines: Int = 2) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(lines) { line ->
            Placeholder(Modifier.fillMaxWidth(if (lines > 1 && line == lines - 1) 0.6f else 1f).height(16.dp), BaseRadius.small)
        }
    }
}

/**
 * Holds the placeholders of one area. Screen readers announce it as "Loading" instead of staying silent.
 *
 * @param label what they say. Name the content when several areas load: "Loading trips".
 */
@Composable
public fun PlaceholderGroup(modifier: Modifier = Modifier, label: String = BaseTheme.strings.loading, content: @Composable () -> Unit) {
    // Base: announce loading when arriving in the view. The live region does it on Android, VoiceOver needs this.
    Announcement(label)
    Box(
        // Static text, no role: Base gives VoiceOver the trait static text and TalkBack no role.
        modifier.clearAndSetSemantics {
            contentDescription = label
            liveRegion = LiveRegionMode.Polite
        },
    ) { content() }
}
