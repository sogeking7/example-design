package io.baseui.components

import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Check
import com.composables.icons.materialsymbols.rounded.Remove
import io.baseui.foundation.LocalStateSpoken
import io.baseui.foundation.baseIndication
import io.baseui.foundation.focusRing
import io.baseui.foundation.isApplePlatform
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme
import kotlin.math.min

/**
 * Lets people pick any number of options, or agree to something.
 *
 * @param onCheckedChange called on tap. Pass null when a parent, such as a [ListItem], handles the tap.
 * @param label text next to the box. Tapping it toggles the box too.
 * @param error marks a choice that is required but missing.
 * @param preselected shows the checkmark without a box, for an option that people chose in an earlier session.
 */
@Composable
public fun Checkbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    label: String? = null,
    enabled: Boolean = true,
    error: Boolean = false,
    preselected: Boolean = false,
) {
    TriStateBox(ToggleableState(checked), onCheckedChange?.let { { it(!checked) } }, modifier, label, enabled, error, preselected)
}

/** A [Checkbox] with a third, indeterminate state, for a parent whose children are only partly checked. */
@Composable
public fun TriStateCheckbox(
    state: ToggleableState,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    label: String? = null,
    enabled: Boolean = true,
    error: Boolean = false,
) {
    TriStateBox(state, onClick, modifier, label, enabled, error, preselected = false)
}

@Composable
private fun TriStateBox(
    state: ToggleableState,
    onClick: (() -> Unit)?,
    modifier: Modifier,
    label: String?,
    enabled: Boolean,
    error: Boolean,
    preselected: Boolean,
) {
    val c = BaseTheme.colors
    val strings = BaseTheme.strings
    val source = remember { MutableInteractionSource() }
    val on = state != ToggleableState.Off
    val bare = preselected && state == ToggleableState.On
    val strong = if (!enabled) c.contentStateDisabled else if (error) c.contentNegative else c.contentPrimary
    // Base defines no motion for checking and asks not to invent any: the box changes at once.
    // A fade would also hide the box for a moment, between the outline and the fill.
    val fill = if (on && !bare) strong else Color.Transparent
    val border = if (!enabled) c.contentStateDisabled else if (error) c.contentNegative else c.contentTertiary
    val silent = onClick == null && LocalStateSpoken.current
    SelectionControl(
        modifier = if (silent) modifier else modifier
            .then(
                if (onClick != null) {
                    Modifier.triStateToggleable(state, source, null, enabled, Role.Checkbox, onClick)
                } else {
                    Modifier.semantics {
                        toggleableState = state
                        role = Role.Checkbox
                    }
                },
            )
            .spokenState {
                when (state) {
                    ToggleableState.On -> strings.checked
                    ToggleableState.Off -> strings.unchecked
                    ToggleableState.Indeterminate -> strings.mixed
                }
            },
        label = label,
        enabled = enabled,
        error = error,
        height = 24.dp,
        // Square, as in Base's picture of the focused state.
        focusRing = { focusRing(source, BaseRadius.none) },
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .then(if (on) Modifier else Modifier.indication(source, baseIndication()))
                .padding(2.dp)
                .then(if (on) Modifier.indication(source, baseIndication(inverse = true)) else Modifier)
                .drawBehind {
                    val line = 3.dp.toPx()
                    drawRect(fill)
                    if (!on) drawRect(border, Offset(line / 2, line / 2), Size(size.width - line, size.height - line), style = Stroke(line))
                },
            contentAlignment = Alignment.Center,
        ) {
            if (bare) {
                // Base draws the preselected check (`checkmark_small`) larger than the one in a box: it fills the icon area of 24.
                Icon(MaterialSymbols.Rounded.Check, null, Modifier.requiredSize(24.dp), size = 24.dp, tint = strong)
            } else if (on) {
                val mark = if (state == ToggleableState.On) MaterialSymbols.Rounded.Check else MaterialSymbols.Rounded.Remove
                Icon(mark, contentDescription = null, size = 20.dp, tint = c.contentInversePrimary)
            }
        }
    }
}

/** Says the state of a control on iOS, where Compose only knows "selected". Android has translated words for it. */
internal fun Modifier.spokenState(words: () -> String): Modifier =
    if (isApplePlatform) semantics { stateDescription = words() } else this

/**
 * A [control] with an optional label on its end. Both line up on the first line of the label.
 *
 * With [controlAtEnd] the label comes first and fills the width, so the control sits at the end edge, as on Base's switches.
 */
@Composable
internal fun SelectionControl(
    modifier: Modifier,
    label: String?,
    enabled: Boolean,
    error: Boolean,
    height: Dp,
    focusRing: @Composable Modifier.() -> Modifier,
    gap: Dp = 16.dp,
    controlAtEnd: Boolean = false,
    control: @Composable () -> Unit,
) {
    if (label == null) {
        Box(modifier.focusRing()) { control() }
        return
    }
    val c = BaseTheme.colors
    val style = BaseTheme.typography.labelLarge
    val line = with(LocalDensity.current) { style.lineHeight.toDp() }
    val first = maxOf(line, height)
    Row(
        modifier = modifier.heightIn(min = 48.dp).padding(vertical = (48.dp - first).coerceAtLeast(0.dp) / 2).focusRing(),
        horizontalArrangement = Arrangement.spacedBy(gap),
    ) {
        if (!controlAtEnd) Box(Modifier.height(first), Alignment.Center) { control() }
        Text(
            text = label,
            modifier = Modifier.padding(top = (first - line) / 2).weight(1f, fill = controlAtEnd),
            color = if (!enabled) c.contentStateDisabled else if (error) c.contentNegative else c.contentPrimary,
            style = style,
        )
        if (controlAtEnd) Box(Modifier.height(first), Alignment.Center) { control() }
    }
}
