# Text

Shows text in a style of Base. Code: `Text`, `Heading` and `ProvideContentStyle` in `io.baseui.components`. Base status: current, v1.0.

Source: https://base.uber.com/6d2425e9f/p/976582. See [Typography](../foundations/typography.md) for the styles and their rules.

## Use it for

- `Text`: labels, paragraphs, numbers.
- `Heading`: titles of screens, cards and sections. Screen readers announce it as a heading.

## Use something else

| Need | Use |
|---|---|
| A heading above a section, with a note or button | [SectionHeading](section-heading.md) |
| A tappable text | [Link](link.md), or [Button](button.md) with `ButtonKind.Tertiary` |
| A row with a label and a description | [ListItem](list-item.md) |
| Text that people edit | [TextField](text-field.md) |

## Code

```kotlin
Heading("Receipt", style = BaseTheme.typography.headingSmall)
Text("Trip on Friday, 10:24")
Text("Total", style = BaseTheme.typography.labelLarge)
Text("$18.40", style = BaseTheme.typography.monoLabelLarge)
```

Set color and style for a whole group, for example on a dark surface:

```kotlin
Column(Modifier.background(BaseTheme.colors.backgroundInversePrimary).padding(16.dp)) {
    ProvideContentStyle(BaseTheme.colors.contentInversePrimary, BaseTheme.typography.paragraphSmall) {
        Text("Your driver is here")
        Icon(MaterialSymbols.Rounded.Directions_car, contentDescription = null)
    }
}
```

## Parameters

| Parameter | Default in `Text` | Default in `Heading` |
|---|---|---|
| `style` | the style around it, `paragraphMedium` at the top | `headingMedium`, the library's own: Base names no default heading |
| `color` | color of the style, then `LocalContentColor`, which is `contentPrimary` at the top | same |
| `textAlign` | start | start |
| `maxLines` | no limit | no limit |
| `overflow` | clip | clip |

`Text` also takes an `AnnotatedString`, `softWrap`, `minLines` and `onTextLayout`.

## Rules

- MUST use `Heading` for every title, and `Text` for the rest.
- MUST take `style` from `BaseTheme.typography` and `color` from `BaseTheme.colors`.
- MUST let text wrap. SHOULD NOT cut it with `maxLines`. If you have to, pass `overflow = TextOverflow.Ellipsis`.
- MUST NOT set a fixed height on a box that holds text.
- MUST NOT write text in capital letters to add weight. Use a label or heading style.

## Accessibility

- VoiceOver and TalkBack read the text. After a `Heading` they say "Heading", and people can jump from one to the next.
- The text grows with the font size of the phone. Labels that components keep to one line, such as that of a button, get a
  second line above 130% before they are cut. The 130% and the 2 lines are the library's own: Base asks to wrap but gives
  neither. See [Text resizing](../accessibility/text-resizing.md).
