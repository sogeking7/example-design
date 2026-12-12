# UI text rules

Capital letters, abbreviations, acronyms, contractions, emojis, preferred words, and text on maps.

Source: https://base.uber.com/6d2425e9f/p/471fac, https://base.uber.com/6d2425e9f/p/2333c9,
https://base.uber.com/6d2425e9f/p/91854b, https://base.uber.com/6d2425e9f/p/3083fb,
https://base.uber.com/6d2425e9f/p/66747a, https://base.uber.com/6d2425e9f/p/20ad03,
https://base.uber.com/6d2425e9f/p/19e792

## Capital letters

- MUST use sentence case for everything: headers, subheaders, buttons, labels, tabs, menu items. Only the first word gets a
  capital letter.
- MUST keep capitals for proper nouns: cities, people, days of the week, months.
- MUST keep capitals for formal names of products, features and programs, and for some legal documents ("Terms & Conditions").
- MUST write "OK" in capitals, and "GO" on the GO button. Base does not say which button that is. The library's own reading:
  one that starts work or a trip.
- MUST NOT use title case or all caps for style.
- MUST write strings in sentence case in the source. Do not call `uppercase()` on them.

| Write | Not |
|---|---|
| Choose a plan | Choose A Plan |
| Plan your weekend trip | Plan Your Weekend Trip |
| Harbor Plus (the name of a membership) | Harbor plus |

## Abbreviations

Spell a word out when it fits. Abbreviate only to keep text short and easy to scan. Several abbreviations next to each other are
hard to read, and some people who read in a second language do not know them.

- MUST NOT end an abbreviation with a period: "min", not "min."
- MUST use the singular for every amount: "5 mi", "45 min", not "5 mis", "45 mins".
- MUST NOT use Latin abbreviations: no e.g., i.e., etc., et al. Write "for example", "that is", "and related items".
- MUST NOT shorten numbers with K, M or B, even when space is tight. See [Numbers](numbers-dates-money.md).

| Kind | Rule | Examples |
|---|---|---|
| Distance | Abbreviate in a display that is not a sentence. In a sentence spell it out, unless space is short | ft, mi, m, km. "The walk is 2 miles." |
| Time units | Same as distance. One form for singular and plural | hr (not h), min (not m), sec (not s). "2 hr 30 min", not "2h 30m" |
| Days | First 3 letters, capital first letter | Mon, Tue, Wed, Thu, Fri, Sat, Sun |
| Months | First 3 letters, also for months with 4 letters | Jan, Feb, Mar, Apr, May, Jun, Jul, Aug, Sep, Oct, Nov, Dec |
| Month, year | | mo, yr |
| Time zones | 2 letters, capitals. No D or S for daylight or standard time. Use them for deadlines | PT, MT, CT, ET |
| Cities | Spell out. Short form only if it is widely known, space is tight, and the state is clear | San Francisco, or SF |
| US states, territories | 2-letter postal codes in capitals | CA, NY |
| United States | Always "US". Never spelled out | not U.S., USA, U.S.A. |
| Other countries | 3-letter codes of the United Nations | FRA, KEN |
| Airports | 3-letter IATA codes | SFO |
| Units in general | If the full word is short, it is easier to read | "mile" before "mi", "pound" before "lb" |

Street addresses in the US: Ave, Blvd, Ct, Dr, Fwy, Hwy, Pkwy, Ln, Rd, Rte, St, Ste (suite), Way.

Days and months MAY be spelled out when it is clearer or looks better, for example one day in a header.

## Acronyms

- SHOULD NOT use them in the app. They are hard to understand and to translate.
- MUST spell the words out at the first use in a flow, with the acronym in parentheses after them. Later it may stand alone.
- MUST NOT capitalize the spelled-out words unless they are a proper name: a brand, a place, an organization.

| Write | Not |
|---|---|
| Add your estimated time of arrival (ETA) | Add your ETA |
| Enter your Vehicle Identification Number (VIN) | Enter your VIN |

## Contractions

They sound friendly and save space.

- MUST use only the most common ones, such as aren't, can't, didn't, doesn't, don't, here's, isn't, it's, they're, you'll,
  you're, you've, we'll, we're, and couldn't, as in [Messages](messages.md).
- MUST NOT use rare or awkward ones: you'd, we'd, would've, might've, it'll, that'll, where'd.
- MUST NOT join a noun with "is": "Your table is ready", not "Your table's ready". It looks like a possessive.
- MUST tell "it's" (it is) from "its" (belonging to it).
- SHOULD NOT put many in one short text.
- SHOULD NOT use them in legal text.

## Emojis

- MUST use emojis only in push notifications, text messages, inbox messages and chatbot text. MUST NOT use them in the product:
  no buttons, headers, banners, empty states or dialogs. Use an [icon](../components/icon.md) there (the library's own rule).
- MUST use at most one per message. Screen readers read the name of each one aloud.
- MUST put it at the end, after the punctuation. Not at the start and not inside the text.
- MUST put it in the header or in the body, not in both.
- MUST NOT replace a word with it. The message must be complete without it.
- MUST NOT use it in errors or other corrections, only to support a good message.
- SHOULD NOT combine it with an exclamation point in one sentence.
- MUST NOT use emoticons, the faces made of keyboard characters. Screen readers read every character.
- When in doubt, leave it out.

| Topic | Rule |
|---|---|
| Header with emoji | No period. A question mark is fine, an exclamation point rarely. The emoji comes after it |
| Body with emoji | The emoji comes after the end punctuation of the last sentence |
| Hand signs | Do not use. They mean different things in different places |
| Objects that stand for body parts (peach, eggplant, cherries) | Do not use |
| Contrast | Pick emojis that are visible on light and dark backgrounds. Dark sunglasses vanish on black |
| Skin tone | Vary. Do not use only light or only dark tones. Yellow is not neutral, it is a light tone. No dark tone on a dark background |
| People | Whole face or whole body, no single body parts such as a tongue |
| Children | Not for products for people of 18 and older |
| Money | Do not overstate what people can earn, for example with several money bags |
| Food | Careful with shellfish, pork and beef |
| Flags | Careful. A flag is not a language or a culture |
| Different ages and cultures | Check what the emoji means to them |

Translators may change an emoji for their market. Examples: the exploding head is wrong for Japan (use the face with a
thermometer), the face that sticks out its tongue is wrong for Arabic markets (use the face that enjoys food), the OK hand is an
insult in Brazil and has a second meaning in US Spanish (use the thumbs up).

## Preferred words

Source pages mention these across the content guides. The full word list of the site is internal.

| Write | Not |
|---|---|
| pickup spot | pickup location, in short texts on a map |
| use | utilize |
| pay | authorize payment |
| wrong | incorrect |
| issue | error |
| couldn't | failed |
| can't | unable to |
| turned off, deactivated | disabled |
| turned on, activated | enabled |
| choose, open, access | click, tap here |
| you're ready | you're all set |
| save money on | save money when you fill up, and other plays on words |
| for example | e.g. |
| offers | a mix of offers, deals, discounts and promotions for the same thing |
| sorry | I'm sorry |
| thanks | thank you, unless it must be formal |
| $0 fee | free, for a fee that is waived |

Use one word for one thing in the whole app. More words to avoid: [Inclusive language](inclusive-language.md).

## Text on maps

For labels, markers and status texts on a [map](../foundations/maps.md).

- MUST be 1 to 5 words on at most 2 lines. If that is not possible, show the message on another surface.
- MUST hold one idea or update.
- MUST be in sentence case.
- MUST NOT have punctuation. Exceptions: question marks, and apostrophes in names.
- MUST NOT use articles, unless they belong to a name. MUST NOT use pronouns.
- MAY use variables and abbreviations (without period).
- MUST be as exact as the data allows: a shop, an address or a landmark instead of a general label.
- MUST NOT state what is obvious, such as that the courier comes to the delivery address.
- They appear and disappear on their own. People cannot dismiss them. Some can be tapped for details, such as a price or trip
  marker.
- They work together with the other content on the screen.

| Content | Rule | Write | Not |
|---|---|---|---|
| Place | Name or address, without both | 22 Elm St | Office: 22 Elm St. |
| Meeting point | Best: landmark. OK: "Meet here" | Meet by City Library | Meet your courier here |
| Directions | Noun phrase or simple verb | Entrance at Gate 4 | Find the entrance at the arena's Gate 4 |
| Time left | Whole minutes, "min". No "ETA", "estimate", "in" or seconds | 5 min | in 5 min, 5 minutes, 5 min ETA, 4 min 45 sec |
| Time with an action | Say what happens | Meet courier in 8 min | 8 min |
| Suggestion to change | A question, with question mark | Change stop? | |
| Arrival | Clock time. AM or PM may go when space is tight and the meaning is clear | 11:45 | |
| Feet, meters | Whole numbers | 10 ft, 100 m | 10.2 ft, 99.5 m |
| Miles, kilometers | At most 1 decimal, only if needed | 2 mi, 1.1 mi, 2.6 km | 1.13 mi |
| Something in progress | -ing form with an ellipsis | Packing order… | |
