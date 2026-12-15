package io.baseui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.neverEqualPolicy
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.unit.dp
import io.baseui.foundation.Announcement
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme

/**
 * A shimmering block that stands in for content while it loads. Give it the size of the content it replaces.
 *
 * ```
 * Placeholder(Modifier.fillMaxWidth().height(142.dp), BaseRadius.radius16)
 * ```
 *
 * Put the placeholders of a screen in a [PlaceholderGroup]. Fade the content in with the `loaded` transition of [BaseTheme.transitions].
 */
@Composable
public fun Placeholder(modifier: Modifier = Modifier, shape: Shape = BaseRadius.radius8) {
    val colors = BaseTheme.colors
    val reduced = BaseTheme.reducedMotion
    val group = LocalFlicker.current
    // Telegram's loading shimmer. Inside a [PlaceholderGroup] one band runs down the whole group, so every placeholder
    // in it shines with the same light; alone, a band runs across the placeholder from left to right.
    val own = if (group == null && !reduced) sharedFlickerClock() else null
    val place = remember { mutableStateOf<LayoutCoordinates?>(null, neverEqualPolicy()) }
    val stops = remember(colors) {
        arrayOf(0f to colors.backgroundTertiary, 0.4f to colors.backgroundSecondary, 0.6f to colors.backgroundSecondary, 1f to colors.backgroundTertiary)
    }
    Spacer(
        modifier
            .then(if (group != null) Modifier.onPlaced { place.value = it } else Modifier)
            .clip(shape)
            .drawBehind {
                val outer = group?.coordinates?.value
                val me = place.value
                when {
                    reduced -> drawRect(colors.backgroundTertiary)
                    group != null && outer != null && me != null && outer.isAttached && me.isAttached -> {
                        val band = FlickerBand.toPx()
                        val height = outer.size.height.toFloat()
                        val at = flickerOffset(group.clock.millis, height, band) - outer.localPositionOf(me, Offset.Zero).y
                        drawRect(Brush.verticalGradient(*stops, startY = at, endY = at + band))
                    }
                    own != null -> {
                        val band = FlickerCellBand.toPx()
                        val at = flickerOffset(own.millis, size.width, band)
                        drawRect(Brush.horizontalGradient(*stops, startX = at, endX = at + band))
                    }
                    else -> drawRect(colors.backgroundTertiary)
                }
            },
    )
}

/** The tall band of a group and the short one of a single placeholder: Telegram's 600 and 200. */
private val FlickerBand = 600.dp
private val FlickerCellBand = 200.dp

/**
 * Where the band starts, in pixels along the way it runs: as Telegram's, it moves the [length] of its area every 400 ms
 * and starts again from two band widths before the area once it is two lengths past its start.
 */
private fun flickerOffset(millis: Long, length: Float, band: Float): Float {
    if (length <= 0f) return -2f * band
    val loop = 2f * length + 2f * band
    return -2f * band + (millis * length / 400f) % loop
}

/** A clock of frame times, read while drawing so that it redraws and never recomposes. */
@Stable
internal class FlickerClock {
    var millis by mutableLongStateOf(0L)
}

@Composable
private fun rememberFlickerClock(): FlickerClock {
    val clock = remember { FlickerClock() }
    LaunchedEffect(clock) {
        val start = withFrameMillis { it }
        while (true) withFrameMillis { clock.millis = it - start }
    }
    return clock
}

/**
 * One clock for every placeholder outside a group, given by [BaseTheme]. A clock asks for every frame, so ten placeholders
 * with a clock each would run ten frame loops and write ten states a frame; they share this one, which runs only while at
 * least one of them is shown, and stops the moment the last one goes.
 */
@Stable
internal class FlickerHub {
    val clock = FlickerClock()
    var users by mutableIntStateOf(0)
}

internal val LocalFlickerHub = staticCompositionLocalOf<FlickerHub?> { null }

/** The hub of [BaseTheme], with its frame loop: it ticks while a placeholder uses it, and goes idle when none does. */
@Composable
internal fun rememberFlickerHub(): FlickerHub {
    val hub = remember { FlickerHub() }
    LaunchedEffect(hub) {
        snapshotFlow { hub.users > 0 }.collectLatest { running ->
            if (!running) return@collectLatest
            // Goes on from the time it had stopped at, so a band does not jump back when a placeholder comes again.
            val start = withFrameMillis { it } - hub.clock.millis
            while (true) withFrameMillis { hub.clock.millis = it - start }
        }
    }
    return hub
}

/** The shared clock of the theme while this placeholder is shown, or one of its own outside a [BaseTheme]. */
@Composable
private fun sharedFlickerClock(): FlickerClock {
    val hub = LocalFlickerHub.current ?: return rememberFlickerClock()
    DisposableEffect(hub) {
        hub.users++
        onDispose { hub.users-- }
    }
    return hub.clock
}

private class Flicker(val clock: FlickerClock, val coordinates: MutableState<LayoutCoordinates?>)

private val LocalFlicker = staticCompositionLocalOf<Flicker?> { null }

/** Lines of text while they load. */
@Composable
public fun TextPlaceholder(modifier: Modifier = Modifier, lines: Int = 2) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(lines) { line ->
            Placeholder(Modifier.fillMaxWidth(if (lines > 1 && line == lines - 1) 0.6f else 1f).height(16.dp), BaseRadius.radius8)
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
    val clock = if (BaseTheme.reducedMotion) null else rememberFlickerClock()
    val coordinates = remember { mutableStateOf<LayoutCoordinates?>(null, neverEqualPolicy()) }
    val flicker = remember(clock) { clock?.let { Flicker(it, coordinates) } }
    Box(
        // Static text, no role: Base gives VoiceOver the trait static text and TalkBack no role.
        modifier
            .onPlaced { coordinates.value = it }
            .clearAndSetSemantics {
                contentDescription = label
                liveRegion = LiveRegionMode.Polite
            },
    ) { CompositionLocalProvider(LocalFlicker provides flicker) { content() } }
}
