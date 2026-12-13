package io.baseui.components

import io.baseui.foundation.withClickSound
import io.baseui.foundation.singleTouch
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import io.baseui.foundation.adjustable
import io.baseui.foundation.baseIndication
import io.baseui.foundation.collectIsShownPressedAsState
import io.baseui.foundation.isApplePlatform
import io.baseui.theme.BaseElevation
import io.baseui.theme.BaseMotionSpecs
import io.baseui.theme.BaseTheme
import io.baseui.theme.baseShadow
import io.baseui.theme.linear
import kotlin.math.roundToInt

/** Colors of a [PageControl]. Pick the one that stands out from what is behind the dots. */
public enum class PageControlColor {
    Default,
    Inverse,

    /** White dots in both themes, for dark photos. */
    AlwaysDark,

    /** Black dots in both themes, for light photos. */
    AlwaysLight,
}

/**
 * Dots that show which page of a carousel is visible. With many pages, the outer dots shrink.
 *
 * Leave at least 8 around it.
 *
 * @param onPageChange opens the page of a tapped dot. Screen readers can then change the page with a swipe, too.
 * @param container puts the dots on a pill, for busy backgrounds. Only with [PageControlColor.Default].
 * @param maxDots how many dots show at once, at least 5. People count 5 at a glance.
 * @param label what screen readers say before the position: "Page, 1 of 3".
 * @param interactionSource the presses of the dots. Pass one to hold the pressed look still, as a catalog does.
 * @param pageOffset how far the pager is between [currentPage] and the next page, from -1 to 1, such as a pager state's
 *   `currentPageOffsetFraction`. With it the color of the current dot moves to the next one with the finger, as in
 *   Telegram. It is read while drawing.
 */
@Composable
public fun PageControl(
    pageCount: Int,
    currentPage: Int,
    modifier: Modifier = Modifier,
    onPageChange: ((Int) -> Unit)? = null,
    color: PageControlColor = PageControlColor.Default,
    container: Boolean = false,
    enabled: Boolean = true,
    maxDots: Int = 5,
    label: String = BaseTheme.strings.pageControl,
    interactionSource: MutableInteractionSource? = null,
    pageOffset: (() -> Float)? = null,
) {
    require(maxDots >= 5) { "maxDots must be at least 5" }
    if (pageCount <= 0) return
    val c = BaseTheme.colors
    val strings = BaseTheme.strings
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val (active, inactive) = when {
        !enabled -> c.contentStateDisabled to c.backgroundStateDisabled
        color == PageControlColor.Default -> c.contentPrimary to c.backgroundTertiary
        color == PageControlColor.Inverse -> c.contentInversePrimary to c.backgroundInverseSecondary
        color == PageControlColor.AlwaysDark -> c.contentOnColor to c.backgroundAlwaysLight.copy(alpha = 0.24f)
        else -> c.contentOnColorInverse to c.backgroundAlwaysDark.copy(alpha = 0.12f)
    }
    val shown = minOf(pageCount, maxDots)
    val first = (currentPage - shown / 2).coerceIn(0, pageCount - shown)
    val last = first + shown - 1
    val pill = if (container) {
        Modifier
            .baseShadow(BaseElevation.ShallowBelow, CircleShape)
            .clip(CircleShape)
            .background(c.backgroundPrimary)
            .indication(source, baseIndication())
            .padding(horizontal = 12.dp, vertical = 4.dp)
    } else {
        // Base: a pressed control shows the pill too, in black 8% and without the shadow. Its 12 and 4 around the dots
        // are drawn outside the row, so that the layout stays as without a pill. Like every pressed layer it lies on top,
        // so the light dots stay apart from it.
        val pressed by source.collectIsShownPressedAsState()
        val strength by animateFloatAsState(if (pressed && enabled) 1f else 0f, if (pressed) snap() else BaseMotionSpecs.pressRelease())
        // A light overlay over dark backgrounds, where the current dot is light: the library's own.
        val overlays = listOf(c.pressedOverlayAlpha, c.pressedOverlayInverseAlpha)
        val overlay = if (active.luminance() > 0.5f) overlays.maxBy { it.luminance() } else overlays.minBy { it.luminance() }
        Modifier.drawWithContent {
            drawContent()
            if (strength > 0f) {
                val side = 12.dp.toPx()
                val edge = 4.dp.toPx()
                val height = size.height + 2 * edge
                drawRoundRect(overlay, Offset(-side, -edge), Size(size.width + 2 * side, height), CornerRadius(height / 2), alpha = strength)
            }
        }
    }
    Row(
        modifier = modifier
            .clearAndSetSemantics {
                contentDescription = label
                stateDescription = strings.itemOf(currentPage + 1, pageCount)
                // Base: TalkBack says "Tab", VoiceOver only "Adjustable". Compose on iOS would read a role as "Button".
                if (!isApplePlatform) role = Role.Tab
                if (!enabled) disabled()
                if (onPageChange != null) {
                    liveRegion = LiveRegionMode.Polite
                    adjustable(
                        value = currentPage.toFloat(),
                        range = 0f..(pageCount - 1).coerceAtLeast(1).toFloat(),
                        step = 1f,
                        stops = (pageCount - 2).coerceAtLeast(0),
                        enabled = enabled,
                    ) { onPageChange(it.roundToInt().coerceIn(0, pageCount - 1)) }
                }
            }
            .then(pill),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (page in first..last) {
            key(page) {
                // Distance to an edge that hides more pages: 4 at the edge, 6 next to it, 8 elsewhere. With hidden pages on both
                // sides, only the two outer dots are smaller: 6.
                val both = first > 0 && last < pageCount - 1
                val edge = minOf(if (first > 0) page - first else 2, if (last < pageCount - 1) last - page else 2) + if (both) 1 else 0
                // Base's motion page: a change of scale takes 500 ms, accelerate/decelerate; a change of color 200 ms,
                // linear.
                val size by animateDpAsState(
                    if (edge >= 2) 8.dp else if (edge == 1) 6.dp else 4.dp,
                    BaseMotionSpecs.orSnap(BaseTheme.reducedMotion, BaseMotionSpecs.selectionMove()),
                )
                val fill by animateColorAsState(if (page == currentPage) active else inactive, BaseMotionSpecs.colorChange())
                // Telegram's dots follow the pager while it moves: how much of the current color this dot has now.
                fun shade(): Color {
                    val offset = pageOffset?.invoke() ?: return fill
                    val share = (1f - kotlin.math.abs(page - (currentPage + offset))).coerceIn(0f, 1f)
                    return lerp(inactive, active, share)
                }
                Box(
                    modifier = Modifier
                        .height(8.dp)
                        .then(if (onPageChange != null) Modifier.singleTouch().clickable(source, null, enabled, onClick = withClickSound { onPageChange(page) }) else Modifier),
                    contentAlignment = Alignment.Center,
                ) { Spacer(Modifier.size(size).drawBehind { drawCircle(shade()) }) }
            }
        }
    }
}
