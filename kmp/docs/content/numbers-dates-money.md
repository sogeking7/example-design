# Numbers, dates, times and money

Exact formats for US English. Base says its money rules apply to all currencies, and that the language of the phone can
change a currency's format. Other languages use the format of their locale (the library's own rule).

Source: https://base.uber.com/6d2425e9f/p/808e2f, https://base.uber.com/6d2425e9f/p/44a4df,
https://base.uber.com/6d2425e9f/p/266429, https://base.uber.com/6d2425e9f/p/167601

## Numbers

| Topic | Rule | Write | Not |
|---|---|---|---|
| Digits | Always, also in headers and at the start of a sentence | 3 orders completed | Three orders completed |
| Hyphenated words | Spell the number out | one-time fee, first-rate | 1-time fee, 1st-rate |
| Whole values | No decimals. Exception: receipts and lists of amounts | 4 mi | 4.0 mi |
| Over 999 | Comma | 1,500 and 125,400 | 1500 |
| Negative | Hyphen, no space | -5 | - 5 |
| Large | No K, M or B | 100,000, "3 million", "2.1 million miles" | 100K, 3M |
| Order | Digits | 1st, 2nd, 9th | first, ninth |
| Order in dates | Not used when the month is there | Jan 7 | Jan 7th |
| Percent | Symbol | 10% off | 10 percent off |
| Range | En dash, no spaces, also in body text | 5–7 visits a month | 5-7, 5 – 7, 5 to 7 |
| Percent range | Symbol on both values | 50%–55% | 50–55% |

### Distances

- Over 1: 1 or 2 decimals, never a zero at the end: "1.5 km", "1.72 km", not "2.30 km".
- Under 1: a zero before the point: "0.5 mi", not ".5 mi".
- On maps: whole feet and meters, at most 1 decimal for miles and kilometers. See [UI text rules](ui-text-rules.md#text-on-maps).

### Phone numbers

- Hyphens, no spaces, no parentheses: "415-555-1212".
- US numbers: no leading 1.
- International: plus sign, country code, space, then the number with hyphens: "+31 20-808-2778".

## Dates

| Topic | Rule | Write | Not |
|---|---|---|---|
| Days, months | First 3 letters, no period, also in body text | Tue, Dec 25 | Tue., December 25 |
| Unclear short form | Spell it out where the short form looks odd or unclear, as "Apr 3." at the end of a sentence in Base's example | Closed until April 3. | Closed until Apr 3. |
| Short and long | Do not mix | Tue, Dec 25 | Tue, December 25 |
| Short on space | Slashes, no zeros in front, 4-digit year if possible. Order by locale: Base shows 3/25/2018 and 25/3/18, the rule is the library's own | 3/25/2018 | 03/05/2016 |
| Ordinals | Only without a month | On the 1st and 15th of each month | Nov 22nd |
| Weekday | Comma after it | Thu, Jul 21 | Thu Jul 21 |
| Year after a day | Comma before it | Jul 15, 2020 | Jul 15 2020 |
| Year after a month | No comma | Nov 2020 | Nov, 2020 |
| Range | En dash, no spaces | Jul 3–4, Mon–Fri, Jun–Aug 2019 | Jul 3 – 4 |
| Range in one year | Year once, at the end | Feb 3–Jul 8, 2022 | Feb 3, 2022–Jul 8, 2022 |

## Time

| Topic | Rule | Write | Not |
|---|---|---|---|
| AM, PM | Capitals, a space before, no periods | 7:30 AM | 7:30am, 7:30 A.M. |
| On the hour | No ":00" | 5 PM | 5:00 PM |
| 12 o'clock | "noon" and "midnight", lowercase, if there is room | 9 PM to midnight | 9 PM to 12 AM |
| Time zone (US, Canada) | 2 letters, only when needed | 5 PM ET | 5 PM EST |
| Time zone elsewhere | The local custom, for example 4 letters in Australia | 5 PM AEST | |
| Range | En dash, no spaces | 6:15–7:15 PM | 6:15 – 7:15 PM |
| Range in one half of the day | AM or PM once, at the end | 3–6:30 PM | 3 PM–6:30 PM |
| Range over noon | Both | 6:30 AM–7:15 PM | |
| Mixed styles in a range | Fine | 3–4:30 PM | 3:00–4:30 PM |
| Range in a sentence | Words, and AM or PM on both | Come between 6 PM and 8 PM. | Come between 6–8 PM. |
| Range in a sentence, no room | En dash without a preposition | Open 6–8 PM today | Open from 6–8 PM today |
| Pickers and other controls | One style for all values, with ":00" | 3:00, 3:30, 4:00 | 3, 3:30, 4 |
| Units | hr, min, sec, singular, no period. In body text spell them out if there is room | 3 hr 4 min | 3h 4m, 3 hrs |

US time zones: PT (Pacific), MT (Mountain), CT (Central), ET (Eastern), GT (Greenwich). 24-hour time comes with the locale.

Translators may read "min" as "minimum". Add a note to the string.

## Money

| Topic | Rule | Write | Not |
|---|---|---|---|
| Form | Symbol and digits, also in headers and at the start of a sentence | $30 added to your balance | Thirty dollars, 30 dollars |
| Whole amounts in text | No decimals | $25 | $25.00 |
| Under 1 | Zero, point, 2 decimals | $0.15 | 15¢, 15 cents |
| Nothing to pay | "$0" | $0 delivery fee | zero, free delivery |
| "Free" | Only for things without a price | 5 free guest passes | |
| Negative | Hyphen before the symbol | -$25 | $-25 |
| Large | Comma, no K | $125,000 | $125K |
| Range | Symbol on both, en dash, no spaces | $25–$50 | $25–50, $25 – $50 |
| Range with mixed decimals | Fine | $10–$14.75 | $10.00–$14.75 |
| Lists: receipts, balances, earnings | Always 2 decimals, so that the points line up | $0.00, -$30.00, $12.50 | $0, $12.5 |

The currency format depends on the language of the phone: one person sees "€10", another "EUR 10". Never build it by hand for
other locales. Use the formatter of your app or platform (the library's own rule).

## Code

The library does not format values, except dates and times inside its pickers. `BaseTheme.strings.dateTime` has the names of the
months and weekdays, and AM and PM. Keep the rules above in one place of your app:

```kotlin
// top level
/** "Tue, Dec 25" or "Tue, Dec 25, 2029". Pass `BaseTheme.strings.dateTime` for the translated names. */
fun LocalDate.short(words: DateTimeStrings, withYear: Boolean = false): String {
    val day = "${words.shortWeekdays[dayOfWeek.ordinal]}, ${words.shortMonths[month.ordinal]} ${this.day}"
    return if (withYear) "$day, $year" else day
}

/** "5 PM", "7:30 AM", "noon" */
fun LocalTime.short(words: DateTimeStrings): String {
    if (minute == 0 && hour == 12) return "noon"
    if (minute == 0 && hour == 0) return "midnight"
    val half = if (hour < 12) words.am else words.pm
    val number = if (hour % 12 == 0) 12 else hour % 12
    return if (minute == 0) "$number $half" else "$number:${minute.toString().padStart(2, '0')} $half"
}

/** "$1,250", "-$0.99". With [list] always two decimals: "$1,250.00". */
fun dollars(cents: Long, list: Boolean = false): String {
    val amount = if (cents < 0) -cents else cents
    val whole = (amount / 100).toString().reversed().chunked(3).joinToString(",").reversed()
    val rest = (amount % 100).toString().padStart(2, '0')
    val text = if (rest == "00" && !list) whole else "$whole.$rest"
    return (if (cents < 0) "-$" else "$") + text
}
```

```kotlin
// A receipt: two decimals everywhere, the total last.
ListItem("Subtotal", trailing = { ListItemTrailingText("$18.40") })
ListItem("Delivery", trailing = { ListItemTrailingText("$0.00") })
ListItem("Discount", trailing = { ListItemTrailingText("-$3.00") })
ListItem("Total", trailing = { ListItemTrailingText("$15.40") })
```

`DurationPicker` shows "h" and "m" by default, as Base's time picker page draws it. Base's Time and Abbreviations pages
ask for "hr" and "min" instead: the library follows the component page. `hourUnit` and `minuteUnit` change them in one
place, the same names in `DateTimeStrings` change them in the whole app:

```kotlin
var length by remember { mutableIntStateOf(90) }
DurationPicker(
    minutes = length,
    onMinutesChange = { length = it },
    label = "Length of the visit",
    hourUnit = "hr",
    minuteUnit = "min",
)
```

In a Kotlin string a `$` before a digit is a plain character. Before a letter write `\$`.

## Read aloud

Screen readers may read short forms letter by letter. For money, dates and codes, give the element a spoken form, see
[Screen readers](../accessibility/screen-readers.md#numbers-and-codes).
