# Progress steps

A vertical list of steps joined by a line, for a process or a route. Code: `ProgressSteps`, `ProgressStep`,
`ProgressStepsKind`, `ProgressStepsSize` in `io.baseui.components`. Base status: v1.0.

Source: https://base.uber.com/6d2425e9f/p/82716e

## Use it for

- A long task in several phases, such as sign-up, checkout or the setup of an account: what is done, what is next, how much
  is left.
- A sequence of events, such as the stages of a delivery or a route with stops.

## Use something else

| Need | Use |
|---|---|
| Only how far along, without names | [ProgressBar](progress-bar.md) with `segments` |
| A single task | [ProgressCircle](progress-circle.md) |
| Two steps | plain text or a [ProgressBar](progress-bar.md). Progress steps need at least 3 |
| A list without an order | [ListItem](list-item.md) |

## Code

```kotlin
var current by remember { mutableStateOf(1) }
val buttons = @Composable {
    Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Button("Back", { current-- }, kind = ButtonKind.Secondary, size = ButtonSize.Small, shape = ButtonShape.Rounded)
        Button("Next", { current++ }, kind = ButtonKind.Secondary, size = ButtonSize.Small, shape = ButtonShape.Rounded)
    }
}

ProgressSteps(
    steps = listOf(
        ProgressStep("Create account", description = "Done on May 3"),
        ProgressStep("Add a payment method") {
            Column {
                Text("We charge it only after a trip.", style = BaseTheme.typography.paragraphSmall)
                buttons()
            }
        },
        ProgressStep("Invite your team"),
    ),
    current = current,
    kind = ProgressStepsKind.Numbers,
)
```

`current` is the index of the active step, starting at 0. Pass `steps.size` when everything is done. Only the active step
shows its content. `onStepClick` makes every row react to a tap, also the ones that have not started: ignore the taps that
make no sense.

A route, with own markers and the colors of the lines:

```kotlin
// top level
@Composable
fun RouteSteps(reached: Int) {
    val colors = BaseTheme.colors
    val stop = @Composable {
        Box(Modifier.size(14.dp).background(colors.backgroundAccent, CircleShape), Alignment.Center) {
            Spacer(Modifier.size(5.dp).background(colors.contentOnColor))
        }
    }
    ProgressSteps(
        steps = listOf(
            ProgressStep("Harbor", description = "Leaves at 9:10", marker = stop, lineColor = colors.backgroundAccent),
            ProgressStep(
                title = "Line 6 to City Hall",
                description = "3 stops, 7 minutes",
                lineColor = colors.backgroundAccent,
                marker = {
                    Box(Modifier.size(36.dp).background(colors.backgroundAccent, CircleShape), Alignment.Center) {
                        Icon(MaterialSymbols.RoundedFilled.Directions_bus, null, size = 20.dp, tint = colors.contentOnColor)
                    }
                },
                trailing = { Icon(MaterialSymbols.Rounded.Chevron_right, contentDescription = null) },
            ),
            ProgressStep("City Hall", marker = stop),
        ),
        current = reached,
    )
}
```

Steps with a title only can be lower, Figma's size "Compact":

```kotlin
ProgressSteps(
    steps = listOf(ProgressStep("Harbor"), ProgressStep("City Hall"), ProgressStep("Park")),
    current = 1,
    size = ProgressStepsSize.Compact,
)
```

## Anatomy

- Marker: dot, number, check or artwork.
- Path line from marker to marker. The first step has no line above, the last one none below.
- Title, required. A second line (`description`), optional, always visible. Details or buttons (`content`), optional, visible
  at the active step only. Artwork at the end of the row, such as a chevron or a time (`trailing`), optional.

## Variants

| Marker | Use | Code |
|---|---|---|
| Dots | Stages of an order, stops of a route | `ProgressStepsKind.Dots`, default |
| Circles with numbers, 36 | Tasks that people do one after another | `ProgressStepsKind.Numbers` |
| Step with a problem: red circle (`backgroundNegative`) with an alert triangle in `contentOnColor` | A payment that failed, an order that was rejected | `ProgressStep(..., error = true)`, with both kinds |
| Square instead of round dot | A stop. No other icon fits that size, the line would run through it | `marker` |
| Icon in a colored circle of 36, with a line in the same color | A route with several lines of transport | `marker` and `lineColor` |

| Size | Row | Code |
|---|---|---|
| Standard | at least 64 high, room for a second line | `ProgressStepsSize.Standard`, default |
| Compact | at least 44 high, 48 with `onStepClick`; the title only | `ProgressStepsSize.Compact` |

- Figma draws compact rows 44 high, and 48 with a chevron. The library makes a row 48 when the steps take taps, for the touch
  target of 48: a chevron goes with a tap. Tying the 48 to the taps is the library's own. Around a `marker` the line keeps
  the library's rule of a circle of 36, so in a compact row it is shorter than Figma draws it around artwork of 16 or 24. Figma's compact rows show dots and artwork of 16 and 24, never numbers, a second
  line or buttons; the library does not stop you, but keep to that.
- `lineColor` colors the line from this step to the next one.
- The library ends the line where a circle of 36 would start, also around a smaller `marker`.
- Not in the library: a row without a marker where the line runs straight through, and a horizontal form with the titles
  below the markers.

## Rules

- MUST have at least 3 steps.
- MUST have exactly one active step, until all are done (the library's own rule).
- MUST keep the order of the process: done steps first, then the active one, then the rest.
- MUST NOT change path line colors, except to show the colors of real transport lines.
- SHOULD name the steps as short tasks, "Add payment", or as events, "Order picked up".
- SHOULD show details and buttons only at the active step.

## Specs

| Part | Dots | Numbers |
|---|---|---|
| Column of the marker | 64 wide, marker in its center | same |
| Row | at least 64 high, 12 above and below the text, text starts at 64. `Compact`: at least 44, or 48 with taps | same |
| Done | dot of 10 in `contentPrimary` | circle of 36 in `backgroundInversePrimary`, check in `contentInversePrimary` |
| Active | circle of 14 in `contentPrimary` with a light dot of 4 | circle of 36 in `backgroundInversePrimary`, number in `contentInversePrimary` |
| Not started | dot of 10 in `borderOpaque` | circle of 36 in `contentStateDisabled`, number in `contentPrimary` |
| Title, done | `labelMedium`, `contentSecondary` | `labelMedium`, `contentPrimary` |
| Title, active | `labelMedium`, `contentPrimary` | same |
| Title, not started | `labelMedium`, `contentTertiary` | same |
| Alert triangle | 16, `MaterialSymbols.RoundedFilled.Warning` | same |

- Base's spec labels the dot of a step not started `borderOpaque`, "to match the path", but draws it darker, about
  `contentTertiary`. The library follows the label.
- The size of the alert triangle is measured: Base's alert example draws it 14 wide in the circle of 36, as a warning icon
  of 16 is.

| Part | Value |
|---|---|
| Path line | 2 wide. After a done step `borderSelected`, after the active one and later `borderOpaque` |
| Second line | `paragraphSmall`, `contentSecondary`, 4 below the title |
| `trailing` | an icon is centered in a column of 64. Anything wider than 36 ends 16 from the edge |
| Text of the content | 14 high with a line height of 20 (`paragraphSmall`), `contentPrimary` |
| Text to buttons | 8, the library's own: Base draws about 6 to 8 but gives no number |
| Below the content | 6, the library's own, as above |
| Buttons | small, 36 high, rounded, `Secondary`, 8 apart |

Each step follows the rules of a [ListItem](list-item.md) of 64 high for text and artwork.

## States

| State | Dots | Numbers |
|---|---|---|
| Done | filled dot, dark line | check, dark line |
| Active | larger dot with a light center, light line | number, light line |
| Not started | dot in the color of the line, light line | gray circle with number, light line |
| Problem | red circle of 36 with an alert triangle | same |

## Behavior

- When `current` changes, the content of the old step closes and that of the new step opens. Both change size over 500 ms,
  quintic ease in and out, Base's timing for a change of size. With reduced motion they fade for 100 ms instead.
- Titles wrap. The line grows with the content.
- In right-to-left layouts markers and line are on the right.

## Accessibility

- Each step is one element: position, title, state. "Step 2 of 3, Choose billing, Active". TalkBack reads the position as
  "2 of 3, in list, 3 items". The library reads title and second line first, then the state, then the position, on both:
  "Choose billing, Active, Step 2 of 3". Do not write the position into the title.
- States: complete, active, incomplete, error. Color alone never tells them.
- The words are `stepDone`, `stepCurrent`, `stepAhead`, `error` and `stepOf` in `BaseStrings`. Translate them once in
  `BaseTheme`.
- Artwork in `marker` is silent if it has no description. Say in the title what it means.
- A step of a route is read as one sentence with all its details: "Board line 6, Harbor to City Hall, leaves in 7 minutes,
  3 stops".
- Steps are list entries, not buttons, also with `onStepClick`. Base: they take taps but "aren't actually buttons".
