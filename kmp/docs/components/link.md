# Link

Underlined text that takes people to another place. Code: `Link` for a link on its own, `linkStyles()` for a link inside text, both in `io.baseui.components`. Base status: current, v1.0.

Source: https://base.uber.com/6d2425e9f/p/407fe0

## Use it for

- Another page, website or document, such as terms of service.
- A jump to another place on the same page.
- An email address or a phone number, which can open another app.

## Use something else

| Need | Use |
|---|---|
| An action: edit, save, send, cancel | [Button](button.md). Its gray fill shows that something happens on tap |
| Opening a dialog, sheet or menu, or changing the page | [Button](button.md) |
| A row that opens another screen | [List item](list-item.md) with `onClick` |
| The path to the current page | [Breadcrumbs](breadcrumbs.md) |

Short form: buttons act, links go somewhere. A button may also lead to a new page if it does something on the way. Links are common on the web and less common in apps.

| | Button | Link |
|---|---|---|
| Label | short: "Edit" | may be long, or part of a sentence: "Rental agreement" |
| Leads to | a result, a dialog, a menu | another page or document |

## Code

```kotlin
// On its own, below a paragraph. Easiest to translate and to find with a screen reader.
Link("Read the rental agreement", onClick = { })

// Inside a sentence.
val uriHandler = LocalUriHandler.current
val styles = linkStyles()
Text(
    buildAnnotatedString {
        append("By renting a bike you accept the ")
        withLink(LinkAnnotation.Clickable("terms", styles) { uriHandler.openUri("https://example.com/terms") }) {
            append("rental terms")
        }
        append(".")
    },
    style = BaseTheme.typography.paragraphMedium,
)
```

## Anatomy

Link text and an underline. Both are required.

## Variants

| `LinkSize` | Text style | Height |
|---|---|---|
| `Small` | `labelSmall` 14, on a line of 16 | 16 |
| `Medium` (default) | `labelMedium` 16/20 | 20 |
| `Large` | `labelLarge` 18/24 | 24 |

A link inside text keeps the size of that text. Any paragraph or label style can hold one.

## Rules

- MUST NOT use a link for an action on the current screen. "Edit" and "Cancel" are buttons.
- MUST have an underline and the weight of the label styles (500), also inside a paragraph. `Link` and `linkStyles()` set both. MUST NOT mark a link with color alone: some people do not see the difference.
- MUST be `contentPrimary`, not blue.
- SHOULD stand below the paragraph, or cover the whole sentence, instead of a few words in the middle. Word order changes between languages, and links inside sentences are hard to reach with a screen reader.
- MUST keep the touch target large enough: 48 high on Android, 44 on iOS. `Link` reacts to taps in an area of 48, also when the text is smaller. Leave that space free around it. A link inside a paragraph is only as high as its line.

## Content

- The text names the destination: "Privacy policy", "Trip history".
- It may be longer than a button label.

## Specs

| Part | Value |
|---|---|
| Width | same as the text |
| Underline | 1.5 thick on the page. The library uses the underline of the font |
| Text and underline color | `contentPrimary` |

## States

| State | Look |
|---|---|
| Enabled | text and underline `contentPrimary` |
| Pressed, or visited (`visited = true`) | text and underline `contentSecondary`. The page shows this state without a name, and Base's States page lists visited for links, not pressed: using it for pressed too is the library's own. A quick tap shows it for 200 ms, the library's own |
| Focused with a keyboard | outline 2 in `borderAccent` |
| Disabled | text and underline `contentStateDisabled` |

Web only: hover uses `contentSecondary`.

## Behavior

- A long link wraps after the last word that fits.
- A single word that is wider than the container is hyphenated. `Link` does this; for text of your own, set `hyphens = Hyphens.Auto` in the style.
- The link never grows wider than its container.

## Accessibility

- TalkBack reads the text, then "Double-tap to activate". It does not say "Button".
- VoiceOver should read the text, then "Link". Not in the library: Compose has no link trait for iOS yet, so a `Link` is read as a button.
- Each link in a paragraph is a separate stop, in reading order.


## Press, like Telegram

The owner's decision of 2026-12-14, beyond Base: the text of a pressed link turns `contentSecondary`, and a box of `pressedOverlayAlpha` grows behind
the text from the touch in 180, then fades 75 after the finger lifts, in 100. See [The feel of Telegram](../foundations/motion.md#the-feel-of-telegram).
