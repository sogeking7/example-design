package io.baseui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.baseui.foundation.iconScale
import io.baseui.foundation.roomyLines
import io.baseui.theme.BaseSizing

/** What a [ButtonGroup] does when its buttons do not fit on one line. */
public enum class ButtonGroupOverflow {
    /** Continue on the next line. */
    Cluster,

    /** Scroll sideways. Helps when labels grow in translation. */
    Scroll,
}

/** Whether buttons in a [ButtonGroup] pick one option, several options, or just trigger actions. */
public enum class ButtonGroupMode(internal val role: Role) {
    /** One choice at a time, like radio buttons. */
    Radio(Role.RadioButton),

    /** Any number of choices, like checkboxes. */
    Checkbox(Role.Checkbox),

    /** Related, independent actions. */
    Action(Role.Button),
}

/**
 * One button of a [ButtonGroup].
 *
 * @param label text of the button. With [iconOnly], only screen readers say it.
 * @param iconOnly shows this icon in a circle or square in place of the label.
 * @param leading artwork before the label.
 * @param trailing artwork after the label, such as a caret for a button that opens more filters, or a badge.
 */
@Immutable
public class ButtonGroupItem(
    public val label: String,
    public val enabled: Boolean = true,
    public val iconOnly: ImageVector? = null,
    public val leading: (@Composable () -> Unit)? = null,
    public val trailing: (@Composable () -> Unit)? = null,
)

/**
 * Buttons that belong together, to filter content, choose options or trigger related actions.
 *
 * ```
 * ButtonGroup(
 *     labels = listOf("All", "Rides", "Delivery"),
 *     selected = setOf(index),
 *     onClick = { index = it },
 * )
 * ```
 *
 * @param labels one button per label, two or more.
 * @param selected indexes of the active buttons.
 * @param onClick called with the index of the tapped button. Update [selected] in response.
 * @param kind [ButtonKind.Secondary] or [ButtonKind.Outline]. Base does not group tertiary buttons.
 * @param contentPadding space around the group that scrolls along with it, for [ButtonGroupOverflow.Scroll].
 */
@Composable
public fun ButtonGroup(
    labels: List<String>,
    selected: Set<Int>,
    onClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    mode: ButtonGroupMode = ButtonGroupMode.Radio,
    overflow: ButtonGroupOverflow = ButtonGroupOverflow.Cluster,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    kind: ButtonKind = ButtonKind.Secondary,
    size: ButtonSize = ButtonSize.Small,
    shape: ButtonShape = ButtonShape.Rounded,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    leading: (@Composable (index: Int) -> Unit)? = null,
) {
    val items = labels.mapIndexed { index, label -> ButtonGroupItem(label, leading = leading?.let { { it(index) } }) }
    ButtonGroup(items, selected, onClick, modifier, mode, overflow, horizontalAlignment, kind, size, shape, enabled, contentPadding)
}

/** A [ButtonGroup] whose buttons differ in more than their label: icons, carets, badges or single disabled buttons. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
public fun ButtonGroup(
    items: List<ButtonGroupItem>,
    selected: Set<Int>,
    onClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    mode: ButtonGroupMode = ButtonGroupMode.Radio,
    overflow: ButtonGroupOverflow = ButtonGroupOverflow.Cluster,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    kind: ButtonKind = ButtonKind.Secondary,
    size: ButtonSize = ButtonSize.Small,
    shape: ButtonShape = ButtonShape.Rounded,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val spacing = BaseSizing.scale300
    val group = if (mode == ButtonGroupMode.Radio) modifier.selectableGroup() else modifier
    BoxWithConstraints(propagateMinConstraints = true) {
        // No button takes more than three quarters of the width, so that the next one stays in sight.
        val widest = if (constraints.hasBoundedWidth) maxWidth * 0.75f else Dp.Unspecified
        val buttons = @Composable {
            items.forEachIndexed { index, item ->
                val checked = index in selected
                ButtonSurface(
                    onClick = { onClick(index) },
                    modifier = Modifier.widthIn(max = widest).semantics {
                        if (item.iconOnly != null) contentDescription = item.label
                        if (mode == ButtonGroupMode.Checkbox) toggleableState = ToggleableState(checked)
                    },
                    kind = kind,
                    size = size,
                    shape = shape.shape,
                    enabled = enabled && item.enabled,
                    loading = false,
                    selected = checked,
                    backgroundSafe = false,
                    interactionSource = remember { MutableInteractionSource() },
                    role = mode.role,
                    iconOnly = item.iconOnly != null,
                ) {
                    if (item.iconOnly != null) {
                        Icon(item.iconOnly, null, size = size.artwork * iconScale(LocalDensity.current.fontScale))
                    } else {
                        ButtonContent(size, item.leading, item.trailing) { Text(item.label, maxLines = roomyLines(), overflow = TextOverflow.Ellipsis) }
                    }
                }
            }
        }
        when (overflow) {
            ButtonGroupOverflow.Cluster -> FlowRow(
                modifier = group.padding(contentPadding),
                horizontalArrangement = Arrangement.spacedBy(spacing, horizontalAlignment),
                // Keeps the touch targets of 48 of small buttons apart.
                verticalArrangement = Arrangement.spacedBy(BaseSizing.scale500),
            ) { buttons() }

            ButtonGroupOverflow.Scroll -> Row(
                modifier = group.horizontalScroll(rememberScrollState()).padding(contentPadding),
                horizontalArrangement = Arrangement.spacedBy(spacing, horizontalAlignment),
            ) { buttons() }
        }
    }
}
