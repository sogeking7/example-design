# Empty state

Fills a screen or section that has nothing to show: says why and offers the next step. Code: `EmptyState` in
`io.baseui.components`. Base status: current, v1.0.

Source: https://base.uber.com/6d2425e9f/p/402ac7

## Use it for

- First use: no trips, orders or messages yet.
- Success and cleared states: the inbox is read, the form is sent, all money is paid out.
- Failure: the server does not answer, a page does not exist, a search or filter finds nothing.

## Use something else

| Need | Use |
|---|---|
| Content is on its way | [Placeholder](placeholder.md) or [Spinner](progress-circle.md) |
| A system message, such as planned maintenance | [SystemBanner](system-banner.md) or [Banner](banner.md) |
| Feedback after an action, such as "Address saved" | [Snackbar](snackbar.md) |
| One part of a filled screen has a problem | [Banner](banner.md) |

## Code

```kotlin
// top level
@Composable
fun NoTripsYet(illustration: Painter, onPlan: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        EmptyState(
            title = "Once you take a trip, it shows up here",
            description = "You will find the route, the price and the receipt of each trip.",
            artwork = { Image(illustration, contentDescription = null, Modifier.size(64.dp)) },
            action = {
                Button("Plan a trip", onPlan, kind = ButtonKind.Secondary, size = ButtonSize.Small, shape = ButtonShape.Rounded)
            },
        )
    }
}
```

From loading to a result, with the standard fade:

```kotlin
// top level
sealed interface TripsState {
    data object Loading : TripsState
    data object Failed : TripsState
    data class Ready(val trips: List<String>) : TripsState
}

@Composable
fun TripsScreen(state: TripsState, onRetry: () -> Unit) {
    val transitions = BaseTheme.transitions
    AnimatedContent(state, Modifier.fillMaxSize(), transitionSpec = { transitions.loaded() }, contentAlignment = Alignment.Center) {
        when (it) {
            TripsState.Loading -> EmptyState("Getting your trips...", artwork = { Spinner(size = ProgressCircleSize.XLarge) })
            TripsState.Failed -> EmptyState(
                title = "We could not get your trips",
                description = "Check your connection and try again.",
                artwork = { StatusBadge(Status.Negative) },
                action = {
                    Button(
                        "Try again",
                        onRetry,
                        kind = ButtonKind.Secondary,
                        size = ButtonSize.Small,
                        shape = ButtonShape.Rounded,
                        leading = { Icon(MaterialSymbols.Rounded.Refresh, contentDescription = null) },
                    )
                },
            )
            is TripsState.Ready -> LazyColumn { items(it.trips) { trip -> ListItem(trip) } }
        }
    }
}
```

## Anatomy

| Part | Needed | Notes |
|---|---|---|
| Artwork | no | Badge illustration, 64 by default. Other illustrations and sizes are allowed. A `Spinner` or `ProgressCircle` while loading |
| Headline | yes | `title` |
| Paragraph | recommended | `description` |
| Button | recommended | `action`. May have an icon before the label |

## Variants

| Case | Artwork | Code |
|---|---|---|
| First use | Badge in black, or an illustration of the content | your illustration |
| Success | Green | `StatusBadge(Status.Positive)` |
| Warning | Yellow | `StatusBadge(Status.Warning)` |
| Failure | Red | `StatusBadge(Status.Negative)` |

## Rules

- MUST say why the screen is empty or what to do to fill it.
- MUST NOT be a dead end. Offer an action. When there is none to offer, say in the text what will happen or what to do next.
- MUST be centered in its container, at every screen size.
- MUST NOT use an icon of the interface or an animation as artwork: use a badge or a mid-size illustration. The badges and
  illustrations of Base are not part of the library, only `StatusBadge` is. Use your own.
- SHOULD show what the problem or the solution is in the artwork. Pure decoration is fine when it does not distract.
- SHOULD use one button. Two are possible when there are two sensible next steps.
- SHOULD change the text when it is not the first time that the screen is empty.

## Content

- Headline: one line. A phrase or a sentence, not a question and not a bare label such as "No orders". A command is fine if
  it is not pushy. No period at the end, and hardly ever an exclamation mark.
- Paragraph: 1 or 2 short sentences with a period. Adds to the headline, does not repeat it: what will appear here and what
  makes it appear. Future tense is fine.
- Tone: friendly and encouraging, the app works as it should. First use and success leave room for a light touch.
- Button: a verb and its object, such as "Create a profile" and not "Profile". With nothing to do: "OK", "Got it" or "Back".

| Do | Don't | Why |
|---|---|---|
| "You have not saved any places yet" / "Tap the heart on a place and it will show up here." | "No saved places" / "You have no saved places." | Label as headline, text repeats it |
| "Add something to start your cart" / "Items you pick in a store will wait here." | "Nothing in your cart" | Sounds harsh, offers no step |
| "You are all caught up" / "We will let you know about new messages." | "Inbox empty" | Cold, no idea of what comes next |

## Specs

| | Below 600 | 600 to 1135 | 1136 and wider |
|---|---|---|---|
| Width | container, 36 margin on each side | 472, 36 inside on each side | 536, 36 inside on each side |
| Headline | `headingXSmall` | `headingSmall` | `headingMedium` |
| Paragraph | `paragraphMedium` | `paragraphMedium` | `paragraphLarge` |
| Button | small | small | medium |

| Part | Value |
|---|---|
| Padding | 36 on all sides |
| Artwork | 64 x 64. Give your own picture this size, `StatusBadge` has it |
| Artwork to headline | 16 |
| Headline to paragraph | 12 |
| Paragraph to button | 12 to the 48 high touch area, so 18 to a small button |
| Button to the bottom edge | 36 from the 48 high touch area, so 42 below a small button |
| Text | `contentPrimary`, centered |
| Button | small, rounded, `Secondary` |
| Badge | fill `backgroundAlwaysDark`, icon `contentOnColor`, ring `backgroundPositive`, `backgroundNegative`, `backgroundWarning`, or `backgroundTertiary` for the neutral one |

The library picks width and text styles by the width of the container, not by the width of the screen as Base does (the
library's own rule), and centers the block from side to side. Two things stay with you: center it from top to bottom, as in
the code above, and pass `size = ButtonSize.Medium` to the button from 1136 on.

## Behavior

- A loading state may come first. When loading ends, the empty state fades in over 500 ms, linear:
  `BaseTheme.transitions.loaded()`.
- Progress can end in an empty state, a failure or a success.
- Headline and paragraph wrap. The site allows a line limit. Not in the library.

## Accessibility

- Reading order: artwork, headline, paragraph, button. The headline is a heading for screen readers.
- Artwork that only repeats the text gets `contentDescription = null`. Artwork that adds something gets a short label, such
  as "Calendar".
- `StatusBadge` has no label. The headline has to name the result.
