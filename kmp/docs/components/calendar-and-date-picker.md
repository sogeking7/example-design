# Calendar and date picker

Picks one date or a period, from a month or from a week. Code: `DatePicker`, `Calendar`, `RangeCalendar`, `CalendarView`,
`CalendarSize` and `CalendarMenu` in `io.baseui.components`.

Sources: the public site has no written spec, but shows the calendar in a video, "Date time Pickers", on the page
https://base.uber.com/6d2425e9f/p/96a4c2: the rules and looks marked "video" come from there. The library is modeled on
"Date picker / Mobile", size medium, in Uber's Figma file
[Base Gallery](https://www.figma.com/design/Rq1YQLK6At8NPHMQTnwzTF/?node-id=19295-68463). The sizes under Specs match its
"Date picker / Mobile" Size=Medium (node 19295:68463) and Size=Small (node 19295:67936), and the days of "Date Elements" (node
21969:376953). The field, the arrows of a month and the menus of months and years follow Base Web 18.2.0 (npm package `baseui`,
folder `datepicker`); the look of those menus follows "Month Year selector" in "Date Elements".

## Use it for

- A date in a form: `DatePicker`, a field that opens a calendar.
- A date that is the main thing on the screen or in a sheet: `Calendar`.
- A period such as a stay or a rental: `RangeCalendar`.
- A quick choice in the next days, in a low sheet: `Calendar` or `RangeCalendar` with `view = CalendarView.Week`.

## Use something else

| Need | Use |
|---|---|
| A day and a time in the next days or weeks | `DateTimePicker`, see [Time picker](time-picker.md) |
| A time or a duration | [Time picker](time-picker.md) |
| A date far back, such as a birthday | [Text fields](text-field.md). The calendar moves by one month per tap only |

## Code

```kotlin
val today = LocalDate(2026, 5, 14) // from the clock of the app
var deliveryDay by remember { mutableStateOf<LocalDate?>(null) }

DatePicker(
    selected = deliveryDay,
    onSelect = { deliveryDay = it },
    today = today,
    modifier = Modifier.padding(horizontal = 16.dp),
    label = "Delivery day",
    placeholder = "Choose a day",
    hint = "We deliver Monday to Saturday",
    minDate = today,
    maxDate = today.plus(60, DateTimeUnit.DAY),
    isEnabled = { it.dayOfWeek != DayOfWeek.SUNDAY },
)
```

```kotlin
val today = LocalDate(2026, 5, 14)
var start by remember { mutableStateOf<LocalDate?>(null) }
var end by remember { mutableStateOf<LocalDate?>(null) }
var day by remember { mutableStateOf<LocalDate?>(null) }

// The first tap sets the start, the second the end.
RangeCalendar(
    start = start,
    end = end,
    onRangeChange = { from, to -> start = from; end = to },
    month = today,
    minDate = today,
    firstDayOfWeek = DayOfWeek.MONDAY,
)

// A short text below each day, such as a price.
Calendar(
    selected = day,
    onSelect = { day = it },
    month = today,
    minDate = today,
    dayLabel = { if (it >= today) "$42" else null },
)
```

```kotlin
val today = LocalDate(2026, 5, 14)
var day by remember { mutableStateOf<LocalDate?>(today) }

// One week. People swipe it sideways or use the arrows.
Calendar(
    selected = day,
    onSelect = { day = it },
    month = today,
    minDate = today,
    view = CalendarView.Week,
)
```

```kotlin
val today = LocalDate(2026, 5, 14)
var day by remember { mutableStateOf<LocalDate?>(null) }

// The small size for a narrow place, and the month and the year as two buttons that each open a menu.
Calendar(
    selected = day,
    onSelect = { day = it },
    month = today,
    minDate = today,
    size = CalendarSize.Small,
    monthYearSelector = true,
)

// The same calendar from a field.
DatePicker(selected = day, onSelect = { day = it }, today = today, label = "Pickup day", calendarSize = CalendarSize.Small)
```

`month` is any day of the month or week that shows first. `firstDayOfWeek` is Sunday by default, in `DatePicker` too.

Translate once for the app with `BaseTheme(strings = BaseStrings(selectDate = ..., dateTime = DateTimeStrings(...)))`. `DateTimeStrings` holds
the month and weekday names (`shortWeekdays` starts with Monday), the names of the arrows (`previousMonth`, `nextMonth`, `previousWeek`, `nextWeek`), and the order of a date: `monthTitle` for
"May 2026", `longDate` for "May 14, 2026", `monthDay` for "May 10" at the start of a range in one year. `format` of `DatePicker`
changes only the text in the field, "May 14, 2026" with a short month by default.

## Rules

- MUST turn off days that cannot be chosen, such as days that are over: `minDate = today` (video).
- MUST show a period without a gap, also when it runs from one month into the next: the empty places at the end of the first month
  and at the start of the second are filled too (video). The library does it.
- MAY show one short text below each day, such as a price (video): `dayLabel`.
- SHOULD show a whole month when people look far ahead, on a screen or in a sheet of half the screen (video).
- SHOULD show a week when the choice is quick and nobody needs to look far ahead (video): `view = CalendarView.Week`.

## Specs

| Part | Value |
|---|---|
| Field | a [text field](text-field.md) with a calendar icon at the end: `size` 36, 48 or 56 high. One line; with text above 130% it gets a second line before it is cut. The 130% and the 2 lines are the library's own: Base's text field may cut or wrap its input |
| Calendar in the popup of the field | up to 344 wide, 8 below the field, corners 16 |
| `Calendar` on its own | full width, padding 12, fill `backgroundPrimary` |
| Title | `labelLarge`, centered between two arrow buttons of 48. The arrows have no fill, also while disabled. Small: `labelMedium` and arrows of 36 with 6 of space around them, so that they still take 48 |
| Title of a month | "May 2026" (video) |
| Title of a week | its month, "May 2026", or both months with the year once, "April – May 2026". Across a new year both have their year, "December 2026 – January 2027". It may take two lines |
| Height of a week | 176, with texts below the days 196 |
| Weekdays | two letters, `labelMedium`, `contentTertiary`, row of 52 |
| Day | circle of 48 in a row of 52. Where a seventh of the width is less, such as in the popup, the whole circle gets smaller; `paragraphMedium` |
| Day with a text below (video) | 48 x 70 with round ends in a row of 72; the text is 2 below the number, `paragraphXSmall`, `contentTertiary`, one line |

The sizes above are `CalendarSize.Medium`, the default. `CalendarSize.Small` (Figma 19295:67936, Calendar Date Size=Small in
21969:376953):

| Part | Small |
|---|---|
| Height of a week | 160, with texts below the days 180 |
| Weekdays | `labelSmall`, `contentTertiary`, row of 44 |
| Day | circle of 40 in a row of 44, `paragraphSmall` |
| Day with a text below | 40 x 60 in a row of 64; the text right below the number, `paragraphXSmall` |
| Band of a period | 36, with texts below the days 56 |
| Padding | 12, the same as Medium. The Figma file has 12 and 13 |

`DatePicker` opens the size of `calendarSize`, `CalendarSize.Medium` by default. Its `size` is the size of the field.

### Month and year selector

`monthYearSelector = true` replaces the title of a month with two buttons, the month and the year. Each opens a menu of the
"Month Year selector" of the Figma file (node 21969:376953, Menu=False and Menu=True).

| Part | Value |
|---|---|
| Buttons | tertiary [buttons](button.md) with a chevron down at the end, one line, centered between the arrows. Medium calendar: `ButtonSize.Medium` (48). Small: `ButtonSize.Small` (36), which may take the 6 of space around the arrows. Both are the library's own, one size below the Figma file (Large and Medium): the Figma sizes do not fit "September 2026" between the arrows of a phone |
| Menu | directly below the buttons, as wide as both, corners 16, `backgroundPrimary` of the elevated theme, shadow `ShallowBelow` (0 4 16, 12%) |
| Options | rows of a [menu](menu.md): `paragraphMedium`, or `paragraphSmall` in a Small calendar. Rows of 48, the library's own: the Small menu of the Figma file has rows of 36 |
| Height of the menu | 4 rows, then it scrolls with a bar of 4 at the end. It opens with the shown month or year in the second row |
| Shown month or year | filled with the gray of a picked option in a [Select](select.md) list (Figma: 8% black) |

- Weekdays: the calendar in Base's video shows two letters, "Su Mo Tu"; Base's Dates page asks for three, "Mon". The library
  follows the video, the source of the component.
- Ranges: Base's Dates page asks for an en dash with spaces in its summary, and without spaces in its examples. The library uses
  the spaces.

## States

| State of a day | Look |
|---|---|
| Enabled | `contentPrimary`, no fill |
| Picked, start or end | fill `backgroundInversePrimary`, text `contentInversePrimary` (video) |
| Inside the period | band in `backgroundTertiary` from start to end (video), 44 high and with texts below the days 66, also through the empty places before day 1 and after the last day when the period goes on there |
| Touched | line of 2 in `borderSelected` and fill `backgroundTertiary`, the library's own: the video names a pressed state but does not show it. A picked day darkens or lightens like other controls |
| Under a mouse | line of 2 in `borderSelected`, no fill, the library's own |
| Disabled | number and text `contentStateDisabled`, grayed out as in the video |

The field has the states of a [text field](text-field.md): open, error, success, incomplete, complete and disabled. Pass them with `status`
and `enabled`.

## Behavior

- A tap on the field opens the calendar at the picked date, or at `today`. A tap on a day picks it and closes the calendar (from
  Base Web). A text field that had the focus loses it, so the keyboard does not come back.
- The arrows move by one month or one week. They are disabled before `minDate` and after `maxDate`.
- Days outside `minDate` and `maxDate`, and days that `isEnabled` refuses, cannot be tapped.
- In a period, a tap on a day before the start, or a third tap, begins a new period: `end` becomes `null`. Start and end may be the
  same day. Both are the library's own: the video shows only a start, then an end.
- A period may run across days that are turned off, the library's own. Check it in `onRangeChange` if that is not allowed.
- In a week view the days and their weekday names follow the finger sideways. One swipe moves one week and stops at `minDate` and
  `maxDate`. The days of a week show together, also when they belong to two months.
- A month shows only its own days. It does not move with a swipe. In right-to-left layouts the week runs from right to left.
- `DatePicker` always opens a month.
- Month and year selector (Base Web): a tap on the month or the year opens its menu, a second tap closes it, a tap on the other
  button opens the other menu. A tap on an option shows that month; it does not pick a date. A tap on the days, back, Escape or an
  arrow closes the menu; an arrow also moves the month. The menu of months has the 12 months of the shown year. The menu of years
  goes from the year of `minDate` to that of `maxDate`, or from 2000 to 2030 without them, and always has the shown year. Months,
  and years in which the shown month is, outside `minDate` and `maxDate` are disabled. A week keeps its title.
- `openMenu` opens a menu when the calendar first shows, as the Figma file shows it with Menu=True. After that people open and
  close it.
- The menu lies over the days, inside the calendar, the library's own: Base Web opens it as a popover. So a calendar near the bottom
  of a screen needs room for 4 rows below its title.
- Not in the library, but in the Figma file and the video: months below each other that scroll, with the title at the left and without
  arrows.
- Not in the library, but in Base Web: two months next to each other, quick choices such as "Last week", typing a date, and a field
  for a period. For a period in a form, open `RangeCalendar` in a [Sheet](sheet.md).

## Accessibility

Base gives no screen reader text for the calendar. "Selected", the heading and the announcement of a new month follow Base's
screen reader pages. The rest is the library's own: a day read as its full date, a week read as its first and last day, and the
weekday names skipped.

- Each day is a button that is read as the full date, "May 14, 2026", with "Selected" or "Disabled". The text below it is read too.
- The arrows are read as "Previous month" and "Next month", or "Previous week" and "Next week". The title is a heading. TalkBack and
  VoiceOver announce the new month after a tap on an arrow. In a week they say its first and last day instead of the title,
  with the year once when both are in the same year: "May 10 – May 16, 2026".
- The field is one element: label, hint, value, "Delivery day, We deliver Monday to Saturday, May 14, 2026". MUST have a `label`.
- With `monthYearSelector` there is no heading. The two buttons are read as "December, Button, Collapsed" and "2026, Button,
  Expanded" while their menu is open; TalkBack reads them again when the month changes and VoiceOver announces the new month.
  Base Web says "Month, December": `DateTimeStrings` has no words for "Month" and "Year" yet, so the library reads the name only.
- While a menu is open the days are hidden from screen readers. The options are read with "Selected" for the shown month or year,
  and "Disabled" for those out of reach. Keyboard: Tab goes from the buttons into the open menu, then to the next arrow.
- The short weekdays are skipped by screen readers.
