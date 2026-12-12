# Punctuation and style

Which marks to use, where, and with which spaces.

Source: https://base.uber.com/6d2425e9f/p/753d46, https://base.uber.com/6d2425e9f/p/136623

The main rule: leave out every mark that the text does not need to be clear. Marks also change the tone, see
[Voice and tone](voice-and-tone.md).

## End of a text

| Text | End punctuation |
|---|---|
| Header, title, button, label | None |
| Header with 2 or more sentences or phrases | After each one: "Your garden. Your rules." |
| Header that is a question | Question mark, even if it is not a full sentence: "Where to next?" |
| Body text under a header: onboarding, dialogs, error dialogs, value propositions, explanations | Yes, after every sentence |
| Toast, tooltip, list item, placeholder, inline error and other single sentences that stand alone | None |
| Accessibility labels | None. See [Screen readers](../accessibility/screen-readers.md) |
| Text of something in progress | Ellipsis: "Saving photo…" |

```kotlin
EmptyState(
    title = "No saved recipes",                                   // header: no period
    description = "Save a recipe to find it here, even offline.", // body: period
)

val toasts = rememberToastState()
toasts.show("Recipe saved", Status.Positive) // one standalone sentence: no period
```

## Marks

| Mark | Rules | Write | Not |
|---|---|---|---|
| Ampersand & | Only in formal names or when space is tight. No comma before it. Not for style, and no "+" instead. In a button between 2 verbs, but one verb is better | Terms & Conditions | Save + close |
| Apostrophe ’ | Singular owner: ’s, also after s. Plural owner with s: only ’. Other plurals: ’s. Place or company names whose last word is plural: only ’ | James’s order, guests’ names, children’s menu | James’ order |
| | Left-out letters and digits | can’t, the ’90s | |
| Colon : | Before a list, unless the list is part of the sentence. After it a capital letter only for a proper noun or a full sentence | Bring these: a towel, water, and a lock | |
| | Not after the label of a field | Last name | Last name: |
| Comma , | Before "and", "or", "but" in a list of 3 or more (Oxford comma). Not before & | tea, juice, and water | tea, juice and water |
| | Before "which", not before "that" | The gym, which opens at 6 AM, is free | The room, that you booked |
| | Around a name that you speak to | Lena, your table is ready | Lena your table is ready |
| Em dash — | With spaces. For emphasis or to set off an example. Rarely: it is long and hard to translate. Not before a full sentence: use 2 sentences. Not two hyphens | Quiet hours — before 8 AM, for example — cost less | Sale near you — go now. |
| En dash – | Only for ranges of numbers, money, dates and times. No spaces | 7 AM–1 PM | 7 AM – 1 PM |
| Ellipsis … | One character, not three dots. Only at the end of a text about something that ends soon, with a progress indicator. Not for left-out words, not in a button, not in a header | Adding card… | Add card... |
| Exclamation point ! | Avoid. Only for something really worth it, such as a first success. Never 2 in a row, at most 1 per text and per screen | You finished your first course! | Welcome back! |
| Question mark ? | At most 1 per screen, only for real questions | Change stop? | Ready? Set? |
| Semicolon ; | Rarely, to save space. 2 short sentences are easier to scan | Seats are limited. Book early. | Seats are limited; book early |
| Slash / | Means "per". Also in 24/7. Never a backslash | $22/hr | |

## Hyphen

Use it:

| When | Examples |
|---|---|
| A prefix makes a double vowel, an odd word, or another word | re-enter, co-owner, re-create |
| An adverb such as "well" and a word form one adjective | well-known route |
| Several words, or a number and a word, form one adjective before a noun | same-day delivery, 4-door car |
| Without it the meaning changes | small-business owners |

Do not use it:

| When | Examples |
|---|---|
| Most prefixes | nonstop, prearrange |
| The words come after the noun | The service is best in class |
| After an adverb that ends in -ly | a newly opened shop |

When you are not sure about a word, check the Merriam-Webster dictionary.

## Typing the marks in Kotlin

Type the dashes and the ellipsis as single characters, not as `--` or `...`.

| Mark | Character | Kotlin escape |
|---|---|---|
| Ellipsis | … | `\u2026` |
| En dash | – | `\u2013` |
| Em dash | — | `\u2014` |
| Apostrophe | ’ | `\u2019` |

```kotlin
Spinner(label = "Uploading…")
Text("Open 9 AM–6 PM, Mon–Fri")
```
