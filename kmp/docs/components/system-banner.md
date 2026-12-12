# System banner

A strip at the very top of the app about a state that affects the whole app. Code: `SystemBanner` in `io.baseui.components`.
Base status: current, v1.0.

Source: https://base.uber.com/6d2425e9f/p/9522f7

## Use it for

A global state that the app needs to work, or that is critical to its main task. Use it rarely.

- No connection, maintenance, an update that is required.
- The status of a running order, or an open support chat.

## Use something else

| Need | Use |
|---|---|
| A state of one page or feature | [Banner](banner.md) |
| Feedback after a tap: "Address saved", "Copied" | [Snackbar](snackbar.md) |
| An offer, a discount, a new feature | [MessageCard](message-card.md) or [Banner](banner.md) |
| A critical decision | [Dialog](dialog.md) |

## Code

Place it once, above the navigation of the whole app, so that it stays while screens change. It reaches behind the status bar
and colors it.

```kotlin
// top level
@Composable
fun AppFrame(offline: Boolean, onRetry: () -> Unit, screens: @Composable () -> Unit) {
    Column(Modifier.fillMaxSize().background(BaseTheme.colors.backgroundPrimary)) {
        SystemBanner(
            text = "No connection. Tap to try again",
            status = Status.Negative,
            visible = offline,
            onClick = onRetry,
        )
        // The banner covers the status bar while it shows, so the headers below must not leave room for it again.
        val covered = if (offline) WindowInsets.statusBars else WindowInsets(0)
        Box(Modifier.weight(1f).consumeWindowInsets(covered)) { screens() }
    }
}

// Two actions: "Details" and the X.
@Composable
fun MaintenanceBanner(visible: Boolean, onDetails: () -> Unit, onDismiss: () -> Unit) {
    SystemBanner(
        text = "Maintenance on Sunday from 1 to 3.",
        status = Status.Warning,
        visible = visible,
        onClick = onDetails,
        actionText = "Details",
        onDismiss = onDismiss,
    )
}
```

Always keep the banner in the composition and switch `visible`, or it does not move in and out. If something else keeps the
status bar free, pass `windowInsets = WindowInsets(0)`.

Use dark status bar icons on `Status.Warning`, and light ones on the other three.

## Anatomy

1. Container, as wide as the screen (required)
2. Message (required)
3. Icon of 24 at the start (optional). Any icon, but no badge: there is no room for it.
4. Tertiary icon button at the end: a chevron or an X (optional)

## Variants

| Actions | Looks like | Touch targets |
|---|---|---|
| None | Icon and message | none |
| One: `onClick` | Icon, message, chevron | The whole banner is one target |
| One: `onDismiss` | Icon, message, X | The X |
| Two: `onClick`, `actionText` and `onDismiss` | The message ends with an underlined word such as "Details", and an X is at the end | 1. icon and message together, 2. the X |

Pass `actionText` only together with `onClick` and `onDismiss`. Without an X the chevron already says that the banner opens
something.

| Status | Use |
|---|---|
| `Information` | A neutral state, such as an open support chat |
| `Positive` | A good state, such as an order on its way |
| `Warning` | Something will stop working, such as planned maintenance |
| `Negative` | Something does not work, such as the connection |

The icon follows the status. `icon` replaces it, `showIcon = false` leaves it out.

## Rules

- MUST be about the whole app, not about one page or feature.
- MUST be caused by the system, not by a tap of the person.
- MUST NOT carry offers, news about features or short confirmations. Pushing all content down is too much for these.
- MUST stay until the cause is gone or the person dismisses it, and follow the person from screen to screen.
- MUST sit between the status bar and the navigation header, over the full width.
- MUST color the status bar in the same color as the banner. The library does.
- MUST push the content down, not cover it. Check that elements docked at the bottom, such as a button dock, a sheet or the
  bottom navigation, stay on the screen.
- MUST use only the strong colors below. There is no light version.
- MUST have at most 2 actions, and at most one linked word in the text. Each target is at least 48 high.
- SHOULD take up at most 2 lines, or 3 in languages with long words.
- SHOULD wrap. Cut the text only if there is very little space, and never if it hides the point.

## Specs

| Part | Value |
|---|---|
| Height | 48 for one line, 64 for two; 16 above and below the text |
| Icon | 24, centered in a column of 64 at the start. Without an icon the text starts at 16 (the library's own) |
| Trailing icon | 16, centered in a column of 64 at the end. Without one the text ends 16 before the edge (the library's own) |
| Text | `labelSmall` (14/16), between the two columns |
| Corners, shadow | none |
| Motion | 300 ms, quintic ease-out, for both appearing and going away |

| Status, light and dark | Fill | Icon and text |
|---|---|---|
| `Information` | `backgroundAccent` | `contentOnColor` |
| `Negative` | `backgroundNegative` | `contentOnColor` |
| `Positive` | `backgroundPositive` | `contentOnColor` |
| `Warning` | `backgroundWarning` | `contentPrimary` |

The 64 columns line the icon up with the back button of the header and with the icons of list items.

Base's pictures all show both columns. The 16 without them is the library's, taken from the margin of Base's phone grid.

Web only: from 600 wide it sits above the main navigation, with 64 of padding at each side.

## Behavior

- With `onClick` a tap anywhere on the banner runs it, except on the X.
- `onDismiss` does not hide the banner by itself: set `visible` to false.
- It grows from a height of 0 and shrinks back. With reduced motion it fades.
- Base wants modals to open below the banner, so that it stays visible. This is still open on the Base side. In the library
  sheets, dialogs and full-screen modals cover it.

## Accessibility

| Actions | Screen reader |
|---|---|
| None | Message as static text |
| One | "Update the app, Button" |
| Two | 1. "Maintenance on Sunday from 1 to 3, Details, Button" 2. "Dismiss, Button" |

- It is announced when it appears and each time the message changes. The library does this.
- The X is named by `BaseStrings.dismiss`, or by `dismissLabel`.
- The icon is decorative: the text alone must make sense.
