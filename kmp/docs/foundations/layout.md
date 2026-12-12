# Layout

The spacing scale, the screen margins and the column grid that every screen uses. Code: `BaseSizing`, `BaseBreakpoints` and `BaseGrid` in `io.baseui.theme`. Base status: current, v1.0.

Source: https://base.uber.com/6d2425e9f/p/598458, https://base.uber.com/6d2425e9f/p/785d5f

## Code

A normal phone screen needs only the margin of 16 and the scale:

```kotlin
Column(
    modifier = Modifier.padding(horizontal = BaseSizing.scale600),
    verticalArrangement = Arrangement.spacedBy(BaseSizing.scale800),
) {
    Heading("Your trips")
    Text("Trips from the last 30 days.")
}
```

A layout that changes with the width of its container:

```kotlin
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid

val restaurants = listOf("Pasta House", "Green Bowl", "Noodle Bar")

BoxWithConstraints {
    val grid = BaseBreakpoints.forWidth(maxWidth)
    LazyVerticalGrid(
        columns = GridCells.Fixed(grid.columns),
        contentPadding = PaddingValues(horizontal = grid.margin),
        horizontalArrangement = Arrangement.spacedBy(grid.gutter),
        verticalArrangement = Arrangement.spacedBy(BaseSizing.scale600),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) { Heading("Near you") }
        // Each card takes 4 columns: one card per row on a phone, two from 600, three from 1136.
        items(restaurants.size, span = { GridItemSpan(minOf(4, maxLineSpan)) }) { index ->
            Card { CardHeader(restaurants[index]) }
        }
    }
}
```

## Spacing scale

All sizes and spaces are steps of 4. The scale starts at 4 and follows a modular scale with ratio 1.125.

| Value | Token | Core size | Value | Token | Core size |
|---|---|---|---|---|---|
| 4 | `scale100` | | 32 | `scale900` | |
| 8 | `scale300` | | 36 | `scale950` | yes |
| 12 | `scale500` | | 40 | `scale1000` | |
| 16 | `scale600` | yes | 48 | `scale1200` | yes |
| 20 | `scale700` | | 56 | `scale1400` | |
| 24 | `scale800` | yes | 64 | `scale1600` | yes |
| 28 | `scale850` | | 96 | `scale2400` | |
| | | | 128 | `scale3200` | |

- The five core sizes 16, 24, 36, 48 and 64 cover about 90% of all layouts.
- `BaseSizing` also has steps from Base Web that are not in the scale of the site: `scale0` 2, `scale200` 6, `scale400` 10, `scale550` 14, `scale650` 18, `scale750` 22 and `scale4800` 192. They are for the inside of components. Do not use them to space a screen.

## Phone screens

Both platforms use the same grid. Only the bars differ.

| Part | iOS | Android |
|---|---|---|
| Status bar height | depends on the device | depends on the device |
| Navigation header height | 44 | 48 |
| Left and right margin | 16 | 16 |
| Artwork column | 64 wide | 64 wide |
| Header title | centered | starts at 64 |

- The artwork column starts at the edge of the screen. Center the artwork in it. This way icons of 16, 24 and 36 line up with each other and with the back icon of the header.
- Text next to artwork starts at 64. Text without artwork and headings start at 16.
- A divider between rows starts where the text starts.
- `NavigationHeader`, `ListItem` and `Accordion` already follow this column.

## Grid

A grid has columns that stretch, gutters of a fixed width between them, and fixed margins at both sides.

| Grid | Container width | Columns | Gutter | Margin |
|---|---|---|---|---|
| `BaseBreakpoints.default` | 0 to 319 | 1 | none | 16 |
| `BaseBreakpoints.small` | 320 to 599 | 4 | 16 | 16 |
| `BaseBreakpoints.medium` | 600 to 1135 | 8 | 36 | 36 |
| `BaseBreakpoints.large` | 1136 and up | 12 | 36 | 64 |

The compact grid is for screens full of data. It differs only on wide containers:

| Grid | Container width | Columns | Gutter | Margin |
|---|---|---|---|---|
| `BaseBreakpoints.compactMedium` | 600 to 1135 | 8 | 16 | 24 |
| `BaseBreakpoints.compactLarge` | 1136 and up | 12 | 16 | 24 |

`BaseBreakpoints.forWidth(maxWidth)` picks the standard grid for a width, `BaseBreakpoints.forWidth(maxWidth, compact = true)` the compact one.

Not in the library: a grid component with span, skip and hide. Use the numbers with `LazyVerticalGrid` or `Row`.

## Rules

- MUST use steps of the scale for sizes, spaces and positions.
- MUST keep a margin of 16 at both sides of a phone screen.
- MUST choose the grid by the width of the **container**, not of the screen or the device, and choose again when the container changes size.
- MUST align content to columns. MUST NOT align content to gutters: they only hold space.
- MUST keep tags, pill buttons and other items with a width of their own at that width. MUST NOT stretch them to fill columns.
- MUST stay usable from 320 wide and 256 high without scrolling in both directions, and lose no information or function (WCAG 1.4.10).
- SHOULD use the standard grid. Use the compact one only for dense data.
- SHOULD use one of the five core sizes first.
- MUST NOT show every asset in every size. An avatar of 16, for example, is too small to read.

## Behavior

| Case | What happens |
|---|---|
| A cell does not fit in the row | It wraps to the next row |
| A cell spans more columns than the grid has | It shrinks to the number of columns |
| A cell spans 0 columns | It is hidden and takes no space, and the next cells move up. Use it to hide a side navigation on small widths |
| A cell skips columns | It starts that many columns later |
| The container passes a breakpoint | The whole grid changes: columns, gutter, margin, and the span, skip and hide of each cell |
| Fluid grid (the default) | Takes the full width of the container |
| Fixed grid | Has a set width, centered or at the start or end of the container |
| Hybrid | Fluid and fixed parts on one screen |

### Content next to a part of fixed width

Place a side navigation at its own width, then the gutter of the parent grid, then let the content fill the space up to the last column.

### Grid inside a grid

- Choose the inner grid by the width of its own container.
- Leave out its margins, so that its content lines up with the outer grid.
- Example: in a screen of 1136 the grid is Large. The content area next to a side navigation is 820, so it uses Medium without margins. When the screen shrinks to 906, the outer grid becomes Medium. At 760 the content area is 500 wide and uses Small without margins.

### Odd number of items on an even grid

Three cards on 4 columns: leave the columns, divide the width equally and keep the gutter as the space between the cards.

```kotlin
Row(horizontalArrangement = Arrangement.spacedBy(BaseBreakpoints.small.gutter)) {
    listOf("Ride", "Reserve", "Rent").forEach { service ->
        Card(Modifier.weight(1f)) { CardBody { Text(service) } }
    }
}
```

## Related

- [Typography](typography.md): line heights sit on the same steps of 4.
- [Navigation header](../components/navigation-header.md), [List item](../components/list-item.md), [Side navigation](../components/side-navigation.md)
- [Text resizing](../accessibility/text-resizing.md)
