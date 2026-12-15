# Message card

A tappable card for campaigns and offers, with artwork and one call to action. Code: `MessageCard` in
`io.baseui.components`. Base status: current, v1.0.

Source: https://base.uber.com/6d2425e9f/p/480a1e

## Use it for

- Promotions, offers and discounts.
- Presenting a new feature or product.
- Brand, safety and partner campaigns.
- Loyalty news, such as reaching a new level.

## Use something else

| Need | Use |
|---|---|
| A problem of the whole app, such as no connection | [SystemBanner](system-banner.md) |
| Feedback after an action, such as "Address saved" | [Snackbar](snackbar.md) |
| A useful, non-promotional message about this screen | [Banner](banner.md). People tend to skip what looks like an ad |
| Content of the product itself in a feed | [Card](card.md) |

## Code

```kotlin
// top level
import androidx.compose.ui.layout.ContentScale

@Composable
fun WeekendOffer(photo: Painter, onOpen: () -> Unit, onDismiss: () -> Unit) {
    MessageCard(
        title = "Half price this weekend",
        description = "Two trips out of town, until Sunday night",
        buttonText = "See details",
        onClick = onOpen,
        onDismiss = onDismiss,
        modifier = Modifier.padding(horizontal = 16.dp),
        artwork = { Image(photo, contentDescription = null, contentScale = ContentScale.Crop) },
    )
}

@Composable
fun GreenCampaign(picture: Painter, onOpen: () -> Unit) {
    // A campaign color stays the same in both themes. In the dark theme the library dims it, together with the artwork.
    MessageCard(
        title = "Electric trips are here",
        buttonText = "Find out more",
        tertiaryButton = true,
        onClick = onOpen,
        color = BaseLightPrimitives.green.c100,
        artworkPlacement = MessageCardArtwork.Top,
        modifier = Modifier.padding(horizontal = 16.dp),
        artwork = { Image(picture, contentDescription = null, contentScale = ContentScale.Crop) },
    )
}
```

Take campaign colors from `BaseLightPrimitives`. `BaseTheme.primitives` flips in the dark theme, and a message card must not.
The default is white, `backgroundAlwaysLight`. The site allows white, black and these ramps: gray, red, orange, amber, yellow,
lime, green, teal, blue, purple, magenta.

## Anatomy

Heading, paragraph, button, artwork (photo or illustration) and a dismiss button on the artwork. Each part can be left out.

## Variants

| Variant | Code |
|---|---|
| Artwork at the end, default | `artworkPlacement = MessageCardArtwork.Trailing` |
| Artwork on top | `artworkPlacement = MessageCardArtwork.Top` |
| Gray or white pill button, default | `buttonText = "..."` |
| Text button with an arrow | `tertiaryButton = true` |
| Can be dismissed | `onDismiss = { ... }` |
| Plain message without a destination | `onClick = null`, no `buttonText` |
| Other artwork size | `artworkSize = 96.dp`: the width at the end, or the height on top |
| Loading | `loading = true` |

## Rules

- MUST make the whole card one tap target with one destination. The button only names it.
- MUST remove the card when the person dismisses it.
- SHOULD let heading and paragraph wrap, not truncate them: people with large text could not read the message. Base
  allows a line limit as an option. Not in the library.
- MUST NOT flip the colors of card or artwork in the dark theme. The library dims the background and the artwork with
  `backgroundOverlayArt` and leaves the text at full strength. Do not dim them yourself.
- MUST NOT use step 500 of a color ramp as background: neither black nor white text reads well on it.
- MUST use the same artwork placement for all cards of a carousel.
- MUST NOT use a message card for system messages or feedback.
- SHOULD show few message cards. Many of them are ignored like ads.
- SHOULD test the longest translation on the smallest phone. The card grows, and the artwork at the end is cropped more.

## Content

- Heading: the offer or news itself. Paragraph: the main condition or benefit. Button: what opens, such as "See details".
- Keep the button label to one to three words. It stays on one line and ends in "..." when it is wider than the card. With
  text larger than 130% it gets a second line first, as Base's button pages allow for enlarged text. This page lets the
  label truncate; Base's [Text resizing](../accessibility/text-resizing.md) page asks to wrap instead. The library wraps to
  two lines and cuts after them. The 130% and the 2 lines are the library's own.

## Specs

| Part | Value |
|---|---|
| Width | screen minus 32 (16 on each side) |
| Height | follows the content |
| Corners | 16 |
| Between cards | 16 |
| Padding around text | 16 |
| Heading | `headingXSmall` |
| Heading to paragraph | 4 |
| Paragraph | `paragraphSmall` |
| Text to pill button | 12. Button small, 36 high, rounded |
| Text to text button | 4. The button starts 4 from the card edge, so that its label lines up with the text |
| Text to artwork at the end | 8 |
| Artwork at the end | 112 wide, as high as the card. `artworkSize` changes the width |
| Artwork on top | as wide as the card, 132 high. `artworkSize` changes the height |
| Dismiss button | circle of 36 with an icon of 16, 6 from the top and end edge, touch target 48 x 48 in the corner |
| Heading with a dismiss button and no artwork | 32 more at the end, so that the button does not cover it. The library's own: every picture has artwork under the button |

Text styles and artwork sizes are defaults: the site allows other sizes, with spacing adapted to them. Not in the library:
another text style.

### Colors by background

| | White, `backgroundAlwaysLight` | Light color, steps 50 to 400 | Dark color, steps 600 and up, black |
|---|---|---|---|
| Text | `contentOnColorInverse` | `contentOnColorInverse` | `contentOnColor` |
| Button | `Gray200`, #DDDDDD | `backgroundAlwaysLight` | `backgroundAlwaysLight` |
| Button text | `contentOnColorInverse` | `contentOnColorInverse` | `contentOnColorInverse` |
| Border | 2 `borderOpaque` | 2 `borderOpaque` | none |
| Dismiss circle | `backgroundAlwaysLight` at 60% | same | `backgroundAlwaysDark` at 40% |
| Dismiss icon | `contentOnColorInverse` | same | `contentOnColor` |

`MessageCard` picks these from `color`, in the light and the dark theme alike. The white pill button is the same on every color
other than white. It tells dark from light by luminance, below 0.3 is dark, the library's own: Base goes by the step of the
ramp. Both give the same for every color of the page's chart.

Where the page disagrees with itself:

- Button on a white card: the text says `Gray200`, #DDDDDD in the page's color chart; the picture shows #E8E8E8. The library
  follows the text.
- Border: 2 in the Usage tab and in the picture, 1 in the Specs tab. The library uses 2.
- Dismiss circle on a dark card: 20% in the Usage tab, 40% in the Specs tab; the picture measures about 50%. The library
  uses 40%, the value nearer to the picture.

### Artwork scaling

| Scaling | Result | Compose |
|---|---|---|
| Fill and crop, default | No empty space, sides or top and bottom cut off | `ContentScale.Crop` |
| Fit | Whole picture, maybe empty space around it | `ContentScale.Fit` |
| Center | Original size in the middle | `ContentScale.None` |
| Stretch | Fills and distorts. Avoid | `ContentScale.FillBounds` |

With `Crop`, choose the part that stays through `alignment`: start, center or end for a tall card, top, center or bottom for
a wide one. Artwork drawn to stand on the bottom edge needs a bottom alignment.

## States

| State | Look |
|---|---|
| Pressed | 8% black over a light card, 20% white over a dark card |
| Focused (keyboard) | border 3 `borderAccent` |
| Loading | heading, text and artwork turn into [Placeholder](placeholder.md) blocks: `loading = true`. The block of a pill button is square, 60 x 36, as in the page's picture; the text blocks have corners of 8, as on the Placeholder page, while the message card picture draws them square. Taps do nothing, and the dismiss button is hidden. Pass `artwork`, `description` and `buttonText` already then, with any text: the blocks take the same space, so the card does not change its height when the content comes. The blocks follow the color of the card, not the theme. The ignored taps, the hidden dismiss button and the colors of the blocks are the library's own: Base gives only the placeholders |

Web only: hover puts 4% black over a light card, 10% white over a dark card.

## Behavior

- A tap anywhere opens the destination. The dismiss button removes the card.
- Carousel: 16 margin, 16 between cards and 16 of the next card, so a card is the screen width minus 48. See
  [Card](card.md) for code and for page controls. The page says "minus 32", 16 between cards and 16 of the next card,
  without the margin; its picture measures minus 48. The library follows the picture, as for [Card](card.md).
- From a width of 600 up, place cards on a grid, for example 4 columns each, or 3 on very wide screens.
- A card without a destination is a plain message: pass `onClick = null`. `onClick` has no default, so that nobody forgets it.

## Accessibility

- The card is one element: heading, paragraph, button label, "Button". Without a destination it is plain text.
- Dismiss: on Android a second button after the card, read as "Dismiss, Button". On iOS a custom action of the card. The
  library does both. The word is `BaseStrings.dismiss`, or `dismissLabel` for one card.
- While loading, the card reads "Loading".
- In a carousel, moving the focus to the next card also scrolls to it.
- Artwork only decorates: give it `contentDescription = null`. Do not put words into the picture.
