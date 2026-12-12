# Feedback and status

How to pick the right component to tell people what happens, what worked, what failed and what to do next.

Sources: https://base.uber.com/6d2425e9f/p/48c92c, https://base.uber.com/6d2425e9f/p/51dcce

## First question: who started it?

| Kind of message | Started by | How often | Use |
|---|---|---|---|
| System: no connection, maintenance, update required | The system. It concerns the whole app | Rarely | [SystemBanner](../components/system-banner.md) |
| Feedback: "Address added", "Copied", "Saved to favorites" | An action of the person | After most actions that create, read, change or delete something | [Snackbar](../components/snackbar.md), on tablets also [Toast](../components/toast.md) |
| Engagement: an offer, news, a tip, the state of one feature | The system or another person | Within limits | [Tooltip](../components/tooltip.md), [Banner](../components/banner.md), [Card](../components/card.md), [MessageCard](../components/message-card.md), [EmptyState](../components/empty-state.md), [Dialog](../components/dialog.md) |

Engagement covers three things: offers (a new service, a discount, an ad), information (directions, points and
subscriptions, events, changed fees or terms), and teaching (first steps, a new feature).

## Compare the components

| Component | Blocks the screen | Where, and how long | Actions |
|---|---|---|---|
| [Tooltip](../components/tooltip.md) | no | Floats next to an element. Goes away by itself or is dismissed | Dismiss, or open a related place, optional |
| [Snackbar](../components/snackbar.md) | no | Floats at the top. Goes away by itself | One, optional: "Undo", "See all" |
| [Banner](../components/banner.md) | no | In the page. Stays until dismissed or solved | Dismiss or one action, optional |
| [SystemBanner](../components/system-banner.md) | no | Above all screens, pushes the content down. Stays until dismissed or solved | Up to 2, optional |
| [Card](../components/card.md) | no | In a feed. Stays until it was shown often enough or the cause is gone | Dismiss and an action, optional |
| [MessageCard](../components/message-card.md) | no | Same as a card, for campaigns | One action |
| [EmptyState](../components/empty-state.md) | no | In place of the content, after loading, when there is nothing to show | One, optional: "Add an address" |
| [Dialog](../components/dialog.md) | yes | Over the screen until the person answers | Required |

## Pick by situation

| Situation | Use |
|---|---|
| Content loads for the first time | [Placeholder](../components/placeholder.md) in the shape of the content, in a `PlaceholderGroup` |
| An action runs after a tap | `loading = true` on the [Button](../components/button.md) |
| Longer work the person started, while they go on | [Snackbar](../components/snackbar.md) with `loading = true`, then one with the result |
| Progress of a known length | [ProgressBar](../components/progress-bar.md), or [ProgressCircle](../components/progress-circle.md) |
| Progress through named stages, such as an order | [ProgressSteps](../components/progress-steps.md) |
| An action worked | [Snackbar](../components/snackbar.md) |
| An action worked, and the person should know what comes next | [Banner](../components/banner.md) with `Status.Positive` |
| A deletion that can be taken back | Delete at once and show a snackbar with "Undo" |
| A deletion that cannot be taken back | [Dialog](../components/dialog.md) with `destructive = true`, before it happens |
| One field is wrong | `FieldStatus.Error` and a hint on the field, see [Forms](forms.md) |
| Several fields are wrong | One banner with `Status.Negative`, and the error state on each field |
| An action failed and can be tried again | [Snackbar](../components/snackbar.md) with "Retry" |
| A page failed to load | [EmptyState](../components/empty-state.md) with what happened and a "Try again" button |
| Something may go wrong soon, on this page | [Banner](../components/banner.md) with `Status.Warning` |
| Nothing works without a connection | [SystemBanner](../components/system-banner.md) with `Status.Negative` |

## Code

A page that loads, shows its content, is empty, or fails:

```kotlin
// top level
sealed interface Trips {
    data object Loading : Trips
    data object Failed : Trips
    data class Ready(val names: List<String>) : Trips
}

@Composable
fun TripList(trips: Trips, onRetry: () -> Unit, onPlan: () -> Unit) {
    val transitions = BaseTheme.transitions
    AnimatedContent(trips, transitionSpec = { transitions.loaded() }) { state ->
        when (state) {
            Trips.Loading -> PlaceholderGroup(label = "Loading trips") {
                Column(Modifier.padding(16.dp), Arrangement.spacedBy(24.dp)) {
                    repeat(4) { TextPlaceholder(Modifier.fillMaxWidth()) }
                }
            }
            Trips.Failed -> EmptyState(
                title = "Your trips did not load",
                description = "Check your connection, then try again",
                artwork = { StatusBadge(Status.Negative) },
                action = { SmallAction("Try again", onRetry) },
            )
            is Trips.Ready -> if (state.names.isEmpty()) {
                EmptyState(
                    title = "No trips yet",
                    description = "Trips you plan show up here",
                    action = { SmallAction("Plan a trip", onPlan) },
                )
            } else {
                LazyColumn { items(state.names.size) { ListItem(state.names[it], divider = it < state.names.lastIndex) } }
            }
        }
    }
}

@Composable
private fun SmallAction(text: String, onClick: () -> Unit) {
    Button(text, onClick, kind = ButtonKind.Secondary, size = ButtonSize.Small, shape = ButtonShape.Rounded)
}
```

## Rules

- MUST match the strength of the message to how serious it is. Use a placeholder or a snackbar for small things. Use a modal
  dialog only for critical ones.
- MUST NOT rely on one sense alone. Add text or an icon to color, and text to sound and vibration. People may have the sound
  off, be hard of hearing, look away or use a screen reader.
- SHOULD give feedback after most actions that create, change or delete something.
- MUST tell people how to fix an error, next to the place where it happened.
- MUST warn with a [Dialog](../components/dialog.md) or a [Banner](../components/banner.md) before an action with a high
  risk.
- MUST show one snackbar and one dialog at a time, and SHOULD show one banner at a time.
- MUST NOT use a snackbar or toast for something the person must not miss. Both go away by themselves.
- MUST NOT use a system banner or a snackbar for offers.
- SHOULD keep vibration and sound for special moments, such as a payment that went through. See
  [Haptics](../foundations/haptics.md).

## Channels

| Channel | Examples |
|---|---|
| Visual | A change of layout, a state, a small animation |
| Haptic | A short vibration, resistance while dragging |
| Audio | A short sound for a confirmation or a critical alert |

For the wording see [Messages](../content/messages.md).
