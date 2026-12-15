# Drawer

A panel that slides in from the side and shows something that belongs to the screen behind it. For tablets and the web, not
for phones. Code: `Drawer` in `io.baseui.components`. Base status: current, v1.0.

Source: https://base.uber.com/6d2425e9f/p/43156e

## Use it for

- A list of actions that change the main content, such as filters.
- The details of one record, with the list of records as the main content.
- The details of a place, with the map as the main content.
- Settings or a short task that belongs to the screen.

## Use something else

| Need | Use |
|---|---|
| The same on a phone | [Sheet](sheet.md) |
| A question that must be answered first | [Dialog](dialog.md) |
| A task that needs the whole screen | [FullScreenModal](full-screen-modal.md) |
| The main sections of the app on a wide screen | [SideNavigation](side-navigation.md) |

## Code

```kotlin
var showFilters by remember { mutableStateOf(false) }

Button("Filters", onClick = { showFilters = true }, kind = ButtonKind.Secondary)

Drawer(visible = showFilters, onDismissRequest = { showFilters = false }) {
    Heading("Filters", style = BaseTheme.typography.headingSmall, color = BaseTheme.colors.contentPrimary)
    Spacer(Modifier.height(16.dp))
    Text("Show places that are open now", style = BaseTheme.typography.paragraphMedium)
}
```

Always put `Drawer` in the composition and switch `visible`. If you remove it with an `if`, the closing animation is lost.

Details next to a map that stays usable:

```kotlin
// top level
@Composable
fun StationMap(station: String, open: Boolean, onClose: () -> Unit, map: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        map()
        Drawer(visible = open, onDismissRequest = onClose, side = DrawerSide.Start, modal = false) {
            Heading(station, style = BaseTheme.typography.headingSmall)
        }
    }
}
```

## Variants

| Variant | Behavior | Code |
|---|---|---|
| Modal | an overlay covers and blocks the content behind | default |
| Not modal | the content behind stays usable, no overlay | `modal = false` |

- A drawer that is not modal is drawn in place: it MUST come last in a `Box` that fills the screen. In a scrolling column it
  stops the app with an error message.
- `side` picks the edge: `DrawerSide.End` (default) or `DrawerSide.Start`.

## Rules

- MUST stay on tablet and large layouts. On phones show the same content in a [Sheet](sheet.md).
- MUST show content that belongs to what is on the screen. Unrelated content gets its own screen.
- MUST stay open until people close it. Do not close it on a timer.

## Specs

Base gives no measurements. In the library:

| Part | Value |
|---|---|
| Width | 400, at most the width of the screen. Change with `width` |
| Height | full |
| Padding | 32 |
| Background | `backgroundPrimary`, overlay `backgroundOverlay`, no shadow, no corners |
| Close button | tertiary icon button of 48, 8 from the top and the end edge, as the actions of a [NavigationHeader](navigation-header.md), so that its pressed layer does not touch the edge. The 8 is the library's own. `closeLabel = null` hides it |

Leave room for the close button: keep the title clear of the top end corner.

## Behavior

- Slides in and out from its side in 400 ms. With reduced motion it only fades.
- A tap on the overlay, the back gesture and the close button call `onDismissRequest`. Without an overlay only the close
  button does.
- Content taller than the panel scrolls inside it. The panel keeps it above the keyboard and clear of the system bars.
- In right-to-left layouts start and end swap sides.
- The panel follows a finger that drags it toward its edge, and the scrim lightens with it. A fling of 3500 px/s toward
  the edge, or a release past a third of its width, calls `onDismissRequest`; a shorter drag goes back. A tick of haptics
  marks the third. The back swipe of Android and the edge swipe of iOS move it the
  same way: completing the swipe closes it, cancelling brings it back. If the app keeps it open, it comes back after 200.
  The library's own: Base gives no gesture for the drawer. The thresholds are Telegram's swipe back, see
  [Motion](../foundations/motion.md#the-feel-of-telegram).

## Accessibility

- `closeLabel` is the name of the close button for screen readers. By default it is `BaseStrings.close`, "Close".
- If you hide the close button, offer another visible way to close, such as a "Done" button.
- Say what opened: `modifier = Modifier.semantics { paneTitle = "Filters" }`. Without it TalkBack says the name of the app. Start the
  content with a `Heading`, which is what VoiceOver reads first.
