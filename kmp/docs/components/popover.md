# Popover

A small box with a pointer that explains one element on the screen and stays until it is dismissed. Code: `Popover` in
`io.baseui.components`, `PopupSide` in `io.baseui.foundation`. Base status: v1.0.

Source: https://base.uber.com/6d2425e9f/p/752768

## Use it for

- Instructional: how to use a feature, a guided tour of a screen, a tutorial. Asks for attention first, so it is modal. May
  open by itself after an event, such as a finished sign-up.
- Informational: what something is, details about one element. Opens when the person taps the element. Not modal.

## Use something else

| Need | Use |
|---|---|
| One short hint without an action, or a message that closes by itself | [Tooltip](tooltip.md) |
| Feedback after an action | [Snackbar](snackbar.md) |
| An error | [Dialog](dialog.md), [Banner](banner.md) or an error text at the field |
| Long content, a form, or several actions | [Dialog](dialog.md) or [Sheet](sheet.md) |
| A list of actions or options | [Menu](menu.md) |

Choose a popover over a tooltip when the message is modal, has several steps or has a simple picture.

## Code

```kotlin
var open by remember { mutableStateOf(false) }

Popover(
    title = "Why this price?",
    description = "Demand is high around the stadium until 10 PM.",
    visible = open,
    onDismissRequest = { open = false },
    primaryText = "Got it",
    onPrimaryClick = { open = false },
) {
    IconButton(BaseIcons.Outlined.Info, "About this price", onClick = { open = true }, kind = ButtonKind.Tertiary)
}
```

A tour shows one popover after the other, each on its own element of the same screen. `progressText` makes it modal:

```kotlin
import io.baseui.foundation.PopupSide

var step by remember { mutableStateOf<Int?>(0) }

Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
    Popover(
        title = "Share your trip",
        description = "Friends see where you are until you arrive.",
        visible = step == 0,
        onDismissRequest = { step = null },
        progressText = "1 of 2",
        primaryText = "Next",
        onPrimaryClick = { step = 1 },
        side = PopupSide.Bottom,
        closeLabel = "Close",
        contextDescription = "Popup, explaining a new feature: the Share button at the top of the trip screen",
        progressDescription = "Step 1 of 2",
        primaryDescription = "Next feature",
    ) {
        Button("Share", onClick = { }, kind = ButtonKind.Secondary)
    }
    Popover(
        title = "Split the cost",
        description = "Everyone pays their part in the app.",
        visible = step == 1,
        onDismissRequest = { step = null },
        progressText = "2 of 2",
        secondaryText = "Previous",
        onSecondaryClick = { step = 0 },
        primaryText = "Done",
        onPrimaryClick = { step = null },
        side = PopupSide.Bottom,
        contextDescription = "Popup, explaining a new feature: the Split button at the top of the trip screen",
        progressDescription = "Step 2 of 2",
        secondaryDescription = "Previous feature",
    ) {
        Button("Split", onClick = { }, kind = ButtonKind.Secondary)
    }
}
```

- `modifier` goes to the box around the anchor, not to the popover itself.
- `onDismissRequest` runs for the X, a tap outside and the back gesture. The button of `primaryText` does only what
  `onPrimaryClick` does.
- `primaryText` may be left out, as Base allows a popover with only the X. Then pass `closeLabel`. Without `primaryText`,
  `secondaryText` and `progressText` there is no row of buttons.

## Anatomy

| Part | Needed | Notes |
|---|---|---|
| Pointer | yes | Points at the element that is explained |
| Heading | yes | `title`. A small decorative icon in it is fine |
| Content | yes | `description`, or `content` for something of your own, or both |
| Artwork | no | `artwork`: badge of 56, such as [StatusBadge](status-badge.md), or icon of 28. No other sizes |
| Close button (X) | recommended | Top end corner. `closeLabel` shows it and names it. Needed when there is no button |
| Step index | several steps | `progressText`, "2 of 3" |
| Buttons | see Rules | `primaryText`, `secondaryText`. Small, rectangular |

## Variants

| Variant | Code |
|---|---|
| Text at the start, default | `centered = false` |
| Text in the center. One step only | `centered = true` |
| First step | no Previous button, "Next" |
| Middle step | "Previous" and "Next" |
| Last step | "Previous" and "Done" |
| Above or below the element | `PopupSide.Top`, `PopupSide.Bottom`. Any screen |
| Beside the element | `PopupSide.Start`, `PopupSide.End`. Only from a width of 600 up |
| Modal, with an overlay and a spotlight | `modal = true`. Default when there is a `progressText` |

## Rules

- MUST be anchored to the element that it explains.
- MUST have a visible way to close it: the X or a button such as "Got it" or "Done". Tapping the overlay is only an extra.
  Exception: a popover that the person opened, which a tap outside may close.
- MUST show one popover at a time.
- MUST let people choose a tour, with a [Dialog](dialog.md) or [Banner](banner.md) that offers "Take a tour" and "Skip".
- MUST keep all steps of a tour on one screen. A jump to another screen confuses everyone, and screen reader users most.
- MUST offer the X (`closeLabel`) in a tour whose current step has no button that closes it.
- MUST pass `modal = true` for an instructional popover with one step.
- MUST NOT ask for input or offer several actions. Use a dialog.
- MUST NOT show advertising or promotion.
- MUST NOT put links into the heading, or change its size or color.
- MUST NOT repeat the explained element as a picture. Artwork has to add something.
- SHOULD stay short. Own content SHOULD keep the spacing of the component.

## Content

- Heading: what it is or what it gives, up to 2 lines. Text: one or two short sentences, 2 lines, 3 at most. The library cuts
  the text after 2 lines; `descriptionMaxLines = 3` allows the third.
- Buttons: "Next", "Previous", "Done", "Got it". Nothing that starts another task.

## Specs

| Part | Value |
|---|---|
| Padding | 16 |
| Corners | 16 |
| Background | `backgroundPrimary`, shadow `BaseElevation.ShallowBelow` |
| Pointer | 16 wide, 8 high (measured from Base's pictures, which give no number), at least 16 from a corner (the library's own), 4 from the element, at the start, center or end of the edge (beside: top, middle, bottom). The library points it at the center of the element |
| Narrowest | 272 |
| Widest, below 600 | screen minus 32 |
| Width in the library | 343, or the screen minus 32 when that is less |
| Highest, below 600 | half of the screen height minus the safe area. The library takes half of the screen height, and scrolls inside |
| Artwork to heading | 16 |
| Heading | `headingXSmall`, `contentPrimary` |
| Heading to text | 4 |
| Text | `paragraphMedium`, `contentPrimary` |
| Text to own content | 8 |
| Content to buttons | 16 |
| Step index | `paragraphSmall`, `contentTertiary` |
| Buttons | small, 36 high, rectangular, 8 apart, primary at the end |
| Close button | icon 20, `contentPrimary`, in a target of 48 that is 10 from the top and the end: the center of the X is 34 from both edges, as Base's pictures draw it. A heading beside it ends 58 from the edge |

A popover grows in height only. With one step the site also allows rounded buttons, another hierarchy and icons in the
button. Not in the library: those options.

### Modal overlay and spotlight

- `backgroundOverlay` covers the screen: 50% black, 70% in the dark theme. Nothing behind it reacts, also not the element in
  the spotlight.
- A cut-out shows the explained element, which is the `anchor`. Wrap: the shape of the element plus 8 on each side, for a
  larger group. This is the default. Row: the whole row, no padding, for a small part inside a component: put the row into
  `anchor` and pass `spotlightPadding = 0.dp`.
- The cut-out corners are one step rounder than the element: 6 becomes 8, 8 becomes 12, 12 becomes 16, 16 becomes 24, pill stays pill.
  Without a known radius use 16, the default of `spotlightRadius`.

## Behavior

- Opens on a tap on its element and stays until the person closes it. It never closes after a time.
- A tap outside and the back gesture call `onDismissRequest`. The tap does not reach what is under the finger.
- The library moves it to the opposite side when there is no room, and keeps 16 to the screen edges.
- When the content scrolls inside, the X stays in its corner.
- Opening: fades in over 100 ms, linear, while it moves 8 toward its place over 400 ms, decelerating. The overlay fades in
  over the same 100 ms. With reduced motion it only fades in, over 100 ms.
- Closing: fades out over 100 ms, linear.
- Next step: the old popover fades out from 0 to 100 ms, the new one opens at 200 ms. Cut-outs change in the same rhythm. The
  library opens the new one as soon as its `visible` is true, so wait 200 ms in between to get this rhythm.
- Web only: opens with Enter or Space, closes with Esc or when the pointer leaves.

## Accessibility

- On opening, the context is announced first: what opened, what the element is and where it is. Say "popup", not "popover":
  "Popup, explaining a new feature. This feature is a button named Share. You can find it at the top of the trip screen."
  Pass it as `contextDescription`. Without it only the `title` is announced.
- Reading order: heading, text, close button, step index, buttons.
- Give short labels context with `progressDescription`, `primaryDescription` and `secondaryDescription`: "1 of 3 steps",
  "Next feature", "Previous feature". Without them the visible text is spoken.
- The focus stays inside and goes from the last element back to the first, until the person closes the popover.
- The overlay does not need to be focusable.
