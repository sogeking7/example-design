package io.baseui.components

import io.baseui.foundation.rememberClickSound
import io.baseui.foundation.singleTouch
import io.baseui.theme.BaseMotionSpecs
import androidx.compose.ui.graphics.lerp
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.animateFloatAsState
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
    val clickSound = rememberClickSound()
    val c = BaseTheme.colors
    val source = remember { MutableInteractionSource() }
    val idle = when {
        !enabled -> c.contentStateDisabled
        error -> c.contentNegative
        else -> c.contentTertiary
    }
    val chosen = when {
        !enabled -> c.contentStateDisabled
        error -> c.contentNegative
        else -> c.contentPrimary
    }
    // Telegram's radio: in the first half of 200 the ring fills in to a disc while its color changes, in the second half
    // the hole opens again to its new size. Here that is Base's look: a hole of 8 when clear, 3 when selected. The
    // owner's decision of 2026-12-13; Base gives no motion.
    val progress by animateFloatAsState(
        if (selected) 1f else 0f,
        BaseMotionSpecs.orSnap(BaseTheme.reducedMotion, BaseMotionSpecs.radioToggle()),
        label = "radio",
    )
    SelectionControl(
        modifier = modifier.then(
            if (onClick != null) {
                Modifier.singleTouch().selectable(selected, source, null, enabled, Role.RadioButton) { clickSound(); onClick() }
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
            // A ring whose hole closes and opens again.
            val p = progress
            val closed = if (p <= 0.5f) p / 0.5f else 2f - p / 0.5f
            val outer = size.width / 2
            val hole = (if (p <= 0.5f) 8.dp.toPx() else 3.dp.toPx()) * (1f - closed)
            val color = lerp(idle, chosen, p)
            if (hole <= 0f) drawCircle(color, outer) else drawCircle(color, (outer + hole) / 2, style = Stroke(outer - hole))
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
