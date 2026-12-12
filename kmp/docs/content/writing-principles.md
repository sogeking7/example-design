# Writing principles

How to write every string in the app: who it is for, what comes first, which words to pick, and how to check the result.

Source: https://base.uber.com/6d2425e9f/p/4245c4, https://base.uber.com/6d2425e9f/p/757b7d,
https://base.uber.com/6d2425e9f/p/03856f, https://base.uber.com/6d2425e9f/p/98326d

Related: [Voice and tone](voice-and-tone.md), [Messages](messages.md), [UI text rules](ui-text-rules.md),
[Punctuation](punctuation-and-style.md), [Numbers, dates, money](numbers-dates-money.md),
[Inclusive language](inclusive-language.md), [Global writing](global-writing.md)

## Terms

| Term | Meaning |
|---|---|
| Brand | Everything people connect with a company or product: experiences, symbols, pictures, words, values |
| Voice | The personality of the brand in words. It never changes |
| Tone | The attitude of one text. It changes with the moment |
| Value proposition | A short statement of why someone should choose a product or feature, from that person's point of view. Not a description and not a buzzword |

## Rules

People first:

- MUST help the person reach their goal first. What the business needs comes second.
- MUST think about where the person is in their whole time with the app, not only about this one screen.
- MUST speak to the person as "you" and "your" in body text. Do not write about them.
- SHOULD use "we", "us" and "our" for things the company or its people do.
- MUST NOT use "we" where it sounds like people do what software does, such as matching two users. Write
  "You get a new courier automatically", not "We pick a new courier for you".

Order:

- MUST make the most important message the most visible one, by place, size and style.
- MUST start headers and body text with the goal of the person, then the action. "To keep your seat, pay by Friday", not
  "Pay by Friday to keep your seat".

Clear:

- MUST be clear before anything else.
- MUST be exact. "Ready within 10 minutes", not "Ready soon". Say what was wrong with the photo, not that there was "a
  problem".
- MUST use the same word for the same thing everywhere in the app.
- MUST use as few words as possible. Each word needs a reason to be there.

Conversational:

- SHOULD sound like one person talking to another: direct and informal. "What are you looking for?", not "Enter search term".
- SHOULD use common contractions, see [UI text rules](ui-text-rules.md).
- SHOULD keep articles ("a", "the") and possessives ("your") in sentences. They help people who read in a second language.
  Button labels rarely need them.

Positive:

- MUST describe a situation with positive words. "Your profile needs a photo", not "Your profile is incomplete".

Simple:

- MUST use short, basic words, short phrases and short sentences.
- MUST use the simplest form of a verb: "Do you want to", not "Would you like to".
- MUST write in the present. Use the future only when the present would be unclear.
- MUST use the simple past for what is already done: "You picked the large box", not "You have picked the large box".
- SHOULD use the active voice. The passive is fine when it is shorter or kinder: "Invoice sent", "Your parcel is being
  packed".
- MUST NOT use jargon, slang, or words that only the team knows.
- MUST spell out acronyms where possible, and always the uncommon ones.
- MUST limit special names for features. A few help people remember; many make the screen hard to read. MUST NOT turn normal
  words into feature names with capital letters.

Neutral:

- MUST NOT tell people how to feel.
- MUST NOT use judging adjectives: great, easy, helpful, simple, best, amazing, friendly.
- MUST NOT use filler adverbs: always, never, quickly, simply.

Independent of the layout:

- MUST NOT use direction words such as "below", "above" or "to the left". They break in right-to-left languages, for screen
  readers, and when the screen changes.
- SHOULD NOT name the control (button, tab, menu, field, checkbox, switch) when you can avoid it. Use its label or what the
  person wants to do. "Find your receipts in **Orders**", not "Tap the **Orders** tab".

Format:

- MUST use sentence case. "OK" is written in capitals.
- MUST break long body text: every 5 lines or after every sentence, whichever is longer.
- MUST plan for translation: text gets about 40% longer. See [Global writing](global-writing.md).

## Word choice

| Write | Not |
|---|---|
| use | utilize |
| pay | authorize payment |
| choose, review, open | click, tap on the button |
| wrong | incorrect |
| issue | error |
| couldn't | failed, unable to |
| needs attention | something's wrong |
| you're ready | you're all set |
| earned | scored |
| OK | Ok, Okay |

## Dynamic content

Names, deadlines, times and places change the length of a string.

- MUST place the value where it is least likely to be cut off.
- MUST check the longest possible value. It must not add lines that the layout has no room for.
- MAY use another text for long values, for example the name only when it has fewer than 6 characters.

```kotlin
// top level
@Composable
fun GreetingHeading(firstName: String) {
    // Short names go first, where they are never cut off. Long names are left out.
    Heading(if (firstName.length < 6) "$firstName, add a profile photo" else "Add a profile photo")
}
```

## Before and after

```kotlin
// Goal first, then the action. Exact time. No control names.
Banner(
    title = "Keep your table",
    message = "To keep your booking, confirm it by 6 PM.",
    actionText = "Confirm",
    onAction = { },
)
```

| Before | After | Why |
|---|---|---|
| Please click the button below to upload your document | Upload your license | No direction, no control, shorter |
| Your subscription will be renewed on Mar 4 | Your plan renews on Mar 4 | Present tense, active, simple word |
| It's super easy to add a card | Add a card | No judgment |
| Delivery details have been successfully updated | Delivery details updated | Short passive |
| We can't show your map because location is off | To see the map, turn on location | Goal first, positive |

## Check a text

Read the finished screen through four lenses. Fix the text when an answer is no.

| Lens | Question |
|---|---|
| Task: actionable | Can the person do something with this information? |
| Task: relevant | Does it matter here and now? |
| Task: complete | Is everything there that the person needs? |
| Task: helpful | Does it bring the person closer to the goal? |
| Voice: simple | Is only the essential left? |
| Voice: clear | Do many different people understand it? |
| Voice: empathetic | Does it show that we understand the person, and leave them in control? |
| Voice: conversational | Does it sound human and like the brand? |
| Substance: organized | Does the structure fit the moment and the design? |
| Substance: consistent | Does it follow these guides? |
| Substance: accurate | Is it true and open? |
| Substance: differentiated | Is it made for this moment, and does it add to the rest of the screen instead of repeating it? |
| Presentation: scannable | Can someone get the point at a glance? |
| Presentation: targeted | Does the right person see it at the right time? |
| Presentation: equitable | Can people with different identities, needs and abilities use it? |
| Presentation: localizable | Does it work in other languages, cultures and markets? |

## Rules for single components

Each of these guides has its own content section: [Radio](../components/radio.md), [Star rating](../components/star-rating.md),
[Checkbox](../components/checkbox.md), [Badge](../components/badge.md), [Empty state](../components/empty-state.md),
[Progress bar](../components/progress-bar.md), [Progress circle](../components/progress-circle.md),
[Tag](../components/tag.md), [Avatar](../components/avatar.md), [Dialog](../components/dialog.md),
[Snackbar](../components/snackbar.md), [Toast](../components/toast.md), [Tooltip](../components/tooltip.md).

The words that components show or say on their own, such as "Close" and "Clear text", are English. Translate them once with
`BaseTheme(strings = BaseStrings(…))`, see [Global writing](global-writing.md#default-strings-of-the-library).
