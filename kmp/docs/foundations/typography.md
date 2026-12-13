# Typography

The text styles of Base. Code: `BaseTheme.typography`, `baseTypography()`, and the composables `Text` and `Heading`. Base status: current, v1.0.

Source: https://base.uber.com/6d2425e9f/p/976582

## Code

```kotlin
Column(Modifier.padding(horizontal = 16.dp)) {
    Heading("Cancel this trip?", style = BaseTheme.typography.headingMedium)
    Text(
        text = "Your driver is already on the way, so a fee applies.",
        modifier = Modifier.padding(top = 8.dp),
        style = BaseTheme.typography.paragraphMedium,
        color = BaseTheme.colors.contentSecondary,
    )
    Text("$5.00", Modifier.padding(top = 16.dp), style = BaseTheme.typography.monoHeadingSmall)
}
```

Base uses the Uber Move fonts. They are not part of the library. `BaseTheme` shows the system font of the phone instead, in the weights 400, 500 and 700: San Francisco on iOS, and on Android Roboto or the font that the phone's maker or its owner has set. So Android and iOS do not show the same letters, and the same text is not equally wide on every phone. On iOS the styles of the system font are as wide as a native label (`UIFont.systemFont`, SwiftUI `.system(size:)`). Left alone, Compose draws San Francisco in its small ("Text") design at every size and without Apple's tracking, so text is up to 10% wider than native from 14 up. So on iOS each style of `baseTypography()` carries its own font family, San Francisco at the optical size of that style, and Apple's tracking for that size as letter spacing (`SystemFont.ios.kt`). Apple gives no API for the tracking: the table is measured, on an iPhone 12 with iOS 26.5 and Compose 1.11.1 on 2026-12-13, and each of the 18 styles came out within 0.002 pt of the native width over a line of 41 letters. Three limits: a copy of a style with another `fontSize` keeps the optical size and tracking of the size it came from; a larger text size set on the phone scales the letters and the tracking but not the optical size; fonts you pass to `baseTypography(...)` are left as they are. The mono styles use the monospace font of the system. The system font is the library's own pick, the fallback of Base Web: Base names no fallback for phones. The library ships no font (the owner, 2026-12-13; it shipped Inter before). Pass your own fonts once:

```kotlin
// top level
import androidx.compose.ui.text.font.FontFamily

@Composable
fun App(brandFont: FontFamily, textFont: FontFamily, codeFont: FontFamily) {
    BaseTheme(
        typography = baseTypography(
            headingFontFamily = brandFont,
            textFontFamily = textFont,
            monoFontFamily = codeFont,
        ),
    ) {
        Text("Hello")
    }
}
```

## Roles

| Role | Use it for | Font on the site |
|---|---|---|
| Display | The largest text on a screen: a short, important text or a number. Use it rarely, for brand moments | Uber Move |
| Heading | Titles of screens and sections, headlines, navigation. Splits content into parts | Uber Move |
| Label | A short phrase that names or explains something: buttons, fields, list items, tags | Uber Move Text |
| Paragraph | Longer text | Uber Move Text |
| Mono | Amounts and numbers on their own, tables, codes | Uber Move Mono |

## Styles

Sizes are in sp. Letter spacing is 0, except for Heading XSmall. The last column is the space the site keeps below a text block.

| Style | Size | Line height | Weight | Letter spacing | Space below |
|---|---|---|---|---|---|
| `displayLarge` | 96 | 112 | 700 | 0 | 64 |
| `displayMedium` | 52 | 64 | 700 | 0 | 32 |
| `displaySmall` | 44 | 52 | 700 | 0 | 24 |
| `displayXSmall` | 36 | 44 | 700 | 0 | 20 |
| `headingXXLarge` | 40 | 52 | 700 | 0 | 24 |
| `headingXLarge` | 36 | 44 | 700 | 0 | 24 |
| `headingLarge` | 32 | 40 | 700 | 0 | 20 |
| `headingMedium` | 28 | 36 | 700 | 0 | 16 |
| `headingSmall` | 24 | 32 | 700 | 0 | 12 |
| `headingXSmall` | 20 | 28 | 700 | 0.3 | 12 |
| `labelLarge` | 18 | 24 | 500 | 0 | 12 |
| `labelMedium` | 16 | 20 | 500 | 0 | 8 |
| `labelSmall` | 14 | 16 | 500 | 0 | 8 |
| `labelXSmall` | 12 | 16 | 500 | 0 | 8 |
| `paragraphLarge` | 18 | 28 | 400 | 0 | 40 |
| `paragraphMedium` (default) | 16 | 24 | 400 | 0 | 32 |
| `paragraphSmall` | 14 | 20 | 400 | 0 | 28 |
| `paragraphXSmall` | 12 | 20 | 400 | 0 | 28 |

- Each style has a mono twin with the same size and line height: `monoDisplayLarge`, `monoHeadingMedium`, `monoLabelSmall`, `monoParagraphMedium` and so on.
- Mono displays, headings and labels have weight 500, mono paragraphs 400.
- Sizes follow a scale that starts at 14 and grows by 1.125. Line height is the size times 1.45, rounded to a step of 4.
- The space below a text block is the line height minus the size, rounded to a step of 4. Paragraphs add one more line height. `Text` does not add this space. Components such as `SectionHeading` and `Dialog` set their own.

## When to use which size

| Content | Style |
|---|---|
| Title of a screen | built into `NavigationHeader`: `headingLarge`, or `labelLarge` when collapsed |
| Title of a section | built into `SectionHeading`: `headingSmall`. Pass a smaller `style` in a long list of similar groups |
| Title of a dialog | built in: `headingMedium` |
| Title of a card | built in: `headingSmall` |
| Title of a sheet, popover or message card | built in: `headingXSmall` |
| Title of a banner or full-screen modal | built in: `labelMedium`, `labelLarge` |
| Label of a button, list item or field | built in: `labelMedium` in the usual size |
| Text of several lines | `paragraphMedium` or `paragraphLarge` |
| Second line of a list item | built in: `paragraphSmall` |
| Legal text, at most 3 lines | `paragraphXSmall` |
| Price, balance or timer on its own | `monoHeading…` or `monoLabel…` |
| A code that people read from a distance | `monoDisplay…` |

Pair the same size of each role: Heading Large with Label Large and Paragraph Large, Heading Small with Label Small and Paragraph Small.

## Rules

- MUST use a style of `BaseTheme.typography`. MUST NOT set a font size, line height or weight by hand.
- MUST mark each title as a heading: use `Heading`, not a bold `Text`. Screen reader users jump from heading to heading.
- MUST use `SectionHeading` for headings on a page. Its text style can change when needed.
- MUST use Paragraph Medium or Large for long text.
- MUST NOT use Paragraph XSmall for long text. Keep it to 3 lines or fewer, for example for a legal note.
- MUST NOT use the heading font for labels, paragraphs or buttons.
- MUST keep the default sizes on ordinary screens such as settings and lists. Use larger or smaller sizes only where you need more contrast.
- MUST use a mono style only for a number or amount that stands alone. Inside a sentence, keep the style of the sentence.
- MUST NOT use mono for phone numbers, house numbers and other numbers that work as a name.
- MUST NOT mix the standard and mono styles as if they were the same. They have different jobs.
- MUST let text wrap and grow. Buttons and other short labels get a second line by themselves when the font is larger than 130%. The 130% is the library's own: Base asks to wrap and gives no size. See [Text resizing](../accessibility/text-resizing.md).
- SHOULD use few sizes on one screen, and large ones: Base prefers big, readable text.

## Links in text

Avoid a link in the middle of a sentence. It is hard for screen readers and for translation. Put a [Link](../components/link.md) or a [Button](../components/button.md) below the paragraph.

If you cannot avoid it, underline it and give it label weight. Color alone is not enough. `linkStyles()` does both:

```kotlin
fun openTerms() {}

val link = LinkAnnotation.Clickable("terms", linkStyles()) { openTerms() }
Text(
    buildAnnotatedString {
        append("By booking you accept the ")
        withLink(link) { append("terms of use") }
        append(".")
    },
)
```

## Accessibility

| Text | VoiceOver | TalkBack |
|---|---|---|
| `Heading` | reads the text, then "Heading" | reads the text, then "Heading" |
| `Text` | reads the text only | reads the text only |

- Text of 18 and smaller needs a contrast of 4.5:1. Text of 19 and larger needs 3:1. See [Color](color.md).

## Related

[Text](../components/text.md), [Section heading](../components/section-heading.md), [Link](../components/link.md), [UI text rules](../content/ui-text-rules.md)

## Telegram's fonts

The owner's decision of 2026-12-14, beyond Base: the text is set in Telegram for Android's fonts. The sizes, weights and
line heights stay Base's.

- **Android:** plain text (400) in the phone's own font, as Telegram leaves it. Every heavier weight Base asks for (500,
  600, 700) draws Telegram's bundled Roboto Medium, which its code calls bold. 800 and 900 draw Roboto ExtraBold. Italic
  and the mono styles take Roboto Italic, Roboto Medium Italic and Roboto Mono. The files ship in
  `base-ui/src/androidMain/res/font`, copied from Telegram's app (Roboto, Google, open license).
- **iOS:** the system font, as Telegram for iOS.
- An app can still pass its own families to `baseTypography`.
