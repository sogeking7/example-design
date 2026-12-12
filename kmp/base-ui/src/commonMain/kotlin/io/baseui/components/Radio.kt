package io.baseui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.baseui.foundation.LocalStateSpoken
import io.baseui.foundation.baseIndication
import io.baseui.foundation.focusRing
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme

/**
 * One option of a group where only a single option can be picked. See [RadioGroup].
 *
 * @param onClick called on tap. Pass null when a parent, such as a [ListItem], handles the tap.
 */
@Composable
public fun Radio(
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    label: String? = null,
    enabled: Boolean = true,
    error: Boolean = false,
) {
    val c = BaseTheme.colors
    val source = remember { MutableInteractionSource() }
    val color = when {
        !enabled -> c.contentStateDisabled
        error -> c.contentNegative
        selected -> c.contentPrimary
        else -> c.contentTertiary
    }
    // Base defines no motion for selection controls: the dot appears at once, as on the checkbox.
    val inner = if (selected) 3.dp else 8.dp
    SelectionControl(
        modifier = modifier.then(
            if (onClick != null) {
                Modifier.selectable(selected, source, null, enabled, Role.RadioButton, onClick)
            } else if (LocalStateSpoken.current) {
                Modifier
            } else {
                Modifier.semantics {
                    this.selected = selected
                    role = Role.RadioButton
                }
            },
        ),
        label = label,
        enabled = enabled,
        error = error,
        height = 24.dp,
        focusRing = { focusRing(source, if (label == null) CircleShape else BaseRadius.none) },
    ) {
        Canvas(Modifier.size(24.dp).padding(1.dp).clip(CircleShape).indication(source, baseIndication(selected))) {
            // A ring whose hole shrinks to a dot when selected.
            val outer = size.width / 2
            val hole = inner.toPx()
            drawCircle(color, (outer + hole) / 2, style = Stroke(outer - hole))
        }
    }
}

/**
 * A list of [Radio] options. Exactly one of them is selected.
 *
 * @param selected index of the selected option. Use null only while the choice is still loading.
 */
@Composable
public fun RadioGroup(
    options: List<String>,
    selected: Int?,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    error: Boolean = false,
) {
    Column(modifier.selectableGroup()) {
        options.forEachIndexed { index, option ->
            Radio(index == selected, { onSelect(index) }, label = option, enabled = enabled, error = error)
        }
    }
}
