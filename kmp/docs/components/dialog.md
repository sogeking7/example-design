# Dialog

A small surface that floats above the screen for one question, one message or one short task. Code: `Dialog`, `DialogSize`, `DialogArtwork` in
`io.baseui.components`. Base status: current, v1.0.

Source: https://base.uber.com/6d2425e9f/p/775209

## Use it for

- A warning or an error that the person must know about now.
- A decision between two opposite options, with its consequence.
- A short message to acknowledge.
- One small setting or task: pick one of 2 or 3 options, rate a trip, enter a code.

## Use something else

| Need | Use |
|---|---|
| See or use what is behind while doing the task | [Sheet](sheet.md) |
| Long content, scrolling, or content that will grow later | [Sheet](sheet.md) |
| Several steps, or a task that opens dialogs itself | [Sheet](sheet.md) or [FullScreenModal](full-screen-modal.md) |
| Feedback after an action that worked | [Snackbar](snackbar.md) |
| A message that does not need an answer | [Banner](banner.md) |
| A hint that points at an element | [Popover](popover.md) or [Tooltip](tooltip.md) |

## Code

```kotlin
// top level
@Composable
fun RemoveAddressButton(address: String, onRemove: () -> Unit) {
    var asking by remember { mutableStateOf(false) }

    Button("Remove address", { asking = true }, kind = ButtonKind.DangerSecondary)

    Dialog(
        visible = asking,
        onDismissRequest = { asking = false },
        title = "Remove this address?",
        description = "$address will be gone from all your lists.",
        primaryText = "Remove address",
        onPrimaryClick = {
            onRemove()
            asking = false
        },
        dismissText = "Keep address",
        destructive = true,
        dismissOnClickOutside = false,
    )
}
```

A task inside the dialog. Errors show in place, and the dialog shakes:

```kotlin
// top level
@Composable
fun PromoDialog(visible: Boolean, onClose: () -> Unit, apply: (String) -> Boolean) {
    var code by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf(false) }
    var shakes by remember { mutableIntStateOf(0) }

    Dialog(
        visible = visible,
        onDismissRequest = onClose,
        title = "Add a promo code",
        primaryText = "Apply",
        onPrimaryClick = {
            if (apply(code)) {
                onClose()
            } else {
                wrong = true
                shakes++
            }
        },
        dismissText = "Not now",
        shakeCount = shakes,
    ) {
        TextField(
            value = code,
            onValueChange = {
                code = it
                wrong = false
            },
            modifier = Modifier.padding(horizontal = 16.dp),
            label = "Code",
            status = if (wrong) FieldStatus.Error else FieldStatus.None,
            hint = if (wrong) "This code does not exist. Check the letters." else null,
        )
    }
}
```

A message with one button:

```kotlin
var shown by remember { mutableStateOf(true) }

Dialog(
    visible = shown,
    onDismissRequest = { shown = false },
    title = "Prices are higher right now",
    description = "Many people are ordering. Prices go down again when it gets quieter.",
    primaryText = "Got it",
    onPrimaryClick = { shown = false },
    artwork = { StatusBadge(Status.Information, size = 80.dp) },
    artworkFill = false,
)
```

The artwork beside the paragraph, Figma's "Artwork trailing" layout:

```kotlin
var shown by remember { mutableStateOf(true) }

Dialog(
    visible = shown,
    onDismissRequest = { shown = false },
    title = "Keep your phone nearby",
    description = "Your driver may call when they arrive. Turn up the volume so you hear it.",
    primaryText = "Got it",
    onPrimaryClick = { shown = false },
    artwork = { StatusBadge(Status.Information, size = 72.dp) },
    artworkSize = 72.dp,
    artworkPlacement = DialogArtwork.Trailing,
)
```

More buttons and something above them:

```kotlin
var shown by remember { mutableStateOf(true) }
var agreed by remember { mutableStateOf(false) }

Dialog(
    visible = shown,
    onDismissRequest = { shown = false },
    title = "Book this scooter?",
    description = "You pay by the minute until you park it.",
    primaryText = "Book scooter",
    onPrimaryClick = { shown = false },
    dismissText = "Not now",
    // Pass the modifier on: it makes the button as wide as the others on phones.
    secondary = { Button("See prices", {}, it, ButtonKind.Secondary, ButtonSize.Large) },
    accessory = { Checkbox(agreed, { agreed = it }, label = "I agree to the rental terms") },
)
```

- `onPrimaryClick` does not close the dialog: set the state yourself. `onDismissRequest` runs for the X, the overlay, the back
  gesture and, unless you pass `onDismissClick`, the dismiss button.
- `loading = true` shows a spinner on the primary button and disables the dismiss button. The X, the overlay and the back
  gesture still work. This state is the library's own: Base's dialog has no loading state.
- On phones `content` is as wide as the dialog. Add 16 at the sides of fields and texts; list rows bring their own. From 600
  wide the library adds 24 itself, so leave yours out there.
- The dialog moves above the keyboard by itself. Do not add `imePadding()`.

## Anatomy

From top to bottom:

1. Artwork (optional), `artwork`. With `artworkPlacement = DialogArtwork.Trailing` it goes beside the content instead (4)
2. X at the top end (optional), `closeLabel`
3. Heading (required), `title`
4. Content: a paragraph by default (`description`), or anything else (`content`)
5. Accessory view above the buttons (optional), for example a checkbox to accept terms or a line with the price: `accessory`.
   It does not scroll
6. Buttons: up to 2 secondary buttons (`secondary`), one primary (`primaryText`), one tertiary that dismisses (`dismissText`)

## Variants

| Type | For | Heading | Body | Buttons |
|---|---|---|---|---|
| Action | Pick one of some options, applied at once | Required: an instruction, question or phrase with the purpose | Optional | The options as buttons or a list, and "Cancel" or "Go back" |
| Alert | Stop before something is lost | Required: a question that starts with the action, "Delete playlist?" | Recommended: the consequence | Two: do it, or stay |
| Message | Tell something | Required: what it is about. For news use a form with "-ing" or "right now" | Required | One: "OK" or "Got it". A second one only if there is something to do |
| Configuration | Collect a choice | Required: an instruction or a name for the choices, not a question | Optional help | Two: "Apply" and "Skip", "Save" and "Maybe later" |

| Artwork | Sizes |
|---|---|
| Badge | 56, 64, 80 (default) |
| Spot illustration | 128, 200 |
| Hero, across the full width | 3:1, 2:1 (default), 16:9, 3:2 |

Other sizes are allowed. MUST NOT use icons (16 to 36), badges of 40 or 48, or square heroes (1:1).

- Hero: `artworkFill = true`, the default. Set the aspect ratio on the picture with `Modifier.aspectRatio(2f)`.
- Square artwork: `artworkFill = false`, with `artworkSize = 128.dp` and
  `artworkAlignment = Alignment.CenterHorizontally` when the 80 at the start do not fit.

| Figma layout | Code |
|---|---|
| Artwork none | no `artwork` |
| Artwork top | `artworkPlacement = DialogArtwork.Top`, the default |
| Artwork trailing | `artworkPlacement = DialogArtwork.Trailing`: a square of `artworkSize` at the end of the description. `artworkFill` and `artworkAlignment` do not apply. Use a badge or a spot illustration; Figma draws a spot of 72 |

The website shows only the artwork on top; the trailing layout comes from the Figma file. Without a description the
artwork still sits at the end, below the heading: the library's own.

| Width from 600 on | Code |
|---|---|
| 480 | `DialogSize.XSmall` |
| 640 | `DialogSize.Small`, default |
| 800 | `DialogSize.Medium` |
| Screen minus 80 | `DialogSize.Large` |

Without overlay, for when the person needs what is behind: `modal = false`. Such a dialog is drawn in place, so it MUST come
last in a `Box` that fills the screen; in a scrolling column it stops the app with an error message. On wide screens
`alignment = Alignment.BottomEnd` puts it into a corner.

## Rules

- MUST hold one step. MUST NOT have "Next", pages or progress.
- MUST hold short content. If it needs to scroll on a usual phone, it is not a dialog.
- MUST have a heading. Use the words of the button that opened it: "Remove address" opens "Remove this address?".
- MUST open after a tap of the person. Exception: an alert about something that happens right now.
- MUST be rare. People who see too many dialogs close them without reading.
- MUST have a visible way out: a text button or an X. The overlay and the back gesture are only extras. Base also lists a
  swipe down as an extra; the library does not offer it.
- MUST have two text buttons when it asks a question with two answers. An X is fine in addition, but not in place of the
  second button: it does not say what happens.
- MUST have only one button when it only informs. "OK" together with "Cancel" looks like a choice, but both do the same.
- MUST use a tertiary button to dismiss, also when it has another name such as "Not now", "No thanks" or "Keep order". It
  MUST NOT be red.
- MUST set `destructive = true` only when data is lost for good. Logging out or canceling a trip is not destructive in this
  sense.
- MUST NOT open a dialog from a dialog. If there is no other way, close the first one before the second one opens.
- MUST show errors inside the dialog, next to the field. Never in a second dialog.
- SHOULD set `dismissOnClickOutside = false` for critical decisions and when work can be lost.
- SHOULD use an X (`closeLabel`) for dialogs that are not critical and do not ask between two answers.
- MAY close without a button when the content itself completes the task, such as a tap on a star rating.

## Content

- Alert heading: lead with the action. "Leave this page?", not "Are you sure you want to leave this page?".
- Alert body: what the person loses. Alert buttons: name both sides, "Leave page" and "Stay".
- Never call the button "Cancel" when the dialog is about canceling something. Write "Cancel trip" and "Continue trip".
- Message body: short and direct. Do not repeat the heading, do not soften bad news, do not explain rules at length.
- Options: write them in the same form where it is natural ("Cheapest", "Fastest", "Closest").
- "Apply" may apply and close in one step, but not for a change that destroys something.

## Specs

| Part | Phone, under 600 wide | 600 and wider |
|---|---|---|
| Place | at the bottom | centered; a corner is possible, 40 from the edges |
| Width | screen minus 32 (16 each side) | 480, 640, 800, or the screen minus 80 |
| Maximum height | up to the status bar | screen minus 80 (40 above and below) |
| Bottom gap | iOS: touches the home indicator area, or 16 without one; Android: 16 above the navigation bar | - |
| Keyboard open | 16 above the keyboard | 16 above the keyboard |
| Side padding | 16 | 24 |
| Top to heading | 24 | 24 |
| Artwork to heading | 24 | 24 |
| Square artwork | 16 from the top and the start | not given by Base; library: 16 from the top, 24 from the start |
| Heading to content | 8 | 8 |
| Content | full width, so that pictures and lists can touch the edges; text 16 from the sides | 24 from the sides |
| Content to buttons | 16 | 24 |
| Accessory to buttons | not given by Base. Its only picture draws about 20 to 24. Library: 8 | same |
| Buttons | `Large` (56), full width, stacked, 8 apart | `Large` (56), side by side at the end; library: 8 apart |
| Below the buttons | 16 | 24 |
| X | 48 circle, 8 from the end, 18 from the top, or 16 with artwork | 12 from the end, 16 from the top. Base draws it only with artwork; without, the 16 is the library's own |
| Heading beside the X | ends 8 before the X: 64 from the edge | not given by Base; library: 64 from the edge |
| Trailing artwork | beside the description, 16 from it, top edges level, at the side padding (Figma) | same |

On phones the library always keeps 16 free around the dialog, also next to the status bar and the home indicator. Your own
`content` starts 8 below the heading, or 16 below a `description`. Both together, and that 16, are the library's own: in
Base the custom content takes the place of the paragraph.

Below an artwork the X sits on the artwork, and the heading runs to the side padding, as in Base's pictures. With a trailing
artwork the top is free, so the X and the heading sit as they do without artwork, the library's own: Figma draws no X there. When such a
dialog scrolls, the heading stays at the top beside the X, so the library keeps it 64 from the edge then.

| Part | Value, light and dark |
|---|---|
| Corners, shadow | 32, `BaseElevation.ShallowBelow` |
| Surface | `backgroundPrimary` |
| Heading | `headingMedium` (28/36), `contentPrimary`, cut after 2 lines. `titleMaxLines` changes that |
| Body | `paragraphLarge` (18/28), `contentPrimary` |
| X | `contentPrimary` on `backgroundPrimary` at 60% |
| Overlay | `backgroundOverlay`: black 50%, in dark mode 70% |

Order of the buttons on a phone, from the top: secondary, primary, dismiss. On wide screens secondary buttons are at the
start, dismiss and primary at the end. In the dark theme the surface is a step lighter instead of casting a shadow.

## Behavior

- It stays until dismissed. The primary button submits and closes. The dismiss button, X, overlay and back gesture close
  without saving. Base also lists a swipe down; the library does not offer it.
- Modal: an overlay covers the screen behind. Without overlay (`modal = false`) only the X and the buttons close it: a tap
  outside and the back gesture go to the screen behind.
- `dismissOnClickOutside = false` turns off only the tap on the overlay. The back gesture still calls `onDismissRequest`.
- If the content is too high, only the content scrolls. The heading and the buttons stay, the artwork scrolls away, and the
  buttons cast a shadow on the content below them.

| Motion | Values |
|---|---|
| Appear | moves up by 16 in 400 ms, cubic-bezier(0.22, 1, 0.36, 1); dialog and overlay fade in over the first 100 ms, linear |
| Go away | fades out in 100 ms, linear, without moving |
| Change of height | 500 ms, cubic-bezier(0.83, 0, 0.17, 1); new parts fade in over 150 ms from 350 ms on, old parts fade out in the first 150 ms. Not in the library: those fades |
| Shake | 9 to the side in 50 ms, linear, then a spring with stiffness 475, damping 6, mass 0.4 |

Add 1 to `shakeCount` to shake the dialog. With reduced motion it only fades and does not shake. So always show the error as
text too. Leaving out the shake, and changing the height at once with reduced motion, are the library's own: Base's dialog
page has no rule for reduced motion.

## Accessibility

- Order in VoiceOver: X ("Dismiss, Button"), artwork if it has a label, heading, paragraph, accessory, buttons. TalkBack
  reads the heading before the artwork. The library reads the X first on both, then from top to bottom.
- Pass `closeLabel = BaseTheme.strings.dismiss`, so that the X is translated with the other built-in words.
- The heading has the heading role. The library sets it and names the dialog after it.
- Artwork is decorative: pass `contentDescription = null`, unless it says something the text does not.
- The screen behind cannot be reached while a modal dialog is open.
- Web only: the focus moves to the first control, stays inside, and returns to the button that opened the dialog. ESC closes.
