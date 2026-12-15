# Select

A field that opens a list, to pick one option or several. Code: `Select` and `MultiSelect` in `io.baseui.components`.

Sources: the public site has no spec for this component on phones. Sizes, colors and states come from Uber's Figma file (see
[coverage](../coverage.md)) and the [text field](text-field.md), the behavior from Base Web 18.2.0 (npm package `baseui`, folder
`select`). This guide adds no design rules of its own. Values that none of these give are marked as the library's own.

## Use it for

- A question in a form with a known set of answers. The site names select as the field for multiple-choice questions.
- One answer: `Select`. Any number of answers: `MultiSelect`.

## Use something else

| Need | Use |
|---|---|
| Two to five options that fit on the screen | [Radio](radio.md) or [SegmentedControl](segmented-control.md), they need no extra tap |
| Actions, not values | [Menu](menu.md) |
| A free answer | [Text field](text-field.md) |
| A country with its dial code | `PhoneNumberField`, see [Phone and card fields](phone-and-card-fields.md) |
| A date or a time | [DatePicker](calendar-and-date-picker.md), [TimePicker](time-picker.md) |

## Code

```kotlin
// top level
data class Plan(val id: String, val name: String)

@Composable
fun PlanField(plans: List<Plan>, plan: Plan?, error: String?, onPick: (Plan) -> Unit) {
    Select(
        options = plans,
        selected = plan,
        onSelect = onPick,
        modifier = Modifier.padding(horizontal = 16.dp),
        optionText = { it.name },
        label = "Plan",
        placeholder = "Choose a plan",
        hint = error,
        status = if (error != null) FieldStatus.Error else FieldStatus.None,
    )
}
```

```kotlin
val languages = listOf("English", "French", "Kazakh", "Portuguese", "Spanish", "Turkish")
var spoken by remember { mutableStateOf(setOf("English")) }

// The answers show as tags in the field. The list closes after each choice.
MultiSelect(
    options = languages,
    selected = spoken,
    onSelectedChange = { spoken = it },
    label = "Languages",
    placeholder = "Choose languages",
    searchable = true,
    searchPlaceholder = "Search languages",
    noResultsText = "No language with this name",
)
```

`optionLeading` of `Select` draws an icon or picture before each option: `optionLeading = { Icon(it.icon, contentDescription = null) }`.

`interactionSource` of `Select` gives the pressed look, and in keyboard mode the focused one. A source that holds an
interaction MUST give it to each new listener, as `rememberHeld` of the catalog does:

```kotlin
import androidx.compose.foundation.interaction.MutableInteractionSource

val source = remember { MutableInteractionSource() }
var ride by remember { mutableStateOf<String?>(null) }

Select(listOf("UberX", "Comfort"), ride, { ride = it }, label = "Ride", interactionSource = source)
```

## Specs

| Part | Value |
|---|---|
| Sizes | `FieldSize.Small` 36, `Medium` 48 (default), `Large` 56 high |
| Padding, radius, text, label, hint | as in a [text field](text-field.md) |
| Arrow at the end | 16, 20 or 24. It points down, also while the list is open (from Base Web) |
| List | as wide as the field, right below it without a gap, corners 16, up to 336 high (the library's own), then it scrolls |
| Option | as high as the field, in its text style: 56 in `Large`, 48 in `Medium`. In `Small` 48 too, since 36 is hard to hit. The rest as in a [Menu](menu.md) |
| No results | `noResultsText` in `headingXSmall`, in the middle, 36 around it: the library's own look, that of a narrow [empty state](empty-state.md) |
| Picked option in `Select` | filled gray, EBEBEB: black 8% (`pressedOverlayAlpha`) on the list, as Base's pagination picture shows the picked option of a select list. At the top or bottom of the list its corners of 16 cut the fill. No outline: that is the picked option of a [Menu](menu.md), not of a select. In dark mode the theme's pressed overlay, white 20% (the library's own: Base shows the list only in light) |
| Option in `MultiSelect` | checkbox at the start, as large as an icon of the list: 16, 20 and 24 in `Small`, `Medium` and `Large`, as in the Figma file's menu (21162:297326) |
| Picked values in `MultiSelect` | primary [tags](tag.md), 4 apart, 8 from the top and bottom of the field: `XSmall` in a `Small` field, `Large` in a `Large` one, as Base's pictures show. `Medium` in a `Medium` field keeps the same 8, the library's own. They wrap, 4 apart, and the field grows |

## States

| State | Look |
|---|---|
| Empty | placeholder and arrow `contentTertiary`, fill `backgroundTertiary` |
| Pressed | black 8% on the fill, as in a [text field](text-field.md) |
| Focus | outline 3 in `borderAccent` on the fill of `backgroundTertiary`, as the Figma file draws it, for a focus in keyboard mode. A select takes no typing, so this is its only focused look |
| Filled | value `contentPrimary`, one line, "..." at the end when it is too long. With text above 130% it gets a second line first; the 130% is the library's own |
| Open | fill `backgroundPrimary`, outline 3 in `borderSelected`, arrow `contentPrimary` (the library's own). The Figma file calls it Active |
| Error, success | outline 3 in `borderNegative` or `borderPositive`, hint and its icon in the same meaning |
| Loading | spinner before the arrow (the library's own order), 16 apart: `loading = true`. A list without options says "Loading" |
| Read-only | fill `backgroundPrimary`, outline 3 in `borderOpaque`, value `contentPrimary`: `readOnly = true`. No taps |
| Incomplete, complete | circle with an x or with a check before the arrow (the library's own order), 16 apart, as in a [text field](text-field.md) |
| Disabled | fill `backgroundStateDisabled`, text and arrow `contentStateDisabled` |

## Behavior

- A tap opens the list below the field, or above it when there is no room (the library's own: Base shows it below). A tap outside or the back gesture closes it. A text field
  that had the focus loses it, so the keyboard does not come back after the choice.
- Both close after a choice, as in Base Web: a tap on an option of `MultiSelect` checks or unchecks it and closes the list. A tag in
  the field has its own remove button.
- `searchable = true` puts a search field on top of the list. It finds the typed text anywhere in the option, upper or lower case.
- Each option MUST be different. Two equal ones count as the same choice.
- Not in the library, but in Base Web: an option that is disabled, groups of options, a clear button, and typing a
  new option. To let people take a choice back in `Select`, add an option for it, such as "No preference".
- Base Web leaves the picked options out of the list of a multi-select. `MultiSelect` keeps them in the list, with a checkbox.

## Accessibility

- The field is one element: label, hint, value, "Plan, Family". It is a dropdown list for TalkBack and a button for VoiceOver. MUST have
  a `label`.
- The state is part of the name, as in a [text field](text-field.md). Android also announces an error or success when it appears.
- In `MultiSelect` the value lists all picked options, and each option in the list says "Checked" or "Unchecked" on iOS, "Checked" or "Not checked" on Android.
- The tags are not elements of their own. Screen reader users take a choice back in the list, or with the action "Remove" and the option
  on the field.
- `placeholder`, `searchPlaceholder` and `noResultsText` come from `BaseStrings` (`select`, `search`, `noResults`): translate them once
  with `BaseTheme(strings = ...)`. Their English words, "Select", "Search", "No results", and "Loading" for a list that loads, are
  the library's own.
