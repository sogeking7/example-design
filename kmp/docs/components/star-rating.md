# Star rating

Asks for a rating, or shows one. Code: `StarRating` (rows of stars) and `DescriptiveRating` (number with one star) in
`io.baseui.components`. Base status: v1.0.

Source: https://base.uber.com/6d2425e9f/p/99faf6

## Use it for

- Asking how a trip, a delivery or a person was: interactive, large stars.
- Showing a rating that somebody gave, next to a heading: medium stars.
- Showing an average from many people in a line of text: number, one star and number of ratings.

## Use something else

| Need | Use |
|---|---|
| A survey answer that is not "how good was it" | [RadioGroup](radio.md) |
| A yes/no or like/dislike answer | [Button](button.md) or [ButtonGroup](button-group.md) |
| Written feedback | [TextField](text-field.md) below the stars |

## Code

```kotlin
// Ask for a rating. It counts only after the button tap.
var stars by remember { mutableStateOf(0) }

Column(Modifier.fillMaxWidth().padding(16.dp), Arrangement.spacedBy(16.dp), Alignment.CenterHorizontally) {
    Heading("How was your trip?", style = BaseTheme.typography.headingSmall)
    StarRating(value = stars, onValueChange = { stars = it }, size = StarRatingSize.Large)
    Button("Rate your driver", onClick = { /* send stars */ }, modifier = Modifier.fillMaxWidth(), kind = ButtonKind.Primary)
}
```

```kotlin
// Show a rating that was given, next to a heading.
Row(
    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
) {
    Heading("Your order", style = BaseTheme.typography.headingSmall)
    StarRating(value = 4)
}
```

```kotlin
// Show an average: 4.6 ★ (208 ratings)
DescriptiveRating(rating = "4.6", count = "208 ratings")
```

```kotlin
// Other words after the star, in the style of the text around it.
DescriptiveRating(
    rating = "4.6",
    trailingText = "on 12 trips",
    color = BaseTheme.colors.contentSecondary,
    style = BaseTheme.typography.paragraphSmall,
)
```

`DescriptiveRating` adds the parentheses around `count`; `trailingText` stays as it is. `rating` is text, so format the number
yourself.

## Variants

| Variant | Purpose | Parts | Code |
|---|---|---|---|
| Interactive | input | five large stars | `StarRating(size = StarRatingSize.Large, onValueChange = ...)` |
| Descriptive, medium | shows one given rating, with a heading | five medium stars | `StarRating(value)` |
| Descriptive, small | shows an average in little space, with labels | text, one small star, optional text | `DescriptiveRating` |

`StarRatingSize.Small` draws five small stars. Only large stars can be interactive; the library throws an error otherwise.

## Rules

- MUST keep the scale of 0 to 5: always five stars, never three or ten, never a value such as 5.15. 0 means "not rated yet".
- MUST keep all stars on one line.
- MUST keep interactive stars alone on their line. Put the heading or label above or below, never beside them.
- MUST let people change the stars until they tap a final button. A tap on a star MUST NOT send the rating.
- MUST show what a rating is about: medium stars go with a heading. Stars alone under a restaurant name can mean the food, the
  driver or the place.
- MUST hide medium stars when no rating was given. MUST NOT show five empty stars as information.
- MUST put the number before the star: "4.5 ★", not "★ 4.5".
- MUST NOT change the colors of the stars, such as yellow. Filled and empty stars differ by shape, not only by color.
- MUST NOT make descriptive ratings tappable.
- SHOULD give interactive stars free space around them.
- MAY change size and color of a descriptive rating with `style` and `color`, to fit the text around it. Number, star and text keep
  one color.

## Content

- Say "rate" or "rating", never "review": "How was your ride?", "Rate restaurant", "Tell us your feedback".
- Whole ratings have no decimals: "4", not "4.0". Other ratings have one or two decimals and never end in zero: "4.2", "4.75",
  not "4.20".
- Add the number of ratings in parentheses when you know it: "4.2 ★ (1,000 ratings)" or "4 ★ (900+)".
- The text before the star is the value. The text after the star gives details. Both may contain words.
- A row of given stars needs a short label: "You rated Sean", not just "Sean".
- In a sentence, drop the star icon: "Improve your 4.2 rating".

## Specs

| Size | Star | Gap between stars | Interactive |
|---|---|---|---|
| Small | 16 | 2 | no |
| Medium | 24 | 4 | no |
| Large | 48 | 8 | yes, each star is a 48 x 48 touch target |

Text with one star: `labelMedium`, star 16, gap 2 on both sides of the star. With another `style` the star is as big as its font size.

| Part | Token |
|---|---|
| Filled star, all sizes | `contentPrimary` |
| Empty star, small and medium | outline `borderSelected` |
| Empty star, large | outline 3 in `contentTertiary`, inside the edge of a filled star: both have the same size, as in the picture |
| Text of a descriptive rating | `contentPrimary` |

## States

Interactive stars only:

| State | Look |
|---|---|
| Enabled | filled and empty stars as above, on `backgroundPrimary` |
| Pressed | 8% black over the 48 x 48 square of the touched star |
| Focused (keyboard) | one outline of 3 in `borderAccent` around the whole row, square corners as in Base's picture |
| Disabled (`enabled = false`) | all stars `contentStateDisabled`. Not on the page |
| Loading | a placeholder of 272 x 48 in place of the row: `Placeholder(Modifier.size(272.dp, 48.dp))` |

Web only: hover puts 4% black over a star.

## Behavior

- A tap on star 4 fills stars 1 to 4. A tap on star 1 after that empties stars 2 to 4. No tap goes back to 0 (the library's own).
- On phones (narrower than 600) the interactive row belongs to a block with the full content width. From 600 it can take
  fewer columns. The stars never wrap.
- Descriptive ratings have no behavior.

## Accessibility

- Interactive stars are one adjustable element with the name "Star rating". Its value is "No rating", "1 star", "2 stars" ... "5 stars".
- VoiceOver: "Star rating, No rating, Adjustable, Swipe up or down to adjust the value".
- TalkBack: "Star rating, No rating, Slider, Use volume keys to adjust".
- One swipe, or one press of a volume key, changes the rating by one star. The up and down keys of a keyboard do the same (the
  library's own).
- With two ratings on one screen, give each its own name: `label = "Rating of the driver"`.
- Given stars are one element: "4 stars of 5". `DescriptiveRating` too: "Rated 4.6, 208 ratings". These words are the library's
  own: Base gives no screen reader text for them. Pass `description` to say more: `description = "Rated 4.6 out of 5, 208 ratings"`.
- All these words are in `BaseStrings` (`rating`, `noRating`, `stars`, `starsOf`, `rated`). Translate them once for the app with
  `BaseTheme(strings = ...)`.
