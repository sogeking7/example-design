# Banner

A message inside a page about the state of that page or feature. Code: `Banner` in `io.baseui.components`. Base status:
current, v1.0.

Source: https://base.uber.com/6d2425e9f/p/199f68

## Use it for

- A note next to the content it belongs to, for example above a delivery address.
- A summary of form errors, together with error states on the fields.
- Warnings, success and failure of one page or feature.

## Use something else

| Need | Use |
|---|---|
| A problem of the whole app, such as no connection or maintenance | [SystemBanner](system-banner.md) |
| Short feedback right after a tap, such as "Link copied" | [Snackbar](snackbar.md) |
| An offer or campaign with a picture | [MessageCard](message-card.md) |
| A decision the person must make before going on | [Dialog](dialog.md) |
| Nothing to show on the page | [EmptyState](empty-state.md) |

## Code

```kotlin
import androidx.compose.ui.text.font.FontWeight

var showTip by remember { mutableStateOf(true) }

Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
    // A warning with one button.
    Banner(
        title = "This store closes soon",
        message = "Order in the next 20 minutes",
        status = Status.Warning,
        actionText = "Order",
        onAction = {},
    )

    // Information that people can close.
    if (showTip) {
        Banner(title = "Delivery is free today", onDismiss = { showTip = false })
    }

    // A form that could not be sent. It stays until the errors are fixed.
    Banner(
        title = "Check 2 fields",
        message = "Enter your phone number and your street",
        status = Status.Negative,
        hierarchy = BannerHierarchy.High,
    )

    // A long button label goes below the text.
    Banner(
        title = "Prices change on Monday",
        artwork = BannerArtwork.Badge,
        actionText = "See the new price list",
        onAction = {},
        actionBelow = true,
    )

    // An icon button that opens a page.
    Banner(
        title = "A service fee applies here",
        trailing = {
            IconButton(MaterialSymbols.Rounded.Chevron_right, "About the service fee", {}, kind = ButtonKind.Tertiary)
        },
    )

    // Styled text: pass an AnnotatedString for title and message.
    Banner(
        title = AnnotatedString("New opening hours"),
        message = buildAnnotatedString {
            append("Open until ")
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("midnight") }
            append(" on weekends")
        },
    )
}
```

- The banner has no outer margin of its own: add 16 at the start and end.
- Only one thing shows at the end: `trailing`, else the X of `onDismiss`, else the button of `actionText`. With
  `actionBelow = true` the button is below the text, so it can go together with an X.

## Anatomy

1. Inset around the banner, on the side of the page
2. Container with rounded corners (required)
3. Headline (`title`), paragraph (`message`), or both. At least one is required.
4. Artwork at the start: an icon of 24 or a badge of 40 (optional). `BannerArtwork.Icon`, `Badge` or `None`, or your own in
   `leading`
5. One action at the end: a small pill button or an icon button (optional)

## Variants

| Status | Meaning | How long it stays | Icon |
|---|---|---|---|
| `Information` | Extra facts, usually no quick action needed | Stays, shows a limited number of times per session, or can be dismissed | Circle with an "i" |
| `Positive` | A task worked as planned, usually no action needed | Stays or can be dismissed | Circle with a check |
| `Warning` | The result may not be what the person wants | Stays or can be dismissed, depending on the context | Triangle with "!" |
| `Negative` | Something failed. It may block the person until it is fixed | Always stays until dismissed or fixed | Circle with "!" |

| Hierarchy | Use |
|---|---|
| `Low` (default) | Light fill, for messages of low severity |
| `High` | Solid fill, for messages of high severity |

| Trailing action | Use |
|---|---|
| Pill button, secondary style, 36 high | The next step: "Retry", "Review" |
| X, `onDismiss` | Closes the banner |
| Chevron or "i" icon button, `trailing` | Opens a page or explains more |

On a `High` banner other than `Warning` a tertiary `IconButton` in `trailing` is too dark. Use
`HeaderIcon(icon, "About the fee", onClick)` there: it takes the color of the banner text.

## Rules

- MUST sit in the page and scroll with it. It MUST NOT float over content or block the page.
- MUST keep an inset of 16 at the start and end. MUST NOT touch the edges of the screen.
- MUST be about the page or feature it is in, not about the whole app.
- MUST have at most one action.
- SHOULD show one banner at a time. If several fields are wrong, use one banner that names all of them.
- SHOULD stay until dismissed or until the cause is gone. A failure MUST stay: do not hide it after some seconds.
- SHOULD be paired with error states on the fields when it reports form errors. Place it at the top or bottom of the form.
- MUST use only an icon of 24 or a badge of 40 as artwork. MUST NOT hold a photo or a larger illustration.
- MUST use the standard icon of its status for info, success, warning and failure. `BannerArtwork.Icon` does so.
- MUST use `nested = true` (corners of 8) inside a card, tile or other surface with corners of 12.
- MUST move a long button label below the text with `actionBelow = true`. A long button at the end squeezes the message.
- SHOULD let the text wrap. Cutting it off hides the message from people who use large text. `titleMaxLines` and
  `messageMaxLines` set a limit if there must be one.
- SHOULD keep the color of the status. Another one is possible with `color` and `contentColor`: take both from tokens, so that
  they work in dark mode, and check the contrast of text and button. Base fits the button to the background, so pass
  `actionColor` with them: the button's fill, from a token that stands out from `color`. Its label is `contentColor`. Without
  `actionColor` the button keeps a step of the `status` hue, the library's own fallback. The press layer is white on an
  `actionColor` darker than middle gray, black otherwise (the library's own).
- SHOULD be as wide as the main content, also on tablets.
- MAY drop the inset above or below when the space around it is already enough.

## Content

- Keep it short: under 3 lines on a phone.
- Say what to do next, or what solves the problem.
- No full stop at the end of a single sentence. Use a full stop or semicolon only between two sentences. A question mark or
  exclamation mark is fine for effect.

## Specs

| Part | Value |
|---|---|
| Corners | 12; 8 when nested |
| Padding | 16 on all sides |
| Artwork to text | 16 |
| Text to button | 8 |
| Pill button to the end edge | 16 |
| X | glyph 16 in a zone of 48 wide that touches the end edge, no fill, pressed circle 36 |
| Title | `labelMedium` (16/20) |
| Message | `paragraphMedium` (16/24), 4 below the title |
| Button below the text | 8 below the text, 16 above the bottom edge, aligned with the start of the text |
| Vertical alignment | artwork, text and action are centered; with the button below, the artwork is centered on the text only |
| Height of one line | 56 with an icon, 72 with a badge |
| Shadow | none |

| Color, light and dark | Information | Negative | Positive | Warning |
|---|---|---|---|---|
| `Low` fill | `backgroundAccentLight` | `backgroundNegativeLight` | `backgroundPositiveLight` | `backgroundWarningLight` |
| `Low` icon and text | `contentPrimary` | `contentPrimary` | `contentPrimary` | `contentPrimary` |
| `High` fill | `backgroundAccent` | `backgroundNegative` | `backgroundPositive` | `backgroundWarning` |
| `High` icon and text | `contentOnColor` | `contentOnColor` | `contentOnColor` | `contentOnColorInverse` |
| Badge ring in `Low` | `backgroundAccent` | `backgroundNegative` | `backgroundPositive` | `backgroundWarning` |

- The badge is `backgroundAlwaysDark` with a glyph in `contentOnColor`. In `High` its ring is `backgroundAlwaysLight`.
- The button fill is a step of the same hue that stands out from the banner: a bit darker than the banner, or a bit lighter
  for a `High` warning. In dark mode it is lighter than a `Low` banner and darker than a `High` one. The library picks it.
- On a `High` warning the button label is `contentPrimary`, as Base labels it: black in light mode, light in dark mode.

## Behavior

- It appears and goes away with its cause. The library does not animate this; wrap it in `AnimatedVisibility` if needed.
- A tap on the banner itself does nothing. Only its button reacts.
- In right-to-left layouts the artwork is on the right and the action on the left.

## Accessibility

- Order: message, then the action. The message is static text, not a button: "Delivery is free today".
- Title and text are read in one go, then the button.
- The X reads "Dismiss, Button". The word is `BaseStrings.dismiss`, or `dismissLabel` for one banner.
- The status icon is decorative, because the text says the same. Make sure that it does: write "Payment failed", not only
  show a red banner. If custom `leading` artwork adds meaning, give it a content description.
- The library announces a new text in a banner that is already on the screen. Each banner is a polite live region for this
  (the library's own: Base gives banners no announcement and asks for at most one live region per screen).
- When a banner comes as the answer to something people did, use a [Snackbar](snackbar.md) if they must hear of it: it is
  announced when it appears. A [System banner](system-banner.md) is never the answer to a tap.
