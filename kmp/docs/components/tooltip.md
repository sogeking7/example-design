# Tooltip

A short hint with a pointer, next to one element. Code: `Tooltip` in `io.baseui.components`, `PopupSide` in
`io.baseui.foundation`. Base status: current, v1.0.

Source: https://base.uber.com/6d2425e9f/p/63fdd3

## Use it for

- A gentle pointer to something new, such as a new option.
- Teaching an unusual interaction or a useful function, such as press and hold.
- Extra information about an element, when the person asks for it.

## Use something else

| Need | Use |
|---|---|
| First-time introduction, several steps, a picture or a heading | [Popover](popover.md) |
| Feedback or a status | [Snackbar](snackbar.md) or [Toast](toast.md) |
| An error, a legal text or anything people must not miss | text on the screen, [Banner](banner.md) or [Dialog](dialog.md) |
| The name of an icon button | a [Button](button.md) with a label. Tooltips for that are web only |
| The rest of a truncated text | a "Learn more" button that opens a [Sheet](sheet.md). Tooltips for that are web only |
| Information that people need all the time | text on the screen |

## Code

```kotlin
// Unprompted: appears by itself, closes after 5 seconds.
var hint by remember { mutableStateOf(true) }

Tooltip("Compare prices for the next 24 hours", visible = hint, onDismissRequest = { hint = false }) {
    IconButton(MaterialSymbols.Rounded.Calendar_today, "Choose a time", onClick = { hint = false })
}
```

```kotlin
import io.baseui.foundation.PopupSide

// Prompted: the person opens it. It stays until the X or a second tap on the element closes it.
var open by remember { mutableStateOf(false) }

Tooltip(
    text = "Covers the driver's wait after the first 2 minutes",
    visible = open,
    onDismissRequest = { open = false },
    side = PopupSide.Bottom,
    durationMillis = null,
    closeLabel = "Close",
) {
    IconButton(MaterialSymbols.Rounded.Info, "About the waiting fee", onClick = { open = !open }, kind = ButtonKind.Tertiary)
}
```

```kotlin
// Unprompted, with a way to a related place.
var tip by remember { mutableStateOf(true) }

Tooltip(
    text = "Your friends can see where you are",
    visible = tip,
    onDismissRequest = { tip = false },
    actionIcon = MaterialSymbols.Rounded.Chevron_right,
    actionLabel = "Open sharing settings",
    onAction = { tip = false },
) {
    Button("Share trip", {}, kind = ButtonKind.Secondary)
}
```

- A tap on the tooltip closes it. With a button only the button reacts.
- A tap outside does not close it: it goes to the screen behind. So let the element toggle a prompted tooltip, as above.
- `closeLabel` adds the X. Pass it for every prompted tooltip.
- `durationMillis` is the time in milliseconds, 5000 by default, also with the X or the chevron: Base keeps the timeout for
  unprompted tooltips with a close button. `null` turns the timer off. Pass it for every prompted tooltip.
- `actionIcon` takes the place of the X. `onAction` does not close the tooltip by itself.

## Anatomy

Container, pointer and text. One optional icon button at the end.

## Variants

| Variant | Shown by | Closed by |
|---|---|---|
| Unprompted | The app, once, at a useful moment | Time, at least 5 s and at most 7 s; the X; a tap on the tooltip |
| Prompted | A tap on the element | The X, or another tap on the element |

| Button | Use |
|---|---|
| None, default | Most hints |
| X, `closeLabel` | The tooltip covers something |
| Chevron, `actionIcon` and `actionLabel` | Opens a related place from an unprompted tooltip |

Sides: `PopupSide.Top` (default), `Bottom`, `Start`, `End`.

## Rules

- MUST NOT appear while someone is driving.
- MUST show one tooltip at a time. Check what else the screen shows. A second one waits until the first is gone.
- MUST NOT hold critical information, errors or legal text. An unprompted tooltip cannot be opened again.
- MUST NOT block a task. People have to be able to go on, and to close the tooltip before its time is over.
- MUST NOT show the same unprompted tooltip each time the app opens. Remember that it was shown.
- MUST have at most one button, an icon in tertiary style. MUST NOT use a text button, or a check mark instead of the X.
- MUST sit 4 from its element, centered on it, and inside the screen. MUST NOT be rotated or placed freely.
- MUST NOT explain the obvious, such as how to scroll or tap a button.
- SHOULD be used rarely and SHOULD NOT feel like advertising.
- SHOULD use a semantic color that flips in the dark theme, if the background is ever changed (`color`), with text and icon
  that stay readable (`contentColor`).

## Content

- 1 or 2 lines, 3 at most in longer languages. Do not truncate.
- Phrases or short sentences with simple verbs.
- Say what people gain or need to notice, not the name of the element: "New invoice", not "Billing".
- One sentence: no period at the end. Several sentences: a period after each. Never "?" or "!".
- Links, underlines and other text styles are possible on the site. Use them with care. Not in the library.

| Element | Do | Don't |
|---|---|---|
| Account icon | Switch to your work profile here | Account |
| Pickup address | You are 400 m away | Pickup address |

## Specs

| Part | Value |
|---|---|
| Width | at most half of the screen without its margins, about 10 letters "m". Library: that limit never drops below 160 |
| Padding | 16 |
| Corners | 8 |
| Pointer | 16 wide, 8 high, measured from Base's pictures, which give no number. Its tip is 4 from the element. It stays at least 16 from a corner of the tooltip (the library's own) |
| Distance to the screen edges | at least 16 |
| Text | `labelSmall`, `contentInversePrimary` |
| Background | `backgroundInverseSecondary` (#282828, dark theme #ABABAB) |
| Shadow | `BaseElevation.DeepBelow` |
| Button | touch area 48 x 48 at the end, icon 16 in `contentInversePrimary`, pressed circle 36 |

Base's spec picture labels the background `backgroundInversePrimary` but draws #282828 (`backgroundInverseSecondary`), and a
note below it names `InverseBackgroundTeriary`. The Figma file uses `backgroundInverseSecondary`, so the library does too.

The pointer may sit at the start, center or end of the edge, or beside the element at the top, middle or bottom. The library
points it at the center of the element.

Web only: at most 20 letters "m" or half of the content grid.

## Behavior

- The library moves the tooltip to the opposite side when there is no room, and away from the screen edges.
- A tap anywhere on an unprompted tooltip closes it, also when it has an X. In the library only the X does when there is one.
- The screen behind stays usable the whole time.
- The time starts when the tooltip appears. Give longer text up to 7 seconds: `durationMillis = 7000`.
  It stays longer for people who asked Android for more time.
- Web only: prompted tooltips open on hover and close when the pointer leaves, without a button. Esc closes them too.

## Accessibility

- Text that differs from the label of the element: the tooltip is an element of its own, read after the element as a button:
  "You are 400 m away, Button, double tap to dismiss". The library does this when the tooltip has no button of its own.
- Text that is the same as the label, and no button in the tooltip: it is not read a second time. Pass `spoken = false`.
- The library announces the text when the tooltip appears, unless `spoken` is false.
- 5 to 7 seconds is short with a screen reader or large text. Never put something there that is not found elsewhere.
