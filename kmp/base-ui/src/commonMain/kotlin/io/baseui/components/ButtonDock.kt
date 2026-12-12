package io.baseui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.exclude
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.onConsumedWindowInsetsChanged
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.baseui.theme.BaseBreakpoints
import io.baseui.theme.BaseElevation
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseSizing
import io.baseui.theme.BaseTheme
import io.baseui.theme.baseShadow

/**
 * Holds the main actions of a screen, pinned to its bottom edge.
 *
 * Stack large, full-width buttons in it: a secondary action first, then the primary one, and a tertiary one that dismisses
 * last. The last button ends 16 above the edge, or where the home indicator starts.
 *
 * ```
 * ButtonDock(elevated = scrollState.canScrollForward) {
 *     Button("Save", ::save, Modifier.fillMaxWidth(), size = ButtonSize.Large, kind = ButtonKind.Primary)
 *     Button("Cancel", ::close, Modifier.fillMaxWidth(), ButtonKind.Tertiary, ButtonSize.Large)
 * }
 * ```
 *
 * @param elevated casts a shadow upwards. Turn it on while content scrolls behind the dock.
 * @param topMargin set to false when the content above already provides the space. A [topAccessory] always replaces it.
 * @param topAccessory content above the buttons, e.g. a [ListItem] with the price. It starts at the very top, reaches from edge to
 *   edge and brings its own padding.
 * @param windowInsets space to keep free for the system, by default the home indicator or navigation bar.
 * @param actions the buttons, 8 apart.
 */
@Composable
public fun ButtonDock(
    modifier: Modifier = Modifier,
    elevated: Boolean = false,
    topMargin: Boolean = true,
    topAccessory: (@Composable () -> Unit)? = null,
    windowInsets: WindowInsets = WindowInsets.navigationBars.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal),
    actions: @Composable ColumnScope.() -> Unit,
) {
    DockSurface(modifier, elevated, topMargin, BaseSizing.scale600, windowInsets, topAccessory, actions)
}

/**
 * A [ButtonDock] that fits its buttons to the screen. On phones they are stacked: [secondary], [primary], then [dismiss].
 * From 600 on they share one row, with [secondary] at the start and the other two at the end.
 *
 * Pass the modifier on to each button, as it carries the width:
 *
 * ```
 * ButtonDock(
 *     primary = { Button("Save", ::save, it, size = ButtonSize.Large, kind = ButtonKind.Primary) },
 *     dismiss = { Button("Cancel", ::close, it, ButtonKind.Tertiary, ButtonSize.Large) },
 * )
 * ```
 */
@Composable
public fun ButtonDock(
    primary: @Composable (Modifier) -> Unit,
    modifier: Modifier = Modifier,
    secondary: (@Composable (Modifier) -> Unit)? = null,
    dismiss: (@Composable (Modifier) -> Unit)? = null,
    elevated: Boolean = false,
    topMargin: Boolean = true,
    topAccessory: (@Composable () -> Unit)? = null,
    windowInsets: WindowInsets = WindowInsets.navigationBars.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal),
) {
    BoxWithConstraints(modifier) {
        val wide = maxWidth >= BaseBreakpoints.medium.minWidth
        DockSurface(Modifier, elevated, topMargin, if (wide) BaseSizing.scale800 else BaseSizing.scale600, windowInsets, topAccessory) {
            if (wide) {
                Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(BaseSizing.scale600), Alignment.CenterVertically) {
                    secondary?.invoke(Modifier)
                    Spacer(Modifier.weight(1f))
                    dismiss?.invoke(Modifier)
                    primary(Modifier)
                }
            } else {
                secondary?.invoke(Modifier.fillMaxWidth())
                primary(Modifier.fillMaxWidth())
                dismiss?.invoke(Modifier.fillMaxWidth())
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DockSurface(
    modifier: Modifier,
    elevated: Boolean,
    topMargin: Boolean,
    margin: Dp,
    windowInsets: WindowInsets,
    accessory: (@Composable () -> Unit)?,
    content: @Composable ColumnScope.() -> Unit,
) {
    val density = LocalDensity.current
    // What a parent, such as one that avoids the keyboard, already keeps free does not count.
    var consumed by remember { mutableStateOf(WindowInsets(0)) }
    val free = with(density) { windowInsets.exclude(consumed).getBottom(density).toDp() }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(if (elevated) Modifier.baseShadow(BaseElevation.ShallowAbove, BaseRadius.none) else Modifier)
            .background(BaseTheme.colors.backgroundPrimary)
            .onConsumedWindowInsetsChanged { consumed = it }
            .windowInsetsPadding(windowInsets),
    ) {
        accessory?.invoke()
        val top = if (topMargin && accessory == null) margin else 0.dp
        Column(
            modifier = Modifier.padding(start = margin, top = top, end = margin, bottom = (margin - free).coerceAtLeast(0.dp)),
            verticalArrangement = Arrangement.spacedBy(BaseSizing.scale300),
            content = content,
        )
    }
}
