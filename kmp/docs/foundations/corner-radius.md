# Corner radius

How round the corners of surfaces are. Code: `BaseRadius` in `io.baseui.theme`. Base status: future, v2.0. The owner chose
it over 1.0 on 2026-12-15.

Source: https://base.uber.com/6d2425e9f/p/4420d2 (2.0, used here), https://base.uber.com/6d2425e9f/p/652959 (1.0, replaced)

## Code

```kotlin
Box(
    Modifier
        .fillMaxWidth()
        .clip(BaseRadius.radius16)
        .background(BaseTheme.colors.backgroundSecondary)
        .padding(16.dp),
) { Text("Your receipt is on its way") }
```

## Values

The bigger the surface, the bigger its corners.

| Radius | Token | Use it for |
|---|---|---|
| 6 | `BaseRadius.radius6` | Tags only |
| 8 | `BaseRadius.radius8` | The smallest nested surfaces, such as a picture in a list item |
| 12 | `BaseRadius.radius12` | Inputs and nested containers of medium size |
| 16, the default | `BaseRadius.radius16` | List items, cards and tiles |
| 24 | `BaseRadius.radius24` | Hero cards and expanded containers, not default cards |
| 32 | `BaseRadius.radius32` | The top of sheets and large modal dialogs only |
| full | `BaseRadius.pill` | Pills and circles: round buttons, avatars |
| 0 | `BaseRadius.none` | Surfaces that touch the edge of the screen |

## Components

The page names tags, inputs, list items, cards, tiles, sheets and dialogs. It gives no number for the others; those marked * are the library's own
pick from the ramp.

| Radius | Components |
|---|---|
| 6 | Tag |
| 8 | Picture in a list item or file row, segment*, page square*, buttons in a stepper field*, loading text* |
| 12 | Text field, PIN code, select, phone field, rectangular button*, sliding and timed button*, nested banner, inset card media*, segmented control track*, tooltip* |
| 16 | Card, tile, inset list item, closed inset accordion, accordion group*, banner*, message card*, snackbar*, toast*, menu and calendar popup*, popover*, file list* |
| 24 | Open inset accordion |
| 32 | Sheet, dialog, stacked full-screen modal* |

## Rules

- MUST NOT change the radius of a Base component. Each one has the right value built in.
- MUST use a value of the ramp for your own surfaces. MUST NOT invent one in between.
- MUST NOT use 6 outside tags, or 32 outside sheets and large dialogs.
- Inner radius = outer radius minus padding. Example: outer 32 with padding 16 gives inner 16. Pills do not follow this rule.
- When the inner radius is not a step of the ramp, change the padding, not the radius. MUST NOT use the same radius outside and inside.
- For a banner in a card, pass `nested = true`: it takes 12 in place of 16.
- A container that collapses also gets a smaller radius: 24 when expanded, 16 when collapsed. An inset `Accordion` does this itself.
- Items that sit close together get small corners. Large ones make the gaps look pinched.
- Items that read as separate elements all have the same radius. Items that read as one group have large corners at the outer edges of the group and small ones inside.
- Use the same radius at all four corners. Use different ones only when the shape points in a direction.
- SHOULD pick the radius by the size of the surface. If a similar Base component exists, use its radius.

```kotlin
Card {
    CardBody {
        Banner(title = "Your card expires soon", status = Status.Warning, nested = true)
    }
}
```

## From Corner radius 1.0

The old names still compile, with a warning, and now give the new step of the same role.

| Old name | Was | Now |
|---|---|---|
| `BaseRadius.small` | 4 | `radius6` |
| `BaseRadius.medium` | 8 | `radius12`; take `radius8` for a picture in a list item |
| `BaseRadius.large` | 12 | `radius16` |
| `BaseRadius.xLarge` | 16 | `radius32` |

## Related

[Elevation](elevation.md), [Layout](layout.md), [Card](../components/card.md), [Banner](../components/banner.md), [Sheet](../components/sheet.md)
