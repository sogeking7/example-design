# Bottom navigation

The bar at the bottom of the app that switches between its three to five main areas. Code: `BottomNavigation`,
`BottomNavigationItem` in `io.baseui.components`. Base status: current, v1.0.

Source: https://base.uber.com/6d2425e9f/p/1413a0

## Use it for

- Three to five top-level areas of the app that people switch between often.
- Areas that do not depend on each other: each has its own content and its own back stack.

## Use something else

| Need | Use |
|---|---|
| Split the content of one screen into parts | [Tabs](tabs.md) |
| Filter a list or change how it looks | [SegmentedControl](segmented-control.md) |
| Actions, such as "Add" or "Call" | [Button](button.md), [ButtonDock](button-dock.md) |
| Many entries, on tablets | [SideNavigation](side-navigation.md) |

## Code

```kotlin
import androidx.compose.runtime.saveable.rememberSaveable

var area by rememberSaveable { mutableStateOf(0) }
val listStates = List(4) { rememberLazyListState() }
val scope = rememberCoroutineScope()
val areas = listOf(
    BottomNavigationItem("Home", BaseIcons.Outlined.Home, BaseIcons.Filled.Home),
    BottomNavigationItem(
        label = "Orders",
        icon = BaseIcons.Outlined.Receipt_long,
        selectedIcon = BaseIcons.Filled.Receipt_long,
        badgeCount = 2,
        badgeDescription = "2 open orders",
    ),
    BottomNavigationItem("Offers", BaseIcons.Outlined.Sell, BaseIcons.Filled.Sell),
    BottomNavigationItem("Account", BaseIcons.Outlined.Person, BaseIcons.Filled.Person),
)

Column(Modifier.fillMaxSize()) {
    Box(Modifier.weight(1f)) {
        // Each area keeps its own scroll position and back stack.
        LazyColumn(state = listStates[area]) { /* content of the area */ }
    }
    BottomNavigation(
        items = areas,
        selected = area,
        onSelect = { index ->
            if (index == area) scope.launch { listStates[index].animateScrollToItem(0) } else area = index
        },
    )
}
```

- `badgeCount`: a number above 0 shows the number, 0 shows a dot, `null` shows nothing. Pass `null`, not 0, when there is
  nothing new.
- `badgeDescription`: what the badge means, for screen readers. MUST be set with every badge.
- `selectedIcon`: the filled version of `icon`, for the active item. MUST be set: without it only the color changes.
- `onSelect` is also called for the active item. Use that to scroll to the top.
- The bar adds the inset of the system navigation bar. Change it with `windowInsets`.

## Anatomy

A bar with a line on top and 3 to 5 items of equal width. Each item: icon, label, optional badge. Exactly one item is active.

## Rules

- MUST have 3 to 5 items. With more than 5 areas, the fifth item is "More": it opens a screen titled "More" with the rest as
  [list items](list-item.md), each with an icon and a chevron.
- MUST stay visible on every screen inside the areas. Going deeper happens inside the area, above the bar.
- MUST be covered only by modal surfaces: dialogs, modal sheets, full-screen modals. Closing them returns to the active area.
  A non-modal sheet starts above the bar and does not overlap it.
- MUST be opaque. The content scrolls behind the bar.
- MUST keep what people did in an area, including the scroll position, when they switch away and back.
- MUST scroll the area to its top when the active item is tapped.
- MUST pass the outlined icon as `icon` and its filled version as `selectedIcon`, both 20. Base's Selection page
  (https://base.uber.com/6d2425e9f/p/464328) asks for it: color alone is not enough. The pictures on Base's older Bottom
  navigation page still show filled icons in both states (the owner, 2026-12-15).
- MUST NOT split related content into areas. Use [Tabs](tabs.md).
- MUST make clear right after the tap why an item had a badge, and how to solve it when something is required.
- SHOULD badge one item at a time.
- If the app also has a side menu (hamburger), that menu holds what must be reachable from every area. It is then the primary
  navigation and the bar the secondary one.

## Content

- Short and concise labels, as Base asks. One word per label is the library's own rule. Long labels are cut with an
  ellipsis, and translations are often longer.
- Base's page cuts a label after one line; its text resizing page says to wrap text instead. The library follows text
  resizing: above 130% text size a label gets a second line before it is cut, and the bar grows. The 130% and the limit of
  two lines are the library's own.
- Names of places, not actions: "Orders", not "See orders" (the library's own rule).

## Specs

| Part | Value |
|---|---|
| Height | 64, including the line on top, and more with large text. The inset of the system bar comes below it |
| Line on top | 2, `borderOpaque` |
| Item width | screen width divided by the number of items |
| Item padding | 8 left and right, 12 top and bottom |
| Icon | 20 x 20, outlined; filled when active |
| Icon to label | 2 |
| Label | `labelXSmall`, one line; two above 130% text size. Grows with the text size to 200% |
| Number badge | `NotificationBadge`, small: 16 high. Its center is on the top end corner of the icon |
| Dot | `HintBadge`: 8. Its center is on the top end corner of the icon |

On screens from 600 wide, the label stands next to the icon instead of below it. The library switches by itself. It keeps
12 between icon and label and 16 at both ends of the bar, the library's own: Base draws only the narrow bar.

## States

| State | Icon and label |
|---|---|
| Active | `contentPrimary`, filled icon |
| Inactive | `contentTertiary`, outlined icon |
| Pressed | black 8% over the item, see [states](../patterns/states.md) |

Background of the bar: `backgroundPrimary`. The tokens switch with the theme.

## Behavior

- Tap an inactive item: switches to the area, in the state it was left in. Use `BaseTheme.transitions.contextChange()`, see
  [Transitions](../foundations/transitions.md).
- Tap the active item: scrolls the area to its top.
- The bar does not hide on scroll.

## Accessibility

- VoiceOver: "Selected, Home, Tab, 1 of 4". TalkBack: "Home, 1 of 4, In list, 4 items, Double-tap to activate", with the state
  "Selected" and, as Base gives, the role Button in a list. Compose on iOS reads the item as a button.
- A badge is not an element of its own. Its meaning MUST be part of the item: "Orders, 2 notifications", or "Offers, new
  activity" for a dot. Pass it as `badgeDescription`. Without it, the badge is silent.
- Do not put "tab" or the position into the label.


## Pill, like Telegram

The owner's decision of 2026-12-14, beyond Base: behind the picked tab a pill of `backgroundTertiary` grows from 60% of its size
in 320, as Telegram's main tabs. See [The feel of Telegram](../foundations/motion.md#the-feel-of-telegram).
