# Screen readers

How to make a screen work when it is heard, not seen: grouping, names, states, hints, custom actions, announcements, focus, and
the notes to write before building.

Source: https://base.uber.com/6d2425e9f/p/40613e, https://base.uber.com/6d2425e9f/p/29d15f,
https://base.uber.com/6d2425e9f/p/74ace1

Platform details: [TalkBack](talkback.md) on Android, [VoiceOver](voiceover.md) on iOS.

Most examples are the library's own, with made-up names where Base uses Uber's, such as "Choose economy" for "Choose UberX".

## How it works

A screen reader moves from stop to stop. Each stop is a rectangle with data, and is read as one chain:

| Question | VoiceOver | TalkBack | Compose, in `Modifier.semantics { }` |
|---|---|---|---|
| What is it called? | Label | Content description | The text itself, or `contentDescription` |
| How much, which state? | Value | State description | `stateDescription`, `selected`, `toggleableState`, `progressBarRangeInfo` |
| What is it? | Trait | Role | `role`, `heading()` |
| What happens? | Hint | Action | The label of the click: `onClickLabel` in `clickable`, or `onClick(label) { }` |

Order in which it is spoken:

- VoiceOver: label, value, trait, hint. "Gift wrap, On, Button"
- TalkBack: state, name, role, action. "On, Gift wrap, Switch, Double-tap to toggle"

The components of the library fill in this data. Write `semantics` only for what you build yourself. The words they speak by
themselves, such as "Close", "Loading" and "Expanded", are in `BaseStrings`. Translate them once, see
[Global writing](../content/global-writing.md#default-strings-of-the-library).

## Groups

- MUST group what belongs together and leads to the same place: one stop, not one for each text and picture.
- MUST group a button with its text when only the two together make sense. Otherwise the button of one card can be heard as a part
  of the next one.
- MUST keep the reading order the same as the visual order. Readers go from the start edge to the end edge, then down.

| Need | Code |
|---|---|
| Read several texts as one stop | `Modifier.semantics(mergeDescendants = true) { }` |
| Same, and it can be tapped | `clickable`, `toggleable` and `selectable` merge by themselves |
| Read another text instead of the children | `Modifier.clearAndSetSemantics { contentDescription = "…" }` |
| Keep a column together before the next one | `isTraversalGroup = true` on its container |
| Change the order in a group | `traversalIndex = 1f`. Lower values come first, the default is 0. Rarely needed |

`ListItem`, `Tile`, `Button`, `Checkbox`, `Radio` and `Switch` are one stop already. A `Card` is one stop only with `onClick`.

- MUST NOT put a `contentDescription` on a part of a merged group. On iOS VoiceOver then reads only the description and skips all
  text of the group. Give decorative pictures `null`, and put the meaning into the text. `Icon` and `Avatar` are safe, see
  [Alternative text](alternative-text.md#pictures-inside-a-row).

```kotlin
// One stop: "Oak Street Garage, 3 min walk, $4/hr, Button".
ListItem(
    text = "Oak Street Garage",
    description = "3 min walk",
    trailing = { ListItemTrailingText("$4/hr") },
    onClick = { },
)

// Your own layout: 1 stop instead of 2.
Row(Modifier.semantics(mergeDescendants = true) { }, Arrangement.spacedBy(8.dp)) {
    Icon(MaterialSymbols.Rounded.Schedule, contentDescription = null)
    Text("Open until 9 PM")
}
```

## Hide

- MUST hide what is decoration or repeats a visible text. Each extra stop costs time.
- MUST pass `contentDescription = null` to an `Icon` or `Image` next to a text that says the same.
- MAY hide anything else with `Modifier.semantics { hideFromAccessibility() }` or `clearAndSetSemantics { }`.
- MUST NOT hide something that can only be reached there.
- MUST NOT use `Modifier.alpha(0f)` on a text that still counts, such as the label under a spinner (the library's own rule).
  Compose hides transparent text from TalkBack, so the button loses its name. Skip the drawing instead:
  `Modifier.drawWithContent { if (shown) drawContent() }`.
- MUST hide the screen behind a modal. The modal components of the library do this.

## Names

- MUST name everything that can be used, above all icon buttons.
- MUST use sentence case. It also gives the right intonation.
- MUST NOT end with a period. Only whole sentences inside a longer text have periods.
- SHOULD be short, best one word: "Delete", not "Delete the current item". A longer, playful name MAY make the experience fun
  where it fits.
- MUST NOT contain the role: "Choose economy", not "Choose economy button". The role is spoken anyway.
- MUST NOT repeat the context. Under the heading "Filters" the choices are "All", "Unread", "Archived", not "All messages",
  "Unread messages".
- MUST change when the screen changes. If a button orders the chosen size, its name has the new size.
- MUST say the same as the visible text. If the spoken name needs more words than the screen shows, improve the visible text.
- MUST be translated, like all spoken strings.

## Values and states

- MUST give a state with words if it is more than a picture: "Saved" or "Not saved", "Expanded" or "Collapsed".
- MUST say a state once. TalkBack reads a row with everything in it, so a row and a radio button inside it would both say "Selected".
  In a `ListItem` or `Tile` with `selected`, a `Radio`, `Checkbox` or `Switch` without a callback stays silent by itself.
- MUST put the state into the state, not into the name. After a change only the new state is read, not everything again.
- MUST NOT set `stateDescription` on an edit field (the library's own rule). In Compose VoiceOver then reads it instead of the
  typed text.
- Progress: name "Loading", value "25% complete". `ProgressBar` and `ProgressCircle` say this themselves. Announce when it is
  finished.

```kotlin
// top level
@Composable
fun SaveButton(saved: Boolean, onSavedChange: (Boolean) -> Unit) {
    IconButton(
        icon = if (saved) MaterialSymbols.RoundedFilled.Bookmark else MaterialSymbols.Rounded.Bookmark,
        contentDescription = "Bookmark", // the name never changes
        onClick = { onSavedChange(!saved) },
        modifier = Modifier.semantics { stateDescription = if (saved) "Saved" else "Not saved" },
    )
}

@Composable
fun PhotoUpload(progress: Float) {
    // "Sending your photo, 25% complete". Without a label the name is "Loading".
    ProgressBar(progress = progress, label = "Sending your photo")
}
```

## Hints

- MUST NOT hold anything essential. Many people turn hints off.
- MUST leave the hint out when name and role are clear. This is the normal case.
- MUST NOT repeat the name, and MUST NOT explain how to use a standard control.
- MUST NOT name a gesture. With a screen reader gestures are different. "Scroll up to see the full list", not "Swipe up".
- VoiceOver: start with a verb that says what happens, not with a command. "Opens the map", "Plays the song".
- TalkBack: the label completes "Double-tap to …": "open the map".

The two forms differ, but Compose has one string for both. Choose a text that works in both, such as "change the address", or pass
a different string on each platform.

## Custom actions

Extra commands on one stop. Use them:

1. For gestures that a screen reader takes over: swipe a row to delete, long press, drag.
2. For the same buttons repeated on every row of a list. Hide the buttons, put their actions on the row.

VoiceOver says "Actions available"; people swipe up or down to pick one and double-tap. TalkBack says so when there are more than
two actions; people tap with three fingers and find them under "Actions".

```kotlin
// top level
@Composable
fun MessageRow(sender: String, preview: String, onOpen: () -> Unit, onArchive: () -> Unit, onDelete: () -> Unit) {
    ListItem(
        text = sender,
        description = preview,
        onClick = onOpen,
        modifier = Modifier.semantics {
            customActions = listOf(
                CustomAccessibilityAction("Archive") { onArchive(); true },
                CustomAccessibilityAction("Delete") { onDelete(); true },
            )
        },
    )
}
```

## Announcements

- SHOULD announce what changes without a tap: notifications, alerts, toasts, snackbars, a new message, a courier who arrives, a new
  walking direction.
- MUST set it on an element that stays on the screen and changes its text: `liveRegion = LiveRegionMode.Polite`.
- SHOULD NOT have more than one such element on a screen.
- `LiveRegionMode.Assertive` interrupts. Only for danger or errors that cannot wait (the library's own rule, after Base's advice to
  keep interruptions for critical warnings).

[Banner](../components/banner.md), [System banner](../components/system-banner.md), [Snackbar](../components/snackbar.md),
[Toast](../components/toast.md), [Tooltip](../components/tooltip.md), a [timed button](../components/timed-button.md) and field errors are announced by the
library on both systems. Do not announce them again.

```kotlin
// top level
@Composable
fun OrderStatus(status: String) {
    // Title of the screen, and spoken again when the status changes.
    Heading(status, Modifier.semantics { liveRegion = LiveRegionMode.Polite })
}
```

Compose 1.11 does not announce a `liveRegion` on iOS. For your own parts, MUST add an announcement of the system there. Declare
`expect fun announce(text: String)` in `commonMain`, leave it empty on Android, and call it in a `LaunchedEffect(status)`:

```kotlin no-check
// iosMain
import platform.UIKit.UIAccessibilityAnnouncementNotification
import platform.UIKit.UIAccessibilityPostNotification

actual fun announce(text: String) {
    UIAccessibilityPostNotification(UIAccessibilityAnnouncementNotification, text)
}
```

## Focus

Leave it alone in most cases. Change it only here:

| Change the focus | Do not change it |
|---|---|
| After a tap on a tab that replaces most of the screen | When people go to a new screen. The system does it |
| After a modal or message closes: back to the element that opened it, at the same scroll position | |
| After an accordion opens: to the new content | |

`FocusRequester` moves the focus, and both screen readers follow it. The target needs `Modifier.focusable()`: after a touch, an element
that is only clickable cannot take the focus. Check on a phone that closing a modal brings people back to the element that opened it.
Keep the list state outside the modal, so that the scroll position survives.

```kotlin
// top level
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester

@Composable
fun BookingsScreen() {
    val title = remember { FocusRequester() }
    var view by remember { mutableIntStateOf(0) }
    Column(Modifier.padding(16.dp), Arrangement.spacedBy(16.dp)) {
        SegmentedControl(
            labels = listOf("Upcoming", "Past"),
            selected = view,
            onSelect = {
                view = it
                title.requestFocus() // most of the screen changes
            },
        )
        Heading(
            text = if (view == 0) "Upcoming bookings" else "Past bookings",
            modifier = Modifier.focusRequester(title).focusable(),
        )
    }
}
```

## Escape

- MUST make the escape gesture close everything that opens on top, and go back to where the person was. VoiceOver: a Z with two
  fingers. TalkBack: swipe down, then left, which is the back action.
- `Dialog`, `Sheet`, `FullScreenModal`, `Drawer`, `Popover` and `Menu` call `onDismissRequest` for it. MUST handle it. If closing
  loses data, ask there.

## Numbers and codes

Short forms are made for the eye. Give them a spoken form when they are unclear:

| On screen | Spoken |
|---|---|
| A code such as B7K29 | Characters with commas: "B, 7, K, 2, 9" |
| •••• 4821 | "Visa ending in 4821" |
| 04/27 | "April 2027". The library's own example |
| 35 min | "35 minutes" |
| A red "Expired" icon next to a card | "Visa ending in 4821, expired card" |

```kotlin
// top level
@Composable
fun LockerCode(code: String) {
    Text(code, Modifier.semantics { contentDescription = code.toList().joinToString(", ") })
}
```

## Write it down before building

Add these notes to the design, next to the picture of the screen, and talk them through with the people who build it.

1. Draw a frame around each group.
2. Number the frames in the order in which they are read.
3. For each number write the attributes. Use "n/a" for none.
4. Add where needed: custom actions, announcements, where the focus goes, states.

| Attribute | VoiceOver | TalkBack |
|---|---|---|
| Name | Remove towel | Remove towel |
| Value or state | n/a | n/a |
| Trait or role | Button | Button |
| Hint or action | n/a | Double-tap to activate (Android default) |

Patterns for common elements:

| Element | Name | Value or state | More |
|---|---|---|---|
| Title of a screen, sheet or section | Its text | | Heading. If it shows a status: announce changes |
| Handle of a sheet | "Sheet height controller" | "Full screen", "Half screen", "Minimized" | Custom actions to expand and collapse. Built into `Sheet` |
| Text field | The visible label and the hint, as part of the field, not as another stop | The typed text | The placeholder is read while the field is empty |
| Dropdown field | The visible label: "Country" | The choice: "Kenya" | Opens a list |
| Slider, stepper, star rating, wheel | What it sets: "Passengers" | The value: "2" | Swipe up or down, or the volume keys, change it |
| List of choices | The text of each row | "Selected" on one | |
| Disabled button | Its text | VoiceOver: "Dimmed", TalkBack: "Disabled" | Make clear what is missing |
| Button that changes with the choice | Updated text | | |
| Modal | | | Order: close button, title, content, main button. Escape closes it |

The components of the library follow these patterns.
