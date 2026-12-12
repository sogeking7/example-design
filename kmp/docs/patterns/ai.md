# AI features

How to design a chat, an assistant or any other feature that uses generative AI. Base status: the overview pages are public. The pages of the single parts (icon, color, loading, first use, thumbs, prompts, links, citations, entry points, scrolling, maps, low confidence) are not.

Source: https://base.uber.com/6d2425e9f/p/896004, https://base.uber.com/6d2425e9f/p/44684e, https://base.uber.com/6d2425e9f/p/11f0a4, https://base.uber.com/6d2425e9f/p/77b7b3, https://base.uber.com/6d2425e9f/p/8688df

Not in the library: chat components and the AI icon. Build them from the components below.

## Code

An answer with low confidence: the assistant asks back, and offers choices.

```kotlin
fun send(text: String) {}

val answers = listOf("My last trip", "A charge on my card", "Something else")

Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = MaterialSymbols.RoundedFilled.Auto_awesome,
            contentDescription = null,
            size = 16.dp,
            tint = BaseTheme.primitives.purple.c600,
        )
        Text("Assistant", Modifier.padding(start = 8.dp), style = BaseTheme.typography.labelSmall)
    }
    Text("I can help with that. What is it about?")
    // Short choices scroll to the side and keep the thread short.
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(answers) { answer ->
            Button(answer, onClick = { send(answer) }, kind = ButtonKind.Secondary, size = ButtonSize.Small, shape = ButtonShape.Rounded)
        }
    }
}
```

## Show that it is AI, or not

The AI look is an icon, a color and a name that tell people that a feature uses generative AI. Use it only when both are true:

1. The feature uses generative AI: a large language model that creates new content or rewrites existing content. Ranking, matching and other machine learning do not count.
2. The feature reacts to what the person enters, or to the context, and changes content on the screen.

Even then, use it only when it helps people.

| Use the AI look to | Do not use it for |
|---|---|
| tell that content was made by AI | functions that people expect anyway: matching a trip, payments, navigation |
| set expectations about what it can do and what to enter | small improvements, such as simple search suggestions |
| build trust | features that touch location or personal data. Talk about privacy and control there, not about AI |
| point out something new | features that are still unreliable |
| show the benefit | |

Good cases:

- Support by a bot. The look shows that no human is answering.
- Suggestions made for one person, such as a trip plan.
- Writing or drawing for people: menu texts, recipes, pictures.
- Open questions and summaries instead of a plain list of results.

## Rules

- MUST look like the rest of the app. AI is not a brand: use Base components, and no separate style, logo or sub-brand.
- MUST keep the AI look small. It must not draw attention away from the task.
- MUST use one name for the assistant in the whole product, such as "Assistant" with your product name. MUST NOT name it after "AI", and MUST NOT give each area its own assistant name.
- MUST NOT write "generative AI" or "GenAI" in the interface. Legal and help texts may.
- MUST use the AI icon only in the sizes 12, 16, 20, 24, 28, 32 and 48.
- MUST plan for each case under "When something goes wrong".

## Icon and color

- The icon is a sparkle: a star with four points and a small dot. The closest Material Symbol is `Auto_awesome`.
- The site shows it in purple, and uses the same purple for single words in a heading. The values are not public. The purple ramp comes closest: `BaseTheme.primitives.purple`.
- The icon has three animations: when it enters, while the answer loads and for an error. They are not public. Use [Spinner](../components/progress-circle.md) or [Placeholder](../components/placeholder.md) while loading.

## Parts of an AI feature

| Part | What it does | A way to build it |
|---|---|---|
| Entry point | Opens the feature from another screen | `Button` or `ListItem` with the icon |
| First use | Meets people who open the feature for the first time | `Sheet`, `EmptyState` |
| Empty chat | Fills the chat before the first message | `EmptyState` and prompts |
| Prompts | Ready questions to tap | small round `Button`s |
| Loading | Shows that an answer is on its way | `Placeholder` in a `PlaceholderGroup`, `Spinner`. Both say "Loading" to screen readers |
| Links in answers | Lead to screens or pages | `Link`, `linkStyles()` |
| Citations | Show where a fact comes from | `Link` or `Tag` after the sentence |
| Thumbs up and down | Let people rate an answer | `IconButton` with a filled icon when chosen |

## Patterns

### High or low confidence

| How sure the model is | What to show |
|---|---|
| Sure | The result at once, ready to act on: a direct answer, a card with a button, a form that is already filled in |
| Not sure | A question that narrows it down, choices to tap, or a safe way out such as a list or a human |

This avoids answers that sound sure but are wrong.

### Scroll direction in a chat

| Direction | Use it for |
|---|---|
| To the side | Short prompts, a choice of several cards, photos. It keeps the thread short |
| Down | Messages, text to read, steps of a larger task |

### Map in a chat

- Fit the map to the space in the chat.
- Decide for each drag whether it scrolls the chat or moves the map.
- Keep the pins and the results in the text in step.
- Offer a full-screen view.

### When something goes wrong

Design a fallback for each of these cases:

- The answer stops in the middle.
- The conversation is longer than the model can handle.
- Only a part of the data arrives.
- The network is gone.
- There are no suggestions to show.
- The question is outside of what the assistant can do.

The solutions of the site are not public. Use the general ones: [States](states.md), [Feedback and status](feedback-and-status.md) and [Messages](../content/messages.md).

## Check the quality

Base works on three levels: principles that say what good means, tests that measure it, and rules for the interface. The tests use a fixed set of good examples, a list of criteria, and a model that rates answers by these criteria. Set up the same before you release an AI feature.

## Accessibility

The AI pages say nothing about it. These general rules apply:

- Mark AI content with the icon or a text, not by color alone.
- Give each button without a text a name, such as the thumbs.
- Stop decorative animations after 5 seconds, and leave them out with reduced motion. See [Motion](../foundations/motion.md).

## Related

[Icons](../foundations/icons.md), [Empty state](../components/empty-state.md), [Placeholder](../components/placeholder.md), [States](states.md), [Voice and tone](../content/voice-and-tone.md)
