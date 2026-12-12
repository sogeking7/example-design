# Draggable list

A list whose rows people put in another order by dragging. Code: `DraggableList` in `io.baseui.components`. Base status:
current, v1.0.

Source: https://base.uber.com/6d2425e9f/p/3736ac. The row itself is shown on https://base.uber.com/6d2425e9f/p/96ccc3

## Use it for

- Putting the items of a list in order: stops of a route, favorites, priorities.
- Moving items from one section to another.

## Use something else

| Need | Use |
|---|---|
| Rows in a fixed order | [ListItem](list-item.md) |
| Sorting by a rule such as price or date | a [Select](select.md) or [Menu](menu.md) with the sort options |
| Levels inside levels | [TreeView](tree-view.md) |

## Code

```kotlin
var stops by remember { mutableStateOf(listOf("Museum", "Harbor", "Old town")) }

DraggableList(
    items = stops,
    key = { it },
    onMove = { from, to -> stops = stops.toMutableList().apply { add(to, removeAt(from)) } },
    onRemove = { index -> stops = stops.filterIndexed { i, _ -> i != index } },
)
```

With more than one line per row:

```kotlin
val titles = mapOf("a" to "Museum", "b" to "Harbor")
var ids by remember { mutableStateOf(listOf("a", "b")) }

DraggableList(
    items = ids,
    key = { it },
    itemText = { titles.getValue(it) },
    onMove = { from, to -> ids = ids.toMutableList().apply { add(to, removeAt(from)) } },
) { id ->
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(titles.getValue(id), style = BaseTheme.typography.labelMedium, color = BaseTheme.colors.contentPrimary)
        Text("15 min stop", style = BaseTheme.typography.paragraphSmall, color = BaseTheme.colors.contentSecondary)
    }
}
```

With artwork at the start, in the same sizes as in a list item: `leading = { Icon(it.icon, contentDescription = null) }`.

`onMove` is called once, when the row lands. Change your list there, or the row jumps back.

## Anatomy

- The row looks like a [list item](list-item.md): optional artwork (`leading`), a label, optional second line.
- The handle, an icon of two short lines, sits at the end of the row. It is a touch target of its own, at least 48 x 48.
- A cell divider between rows. The library draws it, and leaves it out after the last row.
- `onRemove` adds a remove button, a cross, before the handle. The site does not show one.

## Rules

- MUST show the handle icon of two lines on every row that can move, as all of Base's pictures do (the library's own rule).
- MUST give each item a `key` that stays the same when the order changes. An index does not work.
- SHOULD stay short: the library lays out all rows at once.
- The handle and the row are two targets. If the row also opens something, it is read and tapped on its own.

## Specs

Base gives no numbers of its own for this component; the row follows the [list item](list-item.md). In the library:

| Part | Value |
|---|---|
| Height of a row | at least 64, with 12 above and below the text. Two lines with 4 between them: 68 |
| Space at the start | 16, or artwork up to 36 wide in a column of 64. Larger artwork: 16 on both sides |
| Handle, remove button | centered in a column of 64 at the end; the remove button takes 56 more before it |
| Handle and remove icon | 24, `contentPrimary`, in a touch target of 48 |
| Text of a row without `content` | `labelMedium`, `contentPrimary` |
| Divider | 1 high, `borderOpaque`, from the start of the text to the end edge of the screen |
| Background | `backgroundPrimary` |
| Dragged row | shadow `ShallowBelow`, outline 2 `borderSelected` |

Not in the library: moving an item to another section.

## Behavior

- Only the handle starts a drag, at once, without a long press; a drag anywhere else scrolls the page. This is the library's own:
  Base gives a gesture only for screen readers.
- The row follows the finger up and down. The others make room with Base's curve for things that move in view: accelerate/decelerate,
  500 ms ([Motion](../foundations/motion.md)).
- It takes the place of a neighbor once it covers half of it. The half is the library's own: Base gives no point.
- Letting go, the row snaps to its new place with Base's curve for things that snap into place after a drag: decelerate, 500 ms.
  After a cancelled drag all rows go back the same way.
- When people ask for less motion, each of these movements becomes a crossfade of 100 ms, as Base asks.

## Accessibility

- The handle is an element of its own with the label "Reorder" and the role Button. The library adds the name of the row: "Reorder
  Museum, Button".
- VoiceOver adds Base's hint: "Draggable, double-tap and hold, wait for the sound, then drag to re-arrange." TalkBack says
  "Double-tap and hold to drag and rearrange".
- The row is read apart from the handle: its lines, then "Button" if it opens something.
- In the library the handle also has the actions "Move up" and "Move down", so that nobody has to drag.
- `itemText` names the row in the labels of the handle and the remove button. MUST pass it when the items are not plain text.
- The words come from `BaseStrings` (`reorder`, `reorderHint`, `reorderAction`, `moveUp`, `moveDown`, `remove`): translate them once with
  `BaseTheme(strings = ...)`, or pass `handleLabel`, `removeLabel`, `moveUpLabel` and `moveDownLabel`.
