# Button group

Two or more buttons that belong together, to choose, filter or trigger actions. Code: `ButtonGroup` in `io.baseui.components`. Base status: v1.0.

Source: https://base.uber.com/6d2425e9f/p/83b31b

## Use it for

- Single selection, like radio buttons: picking one clears the others.
- Multiple selection, like checkboxes: a second tap clears a choice.
- Filters above or near the content they change.
- Related actions that each start something new, such as "Group order", "Schedule", "Review store".
- Saving space where a list of radio buttons or a select menu is too large.

## Use something else

| Need | Use |
|---|---|
| One choice of 2 or 3 short options, changes the current view | [SegmentedControl](segmented-control.md), or a group: they are interchangeable |
| One choice of more than 3 options, or long labels | `ButtonGroup`. A segmented control does not fit them |
| Move between sections, where a new view slides in | [Tabs](tabs.md) |
| Options with a picture, a price or several lines | [Tile](tile.md) |
| The main actions of a screen | [ButtonDock](button-dock.md) |

A group has separate backgrounds, which hints that people may pick several options. A segmented control has one background, which says that only one choice is possible.

## Code

```kotlin
// Single selection. Scrolls to the edge of the screen on phones.
var time by remember { mutableStateOf(0) }
ButtonGroup(
    labels = listOf("Now", "In 5 min", "In 15 min", "Later"),
    selected = setOf(time),
    onClick = { time = it },
    overflow = ButtonGroupOverflow.Scroll,
    contentPadding = PaddingValues(horizontal = 16.dp),
)

// Multiple selection. Breaks into rows.
var parts by remember { mutableStateOf(emptySet<Int>()) }
ButtonGroup(
    labels = listOf("Front brake", "Handlebars", "Seat", "Rear wheel", "Bell"),
    selected = parts,
    onClick = { parts = if (it in parts) parts - it else parts + it },
    mode = ButtonGroupMode.Checkbox,
)

// Related actions: nothing stays selected.
val icons = listOf(MaterialSymbols.Rounded.Group_add, MaterialSymbols.Rounded.Calendar_month)
ButtonGroup(
    labels = listOf("Group order", "Schedule"),
    selected = emptySet(),
    onClick = { index -> println("Open $index") },
    mode = ButtonGroupMode.Action,
    leading = { index -> Icon(icons[index], contentDescription = null) },
)
```

When the buttons differ in more than their label, pass `items`:

```kotlin
// A filter bar. Each button opens a menu or sheet, the filters in use are selected.
ButtonGroup(
    items = listOf(
        ButtonGroupItem("All filters", iconOnly = MaterialSymbols.Rounded.Tune),
        ButtonGroupItem("Price", trailing = { Icon(MaterialSymbols.Rounded.Keyboard_arrow_down, contentDescription = null) }),
        ButtonGroupItem("Distance", trailing = { Icon(MaterialSymbols.Rounded.Keyboard_arrow_down, contentDescription = null) }),
        ButtonGroupItem("Open now", enabled = false),
    ),
    selected = setOf(1),
    onClick = { index -> println("Open filter $index") },
    mode = ButtonGroupMode.Action,
    overflow = ButtonGroupOverflow.Scroll,
    contentPadding = PaddingValues(horizontal = 16.dp),
)
```

## Anatomy

A container with 2 or more buttons, 8 apart.

| `ButtonGroupItem` | What it does |
|---|---|
| `label` | Text of the button. Always required: with `iconOnly` only screen readers say it |
| `leading` | Artwork before the label |
| `trailing` | Artwork after the label: a caret for a button that opens a menu, or a [Badge](badge.md) |
| `iconOnly` | An icon in a circle (or a square with `ButtonShape.Rectangular`) in place of the label |
| `enabled` | `false` turns off this button alone |

Not in the library: a badge on the corner of an `iconOnly` button, such as the number of filters in use. For that, build the row from `Button`s and an `IconButton` in a `BadgedBox`, 8 apart, all with the same `size` and `shape`.

## Variants

| Parameter | Choice |
|---|---|
| `mode` | `Radio` (one, the default), `Checkbox` (any number), `Action` (a tap does or opens something; pass `selected` only to mark what is in use, such as a filter) |
| `overflow` | `Cluster` (next line, the default), `Scroll` (sideways) |
| `horizontalAlignment` | `Alignment.Start` or `Alignment.CenterHorizontally`, for `Cluster` |
| `kind` | `Secondary` (the default) or `Outline` |
| `size`, `shape` | one value for the whole group. `Small` and `Rounded` by default, the library's own: every picture of the page shows them, but Base names no default |

| Screen width | Layout |
|---|---|
| 320 to 599 | `Scroll` saves space. Let the row run to the end edge of the screen so that the last button is cut off |
| 600 to 1135 | `Cluster` |
| 1136 and more | `Cluster`, which becomes one row when there is room |

## Rules

- MUST use secondary (or outline) buttons only. MUST NOT group tertiary buttons.
- MUST give all buttons of a group the same height and the same corner radius. A circle fits with pills, a square with rectangles.
- MUST keep the `mode` true to what happens: `Radio` for one choice, `Checkbox` for several.
- MUST leave at least 16 of the next button visible in a scrolling group. Without it nobody knows that there is more.
- SHOULD NOT let a button take more than 3/4 of the width of the container on a phone. The library stops it there and ends the
  label in "...". Base supports cutting the label but asks to avoid it when possible.
- SHOULD use `Scroll` when labels must fit many languages.
- MUST NOT scroll sideways on a wide screen, above all with empty space next to the group. Use `Cluster`.

## Content

- Use short labels that fit without truncation. One very long label hides the next button.
- Truncation is a last resort. People with large text and readers of longer languages lose the message.

## Specs

| Part | Value |
|---|---|
| Space between buttons | 8 |
| Space between rows | 12. With buttons of 36 this keeps touch targets of 48 apart. Base shows `Small` only: 12 for the other sizes is the library's own |
| Margin to the screen edge | 16, inside the scrolling row (`contentPadding`) |
| Button | see [Button](button.md): `Small` is 36 high, side padding 12, artwork 16, `labelSmall` |

| State | Fill | Label |
|---|---|---|
| Enabled | `backgroundSecondary` | `contentPrimary` |
| Selected | `backgroundInversePrimary` | `contentInversePrimary` |
| Enabled, `Outline` | none, border 1 in `borderOpaque` | `contentPrimary` |
| Selected, `Outline` | none, border 2 in `borderSelected` | `contentPrimary` |
| Disabled (`enabled = false` on the group or on one item) | `backgroundStateDisabled` | `contentStateDisabled` |

Each button can have all the states of a normal [Button](button.md).

## Behavior

- A tap selects, filters or starts an action at once. `ButtonGroup` does not remember anything: update `selected` in `onClick`.
- Filters change or reorder the content of the current view. They do not open a new one.
- A group can scroll away with the page, or stay pinned under the header while the content scrolls below it. Give a pinned group an opaque background.

## Accessibility

- `mode` sets the role: radio button, checkbox or button. Selected buttons are read as selected or checked.
- A button with `iconOnly` is read by its `label`. Name what it does: "All filters".
- Screen readers skip badges. Put what they mean in the label.
- Enlarged text makes the buttons wider, and above 130% (the library's own threshold) a label can take a second line. Check that the group still breaks or scrolls and that no label is cut.
