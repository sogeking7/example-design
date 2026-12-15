# Sliding button

A button that people slide instead of tap, to prevent accidents. Code: `SlidingButton` in `io.baseui.components`. Base status: v1.0.

Source: https://base.uber.com/6d2425e9f/p/3800ec

## Use it for

- An action that is costly or cannot be undone: paying, calling an emergency number.
- The last step of a long flow where the primary button is always in the same place and people tap without looking, such as completing a trip.

## Use something else

| Need | Use |
|---|---|
| An action that is not critical, such as "Continue" | [Button](button.md) |
| Deleting data | [Button](button.md) with a danger kind and a [Dialog](dialog.md) |
| A large screen with a mouse | [Button](button.md). Sliding is for phones and tablets only |

## Code

```kotlin
var paying by remember { mutableStateOf(false) }
var failed by remember { mutableStateOf(false) }

SlidingButton(
    text = "Slide to pay",
    onComplete = {
        failed = false
        paying = true // Start the request here. When it ends, set paying to false, and failed to true if it went wrong.
    },
    loading = paying,
    failed = failed,
    // Screen reader users double-tap, so they hear the action without "Slide to".
    actionLabel = "Pay",
)
```

`failed = true` moves the handle back so that people can try again. Show a message too, and set it to false in `onComplete`.

`slideBackAfterMillis` moves the handle back after a success, for an action that can be repeated. Leave it out and the button stays completed.

`completed = true` shows the completed look at rest, without a slide and without a vibration, for a step that is already done
when people come back to the screen. It takes no slides then. Set it to false and the handle slides back to the start. The
Figma file shows the look ("Complete"); showing it at once, without a vibration, and the slide back are the library's own:

```kotlin
var paid by remember { mutableStateOf(false) }

SlidingButton(
    text = "Slide to pay",
    onComplete = { paid = true },
    completed = paid,
    actionLabel = "Pay",
)
```

## Anatomy

All parts are required: the base, the label, the handle and the arrow in it. The arrow is the only icon. MUST NOT be replaced.

## Variants

| `SlidingButtonThreshold` | The action runs after the handle has moved | Use for |
|---|---|---|
| `Low` | more than 20% of the width | People with motor disabilities and older people |
| `High` (default) | more than 80% of the width | Users who can slide precisely. It prevents more accidents |

It fits in a [ButtonDock](button-dock.md), in place of the primary button.

| `SlidingButtonColor` | Handle | Arrow, and label when completed |
|---|---|---|
| `Primary` (default) | `backgroundInversePrimary` | `contentInversePrimary` |
| `Accent` | `backgroundAccent` | `contentOnColor` |
| `Negative` | `backgroundNegative` | `contentOnColor` |
| `Positive` | `backgroundPositive` | `contentOnColor` |

Pass one with `color`. MUST NOT use any other color.

## Rules

- MUST be used only for critical actions. Otherwise it makes the screen harder for no reason.
- MUST be the last step, not a step in the middle.
- MUST NOT be used with a mouse or trackpad as the main input.
- MUST keep the handle in a strong color that stands out from the base. MUST NOT swap the colors or give it the gray of a secondary button.
- MUST NOT change the size of the handle, the arrow or the base on their own. Base and handle always have the same height. Not in the library: other sizes of the whole button.
- SHOULD prefer `Low` if your users may find it hard to slide precisely.

## Content

- Write "Slide to" and the action when people need to be told: "Slide to unlock". MUST NOT write "Swipe": a swipe is a gesture for moving between screens.
- A plain action works too when the arrow is clear enough: "Confirm payment".
- Keep the label short. With enlarged text or a long translation it grows and wraps onto more lines instead of being cut, as Base's [Text resizing](../accessibility/text-resizing.md) page asks. The button then gets taller.

## Specs

| Part | Value |
|---|---|
| Height | 56, for base and handle. Taller when the label wraps; the handle stays as high as the base |
| Handle | 56 x 56 |
| Corner radius | 12, for base and handle |
| Arrow | 24, with 16 around it |
| Label | `labelLarge`, centered in the space next to the handle, with at least 16 on both sides |
| Base color | `backgroundSecondary`. One label on the page says `backgroundTertiary`, but all its pictures and the Figma file show this one |
| Handle and arrow color | see Variants |
| Label color | `contentPrimary` |

## States

| State | Look |
|---|---|
| Touched | the handle moves 16 forward, as a hint that it slides. Not with reduced motion. It takes 200 on the curve (0.2, 0.8, 0.4, 1) of Base Web, the library's own: Base gives only the 16 |
| Dragging | the handle color fills the way it has moved. Label `contentStateDisabled`. Figma's "On drag" state; it shows only while a finger slides, the library has no parameter for it |
| Completed | the handle color fills the button, the label is centered in it in the color of the arrow, the arrow stays at the end, 20 from the edge, as Figma's "Complete" state shows. It stays after a slide without `slideBackAfterMillis`, or while `completed = true` |
| Loading (`loading = true`) | the button is filled, a spinner of 24 with a stroke of 3 replaces the label and the arrow. Moving arc `backgroundAccent`, track light gray. On `SlidingButtonColor.Accent` the arc is white and the track white at 30%, the library's own: Base shows the black button only |
| Disabled | base `backgroundStateDisabled`, label and arrow `contentStateDisabled`, no handle color, the label centered in the whole button |
| Focused with a keyboard | outline 3 in `borderAccent` |
| Content still loading | a [Placeholder](placeholder.md), 56 high with a radius of 12 (`BaseRadius.radius12`) |

## Behavior

- People drag the handle. Past the threshold the action runs and the handle moves to the end by itself. Let go earlier, and it slides back.
- In right-to-left layouts it slides from right to left.
- Vibration: one light tap when the handle is touched, the success pattern when the action has worked, the failure pattern after the button has moved back. The library plays them: success right after the slide, or when `loading` ends, and failure for `failed`. Base gives these patterns for iOS only: playing them on Android too is the library's own. On Android the touch feedback of the phone must be on.
- On wide screens it follows the width rules of [Button](button.md).

## Accessibility

- With a screen reader or a keyboard it works like a normal button: one activation, no sliding.
- VoiceOver reads the action, then "Button". TalkBack adds "Double tap to activate".
- The spoken name MUST NOT contain "Slide": sliding does something else while a screen reader is on. Pass the plain action as `actionLabel`; without it the whole `text` is read.
- While it loads it is read as "Loading" and disabled, after it is completed as disabled. "Loading" follows Base 2.0. The word disabled is the library's own: the page gives nothing for these states, and Base 2.0 does not read a loading button as disabled. Tell people the result in a message or on the next screen.
