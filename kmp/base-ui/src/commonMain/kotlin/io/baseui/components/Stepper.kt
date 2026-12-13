package io.baseui.components

import io.baseui.theme.BaseMotionSpecs
import io.baseui.foundation.pressBounce
import io.baseui.foundation.RollingText
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Add
import com.composables.icons.materialsymbols.rounded.Remove
import io.baseui.foundation.adjustable
import io.baseui.foundation.baseClickable
import io.baseui.foundation.focusRing
import io.baseui.foundation.innerStops
import io.baseui.foundation.trailingCenter
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Changes a small number one [step] at a time, such as the quantity of an item.
 *
 * Screen readers see one element that they can adjust, named [label].
 *
 * @param range lowest and highest value. The button turns off when the value reaches it.
 * @param label what the number means, for screen readers: "Passengers".
 * @param valueText formats the number, e.g. to add a unit.
 */
@Composable
public fun Stepper(
    value: Int,
    onValueChange: (Int) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    range: IntRange = 0..99,
    step: Int = 1,
    enabled: Boolean = true,
    decreaseLabel: String = BaseTheme.strings.decrease,
    increaseLabel: String = BaseTheme.strings.increase,
    valueText: (Int) -> String = { it.toString() },
) {
    StepperRow(
        value = value,
        onValueChange = onValueChange,
        label = label,
        range = range,
        step = step,
        enabled = enabled,
        decreaseLabel = decreaseLabel,
        increaseLabel = increaseLabel,
        valueText = valueText,
        modifier = modifier,
    ) {
        // The value rolls up or down to the next one, as Telegram's counters.
        val ink = if (enabled) BaseTheme.colors.contentPrimary else BaseTheme.colors.contentStateDisabled
        RollingText(it, value, Modifier.widthIn(min = 24.dp)) { part, partModifier ->
            Text(
                text = part,
                modifier = partModifier,
                color = ink,
                style = BaseTheme.typography.labelLarge,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Two buttons with the value between them, as one adjustable element. Shared by [Stepper] and [DurationPicker]. */
@Composable
internal fun StepperRow(
    value: Int,
    onValueChange: (Int) -> Unit,
    label: String,
    range: IntRange,
    step: Int,
    enabled: Boolean,
    decreaseLabel: String,
    increaseLabel: String,
    valueText: (Int) -> String,
    modifier: Modifier = Modifier,
    buttonSize: ButtonSize = ButtonSize.Small,
    alignment: Alignment.Horizontal = Alignment.Start,
    focusShape: Shape = BaseRadius.medium,
    content: @Composable (String) -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    fun set(next: Int) {
        val bounded = next.coerceIn(range)
        if (bounded != value) onValueChange(bounded)
    }
    Row(
        modifier = modifier
            .focusRing(source, focusShape)
            .onKeyEvent {
                if (!enabled || it.type != KeyEventType.KeyDown) return@onKeyEvent false
                when (it.key) {
                    Key.DirectionUp -> set(value + step)
                    Key.DirectionDown -> set(value - step)
                    else -> return@onKeyEvent false
                }
                true
            }
            .clearAndSetSemantics {
                contentDescription = label
                stateDescription = valueText(value)
                val span = (range.last - range.first).toFloat()
                adjustable(value.toFloat(), range.first.toFloat()..range.last.toFloat(), step.toFloat(), innerStops(span, step.toFloat()), enabled) {
                    set(it.roundToInt())
                }
                if (enabled) {
                    customActions = listOfNotNull(
                        CustomAccessibilityAction(increaseLabel) {
                            set(value + step)
                            true
                        }.takeIf { value < range.last },
                        CustomAccessibilityAction(decreaseLabel) {
                            set(value - step)
                            true
                        }.takeIf { value > range.first },
                    )
                } else {
                    disabled()
                }
            }
            .focusable(enabled, source),
        horizontalArrangement = Arrangement.spacedBy(16.dp, alignment),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        StepperButton(MaterialSymbols.Rounded.Remove, buttonSize, enabled && value > range.first) { set(value - step) }
        // The value gets what the buttons leave, so that long or large text never pushes one out.
        Box(Modifier.weight(1f, fill = false), Alignment.Center) { content(valueText(value)) }
        StepperButton(MaterialSymbols.Rounded.Add, buttonSize, enabled && value < range.last) { set(value + step) }
    }
}

/** A round button in the gray of the stepper. The row around it takes the focus and speaks. */
@Composable
private fun StepperButton(icon: ImageVector, size: ButtonSize, enabled: Boolean, onClick: () -> Unit) {
    val c = BaseTheme.colors
    val source = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .focusProperties { canFocus = false }
            .trailingCenter()
            .size(size.height)
            .pressBounce(source, enabled, BaseMotionSpecs.SmallPressShrink, BaseMotionSpecs.SmallPressTension)
            .clip(CircleShape)
            .background(if (enabled) c.backgroundTertiary else c.backgroundStateDisabled)
            .baseClickable(source, enabled, Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, null, size = size.artwork, tint = if (enabled) c.contentPrimary else c.contentStateDisabled) }
}
