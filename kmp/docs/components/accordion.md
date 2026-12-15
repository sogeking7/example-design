# Accordion

A row that opens and closes its own content, usually in a stack of such rows. Code: `Accordion`, `AccordionGroup` in
`io.baseui.components`. Base status: current, v1.0.

Source: https://base.uber.com/6d2425e9f/p/83c5d1

## Use it for

- Questions and answers, product details, groups of settings.
- Long forms or steps, where people work on one part at a time.
- Extra content that makes a page long but that few people need at once.

## Use something else

| Need | Use |
|---|---|
| Content everybody must see, such as an error that blocks the way forward | show it on the screen, or a [Banner](banner.md) |
| Most people would open most of the panels | show all content under [section headings](section-heading.md) |
| Levels inside levels, or navigation through a hierarchy | [TreeView](tree-view.md) |
| The rest of one text that was cut | a "Read more" [Link](link.md) that continues the text |
| A row that opens another screen | [ListItem](list-item.md). It gets a chevron only when it opens a list of sub-options |

## Code

One open panel at a time, for steps and small screens:

```kotlin
val questions = listOf(
    "When will I be charged?" to "We charge your card after the ride ends.",
    "Can I change the pickup?" to "Yes, until the driver is two minutes away.",
)
var open by remember { mutableStateOf<String?>(null) }

Column(Modifier.verticalScroll(rememberScrollState())) {
    questions.forEach { (question, answer) ->
        Accordion(
            title = question,
            expanded = open == question,
            onExpandedChange = { open = if (it) question else null },
        ) {
            Text(answer, style = BaseTheme.typography.paragraphMedium, color = BaseTheme.colors.contentPrimary)
        }
    }
}
```

Related panels in one outlined box, with artwork, trailing text and list rows inside. The panels do not close each other:

```kotlin
var bags by remember { mutableStateOf(false) }
var seats by remember { mutableStateOf(false) }

AccordionGroup(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
    Accordion(
        title = "Baggage",
        expanded = bags,
        onExpandedChange = { bags = it },
        description = "2 bags included",
        leading = { Icon(BaseIcons.Outlined.Luggage, contentDescription = null) },
        trailing = { ListItemTrailingText("$0") },
        contentPadding = PaddingValues(0.dp), // list items bring their own
    ) {
        ListItem("Cabin bag", description = "Up to 8 kg", divider = true)
        ListItem("Suitcase", description = "Up to 23 kg")
    }
    Accordion(title = "Seats", expanded = seats, onExpandedChange = { seats = it }) {
        Text("Choose a seat at check-in, for free.")
    }
}
```

- Pass each item as its own child, as above: the items then appear one after the other.
- `inset = true` gives a single panel its own outlined box. Add the margins yourself: 16 at the sides, 8 above and below.
- In an `AccordionGroup` the group draws the box and the lines. Put only `Accordion`s directly into it, without `inset`.
- `size = ListItemSize.Compact` gives the compact size, `enabled = false` a panel that does not react.
- In a disabled panel, icons, text and avatars turn gray by themselves. Give other pictures `Modifier.dimWhenDisabled()` from
  `io.baseui.foundation`.

## Anatomy

| Part | Required | What goes in |
|---|---|---|
| Label | yes | `title` |
| Chevron | yes | drawn by the component |
| Divider | yes | `divider`, on by default. Not drawn for inset panels |
| Content | yes | list rows, text, inputs, charts or cards |
| Artwork | no | `leading` |
| Paragraph, support paragraph | no | `description`, `supporting` |
| Trailing label and paragraph | no | `trailing`, before the chevron: a `ListItemTrailingText` or a badge |

## Variants

| Variant | Use it for | Watch out |
|---|---|---|
| One open at a time | steps, forms, small screens | people cannot compare two panels |
| Several open | questions and answers, pages with much content, comparing | gets long on a phone |
| Full width | the default | |
| Inset: an outlined box with margins | when the group needs a clear boundary | `AccordionGroup` for related panels, `inset` for a single one |

## Rules

- MUST start with all panels closed. One open panel, the first one, is possible if its content matters to most people.
  MUST NOT start with all panels open: show the content without an accordion instead.
- MUST NOT hide essential information or blocking errors in a panel.
- MUST stay one level deep. No accordion inside an accordion.
- MUST open below the title, never above it.
- MUST react to a tap anywhere on the header, not only on the chevron.
- MUST show the chevron at the end of the row in every panel: down when closed, up when open. MUST NOT use plus and minus,
  a chevron to the side (it means "opens a screen"), or a chevron at the start (it belongs to the tree view).
- MUST let the whole page scroll. A panel MUST NOT scroll on its own, and nothing in it scrolls sideways.
- SHOULD put related inset panels into one `AccordionGroup`. Separate boxes are only for separate topics.

## Content

- The title is short and still says what is inside. People decide by the title alone.

## Specs

| | Standard | Compact |
|---|---|---|
| Minimum height of the header | 64 | 48 |
| Padding above and below the text | 16 | 12 |
| Space between text lines, also in the trailing text | 2 | 0 |
| Artwork | small, medium, large, custom | small and medium |

| Horizontal layout | Value |
|---|---|
| Text without artwork | starts at 16 |
| Artwork up to 36 | centered in a column of 64 |
| Artwork wider than 36 | 16 on both sides, less if the picture has empty space of its own |
| Chevron | 24, centered in a column of 64, in line with the action of the header above |
| Trailing text | 16 after the label, ends where the column of the chevron starts |
| Support paragraph | has the full width to the chevron, also below the trailing text |
| Content, text | 16 from both edges, 16 below, nothing above: it starts right below the header, as in Base's picture. This is the default `contentPadding` |
| Content, list rows | full width, with dividers that reach the edge: `contentPadding = PaddingValues(0.dp)` |

| Part | Type | Color |
|---|---|---|
| Label, trailing label | `labelMedium` | `contentPrimary` |
| Paragraphs | `paragraphSmall` | `contentSecondary` |
| Chevron | | `contentTertiary` |
| Divider | 1 high, edge to edge, below the panel | `borderOpaque` |

Inset: 16 from the screen edges, 8 above and below, corner radius 16 and 24 while open, as Base's Corner radius 2.0 page gives them (the corners move with the panel), outline 2 in `borderOpaque` drawn inside. Dividers
between the panels of a group run from edge to edge inside the box. The last panel has none.

Width: on phones the full screen. From 600: 8 grid columns. From 1136: 6, 12 or as many as the content needs.

## States

| State | Look |
|---|---|
| Closed | chevron down |
| Open | chevron up, divider below the content |
| Pressed | 8% black over the header only: the system's ripple on Android, a highlight on iOS |
| Focused | outline 3 `borderAccent`, rounded when inset. In an `AccordionGroup` every panel gets corners of 16, the library's own: Base draws no focused panel in a group, and its middle panels have square corners |
| Disabled | text and chevron `contentStateDisabled`, images at 40% opacity, outline stays `borderOpaque` |
| Loading | [placeholder](placeholder.md) for image, text and chevron |

Web only: hover is 4% black. Enter or Space toggles, Tab moves into the open content.

## Behavior

- Opening and closing take 350 ms with Telegram's curve `cubic-bezier(0.23, 1, 0.32, 1)`, as its list rows come and go.
  The chevron turns in 340 ms on the same curve, as Telegram's collapse arrow. Base gives 500 ms: the owner's decision of
  2026-12-13 replaces it, see [The feel of Telegram](../foundations/motion.md#the-feel-of-telegram).
- The chevron turns 180 degrees counter-clockwise when opening, clockwise when closing.
- While opening, the items fade in together over the 350 ms. When closing, the items are just covered.
- All this is built in. Do not add your own animation. When people ask the system for less motion, the panel only fades.

## Accessibility

- The header is one element: "Baggage, 2 bags included, Button, Collapsed, double-tap to expand".
- After a tap the focus stays on the header and the new state is read: "Expanded" or "Collapsed". On iOS the words come from
  `BaseStrings`: translate them once in `BaseTheme(strings = ...)`.
- The items inside are separate elements, read after the header. Closed content is not reachable.
- Do not write "open" or "show" into the title. The state is already read.
