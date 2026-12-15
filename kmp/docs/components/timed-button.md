# Timed button

A large button with a countdown that presses itself when the time is up. Code: `TimedButton` in `io.baseui.components`. Base status: current, v1.0.

Source: https://base.uber.com/6d2425e9f/p/81070d

## Use it for

Use it rarely, for a screen that needs attention right now:

- An offer with a time limit, next to a way to decline it.
- Confirming a step that people know well and almost never decline.
- Limiting how often an action can be repeated, such as sending an email again.
- A short time to undo something that has just been started.

## Use something else

| Need | Use |
|---|---|
| An action without a time limit | [Button](button.md) |
| An action that must not happen by accident | [SlidingButton](sliding-button.md) |
| A message that goes away by itself | [Snackbar](snackbar.md) |

## Code

```kotlin
var duration by remember { mutableLongStateOf(30_000L) }

ButtonDock {
    // Runs once: on tap, or after 30 seconds.
    TimedButton("Accept offer", durationMillis = duration, onClick = { }, modifier = Modifier.fillMaxWidth())
    // A new duration starts the countdown again.
    Button("I need more time", { duration += 15_000L }, Modifier.fillMaxWidth(), ButtonKind.Tertiary, ButtonSize.Large)
}
```

A disabled timed button only shows the time until an action is possible again:

```kotlin
var canResend by remember { mutableStateOf(false) }

if (canResend) {
    Button("Resend email", { canResend = false }, Modifier.fillMaxWidth(), size = ButtonSize.Large, kind = ButtonKind.Primary)
} else {
    TimedButton(
        text = "Resend email",
        durationMillis = 30_000L,
        onClick = { canResend = true },
        modifier = Modifier.fillMaxWidth(),
        enabled = false,
    )
}
```

`paused = true` holds the countdown, for example while another screen covers the button. `loading = true` holds it too and shows a spinner. Holding it while loading is the library's own: Base does not say what the countdown does then.

When the action takes a moment, set `loading` in `onClick`:

```kotlin
var accepting by remember { mutableStateOf(false) }

TimedButton(
    "Accept offer",
    durationMillis = 30_000L,
    onClick = { accepting = true },
    modifier = Modifier.fillMaxWidth(),
    loading = accepting,
)
```

`interactionSource` gets the presses and the keyboard focus of the button, as in [Button](button.md). A source that gives each
new listener a press shows the pressed look without a finger, as the catalog does for Figma's "Pressed" state:

```kotlin
import androidx.compose.foundation.interaction.MutableInteractionSource

// Read it with presses.collectIsPressedAsState(), for example.
val presses = remember { MutableInteractionSource() }

TimedButton(
    "Accept offer",
    durationMillis = 30_000L,
    onClick = { },
    modifier = Modifier.fillMaxWidth(),
    interactionSource = presses,
)
```

## Anatomy

| Part | Required | Notes |
|---|---|---|
| Container | yes | Same shape as a large rectangular [Button](button.md) |
| Label | yes (`text`) | What happens on tap or at the end |
| Timer | yes | Added after the label: "Accept offer (0:19)" |
| Progress layer | yes | Shows the time that is left |
| Leading and trailing icon | no (`leading`, `trailing`) | 24, `contentDescription = null` |

## Rules

- MUST be used only for optional flows. Doing nothing MUST NOT harm anyone or cost them anything.
- MUST give at least 15 seconds. 15 to 20 is the least people need to read; below 10 causes mistakes.
- SHOULD use one of these durations: 30 seconds (short), 45 (medium), 75 (long).
- MUST show the numbers, not only the moving layer. The library always does.
- MUST keep the screen with the button visible for the whole countdown.
- MUST let people act before the time is up. A tap and a timeout do the same thing.
- SHOULD offer a way to get more time, such as "I need more time", or a setting that makes timers longer or turns them off.
- SHOULD use a normal `Button` the first time people meet the question, with a "Remember my selection" checkbox. Use the timed button with the remembered choice from the next time on, and offer a place to change it.
- MUST NOT put the label and the timer on two lines on purpose. Two lines are only for translations and enlarged text: the library wraps by itself when the text does not fit.

People with motor, vision, hearing or cognitive disabilities need more time than you think: to find the button, to hear the screen read aloud, to understand the text.

## Content

- Same as [Button](button.md): a verb and an object, 1 to 3 words. Do not write the time into `text`.

## Specs

| Part | Value |
|---|---|
| Height | 56 |
| Padding | 20 at the sides, as in every large [Button](button.md). The page shows 16 |
| Corner radius | 12 |
| Text | `labelLarge`, centered, label and timer together, timer as `(m:ss)` |
| Icon | 24 |

| State | Look |
|---|---|
| Enabled | the time that has passed, from the start edge: `backgroundInversePrimary`. The rest: the same color with a 20% `backgroundPrimary` layer. Text `contentInversePrimary` |
| Pressed | the whole button: `backgroundInversePrimary` with a 20% white layer, at once. The time still to go has this layer already, so only the part that has passed gets lighter. It stays for at least 200, so a quick tap shows too, and fades in 100 after the finger lifts. The 200 and the 100 are the library's own: Base gives no timing |
| Disabled | container `backgroundStateDisabled`, text `contentStateDisabled`, no progress layer |
| Focused with a keyboard | outline 3 in `borderAccent` |
| Loading | container `backgroundInversePrimary` with a spinner of 24 instead of the text, before and after the tap |
| Content still loading | a [Placeholder](placeholder.md), 56 high with a radius of 12 (`BaseRadius.radius12`), until the button can start |

## Behavior

- The countdown starts as soon as the button appears.
- The dark part grows from start to end until it fills the button. In right-to-left layouts it grows from the right, the library's own: Base shows left to right only.
- At 0 the action runs once, as if people had tapped. After a tap the countdown stops and the whole button turns `backgroundInversePrimary`, as when the time is up. It keeps its colors but takes no more taps, and screen readers say that it is dimmed. With `loading = true` it shows the spinner instead. This lasts until `durationMillis` changes, so leave the screen or replace the button. This look and behavior after the tap are the library's own: Base only says that a tap and the end of the time run the same action.
- `kind` is `Primary` by default. Keep it: the page shows no other.
- On wide screens it follows the width rules of [Button](button.md).

## Accessibility

- The spoken name is `text` without the time. The time that is left is the state: "Accept offer, 19 seconds remaining, Button". On iOS it is the real time with the trait "Updates frequently", so VoiceOver reads it again by itself, more often near the end, as Base asks.
- The library also says the time by itself, more often near the end: every 30 seconds, every 10 in the last 30 and every 5 in the last 10. It says the real time at that moment, so a button of 45 seconds is read as "45 seconds remaining". The steps are the library's own: Base only says that the time is read more often near 0.
- TalkBack: a live region speaks each change, so on Android the state changes only at these steps. Between them it keeps the time of the last step.
- Base's TalkBack line is "Join Shared ride, Button. Tap to accept", with the action label "Tap to accept". The library sets the
  action label "accept", so TalkBack says "Double-tap to accept". It also reads the time on Android, since Base asks that
  screen reader users get the countdown.
- Translate the words once for the app: `BaseTheme(strings = BaseStrings(secondsLeft = { ... }, accept = ...))`.
- A disabled timed button says the time that is left too, so people know when the action is possible again.
- Give screen reader users extra time: they need to hear the whole screen first.
