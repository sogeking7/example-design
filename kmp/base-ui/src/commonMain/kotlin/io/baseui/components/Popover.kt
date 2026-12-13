package io.baseui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Close
import io.baseui.foundation.AnchoredPopup
import io.baseui.foundation.PopupSide
import io.baseui.foundation.Spotlight
import io.baseui.foundation.baseClickable
import io.baseui.theme.BaseElevation
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme

/**
 * Explains a feature next to [anchor] and stays open until it is dismissed.
 *
 * For a tour, show one popover after another and pass [progressText], such as "2 of 3". It dims the screen then and leaves
 * a spot around [anchor]. Every popover needs a way out: a button like "Got it", or a close button.
 *
 * @param artwork a badge of 56 or an icon of 28.
 * @param content replaces the text of [description] with something custom.
 * @param descriptionMaxLines lines of [description] before it is cut: 2, or 3 at most.
 * @param primaryText label of the main button: "Done" or "Next". Null hides it; then pass [closeLabel].
 * @param secondaryText label of the second button: "Previous". Null hides it.
 * @param closeLabel shows a close button with this name for screen readers. Offer it whenever [primaryText] does not close.
 * @param modal dims the screen, except for a spot around [anchor].
 * @param spotlightPadding room between [anchor] and the edge of the spot. Use 0 for a row as wide as the screen.
 * @param spotlightRadius corners of the spot, one step rounder than those of [anchor].
 * @param contextDescription what screen readers say first: "Popup, explaining a new feature". The title by default.
 * @param progressDescription spoken form of [progressText]: "Step 2 of 3".
 * @param primaryDescription spoken form of [primaryText]: "Next feature". The same goes for [secondaryDescription].
 */
@Composable
public fun Popover(
    title: String,
    visible: Boolean,
    onDismissRequest: () -> Unit,
    primaryText: String? = null,
    onPrimaryClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    side: PopupSide = PopupSide.Top,
    description: String? = null,
    descriptionMaxLines: Int = 2,
    centered: Boolean = false,
    progressText: String? = null,
    secondaryText: String? = null,
    onSecondaryClick: () -> Unit = {},
    closeLabel: String? = null,
    modal: Boolean = progressText != null,
    spotlightPadding: Dp = 8.dp,
    spotlightRadius: Dp = 16.dp,
    contextDescription: String = title,
    progressDescription: String? = progressText,
    primaryDescription: String? = primaryText,
    secondaryDescription: String? = secondaryText,
    artwork: (@Composable () -> Unit)? = null,
    content: (@Composable () -> Unit)? = null,
    anchor: @Composable () -> Unit,
) {
    val c = BaseTheme.colors
    val type = BaseTheme.typography
    val density = LocalDensity.current
    var target by remember { mutableStateOf(Rect.Zero) }
    Box(modifier.onGloballyPositioned { target = it.boundsInWindow() }) {
        anchor()
        if (modal) Spotlight(visible, target.inflate(with(density) { spotlightPadding.toPx() }), spotlightRadius)
        val window = LocalWindowInfo.current.containerSize
        val widest = with(density) { window.width.toDp() } - 32.dp
        AnchoredPopup(
            visible = visible,
            onDismissRequest = onDismissRequest,
            side = side,
            gap = if (modal) 4.dp + spotlightPadding else 4.dp,
            shape = BaseRadius.large,
            elevation = BaseElevation.ShallowBelow,
            pointer = true,
            grows = true,
        ) {
            val align = if (centered) TextAlign.Center else TextAlign.Start
            val scroll = rememberScrollState()
            Box(
                Modifier
                    .width(343.dp.coerceIn(minOf(272.dp, widest), widest))
                    .heightIn(max = with(density) { window.height.toDp() } / 2)
                    .semantics { paneTitle = contextDescription },
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().verticalScroll(scroll).padding(16.dp),
                    horizontalAlignment = if (centered) Alignment.CenterHorizontally else Alignment.Start,
                ) {
                    // Inside the scrolling column, so that screen readers reach it right after the text, as Base
                    // orders.
                    if (closeLabel != null) PopoverClose(closeLabel, onDismissRequest, { scroll.value }, Modifier.align(Alignment.Start))
                    if (artwork != null) {
                        Box(Modifier.padding(bottom = 16.dp)) { artwork() }
                    }
                    // Keeps clear of the close button, on both sides when the text is centered.
                    val clear = if (closeLabel == null || artwork != null) 0.dp else CloseInset + CloseTarget - 16.dp
                    Heading(
                        text = title,
                        modifier = Modifier.padding(start = if (centered) clear else 0.dp, end = clear),
                        color = c.contentPrimary,
                        style = type.headingXSmall,
                        textAlign = align,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (description != null) {
                        Text(
                            text = description,
                            modifier = Modifier.padding(top = 4.dp),
                            color = c.contentPrimary,
                            style = type.paragraphMedium,
                            textAlign = align,
                            overflow = TextOverflow.Ellipsis,
                            maxLines = descriptionMaxLines.coerceIn(1, 3),
                        )
                    }
                    if (content != null) Box(Modifier.padding(top = 8.dp)) { content() }
                    if (progressText != null || secondaryText != null || primaryText != null) Row(
                        modifier = Modifier
                            .padding(top = 16.dp)
                            .then(if (centered) Modifier else Modifier.fillMaxWidth())
                            // Read after the close button.
                            .semantics {
                                isTraversalGroup = true
                                traversalIndex = 2f
                            },
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (progressText != null) {
                            Text(
                                text = progressText,
                                modifier = Modifier.weight(1f).semantics { if (progressDescription != null) contentDescription = progressDescription },
                                color = c.contentTertiary,
                                style = type.paragraphSmall,
                            )
                        }
                        if (secondaryText != null) {
                            Button(
                                text = secondaryText,
                                onClick = onSecondaryClick,
                                modifier = Modifier.spokenAs(secondaryDescription, secondaryText),
                                kind = ButtonKind.Secondary,
                                size = ButtonSize.Small,
                            )
                        }
                        if (primaryText != null) {
                            Button(primaryText, onPrimaryClick, Modifier.spokenAs(primaryDescription, primaryText), size = ButtonSize.Small, kind = ButtonKind.Primary)
                        }
                    }
                }
            }
        }
    }
}

// Base's pictures put the center of the X 34 from the top and the end of the popover: a target of 48, 10 from both
// edges.
private val CloseTarget = 48.dp
private val CloseInset = 10.dp

/**
 * The close button. It takes no room in the column and stays in the top end corner while the content scrolls. It is read
 * after the text and before the step and the buttons.
 */
@Composable
private fun PopoverClose(label: String, onClick: () -> Unit, scrolled: () -> Int, modifier: Modifier) {
    Box(
        modifier
            .zIndex(1f)
            .layout { measurable, constraints ->
                val size = CloseTarget.roundToPx()
                val placeable = measurable.measure(Constraints.fixed(size, size))
                // The column has 16 of padding; the corner of the popover is 16 - 10 beyond it.
                val outside = (16.dp - CloseInset).roundToPx()
                layout(0, 0) { placeable.placeRelative(constraints.maxWidth + outside - size, scrolled() - outside) }
            }
            .semantics { traversalIndex = 1f }
            .clip(CircleShape)
            .baseClickable(null, role = Role.Button, onClick = onClick),
        Alignment.Center,
    ) { Icon(MaterialSymbols.Rounded.Close, label, size = 20.dp, tint = BaseTheme.colors.contentPrimary) }
}

private fun Modifier.spokenAs(words: String?, text: String): Modifier =
    if (words == null || words == text) this else semantics { contentDescription = words }
