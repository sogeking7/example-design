# List item

One row of a vertical list: artwork, up to three lines of text, and a control or note at the end. It is the most used part
of Base. Code: `ListItem`, `ListItemTrailingText`, `ListItemChevron` in `io.baseui.components`. Base status: current, v1.0.

Source: https://base.uber.com/6d2425e9f/p/96ccc3

## Use it for

- Search results, settings, navigation lists, payment methods, order lines: anything people scan from top to bottom.
- Choosing one or several options, with a radio or checkbox at the end of each row, or as selection rows with an outline.

## Use something else

| Need | Use |
|---|---|
| The title above a group of rows | [SectionHeading](section-heading.md) |
| A row that opens more content in place | [Accordion](accordion.md) |
| A row that people move to another position | [DraggableList](draggable-list.md) |
| A small grid of short choices with artwork | [Tile](tile.md) |
| One object with a picture and its own actions | [Card](card.md) |
| Levels inside levels | [TreeView](tree-view.md) |
| Several values per row, compared by column | [Table](table.md) |

## Code

```kotlin
var weekly by remember { mutableStateOf(false) }

Column {
    // One touch target that opens a list of sub-options.
    ListItem(
        text = "Payment methods",
        description = "Card ending in 2210",
        leading = { Icon(MaterialSymbols.Rounded.Credit_card, contentDescription = null) },
        trailing = { ListItemChevron() },
        divider = true,
        onClick = { },
    )
    // One touch target that toggles the control at the end.
    ListItem(
        text = "Weekly summary",
        description = "Sent every Monday",
        leading = { Icon(MaterialSymbols.Rounded.Mail, contentDescription = null) },
        trailing = { Switch(checked = weekly, onCheckedChange = null) },
        divider = true,
        modifier = Modifier.toggleable(weekly, role = Role.Switch) { weekly = it },
    )
    // Plain row with text at the end. Last row: no divider.
    ListItem(
        text = "Lemon soup",
        description = "Large",
        leading = { Icon(MaterialSymbols.Rounded.Receipt_long, contentDescription = null) },
        trailing = { ListItemTrailingText("$8.40", description = "2 items") },
    )
}
```

Three touch targets. The row opens the contact, each button does its own thing:

```kotlin
ListItem(
    text = "Maya",
    description = "Arrives in 6 min",
    leading = { Avatar("Maya Ortiz", size = AvatarSize.Small, contentDescription = null) },
    trailing = {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            IconButton(MaterialSymbols.Rounded.Call, "Call", onClick = { }, size = ButtonSize.Small)
            IconButton(MaterialSymbols.Rounded.Chat, "Message", onClick = { }, size = ButtonSize.Small)
        }
    },
    onClick = { },
)
```

Selection rows with an outline. `inset` draws it and brings the 16 to the screen edges, `selected` marks the choice:

```kotlin
val plans = listOf("Monthly", "Yearly")
var picked by remember { mutableStateOf("Monthly") }

Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    plans.forEach { plan ->
        ListItem(
            text = plan,
            inset = true,
            selected = plan == picked,
            trailing = { Radio(selected = plan == picked, onClick = null) },
            onClick = { picked = plan },
        )
    }
}
```

For several choices, use a `Checkbox` with `onCheckedChange = null` in place of the radio.

Lines that must not wrap, a value next to a chevron, and a photo that dims when the row is disabled:

```kotlin
// top level
import io.baseui.foundation.dimWhenDisabled

@Composable
fun PlaceRow(photo: Painter, open: Boolean, onClick: () -> Unit) {
    ListItem(
        text = "Riverside Conference and Exhibition Center",
        maxLines = 1,
        description = "14 Harbor Street, second entrance",
        descriptionMaxLines = 2,
        enabled = open,
        leading = { Image(photo, contentDescription = null, Modifier.size(48.dp).clip(BaseRadius.medium).dimWhenDisabled()) },
        trailing = { ListItemTrailingText("3 halls", chevron = true) },
        onClick = onClick,
    )
}
```

The overload with `content` takes your own layout in place of the text lines.

While the rows load, pass `loading = true` with the same texts, artwork and trailing content that will show. The row keeps
its place and draws placeholders where Figma's loading rows have them:

```kotlin
val rows = listOf("Home" to "1455 Market St", "Work" to "500 Howard St")
var loaded by remember { mutableStateOf(false) }

Column {
    rows.forEachIndexed { index, (name, address) ->
        ListItem(
            text = name,
            description = address,
            loading = !loaded,
            leading = { Icon(MaterialSymbols.Rounded.Location_on, contentDescription = null) },
            trailing = { ListItemTrailingText("4 min", description = "1.2 mi") },
            divider = index < rows.lastIndex,
            onClick = { },
        )
    }
}
```

## Anatomy

| Part | Required | What goes in |
|---|---|---|
| Leading artwork | no | icon, [Avatar](avatar.md), status artwork, photo |
| Label | yes | `text` |
| Paragraph | no | `description` |
| Support paragraph | no | `supporting`, the third and last line |
| Trailing content | no | see below |
| Divider | between rows | `divider = true` |

Trailing content is one of: radio, checkbox, switch, stepper, one or two icon buttons, a small secondary text button, a
chevron, up to two lines of text, text plus a chevron, or a badge.

## Rules

Touch targets
- MUST make the whole row the target when there is one action: a tap anywhere activates the chevron, switch, checkbox, radio
  or accordion at the end. MUST NOT make only the control tappable.
- MUST keep every target at least 48 x 48. If it does not fit, use more rows or fewer actions.
- MUST NOT put a button at the end that repeats what the row already says, such as a "Log out" button on a "Log out" row.
- MUST give a second action its own button look: an icon button or small secondary button with the gray fill. A bare icon or
  bare text there says that the whole row does that action.
- MUST NOT give an icon a gray fill when it is only decoration or stands for the whole row. Gray fill means "separate button".
- MUST NOT put targets inside the text. Base supports up to three targets in a row: the row itself and two icon buttons.

Artwork and icons
- MUST use one artwork size for the rows of a page. Mixed sizes break the line on which text and dividers start.
- SHOULD use icons of 16, 24 or 36.
- MUST NOT put many icons next to the labels. One status icon at the end, such as an error icon, is fine: it belongs to the
  row and is not a target of its own. If you need more marks, split the content into more rows.
- MUST NOT put [tags](tag.md) inside a line of text. It breaks truncation, translation and screen readers.

Chevron
- MUST use a chevron only for rows that open a list or menu of sub-options, from which people come back.
- MUST NOT use it to say "tappable", or on a choice that moves a flow forward.
- MUST NOT use a right arrow in its place.

Lists
- MUST draw the divider on all rows but the last one, also on rows without an action, on iOS and Android alike.
- MUST NOT copy the list look of iOS settings, Material or another system.
- SHOULD keep text in `contentPrimary` on `backgroundPrimary`. Other colors are possible but lower the contrast.

## Content

- Each line wraps by default or is cut at the end of one line. Decide for each line.
- The label is the name of the thing. Put details such as size, address or time into the second line.
- Trailing text has at most two lines: a value and a note, such as a price and a count.

## Specs

| | Standard | Compact |
|---|---|---|
| Minimum height | 64 | 48 |
| Padding above and below | 12 | 8 |
| Space between lines, also in the trailing text | 4 | 0 |
| Artwork | small, medium, large, custom | small, medium, large |

Padding: Base's Behavior text says 16 above and below the text, 12 for compact. Its Metrics say 8 for compact, its Metrics
pictures mark 12 and 8, and the Figma file has a two-line row of 68, which is 12. The library follows Metrics and Figma.

The row grows with its content. Text, artwork and trailing content are centered vertically. A trailing text starts level with the
label, also when one of the two has more lines. Only one line with a chevron stays in the middle. When the text is long, SHOULD
align the artwork with the label: `alignArtworkTop = true`.

| Horizontal layout | Value |
|---|---|
| Artwork up to 36 wide | centered in a column of 64, so it lines up with the back button of the header |
| Artwork wider than 36 | 16 on both sides. May shrink to 8 when the picture has empty space of its own |
| No artwork | text starts at 16 |
| Trailing icon, control, chevron, badge, icon button of 36 | centered in a column of 64 |
| Trailing button, switch, tag, anything wide | ends 16 from the edge |
| Trailing text | 16 on both sides |
| Trailing text and chevron | chevron centered in the column of 64, text ends where the column starts |
| Two icon buttons | 36 each, 12 between, the last one centered in the column of 64 |
| Stepper | its last button is centered in the column of 64 |
| Support paragraph | has the full width to itself, also below the trailing text |

The library does all of this by itself. Trailing content gets at most two thirds of the width next to the artwork, so that it never
pushes the text out.

| Part | Type | Color |
|---|---|---|
| Background | | `backgroundPrimary` |
| Label | `labelMedium` | `contentPrimary` |
| Paragraph, support paragraph | `paragraphSmall` | `contentSecondary` |
| Trailing label | `labelMedium` | `contentPrimary` |
| Trailing paragraph | `paragraphSmall` | `contentSecondary` |
| Chevron | 24 | `contentStateDisabled`. This light color is for the chevron only |
| Divider | 1 high | `borderOpaque`, from the start of the text to the end edge of the screen |

- Between two groups of rows: a [divider](divider.md) from edge to edge, not from the text.
- Width on phones: the full screen, with the content 16 from the edges.
- Width from 600: 8 grid columns. From 1136: 6 or 12 columns, or as many as the content needs.
- Selection rows: 16 from both screen edges, corner radius 12, outline 2. They have no divider.

## States

| State | Full-width row | Selection row |
|---|---|---|
| Loading, `loading = true` | [Placeholder](placeholder.md) for artwork and text | placeholder, outline 2 `borderOpaque` |
| Enabled | | outline 2 `borderOpaque` |
| Pressed | 8% black over the row: the system's ripple on Android, a highlight on iOS | same, outline 2 `borderOpaque` |
| Focused | outline 3 `borderAccent` | outline 3 `borderAccent` |
| Active, selected | outline 3 `borderSelected` | outline 3 `borderSelected` |
| Disabled | text `contentStateDisabled`, images at 40% opacity | same, outline 2 `borderStateDisabled` |

- "Active" marks the one row of a set that is being viewed now: `selected = true` without `inset`.

Loading follows Figma's List / Core, State=Loading. All blocks are 16 high with corners of 4:

| Part | Placeholder |
|---|---|
| Artwork | a square of the size of the artwork, in its place: 16, 24 or 36 |
| Label | 80 wide |
| Paragraph and support paragraph | 100 wide, 12 below the block above |
| Trailing label, trailing paragraph | 80 and 64 wide, ending 16 from the edge, level with the lines |
| Chevron, control, button, badge | hidden, as in the website's picture of a loading row |
| Row | 16 above and below the blocks: 76 high with two lines, 64 with one |

- The website's picture of a loading row has one line in a row of 64, as here. The support paragraph and compact rows
  have no loading picture: their blocks follow the same widths, and a compact row keeps the height of its text (the
  library's own).
- The artwork is measured but not drawn, so the row does not move when the content arrives. An avatar also becomes a
  square block, as Figma draws all artwork (the library's own for avatars, which Figma does not show loading).
- A loading row takes no taps and is one element that says "Loading" (the library's own). To name a whole list once,
  put the rows into a [PlaceholderGroup](placeholder.md) with a `label` such as "Loading saved places".
- Selected and disabled: outline 3 `borderStateDisabled`, the library's own. Base draws no row that is both.
- Web only: hover is 4% black.

## Behavior

- A row with a switch, checkbox or radio: pass `null` as the callback of the control. Put `Modifier.toggleable` on the row for a switch
  or checkbox, or use `selected` and `onClick` for a choice.
- `enabled = false` turns off the tap and grays text, icons and avatars. Add `Modifier.dimWhenDisabled()` to a picture of your own,
  and pass `enabled = false` to the control as well.
- In right-to-left layouts the row mirrors, and `ListItemChevron` points the other way.

## Accessibility

- One target is one element. It reads the lines at the start, then the lines at the end: "Lemon soup, Large, $8.40,
  2 items, Button".
- A row whose only action is the button at the end is still one element, and includes the label of the button.
- With two or three targets each target is its own element with its own name: the row, "Call, Button", "Message, Button".
  Say where the row leads, such as "opens contact card", if the text does not.
- A row that toggles reads label, state, role: "Weekly summary, Off, Switch, double-tap to toggle". A checkbox row says
  "Checked" or "Unchecked" on iOS, "Checked" or "Not checked" on Android.
- In a list of options, each row also says whether it is selected and its place, "1 of 3". Use `selected` and put the rows into a
  `Modifier.selectableGroup()`.
- A stepper row: VoiceOver has one adjustable element that people change with a swipe up or down. TalkBack reads the label
  with the value, then the two buttons, and announces the new value after each change.
- TalkBack: a plain row in a list says only "double-tap to activate". The word "Button" is for rows that contain a button. The library
  follows this: rows with `onClick` are buttons for VoiceOver only.
- Artwork next to text with the same meaning MUST have `contentDescription = null`, also an [Avatar](avatar.md). Otherwise VoiceOver reads
  only the description of the artwork and drops the texts of the row.

## Like Telegram's rows

The owner's decision of 2026-12-13, beyond Base, see [The feel of Telegram](../foundations/motion.md#the-feel-of-telegram):

- `swipeAction` swipes the row toward the start to run one action, as a chat in Telegram: mute, archive, delete. It arms
  at 45% of the width with a tick and Telegram's gray circle, and screen readers offer it by its label. Telegram's
  colors: blue, or its red with `destructive = true`. With `leaves = true` the row slides out before the action, as
  archiving; otherwise the action runs on release and the row comes back, as mute. MUST NOT hide the only way to an action in a swipe: keep it in the row's
  screen or menu too.
- `ListItemTrailingText` rolls a changed value in, and `valueLoading` shows a breathing bar while the value loads.
- The press shows at once, also in a scrolling list, and a scroll takes it back. It uses Telegram's list color (black
  at 15/255, white at 13/255 in dark themes) in place of Base's 8% layer, and the action runs 64 after the finger lifts,
  so the press is seen before the screen changes.
- `onLongClick` runs on a long press, with the phone's long-press tick, and no tap follows; screen readers offer it as
  the long-press action. `onDoubleClick` runs on a double tap; a single tap then waits until no second one can come.
- A button or switch inside the row presses only itself, not the row.
- A touch that stops a flinging list only stops it; the row under the finger neither presses nor runs.
- `highlighted = true` flashes the row's press for 700, as Telegram shows a row that a search or a link led to.
- `checked` puts the row in selection, as Telegram's chats after a long press: a round check grows on the corner of the
  leading artwork. Null outside selection.
- A row that is turned off keeps its colors and fades to half, and back, in 300, as Telegram's rows.
- `ListItemMainSwitch` is Telegram's filled main switch row: its new color spreads from the touch in a circle, in 240.
- One finger at a time: while a finger holds a row (or any element of the library), a second finger presses nothing.
