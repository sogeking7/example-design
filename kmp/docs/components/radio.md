# Radio

Lets people choose exactly one option from a short list. Code: `Radio` and `RadioGroup` in `io.baseui.components`. Base
status: current, v1.0.

Source: https://base.uber.com/6d2425e9f/p/0982fd

## Use it for

- One choice out of two to five options that exclude each other.
- In list items, tiles, dialogs, sheets and forms, usually with a button that confirms the choice.

## Use something else

| Need | Use |
|---|---|
| More than one option can be chosen | [Checkbox](checkbox.md) |
| More than five options | [Select](select.md) |
| A yes/no setting that applies at once | [Switch](switch.md) |
| Two to five closely related views or filters of the same content | [SegmentedControl](segmented-control.md) |
| Short options that should look like buttons | [ButtonGroup](button-group.md) with `ButtonGroupMode.Radio` |
| A tap that opens another screen | [ListItem](list-item.md) with `onClick` |

## Code

```kotlin
// Short labels, for example in a dialog or form.
val durations = listOf("15 minutes", "1 hour", "24 hours")
var duration by remember { mutableStateOf(0) }

FormControl(label = "Snooze for") {
    RadioGroup(options = durations, selected = duration, onSelect = { duration = it })
}
```

```kotlin
// On phones: one list item per option, for example in a sheet. The whole row is the touch target.
val themes = listOf("Light" to null, "Dark" to null, "Device setting" to "Follows the theme of your phone")
var theme by remember { mutableStateOf(2) }

Column(Modifier.selectableGroup()) {
    themes.forEachIndexed { index, (name, note) ->
        ListItem(
            text = name,
            description = note,
            trailing = { Radio(selected = index == theme, onClick = null) },
            divider = index < themes.lastIndex,
            modifier = Modifier.selectable(index == theme, role = Role.RadioButton) { theme = index },
        )
    }
}
```

```kotlin
// In tiles, for options with more detail.
var plan by remember { mutableStateOf("Monthly") }

Column(Modifier.padding(horizontal = 16.dp).selectableGroup(), Arrangement.spacedBy(8.dp)) {
    listOf("Monthly" to "$9.99 a month", "Yearly" to "$99 a year").forEach { (name, price) ->
        Tile(
            title = name,
            lines = listOf(price),
            selected = plan == name,
            onClick = { plan = name },
            trailing = { Radio(selected = plan == name, onClick = null) },
        )
    }
}
```

`error = true` on `Radio` or `RadioGroup` marks a required choice that is missing. `enabled = false` turns it off.

With `onClick = null` the radio does not react to taps: the row MUST carry `Modifier.selectable` with `Role.RadioButton`, and the
list `Modifier.selectableGroup()`. `Tile` does the first one itself.

## Anatomy

- A circular container, always there.
- A small circle in its center, only when selected.
- A label next to it, or the text of the list item or tile.

## Rules

- SHOULD have exactly one selected option at all times, also when the screen opens: pass a default. `RadioGroup` takes
  `null` only for the time while the choice is still loading.
- MUST have at least two options. SHOULD have no more than five.
- MUST be stacked vertically, one option per line. MUST NOT be placed side by side: it is unclear which label belongs to
  which circle.
- MUST include the label in the touch target. MUST NOT make the circle the only place to tap.
- MUST NOT open another screen when an option is selected.
- SHOULD present the options in a structured, logical order, such as from short to long (the example is the library's own).
- MUST NOT be used when several options can be active: use checkboxes.

## Content

Heading of the list:

- A noun phrase, a short sentence or a question. No end punctuation, except the question mark.
- Body text below it is fine. Full sentences there end with a period.
- Do not write "Choose only one". The control already says so.

Options:

- Keep all options in the same form. Good: "Get change in cash" / "Add change to balance". Bad: "Cash" / "Apply change to balance".
- Do not mix points of view: not "I'm approved to drive" next to "Pending check".
- Say what people want, not what they do not want: "Email me offers", not "Don't email me offers".
- Aim for fewer than three words. Never use end punctuation.

## Specs

| Part | Value |
|---|---|
| Icon area | 24 x 24 |
| Circle inside it | 22 wide; unselected ring 3; hole when selected 6 |
| Touch target | circle and label, at least 48 high |
| Label | `labelLarge`, gap 16, as in the state pictures. The metrics picture has `paragraphLarge` and 20 |
| Distance between options | 48 from center to center. `RadioGroup` needs no extra space between them |
| In a list item | centered in a column of 64 at the end (or start) of the row |

## States

| State | Selected | Unselected | Label |
|---|---|---|---|
| Enabled | `contentPrimary` | `contentTertiary` | `contentPrimary` |
| Pressed | `contentPrimary` with 20% white on top | `contentTertiary`, 8% black over the circle | `contentPrimary` |
| Focused (keyboard) | outline 3 in `borderAccent` around circle and label, square corners as in Base's picture | same | `contentPrimary` |
| Disabled | `contentStateDisabled` | `contentStateDisabled` | `contentStateDisabled` |
| Error | `contentNegative` | `contentNegative` | `contentNegative` |

- The text of the page names `borderSelected` for the focus outline; its picture shows the blue of `borderAccent`, as the library does.
- Web only: hover adds 10% white to a selected and 4% black to an unselected radio.

## Behavior

- A tap on the circle or the label selects the option and clears the one before. A tap on the selected option leaves it selected.
- The page also says a tap toggles a radio between filled and unfilled, and its TalkBack script offers "Double-tap to toggle" on the
  selected option. The same page asks for exactly one selected option at all times. The library follows that rule.
- A long label wraps to the next line. The circle lines up with the first line, not with the middle of the block.
- In right-to-left layouts the circle moves to the right of its label.
- The ring closes and opens to the dot in 200, as Telegram's radio button: see [The feel of Telegram](../foundations/motion.md#the-feel-of-telegram). Base defines no motion for selection controls: the library's own, the owner's decision of 2026-12-13.

## Accessibility

- Circle and label are one element. The options are one group.
- VoiceOver: the selected option reads "Selected, Strongly agree"; the others read label, "Button". After a tap:
  "Selected", then the label.
- TalkBack: "Selected" or "Not selected", label, "Radio button", then the action. After a tap: "Selected". The page has "Checked"
  and "Not checked"; Compose uses its own words for a radio button.
- Do not put "selected" or "radio button" into the label.
