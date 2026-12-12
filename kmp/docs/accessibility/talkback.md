# TalkBack

The screen reader of Android: how to use it for testing, and each of its attributes with its Compose code.

Source: https://base.uber.com/6d2425e9f/p/519906, https://base.uber.com/6d2425e9f/p/40613e

Rules for names, hints, groups and focus: [Screen readers](screen-readers.md). iOS: [VoiceOver](voiceover.md).

The "Compose" columns describe how Compose Multiplatform 1.11 passes semantics to Android.

## Turn it on and off

- Settings > Accessibility > TalkBack, or ask the assistant: "Turn on TalkBack".
- Older Samsung phones (before One UI 3.1) call it Voice Assistant. It works almost the same.
- Blind people may use another screen reader app. So MUST use the standard attributes, no tricks for one app.

## Gestures

| Gesture | Effect |
|---|---|
| Drag one finger | Read what is under the finger |
| Double-tap | Activate the current element |
| Swipe right, swipe left | Next, previous element |
| Tap with three fingers | TalkBack menu. Custom actions are at the top, under "Actions" |
| Tap with four fingers | Practice gestures (version 9.1 and later) |
| Volume keys | Change the value of a slider |
| Swipe down, then left | Back. Base: goes back in a browser and closes an app. Modals SHOULD close with it, as with every escape gesture |

Test with a dark screen: Settings > Accessibility > TalkBack > Settings > Customize menus > Customize TalkBack menu, then turn on
"Hide or show screen". After that: three-finger tap, choose "Hide screen".

## Attributes

| Attribute | Answers | Compose |
|---|---|---|
| contentDescription, required | What is it called? | The text, or `contentDescription` |
| Value or stateDescription | Which state, how much? | `stateDescription` |
| Role | What is it? | `role` |
| onClickLabel | What does a tap do? | `onClickLabel` of `clickable`, `onClick(label) { }` |

### Content description

- MUST say what the element is, not what it does or looks like.
- A `Text` needs none.
- MUST NOT be set on a text field with `semantics`. It can disturb how TalkBack reads and edits the typed text. Use `label` of
  `TextField`, or its parameter `contentDescription` when the design has no visible label.

### State

Standard controls speak their state themselves. Use `stateDescription` for your own controls. It needs translation.

| Control | Spoken | Compose |
|---|---|---|
| Checkbox, radio | Checked, not checked | `toggleable`, `selectable` with the role |
| Switch | On, off | `toggleable(role = Role.Switch)` |
| Anything selectable | Selected, not selected | `selected = true` |
| Anything usable | Disabled. "Enabled" is not spoken | `enabled = false`, or `disabled()` |
| Own control | Your words, such as "Muted" and "Not muted" | `stateDescription = "Muted"` |

After a change TalkBack reads only the new state, not the name and role again. So the state MUST be understandable alone.

State descriptions are part of Android since version 11 (API 30).

### Role

One element has one role. Roles cannot be combined.

| Role | Spoken | Default action | State | Compose |
|---|---|---|---|---|
| textView | | | | `Text` |
| textView, heading | Heading | | | `Heading`, or `heading()` |
| editText | Edit box | Double-tap to enter text | | `TextField` |
| button, imageButton | Button | Double-tap to activate | Disabled | `Role.Button` |
| image | | | | `Role.Image` with `contentDescription` |
| checkBox | Checkbox | Double-tap to toggle | Checked, not checked | `Role.Checkbox` |
| radioButton | Radio button | Double-tap to toggle | Checked, not checked | `Role.RadioButton` |
| radioGroup | Groups the radio buttons | | | `Modifier.selectableGroup()` on the container |
| switch | Switch | Double-tap to toggle | On, off | `Role.Switch` |
| spinner | Dropdown list | Double-tap to change | | `Role.DropdownList` |
| seekBar, slider | Seekbar control, slider | Use volume keys to adjust | Percent | `Slider`, `Stepper`, or `progressBarRangeInfo` with `setProgress { }` |
| ratingBar | Slider | Use volume keys to adjust | "4 stars" | `StarRating` with `onValueChange`, or the same as a slider |
| progressBar | Progress bar | | | `progressBarRangeInfo` |
| recyclerView | "In list, 7 items", "1 of 7" | Double-tap to activate, if rows can be tapped | | `LazyColumn`, or `collectionInfo` and `collectionItemInfo` |
| alertDialog | | | | `Dialog`. The title comes from `paneTitle` |
| Tab | Tab | | Selected | `Role.Tab` |

### Action label

TalkBack says "Double-tap to activate" for everything that can be tapped. Your label replaces the last word: "Double-tap to change
the address". For a long press: "Double-tap and hold to reorder".

- MUST NOT set a label that repeats the name. Name "Locate me" and action "Locate me" is just longer.
- MUST NOT replace the defaults of checkbox, radio, switch, text field, dropdown and slider, unless yours works in another way.
- SHOULD set one when the result is a surprise, for example a map marker named with an address that opens the search.
- MUST NOT be needed to understand the screen. People turn these hints off in the verbosity settings.

```kotlin
// "Locker 14, Button, Double-tap to open the lock".
Row(
    Modifier
        .fillMaxWidth()
        .clickable(onClickLabel = "open the lock", role = Role.Button) { }
        .padding(16.dp),
) { Text("Locker 14") }
```

## Titles and headings

- MUST give each screen a title, and each section a heading. People jump from heading to heading.
- Title of a screen or modal: `paneTitle`. TalkBack reads it when the pane appears. `Dialog`, `Sheet`, `FullScreenModal` and
  `Popover` set it.
- Heading: an extra attribute next to the role. `Heading` and `SectionHeading` set it.

```kotlin
Column(Modifier.fillMaxSize().semantics { paneTitle = "Parcels" }) {
    Heading("Arriving today")
    ListItem("Shoes", description = "2–4 PM", onClick = { })
}
```

## Text fields

| Attribute | What it is | Library |
|---|---|---|
| labelFor | The visible label of the field. MUST have the same words | `label` of `TextField` |
| hint | The placeholder. TalkBack reads it aloud while the field is empty, and it cannot be silenced | `placeholder` |
| Help below the field | Read together with the label | `hint` |
| Error | "Has error" and the text | `hint` with `status = FieldStatus.Error` |
| Action | "Double-tap to enter text". Cannot be changed | |

- MUST pass `label`. Without a visible label pass `contentDescription`. With neither, the placeholder is the only name.
- SHOULD NOT use a placeholder that looks like a real value, such as a phone number. People think that the field is filled.
  Base names this problem but gives no fix: the rule is the library's own.
- MUST say the needed format in the label or the hint, not only in the placeholder. It is gone as soon as people type.

## Values that change in steps

The volume keys change a slider. MUST decide the steps, for example 0%, 50%, 100%, and pass them.

The controls of the library move by their real step: `Slider` by one of its `steps`, or by a tenth of the range without `steps`,
`Stepper` by its `step`, `StarRating` by one star, a wheel by one row.

```kotlin
var volume by remember { mutableStateOf(0.5f) }
// steps = number of equal segments: 0%, 25%, 50%, 75%, 100%.
Slider(value = volume, onValueChange = { volume = it }, description = "Volume", steps = 4)
```

For your own control: `progressBarRangeInfo = ProgressBarRangeInfo(current, range, steps)` with `setProgress { }`. On Android
`steps` is the number of stops between the two ends. One key press moves by the range divided by `steps + 1`, or by a twentieth of
the range when `steps` is 0. iOS counts in another way, see [VoiceOver](voiceover.md#values-that-change-in-steps).

## Live regions

TalkBack reads the content of a live region each time it changes.

| Mode | Effect | Compose |
|---|---|---|
| Polite, the normal choice | Waits until the current speech ends | `liveRegion = LiveRegionMode.Polite` |
| Assertive | Interrupts at once | `liveRegion = LiveRegionMode.Assertive` |

- SHOULD use them sparingly. SHOULD NOT have more than one per screen.

## More attributes in Compose

| Attribute | Use |
|---|---|
| `customActions` | Commands for swipe, long press, and repeated buttons. See [Screen readers](screen-readers.md#custom-actions) |
| `expand { }`, `collapse { }`, `dismiss { }` | Standard actions with translated names in the actions menu |
| `onLongClick(label) { }` | Long press with its own label |
| `error("…")` | Marks the field as wrong and reads the text |
| `password()` | Characters are not spoken |
| `mergeDescendants = true` | Several elements as one stop |
| `isTraversalGroup`, `traversalIndex` | Reading order |
| `hideFromAccessibility()` | Not a stop |

## Check

1. Every stop has a name and the right role.
2. Nothing says "unlabeled".
3. State changes speak the new state only.
4. The first and last row of a list tell the position.
5. Back (swipe down, then left) closes modals.
6. Sliders react to the volume keys in useful steps.
