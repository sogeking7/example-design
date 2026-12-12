# Selection

How to let people choose, and how to show what is chosen. It ties together [Checkbox](../components/checkbox.md),
[Radio](../components/radio.md), [Switch](../components/switch.md),
[SegmentedControl](../components/segmented-control.md), [ButtonGroup](../components/button-group.md),
[Tile](../components/tile.md), [ListItem](../components/list-item.md), [Tabs](../components/tabs.md) and
[BottomNavigation](../components/bottom-navigation.md).

Source: https://base.uber.com/6d2425e9f/p/464328 (Base 2.0, future: not yet in most components). The table "Pick the component"
comes from the pages of the single components (current, v1.0).

## Two types

| Type | Meaning | Examples |
|---|---|---|
| Single select | One option at a time. A new choice replaces the old one | tabs, segmented control, ride types, radio |
| Multi-select | Several options at a time. A choice does not touch the others | filters, add-ons, checklists |

## Pick the component

| Situation | Component |
|---|---|
| One setting, on or off, applies at once | `Switch` |
| One agreement, confirmed by a button | `Checkbox` |
| Several options from a list, confirmed by a button | `Checkbox` in list items, with `ListItem(inset = true, selected = ...)` for options that stand out |
| "Select all" above options | `TriStateCheckbox` |
| One option from two to five, confirmed by a button | `Radio` in list items or tiles, `RadioGroup` in forms |
| One option from more than five | `Select`, or a `ButtonGroup` that scrolls |
| Two to five views or filters of the same content | `SegmentedControl` |
| Short filters, one or several active | `ButtonGroup` with `ButtonGroupMode.Radio` or `ButtonGroupMode.Checkbox` |
| Options with artwork, price or details | `Tile` with `selected` |
| Moving between sections of a screen with new content | `Tabs` |
| Moving between the main areas of the app | `BottomNavigation` |

## Code

```kotlin
// Single select with details: the tile shows the border, the radio shows the shape.
var ride by remember { mutableStateOf(0) }

Column(Modifier.padding(horizontal = 16.dp).selectableGroup(), Arrangement.spacedBy(8.dp)) {
    listOf("Standard" to "$11.82", "Comfort" to "$16.23").forEachIndexed { index, (name, price) ->
        Tile(
            title = name,
            lines = listOf(price),
            selected = index == ride,
            onClick = { ride = index },
            trailing = { Radio(selected = index == ride, onClick = null) },
        )
    }
}
```

```kotlin
// Multi-select: each choice stands alone. A check icon marks the active filters.
val filters = listOf("Offers", "Open now", "Vegan")
var active by remember { mutableStateOf(setOf(0)) }

ButtonGroup(
    labels = filters,
    selected = active,
    onClick = { active = if (it in active) active - it else active + it },
    mode = ButtonGroupMode.Checkbox,
    leading = { if (it in active) Icon(MaterialSymbols.Rounded.Check, contentDescription = null) },
)
```

## Rules

- MUST show what is selected at all times, without opening anything.
- MUST show the selected state with more than color: a filled icon, a check, a dot or a knob that moved.
- MUST keep the marks of the component. Do not add your own fill, border or underline to a Base component, and do not
  change its background colors.
- MUST NOT stack every cue on one control. One change of shape plus one or two softer cues is enough.
- MUST NOT mix single and multi-select in one group.
- MUST NOT use an underline for selection outside of [Tabs](../components/tabs.md).
- SHOULD use the same selected look for all options in a group, and one kind of control per group.

## Cues of the selected state (Base 2.0)

| Cue | Status | Unselected | Selected |
|---|---|---|---|
| Icon | required | outlined icon | filled version of the same icon. No icon by default? Add a filled check |
| Type weight | recommended | medium | bold. Not in dense lists such as list items: the weight stays the same there |
| Background | recommended | none (transparent) | `background-tertiary`, or `background-secondary` where that fits better |
| Border | optional | `border-subtle` | `border-subtle`; `border-bold` for more emphasis |
| Underline | optional, tabs only | none | line below the tab |

- The border keeps the same width in both states, at least 1. Width may differ between components; 1 is recommended.
- Outlined and filled icons: `MaterialSymbols.Rounded.Star` and `MaterialSymbols.RoundedFilled.Star`.
- Not in the library: the tokens `border-subtle` and `border-bold` and the 2.0 look as a whole. The components have the look
  of v1.0. Use the cues above for your own custom controls only.

## Subtle or bold border (Base 2.0)

Both have the same fill, type and icon. Only the border differs.

| Surface | Default | Exception |
|---|---|---|
| Apps for customers | subtle | bold when the selection is the main action of the screen, such as the ride picker |
| Apps for drivers and couriers | bold, with a check | subtle where a quieter look fits |
| Business tools | both available | bold only for stronger emphasis |
| On a map, photo or video | bold for floating controls | keep the material background of a floating button; do not give it the normal selected fill |

## Accessibility

- Contrast of selection marks (border, dot, check, knob) with what is next to them: at least 3:1 (WCAG 1.4.11).
- Fill or border color alone is not enough (WCAG 1.4.1). Combine the fill with bold type and a filled icon or a check.
- The state belongs to the semantics, not to the label: `Modifier.toggleable` for on/off and multi-select, `Modifier.selectable`
  inside `Modifier.selectableGroup()` for single select.
- `Tile`, `ButtonGroup`, `ListItem` and the `Item` of a [Menu](../components/menu.md) set the state from `selected` or `checked`. Do not add it again.
- In a row with a control, the whole row is one element and one touch target. Give the control `null` as its callback.
