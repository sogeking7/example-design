# Tabs

Move between groups of related content on one screen. Code: `Tabs`, `Tab` in `io.baseui.components`. Base status: current,
v1.0.

Source: https://base.uber.com/6d2425e9f/p/2345e5

## Use it for

- Groups of content that belong to one larger subject but are different from each other: parts of a menu, views of a map, modes
  of transport.
- Groups of the same rank, where people go back and forth.

## Use something else

| Need | Use |
|---|---|
| Main areas of the app | [BottomNavigation](bottom-navigation.md) |
| Filter one list or show it in another form. The same item can appear in several segments | [SegmentedControl](segmented-control.md) |
| Several choices at once | [ButtonGroup](button-group.md) |
| Steps in a fixed order | [ProgressSteps](progress-steps.md) |
| Hide extra content on the page | [Accordion](accordion.md) |

Tabs or segmented control? A tab brings in new content from the side, and that content usually lives only there. A segmented
control filters or redraws what is already on the screen.

## Code

```kotlin
// Tap a tab or swipe the content.
import androidx.compose.foundation.pager.*

val periods = listOf(Tab("Today"), Tab("This week"), Tab("This month"))
val pager = rememberPagerState { periods.size }
val scope = rememberCoroutineScope()

Column {
    Tabs(
        tabs = periods,
        selected = pager.currentPage,
        onSelect = { scope.launch { pager.animateScrollToPage(it) } },
    )
    HorizontalPager(pager, Modifier.weight(1f)) { page ->
        Text("Trips for ${periods[page].label}", Modifier.fillMaxWidth().padding(16.dp))
    }
}
```

```kotlin
// Icons and badges. The badge itself is silent: say what it means with `badgeDescription`.
var view by remember { mutableStateOf(0) }

Tabs(
    tabs = listOf(
        Tab("Rides", icon = MaterialSymbols.Rounded.Directions_car),
        Tab(
            label = "Orders",
            icon = MaterialSymbols.Rounded.Receipt_long,
            badge = { NotificationBadge(2) },
            badgeDescription = "2 new items",
        ),
        Tab(
            label = "Offers",
            icon = MaterialSymbols.Rounded.Sell,
            badge = { HintBadge() },
            badgeDescription = "new items",
        ),
    ),
    selected = view,
    onSelect = { view = it },
)
```

## Anatomy

- Container with a line along its bottom, over the full width.
- At least 2 tabs. Each has a label and, optionally, an icon before it and a badge after it.
- A highlight on the line under the active tab. One tab is always active.

## Variants

| Variant | Width of a tab | Scrolls | When |
|---|---|---|---|
| Fixed width | container divided by the number of tabs, at least 16 padding on each side | no | Phones, up to 4 tabs with short labels |
| Intrinsic width | its content plus 16 on each side | sideways | More tabs, long labels, many languages, and all screens from 600 wide |

`Tabs` picks by itself: fixed for up to 4 tabs on a screen below 600, when every label fits into an equal share of the width.
Else intrinsic. There is no way to force fixed tabs: Base's specs turn all tabs intrinsic as soon as one label does not fit
with 16 on each side, and fixed tabs never scroll, so a forced label would be cut.

Four fixed tabs need short labels, above all with icons. On a phone 360 wide a quarter is 90. Take 16 on each side, and 30
are left for the label next to a 20 icon and its 8 of space: about four letters, such as "Car" or "Bike". Without icons
58 are left: one short word. Figma's own fixed tab, "Label 1" with an icon, needs 106, so its four-tab sets turn intrinsic
on every phone. Check the longest language too.

```kotlin
// Four fixed tabs on a phone: icons with labels of a few letters.
var mode by remember { mutableStateOf(0) }

Tabs(
    tabs = listOf(
        Tab("Car", MaterialSymbols.Rounded.Directions_car),
        Tab("Bike", MaterialSymbols.Rounded.Pedal_bike),
        Tab("Bus", MaterialSymbols.Rounded.Directions_bus),
        Tab("Rail", MaterialSymbols.Rounded.Train),
    ),
    selected = mode,
    onSelect = { mode = it },
)
```

On wide screens the first tab lines up with the margin of the content, and the line still spans the full width. Pass that
margin as `contentPadding`. The label starts 16 further in, so take 16 off to line up the label itself: 20 for a margin of 36.
The margin comes before the first tab only, as Base shows it. Fixed tabs ignore `contentPadding`.

```kotlin
BoxWithConstraints {
    val margin = BaseBreakpoints.forWidth(maxWidth).margin
    Tabs(
        tabs = listOf(Tab("Today"), Tab("This week"), Tab("This month")),
        selected = 0,
        onSelect = { /* show the tab */ },
        contentPadding = margin - 16.dp,
    )
}
```

## Rules

- MUST sit at the top of the page, above the content that they switch, over the full width of the screen.
- MUST have at least 2 tabs, and at most 4 when the width is fixed.
- MUST show every label in full. Labels do not wrap, and SHOULD NOT be cut. One label that does not fit turns the whole set
  into intrinsic tabs that scroll.
- MUST NOT let fixed tabs run out of the container: it looks as if they scroll.
- MUST change the view to new content. All tabs belong to one subject and have the same rank.
- SHOULD give icons to all tabs of a set or to none.
- SHOULD either stay pinned under the header while the content scrolls below them, or scroll away with the content. Pin them
  when people switch often.
- SHOULD support swiping the content as well as tapping.

## Content

One or two short words. Names of groups, not actions. Check the longest language.

## Specs

| Part | Value |
|---|---|
| Height | 57, including the line |
| Line | 4 high, `borderOpaque`, full width |
| Highlight | 4 high, as wide as the active tab, `borderSelected`, on top of the line |
| Padding | 16 on each side of the content |
| Label | `labelSmall` |
| Icon | 20, 8 before the label |
| Number badge | `NotificationBadge`, 20 high, 8 after the label |
| Dot | `HintBadge`, 8, at the top end of the label, as Base draws it. 3 after the label and raised by 4: the library's own |

## States

| State | Label and icon | Line under the tab |
|---|---|---|
| Active | `contentPrimary` | `borderSelected` |
| Inactive | `contentPrimary`. The pictures of Base show them lighter, like `contentTertiary`; the library follows the text | `borderOpaque` |
| Disabled | `contentStateDisabled`. Base does not describe this state, the library has it: `Tab(..., enabled = false)` | `borderOpaque` |
| Pressed | black 8% over the tab | unchanged |

Background: `backgroundPrimary`.

## Behavior

- Tap a tab or swipe the content. The highlight slides to the new tab in 500 ms, accelerating and decelerating, as Base's
  motion page gives for a change of position and size. With reduced motion it jumps, the library's own: Base asks for a
  100 ms crossfade only in place of larger movements.
- At the first and last tab, the content gives a little and springs back: there are no more tabs.
- Intrinsic tabs scroll on their own, without moving the content. At the end of the scroll, the last tab is at the end edge of
  the screen. The library scrolls the active tab to the middle, in 200 ms, or at once with reduced motion: both the
  library's own.
- Right to left: the first tab is on the right.

## Accessibility

- VoiceOver: "Selected, Today, Button, 1 of 3". TalkBack: "Selected, Tab, Today, 1 of 3". The library sets the role, the state
  and the position.
- A badge is part of its tab: "This week, new items" for a dot, "This month, two new items" for a number. `badgeDescription`
  MUST say it. Without it the badge is silent.
- Icons in tabs are decorative. Do not describe them.
- Text stays on one line at large font sizes. The tabs then scroll.
