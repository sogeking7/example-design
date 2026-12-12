# Snackbar

A short message that confirms what the person just did and goes away by itself. Code: `SnackbarHost`, `rememberSnackbarState`
and `Snackbar` in `io.baseui.components`. Base status: current, v1.0.

Source: https://base.uber.com/6d2425e9f/p/72a605

## Use it for

- Feedback after an action: "Address saved", "Message deleted".
- The progress of an action the person started, then its result.
- A quick way back: "Undo" after a removal, "Retry" after a failure.

## Use something else

| Need | Use |
|---|---|
| A message from the system, not caused by a tap | [SystemBanner](system-banner.md) |
| A critical or urgent message, or one that takes time to read | [Dialog](dialog.md) |
| A message that stays in the page, or that needs a color | [Banner](banner.md) |
| An offer or news | [MessageCard](message-card.md) |
| Feedback on a tablet | [Toast](toast.md). The library puts it in a corner; Base gives it no place |

## Code

Keep one state and one host for the whole app, outside of the navigation, so that the message stays while screens change.

```kotlin
// top level
@Composable
fun App(screens: @Composable (SnackbarState) -> Unit) {
    val snackbars = rememberSnackbarState()
    Box(Modifier.fillMaxSize()) {
        screens(snackbars)
        SnackbarHost(snackbars, Modifier.align(Alignment.TopCenter))
    }
}

@Composable
fun StopRow(name: String, snackbars: SnackbarState, scope: CoroutineScope, onRemove: () -> Unit, onRestore: () -> Unit) {
    ListItem(
        text = name,
        trailing = {
            IconButton(
                icon = MaterialSymbols.Rounded.Delete,
                contentDescription = "Remove $name",
                onClick = {
                    onRemove()
                    scope.launch {
                        if (snackbars.show("Stop removed", actionText = "Undo") == SnackbarResult.ActionPerformed) {
                            onRestore()
                            snackbars.show("Stop is back on your route")
                        }
                    }
                },
                kind = ButtonKind.Tertiary,
            )
        },
    )
}
```

- The host comes last in a `Box` that fills the screen. It stays clear of the status bar by itself; `windowInsets` changes
  that.
- `show` waits until earlier snackbars are gone and returns when this one is gone. Pass a `scope` that lives as long as the
  host: if the scope ends, the snackbar disappears. `dismiss()` hides the current one from code.
- On screens wider than 600, place the host below the navigation header:
  `Modifier.align(Alignment.TopCenter).padding(top = …)`, with the height of the header plus 16.

An action that takes time stays on the screen until it is done, then its result follows at once:

```kotlin
// top level
suspend fun sendReceipt(snackbars: SnackbarState, send: suspend () -> Unit) = coroutineScope {
    val sending = launch {
        snackbars.show(SnackbarMessage("Sending your receipt", loading = true))
    }
    send()
    sending.cancelAndJoin()
    snackbars.show(
        SnackbarMessage(
            text = "Receipt sent",
            leading = { Icon(MaterialSymbols.RoundedFilled.Check_circle, contentDescription = null) },
        ),
    )
}
```

A snackbar with `loading = true` has no time limit: it stays until your code ends it, or the person swipes it away.

## Anatomy

1. Container (required)
2. Message (required)
3. Leading content (optional): an icon of 24, a spinner of 24, or a photo of 48
4. One tertiary button (optional): a text button (`actionText`), or an icon button (`actionIcon`, with `actionText` as its
   name for screen readers)

## Variants

| State | Leading content |
|---|---|
| Neutral | none, or an icon that fits the action |
| Loading | `loading = true`, a spinner |
| Success | `MaterialSymbols.RoundedFilled.Check_circle` |
| Warning | `MaterialSymbols.RoundedFilled.Warning` |
| Failure | `MaterialSymbols.RoundedFilled.Cancel` |

The container has the same color in all states.

## Rules

- MUST follow an action of the person. MUST NOT be shown by the system on its own or for offers.
- MUST NOT hold anything critical or urgent: it goes away before everyone has read it.
- MUST show one at a time. MUST NOT stack: the next one waits until the first is gone. The state queues them for you.
- MUST be at the top center of the screen, at the same place in the whole app.
- MUST keep its gray. For a colored message use a [Banner](banner.md).
- MUST have at most one button, in tertiary style. MUST NOT use a filled button: it draws too much attention.
- MUST use the button only for: cancel what is loading, undo, retry, or open the list or page where the thing now is.
- MUST NOT have a button that only closes it, such as "Dismiss", "Close" or "OK". It goes away by itself.
- SHOULD confirm the result with another snackbar after "Undo" or "Retry".
- SHOULD keep the button label brief. A long label squeezes the message, above all with large text.
- MUST stay while the work is running if it shows a spinner, and be followed by the result.
- SHOULD let the text wrap. Do not cut it.

## Content

- One or two lines. Name the thing that changed: "Home address saved", not "Saved successfully".
- A statement, never a question. A phrase is fine: "Sending your receipt".
- No full stop after one sentence or phrase. With two or more sentences, end each with a full stop.
- Never an exclamation mark.

## Specs

| Part | Value |
|---|---|
| Place, up to 600 wide | top center, directly below the status bar, 8 from each side; it may cover the navigation header |
| Place, above 600 wide | top center, 16 below the navigation header, or 16 from the top if there is none |
| Width | screen minus 16 up to 600 wide; 320 to 540 above 600, by its text |
| Height | 56 for one line, 80 for two lines or with a photo |
| Corners, shadow | 12, `BaseElevation.DeepBelow` |
| Padding | 16 at the start, top and bottom; 16 at the end without a button, 4 with one |
| Leading content to text | 16 |
| Text to button | 8 to the edge of the button, so 24 to the label of a text button |
| Photo | 48, corners of 8 |
| Button | 48 high, at least 72 wide, 16 of padding at each side of the label |
| Message | `paragraphMedium` (16/24) |
| Button label | `labelMedium` (16/20) |

| Color, light and dark | Token |
|---|---|
| Container | `backgroundInverseSecondary` (dark gray in light mode, light gray in dark mode) |
| Message, icon, button label | `contentInversePrimary` |
| Spinner | moving part in the accent color, track `backgroundTertiary`: near white in light mode, as Base draws it. Dark in dark mode, the library's own: Base shows only light mode |
| Pressed button | 20% white over the container in light mode. In dark mode the container is light, so it gets black 8%, as all light controls do |

| Message | Time on the screen |
|---|---|
| 1 line | 3000 ms |
| 2 lines | 5000 ms |
| 3 lines | 7000 ms (the maximum) |

- It comes in from the top and leaves the same way, over 1000 ms, quintic ease-out. The library leaves faster: in 400 ms when
  the time is over, in 200 ms after a swipe or a tap.
- It also fades in over 200 ms, linear, as Base's Motion page pairs position and opacity. It fades out over the time it
  takes to leave, the library's own: that page leaves with a fade only, the snackbar page with a slide only.
- The next snackbar starts to come in only when the one before it has left. Base's Motion page: elements never overlap
  while moving, and incoming ones do not fade up on top of ones that fade out.
- The library picks the time by the number of lines. With a button it always takes 7000 ms, and Android adds time for
  people who asked for more. Leave `durationMillis` out.

Web only: it can also sit at the bottom or in a corner, 16 from the edge.

Base's pages disagree on a screen of exactly 600: the snackbar page counts it as narrow, the grid page starts Medium at 600.
The library follows the snackbar page.

## Behavior

- It goes away when its time is over, when the person swipes it up, or when they tap its button.
- Only a swipe up closes it: 60 dp far, or faster than 800 dp per second (the library's own; Base only says people can
  swipe it away). A shorter swipe springs back in 500 ms, quintic ease-out, Base's timing for snapping after a drag.
- It floats over the content and does not block it.
- It stays when the person goes forward or back to another screen.
- Sheets, dialogs and full-screen modals cover it, because they are windows of their own. Close them first, then show it.
- With reduced motion it fades for 100 ms.

## Accessibility

- It is announced when it appears. The library does this.
- Without a button the focus does not move.
- With a button the message reads "Stop removed. Actions available", the focus goes to the snackbar, and the time MUST stop
  while the focus is on it. The actions menu holds the button and "Dismiss". In the library a snackbar with a button has no
  time limit while VoiceOver or TalkBack is on or the button has keyboard focus, and the actions menu holds "Dismiss"; the
  button is read as an element of its own. Not in the library: moving the focus, and the words "Actions available".
- After loading, announce "Loading complete", or let the snackbar with the result do it.
- The word for closing is `BaseStrings.dismiss`.
