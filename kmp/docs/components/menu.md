# Menu

A temporary surface with a list of actions, places to go or settings. Code: `Menu` with `Item`, `Header`, `Paragraph`, `Divider`
and `DraggableItems` in `io.baseui.components`. Base status: current, v1.0.

Source: https://base.uber.com/6d2425e9f/p/2313a4-menu. Sizes, the half-checked checkbox, the switch and the grabber come from the
frame "Menu" of the [Figma file](../coverage.md#figma-file), where the site shows only the large menu.

## Use it for

- Actions for one thing: edit, share, delete.
- A list of places to go.
- Features and settings in levels, with sub-menus.

## Use something else

| Need | Use |
|---|---|
| Picking a value in a form | [Select](select.md) |
| Options that people compare, or with much text | [Sheet](sheet.md) with [list items](list-item.md) |
| A few actions that must be visible | [Buttons](button.md) or a [ButtonGroup](button-group.md) |
| The main areas of an app | [BottomNavigation](bottom-navigation.md) |
| A short explanation next to an element | [Popover](popover.md) |

## Code

```kotlin
var open by remember { mutableStateOf(false) }

Menu(
    expanded = open,
    onDismissRequest = { open = false },
    anchor = { IconButton(MaterialSymbols.Rounded.More_horiz, "More options", onClick = { open = true }) },
) {
    Item("Edit", onClick = { }, leading = { Icon(MaterialSymbols.Rounded.Edit, contentDescription = null) })
    Item("Share", onClick = { }, leading = { Icon(MaterialSymbols.Rounded.Share, contentDescription = null) })
    Divider()
    Item("Delete", onClick = { }, destructive = true, leading = { Icon(MaterialSymbols.Rounded.Delete, contentDescription = null) })
}
```

A long list: a search field stays on top while the options scroll below it.

```kotlin
var open by remember { mutableStateOf(false) }
var query by remember { mutableStateOf("") }
val cities = listOf("Almaty", "Berlin", "Lisbon", "Nairobi", "Osaka", "Quito", "Toronto")
val shown = cities.filter { it.contains(query.trim(), ignoreCase = true) }

Menu(
    expanded = open,
    onDismissRequest = { open = false; query = "" },
    anchor = { Button("Change city", { open = true }, kind = ButtonKind.Secondary) },
    header = { SearchField(query, { query = it }, placeholder = "Search cities", size = FieldSize.Large) },
) {
    shown.forEach { city -> Item(city, onClick = { }) }
    if (shown.isEmpty()) NoResults("No city with this name")
}
```

Several choices at once, and a sub-menu:

```kotlin
var open by remember { mutableStateOf(false) }
var level by remember { mutableStateOf("main") }
var filters by remember { mutableStateOf(setOf("Wi-Fi")) }

Menu(
    expanded = open,
    onDismissRequest = { open = false; level = "main" },
    anchor = { Button("Filters", { open = true }, kind = ButtonKind.Secondary) },
) {
    if (level == "main") {
        Header("Show cars with")
        listOf("Wi-Fi", "Child seat").forEach { name ->
            val on = name in filters
            // Shows the checkbox, tells screen readers about it and keeps the menu open.
            Item(name, onClick = { filters = if (on) filters - name else filters + name }, checked = on)
        }
        Divider()
        Item("Price", onClick = { level = "price" }, trailingText = "Any", submenu = true)
    } else {
        Item("Back", onClick = { level = "main" }, leading = { Icon(MaterialSymbols.Rounded.Arrow_back, null) }, keepOpen = true)
        Item("Any", onClick = { }, selected = true)
        Item("Low", onClick = { })
    }
}
```

A smaller menu: `size` sets the options, headers, paragraphs and dividers. Give a search field in `header` the same size.

```kotlin
var open by remember { mutableStateOf(false) }
var query by remember { mutableStateOf("") }

Menu(
    expanded = open,
    onDismissRequest = { open = false },
    anchor = { Button("Pickup", { open = true }, kind = ButtonKind.Secondary, size = ButtonSize.Small) },
    header = { SearchField(query, { query = it }, placeholder = "Search places", size = FieldSize.Small) },
    size = FieldSize.Small,
) {
    Header("Saved places")
    Item("Home", onClick = { }, leading = { Icon(MaterialSymbols.Rounded.Home, null) })
    Item("Work", onClick = { }, leading = { Icon(MaterialSymbols.Rounded.Work, null) })
}
```

A checkbox for a group, half checked while only some of its options are, and switches for settings that change at once:

```kotlin
var open by remember { mutableStateOf(false) }
val extras = listOf("Wi-Fi", "Phone charger")
var picked by remember { mutableStateOf(setOf("Wi-Fi")) }
var traffic by remember { mutableStateOf(true) }

Menu(
    expanded = open,
    onDismissRequest = { open = false },
    anchor = { Button("Options", { open = true }, kind = ButtonKind.Secondary) },
) {
    Item(
        "All extras",
        onClick = { picked = if (picked.size == extras.size) emptySet() else extras.toSet() },
        checked = picked.size == extras.size,
        indeterminate = picked.isNotEmpty() && picked.size < extras.size,
    )
    extras.forEach { name ->
        Item(name, onClick = { picked = if (name in picked) picked - name else picked + name }, checked = name in picked)
    }
    Divider()
    Item("Show traffic", onClick = { traffic = !traffic }, checked = traffic, switch = true)
}
```

Options that people put in order with a grabber. `onMove` gets the old and new index, as in a [DraggableList](draggable-list.md):

```kotlin
var open by remember { mutableStateOf(false) }
var layers by remember { mutableStateOf(listOf("Traffic", "Transit", "Bike lanes")) }
var shown by remember { mutableStateOf(setOf("Traffic")) }

Menu(
    expanded = open,
    onDismissRequest = { open = false },
    anchor = { Button("Map layers", { open = true }, kind = ButtonKind.Secondary) },
) {
    DraggableItems(
        items = layers,
        onMove = { from, to -> layers = layers.toMutableList().apply { add(to, removeAt(from)) } },
        key = { it },
    ) { layer ->
        Item(layer, onClick = { shown = if (layer in shown) shown - layer else shown + layer }, checked = layer in shown, switch = true)
    }
}
```

## Variants

| Item | Code | Use |
|---|---|---|
| Standard | `Item` | One option. Optional: icon at the start (`leading`), text and icon at the end (`trailingText`, `trailing`) |
| Standard, picked | `Item(selected = true)` | The current choice of a group in which one can be picked |
| Standard with checkbox | `Item(checked = ...)` | An option of a group in which several can be picked. The menu stays open (the library's own) |
| Checkbox, indeterminate | `Item(checked = false, indeterminate = true)` | An option that checks a group of options, while only some of them are checked |
| Switch | `Item(checked = ..., switch = true)` | A setting that takes effect at once. The switch sits at the end in place of the checkbox. The menu stays open (the library's own) |
| Chevron | `Item(submenu = true)` | Opens a sub-menu. Same options as standard. The menu stays open (the library's own) |
| Grabber | `Item` in `DraggableItems` | Options that people put in order. A grabber at the start, then the options of a standard item, often with a switch |
| Header | `Header` | Names the group below it. No action |
| Paragraph | `Paragraph` | Explains the options. No action |
| Divider | `Divider` | Separates groups. Decoration only |
| Search | `header = { SearchField(...) }` | Filters a long menu |

| Size | Code | Options |
|---|---|---|
| Small | `Menu(size = FieldSize.Small)` | `paragraphSmall`, icons 16 |
| Medium | `Menu(size = FieldSize.Medium)` | `paragraphMedium`, icons 20 |
| Large | `Menu(size = FieldSize.Large)`, the default | `paragraphLarge`, icons 24 |

Pick the size of the anchor or field next to it. A [Select](select.md) gives its list the size of its field.

`Menu` itself: `side` picks where it opens, below by default. `Item` can also have a `description` as a second line, `destructive` for an
action that deletes, and `enabled = false`. `keepOpen` changes whether a tap closes the menu.

## Rules

- MUST be temporary: it opens on a tap and closes after a choice.
- MUST keep headers, paragraphs and dividers without any action.
- SHOULD group options with headers or dividers when there are several kinds, and add a search field when the list is very long.
- SHOULD show a checkbox on each option when several can be picked: Base says an option can have one. `checked` does it and keeps the menu open, which is the
  library's own: Base does not say whether the menu stays open.
- MUST use the chevron only for options that open another level.
- SHOULD use a switch for a setting that changes at once, a checkbox for choices that the menu collects. Base names both
  controls; this split is the one of [Switch](switch.md) and [Checkbox](checkbox.md).
- SHOULD give the grabber only to options whose order matters, all of them in one `DraggableItems`.
- SHOULD keep option names to one line. They wrap when they are too long.

## Specs

Container:

| Part | Value |
|---|---|
| Corner radius | 12 |
| Space above the first and below the last option | none |
| Shadow | shallow, below |
| Background | `backgroundPrimary`; in dark mode the elevated one |
| Scroll indicator | visible when the list is longer than the container. A bar 4 wide, 4 from the end edge, as Base draws it. `contentStateDisabled`, at least 24 long, 8 from the top and bottom: the library's own. Base draws it AFAFAF and names no token |
| Width in the library | 200 to 320, as wide as the longest option |
| Height of the options in the library | up to 336, then they scroll |
| Distance to the anchor in the library | 8, and at least 16 to the edge of the screen |

Items, large (the site, and the Figma file for the parts it does not show):

| Part | Value |
|---|---|
| Option, height | 56 at least: 14 above and below the text, 16 above and below an icon or avatar. Two lines of text: 84 |
| Option, padding at the start and end | 16 |
| Option, between icon, text and end | 16 |
| Icon | 24, checkbox 24 |
| Option text | `paragraphLarge`, `contentPrimary` |
| Text at the end | `paragraphLarge`, `contentTertiary` |
| Header | 52 high, `labelLarge`, `contentTertiary` |
| Paragraph | `paragraphMedium`, `contentTertiary`, 16 at the start and below, 40 at the end |
| Divider | 1 line from edge to edge, in a row of 32 |
| Search | field with fully round ends, 56 high, 16 around it |
| `NoResults` | title `headingXSmall`, 12, text `paragraphMedium`, both in the middle in `contentPrimary`, 36 around them |

Pass icons without a size and a color, so that they follow the option. A second line is `paragraphSmall`, `contentSecondary`,
the library's own: Base shows no option with a second line.

Sizes, from the Figma file. The padding of 16 at the sides and between the parts stays in every size.

| Part | Small | Medium | Large |
|---|---|---|---|
| Option, height | 36 in Figma, 48 in the library to touch | 48 | 56 |
| Option text, above and below it | `paragraphSmall`, 8 | `paragraphMedium`, 12 | `paragraphLarge`, 14 |
| Icon, chevron, grabber, checkbox | 16 | 20 | 24 |
| Switch | in a box of 36: track 25.5 x 10.5, knob 15 | in a box of 48: track 34 x 14, knob 20 | in a box of 56: track 39.7 x 16.3, knob 23.3 |
| Header | 36 high, `labelSmall` | 44 high, `labelMedium` | 52 high, `labelLarge` |
| Paragraph | `paragraphXSmall`, 10 below | `paragraphSmall`, 12 below | `paragraphMedium`, 16 below |
| Divider row | 20 | 24 | 32 |
| Search field | 36 high | 48 high | 56 high |
| `NoResults` | the same in every size, as in Figma | | |

- Figma's small header has a text box of 20 with 8 above and below; the library uses `labelSmall`, 16 high, with 10, the same 36.
  Its paragraphs have lines of 20, 20 and 24 and 40 at the end; `paragraphXSmall` and `paragraphSmall` for the two smaller ones
  are the library's picks.
- The checkbox is the library's [Checkbox](checkbox.md) drawn at 16, 20 or 24, as wide as Figma's control. The same is true in the
  lists of a [Select](select.md) of that size.
- Figma draws the thin switch of Android. The library keeps the switch of each platform: the thin one scaled as above, the wide
  one of iOS scaled to the same boxes (33 x 21, 45 x 27, 52 x 32), the library's own.
- Grabber: the icon `Drag_handle` in `contentPrimary`, the first part of the option, as in Figma. It takes the 16 at the start too,
  so that it is easier to hold.
- The second line of an option stays `paragraphSmall` in every size, the library's own.

## States

| State | Look |
|---|---|
| Enabled | `contentPrimary` on the surface |
| Focused | outline 3 in `borderAccent`, for a keyboard or voice control |
| Active, the picked option | outline 3 in `borderSelected` inside its edge, square, and a filled checkbox where there is one. At the top or bottom of a popup menu the outline takes the 12 of its corners, so that they do not cut it. Only in a `Menu`: the lists of a [Select](select.md), of the page select of [Pagination](pagination.md) and of the countries of `PhoneNumberField` fill the picked option gray, as Base's pagination picture shows |
| Disabled | text and icons `contentStateDisabled` |
| Search field | the states of a [text field](text-field.md) |
| Checkbox | unchecked: an outline; checked: filled with a check; indeterminate: filled with a dash. As a [Checkbox](checkbox.md) |
| Dragged | the option follows the finger above the others, with the shadow and the 2 outline in `borderSelected` of a dragged row of a [DraggableList](draggable-list.md), the library's own |

- Pressed: black 8% on the option.
- Web only: hover puts black 4% on an option.

## Behavior

- Closes on a tap on an option, on a tap outside and on the back gesture. `onDismissRequest` MUST set `expanded` to false.
- Options with `submenu`, `checked` or `keepOpen` do not close it, the library's own. Base names sub-menus and several picks, but
  not what happens to the menu.
- Opens on the other side when there is no room. Its start edge lines up with the start edge of the anchor, also in right-to-left
  layouts. Both are the library's own: Base gives no placement for menus.
- `indeterminate` only changes the look and what screen readers say. A tap calls `onClick`, which decides what the group becomes.
- A drag starts on the grabber. The option changes place with a neighbor once it covers half of it, and `onMove` follows at once;
  the other options move without animation. When let go, it glides into its place over 500 ms with Base's Quintic EaseOut, as a
  row of a DraggableList; with reduced motion it jumps there. Base says that options can be put in order, the rest is the
  library's own. A drag does not scroll the menu.
- Fades in over 200 ms and out over 100 ms.

## Accessibility

- The site has no screen reader spec for this component. The library does this:
- Each option is one element and a button: name, second line and text at the end are read together. `selected = true` is read as
  "Selected". A header is read as a heading.
- An option with `checked` is read as a checkbox: "Checked" or "Unchecked" on iOS, "Checked" or "Not checked" on Android. Use it in place of a `Checkbox` in `leading`.
  With `indeterminate`: "Mixed" on iOS, "Partially checked" on Android. With `switch`, it is read as a switch, "On" or "Off".
- An option in `DraggableItems` has the actions "Move up" and "Move down" (`moveUpLabel`, `moveDownLabel`), the first one not on
  the first option and the second not on the last. The grabber is not an element of its own.
- The anchor MUST have a name that says what the menu holds: "More options", "Filters".
- Icons next to a name MUST have `contentDescription = null`.
