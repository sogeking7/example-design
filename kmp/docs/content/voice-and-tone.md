# Voice and tone

The voice is who we are and stays the same. The tone is how we say it and changes with the moment.

Source: https://base.uber.com/6d2425e9f/p/040a13, https://base.uber.com/6d2425e9f/p/136623

## Voice

| We are | But not | So the text |
|---|---|---|
| Optimistic | unrealistic | is positive, helps people succeed, thinks ahead of what they need |
| Confident | arrogant | is well prepared and reliable, helps people reach their goals and decide |
| Approachable | too familiar | is conversational and encouraging, respects people's skills, judgment and privacy, supports them where they are |
| Direct | harsh | is clear, open about how things work, honest |

## Tone

Three scales. Pick a place on each one for every text.

| Scale | Question |
|---|---|
| Enthusiastic to matter-of-fact | How much excitement do we show? |
| Light to serious | How heavy is the message? |
| Casual to formal | How formal is the language? |

In good moments, share the feeling of the person. In bad moments, calm it. The same fact can sound like help or like a threat:
"Plans change. Cancel up to 1 hour before" versus "Late cancellations are recorded". Choose the one that fits what the person
did and needs. Avoid filler words and questions that need no answer.

### Tone by component

| More enthusiastic, light, casual | More matter-of-fact, serious, formal |
|---|---|
| Headlines | Button labels and other calls to action |
| Banners | Error messages, warnings |
| Bullet points, such as value propositions | Payments, forms |
| Marketing push notifications | Transactional push notifications |
| Marketing emails, announcements | Terms |

### Tone by moment

People remember the best moment, the worst moment and the end. Put the most care there.

| Moment for a customer | Feeling | Tone |
|---|---|---|
| Meets a new product | Aspiration | Enthusiastic, playful, no big promises |
| Gets what they expected, such as a fast ride | Joy, relief | Matter-of-fact, casual. Not a party: this is the normal result |
| Tries a new service and it works | Relief | Enthusiastic, casual, only a little celebration |
| Gets a good deal, a discount, something free | Joy | Celebrating, playful |
| Is canceled on | Stress | Matter-of-fact |
| Pays an extra fee | Shame, disappointment | Matter-of-fact |
| Lost something | Stress, hope | Matter-of-fact |
| Waits because of a delay | Impatience | Matter-of-fact, serious, formal. Give the new time |
| Was in an unsafe situation or an emergency | Fear | Matter-of-fact and proactive, personal, not stiff or canned |

| Moment for a worker or partner | Feeling | Tone |
|---|---|---|
| Waits for a check or approval | Nervous | Keep them informed, careful optimism. Say how long it usually takes |
| Completes the first job | Relief, happiness | Celebrating and supportive |
| Gets a tip or reward | Surprise, happiness | Celebrate with them, recognize the good work |
| Reads about earnings or demand | Doubt | Analytical, precise, detailed: place, time, reason |
| The other side does not show up | Frustration | Helpful, proactive: say what they can do or charge |
| Is in a place that feels unsafe | Nervous, scared | Proactive, reassuring: say that stopping has no bad effect |
| Waits for delayed earnings information | Disappointed, uncertain | Matter-of-fact, informative, proactive, reassuring: say that nothing is lost |

## You, I and we

| Use | For |
|---|---|
| you, your | Titles, descriptions, explanations, guidance |
| I, my | Labels and text next to something to act on: button, checkbox, radio, switch. Consent and legal terms, because "I" stresses personal responsibility |
| we, us, our | What the company or its people do |

| Write | Not | Why |
|---|---|---|
| I agree | Agree / You agree | Consent |
| See my invoices | See your invoices | Button label |
| Your photo is too dark. Try again near a window. | Photos must be well lit. | Speak to the person |
| You get a new courier automatically if yours is late | We'll find you a new courier | Do not say that people do the matching |
| Send a report so we can fix the app | Together we can fix the app | Do not claim a togetherness that is not there |
| We contact you when your order changes | You are contacted when your order changes | Say who does it |

## Rules

- MUST NOT be effusive. Too much joy or regret sounds false, above all in apologies and celebrations.
- MUST deliver bad news plainly, at once, with the next step. "Your cook canceled. Finding another one…", not "Oh no, your cook
  let you down. Hang in there!"
- Exclamation point: SHOULD be rare. Only for real excitement or surprise. MUST NOT use more than one in a row, SHOULD NOT use
  more than one per screen. Not to stress a statement.
- Question mark: at most one per screen. MUST NOT use it as a style, because it creates doubt. "Get ready for summer", not "Ready
  for summer?"
- Ellipsis: only at the end of a text about something in progress, together with a progress indicator. MUST NOT stand in a
  button label or a header, and MUST NOT mark left-out words. Not for a person who is on the way.
- Emoji: at most one, at the end, only in push notifications, text messages, inbox messages and chatbot text. Never in the
  product itself. See [UI text rules](ui-text-rules.md#emojis).
- Names: use a first name now and then, best when you ask for an answer. "Mina, how was the class?" is good. A name in front of
  a command, or in every message, feels pushy.
- Fear of missing out: mild use is fine, such as "Keep your streak" or "4 other people are looking at this room". MUST NOT
  create regret ("You missed the sale") or pressure people against each other.

## Please, sorry, thanks

### Please

Rare. It loses its effect when it is everywhere.

| Use it | Do not use it |
|---|---|
| To soften a hard command: "Please pay the courier $6." | Out of politeness in everyday steps: "Enter your email." |
| When the person has a real problem or must repeat something: "We lost the connection. Please add the address again." | In a normal sign-in |
| In a validation message, when messages show one at a time | In validation messages that all show at once |
| While they wait in a difficult moment: "Please stay here. A safety agent joins in a moment." | While they wait for an ordinary step |
| | When it sounds like begging: "Please know that we care" |

### Sorry

Say it when our system failed, when the person has to do something again or loses time, when they lost money, when an order is
canceled or late, or when safety support is late.

- MUST use "sorry" in most cases and "we apologize" when a more formal apology fits.
- MAY leave the word out: naming the situation in the right tone can be enough.
- MUST be sincere and short. "Sorry your order was late", not "We're so, so sorry". An exaggerated apology is worse than none.
- MUST NOT add an emoji, a joke or a phrase like "Oops".
- MUST NOT follow an apology with "but", "if" or another limit.

### Thanks

"Thanks" in most cases, "thank you" when it should be formal.

- Say it when an action helps us more than the person, or took more effort than expected: "Thanks for telling us about the
  broken lock."
- Say it for loyalty: "Thanks for being a member."

## Example

```kotlin
// Bad news: plain, what happens next, a way forward. No exclamation, no blame, no drama.
Dialog(
    visible = true,
    onDismissRequest = { },
    title = "Finding you another cleaner",
    description = "Your cleaner canceled. You'll get a new one within 10 minutes.",
    primaryText = "OK",
    onPrimaryClick = { },
)

// Consent: first person.
Checkbox(checked = false, onCheckedChange = { }, label = "I agree to the rental terms")
```
