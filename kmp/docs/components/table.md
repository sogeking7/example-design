# Table

Rows and columns of values that people compare, scan and sort. Code: `Table`, `TableColumn`, `TableText` in
`io.baseui.components`. Base status: current, v1.0.

Sources: https://base.uber.com/6d2425e9f/p/24d2e9, https://base.uber.com/6d2425e9f/p/901301

## Use it for

- A small number of rows with several values each, where people compare values across rows.
- Larger results with [Pagination](pagination.md) below the table.
- Read-only values, sorting, and picking rows.

Base describes two components. "Table" is the simple one, and the one in this library. "Data table" is made for large sets
that people analyze with search, filters and batch actions. Not in the library: Data table. See
[Large sets of data](#large-sets-of-data).

## Use something else

| Need | Use |
|---|---|
| One or two values per row | [ListItem](list-item.md): easier to read on a phone |
| Rows that people open, such as trips or orders | [ListItem](list-item.md) |
| Show a trend, a share or a comparison at a glance | [a chart](charts.md) |
| Nested rows | [TreeView](tree-view.md) |

## Code

```kotlin
// Sortable table. The app keeps the sort state and sorts the rows.
// top level
data class Payout(val day: String, val trips: Int, val cents: Int)

@Composable
fun PayoutTable(payouts: List<Payout>) {
    var column by remember { mutableStateOf<Int?>(null) }
    var direction by remember { mutableStateOf(SortDirection.Descending) }

    val ascending = when (column) {
        1 -> payouts.sortedBy { it.trips }
        2 -> payouts.sortedBy { it.cents }
        else -> payouts
    }
    val rows = if (column != null && direction == SortDirection.Descending) ascending.reversed() else ascending

    Table(
        columns = listOf(
            TableColumn("Day", weight = 2f) { TableText(it.day) },
            TableColumn("Trips", alignment = Alignment.End, sortable = true) { TableText("${it.trips}", numeric = true) },
            TableColumn("Earned", minWidth = 112.dp, alignment = Alignment.End, sortable = true) {
                TableText("$${it.cents / 100}.${(it.cents % 100).toString().padStart(2, '0')}", numeric = true)
            },
        ),
        rows = rows,
        sortedColumn = column,
        sortDirection = direction,
        onSort = { tapped ->
            when {
                tapped != column -> { column = tapped; direction = SortDirection.Descending }
                direction == SortDirection.Descending -> direction = SortDirection.Ascending
                else -> column = null // third tap: back to the original order
            }
        },
    )
}
```

```kotlin
// Pick rows. The whole row is the touch target, the checkbox in it is only a drawing. The one in the header picks all rows.
import androidx.compose.ui.state.ToggleableState

val drivers = listOf("Amina" to "4.9", "Jonas" to "4.8", "Mei" to "5.0")
var picked by remember { mutableStateOf(setOf<String>()) }

Table(
    columns = listOf(
        TableColumn(
            title = "",
            minWidth = 56.dp,
            weight = 0f,
            header = {
                TriStateCheckbox(
                    state = when (picked.size) {
                        0 -> ToggleableState.Off
                        drivers.size -> ToggleableState.On
                        else -> ToggleableState.Indeterminate
                    },
                    onClick = { picked = if (picked.size == drivers.size) emptySet() else drivers.map { it.first }.toSet() },
                    modifier = Modifier.semantics { contentDescription = "All drivers" },
                )
            },
        ) { row -> Checkbox(checked = row.first in picked, onCheckedChange = null) },
        TableColumn("Driver", weight = 2f) { TableText(it.first) },
        TableColumn("Rating", alignment = Alignment.End) { TableText(it.second, numeric = true) },
    ),
    rows = drivers,
    onRowClick = { row -> picked = if (row.first in picked) picked - row.first else picked + row.first },
)
```

- The table takes the width that it gets. When the columns need more than that (`minWidth` times the font size people set), it scrolls sideways.
- `weight` shares the free width between the columns.
- Base sizes each column by its content. The library does not: a column gets `minWidth` (96 by default) times the font size, plus
  its share of the free width, whatever its content. Set `minWidth` so that the content fits.
- `header` of a column takes the place of its title: a checkbox for all rows, or an icon with a description.
- All rows are laid out at once. Split long results into pages.
- `onRowClick` makes rows touch targets. Do not put other buttons into such rows.

## Variants

| Parameter | Options | When |
|---|---|---|
| `size` | `XSmall`, `Small` (default, the library's own: Base draws its other examples in `Medium`), `Medium` | `Medium` for reading, smaller sizes for many columns (the library's own rule) |
| `density` | `Compact`, `Standard` (default), `Spacious` | `Compact` to show more rows. `Spacious` for rows that people tap (the library's own rule) |
| `dividers` | `Rows` (default), `Columns`, `All`, `None` | Lines in the direction in which people read and compare (the library's own rule) |
| `zebra` | off, on | Wide tables: the gray rows guide the eye along a row |
| `flush` | off, on | The first and last column lose their outer padding. The text then lines up with the text above the table |
| `showHeader` | on, off | Off only when the values explain themselves (the library's own rule) |
| `verticalAlignment` | `Alignment.CenterVertically` (default), `Top`, `Bottom` | Where cells sit in a row that another cell makes taller. `Top` when cells hold several lines of text (the library's own rule) |
| `alignment` of a `TableColumn` | `Alignment.Start` (default), `CenterHorizontally`, `End` | See the rules below |

## Rules

- MUST align numbers, money, percent and times to the end, in the mono font: `alignment = Alignment.End` with
  `TableText(numeric = true)`. Digits then stand below each other.
- MUST align text and categories to the start.
- MUST give the header of a column the same alignment as its cells. `alignment` sets both.
- MUST NOT use a table for a small set of simple rows. Use list items.
- SHOULD set `sortable` only for columns where an order makes sense, and not for free text.
- SHOULD show a change with an arrow and a number, not with color alone.
- Cells MAY wrap or cut long text. Choose one way per column. With `TableText` the text wraps.

Alignment by type of data:

| Data | Horizontal | Font | Note |
|---|---|---|---|
| Text, names | start | normal | search finds it, sorting is rarely useful |
| Category, status | start | normal | |
| Ordered category, such as low, medium, high | start | normal | sort by rank, not by alphabet |
| Number | end | mono | |
| Date and time | end | mono | |
| Money in accounting | end | mono | negative values in parentheses and in `contentNegative` |
| Yes or no | one value at the end, the other at the start | normal | the two values are then told apart by position |

## Content

Keep column titles short. The header has one line, or two with text above 130%, and is cut when the column is too narrow.
Base allows cutting, and its Text resizing page asks to wrap: the limit of 2 lines and the 130% are the library's own.

## Specs

| Part | `XSmall` | `Small` | `Medium` |
|---|---|---|---|
| Header text | `labelXSmall` | `labelSmall` | `labelMedium` |
| Cell text | `paragraphXSmall` | `paragraphSmall` | `paragraphMedium` |
| Numbers | `monoParagraphXSmall` | `monoParagraphSmall` | `monoParagraphMedium` |
| Header height, compact / standard / spacious | 40 / 48 / 64 | 40 / 48 / 64 | 44 / 52 / 68 |

| Part | Value |
|---|---|
| Cell padding, all sides | compact 12, standard 16, spacious 24 |
| Text | `contentPrimary` |
| Header and cells | `backgroundPrimary` |
| Zebra rows | `backgroundSecondary` on the 1st, 3rd, 5th row below the header, the others `backgroundPrimary` |
| Lines | 1 wide, `backgroundTertiary`. It is one step darker than `borderOpaque`, so that it stays visible on zebra rows |

| `dividers` | Lines |
|---|---|
| `Rows` | below the header and below every row, also the last one |
| `Columns` | between the columns, below the header, and around the table |
| `All` | all of the above |
| `None` | none |

### Content of cells

Base has ready cells for common content. `cell` takes any composable, so build them with these sizes
(`XSmall` / `Small` / `Medium`):

| Cell | Sizes |
|---|---|
| Sort arrow or icon in the header | 12 / 14 / 16, gap to the text 6 / 8 / 8. The library draws the sort arrow |
| Icon with text | icon 12 / 16 / 20, gap 2 / 4 / 4 |
| Two lines of text | label style over paragraph style in `contentSecondary`, 2 / 4 / 4 between them |
| Picture beside text | small 12 / 14 / 16, medium 16 / 18 / 20, large 32 / 34 / 36, photo 36 / 40 / 48. Gap 12 / 14 / 16 |
| Avatar with text | 36 / 48 / 64 (`AvatarSize.Small`, `Medium`, `Large`), gap 12 / 14 / 16 |
| List of lines with icons | icon 12 / 14 / 16, gap 4 to 6, 10 between the lines |
| Number with change | number in mono, 8, arrow 10 / 12 / 14, 2, percent in label style. Up `contentPositive`, down `contentNegative` |
| Row that opens | chevron 12 / 16 / 20, gap 6 / 8 / 8 |
| Badge | 20 / 20 / 24 high |
| Checkbox, radio | 12 / 16 / 20. `Checkbox` and `Radio` of the library are always 24 |
| Tag | not in `XSmall` / 24 / 32 high, 8 between tags |
| Button | not in `XSmall` / 36 / 48 high with a touch target of 48, 8 between buttons |
| Text field | not in `XSmall` / 36 / 48 high |

```kotlin
// A number with its change since last week.
@Composable
fun Change(value: String, percent: Int) {
    val color = if (percent < 0) BaseTheme.colors.contentNegative else BaseTheme.colors.contentPositive
    val arrow = if (percent < 0) MaterialSymbols.Rounded.Arrow_downward else MaterialSymbols.Rounded.Arrow_upward
    Row(
        modifier = Modifier.semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TableText(value, numeric = true)
        Spacer(Modifier.width(8.dp))
        Icon(arrow, contentDescription = if (percent < 0) "down" else "up", size = 12.dp, tint = color)
        Spacer(Modifier.width(2.dp))
        Text("${if (percent < 0) -percent else percent}%", color = color, style = BaseTheme.typography.labelSmall)
    }
}

Table(
    columns = listOf(
        TableColumn("City", weight = 2f) { TableText(it.first) },
        TableColumn("Trips", minWidth = 144.dp, alignment = Alignment.End) { Change(it.second, it.third) },
    ),
    rows = listOf(Triple("Lisbon", "1,204", 8), Triple("Porto", "610", -3)),
)
```

## Behavior

- Sorting, three taps on the same header: 1st descending (arrow down), 2nd ascending (arrow up), 3rd back to the original
  order. A tap on another column starts there with descending. The library only reports the tap, see the first sample.
- The arrow shows only on the sorted column. It is `contentPrimary`.
- Right to left: the order of the columns and the alignment are mirrored. The library's own: Base gives no rule for tables.

## Large sets of data

Base's Data table is dense: rows of 36, text of 12, and actions on hover. It is a tool for wide screens. When a tablet needs
it, build it with these rules:

- Use it only for large sets that people analyze, sort, filter and edit in groups. Small sets are list items.
- Rows are 36 high, padding 12, text 12 (`paragraphXSmall`). Zebra rows, lines between the columns, the first column in label
  weight.
- The header stays in place while the rows scroll up. The first column stays in place while the rows scroll sideways.
- Not in the library: fixed header, fixed column, loading rows while scrolling.

| Part | Rules |
|---|---|
| Search | Small [SearchField](text-field.md) above the table, at the start. Searches the text columns, not the numbers. The found part of the text is bold |
| Filter | Small pill button "Add filter" above the table, after the search. Opens a [Menu](menu.md) or [Sheet](sheet.md) with the columns, then the filter of that column. "Apply" adds a [Tag](tag.md) such as "Status: paid" with an x. Tags wrap to more lines |
| Filter of a category or yes/no | Checkboxes with search, "Select all" and "Clear" |
| Filter of a number | [RangeSlider](slider.md) with two fields for the limits, or one value |
| Filter of a date or time | Range with start and end, or groups such as weekday or month |
| Exclude | A [Switch](switch.md) in each filter. It keeps the rows that do not match |
| Batch actions | First column with checkboxes. One in the header picks all visible rows, or none. It is indeterminate when only some are picked. See the second sample |
| Action bar | While rows are picked, it takes the place of search and filter: buttons with icon or text, such as "Download" or "Share" |

Web only: a hover marks the row and the column and shows the sort arrow in gray. Row actions appear on hover.

## Accessibility

Base gives no screen reader text for tables. This is how the library behaves:

- Column titles are headings. A sortable one is also a button. The sorted one says "Sorted ascending" or "Sorted descending":
  translate both once in `BaseTheme(strings = ...)`.
- A row with `onRowClick` is one button: its cells are read together. Other cells are read one after another. The title of the
  column is not repeated, so make each cell understandable on its own: "12 trips", not "12".
- A checkbox without `onCheckedChange` adds its state to the row: "Checked, Amina, 4.9".
- An icon or control in `header` needs a name of its own, as in the second sample.
- Icons and arrows that carry meaning need a `contentDescription`. Decorative ones get `null`.
- Columns grow with the font size, so that words and amounts stay whole. The table then scrolls sideways.
