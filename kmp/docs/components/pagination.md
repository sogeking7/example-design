# Pagination

Shows how many pages a long result has, where you are, and lets you move between them. Code: `Pagination` (numbers),
`CompactPagination` (list to pick from, Base calls it overflow pagination) in `io.baseui.components`. Base status: current,
v1.0.

Source: https://base.uber.com/6d2425e9f/p/60dee2. The medium and large sizes come from the frame "Pagination" of the
[Figma file](../coverage.md#figma-file): the site shows only the small one.

## Use it for

- Results that are too many for one page: tables, search results, directories. The page loads faster and is easier to read.
- Text-heavy content, where people need to know how much there is and where they are.

## Use something else

On phones, pagination is the exception. Infinite scrolling and "load more" are more common there.

| | Pagination | Infinite scrolling | Load more |
|---|---|---|---|
| Behavior | shows the exact position and the amount of data | loads while scrolling, as if everything were already there | a button at the end of the list loads the next part |
| Use for | search results, text | discovery, browsing, pictures | discovery, browsing, pictures |
| Common on | web | phones and tablets | phones and tablets |

| Need | Use |
|---|---|
| Infinite scrolling | `LazyColumn` with a [Spinner](progress-circle.md) as last item |
| Load more | secondary [Button](button.md) "Load more" after the list, with `loading` |
| Slides, cards or photos, one at a time | [PageControl](page-control.md) |
| Switch between groups with names | [Tabs](tabs.md) |

Base names infinite scrolling and "load more" but does not say how to build them: the first two rows are the library's own
advice.

## Code

```kotlin
// Up to 9 pages with numbers, else the compact form.
import androidx.compose.runtime.saveable.rememberSaveable

var page by rememberSaveable { mutableStateOf(1) }
val pageCount = 12

LazyColumn {
    items(10) { ListItem(text = "Result ${(page - 1) * 10 + it + 1}") }
    item {
        val place = Modifier.padding(vertical = 16.dp)
        if (pageCount <= 9) {
            Pagination(page, pageCount, onPageChange = { page = it }, modifier = place)
        } else {
            CompactPagination(page, pageCount, onPageChange = { page = it }, modifier = place)
        }
    }
}
```

- `page` starts at 1. After a change, load the page and scroll the list to its top.
- Both forms fill the width and center themselves.
- `loading = true` shows placeholders while the number of pages is not known yet. `enabled = false` grays the whole control
  out.
- `size` makes both forms larger: `PaginationSize.Small` is the default and the size of the site, `Medium` and `Large` are
  as high as a button of that size.
- All words come from `BaseStrings`: "Prev", "Next", "of 12", "Page 3", "Previous page", "Next page". Translate them once in
  `BaseTheme(strings = ...)`, or pass `previousText`, `nextText`, `ofText`, `pageLabel`, `previousLabel` and `nextLabel`.

A larger pagination, for example under a table on a tablet:

```kotlin
var page by remember { mutableStateOf(1) }

Pagination(page, pageCount = 7, onPageChange = { page = it }, size = PaginationSize.Medium)
CompactPagination(page, pageCount = 40, onPageChange = { page = it }, size = PaginationSize.Medium)
```

## Variants

| | Numbered: `Pagination` | Overflow: `CompactPagination` |
|---|---|---|
| Parts | previous chevron, page numbers, next chevron | "Prev", select with the current page, total number, "Next" |
| Number of pages | up to 9 | 10 and more |
| Typical use | search results | data tables |

- The width sets how many cells the numbered form shows between its chevrons, as Base gives: as many cells of 48 as fit, up
  to 9. That is 5 on a phone, 7 from 432 and 9 from 528; skipping 6 and 8 is the library's own. With more pages than cells
  it shows the first, the last and the pages around the current one, with "…" for the gaps: 1 … 5 … 9. The gaps are the
  library's own: Base shows none.
- "Prev" and "Next" are optional by the site, the current page and the total are required. The library always shows all.
- Sizes: `Small` (the default), `Medium` and `Large`, see Specs. The numbered form counts its cells with the width of the size:
  56 for `Large`.
- The Figma file has a "Selected index" of None only for the overflow form, whose select already shows the page. Every numbered
  pagination in it has a current page, so the library has no numbered pagination without one.
- Web only: a second select for the number of rows per page.

## Rules

- MUST sit at the end of the page, after the content. MUST NOT sit above it.
- MUST show the current page and the total number of pages. Arrows alone are not enough.
- MUST NOT offer "previous" on the first page or "next" on the last one. The library hides them there and keeps their space, so
  that nothing moves.
- MUST span the full width of the screen: do not put it into a narrow box.
- MUST use `CompactPagination` from 10 pages on.

## Specs

| Numbered | Value |
|---|---|
| Cell of a number or chevron | 48 x 48. Narrower when the width is below 336 |
| Square of the current page | 36 x 36, radius 8, `backgroundInversePrimary` |
| Number | `labelSmall`, `contentPrimary`, on the current page `contentInversePrimary` |
| Chevrons | 16, `contentPrimary` |

| Overflow | Value |
|---|---|
| "‹ Prev", "Next ›" | text buttons, target 80 x 48, 12 at the sides, `labelSmall`, `contentPrimary`, chevron 16 |
| Select | 36 high, about 72 wide, radius 12, `backgroundTertiary`, `labelSmall` |
| List of pages | as wide as the select, right below it without a gap, as in the picture of the site, corners 16. It scrolls when long, as in that picture. Library: up to 280 high, and it opens with the page before the current one at the top. Options in `paragraphSmall`, 48 high: those on the site, 36, are too small to touch |
| Total, such as "of 77" | `labelSmall`, `contentPrimary` |
| Spacing | 12 before the select, 8 between select and total, 12 after the total |

These are the values of `Small`. The larger sizes, from the Figma file; colors, radius 8 of the squares and the spacing stay:

| Part | Medium | Large |
|---|---|---|
| Cell of a number or chevron | 48 x 48 | 56 x 56 |
| Square of the current page | 48 x 48, the whole cell | 56 x 56, the whole cell |
| Number, total, "Prev" and "Next" | `labelMedium` | `labelLarge` |
| Chevrons, arrow of the select | 20 | 24 |
| "‹ Prev", "Next ›" | 48 high, 16 at the sides, at least 72 wide, fully round | 56 high, 20 at the sides, at least 80 wide, radius 12 |
| Select | 48 high, page in `paragraphMedium` | 56 high, page in `paragraphLarge` |
| Options of the list | 48 high, `paragraphMedium` | 56 high, `paragraphLarge` |

- Figma rounds the steps of the medium size fully and those of the large size by 8; the library follows it.
- Figma's select has its arrow 8 after the page and 24 before the end; the library keeps 16 and 16 of the small size, which gives
  the same width. Figma writes the page in `contentTertiary`; the library keeps `contentPrimary`, as the site asks for content.
- The options of the list in the larger sizes are those of a [Select](select.md) of that size, the library's own.
- When the row is short of room, as with `Large` on a phone, the space at the sides of the steps shrinks to 12 before their words
  shorten. That is the library's own.

## States

| State | Numbered | Overflow |
|---|---|---|
| Pressed | `backgroundTertiary` with black 8% on the 36 square | select: `backgroundTertiary` with black 8% |
| Select open | | 3 outline, `borderSelected`. The current page in the list is filled gray, EBEBEB (black 8% on the list), as in the picture of the site. As in a [Select](select.md) |
| Disabled | numbers `contentStateDisabled`, current page `backgroundStateDisabled` | text `contentStateDisabled`, select `backgroundStateDisabled` |
| First load | the chevron to the previous page, then [placeholders](placeholder.md) as large as the squares, 36 in `Small`, in the place of the numbers | a placeholder in the place of each part, as large as the part: "Prev" and the select 36 high in `Small`, the total with square corners. "Next" keeps its word on its placeholder, without the chevron, as in the picture of the site |

- Hover (tablet with a mouse): as pressed, with 4%.
- The picked page in the open list: Base's pagination picture fills it gray. The outline on the Menu page is for menus, and
  the Figma file shows no open list of pages, so the picture decides.
- `enabled` and `loading` set the last two states for the whole control.

## Behavior

- Chevrons or "Prev" and "Next" move by one page. A number or an entry of the select jumps to that page.
- Right to left: the whole row and the chevrons are mirrored.

## Accessibility

- Base gives no screen reader text. The library reads each number and the select as "Page 3", the current number as selected,
  and the arrows as "Previous page" and "Next page". The gaps are silent.
