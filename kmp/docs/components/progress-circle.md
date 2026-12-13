# Progress circle and pill

A ring that spins or fills, or a pill whose edge fills, to show that something is going on. Code: `Spinner`,
`ProgressCircle`, `ProgressPill` in `io.baseui.components`. Base status: current, v1.0.

Source: https://base.uber.com/6d2425e9f/p/6945cd

## Use it for

- `Spinner`: one short task of unknown length, such as a payment or a search. Also inside buttons, inputs, sheets, tables and
  full screens.
- `ProgressCircle`: one longer task with known progress, such as a download or an update.
- `ProgressPill`: the same, with the label inside. Best for a countdown, such as an offer that ends.

## Use something else

| Need | Use |
|---|---|
| Several steps, or a place at the edge of a screen, card or picture | [ProgressBar](progress-bar.md) |
| First load of content with a known layout | [Placeholder](placeholder.md) |
| A button that works after a tap | `loading = true` of [Button](button.md) |
| Progress below a snackbar action | [Snackbar](snackbar.md) with its own progress |
| A button that presses itself after some seconds | [TimedButton](timed-button.md) |

Circles belong in the center of their container, bars at the edges. A circle has no visible start and end, so it fits open
waits better than measured ones.

## Code

```kotlin
// Whole screen or sheet
Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
    Spinner(size = ProgressCircleSize.XLarge, label = "Confirming your booking...")
}
```

```kotlin
ProgressCircle(progress = 0.7f, label = "70%", size = ProgressCircleSize.Large)

// Inside a row: no visible label, so give it a name
Spinner(Modifier.semantics { contentDescription = "Checking address" }, ProgressCircleSize.Small)
```

A countdown. The ring empties counterclockwise while `progress` falls:

```kotlin
val total = 60
var left by remember { mutableStateOf(total) }
LaunchedEffect(Unit) {
    while (left > 0) {
        delay(1000)
        left--
    }
}
ProgressPill(
    progress = left / total.toFloat(),
    label = "Ends in ${left}s",
    size = ProgressCircleSize.Small,
    // Optional: a small picture before the label.
    leading = { Icon(MaterialSymbols.Rounded.Sell, contentDescription = null, size = 16.dp) },
)
```

On a dark surface, pass colors that stand out:

```kotlin
Box(Modifier.clip(BaseRadius.medium).background(BaseTheme.colors.backgroundAlwaysDark).padding(16.dp)) {
    Spinner(color = BaseTheme.colors.contentAccent, trackColor = BaseTheme.colors.contentOnColor)
}
```

## Anatomy

- Circle: track and indicator, required. Label below, optional.
- Pill: track and indicator, required. Label inside, recommended: the percentage by default. A small picture before the label
  (`leading`), optional.

## Variants

| Component | Wait time | Length | Motion |
|---|---|---|---|
| `Spinner` | unknown | short | turns all the time |
| `ProgressCircle` | known | long | fills from start to end |
| `ProgressPill` | known | long | fills from start to end |

The pill exists only for known progress.

| Size | Circle | Ring | Circle to label | Pill, at least wide x high | Pill edge | Pill, beside the label | Label |
|---|---|---|---|---|---|---|---|
| `Small` | 24 | 3 | 12 | 64 x 26 | 2 | 13 | `labelSmall` |
| `Medium`, default | 36 | 4 | 12 | 78 x 36 | 4 | 18 | `labelMedium` |
| `Large` | 48 | 4 | 10 | 95 x 48 | 8 | 24 | `labelLarge` |
| `XLarge` | 64 | 4 | 16 | no pill on the site; the library uses `Large` | | | `headingXSmall` |

"Circle to label" and "Pill, beside the label" are the library's own: Base's pictures draw about these but give no number.

## Rules

- MUST use `Spinner` for unknown and `ProgressCircle` or `ProgressPill` for known progress. A pill that says "Loading" is
  wrong.
- MUST turn clockwise for progress and counterclockwise for a countdown.
- SHOULD show one circle for the whole task. Avoid one for each part of the screen.
- MUST sit where its scope is clear: center of the screen, of the sheet, or on the one picture that loads.
- MUST keep moving. In a long wait spread the progress evenly.
- MUST show a result at the end: the content, a success or an error.
- MUST use the same shape, circle or bar, for the same thing in the whole app.
- SHOULD change from `Spinner` to `ProgressCircle` as soon as the time is known.
- SHOULD say how long it takes when the wait is very long.

## Content

- Very short. The label MUST NOT wrap. The library keeps only the label of a pill on one line.
- Unknown progress: a verb in the -ing form that says why people wait, "Finding a driver...", "Updating your account...". Not
  "Loading..." or "Processing...". No numbers.
- "..." only when it takes 1 or 2 seconds, without a space before it. For longer waits it looks uncertain.
- Known progress: the percentage, "70%", or "70% complete" if it fits on one line. A countdown: the time left.
- When it hangs, change the message: "Still looking...", "This may take a while", "Thanks for your patience".

## Specs

| Part | Value |
|---|---|
| Track | `backgroundTertiary`. White on dark surfaces, such as a primary button or a snackbar. `trackColor` |
| Indicator | `contentAccent` (#276EF1, dark theme #5E8BDB). May be another color, such as black on a photo. `color` |
| Label | `contentPrimary` |
| Start of the indicator | top center |
| Length of the spinning part | a quarter of the ring |
| Pill `leading` to label | 8, the library's own: Base shows a picture there but gives no gap |

For a full screen with a title and a text, put the `Spinner` into the artwork of an [EmptyState](empty-state.md).

## Behavior

- `Spinner` moves as Telegram's: one turn in 2000 ms while the arc grows from 4° to 270° in 500 ms and shrinks from its
  tail in 500 ms. The spinner of a loading `Button` moves the same way.
  Both speeds are the library's own: Base gives none.
- `ProgressCircle` and `ProgressPill` move at the speed of the process. The library moves to a new value in 500 ms.
- At the end the circle goes away, and content, success, empty state or error fades in over 500 ms, linear, no delay:
  `BaseTheme.transitions.loaded()`. The circle goes at once, so nothing fades in on top of it, as Base's clean fades ask.

## Accessibility

| Component | Read as | How |
|---|---|---|
| `Spinner` | "Loading" | automatic. A `label` takes its place |
| `ProgressCircle` | "Loading, 70% complete" | automatic. A `label` takes the place of "Loading" |
| `ProgressPill` | "Loading, 70% complete" | automatic. A `label` of your own takes the place of "Loading" |

- The role is progress bar. Do not announce each change of the value.
- A label such as "70%" or "Ends in 40s" does not name the task. Add what it counts:
  `Modifier.semantics { contentDescription = "Offer ends in $left seconds" }`.
- SHOULD say what is going on, when the screen shows several circles or no text:
  `Modifier.semantics { contentDescription = "Checking address" }`.
- The words come from `loading` and `percentComplete` in `BaseStrings`. Translate them once in `BaseTheme`.
