# Modality

When to block the screen with a layer on top, and which layer to use.

Source: https://base.uber.com/6d2425e9f/p/729bdf

A modal layer stops the main flow until the person finishes a task or reads a message. The screen below stays, but it cannot
be used. An overlay shows that. People MUST dismiss the layer to get back.

## When to use it

Use a modal layer only if all of these are true:

- The task or message stands on its own, with a clear start and end.
- The person comes back to the place where they were.
- The person does not need to see or use what is behind.

Otherwise:

| Case | Do |
|---|---|
| The person leaves the flow and does not come back | Open a normal screen with the `drillForward()` or `contextChange()` transition, see [Transitions](../foundations/transitions.md) |
| The person needs what is behind | Show the content in the page, or in a layer without overlay: `modal = false` on `Sheet`, `Drawer` or `Dialog` |
| The message does not need an answer | [Banner](../components/banner.md) or [Snackbar](../components/snackbar.md) |

## Which layer

| Component | Task | Steps | Content | Size on a phone |
|---|---|---|---|---|
| [Popover](../components/popover.md) | Explain one element | 1, or a short tour | A few lines | Next to the element |
| [Dialog](../components/dialog.md) | One question, alert, message or small setting | 1 | Short, no scrolling | Card at the bottom |
| [Sheet](../components/sheet.md) | View or change details of the screen behind, pick, filter | 1 or more | Can be long, can scroll | Part of the screen |
| [FullScreenModal](../components/full-screen-modal.md) | A longer task apart from the main flow: a form, sign-up | 1 or more | Any | Whole screen |
| [Drawer](../components/drawer.md) | What a sheet does, on a tablet | 1 or more | Can be long | - |

Sheet or dialog? If any answer is yes, take a [Sheet](../components/sheet.md):

- Does the person need to look at the screen behind, or make the layer smaller to see it?
- Is there much content, or will more be added later?
- Does it have several steps?
- Will it open a dialog?

Take a [Dialog](../components/dialog.md) if the person picks from 2 or 3 options, answers yes or no, confirms a serious
action, or must see a warning at once.

## Code

```kotlin
// top level
@Composable
fun NoteScreen(onDelete: () -> Unit) {
    var options by remember { mutableStateOf(false) }
    var confirm by remember { mutableStateOf(false) }

    Button("More options", { options = true }, kind = ButtonKind.Secondary)

    Sheet(
        visible = options,
        onDismissRequest = { options = false },
        title = "Note",
        trailingAction = {
            IconButton(MaterialSymbols.Rounded.Close, "Close", { options = false }, kind = ButtonKind.Tertiary)
        },
    ) {
        ListItem("Delete note", onClick = {
            // One layer at a time: the sheet closes as the dialog opens.
            options = false
            confirm = true
        })
    }

    Dialog(
        visible = confirm,
        onDismissRequest = { confirm = false },
        title = "Delete this note?",
        description = "You cannot get it back.",
        primaryText = "Delete note",
        onPrimaryClick = {
            confirm = false
            onDelete()
        },
        dismissText = "Keep note",
        destructive = true,
    )
}
```

- `Dialog`, `Sheet`, `Drawer` and `FullScreenModal` open in a window of their own. Call them anywhere in the composable; they
  take no space there.
- With `modal = false` a `Sheet`, `Drawer` or `Dialog` has no overlay and is drawn in place. It MUST come last in a `Box` that
  fills the screen. In a scrolling column it stops the app with an error message.
- Keep the call in the composition and switch `visible`: with `if (open) Dialog(visible = true, …)` there is no exit motion.

What closes a layer, besides its own buttons. The back gesture and the column "Turn it off" are the library's own: Base
does not describe the back gesture and lists the ESC key of a keyboard instead. Other cells that Base does not give are
marked.

| Layer | Tap on the overlay | Swipe down | Back gesture | Turn it off |
|---|---|---|---|---|
| `Sheet` | yes | yes, the library's own: on Base's sheet page a swipe only changes the height | yes | `dismissible = false`, all three |
| `FullScreenModal` | only the stacked form of iOS, the library's own: Base gives the swipe and a button | only the stacked form of iOS | yes | `dismissible = false`, all three |
| `Dialog` | yes | no, although Base lists it as an extra, see [Dialog](../components/dialog.md) | yes | `dismissOnClickOutside = false`, only the tap |
| `Drawer` | yes, the library's own: Base does not say how a drawer closes | no | yes | no |
| `Popover`, with or without overlay | yes, a tap anywhere outside | no | yes | no |
| `Sheet`, `Drawer`, `Dialog` with `modal = false` | - | only `Sheet`, the library's own | no | `dismissible = false` |

## Rules

- MUST have a visible way out: an X, "Cancel", or a button that finishes the task. A tap on the overlay, a swipe and the back
  gesture are only extras.
- MUST have an overlay behind a dialog or sheet that blocks the screen. A layer without overlay MUST leave the screen usable.
- MUST have a title, so that people know where they are.
- MUST return to the starting screen after the last step.
- MUST have a single step in a dialog. With more steps use a full-screen modal or a sheet: an X on the first step, a back
  arrow on the next ones, "Done" at the end.
- MUST NOT open a dialog on a dialog.
- MUST ask before closing if entered data would be lost. Ask in `onDismissRequest` and leave `visible` true until people agree: after a
  swipe the sheet comes back. Or pass `dismissible = false` and ask from the X.
- MUST open after an action of the person. Exception: a critical alert.
- SHOULD be used rarely. Any component could be shown as a modal layer, but few should be.

## Accessibility

- Screen readers cannot reach the screen behind a modal layer. The library takes care of it.
- The title has the heading role and names the layer.
- Closing returns people to where they were, so that they can go on from there.
