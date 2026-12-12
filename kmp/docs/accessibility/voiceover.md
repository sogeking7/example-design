# VoiceOver

The screen reader of iOS: how to use it for testing, and each of its attributes with its Compose code.

Source: https://base.uber.com/6d2425e9f/p/72ae38, https://base.uber.com/6d2425e9f/p/40613e

Rules for names, hints, groups and focus: [Screen readers](screen-readers.md). Android: [TalkBack](talkback.md).

The "Compose" columns describe how Compose Multiplatform 1.11 passes semantics to iOS. Some attributes that work on Android do
nothing here, see [Differences](#differences-from-android).

## Turn it on and off

- Triple-click the side button, or the Home button on older phones. First choose VoiceOver in Settings > Accessibility >
  Accessibility Shortcut.
- Or ask Siri: "Turn on VoiceOver".

## Gestures

| Gesture | Effect | Compose |
|---|---|---|
| Drag one finger | Read what is under the finger | |
| Hold one finger on a control, tap with another | Activate it | `clickable` |
| Swipe right, swipe left | Next, previous element | Reading order |
| Double-tap | Activate the current element | `clickable` |
| Swipe up, swipe down | Change the value of an adjustable element, or choose a custom action | `setProgress { }`, `customActions` |
| Rotor | Jump by headings, links and so on | `heading()` |
| Z with two fingers | Escape: close a modal or go back | `onDismissRequest` of the modal components |
| Double-tap with two fingers (Magic Tap) | The most important action, wherever the focus is, such as start and stop a timer | Not in Compose. Needs native code |
| Triple-tap with three fingers | Screen Curtain: dark screen for testing. Four taps if Zoom is on | |

## Attributes

| Attribute | Answers | Case, punctuation | Compose |
|---|---|---|---|
| Label, required | What is your name? | Sentence case, none | The text, or `contentDescription` |
| Value | How much, which state? | Sentence case, none | `stateDescription`, typed text, or the percent of `progressBarRangeInfo` |
| Trait | What are you? | | `role`, `heading()`, `selected`, `disabled()` |
| Hint | What happens after a tap? | Sentence case, period | `onClickLabel` |
| Frame | Where are you? | | Measured from the layout. Make it larger with padding if it is too small |

### Label

- MUST be there for each element. Without it VoiceOver reads the name of the picture file, or nothing.
- Normally it is the visible text.
- A merged group reads its texts with commas between them. Compose 1.11 reads at most 5 texts, a limit of Compose, not of Base.
  MUST set `contentDescription` on the whole group when it has more.
- MUST NOT set `contentDescription` on one part of a merged group. VoiceOver then reads only the descriptions and skips every text
  of the group. Pass `null` for the pictures in a row, and put their meaning into the text of the row.
- In `Modifier.semantics { }` the property `text` adds words to the group without hiding the rest. `Icon`, `Avatar` and the badges of
  the library do this on iOS.

### Value

- A number, a state, or the typed text. Not a part of the label.
- MUST NOT set `stateDescription` on an edit field (the library's own rule). In Compose it takes the place of the typed text.
- After a change only the new value is read.

| Element | Values |
|---|---|
| Switch | On, Off |
| Star rating | 1 star, 2 stars, 3 stars, 4 stars, 5 stars, No rating |
| Slider | 0%, 50%, 100% |
| Option with several colors | The name of the color |

Compose reads "selected" for an element that is on, and nothing for one that is off. `Checkbox`, `Radio`, `Switch`, `Accordion`,
`TreeView` and the rows of a `Menu` add the words of `BaseStrings`, such as "Off" and "Collapsed". MUST set `stateDescription` on
your own two-state controls.

### Trait

Traits can be combined, such as button and image, or button and selected. Almost everything that can be tapped is a button: icons,
avatars, rows, switches.

| Trait | Spoken | Use | Compose |
|---|---|---|---|
| button | Button | Anything that can be tapped | Any `clickable` |
| link | Link | Opens a page outside the app | No own trait. Base gives links no hint: leave `onClickLabel` out |
| image | Image | Photos, graphics with a meaning | `Role.Image` |
| header | Heading | Start of a section | `heading()` |
| staticText | | Text | `Text` |
| tabBar | Tab bar, "1 of 3" | Main navigation | Not in Compose |
| searchField | Search field | Search | Not in Compose. `SearchField` is a text field |
| selected | Selected | Current tab or row | `selected = true`, or a toggle that is on |
| notEnabled | Dimmed | Disabled for now | `enabled = false`, or `disabled()` |
| adjustable | Adjustable | Sliders, ratings, pickers | `progressBarRangeInfo` with `setProgress { }` |
| updatesFrequently | | Value changes all the time, such as a stopwatch. VoiceOver does not read each change | `liveRegion` |
| playsSound | | Plays a sound. VoiceOver lowers other sound | Not in Compose |
| startsMediaSession | | Recording or playing that must not be disturbed. VoiceOver stays silent | Not in Compose |
| allowsDirectInteraction | | Touch works as if VoiceOver was off: signature, piano, drawing | Not in Compose |
| causesPageTurn | | Reads on to the next page of a book | Not in Compose |
| keyboardKey | | Key of a keyboard | Not in Compose |
| summaryElement | | Summary when the app opens, such as the weather of today. Rare | Not in Compose |
| Text field | Text field, "Double-tap to edit" | Automatic for inputs | `TextField` |
| Secure text field | Secure text field, "Double-tap to edit" | Automatic for native password inputs | Not set by Compose |

### Hint

- SHOULD be left out. Most elements need none.
- Use it when label and trait do not tell the result, or for an unusual control that slides or drags.
- SHOULD NOT be used on common standard elements, such as buttons and links.
- MUST NOT hold anything essential. People turn hints off in the verbosity settings.

```kotlin
// "Beacon, Blue, Button, Shows a blue screen so that your friends can find you."
// The library's own example, after Base's "Spotlight".
Row(
    Modifier
        .fillMaxWidth()
        .clickable(
            onClickLabel = "Shows a blue screen so that your friends can find you.",
            role = Role.Button,
        ) { }
        .semantics { stateDescription = "Blue" }
        .padding(16.dp),
) { Text("Beacon") }
```

## Values that change in steps

People swipe up or down on an adjustable element. MUST decide the steps and test them on a phone.

`Slider`, `RangeSlider`, `Stepper`, `StarRating`, `DurationPicker`, `PageControl` and the wheels of the pickers are adjustable and
move by one real step per swipe. A `Slider` without `steps` moves by a tenth of its range.

For your own control: Compose moves by the range divided by `steps` on iOS, but by the range divided by `steps + 1` on Android. With
`steps = 0` one swipe on iOS jumps to the end of the range. So do not trust the value that `setProgress` gets. Move one step in its
direction:

```kotlin
// top level
@Composable
fun SpiceLevel(level: Int, onLevelChange: (Int) -> Unit) {
    val words = listOf("Mild", "Medium", "Hot", "Very hot")
    Row(
        Modifier.clearAndSetSemantics {
            contentDescription = "Spice level"
            stateDescription = words[level]
            progressBarRangeInfo = ProgressBarRangeInfo(level.toFloat(), 0f..3f, 2)
            setProgress { target ->
                val next = if (target > level) level + 1 else if (target < level) level - 1 else level
                if (next in words.indices && next != level) onLevelChange(next)
                true
            }
        },
    ) {
        words.indices.forEach { index ->
            val filled = index <= level
            Box(Modifier.size(48.dp).clickable { onLevelChange(index) }, Alignment.Center) {
                Icon(
                    if (filled) MaterialSymbols.RoundedFilled.Local_fire_department else MaterialSymbols.Rounded.Local_fire_department,
                    contentDescription = null,
                )
            }
        }
    }
}
```

## Differences from Android

| Compose | On iOS |
|---|---|
| `paneTitle` | Not read. Put a `heading()` at the top of each screen and modal |
| `error("…")` | Not read. The fields of the library add "Has error" and the hint to their name |
| `password()` | Not marked as secure |
| `expand { }`, `collapse { }`, `dismiss { }` | Not offered. Add `stateDescription` ("Expanded") and, if needed, `customActions`. `Accordion`, `TreeView` and the handle of `Sheet` do this themselves |
| `onLongClick` | Not offered. Add a custom action |
| `collectionInfo` | Not read. No "1 of 7" |
| `liveRegion` | Not announced. The library announces its own messages on iOS itself. For your own parts see [Announcements](screen-readers.md#announcements) |
| `Role.Tab`, `Role.RadioButton`, `Role.Checkbox` | "Button", plus "Selected" when it is on |
| `Role.Switch` | A toggle button since iOS 17 |
| `Role.DropdownList` | "Adjustable", but swiping up or down does nothing. Use `Role.Button` on iOS in your own controls. The fields of the library do |
| Longer time for messages | Compose does not read this setting on iOS. Do not let important messages disappear. While VoiceOver runs, a `Snackbar` with a button and a closeable `Toast` stay until people act |

## Check

1. Triple-click, Screen Curtain on, finish the main task.
2. Every element has a label. No file names are read.
3. Use the rotor with "Headings": each section is there.
4. Swipe up on each adjustable element: one step, not a jump.
5. Each state is spoken: on and off, expanded and collapsed.
6. The Z gesture closes each modal.
