# Stepper

Raises or lowers a small whole number with a minus and a plus button. Code: `Stepper` in `io.baseui.components`. Base
status: v1.0.

Source: https://base.uber.com/6d2425e9f/p/53dd73

## Use it for

- Counts with a known minimum and maximum: passengers, items in a cart, bags.
- Numbers that change by the same step each time.

## Use something else

| Need | Use |
|---|---|
| A large range of values | [Slider](slider.md) |
| One value from a list | [Select](select.md) |
| A time | [TimePicker](time-picker.md) |
| A number people know exactly, or with decimals | [TextField](text-field.md) |
| A whole number in a form, that people may also type | [StepperField](stepper-field.md) |

## Code

```kotlin
var passengers by remember { mutableStateOf(1) }

ListItem(
    text = "Passengers",
    description = "Maximum 6",
    leading = { Icon(MaterialSymbols.RoundedFilled.Group, contentDescription = null) },
    trailing = {
        Stepper(
            value = passengers,
            onValueChange = { passengers = it },
            label = "Passengers",
            range = 1..6,
        )
    },
)
```

- `label` is not visible. It is the name for screen readers. Put the visible name in the row.
- `step` changes the value by more than one: `range = 0..50, step = 5`. Make the range a multiple of the step.
- `valueText` changes the number on screen and in speech: `valueText = { "$it kg" }`.
- `enabled = false` turns off the whole stepper. The button at a limit turns off by itself.

## Anatomy

A minus button, the value, a plus button. All three are required.

## Rules

- MUST have a minimum and a maximum. Set `range` to the real limits; the default of 0 to 99 is seldom right.
- MUST use whole numbers. MUST NOT use decimals such as 73.6.
- MUST keep one step size for the whole range.
- SHOULD start at the value that most people choose.
- MUST have a visible label next to it that says what is counted (the library's own rule).
- SHOULD tell the limit in text when people can hit it: "Maximum 6" (the library's own rule).
- SHOULD stay at three digits or fewer.

## Specs

| Part | Value |
|---|---|
| Buttons | 36 x 36 circles (small button), icon only |
| Touch target of each button | 48 x 48 |
| Space between button and value | 16 |
| Value | `labelLarge`, one line |
| Width of the value | at least 24, the library's own |
| Placeholder | 139 x 48 |

## States

| State | Button | Value |
|---|---|---|
| Enabled | fill `backgroundTertiary`, icon `contentPrimary` | `contentPrimary` |
| At the minimum | minus: fill `backgroundStateDisabled`, icon `contentStateDisabled`. Plus stays enabled | `contentPrimary` |
| At the maximum | plus disabled, minus enabled | `contentPrimary` |
| Disabled | both disabled | `contentStateDisabled` |
| Focused | one outline of 3 in `borderAccent` around the whole stepper, not around each button, corners of 8 as in Base's picture | `contentPrimary` |
| Loading | the whole stepper is replaced by one placeholder | - |

The page names `backgroundSecondary` for enabled buttons in its state list, and `backgroundTertiary` in its specs and pictures.
Use `backgroundTertiary`: it keeps enabled and disabled buttons apart.

```kotlin
Placeholder(Modifier.size(139.dp, 48.dp))
```

## Behavior

- Left button lowers, right button raises the value, one step per tap. The value changes at once.
- The button turns off at the limit. The value never leaves the range.
- The stepper is as wide as its content and can grow to the width of its container. A value that still does not fit is cut
  with "...".
- In right-to-left layouts minus is on the right and plus on the left (the library's own).

## Accessibility

- The stepper is one adjustable element, not three. People change the value with a swipe or the volume keys.
- The name says what is counted, the value has its unit: name "Passengers", value "1 passenger". Screen readers get the text on
  screen; to say more than it shows, set the state:

```kotlin
var bags by remember { mutableStateOf(1) }

Stepper(
    value = bags,
    onValueChange = { bags = it },
    label = "Bags",
    modifier = Modifier.semantics { stateDescription = if (bags == 1) "1 bag" else "$bags bags" },
    range = 0..4,
)
```

- VoiceOver: "Passengers, 1 passenger, Adjustable, Swipe up or down with one finger to adjust the value".
- TalkBack: "Passengers, 1 passenger, Slider, Use volume keys to adjust".
- One swipe, or one press of a volume key, changes the value by one `step`. The up and down keys of a keyboard do the same, the
  library's own: Base gives no keys.
- "Increase" and "Decrease" are also in the list of actions of the screen reader. Translate them once for the app with
  `BaseTheme(strings = BaseStrings(increase = ..., decrease = ...))`, or pass `increaseLabel` and `decreaseLabel`.
