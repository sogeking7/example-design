package io.baseui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Keyboard_arrow_down
import io.baseui.foundation.roomyLines
import io.baseui.theme.BaseTheme

/**
 * Lets people pick one option from a list that opens below the field.
 *
 * For two to five options that fit on screen, show a [RadioGroup] or [SegmentedControl] instead.
 *
 * @param options everything people can choose from.
 * @param selected the current choice, or null.
 * @param optionText label of an option.
 * @param searchable adds a field that filters the options. [searchPlaceholder] is its placeholder.
 * @param optionLeading artwork before an option.
 * @param loading shows a spinner before the arrow, while the options are on their way.
 * @param readOnly people can read the choice, but not change it.
 * @param interactionSource gives the pressed look, and with a keyboard the focused one.
 */
@Composable
public fun <T> Select(
    options: List<T>,
    selected: T?,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    optionText: (T) -> String = { it.toString() },
    label: String? = null,
    placeholder: String = BaseTheme.strings.select,
    hint: String? = null,
    status: FieldStatus = FieldStatus.None,
    size: FieldSize = FieldSize.Medium,
    enabled: Boolean = true,
    searchable: Boolean = false,
    noResultsText: String = BaseTheme.strings.noResults,
    searchPlaceholder: String = BaseTheme.strings.search,
    optionLeading: (@Composable (T) -> Unit)? = null,
    loading: Boolean = false,
    readOnly: Boolean = false,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    SelectField(
        options = options,
        optionText = optionText,
        label = label,
        hint = hint,
        status = status,
        size = size,
        enabled = enabled,
        searchable = searchable,
        noResultsText = noResultsText,
        searchPlaceholder = searchPlaceholder,
        loading = loading,
        readOnly = readOnly,
        modifier = modifier,
        interactionSource = interactionSource,
        valueText = selected?.let(optionText) ?: placeholder,
        value = {
            val c = BaseTheme.colors
            val ink = if (!enabled) c.contentStateDisabled else if (selected == null) c.contentTertiary else c.contentPrimary
            Text(selected?.let(optionText) ?: placeholder, color = ink, style = size.text, maxLines = roomyLines(), overflow = TextOverflow.Ellipsis)
        },
    ) { option ->
        Item(
            text = optionText(option),
            onClick = { onSelect(option) },
            selected = option == selected,
            leading = optionLeading?.let { { it(option) } },
        )
    }
}

/**
 * A [Select] for any number of options. The choices show as tags that people can remove.
 *
 * Screen readers read the field with its choices as one button. They remove a choice with an action or in the list.
 */
@Composable
public fun <T> MultiSelect(
    options: List<T>,
    selected: Set<T>,
    onSelectedChange: (Set<T>) -> Unit,
    modifier: Modifier = Modifier,
    optionText: (T) -> String = { it.toString() },
    label: String? = null,
    placeholder: String = BaseTheme.strings.select,
    hint: String? = null,
    status: FieldStatus = FieldStatus.None,
    size: FieldSize = FieldSize.Medium,
    enabled: Boolean = true,
    searchable: Boolean = false,
    noResultsText: String = BaseTheme.strings.noResults,
    searchPlaceholder: String = BaseTheme.strings.search,
    loading: Boolean = false,
    readOnly: Boolean = false,
) {
    val strings = BaseTheme.strings
    SelectField(
        options = options,
        optionText = optionText,
        label = label,
        hint = hint,
        status = status,
        size = size,
        enabled = enabled,
        searchable = searchable,
        noResultsText = noResultsText,
        searchPlaceholder = searchPlaceholder,
        loading = loading,
        readOnly = readOnly,
        modifier = modifier,
        actions = if (readOnly) emptyList() else selected.map {
            CustomAccessibilityAction(strings.remove(optionText(it))) {
                onSelectedChange(selected - it)
                true
            }
        },
        valueText = if (selected.isEmpty()) placeholder else selected.joinToString(transform = optionText),
        // Base's pictures put tags 8 from the top and bottom of the field: Large tags in a Large field, XSmall in a Small one.
        vertical = if (selected.isEmpty()) null else 8.dp,
        value = {
            if (selected.isEmpty()) {
                val c = BaseTheme.colors
                Text(placeholder, color = if (enabled) c.contentTertiary else c.contentStateDisabled, style = size.text, maxLines = roomyLines())
            } else {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    options.filter { it in selected }.forEach { option ->
                        Tag(
                            text = optionText(option),
                            kind = TagKind.Primary,
                            size = size.tagSize,
                            enabled = enabled,
                            onDismiss = if (readOnly) null else ({ onSelectedChange(selected - option) }),
                        )
                    }
                }
            }
        },
    ) { option ->
        val checked = option in selected
        Item(
            text = optionText(option),
            onClick = { onSelectedChange(if (checked) selected - option else selected + option) },
            checked = checked,
            // Base Web closes the list after each choice, also when several can be picked (`closeOnSelect`).
            keepOpen = false,
        )
    }
}

@Composable
private fun <T> SelectField(
    options: List<T>,
    optionText: (T) -> String,
    label: String?,
    hint: String?,
    status: FieldStatus,
    size: FieldSize,
    enabled: Boolean,
    searchable: Boolean,
    noResultsText: String,
    searchPlaceholder: String,
    loading: Boolean,
    readOnly: Boolean,
    modifier: Modifier,
    valueText: String,
    actions: List<CustomAccessibilityAction> = emptyList(),
    vertical: Dp? = null,
    interactionSource: MutableInteractionSource? = null,
    value: @Composable () -> Unit,
    item: @Composable MenuScope.(T) -> Unit,
) {
    val c = BaseTheme.colors
    val loadingText = BaseTheme.strings.loading
    var open by remember { mutableStateOf(false) }
    var query by remember(open) { mutableStateOf("") }
    PickerField(
        label = label,
        modifier = modifier,
        hint = hint,
        status = status,
        size = size,
        enabled = enabled,
        open = open,
        loading = loading,
        readOnly = readOnly,
        onClick = { open = !open },
        valueText = valueText,
        actions = actions,
        vertical = vertical,
        interactionSource = interactionSource,
        trailing = {
            val ink = if (!enabled) c.contentStateDisabled else if (open) c.contentPrimary else c.contentTertiary
            Icon(MaterialSymbols.Rounded.Keyboard_arrow_down, null, tint = ink)
        },
        popup = {
            MenuPopup(
                expanded = open,
                onDismissRequest = { open = false },
                matchAnchorWidth = true,
                gap = 0.dp,
                size = size,
                // Base's pagination picture fills the picked option of a select list gray. The outline is the Menu's.
                fillPicked = true,
                header = if (searchable) ({ SearchField(query, { query = it }, placeholder = searchPlaceholder) }) else null,
            ) {
                val shown = if (query.isBlank()) options else options.filter { optionText(it).contains(query.trim(), ignoreCase = true) }
                shown.forEach { key(it) { item(it) } }
                if (shown.isEmpty()) NoResults(if (loading) loadingText else noResultsText)
            }
        },
        value = value,
    )
}

/**
 * The tag that fits a field of this size with 8 above and below, as in Base's pictures: `XSmall` in a `Small` field, `Large` in a
 * `Large` one. `Medium` for a `Medium` field keeps the same 8, the library's own: Base shows no tags in it.
 */
private val FieldSize.tagSize: TagSize
    get() = when (this) {
        FieldSize.Small -> TagSize.XSmall
        FieldSize.Medium -> TagSize.Medium
        FieldSize.Large -> TagSize.Large
    }
