# Time picker

Picks a time of day, a day with a time, or a duration. Code: `TimePicker`, `DateTimePicker`, `DurationPicker` and `Pinwheel` in
`io.baseui.components`. Base status: v1.0. Also called time selector.

Source: https://base.uber.com/6d2425e9f/p/96a4c2-time-picker

## Use it for

- A point in time, such as a pickup at 5:30 PM: the pinwheel (`TimePicker`).
- A day and a time in one go, such as a ride in the next 30 days: `DateTimePicker`.
- A length of time, such as a rental of 2 hours: the stepper (`DurationPicker`).

## Use something else

| Need | Use |
|---|---|
| Only a date, or a range of dates | [DatePicker, Calendar, RangeCalendar](calendar-and-date-picker.md) |
| A number that is not a time | [Stepper](stepper.md) |
| A choice of a few time slots | [Radio](radio.md), [Tile](tile.md) or [Select](select.md) |

## Code

```kotlin
var open by remember { mutableStateOf(false) }
var saved by remember { mutableStateOf(LocalDateTime(2026, 5, 14, 17, 30)) }
var draft by remember(open) { mutableStateOf(saved) }

ListItem("Pickup time", description = "May 14, 5:30 PM", onClick = { open = true }, trailing = { ListItemChevron() })

// The usual place: a sheet with a title and a full-width button.
Sheet(
    visible = open,
    onDismissRequest = { open = false },
    title = "Choose a pickup time",
    dock = { ButtonDock { Button("Set time", { saved = draft; open = false }, Modifier.fillMaxWidth(), size = ButtonSize.Large, kind = ButtonKind.Primary) } },
) {
    DateTimePicker(value = draft, onValueChange = { draft = it }, firstDate = LocalDate(2026, 5, 14), days = 30)
}
```

```kotlin
var time by remember { mutableStateOf(LocalTime(9, 0)) }
var minutes by remember { mutableStateOf(60) }

TimePicker(time, { time = it }, use24Hour = true, minuteStep = 15)

// The label is what the duration is for. Screen readers need it.
DurationPicker(minutes, { minutes = it }, label = "Rental time", range = 60..8 * 60, stepMinutes = 60)
```

`Pinwheel` takes any columns, for example a size next to a quantity. It MUST keep a label per column:

```kotlin
var feet by remember { mutableStateOf(2) }
var inches by remember { mutableStateOf(6) }

Pinwheel(
    listOf(
        PinwheelColumn("Feet", List(8) { "$it ft" }, feet) { feet = it },
        PinwheelColumn("Inches", List(12) { "$it in" }, inches) { inches = it },
    ),
)
```

`enabled = false` locks any of them, `size = PinwheelSize.Small` makes the text smaller. `format` of `DateTimePicker` turns a day into text,
"Thu, May 14" by default.

Defaults that Base does not give: `DurationPicker` steps by 15 minutes from 0 to 24 hours, and `DateTimePicker` shows 30 days.
They are the library's own. The video names steps of an hour or of 15 minutes, and a picture of the site uses 30 days as an
example.

MUST translate the words in an app that is not in English: names of months, days and columns in
`BaseTheme(strings = BaseStrings(dateTime = DateTimeStrings(...)))`, once for the app. `hourUnit` and `minuteUnit` in it are the units of
`DurationPicker`. `duration` is the spoken form, "1 hour 30 minutes".

Units: the spec pictures of the stepper show "h" and "m"; Base's Time content page asks for "hr" and "min". The library follows the
stepper's own pictures.

## Anatomy

- Pinwheel: columns for the day (optional), hour, minute and AM/PM. The picked row sits between two lines in the middle. A day reads
  "Thu Jan 1"; the library adds a comma.
- Stepper: a round minus button, the value with small units, a round plus button.

## Variants

| Variant | Use |
|---|---|
| Pinwheel, 12 hours | hour, minute, AM/PM. The default |
| Pinwheel, 24 hours | `use24Hour = true`, an option of the library. The site shows 12 hours only |
| Pinwheel with days | `DateTimePicker` |
| Stepper | `DurationPicker` |
| `PinwheelSize.Medium`, `Small` | default and smaller text, for both forms |

Web only: a select field with a list of times every 15 minutes, next to a select field for the time zone.

## Rules

- MUST use the pinwheel for a point in time and the stepper for a duration. MUST NOT swap them.
- MUST set the step to what people can really choose. Minutes go in steps of 5 by default; `minuteStep` MUST divide 60.
- The start value MUST be a multiple of `minuteStep`. Otherwise the wheel shows an earlier minute than the value that you hold.
- The day of the start value MUST lie between `firstDate` and `firstDate` plus `days`. Otherwise the wheel shows the first day.
- MUST limit the stepper to allowed values with `range`. The minus button is disabled at the lowest value, plus at the highest.
- SHOULD open the pinwheel in a [Sheet](sheet.md), with a title that says what the time is for, and a full-width button that confirms
  it. Keep the value as a draft until then.
- The stepper MAY work together with another control for the same value, such as a [Slider](slider.md).

## Specs

Pinwheel:

| Part | Value |
|---|---|
| Height | 214 |
| Rows | 38 apart |
| Picked row | 38, and a line of 1 in `borderOpaque` above and below it: 40 together |
| Space inside a column | 12 at the start and at the end |
| Text | Medium `headingSmall`, Small `headingXSmall`, `contentPrimary` |
| Background | `backgroundPrimary` |
| Rows above and below | covered by `backgroundPrimary`, from 100% at the outer edge to 75% next to the picked row |

Stepper:

| Part | Medium | Small |
|---|---|---|
| Height | 64: 8 above, 48, 8 below | 64 |
| Button | 48, round | 36, round, in a touch target of 48 |
| Value | `displayMedium` | `displaySmall` |
| Unit | `displaySmall` | `displayXSmall` |
| Between circle and text | 16 | 16 |

## States

| State | Look |
|---|---|
| Enabled | text `contentPrimary` on `backgroundPrimary` |
| Focused | outline 3 in `borderAccent` with square corners: around one column of the pinwheel, or around the whole stepper with the 8 above and below, not around its buttons |
| Disabled | text `contentStateDisabled` on `backgroundPrimary`, both stepper buttons disabled |

- Focus comes from a hardware keyboard. The arrow keys up and down then change the value, the library's own: Base gives the
  focused look but no keys.

## Behavior

- A swipe up or down turns one column; it stops on a row. A tap on a row moves that row to the middle. The throw follows the
  platform, "like the iOS pinwheel" of Base's page. The wheel comes to rest on a row with Base's Decelerate curve over 500,
  which Base's Timing page gives for snapping.
- A tap on minus or plus changes the duration by one step.
- The value of the stepper keeps the text size of the phone. Its row of 48 grows by the same factor as the text, the library's
  own: Base only asks that text is not clipped. When the value needs more than the width of the screen, it wraps and the
  stepper grows. The buttons always stay. Base's time picker page says the value is cut at the full width; its Text resizing
  page asks to wrap text instead of cutting it. The library follows Text resizing.
- The wheels always fit the width. Their text keeps the text size of the phone; when it needs more than the width, the narrow wheels
  keep theirs, the others share the rest and their values wrap. The rows and, if needed, the wheels grow. A short `format` such as
  "May 14" leaves them more. Base's time picker page says values should not wrap in most pickers; its Text resizing page asks to
  wrap and never to shrink text. The library follows Text resizing.
- Phone in portrait: the pinwheel takes the full width. Landscape and tablet: it sits in a [Popover](popover.md) that points at the
  element that opened it, with two buttons, "Cancel" and "Save".

## Right to left

- Hours stay left of the minutes in every language, because 5:30 is written that way in Arabic and Hebrew too. The date moves to the
  right and AM/PM to the left. The library does this by itself. The site does not mention it.
- Do not build a time from your own `Pinwheel` columns: they turn around completely. Use `TimePicker` or `DateTimePicker`.

## Accessibility

- Each column is one adjustable element. VoiceOver reads value and position, "6 o'clock, 6 of 12, Adjustable", and a swipe up or down
  changes it. TalkBack reads "6 o'clock, 6 of 12 in list". The library reads the name of the column first: "Hour, 6, 6 of 12".
- The stepper is one adjustable element as well, "1 hour, 1 of 8". With TalkBack the volume keys change it. Its buttons can be reached
  one by one: "Decrement, Button", "Increment, Button, Add one hour", with "Disabled" at the ends of the range.
- In the library the stepper is a single element, "Rental time, 1 hour". A swipe or the volume keys move it by one `stepMinutes`, and the
  actions menu holds "Increase" and "Decrease" in place of the two buttons.
- `label` of `DurationPicker` MUST say what the time is for: "Rental time".
