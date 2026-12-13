package io.baseui.components

import io.baseui.foundation.withClickSound
import io.baseui.foundation.singleTouch
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Keyboard_arrow_down
import com.composables.icons.materialsymbols.rounded.Keyboard_arrow_up
import io.baseui.foundation.baseIndication
import io.baseui.foundation.leftToRight
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseSizing
import io.baseui.theme.BaseTheme
import kotlin.math.abs

/**
 * A text field for a whole number, with a button at its end that raises it and one below that lowers it by [step].
 *
 * ```
 * StepperField(
 *     value = guests,
 *     onValueChange = { guests = it },
 *     label = "Guests",
 *     placeholder = "e.g. 2",
 *     range = 1..12,
 * )
 * ```
 *
 * People type the number or tap the buttons. It keeps only digits, and a minus in front when [range] goes below 0, up to the
 * digits of the largest number of the range. A typed number can still be outside [range]: check it, and say what to do in
 * [hint] with [status].
 *
 * @param value the number as typed, empty while there is none. Read it with `value.toIntOrNull()`.
 * @param range lowest and highest value. The buttons stay inside it, and each turns off at its end.
 * @param step what one tap on a button adds or takes away. An empty field counts as 0.
 * @param readOnly people can focus and copy the number, but not change it. The buttons turn off.
 * @param loading shows a spinner before the buttons.
 * @param interactionSource of the text, as in [TextField]. A source that stays focused or pressed holds that look.
 * @param contentDescription name for screen readers when there is no visible [label].
 * @param increaseLabel and [decreaseLabel] name the buttons for screen readers.
 */
@Composable
public fun StepperField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    hint: String? = null,
    status: FieldStatus = FieldStatus.None,
    size: FieldSize = FieldSize.Medium,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    loading: Boolean = false,
    range: IntRange = 0..99,
    step: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    contentDescription: String? = null,
    decreaseLabel: String = BaseTheme.strings.decrease,
    increaseLabel: String = BaseTheme.strings.increase,
) {
    val strings = BaseTheme.strings
    val c = BaseTheme.colors
    val focused by interactionSource.collectIsFocusedAsState()
    val name = label ?: contentDescription
    val spokenHint = hint ?: LocalFieldHint.current
    val number = value.toIntOrNull()
    val live = enabled && !readOnly
    val canRaise = live && (number == null || number < range.last)
    val canLower = live && (number == null || number > range.first)
    val negative = range.first < 0
    val digits = maxOf(abs(range.first.toLong()), abs(range.last.toLong())).toString().length
    fun move(by: Int) {
        val next = ((number ?: 0).toLong() + by).coerceIn(range.first.toLong(), range.last.toLong()).toString()
        if (next != value) onValueChange(next)
    }
    FieldFrame(label, modifier, hint, status, size, enabled) {
        Box {
            BasicTextField(
                value = value,
                onValueChange = { next ->
                    val minus = if (negative && next.startsWith("-")) "-" else ""
                    val typed = next.filter { it in '0'..'9' }
                    // A long paste fills up what is left. Any other digit that does not fit changes nothing.
                    val kept = when {
                        typed.length <= digits -> minus + typed
                        next.startsWith(value) -> minus + typed.take(digits)
                        else -> value
                    }
                    if (kept != value) onValueChange(kept)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .onPreviewKeyEvent {
                        if (!live || it.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                        when (it.key) {
                            Key.DirectionUp -> move(step)
                            Key.DirectionDown -> move(-step)
                            else -> return@onPreviewKeyEvent false
                        }
                        true
                    }
                    .semantics { if (status == FieldStatus.Error) error(spokenHint ?: strings.error) },
                enabled = enabled,
                readOnly = readOnly,
                // Keeps a minus in front of the digits in languages that run from right to left.
                textStyle = size.text.leftToRight().copy(color = if (enabled) c.contentPrimary else c.contentStateDisabled),
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                singleLine = true,
                interactionSource = interactionSource,
                cursorBrush = SolidColor(c.contentPrimary),
                decorationBox = { input ->
                    FieldContainer(
                        size = size,
                        status = status,
                        focused = focused,
                        enabled = enabled,
                        readOnly = readOnly,
                        loading = loading,
                        multiline = false,
                        interactionSource = interactionSource,
                        shape = BaseRadius.medium,
                        // A child of the edit field: on Android, a name on the field itself would replace what people typed.
                        modifier = Modifier.semantics {
                            this.contentDescription = spokenName(name ?: placeholder, spokenHint, status, strings, loading, readOnly)
                        },
                        verdictFirst = true,
                        // Room for the buttons, which lie on top: they sit 8 from the end and 8 after the text, where the
                        // container keeps 16 and 16.
                        trailing = { Spacer(Modifier.width(size.icon)) },
                    ) {
                        val line = with(LocalDensity.current) { size.text.lineHeight.toDp() }
                        Box(Modifier.fillMaxWidth().height(line)) {
                            if (value.isEmpty() && placeholder != null) {
                                Text(
                                    text = placeholder,
                                    modifier = if (name == null || name == placeholder) Modifier.clearAndSetSemantics {} else Modifier,
                                    color = if (enabled) c.contentTertiary else c.contentStateDisabled,
                                    style = size.text,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            input()
                        }
                    }
                },
            )
            // Outside the edit field, so that a tap on a button changes the number without opening the keyboard.
            StepperFieldButtons(
                size = size,
                enabled = enabled,
                canRaise = canRaise,
                canLower = canLower,
                increaseLabel = increaseLabel,
                decreaseLabel = decreaseLabel,
                onRaise = { move(step) },
                onLower = { move(-step) },
                modifier = Modifier.matchParentSize().wrapContentWidth(Alignment.End),
            )
        }
    }
}

/**
 * The two buttons of a [StepperField]. They look like one gray block with corners of 4: as wide as the icon and 8 on each
 * side, as high as two icons, 8 from the end of the field and centered in its height. Each button takes 48 in width and half
 * of the field in height for touch, more than it shows.
 */
@Composable
private fun StepperFieldButtons(
    size: FieldSize,
    enabled: Boolean,
    canRaise: Boolean,
    canLower: Boolean,
    increaseLabel: String,
    decreaseLabel: String,
    onRaise: () -> Unit,
    onLower: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // 48 wide around a block of icon + 16 that ends 8 from the edge.
    val end = 8.dp - (48.dp - size.icon - 16.dp) / 2
    Column(modifier.padding(end = end).width(48.dp).fillMaxHeight()) {
        val corner = BaseSizing.scale100
        StepperFieldButton(
            MaterialSymbols.Rounded.Keyboard_arrow_up, increaseLabel, size, enabled, canRaise, onRaise,
            RoundedCornerShape(topStart = corner, topEnd = corner), Alignment.BottomCenter,
        )
        StepperFieldButton(
            MaterialSymbols.Rounded.Keyboard_arrow_down, decreaseLabel, size, enabled, canLower, onLower,
            RoundedCornerShape(bottomStart = corner, bottomEnd = corner), Alignment.TopCenter,
        )
    }
}

/**
 * One button: the upper or lower half of the gray block, at the [side] of its half of the field that faces the other button.
 * The text field keeps the keyboard focus: its arrow keys do the same.
 */
@Composable
private fun ColumnScope.StepperFieldButton(
    icon: ImageVector,
    label: String,
    size: FieldSize,
    fieldEnabled: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    shape: Shape,
    side: Alignment,
) {
    val c = BaseTheme.colors
    val source = remember { MutableInteractionSource() }
    Box(
        Modifier
            .weight(1f)
            .fillMaxWidth()
            .focusProperties { canFocus = false }
            .singleTouch().clickable(source, null, enabled, role = Role.Button, onClick = withClickSound(onClick))
            .semantics { contentDescription = label },
    ) {
        Box(
            modifier = Modifier
                .align(side)
                .size(size.icon + 16.dp, size.icon)
                .clip(shape)
                .background(if (fieldEnabled) c.backgroundTertiary else c.backgroundStateDisabled)
                .indication(source, baseIndication()),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, size = size.icon, tint = if (enabled) c.contentTertiary else c.contentStateDisabled) }
    }
}
