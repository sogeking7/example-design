# Icons

Small pictures with one color that support a label or stand for an action. Code: `Icon` in `io.baseui.components` with `BaseIcons`. For the parameters see [Icon](../components/icon.md).

Source: the icon pages of the site (https://base.uber.com/6d2425e9f/p/16184c) are not public. The sizes come from https://base.uber.com/6d2425e9f/p/11f0a4 and https://base.uber.com/6d2425e9f/p/598458, the other rules from the component and accessibility pages.

The own icons of Base are not used. The library draws Material Symbols in the rounded style instead.

The line is as thick as in Telegram for Android, not as Base's (the owner, 2026-12-15): about 1.7 dp at a size of 24, which is weight 340. The back arrow and the plus have 2 dp, weight 400, also as in Telegram. The forward arrow and the minus have 2 dp too, so that they match their partners: the library's own choice.

## Code

```kotlin
// Next to a label the icon is decorative.
Button("Share trip", onClick = {}, leading = { Icon(BaseIcons.Rounded.Share, contentDescription = null) })

// On its own it needs a name.
IconButton(BaseIcons.Rounded.Share, contentDescription = "Share trip", onClick = {})

// Outlined means not selected, filled means selected.
var saved by remember { mutableStateOf(false) }
IconButton(
    icon = if (saved) BaseIcons.RoundedFilled.Favorite else BaseIcons.Rounded.Favorite,
    contentDescription = if (saved) "Remove from favorites" else "Add to favorites",
    onClick = { saved = !saved },
    selected = saved,
)
```

## Find an icon

1. Search at https://fonts.google.com/icons.
2. Write the name with a capital letter: `shopping_cart` is `BaseIcons.Rounded.Shopping_cart`.
3. The filled version is `BaseIcons.RoundedFilled.Shopping_cart`.

`BaseIcons` holds only the icons that the components, the catalog and these guides use, listed in `tools/icons.txt`. For another one:

- In the library: add its name to `tools/icons.txt` and run `tools/generate_icons.py`.
- In an app: `MaterialSymbols.Rounded` of the package `com.composables.icons.materialsymbols` comes with the library and has every icon, but at weight 400, so its lines are a little thicker. SHOULD NOT put both next to each other.

- Turn on R8, so that unused icons do not end up in the app.
- Other styles need one more dependency: `com.composables:icons-material-symbols-outlined-cmp:2.2.1` or `com.composables:icons-material-symbols-sharp-cmp:2.2.1`.

## Sizes

Use only these: 12, 16, 20, 24, 28, 32, 48. A component that takes an icon sets the size itself.

| Size | Use it for |
|---|---|
| 12 | Button of size `XSmall` (from Base Web), badge of 20. A badge of 16 takes an icon of 10 |
| 16 | Button of size `Small` (from Base Web), small icon in a list item |
| 20 | Button of size `Medium` (from Base Web) |
| 24, the default | Most icons: list item, navigation header, banner, system banner, snackbar, button of size `Large` (from Base Web) |
| 28 | Icon of a popover |
| 32, 48 | Larger artwork |

- List items also take a large icon of 36, one of the core sizes of [Layout](layout.md).
- The touch target is larger than the icon: at least 48. `IconButton` takes care of it.
- Center icons of different sizes in the artwork column of 64, so that they line up.
- MUST NOT use an icon as the hero picture of a page. Use an illustration, a badge or a photo.

## Rules

- MUST give an icon that stands alone a content description with its action: "Share trip", not "Share icon".
- MUST pass `null` as the description when a label next to it says the same.
- SHOULD pair each icon with a label. An icon alone works only when everyone knows it, in every culture: the close cross, the back arrow.
- MUST use the cross to close something. MUST NOT use a check mark or another icon for it.
- MUST show a selected item with the filled icon and an unselected one with the outlined icon. A change of color alone is not enough. If the item has no icon, add a filled check mark.
- MUST use filled icons inside a badge.
- MUST give an icon button a background, so that people see it and can read it on any surface: `ButtonKind.Secondary`.
- SHOULD leave the background out when the icon is only a sign, such as a warning, or when the whole row is the button, such as the chevron of an accordion.
- MUST keep the chevron of a list item for rows that open a list or a menu with more options. A row that opens any other screen has none.
- MUST place a background behind an icon on a map or photo.
- MUST reach a contrast of 3:1 with the background for each icon that carries meaning.
- MUST NOT put many icons into one label. Split the content into more list items.

## Right-to-left

Icons that point along the reading direction turn around in right-to-left languages such as Arabic. Icons without a direction stay as they are.

- `Icon` flips these by itself: `arrow_back`, `arrow_back_ios`, `arrow_back_ios_new`, `arrow_forward`, `arrow_forward_ios`, `arrow_left`, `arrow_left_alt`, `arrow_right`, `arrow_right_alt`, `chevron_left`, `chevron_right`, `keyboard_arrow_left`, `keyboard_arrow_right`.
- For another icon with a direction add `Modifier.mirrorInRtl()`:

```kotlin
Icon(BaseIcons.Rounded.Directions_bike, contentDescription = null, modifier = Modifier.mirrorInRtl())
```

## Large text

With a font larger than 130% an `IconButton` grows by itself, up to one and a half times its size at 200%. The 130% and the curve are the library's own, after Base's iOS example: 56 up to AX1, about 84 at AX5. An `Icon` keeps its size. Let icons that carry meaning grow with the text:

```kotlin
val size = with(LocalDensity.current) { 16.sp.toDp() }
Row(verticalAlignment = Alignment.CenterVertically) {
    Icon(BaseIcons.RoundedFilled.Star, contentDescription = null, size = size)
    Text("4.9", Modifier.padding(start = 4.dp), style = BaseTheme.typography.labelMedium)
}
```

## Related

[Icon](../components/icon.md), [Button](../components/button.md), [Badge](../components/badge.md), [Alternative text](../accessibility/alternative-text.md), [AI](../patterns/ai.md) for the AI icon
