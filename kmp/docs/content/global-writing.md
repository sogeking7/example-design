# Global writing

How to write English text and set up strings so that they work in every language.

Source: https://base.uber.com/6d2425e9f/p/4360d6, https://base.uber.com/6d2425e9f/p/03856f

Uber translates into more than 50 languages, and more than half of its users do not use English. Plan for translation from the
first string on.

## Rules for text

- MUST be short. Translated text can be 40% longer. Very short English texts can triple, see
  [Push notifications](messages.md#push-notifications).
- MUST be easy enough for a child of about 10 (US 4th grade): no big words, simple sentences, long ones split in two.
- MUST NOT use idioms, jokes, plays on words, jargon or everyday slang. They get translated word by word.
- MUST NOT use several similar words to show a small difference, such as "offers", "deals" and "promotions". Many languages have
  one word for all of them.
- MUST NOT use direction words: left, right, above, below. The layout turns around in right-to-left languages.
- SHOULD NOT use abbreviations, acronyms or initial letters. "pt" for points does not exist in many languages.
- SHOULD NOT use metaphors such as "home" or "feed" without a note. "Home" could become the word for a house.
- MUST end the text before it goes to translation. Each later change means a new translation.
- SHOULD think further than words: pictures, videos, formats and the feature itself must fit other places and cultures.

## Rules for strings

- MUST put a sentence with its variables into one string with placeholders. MUST NOT join parts with `+`. Other languages need
  another word order.
- SHOULD NOT use variables when another wording works.
- MUST count the longest value of a variable when there is a character limit.
- MUST watch the words around a variable. Gender and number of an unknown name or noun can change them.
- MUST NOT start a list of choices with half a sentence that the choices complete. The introduction must be a full idea:
  "Choose a delivery time", not "Deliver it:".
- MUST translate all strings, also the ones that only screen readers read.
- MUST add a note for the translator when a word has several meanings: close, lead, minute, object, accent, produce. "min" can
  be read as minimum.

| Write | Not |
|---|---|
| `"%1$s %2$s, %3$s"` as one string: color, model, plate | three strings joined in code |
| Choose a date range | The date is: |
| Join to get member offers | Members get deals, guests get promotions |
| See your receipts | See your receipts below |
| Start | Start now |
| Open late | For night owls |

## Notes for translators

Translators see single strings, not the screen. Write in the comment of the string:

1. What exactly it means.
2. Who reads it, for example a customer or a courier.
3. What else is on the screen.
4. Synonyms that must not be used.
5. The character limit, and what each placeholder stands for. Add an example value too (the library's own rule).

```xml
<!-- Button on the checkout screen, read by customers. Verb: to end the order without paying.
     Max 15 characters in all languages. Do not use the word for "delete". -->
<string name="checkout_cancel">Cancel</string>

<!-- Sentence in the order status. %1$s = name of a shop ("Green Corner"), %2$s = time ("6:30 PM"). -->
<string name="order_ready">%1$s has your order ready at %2$s</string>
```

## Rules for layout

- MUST let text wrap. Do not set a fixed width or height on something with text in it (the library's own rule).
- MUST keep button labels so short that they still fit on one line with 40% more characters. `Button` cuts longer labels off.
  Only with text above 130% it gives them a second line by itself. Pass `maxLines = 2` if a language needs it at every size.
- MUST NOT place two texts side by side that only fit in English. A [button dock](../components/button-dock.md) stacks its
  buttons for this reason.
- MUST use `start` and `end`, never left and right, in paddings and alignments. Base asks to align text the way the language
  is read and mirrors some components; paddings are the library's own rule.
- MUST let directional icons flip in right-to-left layouts. `Icon` does this by itself for arrows and chevrons. For your own
  drawings use `Modifier.mirrorInRtl()`.
- MUST take number, date, time and currency formats from the locale. The formats in
  [Numbers, dates, money](numbers-dates-money.md) are for US English. Base only says that the phone's language changes the
  currency format, and that 24-hour time comes with the locale: the rest is the library's own rule.

Check a screen with long text and from right to left:

```kotlin
// top level
@Composable
fun LongTextCheck(screen: @Composable () -> Unit) {
    // Wrap a screen with this in a preview or screenshot test, and pass strings that are 40% longer.
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { screen() }
}
```

## Default strings of the library

Components show or say some words on their own: "Close", "Loading", "Select", "3 stars", the names of the months. All of them are
in `BaseStrings`, in English. Most are only heard, by people who use a screen reader.

- MUST translate them once, at the top of the app, with `BaseTheme(strings = …)`. Every component then uses them.

```kotlin
// top level
private val GermanStrings = BaseStrings(
    close = "Schließen",
    dismiss = "Ausblenden",
    loading = "Wird geladen",
    select = "Auswählen",
    remove = { item -> "$item entfernen" },
    stars = { count -> if (count == 1) "1 Stern" else "$count Sterne" },
    dateTime = DateTimeStrings(
        months = listOf(
            "Januar", "Februar", "März", "April", "Mai", "Juni",
            "Juli", "August", "September", "Oktober", "November", "Dezember",
        ),
        shortWeekdays = listOf("Mo", "Di", "Mi", "Do", "Fr", "Sa", "So"),
        longDate = { month, day, year -> "$day. $month $year" },
        monthDay = { month, day -> "$day. $month" },
    ),
    // and so on for the other words
)

@Composable
fun App(language: String, content: @Composable () -> Unit) {
    BaseTheme(strings = if (language == "de") GermanStrings else BaseStrings(), content = content)
}
```

In a real app, take each word from the string resources.

| Group | Words of `BaseStrings` |
|---|---|
| Buttons without text | `close`, `dismiss`, `clear`, `increase`, `decrease`, `showPassword`, `hidePassword`, `retry`, `remove`, `cancelUpload`, `previousPage`, `nextPage`, `page`, `expand`, `collapse`, `moveUp`, `moveDown`, `reorder`, `reorderHint` for VoiceOver, `reorderAction` for TalkBack |
| Visible texts | `search`, `select`, `selectDate`, `noResults`, `upload`, `capture`, `uploadFailed`, `previous`, `next`, `ofPages` |
| States | `loading`, `percentComplete`, `expanded`, `collapsed`, `error`, `hasError`, `readOnly`, `filledOut`, `notFilledOut`, `valid`, `uploadSuccessful`, `sortedAscending`, `sortedDescending`, `secondsLeft`, `minimized`, `halfScreen`, `fullScreen`, `stepDone`, `stepCurrent`, `stepAhead` |
| States that only iOS needs | `on`, `off`, `checked`, `unchecked`, `mixed`. Android translates its own |
| Names of parts | `sheetHeight`, `rating`, `pageControl`, `pinCode`, `country`, `phoneNumber` |
| Positions and amounts | `itemOf`, `pageOf`, `slotOf`, `stepOf`, `characters`, `noRating`, `stars`, `starsOf`, `rated` |
| Dates and times, in `dateTime` | `months`, `shortMonths`, `shortWeekdays`, `hour`, `minute`, `period`, `date`, `am`, `pm`, `previousMonth`, `nextMonth`, `previousWeek`, `nextWeek`, `hourUnit`, `minuteUnit`, `duration`, `monthTitle`, `longDate` |

Parameters such as `closeLabel`, `dismissLabel` and `placeholder` replace one word in one place, for example when the button of one
sheet needs a name of its own.

- MUST translate the country names of [PhoneNumberField](../components/phone-and-card-fields.md) too. They are not in `BaseStrings`,
  but come from its `countries`.
