# Messages

Rules and character limits for error messages, text messages (SMS), push notifications and in-app promotion messages.

Source: https://base.uber.com/6d2425e9f/p/000786

Tone: [Voice and tone](voice-and-tone.md). Emojis: [UI text rules](ui-text-rules.md#emojis). Which component to use for feedback:
[Feedback and status](../patterns/feedback-and-status.md).

Most examples are the library's own, with made-up names where Base uses Uber's.

## Limits at a glance

Count characters with the longest possible value of every variable.

| Message | Part | English | Translated | Chinese, Japanese, Korean |
|---|---|---|---|---|
| Text message | whole text, links included | 130 | 160 | |
| Push notification | title | 19–25, longer may be cut off | 40–50 | |
| Push notification | body | aim for 30–40, at most 100 | 150 | |
| Push notification | action button, up to 3 | aim for 10, at most 20. Base says 10 in its summary and 20 in its spec: this reading is the library's own | 30 | |
| In-app message, part of the screen | header | 25 | 30 | 17 |
| In-app message, part of the screen | body | 52 | 67 | 35 |
| In-app message, part of the screen | button | 15 | 18 | 17 |
| In-app message, full screen | header | 25 | 30 | 17 |
| In-app message, full screen | body | 60 | 80 | 44 |
| In-app message, full screen | up to 3 bullets, instead of the body | 30 each | 38 each | 22 each |
| In-app message, full screen | button | 15 | 18 | 17 |

## Error messages

Every error message says three things: what is wrong, why, and what the person can do now.

### Kinds of errors

| Kind | Cause | Example |
|---|---|---|
| User-triggered | Wrong, badly formatted or missing input, or a required choice that was not made | "Enter a 5-digit ZIP code" |
| Unexpected event | Something outside interrupts the task: traffic, someone cancels, a shop is closed | "Finding you another table" |
| Technical | Outage, connection, platform | "We couldn't reach your bank" |

Each kind can show inline next to its cause, or in a [dialog](../components/dialog.md) or another surface of its own.

### Rules

- MUST be optimistic but not cheerful or casual. People should feel that they can fix it, or that we are fixing it.
- MUST be realistic: do not play the issue down or up, do not sugarcoat, do not promise what we cannot keep.
- MUST NOT blame the person, even when it was their mistake.
- MUST always give a way forward, even if it is only "Try again".
- MUST be definite about the issue. It must not sound as if we do not know what is going on.
- MUST NOT apologize unless the company is at fault.
- MUST NOT use technical words such as "server".

### Words in error messages

| Word | Use | Instead, or when |
|---|---|---|
| Can't | OK | The person is not allowed to do it in this situation. Never "unable" or "not able" |
| Couldn't | OK | It did not work this time, maybe for an unknown reason. Trying again may help |
| Do X | Avoid | Sounds bossy. "Try adding the card again". In an inline error a short instruction is fine |
| Error | Avoid | "issue", above all when the person caused it |
| Failed | Avoid | "Couldn't save the photo", "No signal" |
| Incorrect | Avoid | "wrong", or a softer phrase |
| Invalid | Avoid | Say why: "Use at least 8 characters" |
| Issue | OK | The neutral word |
| Oops | Never | |
| Please | OK | To soften, not in every message. See [Voice and tone](voice-and-tone.md#please) |
| Something went wrong | Avoid | "There was a technical issue" |
| Sorry | OK | Only when it is our fault, or to soften a very frustrating message. "Sorry for the delay", not "I'm sorry" |
| Unfortunately | Avoid | Leave it out |
| Wrong | OK | Better than "incorrect", but first look for another way to say it |

### Inline errors

For form validation and for issues with, for example, a payment method.

- MUST be body text only: one short phrase or sentence that names the issue or gives a short instruction.
- MUST NOT end with punctuation.
- MUST show more than a color: an icon and the text. The field components do both.

```kotlin
var zip by remember { mutableStateOf("12") }

TextField(
    value = zip,
    onValueChange = { zip = it },
    label = "ZIP code",
    hint = if (zip.length == 5) null else "Enter a 5-digit ZIP code",
    status = if (zip.length == 5) FieldStatus.None else FieldStatus.Error,
)
```

Always pass `hint` together with `FieldStatus.Error`. Without it, screen readers only say "Check this field". A failed
[file upload](../components/file-upload.md) says "Couldn't upload" unless you pass a `message` of your own.

### Dialog errors

| Part | Rules |
|---|---|
| Header | One line. A short phrase, rarely a sentence. Says what is wrong or what already happens to fix it. Start with the good news if there is any |
| Body | Only if the header does not say it all. 1 or 2 short sentences. How to recover, or simply to try again. Does not repeat the header. For technical issues: how long it may take and what is affected, if known |
| Button | The action that solves it. If there is none, "OK" |

- MUST use "OK" to acknowledge. Not "Got it" (wrong tone for a frustrated person), not "Sounds good" (they may not think so), not
  "Close", not "Done" (nothing was completed).

| Part | Write | Not |
|---|---|---|
| Header | Wrong locker code | You entered an invalid code |
| Body | Try the code from your pickup email. | Looks like the code is wrong. Try again. |
| Button | OK | Got it |
| Header | The shop is closed | Can't contact the shop |
| Body | It closed for good last week. Sorry for the confusion. Other shops near you have the same bread. | Check out these amazing shops! |
| Header | We couldn't reach your bank | Oops, something went wrong |
| Body | This is a technical issue on our side. Orders you placed before are safe. Try again in 10 minutes. | Our payment server is down. Please come back later. |

```kotlin
var visible by remember { mutableStateOf(true) }

Dialog(
    visible = visible,
    onDismissRequest = { visible = false },
    title = "Wrong locker code",
    description = "Try the code from your pickup email.",
    primaryText = "OK",
    onPrimaryClick = { visible = false },
)
```

## Text messages

SMS messages are opened most and lead to the most opt-outs. Send few, and only with a purpose: schedules, times, safety, marketing.

- MUST NOT send more than 2 per person per week, unless they are about a running order or urgent.
- MUST start with the name of the sender and a colon, such as "Parcelo:".
- MUST fit into one text. Never split a message.
- MUST put the most important information or action first.
- MUST be exact: "Your booking was canceled", not "It looks like your booking was canceled".
- MUST be useful and feel personal.
- MUST NOT use all caps. MUST NOT cut words short.
- SHOULD NOT use punctuation unless the text is unclear without it.
- SHOULD NOT use variables. If you do, count the longest value.
- SHOULD NOT use abbreviations, only familiar ones if needed, such as "msgs".
- MAY have one emoji, at the end of the header or body, after the punctuation.
- Links: full addresses only, no linked words, no shortened links. They count as characters. No period after a link.
- MUST include the address of the terms, and how to stop the messages, in the first message to a person, and for every new
  service that someone else booked for them. For example: "Text STOP to end msgs."

Example (118 characters): "Parcelo: Your parcel arrives today 2–4 PM. Track it at parcelo.example/t. Text STOP to end msgs. parcelo.example/terms"

## Push notifications

They show on the lock screen, in the notification center, or as a banner over another app. Use them for what the person needs to
know now, with a way to act.

| Part | Spec |
|---|---|
| App icon | Small default icon. Cannot be changed |
| Title | Required. Most important words first |
| Body | Required. The key context in the first 30–40 characters |
| Time | Set by the system |
| Image | Optional. Landscape 2:1, usually 512 x 256 or 1440 x 720 pixels. Width at least 300, at most 2,000 |
| Action buttons | Optional, up to 3 |

A push answers three questions: what do I need to know, why does it matter to me, what do I do?

- MUST work on iOS and Android, so write for the stricter limits.
- MUST leave room for translation: 30% more, up to 200% more when the English text has fewer than 10 characters.
- MUST have a header that tells the key fact, or makes people want to read the body.
- MUST NOT repeat words or ideas of the header in the body.
- MUST NOT end a header or a single sentence with a period. With 2 or more sentences in the body, use periods.
- MUST make sense without the image, the buttons and the emoji.
- SHOULD use an action button when people can act at once. Short, clear verbs: "Rate", "Reply", "Turn off".
- SHOULD use a first name, a city or another local detail when it fits.
- SHOULD use exclamation points sparingly. They can feel like shouting.
- SHOULD NOT use variables. If you do, count the longest value.
- MAY have one emoji, at the very end, after the punctuation.

| Header | Body | Buttons |
|---|---|---|
| Your table is ready | We hold it for 10 minutes | Directions |
| Rate your class | Thanks for coming to Yoga basics. Tell us how it was. | Rate |
| Reminders are on | You get one every evening at 8 PM | Keep on, Turn off |

## In-app messages

Messages inside the app for offers, news, and important product, legal or safety information. Two kinds:

| Kind | Parts |
|---|---|
| Standard, on part of the screen | Small: header. Medium: header and button. Large: header, body and button. May have a picture |
| Full screen | Picture, header, body or up to 3 bullets, button. A round close button in the top start corner |

Build the standard kind with a [message card](../components/message-card.md) or a [banner](../components/banner.md), and the full
screen kind with a [full-screen modal](../components/full-screen-modal.md).

- MUST write a header that tells the whole story. On small phones only the header shows. It can be a question, a call to action
  or a statement.
- MUST answer at least one of: what is it about, why does it matter, what do I do?
- MUST use a clear, exact button label: "Book a tour", "Update app". Not "Next", "Learn more", "Options" or "Get details".
  Clear is better than clever.
- MUST keep the body simple and easy to scan.

```kotlin
// Header 21, body 39, button 10 characters.
Banner(
    title = "Plants, now delivered",
    message = "Order by noon and get them the same day",
    actionText = "See plants",
    onAction = { },
)
```
