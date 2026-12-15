# Section heading

The title of a section of the screen, with an optional second line and one action or note at the end. Code: `SectionHeading`
in `io.baseui.components`. Base status: current, v1.0.

Source: https://base.uber.com/6d2425e9f/p/5587b7

## Use it for

- Naming a group of related [list items](list-item.md), [cards](card.md) or [tiles](tile.md) right below it.

## Use something else

| Need | Use |
|---|---|
| The title of the whole screen | [NavigationHeader](navigation-header.md) |
| A title that opens and closes its content | [Accordion](accordion.md) |
| A line between groups that need no title | [Divider](divider.md) |

## Code

```kotlin
SectionHeading("Saved places")

SectionHeading(
    text = "Recent trips",
    description = "Last 30 days",
    trailing = {
        Button(
            text = "See all",
            onClick = { },
            kind = ButtonKind.Secondary,
            size = ButtonSize.Small,
            shape = ButtonShape.Rounded,
        )
    },
)

SectionHeading(
    text = "Filters",
    trailing = { IconButton(BaseIcons.Outlined.Tune, "Edit filters", onClick = { }, size = ButtonSize.Small) },
)

// A note in place of a button: a label, and a paragraph next to the sub heading.
SectionHeading(
    text = "This week",
    description = "Monday to Sunday",
    trailingText = "$214.50",
    trailingDescription = "12 trips",
)

// One of many similar groups: a smaller, lighter heading on one line.
SectionHeading(
    text = "Tuesday, May 12",
    maxLines = 1,
    style = BaseTheme.typography.labelMedium,
    color = BaseTheme.colors.contentSecondary,
)
```

While the content below loads, pass `loading = true` with the parts that will show:

```kotlin
var loaded by remember { mutableStateOf(false) }

SectionHeading(
    text = "This week",
    description = "Monday to Sunday",
    trailingText = "$214.50",
    trailingDescription = "12 trips",
    loading = !loaded,
)
```

## Anatomy

| Part | Required | What goes in |
|---|---|---|
| Heading | yes | `text` |
| Sub heading | no | `description` |
| Trailing content | no | one text button or one icon button (`trailing`), or one label with an optional paragraph (`trailingText`, `trailingDescription`) |

## Rules

- MUST stand above the content it names.
- MUST NOT stand above the navigation header or replace it.
- MUST NOT be tappable itself. Only the button at the end is.
- MUST use a small button (36 high), secondary, fully round. Its touch target is 48 high.
- MUST keep headings of the same level in the same style on one screen.
- MAY use a smaller or lighter text style (`style`, `color`) when there are many similar groups, such as dates in a long history. Then
  all headings of that kind use it.
- SHOULD NOT have more than two lines of trailing text: one label, one paragraph.

## Content

- Heading and sub heading wrap. `maxLines` and `descriptionMaxLines` cut them after a set number of lines.
- Trailing label and paragraph are cut after one line each. They get 30% of the width, or more when the heading leaves it. Keep
  them short: "$214.50", "12 trips".

## Specs

| Space | Value |
|---|---|
| Start and end | 16 |
| Above, heading only | 24 |
| Above, with a sub heading | 16 |
| Below | 8 |
| Between heading and trailing content | 16 |

| Part | Type | Color |
|---|---|---|
| Heading | `headingSmall` | `contentPrimary` |
| Sub heading | `paragraphLarge` | `contentPrimary` |
| Trailing label | `labelLarge` | `contentPrimary` |
| Trailing paragraph | `paragraphMedium` | `contentPrimary` |
| Button | fill `backgroundTertiary` | text or icon `contentPrimary` |

- These are the styles that Base names. Some of its drawings show smaller ones and a gray sub heading: do not measure them.
- A button is centered on the line of the heading, also when there is a sub heading. It does not move the heading or make the row
  higher: it reaches 2 into the space above and below.
- A trailing label sits on the bottom line of the heading. A trailing paragraph starts at the top of the sub heading.
- Width: from edge to edge on phones. On wide screens as wide as the content below it.

## States

| State | Look |
|---|---|
| Loading, `loading = true` | [placeholder](placeholder.md) for each text and for the button |
| Pressed | overlay on the button only |
| Focused | outline 3 `borderAccent` around the button |
| Disabled | text and icon `contentStateDisabled`, button fill `backgroundStateDisabled` |

Loading follows Figma's List heading, State=Loading. Each block has corners of 8, the smallest step (Figma: 4), is as high as the font of its text, and
sits in the middle of its line:

| Part | Placeholder |
|---|---|
| Heading | 152 wide, 24 high with `headingSmall` |
| Sub heading | 216 x 18 |
| Trailing label | 64 x 18, its bottom level with the heading block |
| Trailing paragraph | 44 x 16, its bottom level with the sub heading block |
| Button | a round block of the size of the button, in its place (the library's own: Figma has no loading heading with a button, the website's picture shows a round block) |

- The spaces stay those of the specs above: the website's picture of a loading heading starts 16 above a sub heading, while
  Figma's starts 24 above it.
- Screen readers hear a heading that says "Loading". The button is hidden from them and takes no taps.

## Accessibility

- It has the "Heading" trait, so people can jump from section to section.
- Heading and sub heading are one element: "Recent trips, Last 30 days, Heading". In the library it includes the trailing label and
  paragraph.
- The button is a separate element: "See all, Button". Give an icon button a name that says what it does.
