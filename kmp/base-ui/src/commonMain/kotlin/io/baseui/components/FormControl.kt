package io.baseui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.roundedfilled.Check_circle
import com.composables.icons.materialsymbols.roundedfilled.Error
import io.baseui.foundation.Announcement
import io.baseui.foundation.isApplePlatform
import io.baseui.theme.BaseStrings
import io.baseui.theme.BaseTheme

/** Validation state of an input. */
public enum class FieldStatus {
    /** No verdict. */
    None,

    /** The content is not valid. Say how to fix it in the hint. */
    Error,

    /** The content is valid. */
    Success,

    /** Something required is still missing. Shows an icon inside the field. */
    Incomplete,

    /** The field is filled out. Shows an icon inside the field. */
    Complete,
}

/** Height and type size of an input. */
public enum class FieldSize(internal val height: Dp, internal val vertical: Dp, internal val icon: Dp) {
    /** 36 high. */
    Small(36.dp, 8.dp, 16.dp),

    /** 48 high, the default. */
    Medium(48.dp, 12.dp, 20.dp),

    /** 56 high. */
    Large(56.dp, 14.dp, 24.dp),
    ;

    internal val text: TextStyle
        @Composable @ReadOnlyComposable get() = with(BaseTheme.typography) {
            when (this@FieldSize) {
                Small -> paragraphSmall
                Medium -> paragraphMedium
                Large -> paragraphLarge
            }
        }

    internal val label: TextStyle
        @Composable @ReadOnlyComposable get() = with(BaseTheme.typography) {
            when (this@FieldSize) {
                Small -> labelSmall
                Medium -> labelMedium
                Large -> labelLarge
            }
        }
}

/**
 * Adds a label and hint to a control. Text fields do this themselves; use it for a group of checkboxes, for example.
 *
 * @param counter note on the end of the label row, such as "12/100".
 * @param hint help below the control, or the validation message when [status] is an error or success. It takes up to
 *   three lines.
 */
@Composable
public fun FormControl(
    label: String?,
    modifier: Modifier = Modifier,
    hint: String? = null,
    counter: String? = null,
    status: FieldStatus = FieldStatus.None,
    size: FieldSize = FieldSize.Medium,
    enabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    FieldFrame(label, modifier, hint, status, size, enabled, counter, speaks = true, content = content)
}

/**
 * The label and hint around a field.
 *
 * @param speaks whether screen readers stop at the label and hint. Fields that say both themselves turn it off, see
 *   [spokenName].
 * @param overLimit shows the [counter] in red.
 * @param labelEnd artwork at the end of the label row.
 * @param labelWidth how wide that row may get, for controls that do not fill the width.
 * @param gap space between label, control and hint.
 */
@Composable
internal fun FieldFrame(
    label: String?,
    modifier: Modifier,
    hint: String?,
    status: FieldStatus,
    size: FieldSize,
    enabled: Boolean,
    counter: String? = null,
    overLimit: Boolean = false,
    speaks: Boolean = false,
    labelEnd: (@Composable () -> Unit)? = null,
    labelWidth: Dp = Dp.Unspecified,
    gap: Dp = 8.dp,
    content: @Composable () -> Unit,
) {
    val c = BaseTheme.colors
    val strings = BaseTheme.strings
    val news = when (status) {
        FieldStatus.Error -> strings.hasError(hint ?: strings.error)
        FieldStatus.Success -> hint ?: strings.valid
        else -> null
    }
    Announcement(news, atOnce = false)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(gap)) {
        if (label != null || counter != null || labelEnd != null) {
            Row(
                modifier = Modifier.widthIn(max = labelWidth).then(if (speaks) Modifier else Modifier.clearAndSetSemantics {}),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = label.orEmpty(),
                    modifier = Modifier.weight(1f),
                    color = if (enabled) c.contentPrimary else c.contentStateDisabled,
                    style = size.label,
                )
                if (counter != null) {
                    val ink = if (!enabled) c.contentStateDisabled else if (overLimit) c.contentNegative else c.contentTertiary
                    Text(counter, color = ink, style = size.label)
                }
                labelEnd?.invoke()
            }
        }
        content()
        if (hint != null) {
            val ink = when {
                !enabled -> c.contentStateDisabled
                status == FieldStatus.Error -> c.contentNegative
                status == FieldStatus.Success -> c.contentPositive
                else -> c.contentTertiary
            }
            val verdict = status == FieldStatus.Error || status == FieldStatus.Success
            Row(
                modifier = when {
                    // Screen readers say a new verdict as soon as it shows up.
                    verdict -> Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }
                    speaks -> Modifier
                    else -> Modifier.clearAndSetSemantics {}
                },
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                val style = BaseTheme.typography.paragraphSmall
                val icon = when (status) {
                    FieldStatus.Error -> MaterialSymbols.RoundedFilled.Error
                    FieldStatus.Success -> MaterialSymbols.RoundedFilled.Check_circle
                    else -> null
                }
                if (icon != null) {
                    // Stays on the first line of a long message.
                    Box(Modifier.height(with(LocalDensity.current) { style.lineHeight.toDp() }), Alignment.Center) {
                        Icon(icon, contentDescription = null, size = 14.dp, tint = ink)
                    }
                }
                Text(hint, color = ink, style = style, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

/**
 * What screen readers say for a field before its value: name, state and hint.
 *
 * Android says the message of an error by itself, from the `error` semantics.
 */
internal fun spokenName(
    name: String?,
    hint: String?,
    status: FieldStatus,
    strings: BaseStrings,
    loading: Boolean = false,
    readOnly: Boolean = false,
): String = listOfNotNull(
    name,
    strings.loading.takeIf { loading },
    strings.readOnly.takeIf { readOnly },
    when (status) {
        FieldStatus.None -> hint
        FieldStatus.Error -> if (isApplePlatform) strings.hasError(hint ?: strings.error) else null
        FieldStatus.Success -> listOfNotNull(hint, strings.valid).joinToString()
        FieldStatus.Incomplete -> listOfNotNull(hint, strings.notFilledOut).joinToString()
        FieldStatus.Complete -> listOfNotNull(hint, strings.filledOut).joinToString()
    },
).joinToString()
