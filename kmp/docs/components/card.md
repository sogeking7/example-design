# Card

A contained block of information about one topic, with optional media and one action. Code: `Card`, `CardMedia`, `CardVideo`,
`CardCarousel`, `CardHeader`, `CardBody`, `CardAmount`, `CardActions`, `CardButton` in `io.baseui.components`. Base status: v1.0.

Source: https://base.uber.com/6d2425e9f/p/02338d

## Use it for

- A preview of one thing that opens a fuller screen: a place, an order, a story, a small map that opens the big map.
- A simple message or state in a feed, with or without somewhere to go.
- Browsing mixed content in a feed, a grid or a carousel: photos, video, groups of tags, short lists.

## Use something else

| Need | Use |
|---|---|
| Rows to scan quickly: search results, settings, navigation | [ListItem](list-item.md). Its parts sit side by side and it takes less room |
| A campaign, offer or new feature with artwork | [MessageCard](message-card.md) |
| A warning or status message about the screen | [Banner](banner.md) |
| A selectable or toggling block of fixed shape | [Tile](tile.md) |
| More content than fits in 80% of the screen height | a short card that opens a detail screen |

A card may hold a short list. A list does not hold cards.

## Code

```kotlin
// top level
import androidx.compose.ui.layout.ContentScale

@Composable
fun PlaceCard(photo: Painter, onOpen: () -> Unit) {
    // One destination: the whole card is the button.
    Card(Modifier.padding(horizontal = 16.dp), onClick = onOpen) {
        CardMedia(size = CardMediaSize.Large) { Image(photo, contentDescription = null, contentScale = ContentScale.Crop) }
        CardHeader("Harbor Kitchen", eyebrow = "New near you", description = "Seafood and salads, 20 to 30 minutes")
    }
}

@Composable
fun BalanceCard(onTopUp: () -> Unit) {
    // With a button: the card takes the tap, and CardButton only shows what it does.
    Card(Modifier.padding(horizontal = 16.dp), onClick = onTopUp) {
        CardHeader("Travel balance", eyebrow = "Updated today", eyebrowIcon = BaseIcons.Outlined.Schedule)
        CardBody {
            CardAmount("$48.20")
            Spacer(Modifier.height(12.dp))
            Text("Covers about four more trips this month.")
        }
        CardActions { CardButton("Top up") }
    }
}

@Composable
fun TipCard(onDismiss: () -> Unit) {
    // Only informs, and can be closed. Remove the card in onDismiss.
    Card(Modifier.padding(horizontal = 16.dp)) {
        CardHeader("Bring a helmet", eyebrow = "Safety", description = "Some cities ask for one.", onDismiss = onDismiss)
    }
}
```

`CardHeader`, `CardBody` and `CardActions` add their own side and top margins, and `Card` ends with a margin of 16. Pass
`bottomPadding = false` when media that runs to the edges is the last part.

Media can also be a video or a carousel. The library draws the play button and the row that people swipe; the still
image, the video player and the items come from the app:

```kotlin
// top level
import androidx.compose.ui.layout.ContentScale

@Composable
fun VideoCard(still: Painter, onPlay: () -> Unit) {
    // The card plays the video, so the button in the middle only shows the way.
    Card(Modifier.padding(horizontal = 16.dp), onClick = onPlay) {
        CardHeader("Riding in bike lanes", eyebrow = "Video, 2 min")
        CardVideo(Modifier.padding(top = 16.dp)) { Image(still, contentDescription = null, contentScale = ContentScale.Crop) }
        CardActions { CardButton("Watch") }
    }
}

@Composable
fun TipsCard() {
    // Small cards side by side, the next one peeking in. Each says its place: "2 of 3".
    val tips = listOf("Safety" to "Share your trip", "Comfort" to "Set the temperature", "Quiet" to "Ask for a quiet ride")
    Card(Modifier.padding(horizontal = 16.dp), bottomPadding = false) {
        CardHeader("Ride tips")
        CardCarousel(tips.size) { index ->
            Card(onClick = { }) { CardHeader(tips[index].first, description = tips[index].second) }
        }
    }
}
```

When the card does something else than playing, give the button its own action: `CardVideo(onPlay = ..., playLabel = "Play
video") { ... }`. Base has no word for it in `BaseStrings`, so translate `playLabel` yourself. In a card with `onClick`,
screen readers offer it as an action of the card.

Photos in a carousel, with dots in place of the peek:

```kotlin
// top level
import androidx.compose.ui.layout.ContentScale

@Composable
fun RoomPhotos(photos: List<Painter>, names: List<String>) {
    Card(Modifier.padding(horizontal = 16.dp), bottomPadding = false) {
        CardCarousel(photos.size, pageControl = true) { index ->
            Image(
                photos[index],
                contentDescription = "${names[index]}, ${BaseTheme.strings.itemOf(index + 1, photos.size)}",
                modifier = Modifier.fillMaxWidth().height(142.dp).clip(BaseRadius.radius12),
                contentScale = ContentScale.Crop,
            )
        }
    }
}
```

Artwork behind the whole card. Drop the border unless the artwork is white, and turn the text light on dark artwork:

```kotlin
// top level
import androidx.compose.ui.layout.ContentScale

@Composable
fun SafetyCard(artwork: Painter, onOpen: () -> Unit) {
    Card(
        modifier = Modifier.padding(horizontal = 16.dp),
        onClick = onOpen,
        bordered = false,
        shape = BaseRadius.radius16,
        contentColor = BaseTheme.colors.contentOnColor,
        background = { Image(artwork, contentDescription = null, contentScale = ContentScale.Crop) },
    ) {
        CardHeader("Ride with confidence", description = "Share your trip with people you trust")
        Spacer(Modifier.height(240.dp))
        CardActions { Spacer(Modifier.weight(1f)); CardButton("See how"); Spacer(Modifier.weight(1f)) }
    }
}
```

A feed card fills the width, has no border and no round corners, and is followed by a thick divider:

```kotlin
val orders = listOf("Noodle House", "Green Bowl", "Corner Bakery")
LazyColumn {
    items(orders) { name ->
        Card(onClick = { }, bordered = false) {
            CardHeader(name, eyebrow = "Delivered", description = "How was it? Rate your order.")
        }
        Divider(size = DividerSize.Module)
    }
}
```

A carousel of whole cards on the screen, with a piece of the next card showing. Inside a card, use `CardCarousel`:

```kotlin
val routes = listOf("Airport", "Old town", "Beach")
BoxWithConstraints {
    val cardWidth = maxWidth - 48.dp
    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        itemsIndexed(routes) { index, route ->
            Card(
                modifier = Modifier.width(cardWidth).semantics { stateDescription = "Item ${index + 1} of ${routes.size}" },
                onClick = { },
            ) { CardHeader(route, description = "Direct every 15 minutes") }
        }
    }
}
```

## Anatomy

Layers stacked from top to bottom, grouped in tiers. Every layer is optional. A card usually needs at least a heading and
a paragraph to read as a card.

| Tier | Layers, in order | In code |
|---|---|---|
| Fixed, always first | 1 eyebrow with optional icon, and a close button at the end of its row; 2 logo; 3 heading; 4 amount of money; 5 paragraph. A small picture may sit at the end, beside 2 to 5 | `CardHeader` with `eyebrow`, `eyebrowIcon`, `onDismiss`, `logo`, `title`, `description`, `trailing`; `CardAmount`, `CardBody` |
| Custom | Tags, compact list, progress bar, own content, in any order | `CardBody` |
| Button, always after the custom tier | One button | `CardActions { CardButton("...") }` |
| Media | Photo, illustration, video or carousel. May sit above, between or below the other tiers | `CardMedia`, `CardVideo`, `CardCarousel` |

An amount belongs between heading and paragraph. Then put the paragraph in `CardBody`, not in `description`.

## Variants

| Variant | Look | Code |
|---|---|---|
| Isolated | Margin of 16 left and right, corners 16, border 2 `borderOpaque`, 16 between cards | `Card(Modifier.padding(horizontal = 16.dp))` |
| Feed | Full width, no border, corners square, `Divider(size = DividerSize.Module)` (4 high) between cards | `Card(bordered = false)` |
| No border, round corners | For a card on a colored or photo background | `Card(bordered = false, shape = BaseRadius.radius16)` |
| Selected | Border 3 `borderSelected` | `Card(selected = true, onClick = ...)`. Pass `false`, not `null`, to the others that can be chosen |
| Media to the edges | Media touches the card edges | `CardMedia { }`. As the last part: `Card(bottomPadding = false)` |
| Inset media | 16 on each side of the media | `CardMedia(inset = true) { }` |
| Small or large media | 142 or 216 high, as wide as the card | `CardMediaSize.Small`, `CardMediaSize.Large` |
| Media of another height | When the content asks for it | `CardMedia(height = 180.dp) { }` |
| Button at the start | Medium (48 high), rounded, `Secondary` | `CardActions { CardButton("...") }` |
| Button in the center | Same | `CardActions { Spacer(Modifier.weight(1f)); CardButton("..."); Spacer(Modifier.weight(1f)) }` |
| Button across the card | Rectangular only | `CardActions { Button(..., modifier = Modifier.fillMaxWidth()) }` in a card without `onClick` |
| Video | A still image with a play button of 56 in the middle, small or large, to the edges or inset | `CardVideo { }`, with `onPlay` and `playLabel` for a button of its own |
| Carousel | Items that people swipe, the next one peeking in, or with a [PageControl](page-control.md) | `CardCarousel(count) { index -> }`, `pageControl = true` |
| Artwork background | Picture fills the whole card behind the text. Rare | `Card(background = { }, contentColor = ...)` |

Choose isolated for a card among other components, and feed for a long scrolling column of cards.

## Rules

- MUST be about one topic, with one destination or one action. MUST NOT fill a card with targets that lead to different
  places.
- MUST keep the order of the fixed tier. MUST NOT put tags, a button or other content between eyebrow, heading and
  paragraph.
- MUST use at most one button. MUST NOT stretch a rounded button across the card: the full-width button is rectangular.
- MUST NOT give a card a shadow. The border or the divider separates it.
- MUST NOT put a `Button` into a card that has `onClick`: two targets would do the same. Use `CardButton` there.
- MUST keep the 2 border on a white card and on a card whose artwork is white. SHOULD drop it (`bordered = false`) when a
  colored or photo background already shows the edge.
- MUST NOT scroll vertically inside a card. A card SHOULD fit in 80% of the screen height; the rest goes on a detail screen.
- MUST use either a peeking next card or a [PageControl](page-control.md) for a carousel, never both.
- MUST check text on a photo or colored background for contrast, in the dark theme and with long translations. Use the
  artwork background sparingly.
- SHOULD keep the content colors on a white card. `contentAccent` or `contentPositive` on one element is fine when it has a
  purpose. On another background the content colors may flip to the light ones.
- SHOULD change button colors only rarely, see [Button](button.md).
- SHOULD put one extra action on the media at most, such as a heart for favorites. Not on a carousel.

## Content

- Eyebrow: a short category, date or sender. Heading: the topic. Paragraph: what there is to know or do.
- Line limits: eyebrow 1, heading 4, amount 1, paragraph free. `titleMaxLines` changes the one of the heading.

## Specs

| Part | Value |
|---|---|
| Padding | 16 on all sides, part of the library |
| Corners | 16 (isolated) |
| Eyebrow row | icon 16 in `contentPrimary`, 8, text `labelSmall` in `contentTertiary`, 8, close icon 24 at the end |
| Eyebrow row to what follows | 8 |
| Logo | 36 high, then 12 to the heading. `logo` sets the height |
| Heading | `headingSmall`, `contentPrimary` |
| Heading to amount | 16. `CardAmount` adds 4 to the 12 of `CardBody` |
| Amount to paragraph, heading to paragraph | 12 |
| Amount | `monoDisplayXSmall`, `contentPrimary` |
| Paragraph | `paragraphMedium`, `contentPrimary` |
| Picture at the end | 56 x 56, 16 from the text, starts below the eyebrow row. In the library it starts level with the eyebrow |
| Media to the tier above or below | 16 |
| Corners of inset media | 12 in a feed, square in an isolated card. The library always uses 12, the step for nested containers |
| Action on media | circle of 36, 16 from the top and end edge |
| Video | play button in the center: circle of 56 in `backgroundSecondary`, filled play icon of 24 in `contentPrimary` |
| Carousel | items as wide as the media minus 48, 16 before the first and between them, 16 above and below; the next item peeks in by 16 |
| Carousel with dots | items as wide as the media minus 32, [PageControl](page-control.md) 8 below them and 8 above the edge (the library's own) |
| Artwork background | fills the card, which takes the height of its content; corners 16 and no border when isolated |
| Tags | 8 apart, in both directions |
| Progress bar | 8 high, its text below |
| Text to button | 16 |
| Own content | vertical steps of 12 or 4, the library's own: Base gives no spacing for it |

Spacing is a default and may change for special content.

Video, carousel and artwork background follow Figma's Card (media item "Video" and "Carousel", "Card / Isolated / Artwork
background"):

- Figma fills the play circle `backgroundTertiary` (E8E8E8); the website's picture of the video media fills it F3F3F3,
  `backgroundSecondary`, as a secondary button. The library follows the website. Only the play button: the frame and the
  player are the app's.
- Figma's carousel holds small isolated cards with corners of 8, 100 high in the small media (132 in all) and 116 in the
  large (148). The heights come from the items. Base: an action on the media is fine for all types but the carousel.
- Figma's artwork background card has white text, a centered button and no border. `contentColor` turns the heading,
  paragraph, amount, icons and the eyebrow to the color you pass; the eyebrow taking it is the library's own, since
  `contentTertiary` cannot be read on a photo. The pressed look stays 8% black.

The metrics picture labels logo to heading 12 and heading to amount 16, but the bands drawn for them measure 8 and 12. The
library follows the labels.

## States

| State | Look |
|---|---|
| Enabled | `backgroundPrimary`, border 2 `borderOpaque` |
| Pressed | 8% black over the whole card (dark theme: 20% white) |
| Focused (keyboard) | border 3 `borderAccent` |
| Selected | border 3 `borderSelected` in place of the normal one: `selected = true` |
| Loading | every element turns into a [Placeholder](placeholder.md), in one `PlaceholderGroup` |

Web only: hover puts 4% black over the card.

```kotlin
PlaceholderGroup(Modifier.padding(horizontal = 16.dp)) {
    Card {
        Row(Modifier.padding(start = 16.dp, top = 16.dp, end = 16.dp), Arrangement.spacedBy(16.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Placeholder(Modifier.fillMaxWidth().height(32.dp))
                Placeholder(Modifier.fillMaxWidth(0.7f).height(24.dp))
            }
            Placeholder(Modifier.size(56.dp))
        }
    }
}
```

## Behavior

- Tapping the card, or its button, opens the one destination. Tapping the close button calls `onDismiss`: remove the card from
  the screen there.
- Carousel, one card: width is the container minus 48, that is 16 margin, 16 gap and 16 of the next card. Two cards: each is
  (container minus 64) / 2. The last card keeps the same width and shows 16 of the card before it. The sizes may change.
- The page says "container width minus 32", but names 16 on either side and 16 of the next card, and its pictures measure
  minus 48. The library follows the parts and the pictures.
- Page control outside the card: the whole card slides. Page control inside the card: the content slides, the card stays.
- From a width of 600 up, cards go on a grid with 16 between them, for example 4 columns each, or 3 on very wide screens.
  Feed cards then lose their dividers and the inset around text and images. See [Layout](../foundations/layout.md).

## Accessibility

- A card is one element for screen readers: eyebrow, heading, paragraph, button label, then "Button". `Card(onClick = ...)`
  with a `CardButton` does this.
- A card without `onClick` is read in pieces. For one element, add `Modifier.semantics(mergeDescendants = true) { }`.
- In a card with `onClick`, the close button of `onDismiss` is an action of the card, as on the site: the card ends with
  "Actions available", the custom action menu offers "Close", and the icon is not read. `dismissLabel` changes the word.
  In a card without `onClick` the close button stays an element of its own, "Close, Button".
- Do the same for other extra actions, such as favorite: put them in the custom action menu of the card and hide their
  icons:

```kotlin
var favorite by remember { mutableStateOf(false) }
val action = if (favorite) "Remove from favorites" else "Add to favorites"
Card(
    modifier = Modifier
        .padding(horizontal = 16.dp)
        .semantics { customActions = listOf(CustomAccessibilityAction(action) { favorite = !favorite; true }) },
    onClick = { },
) {
    CardMedia {
        Box(Modifier.background(BaseTheme.colors.backgroundSecondary)) {
            IconButton(
                icon = if (favorite) BaseIcons.Filled.Favorite else BaseIcons.Outlined.Favorite,
                contentDescription = action,
                onClick = { favorite = !favorite },
                modifier = Modifier.align(Alignment.TopEnd).padding(16.dp).clearAndSetSemantics { },
                size = ButtonSize.Small,
                shape = ButtonShape.Rounded,
            )
        }
    }
    CardHeader("Taco Corner", description = "Mexican, 20 to 25 minutes")
}
```

- In a carousel add the position, "Item 1 of 3". A `Card` inside `CardCarousel` says "1 of 3" by itself, and is one
  element then, also without `onClick`. Add the position to other items, such as photos, with `BaseTheme.strings.itemOf`.
  Cards are read one after another, so keep an endless carousel away from content that people must reach.
- The artwork of `background` is silent. Say what matters in the text of the card.
- Do not let separators such as "•" be spoken, and give symbols words: "$$" becomes "low to average prices".
