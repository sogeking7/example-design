package io.baseui.components

import io.baseui.foundation.singleTouch
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import com.composables.icons.materialsymbols.MaterialSymbols
import com.composables.icons.materialsymbols.rounded.Keyboard_arrow_down
import io.baseui.foundation.AnchoredPopup
import io.baseui.foundation.PopupSide
import io.baseui.foundation.digits
import io.baseui.foundation.focusRing
import io.baseui.foundation.leftToRight
import io.baseui.theme.BaseElevation
import io.baseui.theme.BaseRadius
import io.baseui.theme.BaseTheme
import kotlin.math.max

/**
 * A country with its dial code.
 *
 * @param id ISO 3166-1 alpha-2 code, such as "KZ".
 * @param dialCode with a leading plus: "+7".
 */
@Immutable
public data class Country(public val id: String, public val name: String, public val dialCode: String)

/**
 * A phone number with the country it belongs to.
 *
 * A pasted number may start with the dial code of the [country]. A `focusRequester` in [modifier] focuses the number.
 *
 * @param number digits after the dial code.
 * @param countries countries to choose from. All of them by default, see [Countries].
 * @param countryLeading artwork of a country, such as its flag, in the button and in the list. Pictures of flags do not come with
 *   the library.
 */
@Composable
public fun PhoneNumberField(
    number: String,
    onNumberChange: (String) -> Unit,
    country: Country,
    onCountryChange: (Country) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    hint: String? = null,
    status: FieldStatus = FieldStatus.None,
    size: FieldSize = FieldSize.Medium,
    enabled: Boolean = true,
    countries: List<Country> = Countries.all,
    countryLabel: String = BaseTheme.strings.country,
    searchPlaceholder: String = BaseTheme.strings.search,
    countryLeading: (@Composable (Country) -> Unit)? = null,
) {
    val strings = BaseTheme.strings
    val c = BaseTheme.colors
    var open by remember { mutableStateOf(false) }
    val focus = LocalFocusManager.current
    var query by remember(open) { mutableStateOf("") }
    val source = remember { MutableInteractionSource() }
    val shown = remember(query, countries) {
        val text = query.trim()
        if (text.isEmpty()) countries else countries.filter { it.name.contains(text, true) || it.dialCode.contains(text) }
    }
    val numberFocus = remember { FocusRequester() }
    val frame = modifier
        .focusProperties { onEnter = { if (requestedFocusDirection == FocusDirection.Enter) numberFocus.requestFocus() } }
        .focusGroup()
    var place by remember { mutableStateOf(Rect.Zero) }
    FieldFrame(label, frame, hint, status, size, enabled) {
        val parts = @Composable {
            Box(Modifier.onGloballyPositioned { place = it.boundsInWindow() }) {
                FieldContainer(
                    size = size,
                    status = if (status == FieldStatus.Error || status == FieldStatus.Success) status else FieldStatus.None,
                    focused = open,
                    enabled = enabled,
                    readOnly = false,
                    loading = false,
                    multiline = false,
                    interactionSource = source,
                    shape = BaseRadius.medium,
                    modifier = Modifier
                        .fillMaxHeight()
                        .focusRing(source, BaseRadius.medium)
                        .singleTouch().clickable(source, null, enabled, role = DropdownRole) {
                            focus.clearFocus()
                            open = true
                        }
                        .clearAndSetSemantics {
                            contentDescription = countryLabel
                            stateDescription = "${country.name}, ${country.dialCode}"
                        },
                    vertical = 0.dp,
                    leading = countryLeading?.let { { it(country) } },
                    trailing = {
                        val ink = if (!enabled) c.contentStateDisabled else if (open) c.contentPrimary else c.contentTertiary
                        Icon(MaterialSymbols.Rounded.Keyboard_arrow_down, null, tint = ink)
                    },
                ) {
                    Text(country.dialCode, color = if (enabled) c.contentPrimary else c.contentStateDisabled, style = size.text.leftToRight(), maxLines = 1, softWrap = false)
                }
                AnchoredPopup(
                    visible = open,
                    onDismissRequest = { open = false },
                    side = PopupSide.Bottom,
                    gap = 8.dp,
                    shape = BaseRadius.large,
                    elevation = BaseElevation.ShallowBelow,
                    alignStart = true,
                ) {
                    MenuEdges {
                        // Base Web's list is 400 wide, narrower on a small screen, and 400 high (`DEFAULT_MAX_DROPDOWN_*` of
                        // phone-input). The popup keeps the width inside the screen. For the height, the list gets lower where
                        // the screen has less room below or above the field: the gap of 8 and the popup's screen margin of 16.
                        // No results take the place of the list.
                        val window = LocalWindowInfo.current.containerSize
                        val room = with(LocalDensity.current) { maxOf(place.top, window.height - place.bottom).toDp() } - 8.dp - 16.dp
                        Column(Modifier.width(400.dp).heightIn(max = room.coerceAtLeast(0.dp))) {
                            SearchField(query, { query = it }, Modifier.padding(16.dp), searchPlaceholder)
                            val scope = remember { MenuScope(fillPicked = true, dismiss = { open = false }) }
                            if (shown.isEmpty()) {
                                scope.NoResults(strings.noResults)
                            } else {
                                LazyColumn(Modifier.weight(1f, fill = false).height(400.dp)) {
                                    items(shown, key = { it.id }) { item ->
                                        scope.Item(
                                            text = item.name,
                                            onClick = { onCountryChange(item) },
                                            selected = item.id == country.id,
                                            leading = countryLeading?.let { { it(item) } },
                                            // Keeps the plus in front in languages that run from right to left.
                                            trailingText = "\u200E${item.dialCode}",
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            CompositionLocalProvider(LocalFieldHint provides hint) {
                TextField(
                    value = number,
                    onValueChange = { text ->
                        val digits = text.digits()
                        onNumberChange(if ('+' in text) digits.removePrefix(country.dialCode.digits()) else digits)
                    },
                    modifier = Modifier.focusRequester(numberFocus),
                    placeholder = placeholder,
                    status = status,
                    size = size,
                    enabled = enabled,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    contentType = ContentType.PhoneNumberNational,
                    contentDescription = label ?: strings.phoneNumber,
                )
            }
        }
        // The button is as high as the number beside it, also when large text or a flag would make it higher.
        Layout(parts) { (button, field), constraints ->
            val gap = 8.dp.roundToPx()
            val buttonWidth = button.maxIntrinsicWidth(Constraints.Infinity).coerceAtMost(constraints.maxWidth / 2)
            val number = field.measure(Constraints.fixedWidth((constraints.maxWidth - buttonWidth - gap).coerceAtLeast(0)))
            val code = button.measure(Constraints.fixed(buttonWidth, number.height))
            layout(constraints.maxWidth, number.height) {
                code.placeRelative(0, 0)
                number.placeRelative(buttonWidth + gap, 0)
            }
        }
    }
}
