# Page control

A row of dots that shows which card, banner, photo or screen of an ordered list is visible. Code: `PageControl` in
`io.baseui.components`. Base status: current, v1.0.

Source: https://base.uber.com/6d2425e9f/p/717eef

## Use it for

- Carousels and onboarding screens that show one full element at a time, in a fixed order.
- Up to 5 elements, at most 10.

## Use something else

| Need | Use |
|---|---|
| The next card peeks in at the edge | nothing: the peek already shows that the list scrolls |
| More than 10 elements, or people must jump to one of them | a grid or a list, or [Tabs](tabs.md) when the groups have names |
| Pages of results or of a table | [Pagination](pagination.md) |
| Steps of a task | [ProgressSteps](progress-steps.md) or a segmented [ProgressBar](progress-bar.md) |

## Code

```kotlin
// Carousel. The dots sit below the card, because the card fills the width.
import androidx.compose.foundation.pager.*

val titles = listOf("Book ahead", "Share your trip", "Save your places")
val pager = rememberPagerState { titles.size }
val scope = rememberCoroutineScope()

Column(horizontalAlignment = Alignment.CenterHorizontally) {
    HorizontalPager(pager, contentPadding = PaddingValues(horizontal = 16.dp), pageSpacing = 16.dp) { page ->
        Card(Modifier.fillMaxWidth()) { CardHeader(title = titles[page]) }
    }
    PageControl(
        pageCount = titles.size,
        currentPage = pager.currentPage, // starts at 0
        modifier = Modifier.padding(top = 16.dp),
        onPageChange = { scope.launch { pager.animateScrollToPage(it) } },
        // The current color moves with the finger, as in Telegram.
        pageOffset = { pager.currentPageOffsetFraction },
    )
}
```

```kotlin
// On a photo: white dots in both themes.
Box(Modifier.fillMaxWidth().height(240.dp).background(Color.DarkGray)) {
    PageControl(
        pageCount = 4,
        currentPage = 1,
        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp),
        onPageChange = { /* show the photo */ },
        color = PageControlColor.AlwaysDark,
    )
}
```

- `onPageChange` opens the page of a tapped dot, and lets screen readers change the page. MUST be set whenever the code can
  move the content.
- `enabled = false` grays the dots out.
- `label` is what screen readers say before the position, "Page" by default. Name the content when it helps: "Photo".
- `interactionSource` gets the presses of the dots. Read it to react to a finger on the dots, or pass a source that holds a
  press to show the pressed look still, as the catalog does with `rememberHeld`.

```kotlin
// An automatic carousel waits while a finger is on the dots.
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState

var page by remember { mutableStateOf(0) }
val dots = remember { MutableInteractionSource() }
val pressed by dots.collectIsPressedAsState()

LaunchedEffect(page, pressed) {
    if (!pressed) {
        delay(5_000)
        page = (page + 1) % 5
    }
}
PageControl(pageCount = 5, currentPage = page, onPageChange = { page = it }, interactionSource = dots)
```

## Variants

Pick the color set that stands out from what is behind the dots.

| `PageControlColor` | Current dot | Other dots | When |
|---|---|---|---|
| `Default` | `contentPrimary` | `backgroundTertiary` | Normal background |
| `Inverse` | `contentInversePrimary` | `backgroundInverseSecondary` | Inverse background |
| `AlwaysDark` | `contentOnColor` | `backgroundAlwaysLight` at 24% | Dark photo or color, in both themes |
| `AlwaysLight` | `contentOnColorInverse` | `backgroundAlwaysDark` at 12% | Light photo or color, in both themes |

`container = true` puts the dots on a pill in `backgroundPrimary`, for busy backgrounds. Use it only with `Default`.

| Place | What moves |
|---|---|
| Inside a card | The content scrolls inside the card. The card and the dots stay |
| Below the card | The whole card scrolls. SHOULD be used when the element fills the width of the screen: the dots are easier to see |

## Rules

- MUST sit at the bottom: at the lower edge inside the element, or below it. MUST NOT sit above the element.
- MUST NOT be used when the next element peeks in.
- SHOULD NOT be used for more than 10 pages. Give people a way to jump instead.
- SHOULD have at most 5 pages, so that people can count them at a glance.
- SHOULD start with the most interesting page. Interest drops after 3 to 4 pages.

## Specs

| Part | Value |
|---|---|
| Dot | 8 |
| Space between the edges of two dots | 8, always, also next to the smaller dots |
| Margin above and below | at least 8 |
| Dots at once | 5, set by `maxDots`. With 6 or more pages, the dots near a side with hidden pages shrink: 6 next to the end, 4 at the end. With hidden pages on both sides, only the two outer dots shrink, to 6: the library's own, Base says they shrink on both sides but gives no sizes for it |
| Pill | 12 left and right, 4 top and bottom, fully round, soft shadow as Base draws it. 5 dots: 96 x 16. The shadow token `BaseElevation.ShallowBelow` is the library's own: Base names none |

## States

| State | Look |
|---|---|
| Pressed | `pressedOverlayAlpha`, black 8% in the light theme, on top of the dots and of a pill around them, as Base shows it: also without `container`, then without a shadow. It has the size of the pill, 12 left and right and 4 above and below, from Figma. Without `container` it is drawn outside the dots and leaves the layout as it is (the library's own), so keep 12 free at the sides. Over dark backgrounds, where the current dot is light, the overlay is light (the library's own) |
| Pressed, with a pill | black 8% over the pill |
| Disabled | current dot `contentStateDisabled`, other dots `backgroundStateDisabled` |

## Behavior

- A swipe on the element moves by one page. The current dot changes with it.
- A tap on a dot opens that page, when `onPageChange` is set. The dots are small, so the swipe MUST work too.
- With 6 or more pages the middle dot stays the current one from page 3 to the third from the end. The row slides under it.
- As Base's motion page gives: a dot changes its size in 500 ms, accelerating and decelerating, and its color in 200 ms,
  linear.
- Right to left: the first page is on the right (the library's own rule).

## Accessibility

- One element for the whole row. VoiceOver: "Page 1 of 3, Adjustable, Swipe up or down with one finger to adjust the value".
  TalkBack: "Page 1 of 3, Tab, Swipe up or down with two fingers to adjust the value". The library gives the row the role Tab
  on Android only: Compose on iOS would read a role as "Button".
- The new value MUST be announced after each change: "Page 2 of 3". The library does this, and makes the row adjustable, once
  `onPageChange` is set. Without it, the row only says its position.
- "Page" and "1 of 3" come from `BaseStrings` (`pageControl`, `itemOf`). Translate them once in `BaseTheme(strings = ...)`.
