# Progress bar

A line that fills up or pulses to show how a process goes. Code: `ProgressBar` in `io.baseui.components`. Base status:
current, v1.0.

Source: https://base.uber.com/6d2425e9f/p/6799d2

## Use it for

- Progress in time, toward a goal or through steps: an upload, a saving goal, reward points, the stages of an order.
- A place at an edge or inside a block: top of the screen, bottom edge of a sheet header, edge of a card or picture, inside a
  list item, next to or below text.

## Use something else

| Need | Use |
|---|---|
| A single short task, or a place in the middle of a screen, button or input | [Spinner or ProgressCircle](progress-circle.md) |
| Very little width, or a label inside, such as a countdown | [ProgressPill](progress-circle.md) |
| First load of content with a known layout | [Placeholder](placeholder.md) |
| A list of named steps with details | [ProgressSteps](progress-steps.md) |
| A value that people set | [Slider](slider.md) |

Little height speaks for a bar, little width for a circle or pill.

## Code

```kotlin
// Known progress
ProgressBar(progress = 0.6f, label = "60% complete")

// Unknown progress
ProgressBar(progress = null, label = "Uploading...")

// Steps: 1 of 4 is done, the second one is active and pulses
ProgressBar(
    progress = 1 / 4f,
    segments = 4,
    pulseActiveSegment = true,
    label = "Packing your order...",
)

// Time that runs out: the bar empties from the start
ProgressBar(progress = 0.7f, countdown = true, label = "Offer ends in 7 minutes")

// Another color and a label at the start, for example on a card
ProgressBar(
    progress = 0.3f,
    color = BaseTheme.colors.contentPositive,
    label = "$45 of $150 saved",
    labelAlign = TextAlign.Start,
)
```

On a photo or video, on top of a dark gradient:

```kotlin
// top level
@Composable
fun StoryProgress(page: Int, pages: Int) {
    Box(
        Modifier
            .fillMaxWidth()
            .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.6f), Color.Transparent)))
            .padding(16.dp),
    ) {
        ProgressBar(progress = (page + 1f) / pages, segments = pages, onPhoto = true)
    }
}
```

`progress` runs from 0 to 1 over all segments together: with 4 segments, step 3 half done is `2.5f / 4`.

## Anatomy

Track and indicator, both required. A label below is optional. A stepped bar has 2 or more segments: complete, active and
not started.

## Variants

| Type | Wait time | Length | Steps | Motion | Code |
|---|---|---|---|---|---|
| Indeterminate | unknown | short, up to 10 seconds | one | pulses all the time | `progress = null` |
| Determinate | known | long | one or more | fills from start to end | `progress = 0.6f` |
| Stepped | known or not | long | several | each segment fills or pulses until all are full | `segments = 4` |

| Size | Height | Label | Segments |
|---|---|---|---|
| `Small` | 2 | `labelSmall` | not allowed, the library throws an error |
| `Medium`, default | 4 | `labelMedium` | 8 apart |
| `Large` | 8 | `labelLarge` | 8 apart |

## Rules

- MUST use the determinate bar when the progress is known. An indeterminate bar with "70%" is wrong.
- MUST sit where its scope is clear: at the top of the screen for the whole screen, at the edge of a sheet header for the
  sheet, at the edge of a picture for that picture.
- MUST use a plain determinate bar when there are many steps or too little room for the segments.
- MUST keep moving, so that the app does not look frozen. In a long wait spread the progress evenly.
- MUST show a result at the end: the content, a success or an error.
- MUST use the same shape, bar or circle, for the same thing in the whole app.
- SHOULD show the progress of the whole, not of each small part.
- SHOULD change from indeterminate to determinate as soon as the time is known.
- SHOULD say how long it takes when the wait is very long.
- SHOULD be used on a photo only over a dark overlay or gradient, for contrast.

## Content

| Type | Label | Examples |
|---|---|---|
| Indeterminate | verb in the -ing form that says why people wait, no number | "Finding a driver...", "Uploading..." |
| Determinate | percentage, with "done" or "complete" if there is room. Or what is left | "70% complete", "3 trips away", "$45 of $150 saved so far" |
| Stepped | a new message for each step, or the count | "Packing your order...", "Step 1 of 4", "Day 4 of 4" |

- About three words. Longer is possible in special cases.
- "..." only when it takes 1 or 2 seconds, without a space before it. For longer waits it looks uncertain.
- MUST NOT use a slash: "2 of 5", not "2/5". Screen readers do not read it. Also not "1 of 4 steps".
- Add a time when known: "Pickup at 5 PM", "Latest arrival 12:50 PM". A range is fine.
- When it hangs, change the message: "Still looking...", "This may take a while", "Thanks for waiting".

## Specs

| Part | Value |
|---|---|
| Width | fills the container at every screen size |
| Track | `backgroundTertiary` |
| Indicator | `contentAccent` (#276EF1, dark theme #5E8BDB) |
| Label | `contentPrimary`, centered below the bar. `labelAlign = TextAlign.Start` moves it |
| On a photo | indicator and label `contentOnColor`, track `backgroundAlwaysLight` at 60% |
| Ends | square |
| Bar to label | 14, `Small` 12, with segments 8. The library's own: Base's pictures draw about these but give no number |

The site also shows bars in green and black, for an order, a reward or a level: pass a token as `color`, such as
`contentPositive` or `contentPrimary`. Labels at the start appear there too, on cards.

## Behavior

| Motion | Value |
|---|---|
| Indeterminate | a gradient. In 500 ms its opaque stop moves from the center to both sides while the transparent stops stay at the sides; then in 500 ms its transparent stop moves from the center to both sides while the opaque stops stay at the sides. Quintic ease in and out, repeats |
| Determinate | the indicator grows from start to end at the speed of the process. The library moves to a new value in 500 ms |
| Active step | fills from start to end in 500 ms, then fades to the track color in 500 ms, quintic ease out, repeats |
| End | content or message fades in over 500 ms, linear: `BaseTheme.transitions.loaded()`. The bar goes at once, so nothing fades in on top of it, as Base's clean fades ask |

- Base's spec picture of the indeterminate bar shows a peak that fades out at 20% and 80% of the bar, not at its ends. The
  library follows the table of the motion.
- A bar for a goal that people reach over days may stand still.
- A countdown is the reverse: the bar empties from the start and the rest stays at the end. Pass `countdown = true` and let
  `progress` fall from 1 to 0.
- In right-to-left layouts the library fills from the right.
- The label wraps to the next line after it has used the full width without the margins.

## Accessibility

| Type | Read as | How |
|---|---|---|
| Determinate | "Loading, 60% complete" | automatic. A `label` takes the place of "Loading" |
| Indeterminate | "Loading" | automatic. A `label` takes its place |
| Stepped | "Step 2 of 4" | automatic, from `progress` and `segments`. A `label` is read before it |

- The role is progress bar. Do not announce each change of the value.
- SHOULD say what is going on. If there is no visible label, pass
  `Modifier.semantics { contentDescription = "Uploading photo" }`. This matters most for a goal that is not loading, such as
  points: without a label it reads "Loading".
- The words come from `loading`, `percentComplete` and `stepOf` in `BaseStrings`. Translate them once in `BaseTheme`.
