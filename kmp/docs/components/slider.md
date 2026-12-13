# Slider

Lets people pick a number, or a range of numbers, between a minimum and a maximum. Code: `Slider` (one knob) and
`RangeSlider` (two knobs) in `io.baseui.components`. Base status: v1.0.

Source: https://base.uber.com/6d2425e9f/p/30cac1

## Use it for

- A value that is easier to feel than to type: brightness, temperature, price limit, duration.
- A choice where people gain from seeing the effect while they change the value.
- A lower and an upper limit together, such as a price range: `RangeSlider`.

## Use something else

| Need | Use |
|---|---|
| A small whole number changed one by one, such as passengers | [Stepper](stepper.md) |
| Two to five named options | [SegmentedControl](segmented-control.md) or [RadioGroup](radio.md) |

## Code

```kotlin
// Continuous, with icons for the two ends.
var brightness by remember { mutableStateOf(0.5f) }

Slider(
    value = brightness,
    onValueChange = { brightness = it },
    description = "Brightness",
    leading = { Icon(MaterialSymbols.Rounded.Light_mode, contentDescription = null, size = 24.dp) },
    trailing = { Icon(MaterialSymbols.RoundedFilled.Light_mode, contentDescription = null, size = 24.dp) },
)
```

```kotlin
// Fixed stops, with a label and the live value above and the end values below.
var hours by remember { mutableStateOf(5f) }

Column {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), Arrangement.spacedBy(16.dp)) {
        Text("Rental time", Modifier.weight(1f), style = BaseTheme.typography.labelMedium)
        Text("${hours.toInt()} hr", style = BaseTheme.typography.labelMedium)
    }
    Slider(
        value = hours,
        onValueChange = { hours = it },
        description = "Rental time",
        valueRange = 1f..10f,
        steps = 9, // nine segments: 1 to 2, 2 to 3, ...
        label = { "${it.toInt()} hr" },
    )
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), Arrangement.SpaceBetween) {
        Text("1 hr", style = BaseTheme.typography.labelMedium)
        Text("10 hr", style = BaseTheme.typography.labelMedium)
    }
}
```

```kotlin
// top level
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState

// Your own source hears the knob: here a hint below the slider shows only while the knob is in use.
@Composable
fun VolumeSlider(volume: Float, onVolumeChange: (Float) -> Unit) {
    val knob = remember { MutableInteractionSource() }
    val pressed by knob.collectIsPressedAsState()
    val dragged by knob.collectIsDraggedAsState()
    Column {
        Slider(volume, onVolumeChange, "Volume", interactionSource = knob)
        if (pressed || dragged) Text("Release to set the volume", Modifier.padding(horizontal = 16.dp))
    }
}
```

```kotlin
// A range.
var price by remember { mutableStateOf(20f..70f) }

RangeSlider(
    value = price,
    onValueChange = { price = it },
    startDescription = "Minimum price",
    endDescription = "Maximum price",
    valueRange = 0f..100f,
    steps = 10,
    label = { "$${it.toInt()}" },
)
```

- `steps` counts the segments between the stops, not the stops. `0` means continuous.
- The slider fills the width and already has 16 of space on both sides. MUST NOT add the screen margin again.
- `label` formats the bubble and the value that screen readers say. Without it there is no bubble and they say a percentage.
- `interactionSource` (in a range `startInteractionSource` and `endInteractionSource`) gets the presses, drags and focus of a
  knob. While it holds a press or a drag, the knob shows its state in use: dark, with the bubble if there is a `label`. The
  catalog uses this to show the Figma knobs Active and Active + value held still. A disabled knob ignores it.
- `onValueChangeFinished` is the place to save the value or load results. It runs after every drag, tap, key press and swipe of a
  screen reader.

## Anatomy

- Track: a base line over the full width, and an active line on top of it.
- Knob: one, or two for a range.
- Optional: an icon at the start (lowest value) and at the end (highest value).
- Optional: gaps in the track that show the stops.
- Optional: a value bubble above the knob, connected with a stem. Only while the knob is in use.

## Variants

| Variant | When | Code |
|---|---|---|
| Continuous | subjective or fine values: brightness, volume | `steps = 0` |
| Discrete (segments) | known stops: 1 hr, 2 hr, 3 hr | `steps` = number of segments |
| Range | minimum and maximum together | `RangeSlider` |
| Icons | the ends are easier to show than to name | `leading`, `trailing` |
| Value bubble | the exact value matters | `label` |

## Rules

- MUST have context: a label, or icons at both ends, or both. A bare track with a knob MUST NOT be used.
- MUST NOT show stops for a subjective range. "Cooler / warmer" is continuous.
- MUST place the lowest value at the start and the highest at the end: left to right in English, right to left in Arabic.
- SHOULD show the effect at once: update the value text, the price or the preview in `onValueChange`.
- SHOULD show the current value as text when people need to know it: at the end of the label row, in the bubble, or below.
- SHOULD show the full set of options: minimum, maximum and, with few stops, the value of each stop below the track.

## Content

- Label: three words or fewer, sentence case: "Opacity", "Max delivery fee". Not "Opacity For Your Image".
- A longer label wraps to the next line. The value stays on the first line.
- Give the value its unit: "50%", "5 hr", "$20". The last stop can be open: "$7+".

## Specs

| Part | Value |
|---|---|
| Height | 48 |
| Space at both ends | 16 |
| Knob | 28 x 28, round |
| Track | 2 high, outer ends round |
| Icons | 24 x 24, 16 to the track, 16 to the edge |
| Stops | gap of 4 in the track; the knob sits on the center of the gap |
| Track beyond the first and last stop | 14, so the knob never leaves the track |
| Bubble | 48 high, fully round, 16 on both sides of the text, one line of `labelMedium`, no shadow |
| Stem | 4 wide, 20 between bubble and knob |

| Part | Token |
|---|---|
| Knob | `contentOnColor` |
| Knob in use | `contentPrimary` |
| Active track | `borderSelected` |
| Base track | `borderOpaque` |
| Icons | `contentPrimary` |
| Bubble and stem | `backgroundInversePrimary`, text `contentInversePrimary` |
| Knob shadow | three layers: 0 3 8 black 15%, 0 1 1 black 16%, 0 3 1 black 10%. The library's own values: Base draws a shadow but gives none |

## States

| State | Look |
|---|---|
| Enabled | light knob with shadow, active track up to the knob |
| In use, from the moment of the touch | dark knob with shadow, and the bubble if there is one. In a range only the touched knob changes. Figma "Control" 13604:111951: Knob=Active, and Active + value with the bubble. Also while the knob's `interactionSource` holds a press or a drag |
| Disabled | knob and icons `contentStateDisabled`, no shadow. The whole track is the base track: no active part |
| Focused (keyboard) | outline 3 in `borderAccent` around the knob |

## Behavior

- Drag the knob, or tap anywhere on the track: the knob moves there. With stops it snaps to the nearest one.
- The track between the minimum and the knob is active. In a range it is the part between the knobs.
- In a range a tap moves the closest knob. The knobs cannot pass each other. Both are the library's own.
- In right-to-left layouts the minimum is on the right and the track fills from the right.
- Keyboard: Tab moves between knobs, arrow keys move one step, Page Up and Page Down ten steps. Without stops one step is 1% of
  the range, the library's own.
- Not in the library: the label row and the values below the track. Build the texts as in the sample. Base names no haptic
  feedback for a slider, and the library has none.

## Accessibility

- MUST have a description that says what changes: "Brightness". In a range every knob has its own: "Minimum price" and
  "Maximum price".
- Single slider: one element for the whole control. Range: two elements, minimum first.
- VoiceOver: "Brightness, 50%, Adjustable, Swipe up or down with one finger to adjust the value".
- TalkBack: "Brightness, 50%, Slider, Use volume keys to adjust".
- One swipe up or down, or one press of a volume key, moves to the next stop. Without stops it moves by a tenth of the range: 0%,
  10%, 20%. The library does this; add nothing.
- Icons at the ends are decoration: `contentDescription = null`.

- The knob grows while held and, with steps, slides to each step and ticks, as Telegram's slider: see [The feel of Telegram](../foundations/motion.md#the-feel-of-telegram). The library's own, the owner's decision of 2026-12-13.
