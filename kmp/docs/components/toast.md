# Toast

A short message after an action, on a tablet. Code: `ToastHost`, `rememberToastState` and `Toast` in `io.baseui.components`.
Base status: current, v1.0, for web and tablets only.

Source: https://base.uber.com/6d2425e9f/p/87b3d6

## Use it for

- On a tablet: an action worked or failed, for example a form was sent.

## Use something else

| Need | Use |
|---|---|
| The same on a phone | [Snackbar](snackbar.md) |
| A button such as "Undo" or "Retry" | [Snackbar](snackbar.md) (the library's own advice) |
| A message that belongs to a place in the page | [Banner](banner.md) |
| A problem of the whole app | [SystemBanner](system-banner.md) |
| Something the person must answer | [Dialog](dialog.md) |

## Code

```kotlin
// top level
@Composable
fun TabletApp(screens: @Composable (ToastState) -> Unit) {
    val toasts = rememberToastState()
    Box(Modifier.fillMaxSize()) {
        screens(toasts)
        ToastHost(toasts, Modifier.align(Alignment.TopEnd).safeDrawingPadding())
    }
}

@Composable
fun SaveMenuButton(toasts: ToastState, save: () -> Boolean) {
    Button("Save menu", onClick = {
        if (save()) {
            toasts.show("Menu saved", Status.Positive)
        } else {
            // Stays until the person closes it.
            toasts.show(
                ToastMessage("Check your connection and try again.", Status.Negative, durationMillis = null, title = "Menu not saved"),
            )
        }
    },
        kind = ButtonKind.Primary,)
}
```

## Variants

| Status | Use |
|---|---|
| `Information` | Neutral news about the action |
| `Positive` | The action worked |
| `Warning` | It worked, but something needs attention |
| `Negative` | The action failed |

Two forms of text: only a body (`text`), or a short header (`title`) with a body.

## Rules

- MUST NOT be used on phones. Use a [Snackbar](snackbar.md) there.
- MUST follow an action of the person and name that action.
- MUST NOT block the screen. People can go on without closing it.
- MUST say only what the person needs to know now. It covers the interface and cannot be ignored.
- SHOULD go away by itself after a few seconds. It MAY stay until closed, for example for an error that people must read:
  `durationMillis = null`, with `closeable` left on.

## Content

- Under 140 characters in English.
- With a header: the header says the most important thing, the body adds one needed detail.
- A statement. If you want to ask something, check whether a statement is clearer.
- No full stop after a phrase or a single sentence. A rare question ends with a question mark.
- Never an exclamation mark.
- Name what happened: "You now get price alerts by email", not "You get emails".

## Specs

The site gives no measurements. These are the values of the library.

| Part | Value |
|---|---|
| Width | 288 |
| Corners, padding, shadow | 12, 16, `BaseElevation.DeepBelow` |
| Space around | 16 above and below each toast, 8 at the sides |
| Body alone | `labelMedium` (16/20) |
| Header and body | `labelMedium` (16/20), then 4, then `paragraphMedium` (16/24) |
| X | 16 in a target of 24, 8 after the text |
| Fill | `backgroundAccent`, `backgroundPositive`, `backgroundWarning` or `backgroundNegative` |
| Text and X | `contentOnColor`; `contentPrimary` on `Warning` |
| Motion | fades in over 200 ms, out over 100 ms; then the toasts below move to their new place over 500 ms, accelerate/decelerate. With reduced motion only the fades remain |
| Time on the screen | 5000 ms, or until closed with `durationMillis = null`. It springs open and closes in 175 ms, as Telegram's bulletins |

## Behavior

- A new toast appears below the ones that are already there. Several can show at once (the library's own: Base gives toasts no
  stacking rule).
- The sample puts the host in the top end corner. That place is the library's own: Base gives toasts no position.
- The time is longer for people who asked Android for more. With VoiceOver or TalkBack on, a toast with an X stays until it is
  closed.
- `dismiss(message)` removes one toast and `dismissAll()` removes all.

## Accessibility

- It is announced when it appears, and the focus does not move (the library's own). The library does this.
- The X reads "Close, Button" (the library's own word: Base's other messages say "Dismiss"). The word is `BaseStrings.close`, or
  `closeLabel` of the host.
- Color alone does not tell success from failure: the words MUST say it.
