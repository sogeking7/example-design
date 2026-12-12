# Side navigation

A column of links to the pages or sections of an app, next to the content. Code: `SideNavigation`, `SideNavigationItem` in
`io.baseui.components`. Base status: v1.0.

Source: https://base.uber.com/6d2425e9f/p/917574

Base publishes only when to use it: no sizes, states or screen reader text. The values under Specs were taken from Uber's Figma
file (frame 21154-261467). `NavigationVariantsTest.kt` checks those of the icons, the trailing parts and the collapsed form.

## Use it for

- Tablets and other wide screens with many sections: product categories, sections of an app, tools that people use often, such
  as support or safety.
- Sections that fall into groups with subsections.
- As the only navigation, or together with [Breadcrumbs](breadcrumbs.md).

## Use something else

| Need | Use |
|---|---|
| Main navigation on a phone, 3 to 5 areas | [BottomNavigation](bottom-navigation.md) |
| Sections on a phone | a list of [list items](list-item.md) with chevrons, or the "More" item of the bottom navigation |
| Views of one page | [Tabs](tabs.md) |
| Open and close levels of nested data | [TreeView](tree-view.md) |
| Pages of one long list | [Pagination](pagination.md) |

## Code

```kotlin
// Tablet: navigation at the start, content next to it.
import androidx.compose.runtime.saveable.rememberSaveable

var section by rememberSaveable { mutableStateOf("profile") }
val sections = listOf(
    SideNavigationItem(
        id = "account",
        title = "Account",
        children = listOf(
            SideNavigationItem("profile", "Profile"),
            SideNavigationItem("security", "Security"),
        ),
    ),
    SideNavigationItem("payments", "Payments"),
    SideNavigationItem("support", "Support"),
)

Row(Modifier.fillMaxSize()) {
    SideNavigation(
        items = sections,
        selected = section,
        onSelect = { section = it.id },
        modifier = Modifier.width(280.dp).verticalScroll(rememberScrollState()),
    )
    Box(Modifier.weight(1f)) { /* the page for `section` */ }
}
```

- Each `id` MUST be unique in the whole tree. `selected = null` marks nothing.
- `enabled = false` on a `SideNavigationItem` grays the entry out. Its children stay enabled.
- `onSelect` is called for entries with children too. Open a page for them, or select their first child.
- Set the width from outside. The component fills the width it gets and does not scroll by itself.

```kotlin
// Icons on the first level, a count and an icon at the end. The button folds the navigation to its icons.
import androidx.compose.runtime.saveable.rememberSaveable

var section by rememberSaveable { mutableStateOf("trips") }
var collapsed by rememberSaveable { mutableStateOf(false) }
val sections = listOf(
    SideNavigationItem("dashboard", "Dashboard", icon = MaterialSymbols.Rounded.Dashboard),
    SideNavigationItem("trips", "Trips", icon = MaterialSymbols.Rounded.Directions_car, trailingText = "2"),
    SideNavigationItem(
        id = "help",
        title = "Help center",
        icon = MaterialSymbols.Rounded.Help,
        trailingIcon = MaterialSymbols.Rounded.Open_in_new,
    ),
)

Row(Modifier.fillMaxSize()) {
    Column(Modifier.width(if (collapsed) 52.dp else 280.dp)) {
        IconButton(
            icon = MaterialSymbols.Rounded.Menu,
            contentDescription = if (collapsed) "Show section names" else "Hide section names",
            onClick = { collapsed = !collapsed },
            kind = ButtonKind.Tertiary,
        )
        SideNavigation(sections, section, { section = it.id }, collapsed = collapsed)
    }
    Box(Modifier.weight(1f)) { /* the page for `section` */ }
}
```

- `icon` shows on the first level only, as in Figma: deeper entries have no place for it and leave it out. Give icons to
  all first-level entries or to none.
- `trailingText` is short, such as a count. `trailingIcon` is decorative: screen readers do not say it. Pass one of the
  two. With both, the text comes first (the library's own).
- `collapsed = true` shows only the first-level icons, in a column 52 wide unless the modifier sets a width. Every
  first-level entry MUST have an `icon`, or the component throws. The entry that holds the selected one is marked, so
  people still see their section (the library's own). How to fold and unfold it is the app's choice: Base shows no
  control for it.

## Rules

- SHOULD group entries into categories and subsections, so that people find what they look for.
- MAY be the only navigation of an app, or work together with other navigation.
- Base sets no minimum width. A fixed column next to the content needs a screen of 600 or wider (`BaseBreakpoints`).
- All levels are always open, so many levels make a long list.

## Specs

| Part | Value |
|---|---|
| Entry | at least 48 high, 12 above and below the text, 16 at the end |
| Start of the text | 20 from the edge on the first level, then 56 and 92 |
| Icon (first level) | 20, 20 from the edge. The text then starts 16 after it, at 56. Same color as the text |
| Text | `labelMedium`, `contentSecondary`, in the selected entry `contentPrimary`. Long names wrap |
| Trailing text | `labelMedium`, one line, 16 after the text and 16 from the end. Same color as the text: Figma shows it so on two of its three selected entries, the library follows those |
| Trailing icon | 24, 16 after the text and 16 from the end. `contentSecondary`, also in the selected entry, as Figma draws it |
| Marker of the selected entry | 4 wide, at the start edge, as high as the entry, `borderSelected` |
| Fill of the selected entry | `backgroundTertiary` |
| Collapsed entry | 52 x 48: the marker, then the 20 icon 18 from the edge |
| Pressed entry | black 8% on top, see [states](../patterns/states.md) |
| Disabled entry | text and icons `contentStateDisabled` |

Figma has these layouts: Simple, Label trailing, Icon trailing and Icon only (collapsed), each Unselected, Hover, Selected
and Disabled. Hover is a state of the web: the catalog does not show it.

Not in the library: badges in entries, and opening and closing groups. Figma's trailing icon is a chevron that points down,
and up on the selected entry, for a group that opens and closes. The library keeps every group open, so a chevron there
MUST NOT be used: it promises a group that closes. Use [TreeView](tree-view.md) for that.

## Accessibility

Each entry has the role tab and the state selected. The container is a selectable group, so screen readers can say the
position. The text alone must name the section: icons are silent, and the trailing text is read after it, "Trips, 2".
Collapsed, the icon of an entry says its title.
