# Haptics

Short vibrations that people feel as an answer to a touch. Base status: the page of the site is not public, so this guide holds only what other pages say.

Source: https://base.uber.com/6d2425e9f/p/3800ec (Sliding button), https://base.uber.com/6d2425e9f/p/51dcce (Feedback and status)

## Use it for

- Special moments and those that matter a lot: a payment goes through, a trip is confirmed.

## Use something else

| Need | Use |
|---|---|
| Feedback for an ordinary tap | the pressed state, built into each component |
| Tell that something is done | [Snackbar](../components/snackbar.md) or [Banner](../components/banner.md) |

## Code

`SlidingButton` has haptics built in. For your own component use the haptic feedback of Compose:

```kotlin
import androidx.compose.ui.hapticfeedback.HapticFeedbackType

fun confirmPickup() {}

val haptics = LocalHapticFeedback.current
Button(
    text = "Confirm pickup",
    onClick = {
        haptics.performHapticFeedback(HapticFeedbackType.Confirm)
        confirmPickup()
    },
    kind = ButtonKind.Primary,
)
```

## Specs

| Moment in `SlidingButton` | The site, for iOS | `HapticFeedbackType` in the library |
|---|---|---|
| A finger touches the handle | one short nudge | `VirtualKey` |
| The request succeeded | the success pattern of iOS | `Confirm` |
| The request failed, after the handle went back | the failure pattern of iOS | `Reject` |

On Android the vibration depends on the phone and on the touch feedback setting. The person may have turned it off.

## Rules

- MUST keep haptics and sound for a few moments of high value.
- MUST NOT use a vibration as the only sign. Show the same thing with text, an icon or color too. People may have turned vibration off or may not feel it.
- MUST play the failure pattern only after the control is ready to be used again.

## Related

[Sliding button](../components/sliding-button.md), [Feedback and status](../patterns/feedback-and-status.md), [Motion](motion.md)
