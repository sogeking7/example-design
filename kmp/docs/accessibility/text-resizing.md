# Text resizing

People choose the size of text on their phone. Every screen must work at every size.

Source: https://base.uber.com/6d2425e9f/p/14427a, https://base.uber.com/6d2425e9f/p/4462ce

Some people want more on the screen and choose smaller text. Many need larger text: tired eyes, age, low vision. At Uber about 14% of
the riders on iOS use a larger size than the default.

Text sizes and styles: [Typography](../foundations/typography.md).

## Rules

- MUST work up to 200% without losing content or functions (WCAG 1.4.4).
- MUST NOT cut off text, and MUST NOT let texts overlap.
- MUST let text wrap onto more lines. MUST NOT end it with "…" instead.
- MUST NOT shrink text to make it fit.
- MUST let the page scroll when the content gets taller. MUST NOT fix the height of anything with text in it. Base only asks
  that nothing is cut off: these two rules are the library's own.
- SHOULD make important icons larger too, above all icon buttons without text. Small icons in rows may keep their size.
- MUST use the styles of `BaseTheme.typography`. They are in sp and follow the setting.

How icons grow in the examples of the site:

| iOS size | Round icon button | Icon in a list row |
|---|---|---|
| Default | 56 | 24 |
| AX2 | about 60 | 24 |
| AX3 | 64 | 24 |
| AX4 | 72 | 24 |
| AX5 | 84 | 24 |

## Where to set it

| | Setting | Sizes |
|---|---|---|
| iOS | Settings > Accessibility > Display & Text Size > Larger Text. Base's page gives the older path, Settings > General > Accessibility > Larger Text | XS, S, M, L (default), XL, XXL, XXXL, then AX1 to AX5 |
| Android | Settings > Accessibility > Font size | Depends on the phone |

Compose reads the setting as `LocalDensity.current.fontScale`. On iOS, Compose Multiplatform 1.11 uses these factors:

| XS | S | M | L | XL | XXL | XXXL | AX1 | AX2 | AX3 | AX4 | AX5 |
|---|---|---|---|---|---|---|---|---|---|---|---|
| 0.8 | 0.85 | 0.9 | 1.0 | 1.1 | 1.2 | 1.3 | 1.4 | 1.5 | 1.6 | 1.7 | 1.8 |

So text in Compose on iOS never grows to 200%.

## In code

| Need | Code |
|---|---|
| Height with text in it | `Modifier.heightIn(min = 48.dp)`, not `height(48.dp)` |
| Two things side by side that may not fit | `FlowRow`, or a `Column` from a certain `fontScale` on |
| Icon that grows with the text | Size in sp: `with(LocalDensity.current) { 24.sp.toDp() }` |
| Long button label | `Button` wraps to a second line by itself above 130%. `maxLines = 2` allows it at every size. The 130% is the library's own: Base gives no size from which to wrap |
| Round icon button | `IconButton`. It grows by itself above 130%. The curve is the library's own, after Base's iOS example above |

```kotlin
// top level
import androidx.compose.ui.graphics.vector.ImageVector

@Composable
fun PriceRow(name: String, price: String) {
    // Side by side at normal size, below each other when the text is large.
    if (LocalDensity.current.fontScale < 1.4f) {
        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(name, Modifier.weight(1f))
            Text(price, style = BaseTheme.typography.labelMedium)
        }
    } else {
        Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
            Text(name)
            Text(price, style = BaseTheme.typography.labelMedium)
        }
    }
}

@Composable
fun GrowingIcon(icon: ImageVector, contentDescription: String?) {
    val size = with(LocalDensity.current) { 24.sp.toDp() }
    Icon(icon, contentDescription, size = size)
}
```

## What library components do

| Text | What happens |
|---|---|
| `Text`, `Heading`, `ListItem`, `Banner` messages, dialog texts, the label of a `SlidingButton` | Wrap and grow |
| Labels of `Button`, `ButtonGroup`, the button of a `Banner` and of a `FileUpload`, the choice in a `Select`, the button of a `MessageCard`, the head of a `Table`, the large title of `NavigationHeader`, the small title of `NavigationHeader`, the title of `FullScreenModal`, the labels of `BottomNavigation` and `SegmentedControl`, the field of a `DatePicker` | 1 line, with "…" when they are too long. Above 130% they get a second line first. Base asks to wrap and not to cut: the limit of 2 lines and the 130% are the library's own |
| Titles of `Sheet` and `Popover` | 2 lines, then "…". `headerMaxLines` of `Sheet` changes it |
| Labels of `Tabs` | 1 line, never cut. The row scrolls sideways |
| `IconButton` | Keeps its size to 130%, then grows with its icon, to one and a half times its size at 200%. The library's own curve |
| `Icon`, `Avatar`, the buttons of a `Stepper` | Do not grow. Pass a larger `size` to an `Icon` where it matters. The letters of an `Avatar` keep their size too, the library's own |
| `CompactPagination` | Grows with the text, 1 line. A word that does not fit is cut |
| `Tag`, the action of a `Snackbar` | 1 line at every size, then cut off. MUST keep them short |
| `Table` | The columns grow with the text and the table scrolls sideways |
| `Pinwheel`, `DurationPicker` | Grow with the text. When the width is not enough, values wrap and the rows grow |
| `Calendar` days | Fixed height. Check them at the largest size |

## Check

Set the largest size on the phone, or wrap the screen in a preview or test:

```kotlin
// top level
@Composable
fun LargeText(scale: Float = 2f, screen: @Composable () -> Unit) {
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density, scale)) { screen() }
}
```

1. Nothing is cut off, nothing overlaps.
2. Every text can be read in full.
3. Everything can be reached by scrolling, also the main button (the library's own check).
4. The smallest size looks right too.
