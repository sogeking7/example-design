# Full-screen modal

A task or message that takes the whole screen and then returns to where the person was. Code: `FullScreenModal` in
`io.baseui.components`. Base status: current, v1.0.

Source: https://base.uber.com/6d2425e9f/p/81b842

## Use it for

- A branch away from the main flow: sign-up, a form, terms, a message, picking contacts, a larger setting.
- A task with one or several steps that has a clear start and end.
- Camera, scanning and video.

## Use something else

| Need | Use |
|---|---|
| One question or a short message | [Dialog](dialog.md) |
| See what is behind | [Sheet](sheet.md) |
| The next screen of the main flow, or a screen the person does not come back from | A normal screen with a [NavigationHeader](navigation-header.md) |

## Code

```kotlin
// top level
@Composable
fun AddCardModal(visible: Boolean, onClose: () -> Unit, onSave: (String) -> Unit) {
    var number by remember(visible) { mutableStateOf("") }
    var confirmClose by remember { mutableStateOf(false) }

    FullScreenModal(
        visible = visible,
        onDismissRequest = { if (number.isEmpty()) onClose() else confirmClose = true },
        title = "Add a card",
        // The X is the only way out, because it asks first.
        dismissible = false,
        dock = {
            ButtonDock {
                Button("Save card", { onSave(number) }, Modifier.fillMaxWidth(), size = ButtonSize.Large, kind = ButtonKind.Primary)
            }
        },
    ) {
        Column(Modifier.padding(16.dp)) {
            PaymentCardField(number, { number = it }, label = "Card number")
        }
    }

    Dialog(
        visible = confirmClose,
        onDismissRequest = { confirmClose = false },
        title = "Leave without saving?",
        description = "The card number you entered will be lost.",
        primaryText = "Leave",
        onPrimaryClick = {
            confirmClose = false
            onClose()
        },
        dismissText = "Keep editing",
    )
}
```

Several steps: an X on the first one, a back arrow on the later ones.

```kotlin
// top level
@Composable
fun SignUpModal(visible: Boolean, onClose: () -> Unit, steps: List<@Composable () -> Unit>) {
    var step by remember(visible) { mutableIntStateOf(0) }
    FullScreenModal(
        visible = visible,
        onDismissRequest = onClose,
        title = "Create a profile",
        dismissible = false,
        navigation = if (step == 0) null else {
            { HeaderIcon(MaterialSymbols.Rounded.Arrow_back, "Back", { step-- }) }
        },
        actions = { HeaderIcon(MaterialSymbols.Rounded.Help, "Help", {}) },
        dock = {
            ButtonDock {
                val last = step == steps.lastIndex
                Button(
                    text = if (last) "Done" else "Next",
                    onClick = { if (last) onClose() else step++ },
                    modifier = Modifier.fillMaxWidth(),
                    size = ButtonSize.Large,
                    kind = ButtonKind.Primary,
                )
            }
        },
    ) { steps[step]() }
}
```

- The content scrolls by itself and has no padding: add 16 at the sides. Do not put a `LazyColumn` directly into it.
- The modal keeps its dock above the keyboard by itself. Do not add `imePadding()`.
- `dismissible = false` turns off the swipe, the tap on the overlay and the back gesture. It may change while the modal is open.
- When `onDismissRequest` leaves `visible` as it is, to ask "Leave without saving?" for example, the stacked sheet comes
  back 200 ms after a swipe. The wait is the library's own.
- With `stacked = false` the modal stays in place until `visible` changes, so the back gesture can ask the same question as the X.

## Anatomy

1. Header with a close button at the start and a title (both required). `navigation` replaces the button
2. Optional second action at the end of the header, such as "Share" or "Add": `actions`, with one `HeaderIcon`
3. Content
4. Final action: a [ButtonDock](button-dock.md), or a button at the end of the content

## Variants

| Presentation | Platform | Looks like | When | Code |
|---|---|---|---|---|
| Stacked sheet | iOS only | The top edge of the previous screen stays visible behind | The first choice on iOS: it reminds people of what they left | default on iOS |
| Immersive | iOS and Android. The only one on Android | Covers everything | Video, camera, scanning, complex tasks | default on Android; `stacked = false` on iOS |

MUST NOT pass `stacked = true` in shared code: Android has no such form.

## Rules

- MUST always show a button to close it. The library shows an X unless `navigation` replaces it.
- MUST have a title. People left another place, and screen reader users cannot see that a modal opened.
- MUST ask before closing when entered data would be lost, with a [Dialog](dialog.md) as shown above.
- MUST have the final action docked at the bottom or at the end of the content. MUST NOT put it in the header: it is easy to
  miss and hard to reach there.
- MUST return the person to the place they came from, also after the last of several steps.
- MUST show an X on the first step and a back arrow on the later steps, through `navigation`.
- MAY leave out the final button when the task ends by itself, such as scanning a code.
- SHOULD be used for branches, not for screens of the main flow.

## Content

- The title names the task: "Add a card". The library cuts it after one line; with text above 130% after two, and the
  header grows with the text. The 130% and the limit of two lines are the library's own.

## Specs

| Part | Value |
|---|---|
| Header | 48 high, more with large text. Stacked sheet 52: 4 more at the top. Base gives only the 52; 48 for the immersive modal on iOS is the library's own |
| X | icon 20 in a target of 48 x 44 (48 x 48 on Android), 8 from the start |
| Title | `labelLarge` (18/24), `contentPrimary`, centered. Library: 64 from each side |
| Immersive | `backgroundPrimary` over the whole screen, header below the status bar, no overlay, no corners |
| Stacked sheet | starts 10 below the status bar, so that the screen behind shows (the 10 is the library's own: Base draws about 11), corners of 8 at the top, overlay `backgroundOverlay` behind |
| Content | 16 at the sides |
| Dock | large buttons, full width, 16 at the sides; above the keyboard when it is open |
| Motion | library: slides up in 400 ms with cubic-bezier(0.23, 1, 0.32, 1), and down in 400 ms with cubic-bezier(0.86, 0, 0.07, 1) |

## Behavior

- Immersive: closes with the X or the final action. In the library also with the back gesture.
- Stacked sheet: also closes with a swipe down from the top, or from anywhere when the content is at its top. In the library
  also with a tap on the overlay, and with the back swipe, which moves it down with the finger as on a
  [Sheet](sheet.md#behavior). Not from Base: see there.
- With reduced motion it fades.

## Accessibility

- Order: 1. "Cancel, Button" 2. "Add a card, Heading" 3. content 4. "Save card, Button".
- The X is named "Cancel", as Base gives: `BaseStrings.cancel`. Pass another `closeLabel` only when the X does something
  else.
- The screen behind cannot be reached while the modal is open.
